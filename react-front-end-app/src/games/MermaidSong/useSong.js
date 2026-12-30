import { useCallback, useContext, useEffect, useRef, useState } from "react";
import SoundContext from "../../context/SoundContext";
import { MAX_SONG_SECONDS } from "./mermaidSongData";

const SHORTEST_SONG_SECONDS = 0.3;
const QUIETEST_SONG = 0.01; //sound goes from 0 (silence) to 1 (loudest)

//PRIVACY: the song is only ever kept in this browser tab's memory. It is never saved to the
//device and never sent to a server. Please keep it that way: a child's voice is personal information.
//
//This custom hook is the "tape recorder": it records one song, plays it back, and erases it.
export default function useSong() {
  // "empty" | "asking" (for the microphone) | "recording" | "preparing" | "ready"
  const [status, setStatus] = useState("empty");
  const [problem, setProblem] = useState(null); // "blocked" | "noMicrophone" | "tooQuiet"
  const [singingId, setSingingId] = useState(null); //which singer is singing right now
  const { soundOn } = useContext(SoundContext);

  //refs hold things React doesn't need to draw on the screen
  const audioContext = useRef(null); //the browser's sound machine
  const recorder = useRef(null);
  const stopTimer = useRef(null);
  const song = useRef(null);
  const playing = useRef(null);
  const volume = useRef(null);
  const onPage = useRef(false);

  const stopPlaying = useCallback(() => {
    if (playing.current) {
      playing.current.onended = null; //stopped on purpose, so ignore its "I'm done" message
      playing.current.stop();
      playing.current = null;
    }
    setSingingId(null);
  }, []);

  const finishRecording = useCallback(() => {
    clearTimeout(stopTimer.current);
    if (recorder.current?.state === "recording") recorder.current.stop();
  }, []);

  //when the child leaves the page: turn off the microphone, stop the music, forget the song
  useEffect(() => {
    onPage.current = true;
    return () => {
      onPage.current = false;
      finishRecording();
      stopPlaying();
      song.current = null;
      audioContext.current?.close();
      audioContext.current = null;
    };
  }, [finishRecording, stopPlaying]);

  //the sound switch also works in the middle of a song
  useEffect(() => {
    if (volume.current) volume.current.gain.value = soundOn ? 1 : 0;
  }, [soundOn]);

  function fail(reason) {
    setProblem(reason);
    setStatus("empty");
  }

  async function startRecording() {
    setProblem(null);
    //browsers only offer the microphone on secure pages (https, or localhost)
    if (!navigator.mediaDevices?.getUserMedia || !window.MediaRecorder) {
      fail("noMicrophone");
      return;
    }

    setStatus("asking");
    audioContext.current ??= new AudioContext();

    let microphone;
    try {
      microphone = await navigator.mediaDevices.getUserMedia({ audio: true });
    } catch (error) {
      if (onPage.current) {
        fail(error.name === "NotAllowedError" ? "blocked" : "noMicrophone");
      }
      return;
    }

    const turnOffMicrophone = () =>
      microphone.getTracks().forEach((track) => track.stop());

    //the child may have left while the browser was asking
    if (!onPage.current) {
      turnOffMicrophone();
      return;
    }

    const pieces = []; //the recording arrives in pieces, which get joined at the end
    recorder.current = new MediaRecorder(microphone);
    recorder.current.ondataavailable = (event) => pieces.push(event.data);
    recorder.current.onstop = () => {
      turnOffMicrophone();
      if (onPage.current) prepareSong(new Blob(pieces));
    };
    recorder.current.start();
    stopTimer.current = setTimeout(finishRecording, MAX_SONG_SECONDS * 1000);
    setStatus("recording");
  }

  //turns the recording into sound we can play at different speeds
  async function prepareSong(recording) {
    setStatus("preparing");
    try {
      const sound = await audioContext.current.decodeAudioData(
        await recording.arrayBuffer(),
      );
      if (!onPage.current) return;
      if (sound.duration < SHORTEST_SONG_SECONDS || isTooQuiet(sound)) {
        fail("tooQuiet");
        return;
      }
      song.current = sound;
      setStatus("ready");
    } catch {
      if (onPage.current) fail("tooQuiet"); //an empty recording can't be read
    }
  }

  async function sing(singer) {
    stopPlaying();
    const context = audioContext.current;
    await context.resume(); //phones put the sound machine to sleep until someone taps
    if (!song.current || playing.current) return;

    const sound = context.createBufferSource();
    sound.buffer = song.current;
    sound.playbackRate.value = singer.speed;
    //the volume knob sits between the song and the speakers
    volume.current = context.createGain();
    volume.current.gain.value = soundOn ? 1 : 0;
    sound.connect(volume.current).connect(context.destination);
    sound.onended = () => {
      playing.current = null;
      setSingingId(null);
    };
    sound.start();
    playing.current = sound;
    setSingingId(singer.id);
  }

  function eraseSong() {
    stopPlaying();
    song.current = null;
    setProblem(null);
    setStatus("empty");
  }

  return {
    status,
    problem,
    singingId,
    startRecording,
    finishRecording,
    sing,
    eraseSong,
  };
}

//true when the whole recording is close to silence, like when the microphone is muted
function isTooQuiet(sound) {
  return sound
    .getChannelData(0)
    .every((loudness) => Math.abs(loudness) < QUIETEST_SONG);
}

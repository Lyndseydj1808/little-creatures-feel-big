import { useContext, useEffect } from "react";
import SoundContext from "../context/SoundContext";

//custom hook: plays a sound by itself when it changes, and stops it when the child moves on.
//Pass null when there is nothing to play yet, like while a picture is still loading.
export default function useAutoPlay(audioSrc) {
  const { playSound, stopSound } = useContext(SoundContext);

  useEffect(() => {
    if (!audioSrc) return;
    playSound(audioSrc);
    return stopSound;
  }, [audioSrc, playSound, stopSound]);
}

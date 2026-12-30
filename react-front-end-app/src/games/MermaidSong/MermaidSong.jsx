import React, { useState } from "react";
import BackButton from "../../components/BackButton";
import HomeButton from "../../components/HomeButton";
import LoadingSpinner from "../../components/LoadingSpinner";
import MainGamesButton from "../../components/MainGamesButton";
import useCurrentChild from "../../hooks/useCurrentChild";
import {
  MAX_SONG_SECONDS,
  mermaidImage,
  problemMessages,
  singers,
} from "./mermaidSongData";
import useSong from "./useSong";
import "./MermaidSong.css";

export default function MermaidSong() {
  const [allDone, setAllDone] = useState(false);
  const childName = useCurrentChild()?.name;
  const {
    status,
    problem,
    singingId,
    startRecording,
    finishRecording,
    sing,
    eraseSong,
  } = useSong();

  if (allDone) {
    return (
      <div className="mermaid-song-container">
        <img
          className="mermaid-picture"
          src={mermaidImage}
          alt="A smiling mermaid"
        />
        <h1 className="mermaid-message">
          Thank you for your song{childName ? `, ${childName}` : ""}! 💜
        </h1>
        <button
          className="mermaid-button"
          type="button"
          onClick={() => setAllDone(false)}
        >
          🎤 Sing Again
        </button>
        <MainGamesButton />
        <HomeButton />
      </div>
    );
  }

  return (
    <div className="mermaid-song-container">
      <h1 className="game-title">Mermaid Song!</h1>

      {(status === "empty" || status === "asking") && (
        <>
          <img
            className="mermaid-picture"
            src={mermaidImage}
            alt="A mermaid with her hand to her ear, ready to listen"
          />
          <p className="mermaid-message" role="status">
            {status === "asking"
              ? "Ask a grown-up to tap Allow!"
              : problem
                ? problemMessages[problem]
                : "Will you sing me a song?"}
          </p>
          <button
            className="shell-button"
            type="button"
            onClick={startRecording}
            disabled={status === "asking"}
          >
            <span className="shell-picture" aria-hidden="true">
              🐚
            </span>
            🎤 Sing!
          </button>
          <p className="grown-up-note">
            Grown-ups: the song stays on this device. It is erased when your
            child starts a new one or leaves the game.
          </p>
        </>
      )}

      {status === "recording" && (
        <>
          <Bubbles />
          <img
            className="mermaid-picture listening"
            src={mermaidImage}
            alt="The mermaid listening to your song"
          />
          <p className="mermaid-message" role="status">
            I'm listening! 🎶
          </p>
          <button
            className="shell-button recording"
            type="button"
            onClick={finishRecording}
          >
            <span className="shell-picture" aria-hidden="true">
              🐚
            </span>
            ⏹️ All finished!
          </button>
          {/*shrinks to nothing as the song time runs out*/}
          <div className="song-time" aria-hidden="true">
            <div
              className="song-time-left"
              style={{ animationDuration: `${MAX_SONG_SECONDS}s` }}
            ></div>
          </div>
        </>
      )}

      {status === "preparing" && <LoadingSpinner />}

      {status === "ready" && (
        <>
          <p className="mermaid-message">Who should sing your song?</p>
          <div className="singers">
            {singers.map((singer) => (
              <button
                className={`singer ${singingId === singer.id ? "singing" : ""}`}
                type="button"
                key={singer.id}
                onClick={() => sing(singer)}
              >
                {/*the singer's name is written below, so screen readers can skip the picture*/}
                <img className="singer-picture" src={singer.image} alt="" />
                <span className="singer-name">{singer.name}</span>
                <span>
                  {singingId === singer.id ? "🎵 Singing! 🎵" : singer.sounds}
                </span>
              </button>
            ))}
          </div>
          <div className="mermaid-button-row">
            <button className="mermaid-button" type="button" onClick={eraseSong}>
              🎤 New Song
            </button>
            <button
              className="mermaid-button"
              type="button"
              onClick={() => {
                eraseSong();
                setAllDone(true);
              }}
            >
              👋 All Done
            </button>
          </div>
        </>
      )}
      <BackButton />
    </div>
  );
}

//just for decoration: each bubble gets its own spot, size and start time
const bubbles = [
  { left: "8%", size: 40, delay: 0 },
  { left: "22%", size: 24, delay: 1.6 },
  { left: "36%", size: 32, delay: 3 },
  { left: "58%", size: 26, delay: 0.8 },
  { left: "74%", size: 44, delay: 2.2 },
  { left: "88%", size: 28, delay: 3.6 },
];

function Bubbles() {
  return (
    <div className="bubbles" aria-hidden="true">
      {bubbles.map(({ left, size, delay }) => (
        <div
          className="bubble"
          key={left}
          style={{ left, width: size, height: size, animationDelay: `${delay}s` }}
        ></div>
      ))}
    </div>
  );
}

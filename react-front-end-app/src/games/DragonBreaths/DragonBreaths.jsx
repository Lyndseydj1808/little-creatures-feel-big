import React, { useCallback, useState } from "react";
import AudioButton from "../../components/AudioButton";
import BackButton from "../../components/BackButton";
import HomeButton from "../../components/HomeButton";
import MainGamesButton from "../../components/MainGamesButton";
import useAutoPlay from "../../hooks/useAutoPlay";
import useCurrentChild from "../../hooks/useCurrentChild";
import BreathingExercise, { Candles } from "./BreathingExercise";
import {
  calmDanny,
  finishAudio,
  grumpyDanny,
  introAudio,
  TOTAL_BREATHS,
} from "./dragonBreathsData";
import "./DragonBreaths.css";

//the breathing screen plays its own sounds, one for each step
const screenAudio = { intro: introAudio, finished: finishAudio };

export default function DragonBreaths() {
  const [screen, setScreen] = useState("intro"); // "intro" | "breathing" | "finished"
  const childName = useCurrentChild()?.name;
  useAutoPlay(screenAudio[screen]);

  //useCallback keeps this the same function every render, so the breathing timer isn't restarted
  const handleFinish = useCallback(() => setScreen("finished"), []);

  if (screen === "finished") {
    return (
      <div className="dragon-breaths-container">
        <h1 className="dragon-message">
          {childName ? `Great job, ${childName}!` : "Great job!"} You helped
          Danny feel calm.
        </h1>
        {finishAudio && (
          <AudioButton audioSrc={finishAudio} label="the ending message" />
        )}
        <img
          className="danny-image"
          src={calmDanny}
          alt="Danny the Dragon smiling"
        />
        <Candles lit={0} />
        <p className="dragon-text">
          You can take dragon breaths any time you have a big feeling.
        </p>
        <button
          className="dragon-button"
          type="button"
          onClick={() => setScreen("breathing")}
        >
          🐉 Breathe Again
        </button>
        <MainGamesButton />
        <HomeButton />
      </div>
    );
  }

  return (
    <div className="dragon-breaths-container">
      <h1 className="game-title">Dragon Breaths!</h1>
      {screen === "intro" ? (
        <>
          <h2 className="game-question">
            {introAudio && (
              <AudioButton audioSrc={introAudio} label="the instructions" />
            )}
            Danny the Dragon feels grumpy, and that's okay! Let's take slow
            breaths together.
          </h2>
          <img
            className="danny-image"
            src={grumpyDanny}
            alt="Danny the Dragon feeling grumpy"
          />
          <Candles lit={TOTAL_BREATHS} />
          <button
            className="dragon-button start-button"
            type="button"
            onClick={() => setScreen("breathing")}
          >
            ▶️ Help Danny!
          </button>
          <p className="grown-up-note">
            Grown-ups: this is easiest to learn when your child is already calm.
            Breathe gently, and stop if anyone feels dizzy.
          </p>
        </>
      ) : (
        <BreathingExercise onFinish={handleFinish} />
      )}
      <BackButton />
    </div>
  );
}

import React, { useEffect, useState } from "react";
import { breathSteps, grumpyDanny, TOTAL_BREATHS } from "./dragonBreathsData";

//Runs the breaths one step at a time, then calls onFinish after the last one
export default function BreathingExercise({ onFinish }) {
  const [breathsDone, setBreathsDone] = useState(0);
  const [stepIndex, setStepIndex] = useState(0);
  const [paused, setPaused] = useState(false);

  const step = breathSteps[stepIndex];
  const isLastStep = stepIndex === breathSteps.length - 1;
  //a candle goes out as soon as the "blow" step ends, so it is already out during the rest
  const candlesOut = step.name === "rest" ? breathsDone + 1 : breathsDone;
  const candlesLit = TOTAL_BREATHS - candlesOut;

  //Works like a kitchen timer: set it for this step, and when it rings move to the next step.
  //Moving on re-runs this effect, which sets the timer again.
  useEffect(() => {
    if (paused) return;

    const sound = step.audio ? new Audio(step.audio) : null;
    sound?.play().catch(() => {}); //the game still works if the browser blocks the sound

    const timer = setTimeout(() => {
      if (!isLastStep) {
        setStepIndex(stepIndex + 1);
      } else if (breathsDone + 1 < TOTAL_BREATHS) {
        setBreathsDone(breathsDone + 1);
        setStepIndex(0);
      } else {
        onFinish();
      }
    }, step.seconds * 1000);

    //runs when the step changes, the game is paused, or the child leaves the page
    return () => {
      clearTimeout(timer);
      sound?.pause();
    };
  }, [paused, step, stepIndex, isLastStep, breathsDone, onFinish]);

  function togglePause() {
    if (!paused && step.name === "rest") {
      //this breath is already finished, so keep its candle out
      if (breathsDone + 1 === TOTAL_BREATHS) {
        onFinish();
        return;
      }
      setBreathsDone(breathsDone + 1);
    }
    setStepIndex(0); //always start again from a fresh "breathe in"
    setPaused(!paused);
  }

  return (
    <>
      <img
        className={`danny-image ${grumpyDanny.isPlaceholder ? "grumpy-placeholder" : ""}`}
        src={grumpyDanny.image}
        alt="Danny the Dragon"
      />
      <p className="breath-prompt" aria-live="polite">
        {paused ? "Paused" : step.prompt}
      </p>
      <div className="breath-circle-space">
        {/*the class name picks the animation, and the step's seconds set how long it takes*/}
        <div
          className={`breath-circle ${paused ? "breath-paused" : `breath-${step.name}`}`}
          style={{ animationDuration: `${step.seconds}s` }}
          aria-hidden="true"
        >
          {paused ? "⏸️" : step.picture}
        </div>
      </div>
      <Candles lit={candlesLit} />
      <button className="dragon-button" type="button" onClick={togglePause}>
        {paused ? "▶️ Keep Going" : "⏸️ Pause"}
      </button>
    </>
  );
}

export function Candles({ lit }) {
  //candles go out from left to right
  const out = TOTAL_BREATHS - lit;
  return (
    <div
      className="candles"
      role="img"
      aria-label={`${lit} of ${TOTAL_BREATHS} candles still lit`}
    >
      {Array.from({ length: TOTAL_BREATHS }, (_, index) => (
        <div className="candle" key={index}>
          <div className={index < out ? "smoke" : "flame"}></div>
          <div className="candle-stick"></div>
        </div>
      ))}
    </div>
  );
}

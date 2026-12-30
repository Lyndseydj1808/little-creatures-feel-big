import React, { useContext } from "react";
import SoundContext from "../context/SoundContext";
import "./SoundSwitch.css";

//turns every sound in the app on or off
export default function SoundSwitch() {
  const { soundOn, toggleSound } = useContext(SoundContext);

  return (
    <button
      className="sound-switch"
      type="button"
      onClick={toggleSound}
      aria-label={soundOn ? "Turn sound off" : "Turn sound on"}
    >
      <span aria-hidden="true">{soundOn ? "🔊" : "🔇"}</span>
      {soundOn ? "On" : "Off"}
    </button>
  );
}

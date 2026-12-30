import React, { useContext } from 'react'
import SoundContext from '../context/SoundContext'
import './AudioButton.css'

//audio button component to play audio on click
//label tells screen readers what will be read aloud, since the button only shows an emoji
export default function AudioButton({audioSrc, label}) {

    const { soundOn, playSound } = useContext(SoundContext);

    return (
        <div>
            <button
                className="audio-button"
                onClick={() => playSound(audioSrc)}
                disabled={!soundOn}
                aria-label={soundOn ? `Hear: ${label}` : "Sound is off"}
            >
                {soundOn ? "🔊" : "🔇"}
            </button>
        </div>

    );
}
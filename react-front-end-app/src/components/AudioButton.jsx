import React from 'react'
import './AudioButton.css'

//audio button component to play audio on click
//label tells screen readers what will be read aloud, since the button only shows an emoji
export default function AudioButton({audioSrc, label}) {

    
    const handlePlay = () => {
        const sound = new Audio(audioSrc);
        sound.play();
    };

    return (
        <div>
            <button className="audio-button" onClick={handlePlay} aria-label={`Hear: ${label}`}>
                🔊
            </button>
        </div>

    );
}
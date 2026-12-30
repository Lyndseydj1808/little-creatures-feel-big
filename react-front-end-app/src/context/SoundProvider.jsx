import { useCallback, useRef, useState } from "react";
import SoundContext from "./SoundContext";

const STORAGE_KEY = "soundOn";

//Works like one radio for the whole app: only one thing plays at a time, with one on/off switch
export default function SoundProvider({ children }) {
  //remembers the family's choice on this device (only "true" or "false" is saved)
  const [soundOn, setSoundOn] = useState(
    () => localStorage.getItem(STORAGE_KEY) !== "false",
  );
  const player = useRef(null);
  //the same value as soundOn, kept in a ref so playSound never has to be rebuilt
  const isOn = useRef(soundOn);

  const stopSound = useCallback(() => player.current?.pause(), []);

  const playSound = useCallback((audioSrc) => {
    if (!audioSrc || !isOn.current) return;
    player.current ??= new Audio();
    player.current.src = audioSrc; //changing the sound also stops the one before it
    //browsers block sound until the first tap or click, and that's okay: the speaker button still works
    player.current.play().catch(() => {});
  }, []);

  function toggleSound() {
    isOn.current = !soundOn;
    if (soundOn) stopSound();
    localStorage.setItem(STORAGE_KEY, String(!soundOn));
    setSoundOn(!soundOn);
  }

  return (
    <SoundContext.Provider
      value={{ soundOn, toggleSound, playSound, stopSound }}
    >
      {children}
    </SoundContext.Provider>
  );
}

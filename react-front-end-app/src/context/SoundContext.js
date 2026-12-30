// Context for sharing the sound switch, and one shared sound player, across components
import { createContext } from "react";

const SoundContext = createContext(null);

export default SoundContext;

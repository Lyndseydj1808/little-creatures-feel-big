import mermaid from "../../assets/images/creatures/mermaid.webp";
import seahorse from "../../assets/images/creatures/seahorse.webp";
import whale from "../../assets/images/creatures/whale.webp";

export const mermaidImage = mermaid;
export const MAX_SONG_SECONDS = 30;

//speed works like a record player: faster sounds high and squeaky, slower sounds deep. 1 is normal.
export const singers = [
  { id: "mermaid", name: "Mermaid", image: mermaid, sounds: "Just like you!", speed: 1 },
  { id: "seahorse", name: "Seahorse", image: seahorse, sounds: "High and squeaky!", speed: 1.5 },
  { id: "whale", name: "Whale", image: whale, sounds: "Low and slow!", speed: 0.7 },
];

export const problemMessages = {
  blocked:
    "The mermaid can't hear you yet. Ask a grown-up to allow the microphone, then try again.",
  noMicrophone:
    "The mermaid can't find a microphone. Ask a grown-up to help you.",
  tooQuiet:
    "The mermaid couldn't hear that one. Come a little closer and sing again!",
};

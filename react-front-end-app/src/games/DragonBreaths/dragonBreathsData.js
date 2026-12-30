import dragonHappy from "../../assets/images/creatures/dragon-happy.webp";

export const TOTAL_BREATHS = 5; //one candle for each breath

//PLACEHOLDER ART: happy Danny with the color turned down in the CSS.
//When the grumpy picture is ready, import it here and set isPlaceholder to false.
export const grumpyDanny = { image: dragonHappy, isPlaceholder: true };
export const calmDanny = { image: dragonHappy };

//Recordings go here when they are ready. null means "no recording yet", so nothing plays.
export const introAudio = null;
export const finishAudio = null;

//One breath is these three steps in order. seconds sets both the timer and the animation speed.
//Keep the "in" and "out" recordings under 2 seconds so they finish before the step does.
export const breathSteps = [
  { name: "in", prompt: "Smell the flower", picture: "🌸", seconds: 3, audio: null },
  { name: "out", prompt: "Blow out the candle", picture: "💨", seconds: 4, audio: null },
  { name: "rest", prompt: "Nice breath!", picture: "😌", seconds: 1, audio: null },
];

import React from "react";
import { Link, useParams } from "react-router-dom";
import BackButton from "../components/BackButton";
import useCurrentChild from "../hooks/useCurrentChild";
import unicorn from "../assets/images/creatures/unicorn-happy.webp";
import dragon from "../assets/images/creatures/dragon-happy.webp";
import llama from "../assets/images/creatures/llama-happy.webp";
import peacock from "../assets/images/creatures/peacock-happy.webp";
import phoenix from "../assets/images/creatures/phoenix-excited.webp";
import "./MainGames.css";

//matches the creature choices on the child account form
const creatureImages = {
  Unicorn: unicorn,
  Dragon: dragon,
  Llama: llama,
  Peacock: peacock,
  Phoenix: phoenix,
};

export default function MainGames() {
    // read the childId from the URL (e.g. "7" from /games/7)
  const { childId } = useParams();
  // ask the custom hook for the current child, then safely grab just the name
  // ?. means "if the child is null (still loading or not found), don't crash, give undefined"
  const child = useCurrentChild();
  const childName = child?.name;
  const creatureImage = creatureImages[child?.creatureChoice];

  return (
    <div className="main-games-container">
      <header className="main-games-header">
        {/*shows the creature picked for this child (guests don't have one)*/}
        {creatureImage && (
          <img
            className="chosen-creature"
            src={creatureImage}
            alt={`${childName}'s ${child.creatureChoice}`}
          />
        )}
        <h1 className="games-title">
          {childName
            ? `Hi ${childName}! Choose your game!`
            : `Choose your Game!`}
        </h1>
      </header>
      <section className="game-selection">
        <div className="game-buttons">
          <Link
            className="game-button feeling-friends"
            to={
              childId
                ? `/games/feeling-friends/${childId}`
                : "/games/feeling-friends"
            }
          >
            <h2>▶️ Feeling Friends!</h2>
            <p>Can you tell how the creatures are feeling?</p>
          </Link>
          <Link
            className="game-button kind-creatures"
            to={
              childId
                ? `/games/kind-creatures/${childId}`
                : "/games/kind-creatures"
            }
          >
            <h2>▶️ Kind Creatures!</h2>
            <p>
              Can you help the creatures say something kind about themselves?
            </p>
          </Link>
          <Link
            className="game-button dragon-breaths"
            to={
              childId
                ? `/games/dragon-breaths/${childId}`
                : "/games/dragon-breaths"
            }
          >
            <h2>▶️ Dragon Breaths!</h2>
            <p>Can you help Danny take slow, calm breaths?</p>
          </Link>
          <Link
            className="game-button mermaid-song"
            to={
              childId ? `/games/mermaid-song/${childId}` : "/games/mermaid-song"
            }
          >
            <h2>▶️ Mermaid Song!</h2>
            <p>Can you sing a song for the mermaid?</p>
          </Link>
        </div>
      </section>
      <BackButton />
    </div>
  );
}

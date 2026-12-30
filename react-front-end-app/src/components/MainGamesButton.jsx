import React from 'react'
import { Link, useParams } from "react-router-dom";
import './MainGamesButton.css'

export default function MainGamesButton() {
  // keeps the same child playing: the games have the childId in their URL (guests don't)
  const { childId } = useParams();

  return <div>
    <Link className="main-games-button" to={childId ? `/mini-games/${childId}` : "/mini-games"}>⬅️ Back to Mini-Games! </Link>
  </div>;
  
}

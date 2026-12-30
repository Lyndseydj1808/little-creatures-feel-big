# Little Creatures Feel Big

## Why this exists
I built this as my capstone for a software development course to learn the
fundamentals. The course project is finished, and I'm continuing it on my own,
now leveraging AI. My goal is to deploy it as a real app that is genuinely good
for children and teaches helpful life skills.

## Who it's for
- Children ages 4 to 8, many of whom are still learning to read
- Parents, who create accounts and manage child profiles

## What exists today
- Feeling Friends: a mini-game about emotional intelligence
- Kind Creatures: a mini-game about positive self-worth
- Parent accounts, child profiles, guest mode, and a parent PIN gate
- Recorded voice audio in both games
- Frontend: React and Vite (an earlier version is live on Netlify)
- Backend: Spring Boot, Java 21, MySQL (runs locally only)


## Where I want to take it
- More mini-games including Little and Big Talk: a family conversation game
- A parent-set timer
- A reward system for children
- More audio
- Deployment for real users

## How I want to use AI
AI is my building partner and teacher. Use it to help me:
- Research child development before we design a feature
- Brainstorm and critique game ideas
- Plan, build, test, and debug
- Understand every change well enough to explain it myself

Do not add AI features that send children's or families' data to an outside
service.

## Research standards
- Before designing or changing a game, search for current research. Don't rely
  on memory.
- Prefer peer-reviewed studies and established organizations (such as CASEL,
  the American Academy of Pediatrics, and NAEYC). Link your sources.
- Use the CASEL five competencies as a map: self-awareness, self-management,
  social awareness, relationship skills, responsible decision-making.
- For each game, state the skill it teaches, the evidence behind the approach,
  and the ages it fits.
- Say when evidence is weak or mixed. Never claim the app improves a skill
  unless we have support for that claim.

## Design principles for children
- Audio and visuals first, so reading is not required
- Short activities with a clear stopping point
- Gentle feedback that never shames. All feelings are okay; we teach what to
  do with them.
- No ads, streak pressure, or tricks to keep kids playing
- Inclusive characters and family situations
- Accessible: large tap targets, good contrast, no reliance on color alone

## Before real users
- Review children's privacy law (COPPA) and tell me what applies
- Collect as little information about children as possible
- Check that one family can never see or change another family's data
- Test with parents and children, with parent permission

## How to work with me
- I'm a career changer and don't come from a technical background.
- Explain the concept and the "why" with an analogy BEFORE showing code.
- Make a short plan and get my okay before big changes.
- Work in small steps on a separate branch. Ask before pushing or deploying.
- Follow the conventions already in the codebase, which come from my
  instructor. BCrypt hashing goes on the entity.
- Tell me honestly when an idea has a problem.
- Do not use em dashes.

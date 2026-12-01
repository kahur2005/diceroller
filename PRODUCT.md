# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

Students and casual players using a local Crossy Roads-style betting game on an Android device.

## Product Purpose

Crossing is a coursework game that lets a player bet chips, cross traffic lanes, cash out winnings, and track past rounds. Success means the game is understandable, playable, and demonstrates the Android development material taught in the course.

## Capabilities and Constraints

- Players create local accounts and sign in with a username and password.
- Player balances and round history persist in SQLite on the device.
- Deposits remain available from the game screen and increase the signed-in player's balance.
- No remote server or cloud synchronization is required for this coursework scope.
- Existing game rules, animations, difficulty levels, auto-play, and history behavior remain intact.

## Product Principles

- Make the next action obvious.
- Preserve player progress locally.
- Give clear feedback for invalid input and game outcomes.
- Keep account behavior simple enough to understand in a classroom demonstration.

## Accessibility & Inclusion

Use Material 3 components, readable contrast, 48dp touch targets, and clear error copy.

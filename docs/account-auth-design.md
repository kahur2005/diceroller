# Local account and login design

## Goal

Allow a player to create a local account, return later with the same credentials, and continue playing with the same chip balance and round history.

## Chosen interaction

The app opens on an account gate. The default state is **Log in**, with a secondary action to **Create account**. Create account asks for username, password, and confirmation. Successful account creation signs the player in immediately. Successful login opens the existing game screen.

The game keeps its current dark Crossing visual language: night-blue surfaces, green success actions, amber primary betting action, compact controls, and rounded Material 3 fields. The account gate uses the same palette but gives the form more breathing room and a single dominant action.

## Data behavior

- `players` stores a unique normalized username, a SHA-256 password hash, balance, and creation time.
- `rounds` gains a `player_id` foreign-key-style column so history is scoped to the signed-in player.
- New players start with 100 chips.
- Deposits update the logged-in player's balance immediately and persist it.
- Round placement, cash-out, and loss update the player's balance and record history for that player.
- The current player id is kept in an in-memory session for this app process; logout clears it.

## Important states

- Empty username/password: inline validation.
- Duplicate username: explain that the name is already taken.
- Wrong credentials: a single clear recovery message.
- Password mismatch: explain which field needs correction.
- Empty history: existing friendly empty state.

## Boundaries

This is local coursework authentication, not production account security. Passwords are not stored as plain text, but there is no password reset, remote identity provider, or cross-device synchronization.

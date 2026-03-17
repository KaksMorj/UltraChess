# UltraChess

Minecraft chess plugin for Paper.

## Requirements

- Java 17
- Paper `1.21.x`
- WorldEdit (server plugin)

## Build

```bash
cd plugin
mvn clean package
```

Result jar: `plugin/target/ultrachess-1.0-SNAPSHOT.jar`

## Install

1. Copy jar to server `plugins/`.
2. Start server once.
3. Put all `.nbt` structures into: `plugins/UltraChess/structures/`
4. Restart/reload server.

Optional resource pack (custom sounds + promotion item icons):

1. Prepare zip from `resourcepack/` (see `resourcepack/README.md`).
2. Host zip on HTTPS.
3. Set URL/hash in `plugins/UltraChess/config.yml`:
   - `resource-pack.url`
   - `resource-pack.sha1`

## Commands

- `/creategame [player]`  
  Create game. With `player` sends private clickable invite, without arg sends public invite.
- `/joingame <gameId|player>`  
  Join a game by invite game ID or host nickname.
- `/resetboard`  
  Reset current game board to initial position.
- `/finishgame`  
  Finish and remove current game.

## In-game controls

- Right-click with `SELECT` item to select/move pieces.
- During pawn promotion, click one of promotion items in hotbar.

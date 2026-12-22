# RavengardWatchlist

Client-only Fabric mod for Minecraft 26.4, Fabric Loader 0.20.1+, Fabric API and Java 25.
In PrismLauncher, select the 26.4 instance → Edit → Mods → Add file, select
`RavengardWatchlist-1.0.0+26.4.jar` and restart.

## Commands

Replace `Steve` with a Minecraft username. Press **Tab** for suggestions, or type an
offline player's name. Commands and replies are private.

| Cheaters | Preteamers | Action |
| --- | --- | --- |
| `/cheater add Steve` | `/preteamer add Steve` | Add Steve to this list. |
| `/cheater remove Steve` | `/preteamer remove Steve` | Remove Steve from this list only. |
| `/cheater check Steve` | `/preteamer check Steve` | Check whether Steve is on this list. |
| `/cheater list` | `/preteamer list` | Show all saved names on this list. |

## In-game chat preview

At the final countdown, you’ll see one private message like this:

![Gold heading, red cheaters, light blue preteamers and gray unlisted players](chat-preview.svg)

```text
Ravengard Watchlist (6 Players)
Cheaters (2): Alex, Steve
Preteamers (2): Robin, Steve
Others (3): Ash, Kai, Sam
```

Steve appears in both lists but counts once toward the six players. Your own name
and empty categories are omitted. Each group is sorted alphabetically.
Only client-visible profiles can be included; nicknames and NPCs may affect results.

## Local storage

Your personal lists are stored under the instance's `minecraft/config/ravengard-watchlist/`
as `cheaters.txt` and `preteamers.txt`. Edit manually only while Minecraft is closed.
Matching uses usernames regardless of case. No automatic classification or uploads.

## Game detection

The mod recognizes English Hypixel pre-game and final countdown messages, with start
messages as fallbacks. It waits up to 100 client ticks for the Ravengard resource pack
and roster. Transfers and disconnects reset the lock; repeated countdowns do not.
Missing or changed server messages can prevent detection.

## Build and test

Run `powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1` in this folder.
It uses the local PrismLauncher 26.4 libraries and Java runtime, compiles `src`, packages
`resources`, and runs `test/Check.java` before copying the JAR here. To replay a local
log, pass its path to `java -cp RavengardWatchlist-1.0.0+26.4.jar test/Check.java`.
Replay assumes a ready roster and pack; it does not simulate Minecraft rendering.

## License

This project is licensed under the [MIT License](LICENSE).

# Sound Swap (Fabric, Minecraft 1.21.11)

Replace Minecraft sounds with your own sounds and your own voice, and play your own soundtracks.
Everything can be changed **in-game** (default key: **K**, changeable under Options > Controls > Sound Swap).

## What it does

| Event | What happens |
|---|---|
| **Shield disabled** | your sound replaces the original sound (for every player nearby) |
| **Totem pop** | your sound replaces the original sound (for every player nearby) |
| **Kill (player)** | your sound plays when you kill a player (melee, arrow, crystal, anchor...) |
| **Kill (mob)** | your sound plays when you kill a mob (off by default) |
| **You die** | your sound plays when you die |
| **Crystal hit** | your sound plays when you hit an end crystal (off by default) |
| **Hit (you strike)** | your sound plays on every hit on a living entity (off by default) |

For every event you choose: on/off, which sound, the volume (10% - 200%), and you can test it with the play button.
At the bottom of the main menu there is a separate volume for sounds caused by **other players** (shield/totem).

## Bundled music and sounds (10 genres)
Everything is synthesized from scratch, so it is free to use. Soundtracks are in `music/`, the short event sounds in `sounds/`.

| Genre | Soundtrack | Event sound |
|---|---|---|
| Lo-fi hip hop | lofi_chill | stinger_lofi |
| Synthwave | synthwave_drive | stinger_synthwave |
| Chiptune / 8-bit | chiptune_arcade | stinger_chiptune |
| Ambient | ambient_drift | stinger_ambient |
| Trap | trap_dark | stinger_trap |
| House | house_club | stinger_house |
| Drum & Bass | dnb_rush | stinger_dnb |
| Jazz | jazz_swing | stinger_jazz |
| Cinematic / orchestral | cinematic_epic | stinger_cinematic |
| Reggae | reggae_island | stinger_reggae |

For example, pick `stinger_chiptune` for *Kill (player)* to get a retro kill sound.
There are also the basic sounds `shield_crack`, `totem_pop`, `kill_ding`, `died_sad`, `crystal_hit` and `hit_tick`.
`tools/gen_music.py` regenerates all of them (needs Python with numpy, scipy and soundfile).

## Shuffle: a different sound every time
In the main menu, click the **sound name** next to an event. A picker screen opens:
- **Mode: single sound**: pick one (or "Default" for the normal Minecraft sound).
- **Mode: SHUFFLE**: switch **On** exactly the sounds you want. On every event a random sound from that group plays,
  never the same one twice in a row.
- *All on* / *All off* and the **pack buttons** switch a whole group on or off at once. Numbered files automatically form a pack
  (e.g. `mommy_asmr_01` to `mommy_asmr_10` = pack `mommy_asmr`). Your own files such as `mommy_asmr_11.ogg` join the pack automatically.
- Every sound has a play button so you can hear it first.

Every event has its own shuffle group. Soundtracks have their own shuffle button in the soundtrack menu.

## Pack: "Mommy ASMR" (10 clips)
10 soft, whispered, English clips that are sweet and encouraging ("Good job, sweetheart.", "It's okay, everything will be fine.", ...).
Handy as a kill, totem or death sound with shuffle turned on.
Note: the voice is **synthetic** (a computer voice in whisper mode), so it does not sound like a real ASMR artist.
Want real voices? Record them yourself via *Library > Record your voice*, or add your own files that you are allowed to use.
Name them `mommy_asmr_11.ogg`, `mommy_asmr_12.ogg`, ... and they join the pack right away. `tools/gen_asmr.py` regenerates the 10 bundled clips.

## Adding your own sounds (in-game)
Open the menu (K) > **Library**. Three ways:
1. **Drag and drop**: drag an `.ogg` or `.wav` from Explorer/Finder into the Minecraft window.
2. **Paste a path**: paste the path of the file into the box and click *Add*.
3. **Record your voice**: click *Record your voice*, speak, click *Stop recording*. The recording is in your list right away.
   (On macOS you have to give Java/Minecraft permission to use the microphone.)

Use the tabs at the top to choose whether it is a **sound effect** or a **soundtrack**.
Then pick the sound in the main menu next to the event (click the sound name).

Only `.ogg` and `.wav` work. Got an mp3? Convert it first (for example with Audacity or an online converter).

The folders are in `.minecraft/config/soundswap/` (`sounds/` and `music/`). You can also put files there yourself.

## Soundtracks
Menu > **Soundtracks**: on/off, shuffle, repeat, volume, previous/next, or click a track to start it.
The music plays as soon as you are in a world. Optionally the mod mutes the normal Minecraft music while your soundtrack plays.
Note: the *Music* volume in the Minecraft options must be above 0.

## Putting it on GitHub
See **GITHUB.md** for a step-by-step guide. On GitHub the project builds the jar automatically (tab *Actions*)
and creates a Release with the jar attached when you create a tag such as `v1.0.0`.

## Building on your own PC
1. Install **JDK 21**.
2. Open a terminal in this folder and run:
   - Windows: `gradlew.bat build`
   - Mac/Linux: `./gradlew build`
3. The result is in `build/libs/soundswap-1.0.0.jar` (not the `-sources` jar).
4. Put that jar in your `mods` folder, next to **Fabric Loader** and **Fabric API** for 1.21.11.

## Settings (config/soundswap/config.json)
- `hearRange`: how many blocks away you hear other players' shield/totem sounds (default 24).
- `othersVolume`: volume factor for other players' sounds.
- Per event: `enabled`, `sound`, `volume`, `shuffle`, `pool`. All other settings are managed by the menu.

## Good to know
- Kills are recognized when you hit someone within 5 seconds before they die, or through the death message in chat
  ("X was blown up by you"). Servers with their own chat format for death messages may not work for arrow/crystal kills.
- If the menu does not fit your screen, set the GUI scale in the Minecraft options to 2 or 3 (you also see more entries in the lists).
- "Hit (you strike)" plays on every hit Minecraft registers, even if you click fast.
- The original shield/totem sound is only suppressed when that event is on **and** the chosen sound file exists.
- This is a client-side mod: only you hear the changed sounds.
- `tools/` contains the scripts that generate the bundled sounds (not needed to build the mod).

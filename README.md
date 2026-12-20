# Sound Swap (Fabric, Minecraft 1.21.11)

Vervang Minecraft-geluiden door je eigen sounds / je eigen stem en speel je eigen soundtracks af.
Alles is **in-game** aan te passen (standaardtoets: **K**, aan te passen bij Opties > Besturing > Sound Swap).

## Wat het kan

| Gebeurtenis | Wat er gebeurt |
|---|---|
| **Shield disabled** | jouw geluid vervangt het originele geluid (voor elke speler in de buurt) |
| **Totem pop** | jouw geluid vervangt het originele geluid (voor elke speler in de buurt) |
| **Kill (speler)** | jouw geluid speelt als jij een speler doodt (klap, pijl, crystal, anchor... ) |
| **Kill (mob)** | jouw geluid speelt als jij een mob doodt (standaard uit) |
| **Jij gaat dood** | jouw geluid speelt als jij doodgaat |
| **Crystal hit** | jouw geluid speelt als jij een end crystal slaat (standaard uit) |
| **Hit (jij slaat)** | jouw geluid speelt bij elke klap op een levend wezen (standaard uit) |

Per gebeurtenis kies je: aan/uit, welk geluid, het volume (10% - 200%) en je kunt het testen met de play-knop.
Onderaan het hoofdmenu zit een apart volume voor geluiden van **andere spelers** (shield/totem).
Er zitten al basisgeluiden bij (shield_crack, totem_pop, kill_ding, died_sad, crystal_hit, hit_tick) en een demo-soundtrack.

## Eigen sounds toevoegen (in-game)
Open het menu (K) > **Bibliotheek**. Drie manieren:
1. **Slepen**: sleep een `.ogg` of `.wav` uit Verkenner/Finder in het Minecraft-venster.
2. **Pad plakken**: plak het pad van het bestand in het vak en klik *Importeren*.
3. **Stem opnemen**: klik *Neem stem op (microfoon)*, praat, klik *Stop opname*. De opname staat meteen in je lijst.
   (Op macOS moet je Java/Minecraft toestemming geven voor de microfoon.)

Kies bovenaan met *Toevoegen aan* of het een **geluidseffect** of een **soundtrack** is.
Daarna kies je het geluid in het hoofdmenu bij het event (klik op de geluidsnaam om door je lijst te bladeren).

Alleen `.ogg` en `.wav` werken. Heb je een mp3? Zet hem eerst om (bijv. met Audacity of een online converter).

De mappen staan in `.minecraft/config/soundswap/` (`sounds/` en `music/`). Daar kun je ook zelf bestanden neerzetten.

## Soundtracks
Menu > **Soundtracks**: aan/uit, shuffle, herhalen, volume, vorige/volgende, of klik een nummer om het te starten.
De muziek speelt zodra je in een wereld zit. Optioneel dempt de mod de gewone Minecraft-muziek zolang jouw soundtrack speelt.
Let op: het *Muziek*-volume in de Minecraft-opties moet boven 0 staan.

## Op GitHub zetten
Zie **GITHUB.md** voor een stap-voor-stap uitleg. Het project bouwt daar automatisch de jar (tabblad *Actions*)
en maakt bij een tag als `v1.0.0` een Release met de jar erbij.

## Bouwen op je eigen pc
1. Installeer **JDK 21**.
2. Open een terminal in deze map en run:
   - Windows: `gradlew.bat build`
   - Mac/Linux: `./gradlew build`
3. Het resultaat staat in `build/libs/soundswap-1.0.0.jar` (niet de `-sources` jar).
4. Zet die jar in je `mods`-map, naast **Fabric Loader** en **Fabric API** voor 1.21.11.

## Instellingen (config/soundswap/config.json)
- `hearRange`: tot hoeveel blokken je het shield/totem-geluid van andere spelers hoort (standaard 24).
- Alle andere instellingen worden door het menu beheerd.

## Goed om te weten
- Past het menu niet op je scherm? Zet de GUI-schaal in de Minecraft-opties op 2 of 3.
- "Hit (jij slaat)" speelt bij elke klap die Minecraft registreert, ook als je snel klikt.
- Kills worden herkend als je binnen 5 seconden voor de dood iemand hebt geslagen, of via het doodsbericht in de chat
  ("X was blown up by jou"). Servers met een eigen chatopmaak voor doodsberichten werken mogelijk niet voor kills met pijl/crystal.
- Het originele shield-/totemgeluid wordt alleen onderdrukt als dat event aan staat **en** het gekozen geluidsbestand bestaat.
- Dit is een client-mod: alleen jij hoort de aangepaste geluiden.
- `tools/gen_sounds.py` is het script dat de meegeleverde geluiden maakt (niet nodig om te bouwen).

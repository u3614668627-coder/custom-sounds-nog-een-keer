# Sound Swap op GitHub zetten (stap voor stap)

GitHub is een website waar je je code bewaart, deelt en versies van bijhoudt.
Een bonus: dit project bouwt zichzelf daar automatisch tot een `.jar`, dus je hebt zelf geen JDK nodig om de mod te maken.

## 0. Voorbereiding (eenmalig)
1. Maak een gratis account op **github.com**.
2. Pak de zip uit. Je krijgt een map `soundswap` met daarin `build.gradle`, `src`, `README.md`, enz.
   **Die map (met `build.gradle` direct erin) is wat je op GitHub zet.**
3. Optioneel: open `src/main/resources/fabric.mod.json` en zet bij `authors` je eigen naam in plaats van "Jij".

## 1. Uploaden met GitHub Desktop (makkelijkst)
1. Download **GitHub Desktop** (desktop.github.com) en log in met je account.
2. Kies **File > Add local repository** en selecteer de map `soundswap`.
3. Zegt hij "this directory does not appear to be a Git repository"? Klik op **create a repository**, dan **Create repository**.
4. Linksonder: typ bij *Summary* bijvoorbeeld `Eerste versie` en klik **Commit to main**.
5. Klik bovenin op **Publish repository**.
   - Naam: `soundswap`
   - Vink **Keep this code private** uit als iedereen het mag zien, laat aan als alleen jij erbij mag.
6. Klaar. Je code staat nu op `https://github.com/JOUWNAAM/soundswap`.

## 1b. Alternatief: via de terminal
Installeer **Git** (git-scm.com). Maak op github.com rechtsboven **+ > New repository**, geef de naam `soundswap`,
kies Public of Private en laat alle vinkjes (README, .gitignore, license) **uit**. Run daarna in de map `soundswap`:

```
git config --global user.name "Jouw Naam"
git config --global user.email "jouw@email.nl"

git init
git add .
git commit -m "Eerste versie van Sound Swap"
git branch -M main
git remote add origin https://github.com/JOUWNAAM/soundswap.git
git push -u origin main
```
(De eerste twee regels hoef je maar één keer te doen. Bij `git push` opent er een inlogvenster in je browser.)

## 1c. Alternatief: via de website slepen (zonder installatie)
Op de lege repository-pagina klik je op **uploading an existing file** en sleep je de *inhoud* van de map `soundswap` erin.
Let op: verborgen mappen zoals `.github` worden daarbij soms overgeslagen (vooral op Mac), en dan werkt de automatische build niet.
Gebruik daarom liever GitHub Desktop of de terminal.

## 2. Automatisch een jar laten bouwen
Zodra je code op GitHub staat, start er vanzelf een build:
1. Ga op je repository naar het tabblad **Actions**.
2. Klik op de bovenste run. Een groen vinkje betekent dat het gelukt is (rood = er is een fout, klik erop om de melding te lezen).
3. Onderaan de run staat bij **Artifacts** een download. Daarin zit `soundswap-1.0.0.jar`. Dat is de mod.
   (Gebruik niet het bestand met `-sources` in de naam.)

## 3. Een release maken (mooie downloadpagina)
Op de repository-pagina: **Releases > Draft a new release** (of "Create a new release").
1. Bij *Choose a tag* typ je `v1.0.0` en kies je **Create new tag**.
2. Geef een titel, bijvoorbeeld `Sound Swap 1.0.0`, en klik **Publish release**.
3. Na een minuutje bouwt GitHub de mod en staat de jar bij de release om te downloaden.

Via de terminal kan het ook: `git tag v1.0.0` en dan `git push origin v1.0.0`.

## 4. Later aanpassingen uploaden
- **GitHub Desktop**: wijzig bestanden, schrijf links onderin een samenvatting, klik **Commit to main** en dan **Push origin**.
- **Terminal**:
  ```
  git add .
  git commit -m "Wat je veranderd hebt"
  git push
  ```
Bij een nieuwe release verhoog je eerst `version=` in `gradle.properties` (bijv. `1.1.0`) en maak je een nieuwe tag (`v1.1.0`).

## 5. Tips en veelvoorkomende problemen
- **Wat wordt niet geüpload?** `build/`, `.gradle/` en `run/` staan in `.gitignore`, die hoef je niet te uploaden.
- **Je persoonlijke geluiden** staan in `.minecraft/config/soundswap/` en horen niet in de repository.
- **Push geweigerd / inlog mislukt?** Log opnieuw in via GitHub Desktop, of maak een *Personal access token* (GitHub > Settings > Developer settings) en gebruik dat als wachtwoord.
- **"gradlew: No such file" of "build.gradle niet gevonden"?** De bestanden staan niet goed in de repository. Upload de *inhoud* van de uitgepakte map (niet de map zelf), zodat `build.gradle`, `src` en `.github` direct in de hoofdmap staan.
- **Build rood in Actions?** Open de run, kopieer de foutmelding en pas de code aan (of stuur de melding naar Claude).
- **Licentie:** het project gebruikt CC0 (iedereen mag alles ermee doen). Wil je dat niet, vervang dan het bestand `LICENSE`.
- **Geluiden van anderen:** zet alleen geluiden in de repository waar je zelf de rechten op hebt. Dat geldt ook voor soundtracks.

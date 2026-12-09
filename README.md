# App Updater

Kleine Android-app die de apps die op deze Moto G6 Plus (`evert`, LineageOS 22.2, Android 15) via GitHub zijn geïnstalleerd, controleert op nieuwe releases en ze **stil** bijwerkt via root (Magisk).

Geen Play Store, geen F-Droid, geen handwerk: één knop, of één keer per dag automatisch.

## Wat het doet

- Leest per gevolgd project de laatste GitHub-release (`/releases/latest`).
- Vergelijkt de release-tag met de geïnstalleerde `versionName`.
- Kiest het juiste APK-asset (arm64, geen `armeabi-v7a`/`x86`, geen `.mapping`/`.sha256`).
- Downloadt naar de cache en installeert met `su -c pm install -r -d`.
- Onthoudt per app de laatst geprobeerde tag, zodat een mislukte update niet elke dag opnieuw 324 MB downloadt.
- Draait dagelijks via `AlarmManager` (foreground service met notificatie) en na een reboot opnieuw ingepland (`BOOT_COMPLETED`).

## Gevolgde apps

| App | Package | Bron |
|---|---|---|
| Metrolist | `com.metrolist.music` | mostafaalagamy/Metrolist |
| SimpMusic | `com.maxrave.simpmusic` | maxrave-dev/SimpMusic |
| Spotube | `org.spotube.spotube` | KRTirtho/spotube |
| Cromite | `org.cromite.cromite` | uazo/cromite |
| Shizuku | `moe.shizuku.privileged.api` | RikkaApps/Shizuku |
| ReVanced Manager Plus | `com.revanced.net.revancedmanager` | vancedto/vanced-manager-plus |
| LightCraft | `io.github.artcraftandroid.lightcraft` | bearcraft-studios/lightcraft-android |
| PhotoCraft | `io.github.artcraftandroid.procraft` | bearcraft-studios/procraft |
| WordCraft | `io.github.artcraftandroid.wordcraft` | bearcraft-studios/wordcraft-android |
| PdfCraft | `io.github.artcraftandroid.pdfcraft` | bearcraft-studios/pdfcraft-android |
| GridCraft | `io.github.artcraftandroid.gridcraft` | bearcraft-studios/gridcraft-android |
| CapCraft | `io.github.artcraftandroid.capcraft` | bearcraft-studios/capcraft-android |
| FilmCraft | `io.github.artcraftandroid.filmcraft` | bearcraft-studios/filmcraft-android |
| ToonCraft | `io.github.artcraftandroid.tooncraft` | bearcraft-studios/tooncraft |
| App Updater | `nl.michiel.updater` | dit project (self-update) |

Nieuwe app toevoegen: één regel in `Tracked.java` (`naam`, package, `owner/repo`, stukje van de APK-bestandsnaam) en opnieuw bouwen.

## Niet automatisch bij te werken

- **Brave** (`com.brave.browser`) — komt als split-APK (base + `chrome` + `config.en` + `on_demand`); `pm install -r` op een losse APK faalt met `INSTALL_FAILED_MISSING_SPLIT`. Handmatig via `adb install-multiple`.
- **RootlessJamesDSP** — GitHub-releases bevatten geen APK; die komt van F-Droid.
- **Magisk** — werkt zichzelf bij.
- **Simple Bootloop Saver** — Magisk-module, geen app.
- **YouTube (Morphe) / MicroG** — door ReVanced Manager Plus gepatcht, niet door deze updater.

## Vereisten

- Android 8.0+ (minSdk 26), getest op Android 15 / arm64-v8a.
- **Root** via Magisk. Bij de eerste installatie vraagt Magisk om toestemming voor `App Updater`; daarna gaat het stil.
- Internet.

Zonder root start de app wel, maar installaties eindigen met `root geweigerd`.

## Gebruik

1. Open **App Updater**.
2. *Nu controleren* → log toont per app `up-to-date`, `update x → y` of de foutmelding.
3. *Dagelijks automatisch controleren* staat standaard aan.

## Bouwen

Zonder Gradle: `aapt2` → `javac` → `d8` → `aapt add` → `zipalign` → `apksigner`, in de Docker-image `android-news:build` (Ubuntu 24.04, SDK 35, build-tools 35.0.0, JDK 17).

```sh
docker run --rm --user "$(id -u):$(id -g)" -e HOME=/tmp \
  -v "$PWD:/work" android-news:build bash /work/scripts/build-apk.sh
```

Resultaat: `dist/updater.apk` (~21 kB).

De signing key staat in `debug.keystore` (alias `androiddebugkey`, wachtwoord `android`). Die moet ongewijzigd blijven, anders weigert Android de update met `INSTALL_FAILED_UPDATE_INCOMPATIBLE`.

## Release publiceren (self-update)

```sh
scripts/release.sh 1.0.1
```

Bouwt met `VERSION_NAME=1.0.1`, maakt `dist/updater-1.0.1.apk` en zet een GitHub-release `v1.0.1` met assetnaam `updater.apk` (die naam zoekt de updater zelf). Vereist een geauthenticeerde `gh`.

Een tag zonder streepje na het cijfer werkt het best: `versionMatches()` vergelijkt `1.0.1` met de tag `v1.0.1`; suffixen als `-beta` worden afgekapt.

## Beperkingen

- Alleen GitHub-releases; geen Play Store, F-Droid of APKMirror.
- Eén APK per release; split-APK's (Brave) vallen af.
- Ongeauthenticeerde GitHub-API: 60 requests per uur. Met 15 apps is dat ruim genoeg voor één check per uur, niet voor een loop.
- Een mislukte installatie wordt als "geprobeerd" opgeslagen; nieuwe poging pas bij de volgende tag.
- Updaten van de updater zelf herstart de app tijdens de installatie.

## Bestanden

```
app/src/main/AndroidManifest.xml
app/src/main/java/nl/michiel/updater/
  Tracked.java        lijst van gevolgde apps
  Github.java         GitHub-releases ophalen (org.json)
  Updater.java        vergelijken, downloaden, installeren via su
  UpdateService.java  dagelijkse foreground-service
  AlarmReceiver.java  alarm → service
  BootReceiver.java   alarm opnieuw inplannen na reboot
  Schedule.java       AlarmManager (24 u)
  MainActivity.java   UI in Java, log in ScrollView
app/src/main/res/drawable/ic_launcher.png
scripts/build-apk.sh
scripts/release.sh
debug.keystore
```

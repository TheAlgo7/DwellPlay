<p align="center">
  <picture>
    <source media="(max-width: 600px)" srcset="docs/readme/hero-mobile.webp">
    <img src="docs/readme/hero.webp" alt="DwellPlay: the car's big screen. The player unit and source keys on a 1920x720 car screen, with the phone's main page and remote in front" width="100%">
  </picture>
</p>

<p align="center">
  <strong>Your videos on the car's big screen while you're parked.</strong><br>
  Phone videos, YouTube, your Jellyfin server and stream links, on Android Auto, Android Automotive and the phone.
</p>

<p align="center">
  <a href="https://github.com/TheAlgo7/DwellPlay/releases/latest"><img alt="Download the APK" src="https://img.shields.io/badge/Android-Download%20APK-c9ad7f?style=for-the-badge&logo=android&logoColor=black"></a>
  <a href="#get-it"><img alt="Put it in the car" src="https://img.shields.io/badge/Android%20Auto-Put%20it%20in%20the%20car-17181c?style=for-the-badge&logo=androidauto&logoColor=white"></a>
</p>

<p align="center">
  <a href="#get-it">Get it</a> ·
  <a href="#what-it-looks-like">What it looks like</a> ·
  <a href="#features">Features</a> ·
  <a href="#the-safety-rules">Safety</a> ·
  <a href="#how-it-works">How it works</a> ·
  <a href="#build-it">Build it</a>
</p>

<p align="center">
  <img src="docs/readme/tour.webp" alt="The car screen: the player unit and sources, then the Parked, ready when you are prompt, then the trailer playing with its controls beside it" width="100%">
  <br>
  <sub>The main page, the prompt after you park, and the film carrying on, on the car's 1920x720 screen.</sub>
</p>

## Why DwellPlay

A parked car has the biggest, best-placed screen most people own, and it sits idle through every wait: charging, a pickup, a lunch break. DwellPlay puts your own media on it. The picture shows only while the car is parked; once it moves, your own videos carry on as sound and YouTube stops, and the picture waits for a tap when you park again.

It is a personal project, built first for one car: a Tata Curvv with a 10.25-inch 1920x720 screen and wireless Android Auto. One adaptive app covers the phone, Android Auto's car screen and cars running Android Automotive OS.

## Get it

**Android Auto** (the phone runs Android 15 or later):

1. Install the APK from [Releases](https://github.com/TheAlgo7/DwellPlay/releases) or build the `personal` flavor.
2. Phone: Settings > Connected devices > Android Auto > tap **Version** 10 times, then ⋮ > **Developer settings** > turn on **Unknown sources**. Android Auto accepts sideloaded parked apps once it's on.
3. Connect to the car and open DwellPlay from the car's app grid while parked.
4. Put the videos you want in the car in **Movies › DwellPlay** on the phone.

**Android Automotive OS:** install the `store` build with adb; see [docs/testing.md](docs/testing.md).

## What it looks like

<picture>
  <source media="(max-width: 600px)" srcset="docs/readme/parked-mobile.webp">
  <img src="docs/readme/parked.webp" alt="It waits for park: the Parked, ready when you are prompt on the car screen, and the trailer playing once you tap Resume" width="100%">
</picture>

**It waits for park.** Video shows only while the car's own system says it is parked. After a drive the picture never restarts by itself: you tap "Resume video".

<picture>
  <source media="(max-width: 600px)" srcset="docs/readme/screens-mobile.webp">
  <img src="docs/readme/screens.webp" alt="Fits every head unit: the player on a 1920x720 panoramic screen, and the main page on 10-inch, 9-inch and 7-inch screens" width="100%">
</picture>

**Fits every head unit.** The Curvv's 1920x720 panel, VW and Skoda's 10-inch, Maruti's 9-inch and a 7-inch 800x480 screen, each with its own layout. Targets are 76dp and text 24sp or larger in the car.

<picture>
  <source media="(max-width: 600px)" srcset="docs/readme/remote-mobile.webp">
  <img src="docs/readme/remote.webp" alt="Your phone, the remote: the car screen playing a trailer while the phone shows Playing on the car screen with its controls" width="100%">
</picture>

**Your phone, the remote.** While Android Auto is connected, a film picked on the phone opens on the car screen, and the phone keeps the controls without the picture.

## Features

- **Made for a parked car, on any head unit.** Wide panoramic screens (Tata Curvv, Nexon) get the picture and a control panel side by side. 16:9 screens (VW and Skoda 10-inch, Maruti 9-inch) play full screen. 7-inch screens keep the player unit on the left, with search on top and the source keys in one sliding row. Targets are 76dp and text 24sp or larger in the car, the scale Google asks for.
- **The phone as the remote.** While Android Auto is connected, anything picked on the phone plays on the car screen, which opens its player by itself.
- **Resume where you stopped.** Watch progress is kept for everything, and Continue watching brings it back on the phone and in the car.
- **Copy a link, tap once.** Copy a YouTube or stream link anywhere, open DwellPlay, and the bar at the top adds it with one tap, no pasting. It then offers to play it. Pasting a link into the search slot plays it too.
- **YouTube done properly.** Shared links play in YouTube's official embedded player with nothing drawn over it. The controls column sits in the black bar beside the picture, and a tap on the picture shows or hides it. Search works with a free YouTube Data API key.
- **Jellyfin.** Sign in to your own server. It sends the original file when the car can play it and converts it on the fly when it can't.
- **Costs nothing to run.** No accounts, no servers of our own, no analytics.

<details>
<summary><strong>Everything else it does</strong></summary>

- **Player gestures.** Tap to show or hide the controls. Double-tap the left or right of the picture to skip back or forward, and keep tapping to skip further; double-tap the middle to pause. Skips are 5 or 10 seconds, your choice in Settings.
- **Audio language and subtitles.** Dual-audio films get a language picker, and the language you pick is tried first in the next film. Subtitles from the file show on the picture, lifted above the controls while they are up.
- **Film artwork.** Films in your DwellPlay folder get their official artwork, with the title on it, and their proper name: "Spider-Man Brand New Day (2026) 1080p Dual Audio" becomes *Spider-Man: Brand New Day*, 2026. Clips keep their own names and show art from the film they come from. Lookups use TMDB and send only the name and year read from the file name.
- **Seven looks.** Champagne Gold, Ice Blue, Titanium Silver, Warm Amber, Electric Violet, Crimson and Doom. Pick one in Settings > Look and every screen, the splash and the home screen icon follow it.
- **One player unit, no tab bar.** A screen with a play key that carries on where you stopped, source keys that latch like a car stereo's, and one slot to search or paste a link. In the player, a jog wheel finds any moment: turn it and the film follows.
- **Taps you can feel.** Keys, switches and the jog wheel tick under your finger on the phone, with their own switch in Settings > Playback. The car screen never buzzes the phone.
- **Full screen without clutter.** Title at the top, one bar along the bottom with transport, the seek line with its times, mute and the picture options. On a narrow screen the bar becomes two rows with the transport centred. Nothing sits in the top corners, where Android Auto takes the touches. On the phone, full screen hides the status and navigation bars.
- **Your own folder.** Phone videos come only from **Movies › DwellPlay**, the way some apps keep their own folder. The rest of the phone never appears unless you add a folder with the Add key.

</details>

## What it plays

| Source | How |
|---|---|
| Videos on the phone | The DwellPlay folder (Movies › DwellPlay), read from the phone's own library. Through Android Auto the app runs on the phone, so these play on the car screen with no copying. |
| A folder or USB drive | Picked with the system file picker. Only that folder is read. |
| YouTube | Only in YouTube's official embedded player. Share a video or playlist from the YouTube app to DwellPlay, or paste a link. |
| Jellyfin | Your own server, over https, or plain http on your home network. |
| Stream links | HLS (.m3u8), DASH (.mpd) or a video file link you own. |

Netflix, Prime Video and other subscription services play only in their own apps. DwellPlay does not try to play them.

## The safety rules

These are the product, not an add-on. They live in one small state machine ([core/.../policy](core/src/main/kotlin/com/thealgothrim/dwellplay/core/policy)) with a unit test for every rule.

- Video shows only while the car's own system says it is parked. There is no gear or speed shortcut in the app.
- When the car moves, YouTube stops completely. Its rules forbid audio-only or background play, and the code makes that impossible by type, not by convention.
- Your own videos (phone, folder, Jellyfin, links) can carry on as sound while you drive, if you leave that setting on and the car allows it.
- After a drive the picture never restarts by itself. You tap "Resume video". Automatic next-in-queue and play from the car's media controls keep that rule.
- While Android Auto is connected the phone never shows video, so nothing plays on a phone a driver can see.

<details>
<summary><strong>Privacy and security</strong></summary>

- **Nothing leaves the phone.** No accounts, no analytics, no crash reporting. The library, watch progress and settings stay in the app's private storage, and backups are off.
- **Only your DwellPlay folder.** Personal videos elsewhere on the phone never reach a screen a passenger can see, and watch history and search follow the same rule.
- **Encryption on the internet.** Plain http is allowed only to addresses on your own network (a home Jellyfin box, a NAS, a Tailscale address). Anything on the internet must use https; an http address for a server on the internet is upgraded to https, and an http stream link from the internet is refused.
- **Sign-ins are encrypted.** The Jellyfin token is sealed with a key in the Android Keystore.
- **Other apps can't read what you watch.** The media service answers only the system (notification, Bluetooth, lock screen), Android Auto, the car's media centre and Google's assistants.
- **The YouTube player is boxed in.** It runs on a page bundled with the app, can't open files or other apps' content, and links out of it go to the YouTube app or the browser, never into the player.
- **No keys in the repository.** Your own YouTube key and signing details go in `local.properties`, which git ignores. Release APKs here are built without a YouTube key.

</details>

## How it works

```mermaid
flowchart LR
  phone["DwellPlay<br/>Kotlin + Compose"] --> car["Android Auto<br/>parked app on the car screen"]
  phone --> aaos["Android Automotive OS<br/>the car's own system"]
  phone -- "phone videos, Jellyfin, streams" --> media3["Media3 / ExoPlayer"]
  phone -- "shared links" --> yt["YouTube's official<br/>embedded player"]
  phone -- "library, playback" --> jf["Your Jellyfin server"]
  phone -- "search (optional key)" --> ytapi["YouTube Data API"]
```

- **One app, two builds.** `personal` reaches Android Auto today through its parked-app route, which accepts only games for now, so it declares itself one; keep it to sideloading or Play's internal testing. `store` carries the honest video declaration for Android Automotive OS and for Android Auto when Google opens video apps (announced May 2026).
- **One coordinator.** `PlayerHub` owns playback for every window, the phone's and the car's, and runs each change through the safety state machine in `core`, plain Kotlin with no Android in it.
- **Two windows.** Android Auto starts its own entry (`CarActivity`, a separate task), so the phone and the car screen each keep a DwellPlay window and the phone can act as the remote.
- **The mark is geometry.** [tools/icon/mark.py](tools/icon/mark.py) builds the italic D from two angles and circular fillets, and writes the launcher icon, the themed icon, the status bar icon, the splash and the in-app wordmark from it; [tools/icon/themes.py](tools/icon/themes.py) makes the launcher icon and splash for each look. The home screen icon is one of seven activity aliases, switched when the app leaves the screen.

More in [docs/architecture.md](docs/architecture.md), [docs/android-auto.md](docs/android-auto.md) and [DESIGN.md](DESIGN.md).

## Build it

You need JDK 21 and the Android SDK (platform 36).

```powershell
.\gradlew.bat :core:test                                        # 64 unit tests: safety rules, links, network rule, clients, film names
powershell -File tools/build-install.ps1 -Launch                 # build the personal debug app and install it
powershell -File tools/build-install.ps1 -Flavor store -Launch   # the store build
bash tools/demo-data.sh emulator-5554                            # demo content on an emulator
```

<details>
<summary><strong>Debug builds, film artwork and YouTube search keys</strong></summary>

Debug builds are their own app ("DwellPlay debug"), installed next to the real one, and take test commands over adb: pretend the car moves, add a link, play something. See [docs/testing.md](docs/testing.md).

**Film artwork (free):** create a TMDB account, request an API key under Settings > API on themoviedb.org, and add `tmdbApiKey=<key>` to `local.properties`, or paste it into DwellPlay's Settings under Film posters. Release APKs here ship without one.

**YouTube search (free, no card):** enable the YouTube Data API v3 in a Google Cloud project, create an API key restricted to that API, and add `youtubeApiKey=<key>` to `local.properties`, or paste it into DwellPlay's Settings. Google allows 100 searches a day; playing shared links doesn't count.

</details>

<details>
<summary><strong>Project structure</strong></summary>

```text
core/          plain Kotlin: media model, safety state machine, link parsing, the local-network
               rule, the Jellyfin and YouTube clients. No Android, so its tests run in seconds.
app/           the Android app: Compose screens, the Media3 player service, the
               YouTube embed, phone and folder sources, car detection.
docs/          architecture, the Android Auto route, testing, the images on this page.
tools/         icon geometry, build and install, demo data, the head unit preset.
```

| Tool | What it does |
|---|---|
| `tools/icon/mark.py` | Writes every icon and the in-app mark from the mark's geometry |
| `docs/readme/src/readme.js` | The pictures on this page: their layouts and the real captures they use, drawn by The Algothrim's README Kit |
| `tools/build-install.ps1` | Builds a flavor and installs it on a phone or emulator |
| `tools/demo-data.sh` | Test videos, a YouTube link, a stream and Jellyfin's demo server on an emulator |
| `tools/dhu/` | The Desktop Head Unit preset for the Curvv's screen, and a console to drive it |

</details>

## Known limits

- Tested on a Galaxy S24 Ultra with the Desktop Head Unit at four Indian head-unit sizes (`tools/dhu`: Curvv 1920x720, VW and Skoda 10-inch 1280x720, Maruti 9-inch 1280x720, 7-inch 800x480), and on emulators. Earlier builds have played in a real Curvv, Virtus GT and Nexon. The new look (0.5) has been checked at those four sizes on an emulator, not yet in a car.
- Android Auto greys out parked apps whenever it reads any speed, even in Park. DwellPlay can't change that; Android Auto decides it on the phone.
- Audio tracks the phone can't decode (DTS on most phones) are left out of the language picker.
- YouTube plays at its own size: zooming its player to fill the screen would hide YouTube's controls, which its terms don't allow.
- Android Auto's parked-app route is meant for games. Google is opening it to video apps, starting with Android 17 phones.
- YouTube search needs your own free key, and Google caps it at 100 searches a day.
- Not built yet: Plex and DLNA sources, DRM streams, voice search. The reasoning is in [docs/architecture.md](docs/architecture.md).

## Credits

Playback: AndroidX Media3 (Apache 2.0). Images: Coil (Apache 2.0). Networking: OkHttp (Apache 2.0). Icons: Material Icons path data (Apache 2.0). Film names and artwork: [TMDB](https://www.themoviedb.org). This product uses the TMDB API but is not endorsed or certified by TMDB. Jellyfin is a trademark of the Jellyfin project and YouTube of Google; DwellPlay is not affiliated with either.

The screenshots show official trailers from the Marvel Entertainment, Sony Pictures Entertainment, Netflix and DC YouTube channels. Those films, shows and their artwork belong to their owners.

## Licence

Copyright © 2026 Gaurav Kumar, [The Algothrim](https://thealgothrim.com). All rights reserved.

The code is public to read and learn from. It is not licensed for reuse. Third-party code keeps its own licence.

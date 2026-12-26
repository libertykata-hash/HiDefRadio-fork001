# HiDef Radio

![HiDef Radio: over-the-air FM and digital radio for RTL-SDR dongles](store/feature_graphic_1024x500.png)

A fork of HiDef Radio with FM-focused adjustments, for **RTL-SDR dongles** on Android and the Mac. Listen to **HD Radio™ (NRSC-5)** on FM and AM and to ordinary **analog FM and AM**, with a smooth blend between digital and analog, like a car radio.

> **Fork note:** This repository is a fork of HiDef Radio. Changes in this fork focus on FM behavior and reception—such as FM tuning, stereo/mono blending, RDS/RBDS handling, alignment, and related signal/audio details—while keeping the core shared engine and HD Radio capabilities intact.

On Android, plug the dongle into the phone with a USB-OTG adapter: no root, no computer, no internet connection needed. A dongle on another computer over your Wi-Fi works too. Everything you hear and see comes from the antenna: audio, station names, song titles, station logos and album art.

> **Status: 1.5.1 (fork).** Android: available on Google Play and as an APK on the Releases page. Mac: a beta, also on the Releases page.

<p>
  <img src="store/screenshots/1_hd_station_and_favorites.png" width="250" alt="An HD station with its logo, song title and the favorites strip">
  <img src="store/screenshots/3_analog_fm_with_rds.png" width="250" alt="Analog FM with the signal meter, stereo and RDS">
  <img src="store/screenshots/4_signal_details.png" width="250" alt="The signal details">
</p>

## HiDef Radio for Mac (beta)

<p>
  <img src="store/mac/1_now_playing.png" width="520" alt="HiDef Radio for Mac in dark mode: an HD station with album art, the favorites strip and the signal details">
  <img src="store/mac/2_light_compact.png" width="298" alt="HiDef Radio for Mac in light mode, the compact window without the signal details">
</p>

The same radio on the Mac: HD Radio and analog FM and AM from an RTL-SDR dongle, as a universal app (Apple silicon and Intel) for macOS 14 or later. **Download the 1.5.1 beta 1** from the Releases page. The beta is not signed with an Apple Developer ID, so macOS stops it the first time you open it: follow "The first open: Open Anyway" on that release page.

## Features

### What it receives

- **HD Radio on FM and AM**: HD1 and the extra programs (HD2 up to HD8), with a button for each program the station carries. On AM the **enhanced layer (P3)** is decoded too, for fuller sound on the stations that send it. AM needs a dongle that tunes AM: the RTL-SDR Blog V4 or V4L.
- **Analog FM in stereo** (with fork adjustments to FM handling), with a stereo-to-mono blend as the signal gets noisy, and **RDS / RBDS**: call letters, program type, RadioText, title and artist.
- **Analog AM** with a synchronous detector, and **C-QUAM AM stereo**.
- Band plans for the Americas, Europe and most of the world, Japan and Brazil.
- **Weather band (Americas only):** 162.400–162.550 MHz in 25 kHz steps, analog FM
  only (HD Radio and RDS off), with the nearest NOAA Weather Radio transmitter shown
  (WXL93, Worcester MA, on 162.550).

### The blend

- In **Auto** the analog sound starts right away. About ten seconds later the app has lined up the analog and the HD audio in time and loudness, and crossfades to HD without a skip or a jump in volume.
- The HD audio is decoded about 2.5 seconds ahead, so the blend fades back to analog *before* a dropout and returns once the HD is clean.
- It corrects the clock error of cheap dongles, and copes with stations whose analog and HD are processed very differently.
- **Digital only** and **Analog only** are there too. On a station without HD, Auto rests the HD search to save battery.

See `docs/how-the-blend-works.md` for a step-by-step explanation.

### For listening

- A "now playing" screen with a glowing VFD-style frequency display, station name, title and artist, album art and station logos.
- **Favorites** as a strip of logo tiles: drag to reorder, long-press to rename or delete, export and import as a text file.
- **Recording**: AAC audio, CU8 IQ samples, or both, into a folder you choose, with an optional gain log (a small .txt with every gain change and why).
- **Android:** plays in the background, with media controls in the notification, on the lock screen, and from headsets, Bluetooth and car radios. **Mac:** Now Playing in Control Center.
- Light, dark gray and true black themes. On a tablet or the Mac the signal details stay open beside the radio.

### For radio people

- **Signal details**: sync, MER per sideband, BER, bit rate, quieting, carrier level and offset, pilot and stereo, the RDS code, the analog/HD alignment, gain and overload.
- A **5-bar signal meter** for analog FM, based on quieting rather than carrier level.
- **Tuner gain**, automatic or manual. Auto picks the gain by the quality of the HD signal and remembers it for each station.
- A **speed test** and a **battery line**, to see what the decoders cost on your phone.
- A **built-in station list** from FCC data (the US, plus the Canadian and Mexican stations on file). Nothing is looked up online.
- A notice when the HD on a frequency belongs to **another station** than the analog you hear.

### The dongle somewhere else: rtl_tcp

On Android and the Mac, Settings → Source → **rtl_tcp server on the network**: the dongle sits on a PC or a Raspberry Pi running `rtl_tcp -a 0.0.0.0` (port 1234; for a V4 use the RTL-SDR Blog drivers), and the phone or Mac gets the samples over the network. No OTG cable, and the phone can charge while it plays. It needs a steady 24 Mbit/s, so use 5 GHz Wi-Fi or a server on a cable. rtl_tcp has no password, so keep it on your home network. A dongle plugged into the phone always comes first.

On Android 17 and later, allow **Nearby devices** when the app asks (or later in Apps > HiDef Radio > Permissions). Without it the server can't be reached.

On the Mac, macOS 15 and later ask once whether HiDef Radio may find devices on your **local network**: allow it for rtl_tcp.

If the app says "can't connect … (no answer)":
- the phone and the server must be on the same network (a guest Wi-Fi keeps devices apart);
- on Windows, the Wi-Fi must be a **Private** network and the firewall must let TCP port 1234 in;
- **a VPN on the phone** must be off, or allow LAN access.

### Private by design

No ads, no account, no tracking. The only network connection the app makes is to the rtl_tcp server you type in; with a USB dongle it opens none at all. Recordings go only into the folder you pick. See the privacy policy for details.

## What you need

- **An RTL-SDR dongle**, an antenna, and for a phone a USB-OTG adapter or cable. The RTL-SDR Blog V4 is the tested dongle; other R820T / R828D dongles should work on FM. **AM needs a V4 or V4L.** A dongle without a temperature-compensated crystal (TCXO) is fine: the app corrects its clock error.
- **Android:** a phone with USB host (OTG) support, 64-bit ARM, Android 8.0 or newer.
- **Mac:** macOS 14 or later, Apple silicon or Intel.
- **For HD Radio:** a station that broadcasts it. HD Radio is on the air in the United States, Canada and Mexico; elsewhere the app is an analog FM and AM radio with RDS.

Power: with the dongle on the phone, the phone draws about 530 mA with the screen off (roughly 12 % of the battery per hour), two thirds of it for the dongle. Over rtl_tcp it is about 190 mA.

## Get the app

**Android**, two ways. Pick one and stay with it: the Play version and the APK are signed with different keys, so Android treats them as two different apps. To switch, export your favorites (Settings → Storage), uninstall, install the other and import them.

- **Google Play**: installs and updates like any other app.
- **The APK**: get the newest `HiDefRadio-...apk` from the Releases page and open it on the phone. It is built from this source with nothing added. The signing certificate's SHA-256 is `0f7ba7ed4584a04293a2a76fd8b2cfd4ff83416f1c66f0647d30c329d5032117`.

**Mac**: see [HiDef Radio for Mac (beta)](#hidef-radio-for-mac-beta) above.

### Feedback

Tell me which phone or Mac and which dongle you use, and what works or doesn't: open an issue here, or write to hidefradioapp@yahoo.com.

## Building

All native libraries are built from source; their sources are in `core/external`, so nothing needs to be downloaded separately.

### Android

1. Install **Android Studio** with NDK **30.0.16248370**, CMake **3.22.1** and Android SDK platform **37**.
2. Clone this repository and open the folder in Android Studio.
3. **Build → Assemble Project**, then run it on your phone. Wireless debugging works well, since the phone's USB port is taken by the dongle.

- The debug build installs as a separate app, **HiDef Radio dev**, so it can sit next to a release install.
- A release build is signed only if a `keystore.properties` file with your own key is in the project's root folder (the four lines are described at the top of `app/build.gradle.kts`). Without it the release build is just not signed.
- The native code is built for 64-bit ARM only, as plain arm64-v8a with NEON.

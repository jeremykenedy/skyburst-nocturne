<p align="center">
    <picture>
        <source media="(prefers-color-scheme: dark)" srcset="art/banner-dark.svg">
        <source media="(prefers-color-scheme: light)" srcset="art/banner-light.svg">
        <img src="art/banner-light.svg" alt="Skyburst Nocturne, animated fireworks without tracking or analytics" width="800">
    </picture>
</p>

<p align="center">A continuously animated fireworks screensaver for Fire TV, Android TV, and Google TV.</p>

<p align="center"><strong><a href="https://github.com/jeremykenedy/fire-tv-toolkit#desktop-app">Install with Fire TV Toolkit</a></strong><br>Download Toolkit for macOS, Windows or Linux, connect your TV and open <a href="https://github.com/jeremykenedy/fire-tv-toolkit/blob/main/docs/DESKTOP.md#install-all-screensavers">Screensavers</a>.</p>

<p align="center">
    <a href="https://github.com/jeremykenedy/skyburst-nocturne/releases"><img src="https://img.shields.io/github/v/release/jeremykenedy/skyburst-nocturne?label=latest%20release" alt="Latest release"></a>
    <a href="https://github.com/jeremykenedy/skyburst-nocturne/releases"><img src="https://img.shields.io/github/downloads/jeremykenedy/skyburst-nocturne/total" alt="GitHub release downloads"></a>
    <a href="LICENSE"><img src="https://img.shields.io/badge/License-Apache--2.0-blue.svg" alt="Apache 2.0 license"></a>
    <a href="https://github.com/jeremykenedy"><img src="https://img.shields.io/github/followers/jeremykenedy?label=Follow&style=social" alt="Follow on GitHub"></a>
    <a href="https://github.com/jeremykenedy/skyburst-nocturne" title="Open the repository and click Star"><img src="https://img.shields.io/badge/Star-this%20repo-yellow?logo=github&style=social" alt="Star this repository"></a>
    <a href="https://github.com/sponsors/jeremykenedy"><img src="https://img.shields.io/badge/Sponsor-jeremykenedy-EA4AAA?logo=githubsponsors&logoColor=white" alt="Sponsor"></a>
</p>

Show some love by starring this repository on GitHub.

## Table of contents

- [Privacy](#privacy)
- [Features](#features)
- [Requirements](#requirements)
- [Installation](#installation)
- [Configuration](#configuration)
- [Screenshots](#screenshots)
- [Fire TV Toolkit](#fire-tv-toolkit)
- [Building and testing](#building-and-testing)
- [Documentation](#documentation)
- [Release notes](#release-notes)
- [License](#license)

## Privacy

The app requests no network permission and makes no network requests. It contains no ads, analytics, telemetry, crash reporting, tracking, or reporting code. Settings remain on the device. The optional installer contacts GitHub only when you ask it to download a release and checksum; those requests contain no TV or usage data.

## Features

| Feature | What it does | Guide |
| --- | --- | --- |
| Fireworks | Rockets launch into six shell patterns with depth, gravity, drag and cooling embers. | [Configuration](docs/CONFIGURATION.md) |
| Smoke and reflections | Smoke drifts in the wind and lights up when nearby shells burst. Water reflects the display. | [Scene controls](docs/CONFIGURATION.md) |
| Display options | Set spark detail, trail length, choreography, backdrop, resolution and frame rate. | [Configuration](docs/CONFIGURATION.md) |
| Remote controls | Preview the display and save visual choices with the remote or a host settings picker. | [Settings provider](docs/CONFIGURATION.md) |
| Local rendering | The scene renders continuously on the GPU. Settings stay on the TV. | [Architecture](docs/ARCHITECTURE.md) |

## Requirements

- Android 6.0 (API 23) or newer with DreamService and OpenGL ES 2.0 support.
- Android SDK platform 36 and build-tools 36.0.0 to build from source.
- ADB for computer-based installation.

Emulator verification and physical device limitations are recorded in [device verification](docs/VERIFICATION.md). Fire TV, Android TV, and Google TV device coverage remains subject to the exact hardware and firmware tested.

## Installation

Connect the device to the same network as your computer, enable ADB debugging, then run:

```bash
python3 install.py --serial TV_IP:5555
```

The installer downloads the latest signed release from this repository, checks its SHA-256 file, and installs or updates the app. Select **Skyburst Nocturne** in the device's screensaver or ambient display settings. To remove it, run `python3 install.py --serial TV_IP:5555 --uninstall` and confirm the prompt. Local APK and unattended install instructions are in [installation and removal](docs/INSTALLATION.md).

## Configuration

Open **Skyburst Nocturne** from the device launcher. The settings apply when the next preview or screensaver session starts.

Choose the display frequency, shell size, speed, star density, palette and brightness. Additional controls select shell patterns, spark detail, smoke, trails, wind, gravity, backdrop, reflections, glow, choreography, resolution and frame rate. Each choice includes Random. See [configuration and the settings provider](docs/CONFIGURATION.md) for defaults and options.

## Screenshots

[![Skyburst Nocturne 1.1.0 with continuous gold and cyan ember trails above a reflecting lake](art/screenshots/fireworks-1.1.0-google-tv-1920.png)](docs/SCREENSHOTS.md)

Captured from the running 1.1.0 preview on Google TV API 34. [See the display and settings](docs/SCREENSHOTS.md) and [verification limits](docs/VERIFICATION.md).

## Fire TV Toolkit

[Fire TV Toolkit](https://github.com/jeremykenedy/fire-tv-toolkit) provides guided screensaver installation, updates, activation, sleep and screensaver timers, and supported settings protection. Clone and set it up on your computer:

```bash
git clone https://github.com/jeremykenedy/fire-tv-toolkit.git
cd fire-tv-toolkit
node setup.js
```

Once Skyburst Nocturne is in Toolkit's reviewed catalog, install it and select it with:

```bash
firetv-screensavers --install=skyburst-nocturne --yes
screensaver --set=skyburst-nocturne
```

Use the same install command to update the signed package while keeping its saved settings. Remove it with:

```bash
firetv-screensavers --uninstall=skyburst-nocturne --yes --force
```

Toolkit manages device timers and its supported settings protections. Skyburst Nocturne keeps its visual options locally. The screensaver must be added to Toolkit's reviewed catalog before these commands are available.

## Building and testing

```bash
bash build.sh
bash test.sh
```

The build signs a local APK with a project-specific key stored outside the repository under `~/.android/`. Keep the key and its password backed up for future signed upgrades. See [building](docs/BUILDING.md), [testing](docs/TESTING.md), and [architecture](docs/ARCHITECTURE.md).

## Documentation

- [Installation and removal](docs/INSTALLATION.md)
- [Configuration and host settings](docs/CONFIGURATION.md)
- [Building from source](docs/BUILDING.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Testing](docs/TESTING.md)
- [Screenshot gallery](docs/SCREENSHOTS.md)
- [Device verification](docs/VERIFICATION.md)
- [Troubleshooting](docs/TROUBLESHOOTING.md)
- [Release process](docs/RELEASING.md)

## Release notes

- [Version 1.1.0](docs/releases/v1.1.0.md)

- [Version 1.0.0](docs/releases/v1.0.0.md)
- [Changelog](CHANGELOG.md)

## License

Skyburst Nocturne is licensed under the [Apache License, Version 2.0](LICENSE). See [NOTICE](NOTICE) for project notices.

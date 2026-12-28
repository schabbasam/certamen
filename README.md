# certamen

An Android app and small command line tool for Hackatime.

<p align="center">
  <img src="screenshots/banner.png" alt="certamen Android app screenshots" width="100%">
</p>

## Features

**Command line tool**
Actually it is just meant to be a test for the :hackatime module.
- `today`: shows your tracked time for today
- `board`: shows today's leaderboard and your position (add a user id to compare with a friend)

<p align="center">
  <img src="screenshots/cli.png" alt="certamen command line tool" width="60%">
</p>

**Android app**
This is the main part of the project. There are 4 main features:
- Board: daily and weekly leaderboard, with search and friends-only filter
- Friends: add friends to compare their time with yours
- Profile and persons: quick overview of your or someone else's stats
- Today widget: a home screen widget

<p align="center">
  <img src="screenshots/widgets.png" alt="certamen home screen widget" width="30%">
</p>

## Requirements

- Java 21 or newer
- A Hackatime API key

## Builds

The builds are on the [Releases](https://github.com/schabbasam/certamen/releases) page. GitHub Actions creates them when a version tag (`v*`) is pushed. You can also download workflow artifacts from the Actions tab.

| File | What it is |
| --- | --- |
| `certamen-linux.zip` | Command line tool for Linux |
| `certamen-macos.zip` | Command line tool for macOS |
| `certamen-windows.zip` | Command line tool for Windows |
| `certamen-android.apk` | Android app (debug build) |

### Run the CLI from a release

Each zip contains `bin/cli`, `bin/cli.bat`, `lib/` and the other files. Unzip the whole folder. Do not move the script away from `lib/`.

**Linux**

```bash
unzip certamen-linux.zip -d certamen
chmod +x certamen/bin/cli
export HACKATIME_API_KEY=your_key
./certamen/bin/cli today
```

**macOS**

```bash
unzip certamen-macos.zip -d certamen
xattr -dr com.apple.quarantine certamen
chmod +x certamen/bin/cli
export HACKATIME_API_KEY=your_key
./certamen/bin/cli today
```

macOS puts a quarantine flag on downloaded files and blocks unsigned programs. `xattr -dr com.apple.quarantine certamen` removes the flag from the unzipped folder. `chmod +x certamen/bin/cli` makes the CLI executable. If `xattr` says "No such xattr", the flag is already gone.

**Windows (PowerShell)**

```powershell
Expand-Archive certamen-windows.zip -DestinationPath certamen
$env:HACKATIME_API_KEY = "your_key"
.\certamen\bin\cli.bat today
```

### Install the Android app

1. Download `certamen-android.apk` and copy it to your phone.
2. Open the file on your phone. When Android asks, allow your browser or file manager to install unknown apps.
3. Install the app and open it.
4. Enter your Hackatime API key.
5. Open Profile and tap "Refresh widget data".
6. Long-press an empty spot on the home screen, open Widgets, find certamen and add "certamen · Today".

The APK is a debug build. It is not signed for the Play Store. Android can show a warning about an unknown app during the install.

## Set your key

The tool reads your key from the `HACKATIME_API_KEY` environment variable. It never reads a key from a file.

Here are the instructions (for bash shell):
- Linux & macOS: `export HACKATIME_API_KEY=your_key`
- Windows PowerShell: `$env:HACKATIME_API_KEY = "your_key"`

If the variable is empty, the program stops.

## Commands

Right now, there are only two commands:
- `today`: shows your today's tracked time
- `board`: today's top 10 global leaderboard with your position

You can also add a user id to compare with a friend.
The program tells you if they are ahead or behind you.

## Build from source

You need JDK 21. For the Android app you also need the Android SDK.

- CLI: `./gradlew :cli:installDist` (Windows: `.\gradlew.bat :cli:installDist`)
  The executable is at `cli/build/install/cli/bin/cli` (Windows: `cli\build\install\cli\bin\cli.bat`).
- Android app: `./gradlew :app:assembleDebug` (Windows: `.\gradlew.bat :app:assembleDebug`)
  The APK is at `app/build/outputs/apk/debug/app-debug.apk`.

## Why I am developing this app

- I want a nice and convenient app on my phone with homescreen widgets
- push notifications if Bastien overtakes me or if my position in the leaderboard drops
- to learn and get familiar with native Android app development with Kotlin and Jetpack Compose

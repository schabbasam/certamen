
# certamen

For now it is a small command line tool for Hackatime.
It shows your coding time for today and today's leaderboard.

![cli tool screenshot](screenshot.png)

## Features

This project is supposed to be an android app, but right now I only managed to write the backend.
The internal `:hackatime` module is very thoroughly written and pretty much gets all relevant information.
Since the foundation is set, all thats left is the UI for the android app.

## Requirements

- Java 21 or newer
- A Hackatime API key

## Builds

The builds for all three major operating systems can be found in the [Releases](https://github.com/schabbasam/certamen/releases) page.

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

You need a JDK.
Just run gradlew with `:cli:installDist`
The executable is at `cli/build/install/cli/bin/cli`

## Why I am developing this app
- I want a nice and convenient app on my phone with homescreen widgets (coming soon)
- push notifications if Bastien overtakes me or if my position in the leaderboard drops
- to learn and get familiar with native Android app development with Kotlin and Jetpack Compose

# Tactical Movement

A Fabric mod for Minecraft 1.21.6 that adds deliberate, cover-driven movement
for tactical PvP: sprint leaning, a three-stage stance system, contextual
vaulting and weighted acceleration.

## Requirements

- JDK 21
- Gradle 8.14 (needed once, to create the wrapper)
- Minecraft 1.21.6, Fabric Loader 0.16.14+, Fabric API 0.127.1+1.21.6

## Build

    gradle wrapper --gradle-version 8.14
    ./gradlew build

The remapped jar lands in build/libs/ and is the file players install.
Use the -sources jar only for development.

## Run

    ./gradlew runClient
    ./gradlew runServer

## Configure

config/tacticalmovement.json is written on first launch.
Reload it with /tacticalreload (client) or /tactical reload (server, op level 2).

## Licence

MIT. Original code; no assets or content from any commercial game.

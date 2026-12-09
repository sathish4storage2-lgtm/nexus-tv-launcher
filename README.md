# Nexus TV Launcher

A privacy-first Android TV / Google TV launcher with an original visual language inspired by clear Pixel-like hierarchy, polished motion, and the direct simplicity of classic Nokia devices.

## Current MVP

- Petrol-blue gradient background with restrained frosted surfaces
- Moderate rounded corners and a soft mint spotlight on remote focus
- Discovers TV-launchable apps and displays their installed app icons
- D-pad-first app navigation and app launching
- No Internet permission, ad SDKs, analytics SDKs, or sponsored launcher tiles
- No account requirement or remote telemetry

## Privacy boundaries

Nexus itself does not send analytics or telemetry. A launcher cannot guarantee that other installed apps or the TV firmware do not collect data, show ads, or open promotional screens. This MVP does not silently inspect or block third-party app traffic. Optional system/network filtering would need to be separately disclosed, opt-in, and tested per device.

## Build

Requirements: Android Studio with Android SDK 35 and JDK 17. Open the repository in Android Studio, sync Gradle, and run the `app` module on an Android TV emulator or device.

This is an independent project and is not affiliated with Google, Apple, or Nokia.

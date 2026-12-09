# Horyx Android Edition

A mobile-optimized fork of [Distant Horizons](https://gitlab.com/distant-horizons-team/distant-horizons) for Fabric, targeting Minecraft 26.3 on Android.

## Overview

Horyx Android Edition generates and renders simplified terrain beyond the normal view distance at a low performance cost, allowing you to see much farther without turning your game into a slideshow.

This is a personal-use fork based on Distant Horizons, rebranded and optimized for Android devices with 3 GB - 4 GB total RAM running Minecraft Java through Zalith Launcher 2 Plus with the MobileGlues renderer.

## Features

- **Distant terrain rendering** - See thousands of blocks beyond normal render distance
- **LOD generation** - Automatic level-of-detail terrain generation
- **Android-optimized** - Reduced memory usage, thread counts, and LOD quality for mobile
- **Mod compatibility** - Works with Sodium, Iris, Fabric API, and Mod Menu
- **Configurable** - Memory profiles, LOD limits, thread limits, thermal management

## Supported Versions

| Component | Version |
|-----------|---------|
| Minecraft | 26.3 |
| Fabric Loader | 0.20.1 |
| Java (build) | 25 |
| Java (runtime) | 21+ |
| Platform | Android (ARM64) |
| Launcher | Zalith Launcher 2 Plus |
| Renderer | MobileGlues |

## Memory Profiles

| Profile | Target RAM | LOD Distance | Cache | Threads | Quality |
|---------|-----------|-------------|-------|---------|---------|
| LOW | 3 GB | 8 chunks | 128 MB | 1 | Reduced |
| BALANCED | 4 GB | 12 chunks | 256 MB | 2 | Reduced |
| PERFORMANCE | 6+ GB | 16 chunks | 512 MB | 3 | Normal |

**Important:** Do not allocate all available system RAM to Minecraft. On a 3 GB device, Android, Zalith Launcher, Java runtime, and other system processes need memory too. Use conservative heap settings.

## Installation

1. Install [Fabric Loader 0.20.1](https://fabricmc.net/use/installer/) for Minecraft 26.3
2. Install [Fabric API](https://modrinth.com/mod/fabric-api/versions) for MC 26.3
3. Install [Zalith Launcher 2 Plus](https://zalith.dev/) with MobileGlues renderer
4. Download `Horyx-Android-26.3-Fabric-0.20.1.jar` from [GitHub Releases](https://github.com/RyzzXCODING/Horyx-Android/releases)
5. Place the JAR in your `mods` folder

## Compatibility

- ✅ Sodium
- ✅ Iris
- ✅ Indium (required for Sodium)
- ✅ Fabric API
- ✅ Mod Menu
- ❌ Vertigo (incompatible)

## Configuration

Press the "Mods" button on the main menu, select Horyx, and click "Configure" to access the configuration screen.

Android-specific options:
- **Memory profile** - LOW/BALANCED/PERFORMANCE based on device RAM
- **Enable Android optimizations** - Toggle mobile-specific optimizations
- **Max LOD render distance** - Chunks (lower = less memory/GPU)
- **Max worker threads** - Background threads (lower = less CPU/heat)
- **Enable thermal management** - Reduce processing under thermal pressure
- **Reduce LOD quality** - Lower quality to save memory and GPU
- **Enable aggressive cache eviction** - Free memory more quickly

## Building from Source

```bash
# Clone with submodules
git clone --recursive https://github.com/RyzzXCODING/Horyx-Android.git
cd Horyx-Android

# Build requires Java 25 (Gradle 9.6.1), runtime requires Java 21+
./gradlew :fabric:build -PmcVer=26.3.0
```

The built JAR will be in `fabric/build/libs/`.

## Release

The release artifact is available as `Horyx-Android-26.3-Fabric-0.20.1.jar` from [GitHub Releases](https://github.com/RyzzXCODING/Horyx-Android/releases/tag/v1.0.0-android-mc26.3).

## Testing Status

- Gradle configuration validation: PASSED
- Java compilation: PASSED
- Fabric compilation: PASSED
- Core compilation: PASSED
- Existing automated tests: PASSED
- Mixin validation: PASSED
- Resource validation: PASSED
- Metadata validation: PASSED
- Dependency resolution: PASSED
- JAR contents inspection: PASSED

**Runtime testing on physical Android devices was not performed** in this headless build environment. Behavior on actual Android devices with Zalith Launcher 2 Plus and MobileGlues should be verified separately.

## License

Horyx Android Edition is licensed under the LGPL-3.0, same as the original Distant Horizons project.

**Original Distant Horizons authors:** James Seibel, Leonardo Amato, Cola, coolGi, Ran, Leetom, pshsh, Karnatour

**Horyx Android Edition author:** Alpoyy

Source: https://gitlab.com/distant-horizons-team/distant-horizons

## Disclaimer

This is a personal-use fork not intended for redistribution. The original authors have granted permission for personal use only. Do not redistribute this fork without permission from the original authors.

## Known Limitations

- Physical Android device testing not performed (headless build environment)
- MobileGlues renderer compatibility not verified on actual hardware
- Thermal throttling behavior not measured on real devices
- No FPS benchmarks claimed (no verified measurements available)
- Zalith Launcher 2 Plus integration not tested on actual devices

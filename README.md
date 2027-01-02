# FNAF MW — Breaking Lights

A NeoForge addon for Five Nights at Freddy's: Management Wanted.

## Target environment

- Minecraft: 1.21.1
- Mod loader: NeoForge 21.1.x
- Java: 21
- Original mod dependency: FNAF: Management Wanted Public Alpha 1.0.0-snapshot-2

## Current implementation

- Broken Elevator Light positions are stored in per-dimension SavedData.
- Broken state and each light's selected malfunction mode survive world saves and restarts.
- Left-click an Elevator Light to select that exact lamp. The click is intercepted, so it does not break the block.
- Press **B** to open the Breaking Lights Control Panel for the selected lamp. The key can be rebound in Minecraft's Controls menu.
- Choose one of four modes. The selected mode is sent with that lamp's block position and applied only to that lamp.
- Selecting a mode starts the malfunction immediately. Selecting another mode for an already broken lamp changes only that lamp's malfunction.
- Sneak + right-click an already broken light with the original Fazwrench to repair it.
- Repair restores the original LIT and POWERED block-state values.
- Flicker processing only checks already-loaded chunks.

### Malfunction modes

| Mode | Behaviour |
| --- | --- |
| Unstable lighting | Random flicker intervals |
| Slow flicker | Longer, irregular on/off intervals |
| Rapid flicker | Short, rapid on/off intervals |
| Complete outage | Light remains off until repaired |

Operators can use /breakinglights debug_break <x> <y> <z> to test the default flicker mode; the command requires permission level 2.

## Original mod API inspection

The original JAR was inspected locally. Confirmed identifiers:

- Mod ID: fnafmw
- Elevator Light: fnafmw:elevator_light
- MWBlocks.ELEVATOR_LIGHT
- BaseLightBlock with POWERED and LIT state properties
- MWItems.FAZWRENCH and FazwrenchItem

## Local development dependency

The original mod JAR is not included in this repository. This avoids redistributing a third-party mod without permission.

Create a libs folder in the project root and copy your legally obtained original file there with this exact name:

libs/fnafmw-alpha-1.0.0-snapshot-2.jar

The Gradle build uses that file for compilation and the development runtime. The original mod and all its required dependencies must also be installed in the Minecraft instance used to run the addon.

## Build

On Windows, run this from the project root in PowerShell:

```powershell
.\\gradlew.bat build
```

The built addon JAR will be in build/libs/.

## Development status

Per-lamp selection and server-side validation are implemented in the source. This stage still needs a fresh build and in-game testing.

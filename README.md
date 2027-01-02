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
- Press **B** to open the Breaking Lights Control Panel. The key can be rebound in Minecraft's Controls menu.
- Choose one of four modes. The selection is sent to the server and applies to the next Elevator Light you interact with.
- Sneak + right-click an Elevator Light with the original Fazwrench to apply the selected mode.
- Sneak + right-click an already broken light with the Fazwrench to repair it.
- Repair restores the original LIT and POWERED block-state values.
- Flicker processing only checks already-loaded chunks.

### Malfunction modes

| Mode | Behaviour |
| --- | --- |
| Unstable lighting | Random flicker intervals |
| Slow flicker | Longer, irregular on/off intervals |
| Rapid flicker | Short, rapid on/off intervals |
| Complete outage | Light remains off until repaired |

The menu currently remembers the selected mode for the current client session; the server also stores the selection on the player while connected. Individual broken-light modes are saved with the world.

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

The B-key menu, mode-selection payload, server-side selection storage, and per-light malfunction modes have been added. Build and in-game testing of this new stage are still required.

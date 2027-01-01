# FNAF MW — Breaking Lights

A NeoForge addon mod for Five Nights at Freddy's: Management Wanted.

## Target environment

- Minecraft: 1.21.1
- Mod loader: NeoForge 21.1.x
- Java: 21
- Original mod dependency: FNAF: Management Wanted Public Alpha 1.0.0-snapshot-2

## Current implementation

- Broken Elevator Light positions are stored in per-dimension `SavedData`.
- Broken state survives world saves, server restarts, and rejoining a world.
- Lights that were on when marked broken flicker at randomized intervals.
- Sneak + right-click with the original Fazwrench repairs a broken Elevator Light.
- Repair restores the original `LIT` and `POWERED` block-state values.
- Flicker processing only checks already-loaded chunks.

The damage-state API is `BrokenLightsData.markBroken(ServerLevel, BlockPos)`. A gameplay trigger for that API has not been connected yet.

## Original mod API inspection

The supplied original JAR was inspected locally. Confirmed identifiers and classes:

- Mod ID: `fnafmw`
- Elevator Light registry path: `fnafmw:elevator_light`
- Registry holder: `net.ovdr.fnafmw.registry.MWBlocks.ELEVATOR_LIGHT`
- Light base class: `net.ovdr.fnafmw.level.block.BaseLightBlock`
- Existing light state properties: `BaseLightBlock.POWERED` and `BaseLightBlock.LIT`
- Fazwrench registry holder: `net.ovdr.fnafmw.registry.MWItems.FAZWRENCH`
- Fazwrench implementation: `net.ovdr.fnafmw.level.item.FazwrenchItem`
- Elevator Light is constructed as a `HorizontalLightBlock` and has a block entity.

## Local development dependency

The original mod JAR is not included in this repository. This avoids redistributing a third-party mod without permission.

Create a `libs` folder in the project root and copy your legally obtained original file there with this exact name:

`libs/fnafmw-alpha-1.0.0-snapshot-2.jar`

The Gradle build uses that file as a compile-only dependency. The original mod must also be installed in the Minecraft instance used to run the addon.

## Development status

Project skeleton and the persistent damaged-light lifecycle are implemented. The gameplay damage trigger, Gradle wrapper, compilation, and in-game compatibility testing remain outstanding.

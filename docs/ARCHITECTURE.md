# Architecture

Skyburst Nocturne uses an OpenGL ES 2.0 surface shared by the preview and DreamService. The surface requests frames at the selected 24, 30 or 60 fps while active and pauses its GL thread when stopped.

`FireworksSimulation` runs on the render thread. It advances rockets, sparks and smoke in steps of at most 1/60 second, with drag, gravity, wind, varied shell geometry and secondary crackles. A delayed frame can advance at most 100 ms before speed scaling. Pools are fixed at 4,096 sparks, 96 smoke puffs and 12 rockets. Old entries can be replaced at capacity, so dense displays remain bounded.

`FireworksRenderer` projects the three dimensional particle positions onto the screen. Additive sprites form continuous curved ember streaks with bright heads and soft optical halos. Ember color shifts as the spark ages. Alpha blended smoke billboards use procedural density and nearby burst lighting. A separate sky shader draws stars, mountain or coast silhouettes and moving water with colored reflections. These are rendering approximations. There is no video or photographic background asset.

`FireworksOptions` retains the original seven settings. `FireworksSettings` defines twelve added enum choices shared by the menu and provider. `FireworksLook` resolves their defaults and per session random choices. The schema keeps its v1 cursor shape, and its settings endpoint continues to accept updates to individual visual preferences.

The app has no network permission, external runtime library, analytics client or bundled footage. Native shader compilation, appearance and sustained frame rates must be verified on the target TV before release. Host simulation tests establish numerical and progression behavior only.

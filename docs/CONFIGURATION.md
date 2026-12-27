# Configuration

Open Skyburst Nocturne from the device app list and use the D-pad to choose a setting. Changes apply the next time the preview or screensaver starts. Each visual choice includes Random. Randomize All resolves the settings again at each session start.

| Provider key | Options | Default | Effect |
| --- | --- | --- | --- |
| `density` | `sparse`, `balanced`, `dense`, `packed`, `random` | `balanced` | Number of background stars. |
| `motion` | `slow`, `natural`, `fast`, `random` | `natural` | Animation speed for launch and falling spark trails. |
| `rate` | `quiet`, `steady`, `festival`, `random` | `steady` | Average spacing between launches. Bursts may overlap. |
| `size` | `fine`, `natural`, `grand`, `random` | `natural` | Burst radius and launch trail scale. |
| `palette` | `aurora`, `ember`, `tropical`, `random` | `aurora` | Firework color family. |
| `brightness` | `night`, `dusk`, `bright`, `random` | `dusk` | Star and firework luminance. |
| `shell` | `mixed`, `peony`, `chrysanthemum`, `willow`, `palm`, `ring`, `crackle`, `random` | `mixed` | Select shell geometry or vary it between launches. |
| `sparks` | `light`, `rich`, `dense`, `random` | `rich` | 160, 300 or 480 sparks in each shell before secondary crackles. |
| `smoke` | `off`, `light`, `natural`, `heavy`, `random` | `natural` | Control drifting smoke. Nearby bursts illuminate it. |
| `trails` | `short`, `long`, `lingering`, `random` | `long` | Tail duration behind the falling embers. |
| `wind` | `still`, `breeze`, `left`, `right`, `random` | `breeze` | Drift direction for sparks and smoke. |
| `gravity` | `light`, `natural`, `heavy`, `random` | `natural` | Downward acceleration after a shell bursts. |
| `backdrop` | `sky`, `lake`, `coast`, `random` | `lake` | Open sky, mountain lake or coastal water. |
| `reflections` | `off`, `natural`, `bright`, `random` | `natural` | Water reflection intensity. Applies to Lake and Coast. |
| `bloom` | `soft`, `natural`, `bright`, `random` | `natural` | Spark halo size. |
| `show` | `solo`, `varied`, `salvos`, `random` | `varied` | Individual shells, occasional groups, or successive salvos. |
| `quality` | `efficient`, `balanced`, `high`, `random` | `high` | Render at up to 960, 1280 or 1920 pixels wide, preserving aspect ratio. |
| `fps` | `24`, `30`, `60`, `random` | `30` | Requested animation frame rate. Actual performance depends on the TV. |
| `randomize_all` | `true`, `false` | `false` | Resolve all visual choices for each session. |

The app exposes the versioned settings provider at `content://com.jeremykenedy.skyburstnocturne.settings/schema` and `/settings`. The schema cursor contains `key`, `title`, `type`, `default`, `choices`, and `randomAllowed`. The settings cursor contains the saved key/value pairs. A host can update one setting by writing `key` and `value` to `/settings`; unsupported keys or values are rejected. Settings are local and this provider exposes only the app's visual preferences.

Random choices are resolved when a session begins and are not written back to the saved preferences. Brightness and density do not change dynamically until the next session.


## Upgrade and performance

Saved keys from version 1.0.0 retain their values. New controls use the defaults above until you change them. Randomized values are resolved for each new preview or dream session without rewriting your saved selections.

High resolution requests a 1920 pixel wide surface when the device supplies that space. It does not claim 4K output. If your TV struggles, choose Balanced or Efficient, reduce Spark detail and Smoke density, and keep 24 or 30 fps. The renderer caps its particle pools and clamps catchup after a pause. The default display continues indefinitely with new trajectories.

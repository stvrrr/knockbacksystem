# ComboCore

ComboCore is a production-ready Paper/Purpur plugin designed to deliver smooth, combo-friendly PvP with customizable knockback, modern combat tuning, and beginner-friendly configuration.

## Features

- Full custom knockback system with horizontal/vertical adjustments
- Sprint knockback, air knockback, friction, randomization, and velocity caps
- Optional attack cooldown remover or reducer
- Optional shield disabling and sweep attack compatibility
- Custom crit damage modifier, hit delay, and no-damage ticks
- Live profile switching per world
- Debug logging and velocity diagnostics
- Minimal performance overhead for arenas and high player counts
- Compatible with Paper 1.26+ and Purpur
- Designed to avoid conflicts with ViaVersion, ProtocolLib, EssentialsX

## Project layout

```
com.combocore
├── commands
├── config
├── combat
├── kb
├── listeners
├── profiles
├── util
```

## Build and install

### Option 0: Use the ready-made jar (no Gradle required)

1. Download `dist/ComboCore-1.0.0.jar` directly from this repository.
2. Place it into your server `plugins/` folder.
3. Start or restart your Paper/Purpur server.

### Option 1: Build with system Gradle

1. Open a terminal in the project root.
2. Run:
   - `gradle clean build --no-daemon`
3. Copy the generated jar from `build/libs/ComboCore-1.0.0.jar` to your server `plugins/` folder.
4. Start or restart your Paper/Purpur server.

### Option 2: Import into IntelliJ

1. Open IntelliJ IDEA.
2. Select `Open` and choose the `/workspaces/knockbacksystem` folder.
3. Allow IntelliJ to import the Gradle project.
4. Build with `Build > Build Artifacts` or run `gradle clean build` in the terminal.

### Place the jar

- Drop `ComboCore-1.0.0.jar` into `server/plugins/`
- Start or restart the server
- The plugin creates `plugins/ComboCore/` with `config.yml`, `messages.yml`, and `profiles.yml`

## Configuration files

- `plugins/ComboCore/config.yml` - main plugin settings and world profile mapping
- `plugins/ComboCore/messages.yml` - customizable text and prefixes
- `plugins/ComboCore/profiles.yml` - profile definitions for knockback and combat behavior

## Example server.properties tweaks

Use these settings for smoother combat performance:

```properties
view-distance=8
simulation-distance=8
entity-activation-range=32
max-tick-time=60000
minecart-spawn-radius=8
player-idle-timeout=0
enable-command-block=false
```

## Recommended Purpur settings

In `purpur.yml`, these options help preserve smooth PvP behavior:

```yaml
use-faster-eigencraftredstone: true
disable-explosion-knockback: false
use-faster-casting: true
async-chunks: false
show-coords-in-tablist: false
```

## Commands

- `/combocore reload` - Reload plugin configuration and profiles
- `/combocore profile <name>` - Change the active profile for your current world
- `/combocore info` - Display plugin version and quick info
- `/combocore testkb` - Apply a test knockback to yourself

## Permissions

- `combocore.admin` - Full admin access to ComboCore
- `combocore.reload` - Reload configuration
- `combocore.profile` - Switch active profile
- `combocore.testkb` - Run knockback tests
- `combocore.debug` - Use debug diagnostics

## Example config

### `config.yml`

```yaml
debug: false
default-profile: combo
use-world-settings: true
worlds:
  world:
    profile: combo
permissions:
  reload: combocore.reload
  profile: combocore.profile
  admin: combocore.admin
  testkb: combocore.testkb
```

### `profiles.yml`

```yaml
profiles:
  combo:
    enabled: true
    display-name: Combo
    knockback:
      horizontal: 0.35
      vertical: 0.155
      sprint-multiplier: 1.12
      air-multiplier: 1.00
      friction: 0.98
      randomization: false
      random-fraction: 0.02
      velocity-cap: 1.25
      extra-combo: true
      max-vertical: 0.24
    combat:
      attack-cooldown: false
      cooldown-reduction: 0.45
      shield-disabled: true
      sweep-disabled: true
      crit-modifier: 0.92
      hit-delay: 0
      no-damage-ticks: 2
      modern-combat: true
```

## Troubleshooting

- If the plugin fails to load, check your server console for errors and verify `plugins/ComboCore/plugin.yml` exists.
- If profiles do not apply, confirm `profiles.yml` contains the active profile name.
- If knockback appears too strong or weak, adjust `horizontal`, `vertical`, `air-multiplier`, and `friction` values.
- Enable `debug: true` in `config.yml` to print debug logs for velocity and combat events.
- Use a 1.26.x Paper or Purpur build for best compatibility.

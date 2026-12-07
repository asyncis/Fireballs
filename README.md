# Fireballs

Configurable fireball knockback for Spigot servers.

## Features

- Directional knockback and configurable damage
- Configurable block breaking and temporary fire
- Optional MBedwars special-item cooldowns, throw effects, and teammate protection

## Compatibility

MBedwars is **not required** to run the plugin. In standalone mode, Fireballs adjusts Bukkit Fireball projectiles from vanilla sources or other plugins; it does not add a fireball item.

With MBedwars installed, its special Fireball item also uses the configured cooldown and throw effects, and arena teammates are protected from friendly fire.

## Install

1. Copy `target/fireballs-2.1.0.jar` into the server's `plugins` folder.
2. Restart the server.
3. Edit `plugins/Fireballs/config.yml` to tune the settings.

The server must be Spigot/Paper API 1.8.8-compatible. For MBedwars integration when building, the project includes its API JAR in `libs/`.

## Command

`/fireballs reload` (alias: `/kb reload`) reloads the config. Requires `fireballs.admin` or the legacy `FBknockback.admin` permission; both default to operators.
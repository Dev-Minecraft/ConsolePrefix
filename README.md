# ConsolePrefix

ConsolePrefix is a lightweight Paper plugin for formatted, role-aware server announcements.

## Features
- Separate configurable prefixes for server and plugin announcements: `[NIGHTMARE]` and `[NIGHTMARE-PLUGIN]`.
- Owner, Admin, Staff, Player and Console prefix presets.
- MiniMessage formatting and gradients.
- Commands work from both the in-game console and authorized players.
- Edit prefixes in-game or from console, then save them to config.
- Native server console logs are not intercepted or rewritten.

## Commands
- `/cp help`
- `/cp info`
- `/cp prefix [role]`
- `/cp setprefix <role> <prefix>`
- `/cp as <server|plugin|owner|admin|staff|player|console> <message>`
- `/cp reload`

Examples:
```
cp as server <red>Server maintenance in 10 minutes.
cp as plugin <light_purple>NightmareLink connected.
cp setprefix owner <gradient:#ff3333:#ff8800>[OWNER]</gradient>
```

## Permissions
- `consoleprefix.admin`: reload and edit prefixes; also bypasses the player-broadcast toggle.
- `consoleprefix.use`: send prefixed announcements.
- `consoleprefix.role.owner`, `consoleprefix.role.admin`, `consoleprefix.role.staff`: reserved role permissions.

## Installation
Download the JAR from GitHub Actions artifacts or Releases, put it in the server's `plugins` folder, then restart.

## Build
Requires Java 17 and Maven:
```bash
mvn clean package
```

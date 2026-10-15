# PoaSK

A Paper Skript addon with version-specific Minecraft packet implementations.

[Download](https://www.spigotmc.org/resources/poask-skript-addon.104512) · [Previous project](https://github.com/Ekpoa/PoaSK)

For help, join the [SkUnity Discord](https://discord.gg/TPw8SANGpu), open a thread in `#skript-help`, and mention `@Poa`.

## Building the source

Use **JDK 25** for the complete Maven reactor. Shared code targets Java 21, the 1.20.2/1.20.4 implementations target Java 17, and the 26.x implementations target Java 25. The 1.21.9 module retains its existing configuration.

The 26.3 module targets **Paper 26.3 build 193 stable**, with `paper-nms-maven-plugin` 1.5. Both its Paper API and generated NMS artifact use `26.3.build.193-stable`.

Before building, initialize unresolved NMS dependencies using IntelliJ's Maven tool window: select the affected version module, expand **Plugins → paper-nms**, and run **init**. Then reload Maven. The plugin creates the local `ca.bkaw:paper-nms` dependency; that artifact is not a normal remotely downloaded dependency.

To initialize only the new module from a terminal:

```bash
mvn -pl nms263 ca.bkaw:paper-nms-maven-plugin:1.5:init
```

To build the complete project afterward:

```bash
mvn clean package
```

The plugin artifact is produced by the `Main` module. This source update has not been compiled or run on a server.

## Version architecture

| Module | Purpose |
| --- | --- |
| `Main` | Skript syntax, event registration, configuration, and Bukkit listeners |
| `NMS` | Shared wrappers and version selection |
| `nms*` | Version-specific packets, entity metadata, chunk operations, and interception |

Runtime routing covers 1.20.2, 1.20.4, 1.20.6, 1.21 through 1.21.11, 26.1.2, 26.2, and 26.3. Version 1.21.2 uses the 1.21.3 implementation. Feature availability varies between versions. The 1.21.9 implementation is retained unchanged and is excluded from these compatibility fixes.

The addon rejects unknown Minecraft versions at startup with a supported-version message.

## Vision and player refresh

On 26.3, vision uses Paper's post-effects API. Existing effects are preserved; resetting vision removes only the effect added by this addon. Managed effects are also removed on disconnect and plugin disable.

On 1.21.11 and the supported 26.x versions, player refresh restores active item cooldowns, mount/passenger links, and nearby player-held leashes after Paper refreshes the client. The 26.3 implementation also resynchronizes post-effects. These implementations use version-specific Minecraft fields and Paper's private refresh method, so compatibility with a different Paper build still requires verification.

## Debug markers

On 1.21.10, 1.21.11, and the supported 26.x versions, debug markers use temporary client-only text displays. This preserves the requested text, colour, alpha, and duration after the old coloured-marker payload was removed. Their appearance is a camera-facing label/panel rather than the old debug cube. Markers are removed after their duration, on disconnect, and when the addon disables.

Earlier versions retain their original marker payload. The 1.21.9 marker route remains unavailable.

## TAB integration

For coloured glow, set TAB's `anti-overide` team option to `false` when applicable to the installed TAB version. `DisableTabTeamHandling` is only applied when TAB is installed.

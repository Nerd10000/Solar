![banner](images/banner.webp)



**Solar** is a high-performance Duels and Practice plugin built for Paper servers, designed with performance, flexibility, and extensibility in mind.

It provides the essential systems required to operate a modern Minecraft PvP practice server, combining customizable kits, party management, matchmaking queues, dynamic arena generation, and persistent player statistics into one comprehensive solution.

Whether you're building a dedicated practice server or integrating competitive PvP functionality into an existing network, Solar provides the tools you need to manage matches, players, and arenas efficiently.

# Frequently Asked Questions

## Is this a project leak?

No! Solar is transitioning towards a more open-source model.

We believe server owners should have the freedom to customize the plugin, adapt it to their needs, and share their ideas with the community without unnecessary restrictions.

## Is Solar going to be free?

Partially.

Solar will be available through two platforms:

- **Modrinth:** Free forever, with no feature limitations.
- **BuiltByBit:** Paid distribution, priced at **€20**.

Purchasing Solar through BuiltByBit is also a way to support its continued development.

## What's the difference between the free and paid versions?

There are **no functional differences** between the two versions.

The Modrinth version includes every feature available in the BuiltByBit version, without artificial limitations.

The difference is in the support provided:

- **Modrinth:** Community-based support.
- **BuiltByBit:** Private developer support.

> **Note:** This does not mean users of the free version will be ignored. Everyone is welcome to ask questions and report issues. However, paid supporters receive priority through private support.

## What does dynamic arena generation mean?

Unlike traditional duel plugins that rely on predefined, permanently allocated arenas, Solar generates arenas on demand when a match starts.

This approach eliminates the need to maintain a large collection of permanently allocated arenas and can significantly reduce unnecessary disk space and memory usage.

It also makes arena management more scalable and convenient, especially for servers hosting many simultaneous matches.

## What are Kit Flags?

Kit Flags are one of Solar's most powerful features.

They allow you to override or modify default Minecraft behavior while players are participating in a match.

You can configure them using:

`/kits set-flags ...`

Developers can also create custom Kit Flags through the Solar API, allowing addons to introduce their own gameplay mechanics.

> **Important:** Custom Kit Flags implemented by addons must provide their own configuration commands. For example, an addon could implement `/myaddon set-skywars-flag ...`.

## Is there an API available?

Yes! Solar provides a public API designed for developers who want to extend its functionality or integrate their own systems.

The API is available as a separate open-source project:

**[SolarAPI – GitHub](https://github.com/Nerd10000/SolarAPI)**

It supports both Java and Kotlin development.

## Where can I get support?

You can get help, report issues, discuss development, and interact with other developers in our development Discord server.

**[Join the DragonPVP Development Discord](https://discord.com/invite/aEjRCvCGue)**

# Installation Guide

## 1. Download FastAsyncWorldEdit (FAWE)

Solar requires FastAsyncWorldEdit (FAWE) as a dependency.

Download it from [Modrinth](https://modrinth.com/plugin/fastasyncworldedit) and place the downloaded JAR file into your server's `/plugins` directory.

## 2. Download Solar

Download Solar from your preferred platform:

- [Modrinth](https://modrinth.com/)
- [BuiltByBit](https://builtbybit.com/)

Place the downloaded JAR file into your server's `/plugins` directory.

Both distributions provide the same functionality.

## 3. Restart your server

Restart your server to load Solar and its dependencies.

Check the console during startup to ensure that both plugins load successfully.

If you encounter any errors or unexpected behavior, feel free to report them through **GitHub Issues** or our **Discord server**.

# Features

Below is an overview of Solar's features and capabilities.

![banner](images/featurelist.webp)


# License

Solar is licensed under the [MIT License](LICENSE).

You are free to use, modify, distribute, and include Solar in commercial projects, provided that the original copyright notice and license are preserved.

See the [LICENSE](LICENSE) file for the full license text.

# Arena gates

Gates are optional and are applied to each pasted arena instance. They remain closed
through the countdown and open when the round begins. Each new round restores the
closed blocks. Gate settings live in `plugins/Solar/gates.yml` and are reloaded with
`/solar reload`. Changes apply to the next round.

## Setup

1. Configure the arena bounds and spawns in the original editor world.
2. Build the closed gate inside those bounds. Look at opposite corners and run
   `/arenas gate pos1` and `/arenas gate pos2`.
3. Run `/arenas gate create <arena> <id>`. Selection captures non-air blocks and
   their block data. Block entities are rejected.
4. Finalize the arena with `/arenas finalize <arena>` to save the matching schematic.
5. Use `/arenas gate list <arena>` to inspect gates, and
   `/arenas gate delete <arena> <id>` to remove one.

Gate commands require `solar.arena.manage.gates`. Select blocks in the same world
as the original arena. Arena and gate IDs may contain letters, digits, underscores
and hyphens. Selections are limited to 10,000 block positions. Each arena can have multiple independent gates, including one at each spawn. Select and create each gate separately. Both selection corners must lie within the arena bounds, including the vertical range. The error message reports the arena and selection coordinates.

## Settings

Use `/arenas gate set <arena> <id> <option> <value>` for each setting.

| Option | Values |
| --- | --- |
| animation | `layer`, `lift`, or a registered custom animation ID |
| direction | `UP`, `DOWN`, `NORTH`, `SOUTH`, `EAST`, `WEST`, `ALL`, `RANDOM` |
| duration-ticks | 1–72000 ticks |
| delay-ticks | 0–72000 ticks after the round begins |
| open-block | Bukkit block data, e.g. `minecraft:air` |
| enabled | `true` or `false` |

For example, `/arenas gate set castle north duration-ticks 40` opens over two
seconds. `RANDOM` uses a repeatable order based on the gate ID. Different gates
can have independent timing and materials. Disabled gates are opened immediately when the arena is prepared. Block data in the YAML is relative
to the arena paste origin. Back up the file before editing it manually.

## Built-in animations

- `layer` opens complete lines in sequence. `UP` starts at the bottom,
  `DOWN` at the top, and the compass directions use columns. `ALL` opens
  immediately and `RANDOM` opens individual blocks in a repeatable order.
- `lift` raises the whole gate using interpolated block displays. It rises
  by the gate's height. The physical blocks are cleared when the animation
  starts, so the passage is immediately walkable. Allow space above the gate
  for the visual movement. Display entities add server and client overhead.

Example: `/arenas gate set castle north animation lift`.

## Custom animations

Addons use the public SolarAPI service. Compile against
`dragon.me:solar-api:2.1.6` as a compile-only dependency and declare
`depend: [Solar]` in the addon’s `plugin.yml`. Do not bundle the API into the addon.

Register an animation during addon startup on the server thread and unregister
the same instance during shutdown.

```java
import dragon.me.solar.api.SolarAPI;
import dragon.me.solar.api.gates.animation.*;
import java.util.Objects;
import org.bukkit.plugin.java.JavaPlugin;

public final class MyAddon extends JavaPlugin {
    private GateAnimationRegistry registry;
    private GateAnimation animation;

    @Override
    public void onEnable() {
        SolarAPI api = Objects.requireNonNull(
            getServer().getServicesManager().load(SolarAPI.class), "Solar is unavailable");
        registry = api.getGateAnimations();
        animation = new GateAnimation() {
            public String getId() { return "progressive"; }
            public GateAnimationSession create(GateAnimationCtx ctx) {
                return new GateAnimationSession() {
                    private int next;
                    public void tick(int elapsedTicks) {
                        int target = (int) Math.min(ctx.getBlocks().size(),
                            ((long) elapsedTicks + 1) * ctx.getBlocks().size() / ctx.getDuration());
                        while (next < target) ctx.setBlock(ctx.getBlocks().get(next++), ctx.getOpenBlock());
                    }
                    public void finish() {
                        while (next < ctx.getBlocks().size())
                            ctx.setBlock(ctx.getBlocks().get(next++), ctx.getOpenBlock());
                    }
                };
            }
        };
        registry.register(animation);
    }

    @Override
    public void onDisable() {
        if (registry != null && animation != null) registry.unregister(animation);
    }
}
```

Use `/arenas gate set castle north animation progressive` after installing the
addon. Each gate gets its own session. The context provides blocks, duration,
configured open block data and `setBlock`. Changes must run on the server thread
during playback. A stopped round cancels playback and restores the closed blocks.

The main build uses the local `SolarAPI` checkout when present. Without it,
Gradle resolves `dragon.me:solar-api:2.1.6` from the configured repository.
Publish that version or provide the matching checkout before building.

### Block display example

SolarAPI 2.1.6 adds `ctx.spawnBlockDisplay(block)`. Solar tracks spawned
displays and removes them when playback ends or the round is cancelled.
The following animation lifts visual copies four blocks. The physical gate
becomes passable immediately.

```java
import dragon.me.solar.api.gates.animation.*;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.BlockDisplay;

public final class LiftAnimation implements GateAnimation {
    public String getId() { return "lift"; }

    public GateAnimationSession create(GateAnimationCtx ctx) {
        var air = Bukkit.createBlockData("minecraft:air");
        List<BlockDisplay> displays = new ArrayList<>();
        List<Location> starts = new ArrayList<>();
        for (var block : ctx.getBlocks()) {
            BlockDisplay display = ctx.spawnBlockDisplay(block);
            display.setTeleportDuration(2);
            displays.add(display);
            starts.add(display.getLocation());
            ctx.setBlock(block, air);
        }
        return new GateAnimationSession() {
            public void tick(int elapsedTicks) {
                double t = Math.min(1.0, (elapsedTicks + 1.0) / ctx.getDuration());
                double eased = t * t * (3 - 2 * t);
                for (int i = 0; i < displays.size(); i++)
                    displays.get(i).teleport(starts.get(i).clone().add(0, 4 * eased, 0));
            }
            public void finish() {
                for (var block : ctx.getBlocks()) ctx.setBlock(block, ctx.getOpenBlock());
                displays.forEach(BlockDisplay::remove);
            }
        };
    }
}
```

Register with `api.getGateAnimations().register(new LiftAnimation())` and
unregister that instance on addon shutdown. Use
`/arenas gate set castle north animation lift` to select it.

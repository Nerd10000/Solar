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

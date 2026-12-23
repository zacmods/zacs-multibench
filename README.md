# Zac's Multibench

By ZacMods. A Fabric mod for Minecraft **26.4**. One block that replaces your crafting table and can hold a stonecutter, smithing table, loom, cartography table, grindstone, anvil and enchanting table. Switch between them with tabs at the top of the screen.

## In game

**Crafting** (shaped):

```
 I I I
 P C P        I = iron ingot, P = any planks, C = crafting table
 P P P
```

**Using it.** Right-click the Multibench. It works as a crafting table straight away, and it reopens on whatever station you used last.

**Adding workstations.** Two ways:

- Hold a workstation block and right-click the Multibench. It goes in.
- Or click the last tab (**Workstations**) and put the blocks into their slots. Each slot shows a faded picture of the block it takes.

To take one out, open the **Workstations** tab and pick it up out of its slot.

**Carrying it.** Break the Multibench and its workstations stay inside, like a shulker box. Pick it up, place it somewhere else, and everything is ready to use. Its tooltip lists what's inside. Explosions don't destroy it.

**Switching.** Every station inside gets a tab along the top of the screen. Click a tab to switch. Items left in a crafting grid or anvil go back to your inventory when you switch, as if you'd closed the screen.

| Workstation | Notes |
|---|---|
| Crafting table | Built in. The recipe book works. |
| Stonecutter, smithing table, loom, cartography table, grindstone | Work exactly like the real blocks. |
| Anvil | Wears down like a placed anvil: anvil, chipped, damaged, then it breaks and its tab goes away. Chipped and damaged anvils can go in too. |
| Enchanting table | Bookshelves around the Multibench power it, just like around an enchanting table. |

Sneak + right-click while holding a block places the block next to the Multibench as usual. Hoppers can't take workstations out.

## Building the .jar on GitHub

The *build* workflow in the **Actions** tab runs on every push. Open the finished run and download **zacs-multibench-jar** under *Artifacts*. Inside is `zacs-multibench-1.0.0+26.4.jar`, the mod. (The `-sources.jar` is just the source code.)

To build on your own PC instead, install Java 25 and run `./gradlew build` (`gradlew.bat build` on Windows). The jar lands in `build/libs/`.

## Installing and playing

Install **Fabric Loader 0.20.1+** for Minecraft 26.4. Put `zacs-multibench-1.0.0+26.4.jar` and **Fabric API** into your `mods` folder. On a server, the mod must be installed on both the server and every client.

## NeoForge version

The `neoforge` folder holds a NeoForge version of the same mod, for Minecraft **26.1, 26.2, 26.3 and 26.4**. It plays exactly like the Fabric version and uses the same textures, recipe and data. Each Minecraft version gets its own jar:

| Minecraft | Jar | Built against NeoForge |
|---|---|---|
| 26.1, 26.1.1, 26.1.2 | `zacs-multibench-neoforge-1.0.0+26.1.jar` | 26.1.2.130 |
| 26.2 | `zacs-multibench-neoforge-1.0.0+26.2.jar` | 26.2.0.95 |
| 26.3 | `zacs-multibench-neoforge-1.0.0+26.3.jar` | 26.3.0.119 |
| 26.4, 26.4.1 | `zacs-multibench-neoforge-1.0.0+26.4.jar` | 26.4.0.34-beta |

**Building it on GitHub.** The *neoforge* workflow in the **Actions** tab builds all four on every push, then starts each one in a real server and client to check it loads. Download **zacs-multibench-neoforge-26.x** (one per Minecraft version) under *Artifacts*.

**Building it on your own PC.** From the repository's main folder, with Java 25 installed:

```
./gradlew -p neoforge build -Pmc=26.1
```

Use `-Pmc=26.2`, `26.3` or `26.4` for the others (26.4 is the default). The jar lands in `neoforge/build/libs/`.

**Installing.** Install NeoForge for your Minecraft version and put the matching jar into your `mods` folder. No other mods are needed. On a server, install it on the server and every client.

**How the code is laid out.** Most of the code is in `neoforge/src/main` and is shared by all four versions. Minecraft 26.4 changed how screens draw, how slots are made and how screens are registered, so a few small classes come in two versions: `neoforge/src/before-26.4` (26.1 to 26.3) and `neoforge/src/26.4`. Minecraft 26.3 changed the loot table and advancement formats, so 26.1 and 26.2 get their own copies of the Multibench's loot table and recipe advancement from `neoforge/src/before-26.3`. Everything else in `src/main/resources` is shared with the Fabric version.

## Forge version

The `forge` folder holds a Minecraft Forge version of the same mod, also for Minecraft **26.1, 26.2, 26.3 and 26.4**. It plays exactly like the other versions and uses the same textures, recipe and data. Each Minecraft version gets its own jar:

| Minecraft | Jar | Built against Forge | Works with Forge |
|---|---|---|---|
| 26.1, 26.1.1, 26.1.2 | `zacs-multibench-forge-1.0.0+26.1.jar` | 26.1.2-64.1.8 | 62 and later |
| 26.2 | `zacs-multibench-forge-1.0.0+26.2.jar` | 26.2-65.1.10 | 65 and later |
| 26.3 | `zacs-multibench-forge-1.0.0+26.3.jar` | 26.3-66.1.13 | 66 and later |
| 26.4, 26.4.1 | `zacs-multibench-forge-1.0.0+26.4.jar` | 26.4-67.0.8 | 67 and later |

**Building it on GitHub.** The *forge* workflow in the **Actions** tab builds all four on every push, then starts each one in a real server and client to check it loads. Download **zacs-multibench-forge-26.x** (one per Minecraft version) under *Artifacts*.

**Building it on your own PC.** From the repository's main folder, with Java 25 installed:

```
./gradlew -p forge build -Pmc=26.1
```

Use `-Pmc=26.2`, `26.3` or `26.4` for the others (26.4 is the default). The jar lands in `forge/build/libs/`.

**Installing.** Install Forge for your Minecraft version and put the matching jar into your `mods` folder. No other mods are needed. On a server, install it on the server and every client.

**How the code is laid out.** Exactly like the NeoForge version: shared code in `forge/src/main`, the few classes that changed in Minecraft 26.4 in `forge/src/before-26.4` and `forge/src/26.4`, and the older loot table and advancement for 26.1 and 26.2 in `forge/src/before-26.3`. The Forge-specific parts are the mod's entry point (`MultibenchMod`), its network channel (`MultibenchNetwork`), the client set-up (`MultibenchClient`) and how the Workstations screen is registered (`MenuScreenRegistration`).

The internal mod id is `zacs_multibench`. Keep it the same in every future version, or existing worlds lose their Multibenches.

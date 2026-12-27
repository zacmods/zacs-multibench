# Zac's Multibench

By ZacMods. A Fabric mod for Minecraft **1.21.6 to 1.21.10**. One block that replaces your crafting table and can hold a stonecutter, smithing table, loom, cartography table, grindstone, anvil and enchanting table. Switch between them with tabs at the top of the screen.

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

The *build* workflow in the **Actions** tab runs on every push. Open the finished run and download **zacs-multibench-jar** under *Artifacts*. Inside is `zacs-multibench-1.0.0+1.21.10.jar`, the mod. (The `-sources.jar` is just the source code.)

To build on your own PC instead, install Java 25 and run `./gradlew build` (`gradlew.bat build` on Windows). The jar lands in `build/libs/`. (Only building needs Java 25. The mod itself runs on the Java 21 that these Minecraft versions use.)

## Installing and playing

Install **Fabric Loader 0.20.1+** for your Minecraft version (1.21.6 to 1.21.10). Put `zacs-multibench-1.0.0+1.21.10.jar` and **Fabric API** into your `mods` folder. On a server, the mod must be installed on both the server and every client.

## NeoForge version

The `neoforge` folder holds a NeoForge version of the same mod, for Minecraft **1.21.10**. It plays exactly like the Fabric version and uses the same textures, recipe and data.

**Building it on GitHub.** The *neoforge* workflow in the **Actions** tab builds it on every push, then starts it in a real server and client to check it loads. Download **zacs-multibench-neoforge-1.21.10** under *Artifacts*. Inside is `zacs-multibench-neoforge-1.0.0+1.21.10.jar`, the mod.

**Building it on your own PC.** From the repository's main folder, with Java 21 or newer installed:

```
./gradlew -p neoforge build
```

The jar lands in `neoforge/build/libs/`.

**Installing.** Install NeoForge 21.10.0 or newer for Minecraft 1.21.10 and put the jar into your `mods` folder. No other mods are needed. On a server, install it on the server and every client.

## Forge version

The `forge` folder holds a Forge version of the same mod, for Minecraft **1.21.10**. It plays exactly like the Fabric and NeoForge versions and uses the same textures, recipe and data.

**Building it on GitHub.** The *forge* workflow in the **Actions** tab builds it on every push, then starts it in a real server and client to check it loads. Download **zacs-multibench-forge-1.21.10** under *Artifacts*. Inside is `zacs-multibench-forge-1.0.0+1.21.10.jar`, the mod.

**Building it on your own PC.** From the repository's main folder, with Java 21 or newer installed:

```
./gradlew -p forge build
```

The jar lands in `forge/build/libs/`.

**Installing.** Install Forge 60 or newer for Minecraft 1.21.10 and put the jar into your `mods` folder. No other mods are needed. On a server, install it on the server and every client.

The internal mod id is `zacs_multibench`. Keep it the same in every future version, or existing worlds lose their Multibenches.

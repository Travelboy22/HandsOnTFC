# Hands-On TerraFirmaCraft

Work TerraFirmaCraft's blocks with your own hands, right in the world. Using a TFC workstation brings the camera to it, and you work with the block itself instead of a screen. You turn the quern by its handle, hammer the hot metal on the anvil, knock flakes off a stone and pump the bellows.

Every result still comes from TerraFirmaCraft. Its recipes, timers, heat, wear and rules decide everything, so the mod changes how you give TFC its input, not what TFC makes. Every station with a TFC screen has a sheet of paper beside the block: click it to open TFC's usual screen.

A fork of [Hands-On Fishing](https://github.com/Pocky-l/handson-fishing) by Pocky, built on Pocky's library [Diegesis](https://www.curseforge.com/minecraft/mc-mods/diegesis).

## The stations

| Block | How it is worked |
|---|---|
| Quern | Put what you grind on the stone, hold the handle and turn it. Each full turn is one grind of TFC's quern recipe, with TFC's wear on the handstone. A quern driven by an axle stays automatic. |
| Anvil (stone and metal) | Put the hot piece on the anvil and pick the plan in the book. A glowing spot on the piece shows where to strike next and how hard: a small pale glint for a light blow, an orange glow for medium, a large red glow for heavy. Over the piece the mouse becomes a hammer and the view leans after it. Hold the button to raise the hammer (an arc beside it fills through light, medium and heavy) and release to strike. Every blow brings the piece one step closer: it changes shape, the ingot shrinking away as the finished item grows in. Behind the scenes each blow is one of TFC's forging steps, chosen so the plan's rules are met, with TFC's heat check and hammer wear. How close the blows land and how well their strength matches decides TFC's forging bonus (poorly to perfectly forged). If the piece cools below working heat, reheat it at the forge. Two pieces and flux weld in two blows. The first anvil, with TFC's eight technique buttons, is kept in `archive/anvil-classic` (not built into the mod). |
| Knapping | Right click with rock, clay, fire clay, leather, a goat horn or TFC Textile's insulation. The piece floats in front of you as TFC's 5 by 5 grid; click squares off, or hold the click and drag across several. The finished item floats beside it. |
| Barrel (upright) | Drop the item into the barrel. Set a bucket or jug on the spot beside it and TFC fills or empties it; the container comes back on the other side. Click TFC's lid, resting tilted beside the top, to swing it on and seal the barrel; click it again to lift it off. |
| Firepit, stove | Put logs on the pile leaning beside the firepit (its grey log shows where) or drop them into the fire; only the burning log lies in the fire, the rest wait on the pile. Put what cooks on it; take what is done from the stones of the ring. |
| Grill | Logs under it, up to five things on the grate. |
| Pot, stove pot | Logs under it, up to five ingredients in. Water and soup stay TFC's bucket and bowl uses. |
| Charcoal forge | Charcoal into the bed, pieces into the coals. Pull the bellows handle down to push TFC's bellows next to the forge. A thermometer beside it reads as TFC's screen does. |
| Crucible | Drop what melts into its mouth, set a mold on the pouring spot. TFC's contents list scrolls with the wheel or by dragging its handle, and comes forward when a blast furnace sits on top. |
| Blast furnace | Set the tuyere in front, press the button on the bellows to pump it, and read the thermometer beside it. Its tooltip tells how much ore, fuel and flux is inside. |
| Firebox | Fuel on its front face, the bellows button and thermometer beside it. |
| Mold table | Set the mold on it, take what was cast. |
| Salad | Right click with a bowl, drop up to five foods into it, take the salad. The bowls come from your hand. |
| Sluice | Shovel soil onto its head, a handful per click. TFC washes it when water runs through. |
| Gold pan | Standing in water, right click with a filled pan and swirl it in circles. |
| Large vessel, powderkeg | Lay things in; the lid lies beside it. Put it on to seal, click the vessel to open. |
| Nest box | Lay eggs in and take them out. |

Glassworking, the bloomery, the pit kiln, the loom, hide scraping, crates, log piles and TFC's mechanical blocks have no screen in TFC and stay as TFC has them. The sewing and scribing tables keep TFC's own screens.

## Controls

- **Open a station:** use the block (right click) without sneaking. The blast furnace, charcoal forge, crucible and firebox open with anything in hand. The firepit, grill and pot open with an empty hand, an item a slot takes, or a tool such as the firestarter. Other stations open with an empty hand or an item a slot takes.
- **TFC's own use:** a bucket, jug or other fluid container, a mold, or an item no slot takes gets TFC's own use of the block (filling the pot, pouring metal). Sneak and use keeps TFC's own sneak action (sealing a barrel, taking an item off), as in TFC.
- **Lighting fires:** hold Shift and use the firestarter, as in TFC.
- **TFC's screen:** click the sheet of paper beside the block in the station view. With Carry On installed, Shift and use with an empty hand picks the block up instead, as Carry On does.
- **Leave:** Escape or E, or walk away.
- **Items:** click, shift-click, drag and the wheel work as in any inventory.
- **Next station:** with stations side by side, move the cursor to the screen's edge to fly over to the next one.

## Configuration

`config/handson_tfc-server.toml` in the game folder; a copy in a world's `serverconfig/` folder overrides it for that world. Changes apply without a restart. It has one switch per station, all true by default: `quern`, `anvil`, `knapping`, `barrel`, `firepit`, `grill`, `pot`, `charcoal_forge`, `crucible`, `large_vessel`, `powderkeg`, `nest_box`, `salad`, `sluice`, `pan`, `blast_furnace`, `firebox`, `mold_table`.

A station switched off keeps TFC's screen. The server's file decides for every player, because NeoForge sends it to each client that joins.

## For modpack makers

- **No recipes of its own.** Every station looks recipes up through TFC's own recipe types, so recipe changes made with KubeJS TFC or data packs carry over unchanged.
- **Item tag** `handson_tfc:knapping_inputs`: the items that open the knapping station. It holds TFC's knapping tags (rock, clay, fire clay, leather, goat horn) and TFC Textile's insulation knapping tag. Add to it for another mod's knapping type.
- **Scenes:** `assets/handson_tfc/diegesis/scenes/*.json`, one per station. A resource pack can move, scale or restyle anything in them. F3+T reloads them, and `/diegesis debug` shows every hit box.
- **Translations:** `assets/handson_tfc/lang/en_us.json`.

## Requirements

| | |
|---|---|
| Minecraft | 1.21.1 |
| Loader | NeoForge 21.1 |
| TerraFirmaCraft | 4.2.16 or newer (required) |
| Diegesis | 1.0.0-beta.23 or newer (required) |

Install it on the client and the server. A server without the mod keeps TFC's screens for everyone. There is no 1.20.1 version, because Diegesis exists only for 1.21.1 and later.

## Building

```
./gradlew build
```

The jar is written to `build/libs/`. This repository has one branch, `1.21.1`.

## Credits and license

- Hands-On TerraFirmaCraft by Travelboy22.
- A fork of Hands-On Fishing by Pocky, built on Pocky's Diegesis library. Both are MIT; Pocky's copyright notice is kept in `LICENSE`.
- TerraFirmaCraft by the TerraFirmaCraft team. This mod uses TFC's own models, textures and translations at run time and ships none of them.

MIT, see [LICENSE](LICENSE).

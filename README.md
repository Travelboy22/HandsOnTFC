# Hands-On TerraFirmaCraft

Work TerraFirmaCraft's blocks with your own hands, right in the world. Using a TFC workstation brings the camera to it, and you work with the block itself instead of a screen. You turn the quern by its handle, strike the anvil with each technique, knock flakes off a stone, pump the bellows and draw the shuttle across the loom.

Every result still comes from TerraFirmaCraft. Its recipes, timers, heat, wear and rules decide everything, so the mod changes how you give TFC its input, not what TFC makes. Every station with a TFC screen has a sheet of paper beside the block: click it to open TFC's usual screen.

A fork of [Hands-On Fishing](https://github.com/Pocky-l/handson-fishing) by Pocky, built on Pocky's library [Diegesis](https://www.curseforge.com/minecraft/mc-mods/diegesis).

## The stations

| Block | How it is worked |
|---|---|
| Quern | Put what you grind on the stone, hold the handle and turn it. Each full turn is one grind of TFC's quern recipe, with TFC's wear on the handstone. A quern driven by an axle stays automatic. |
| Anvil (stone and metal) | Seen from above its side. The piece lies on the anvil as TFC draws it, glowing with its heat, and each empty place on the anvil shows TFC's faint slot picture (ingot, second ingot, flux, hammer). TFC's eight technique buttons lie in front, with TFC's own icons, two rows of four as on TFC's anvil screen; click one to strike. Just above them floats TFC's own work bar, tilted to you and drawn from TFC's anvil texture exactly as its screen draws it (one pixel per point of work, so a resource pack that marks the bar shows too): the green arrow is the work, the red mark the target. Over the bar the plan's three rules are drawn as on TFC's screen, their frames showing the order and turning green once met. Pick the plan in the book beside the anvil. Two pieces and flux weld with a strike on the second piece. |
| Knapping | Right click with rock, clay, fire clay, leather, a goat horn or TFC Textile's insulation. The piece floats in front of you as TFC's 5 by 5 grid; click squares off, or hold the click and drag across several. The finished item floats beside it. |
| Barrel (upright) | Drop the item into the barrel. Set a bucket or jug on the spot beside it and TFC fills or empties it; the container comes back on the other side. Click TFC's lid, resting tilted beside the top, to swing it on and seal the barrel; click it again to lift it off. |
| Firepit, stove | Put logs on the pile leaning beside the firepit (its grey log shows where) or drop them into the fire; only the burning log lies in the fire, the rest wait on the pile. Put what cooks on it; take what is done from the stones of the ring. |
| Grill | Logs under it, up to five things on the grate. |
| Pot, stove pot | Logs under it, up to five ingredients in. Water and soup stay TFC's bucket and bowl uses. |
| Charcoal forge | Charcoal into the bed, pieces into the coals. Pull the bellows handle down to push TFC's bellows next to the forge. |
| Crucible | Drop what melts into its mouth, set a mold on the pouring spot. |
| Blast furnace | Set the tuyere, pump the bellows. Its tooltip tells the heat and how much ore, fuel and flux is inside. |
| Firebox | Fuel on its grate, bellows beside it. |
| Mold table | Set the mold on it, take what was cast. |
| Loom | Put the yarn or string on the beam, then draw the shuttle across. Each pass is one push of TFC's loom. |
| Scraping | With a knife in hand, draw it over the soaked hide on its log. Every patch the knife passes is scraped. |
| Sewing table | Lay cloth, needle and string on the table. Pick burlap or wool and click the squares; pick the needle and click the corners to stitch. A pattern picked in the book shows faintly on the table. |
| Scribing table | Lay the item and the ink, type the new name, take the named item. |
| Salad | Right click with a bowl, drop up to five foods into it, take the salad. The bowls come from your hand. |
| Sluice | Shovel soil onto its head, a handful per click. TFC washes it when water runs through. |
| Gold pan | Standing in water, right click with a filled pan and swirl it in circles. |
| Large vessel, powderkeg | Lay things in; the lid lies beside it. Put it on to seal, click the vessel to open. |
| Nest box, crate, log pile | Lay things in and take them out. |

Glassworking, the bloomery, the pit kiln and TFC's mechanical blocks have no screen in TFC and stay as TFC has them.

## Controls

- **Open a station:** use the block (right click) without sneaking. With a prospector's pick, a firestarter, a bucket, a bowl or any item the block does not take, TFC's own use of the block runs instead.
- **TFC's screen:** click the sheet of paper beside the block in the station view. Sneak and use keeps TFC's own sneak action (sealing a barrel, taking an item off), as in TFC.
- **Tools and containers:** a firestarter, torch, bucket, jug, mold or any tool in hand gets TFC's own use of the block. Open the station with an empty hand and put molds or containers in from the item strip.
- **Leave:** Escape or E, or walk away.
- **Items:** click, shift-click, drag and the wheel work as in any inventory.
- **Next station:** with stations side by side, move the cursor to the screen's edge to fly over to the next one.

## Configuration

`config/handson_tfc-server.toml` in the game folder; a copy in a world's `serverconfig/` folder overrides it for that world. Changes apply without a restart. It has one switch per station, all true by default: `quern`, `anvil`, `knapping`, `barrel`, `firepit`, `grill`, `pot`, `charcoal_forge`, `crucible`, `loom`, `scraping`, `large_vessel`, `powderkeg`, `nest_box`, `crate`, `sewing_table`, `salad`, `scribing_table`, `sluice`, `pan`, `blast_furnace`, `firebox`, `log_pile`, `mold_table`.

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

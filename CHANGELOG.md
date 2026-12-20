# Hands-On TerraFirmaCraft 1.0.92 (Minecraft 1.20.1, Forge)

## Added

- The Minecraft 1.20.1 version: Forge 47, TerraFirmaCraft 3.2, Diegesis 1.0.0-beta.28. It has every station of the 1.21.1 version that TFC 3 has blocks for; TFC 3 has no glass furnace firebox and no stove, so those two are not in it.
- TFC 3 lays the anvil's items as TFC 4 does while the anvil station is on, so the hammer anvil looks the same on both versions.
- On TFC 3 a charcoal forge takes air only from a bellows one block up beside it: the forge's bellows button then stands on the bellows' front, and the thermometer and the paper move to the forge's other side. A crucible's thermometer moves to its free side when a block stands beside it.

# Hands-On TerraFirmaCraft 1.0.91 (Minecraft 1.21.1, NeoForge)

## Changed

- Blast furnace: the window above the tuyere hole now holds TFC's two meters from its blast furnace screen, input on the left and fuel on the right, drawn from TFC's own screen art. Hovering one shows TFC's count, such as "Input: 12 / 20". The pieces of ore and charcoal shown there before are gone.

# Hands-On TerraFirmaCraft 1.0.90 (Minecraft 1.21.1, NeoForge)

## Changed

- Glows breathe slowly and softly, never flicker: the blast furnace's tuyere tip and charge window and the anvil's strike circle now pulse about once every two seconds with only a small change in brightness. The glow in the blast furnace window is fainter, so the charge shows through it.

# Hands-On TerraFirmaCraft 1.0.89 (Minecraft 1.21.1, NeoForge)

## Changed

- Blast furnace: a window above the tuyere hole looks into the furnace. Its charge of ore, flux and charcoal shows there in layers, the ore and flux it really holds, filling the window as the furnace fills up to its capacity, and glowing with the furnace's heat.

# Hands-On TerraFirmaCraft 1.0.88 (Minecraft 1.21.1, NeoForge)

## Removed

- The mold table station. TFC has no screen for the mold table, and it works by hand as TFC has it; the `mold_table` config switch is gone too.

# Hands-On TerraFirmaCraft 1.0.87 (Minecraft 1.21.1, NeoForge)

## Changed

- Charcoal forge: the bellows button only shows when a bellows blows into the forge, and the camera looks straight at the forge's middle.
- Crucible: TFC's thermometer stands to the right of the crucible; the place where a mold is filled sits to the right of the grid on top; the sheet of paper for TFC's screen leans on the top right of the crucible's front.

# Hands-On TerraFirmaCraft 1.0.86 (Minecraft 1.21.1, NeoForge)

## Fixed

- Charcoal forge: the sheet of paper that opens TFC's screen lies on top of the block beside the forge when one stands there, instead of hidden inside it.

# Hands-On TerraFirmaCraft 1.0.85 (Minecraft 1.21.1, NeoForge)

## Changed

- Blast furnace: the tuyere goes into a hole in the furnace's front, low down at the hearth, instead of a floating slot. It lies there as a glass tube in the tuyere's colour, sloping down into the furnace, all within the block. While the furnace burns, the tube's inner end glows red-hot and flickers with the fire. The hole only takes tuyeres, and its empty picture faces forward.

# Hands-On TerraFirmaCraft 1.0.84 (Minecraft 1.21.1, NeoForge)

## Fixed

- Anvil (stone and metal): shift-clicking a hammer onto the anvil no longer also shows a second, phantom hammer on the work place. Each place now takes only what TFC lets it take: hammers in the hammer place, flux in the flux place, and neither on the work places.

# Hands-On TerraFirmaCraft 1.0.83 (Minecraft 1.21.1, NeoForge)

## Fixed

- Stone anvil: the sheet of paper that opens TFC's screen sits further to the right, at the end of the stone.

# Hands-On TerraFirmaCraft 1.0.82 (Minecraft 1.21.1, NeoForge)

## Fixed

- Metal anvil: the sheet of paper that opens TFC's screen lies on the end of the horn instead of floating beside it.

# Hands-On TerraFirmaCraft 1.0.81 (Minecraft 1.21.1, NeoForge)

## Fixed

- Anvil: the pieces and the flux in the floating places are turned around to match how they lie on the anvil.

# Hands-On TerraFirmaCraft 1.0.80 (Minecraft 1.21.1, NeoForge)

## Changed

- Hammer anvil: a piece put on the anvil waits for the player's plan. TFC no longer picks one by itself (the last plan used, or the only one), and a piece still unstruck can be taken back off; it stays on the anvil from the first blow until it is finished.

## Fixed

- Anvil: the faint pictures in the empty floating places (second piece, main piece, flux) stand the right way up again.

# Hands-On TerraFirmaCraft 1.0.79 (Minecraft 1.21.1, NeoForge)

## Fixed

- Anvil: the items in the floating places stand the right way up (they were turned a quarter turn).
- Hammer anvil: the circle where to strike no longer flickers. Its bright edge lay in the same plane as the glow inside it; the edge now sits a hair above, and the whole circle a little higher over the piece.

# Hands-On TerraFirmaCraft 1.0.78 (Minecraft 1.21.1, NeoForge)

## Changed

- Anvil: the four places to put things (second piece, main piece, flux, hammer) float in a row over the anvil, turned to face the camera, so the hammer cursor over the piece never lands on them. Each shows its item, or TFC's faint picture while empty; the items still lie on the anvil as TFC draws them, and the hammering and the glow stay on the face. On the stone anvil, a full block, they float higher.
- Hammer anvil: the hammer that falls on a blow is the player's own (the one on the anvil, else the one in hand), not always a wrought iron one.

## Fixed

- Hammer anvil: the glow where to strike no longer flickers against the piece under it (it lay at the height of the piece's top face).

# Hands-On TerraFirmaCraft 1.0.77 (Minecraft 1.21.1, NeoForge)

## Fixed

- Anvil plan book: the plans for the piece on the anvil are no longer greyed out when the inventory holds no second piece. The book counts the piece already on the anvil as at hand (Diegesis BookSource.inStation).

## Changed

- Hammer anvil: every blow rings with TFC's own anvil hit sound (tfc:block.anvil.hit), welds too. A light blow is soft and bright, a medium one fuller, a heavy one loud and deep. A wrong blow gives a dull, low knock.

# Hands-On TerraFirmaCraft 1.0.76 (Minecraft 1.21.1, NeoForge)

## Changed

- Hammer anvil: only the blow asked for counts. A blow of the wrong strength, or one that lands off the glow, does nothing to the piece and costs nothing: the hammer still falls with a dull clank, a short word by the hammer says what was wrong (Too light, Too heavy, Off the spot), and the player strikes again. Before, every blow moved the forging on and only lowered the score.
- The score of a right blow, which sets the forging bonus, is now how near the glow's middle it lands: full within half a pixel, down to 0.4 at the glow's edge.

# Hands-On TerraFirmaCraft 1.0.75 (Minecraft 1.21.1, NeoForge)

## Added

- Hammer anvil: a heat bar on the anvil's front, turned to face the camera. It fills in TFC's colour for the piece's heat and runs down as the piece cools; a line marked Weld shows where welding stops and one marked Work where working stops (AnvilHeatPainter).
- Hammer anvil: the tongs (or mittens, or potholder) in the off hand, from TFC Hot or Not's insulating gear (item tag tfchotornot:insulating), show in the screen's bottom right corner while the anvil is open, with their durability bar and uses left, so the player sees them wearing out before they break. Without TFC Hot or Not nothing shows.

## Changed

- Anvil camera: centred on the whole anvil, horn included, and a little further back; the stone anvil further back still, so all of its top shows.
- The plan book lies turned to face the camera, flat and readable.

# Hands-On TerraFirmaCraft 1.0.74 (Minecraft 1.21.1, NeoForge)

## Fixed

- Hammer anvil: the hammer drawn at the mouse no longer covers the glowing spot. The point a blow lands on is marked by a small open cross with its middle clear, the hammer is drawn above and to the right of it, the blow asked for (Light, Medium, Heavy) below it, and the charge arc to its left.

# Hands-On TerraFirmaCraft 1.0.73 (Minecraft 1.21.1, NeoForge)

## Fixed

- Hammer anvil: TFC's "Perfectly Forged" advancement now follows the hammering. TFC grants it from its step count as it finishes a piece, which on the hammer anvil is always perfect; that grant now waits (AnvilPerfectMixin) and the station grants it only when the blows' score comes out perfectly forged. On TFC's own anvil screen TFC grants it as always.
- Hammer anvil: the paper that opens TFC's own anvil screen lay behind the new camera and could not be seen or clicked. It now lies on the anvil face at the horn end, on the metal and the stone anvil, and opens TFC's screen as before.

# Hands-On TerraFirmaCraft 1.0.72 (Minecraft 1.21.1, NeoForge)

## Changed

- The anvil (metal and stone) is now the hammer anvil, after the smithing of Kingdom Come: Deliverance II. Lay the hot piece on the anvil and pick the plan in the book. A glowing spot on the piece shows where to strike next and how hard: a small pale glint for a light blow, an orange glow for medium, a large red glow for heavy. Over the piece the mouse becomes a hammer and the view leans after it; hold the button to raise the hammer (an arc fills through light, medium and heavy) and release to strike. The piece changes shape with every blow (the ingot shrinks away as the finished item grows in).
- Every blow is one of TFC's forging steps, worked out by the new ForgePlanner (a search over the work and the last three steps, so the plan's rules are met and steps already struck count) and applied with TFC's own AnvilBlockEntity.work: TFC's heat check, hammer wear and finishing all stay. The player never picks draw, punch, bend, upset or shrink.
- Each blow is scored on how close it lands to the spot and whether its strength matches (0 to 1). When TFC finishes a piece whose recipe takes a forging bonus, the average replaces TFC's step-count bonus: 0.9 and up perfectly forged, 0.75 expertly, 0.55 well, 0.35 modestly, below that none.
- Welding: with two pieces and flux on the anvil, the spot moves to the second piece and two blows weld them (TFC's own weld).
- New station actions and data: action "blow" (score) replaces "strike" and "weld"; the station shares mode (forge, weld or none), strength, spot, done and left.
- TFC's renderer leaves the piece out while it is being hammered (AnvilHammerMixin, ordinal 1), so the station can draw it changing shape.

## Kept

- The first anvil (TFC's eight technique buttons, the work bar, the rules, the weld button) is not deleted: it is in archive/anvil-classic in the repository, with a README on restoring it, and tagged anvil-classic in git. It is not built into the mod.

# Hands-On TerraFirmaCraft 1.0.71 (Minecraft 1.21.1, NeoForge)

## Fixed

- Knapping: when the last piece is taken and too little is left in the hand for another, the station closes by itself once the piece has flown into the inventory. It used to stay open on an empty view until Escape or E.

# Hands-On TerraFirmaCraft 1.0.70 (Minecraft 1.21.1, NeoForge)

## Fixed

- Knapping: the piece is held closer to the eye, under half a block away, so no block around the player can cut into it. The whole knapping layout (camera distance, squares, result) is drawn at 0.45 of its earlier size, so it looks the same on screen. In a modpack (Sodium, Iris) the drawing over the world from 1.0.68 did not hold once the camera settled, and the block looked at to open knapping, which clear view never fades, covered part of the piece.

# Hands-On TerraFirmaCraft 1.0.69 (Minecraft 1.21.1, NeoForge)

## Fixed

- Knapping: the piece is set to draw over the world every frame, not only when the scene is ready. In a modpack with Sodium and Iris the looked-at block still covered part of the piece until the first click.

# Hands-On TerraFirmaCraft 1.0.68 (Minecraft 1.21.1, NeoForge)

## Fixed

- Knapping: the piece and the finished result are drawn over the world (NodeView.setOnTop). The block the player looked at to open knapping is the station's own block, which clear view never fades, so it could cover the lower part of the piece.

# Hands-On TerraFirmaCraft 1.0.67 (Minecraft 1.21.1, NeoForge)

## Fixed

- Knapping: the first click after taking a piece knocks a square of the fresh slab. The taken piece's flight was drawn as a Diegesis screen overlay, which stayed open (dimming the view) and took the next click for itself; it is now drawn from NeoForge's ScreenEvent.Render.Post and never takes a click.
- Knapping: blocks between the camera and the piece fade out (clear_view blocks in knapping.json). Since the camera looks forward, a block beside the player could draw over the piece.

# Hands-On TerraFirmaCraft 1.0.66 (Minecraft 1.21.1, NeoForge)

## Changed

- Knapping: the camera looks forward instead of down, and the piece stands tilted 55 degrees toward it, in the same place on the screen. The scene's 25 squares are now laid out one by one on the tilt (knapping.json), with an empty "board" node on their top that drags are worked out on (StationView.pointerOn), so clicks and drags still land on the square under the cursor.
- Knapping: the finished piece lies flat and still to the right of the slab, facing the camera, instead of floating like a dropped item.
- Knapping: a taken piece flies into the inventory from where it was clicked. It comes onto the cursor and is put away at once (so knocks still land on the next slab), and the knapping scene turns off Diegesis's own gain flight, which always started from the middle of the screen.

# Hands-On TerraFirmaCraft 1.0.65 (Minecraft 1.21.1, NeoForge)

## Changed

- Knapping: the piece sits higher on the screen and closer, facing the camera almost flat-on, clear of the item strip. Only the scene's camera moved (knapping.json), so clicks and drags still land on the square under the cursor.

# Hands-On TerraFirmaCraft 1.0.64 (Minecraft 1.21.1, NeoForge)

## Fixed

- Knapping: a taken piece leaves the result spot at once. The fresh slab came up, but the taken head kept floating beside it, because the station's result was only refreshed on the next knock.
- Knapping: a quick drag knocks off every square it crosses, each with its own sound. The drag used to knock only the square under the cursor each frame, skipping the ones passed between two frames.
- Knapping: the knock sound and dust come from the kind of knapping the server names, not from the stack in hand, so they keep playing after TFC uses up the last of the held rocks or clay.

# Hands-On TerraFirmaCraft 1.0.63 (Minecraft 1.21.1, NeoForge)

## Fixed

- The mod list's description said Shift and use opens TFC's screen. It never did: TFC's screen opens from the sheet of paper beside the block in the station view, and the description now says so.

## Documentation

- README: with Carry On installed, Shift and use with an empty hand is Carry On's pick-up, not TFC's sneak action.

# Hands-On TerraFirmaCraft 1.0.62 (Minecraft 1.21.1, NeoForge)

## Fixed

- Anvil: shift-clicking a hammer from the item strip puts it on the hammer place, and flux on the flux place. The anvil's slot groups are now tried hammer, flux, work piece, second piece: TFC lets a metal hammer lie on the work spot (it can be heated), so the hammer used to land there and TFC then asked for a hammer.

## Documentation

- README: current controls (what opens each station, Shift and the firestarter lights fires), the crucible's scrolling list, and the bellows buttons and thermometers of the blast furnace and firebox.

# Hands-On TerraFirmaCraft 1.0.61 (Minecraft 1.21.1, NeoForge)

## Fixed

- Knapping: after a finished piece is taken, the fresh slab takes knocks at once. The piece now goes straight into the inventory instead of onto the cursor (a carried stack kept knocks from landing), and the new slab's squares all stand again (the last piece's knocks no longer carry over).
- The knapping pattern, the quern's turn and the gold pan's swirl now reach other players and the view reliably: they were changed in place, which the station never sent on.
- The firepit, grill and pot open their hands-on view with a firestarter or another tool in hand, where TFC would only open its screen. A firestarter lights them as in TFC: hold Shift and use it. A bucket or jug still gets TFC's own use.

## Showcase

- Guide book and the firepit and grill signs say how to light fires: hold Shift and use the firestarter.

# Hands-On TerraFirmaCraft 1.0.60 (Minecraft 1.21.1, NeoForge)

## Fixed

- A crucible under a blast furnace shows the whole of its box of what is melted: there the view's camera sits up in the furnace, whose underside hid the top of the box, so the box comes forward to just behind the crucible's top. A crucible in the open keeps the box where it was.

# Hands-On TerraFirmaCraft 1.0.59 (Minecraft 1.21.1, NeoForge)

## Fixed

- The blast furnace, charcoal forge, crucible and firebox open their hands-on view whatever is in hand, a firestarter too. Before, an item none of their places takes (a firestarter, ore at the blast furnace) fell through to TFC's own screen, which is all TFC does with it there. A firestarter still lights them as in TFC: hold Shift and use it.

# Hands-On TerraFirmaCraft 1.0.58 (Minecraft 1.21.1, NeoForge)

## Fixed

- Each thermometer is now drawn as the device's own TFC screen draws it. TFC's blast furnace, firebox and crucible screens set their bar two pixels lower than the firepit's, under the same marker, so at full heat the marker sits right on the bar's top edge there; the hands-on thermometer used the firepit's layout everywhere and showed the marker two pixels lower. The firepit, grill, pot and forge thermometers also draw from their own TFC textures.

# Hands-On TerraFirmaCraft 1.0.57 (Minecraft 1.21.1, NeoForge)

## Fixed

- Every thermometer (firepit, grill, pot, forge, crucible, firebox, blast furnace) now reads the very heat TFC's own screen shows, at the same mark: it comes from the server each moment, as TFC's screen has it, instead of the block's copy on the player's side, which lagged behind. The blast furnace's ore, fuel and flux counts come the same way.

# Hands-On TerraFirmaCraft 1.0.56 (Minecraft 1.21.1, NeoForge)

## Changed

- The blast furnace is set out as the firebox is: the flat bellows button on the front of the TFC bellows beside it, where the chimney over the bellows leaves it in sight, and TFC's thermometer on the furnace's front edge next to it. The thermometer alone tells the heat and what is inside on hover.
- The standing thermometers at the firebox and the blast furnace are the right way up: hot at the top, as on TFC's screens.

# Hands-On TerraFirmaCraft 1.0.55 (Minecraft 1.21.1, NeoForge)

## Changed

- The firebox is seen from the front, as it stands under a kiln: its sixteen fuel places stand four by four on its front face.
- The firebox's bellows button is the flat one the forge has, on the front of the TFC bellows beside it (a kiln built over the bellows hides its top). TFC's thermometer stands between the firebox and the button, and alone tells the heat on hover.
- Showcase world: a working kiln (lit firebox with bellows, grate, fire brick chamber with unfired pottery inside, tinted glass to look in) and a full blast furnace (crucible under it, tuyere, bellows, five layer chimney, charged with ore, flux and charcoal, lit).

# Hands-On TerraFirmaCraft 1.0.54 (Minecraft 1.21.1, NeoForge)

## Changed

- The scroll handle on the crucible's box of what is melted can be clicked and dragged, as on TFC's own screen; the mouse wheel still scrolls it too.

# Hands-On TerraFirmaCraft 1.0.53 (Minecraft 1.21.1, NeoForge)

## Changed

- The crucible's box of what is melted is a third bigger and leans further toward the player.
- When a crucible holds more metals than the box shows at once, the mouse wheel over the box scrolls through them and the scroll handle follows.
- Showcase world: its crucible starts full, with nine things waiting to melt and eight metals already molten.

# Hands-On TerraFirmaCraft 1.0.52 (Minecraft 1.21.1, NeoForge)

## Changed

- The sewing table and the scribing table no longer have stations: both keep TFC's own screens.
- At the charcoal forge, TFC's thermometer lies flat between the forge and the bellows button, and it alone tells the heat on hover.
- The crucible's view: its nine places lie on its top in a three by three grid, each empty one outlined in white; the place for the mold or vessel sits on the crucible's front lip, tilted to the player; and TFC's box of what is melted in it (the melt, and each metal with its amount and share, scrolled with the wheel) stands above the crucible. The view looks a little further up so the whole box shows.

# Hands-On TerraFirmaCraft 1.0.51 (Minecraft 1.21.1, NeoForge)

## Changed

- The large vessel's lid rests further to the side, clear of the places in the vessel's mouth.

# Hands-On TerraFirmaCraft 1.0.50 (Minecraft 1.21.1, NeoForge)

## Fixed

- After the salad view closed, the hotbar and chat stayed shifted half off the screen. The view closes at the usual pace again, still without the bowl sinking away first.

# Hands-On TerraFirmaCraft 1.0.49 (Minecraft 1.21.1, NeoForge)

## Changed

- The salad bowl's place outlines are half see-through white.

# Hands-On TerraFirmaCraft 1.0.48 (Minecraft 1.21.1, NeoForge)

## Changed

- The salad bowl's empty places are white outlines with the bowl showing clearly through them.
- The salad view closes at once, without the bowl first sinking out of sight.

# Hands-On TerraFirmaCraft 1.0.47 (Minecraft 1.21.1, NeoForge)

## Changed

- The salad view shows TFC's own placed bowl (wooden, or ceramic for a ceramic bowl in hand), with the five places lying inside it. Each empty place is a white-bordered square you can see the bowl through, just a little greyed.

# Hands-On TerraFirmaCraft 1.0.46 (Minecraft 1.21.1, NeoForge)

## Changed

- The salad bowl's view: the bowl is turned round with its open side away from the player, the five places for food lie in the bowl itself, each empty place shows a faint square, and the finished salad appears on the right.

# Hands-On TerraFirmaCraft 1.0.45 (Minecraft 1.21.1, NeoForge)

## Changed

- The loom and hide scraping no longer have stations: both are worked in the world in TFC itself, with no screen to replace.
- The powderkeg's lid rests further off the keg's top, clear of the powder places it used to hide.
- The large vessel's lid works like the barrel's and the powderkeg's: it rests propped tilted just off the top, a click swings it down onto the vessel and seals it, and a click on the sealed vessel lifts it back off. It is the vessel's own lid, in its own glaze.

# Hands-On TerraFirmaCraft 1.0.44 (Minecraft 1.21.1, NeoForge)

## Changed

- The crate no longer has a station: it keeps TFC's own click-to-store, which needs none.
- The powderkeg's lid works like the barrel's: it rests propped and tilted just above the keg's top, a click swings it down into the keg and seals it, and a click on the sealed keg lifts it back off. It is a solid lid now, the keg's own red sheet, not a paper-thin plate beside the keg.

# Hands-On TerraFirmaCraft 1.0.43 (Minecraft 1.21.1, NeoForge)

## Fixed

- The gold pan always spun the same way, whichever way it was swirled. It now turns the way the hand goes round, either way, and both ways wash it the same.

# Hands-On TerraFirmaCraft 1.0.42 (Minecraft 1.21.1, NeoForge)

## Changed

- The log pile no longer has a station: it opens TFC's own screen as before.
- The crate's view no longer has the paper for TFC's screen. TFC's crate has no screen of its own (things go in with a click), so it only closed the view.
- The nest box's view lays its four places a little in from the corners, nearer the middle.
- The large vessel's and the powderkeg's lids, lying beside them in their views, are now the real lid: drawn from TFC's own model of that very block sealed, so a glazed vessel shows its own colour and the powderkeg its own lid.
- At the charcoal forge, the paper for TFC's screen lies level with the forge's top, so a forge sunk in the ground no longer hides it, and the bellows button sits on the end of the bellows next to the forge.

# Hands-On TerraFirmaCraft 1.0.41 (Minecraft 1.21.1, NeoForge)

## Changed

- In the charcoal forge's view, the two V rows of places move up and the four extra places (for molds and vessels) now run in a row along the bottom of the forge. The view looks a little nearer, so even with a full inventory the inventory drawer covers none of the forge's places.
- The bellows button now lies on top of the real bellows beside the forge, whichever side it stands on.

# Hands-On TerraFirmaCraft 1.0.40 (Minecraft 1.21.1, NeoForge)

## Changed

- The charcoal forge's view lays out its places as TFC's forge screen does: the charcoal in the lower V, what is heated in the V above it, and the four extra places in a column on the right. Everything lies flat on the forge. Outside the view the forge looks as TFC draws it.
- The bellows at the forge is now a flat bellows button on the forge's near corner: click it to pump. Pressing and pulling it down still works too.

## Fixed

- The bellows handle at the forge, the blast furnace and the firebox jumped out of sight when used and could not be clicked again.

# Hands-On TerraFirmaCraft 1.0.39 (Minecraft 1.21.1, NeoForge)

## Changed

- While the pot's view is open, the crossbar the pot hangs from and the pot's handle are left out, so they no longer hide what is in the pot. They come back when the view is closed.

# Hands-On TerraFirmaCraft 1.0.38 (Minecraft 1.21.1, NeoForge)

## Changed

- In the pot's view, each thing in the pot lies on its own one of the five places (the four corners and the middle), so it is plain which are full and where more can go. Drop something on a place to put it there. Outside the view the pot looks as TFC draws it.

## Fixed

- Only one thing could be put into the pot: the drop area over the water caught every click and filled the first free place, so dropping on a full place did nothing. Drops now go to the place under the cursor.
- Looking at a grill or a quern showed TFC's red box around the place aimed at, for a click that with the station on opens the station instead. They show the plain outline now.

# Hands-On TerraFirmaCraft 1.0.37 (Minecraft 1.21.1, NeoForge)

## Added

- The grill and the pot get the firepit's logs: the next three lean on the stones beside the fire as their own wood, roll down the pile and tumble into the fire as it takes them, and one burns in the middle while it is lit. In their views, logs are put in front of the pile, with the grey log showing while that place is empty.
- The grill's and the pot's views have TFC's thermometer, propped on the front stones beside the logs (laid flat by the fire it would be hidden under the grate or the pot). Hovering it or the flames tells the heat.

## Fixed

- What lies on the grill faced away from the player; it is turned round.
- Things on the grill flickered through each other where they touched; each now lies a hair above the one before.

# Hands-On TerraFirmaCraft 1.0.36 (Minecraft 1.21.1, NeoForge)

## Added

- The firepit's view has TFC's thermometer from its own firepit screen, lying on the stones between the logs and the fire, its marker showing how hot the fire is. Hovering it tells the heat.

## Changed

- In the firepit's view, the fire's heat now shows when hovering the flames above the food, not a thin strip low in the pit behind it.

# Hands-On TerraFirmaCraft 1.0.35 (Minecraft 1.21.1, NeoForge)

## Changed

- The firepit's flames are lower, so what is cooking can be seen.
- The food cooking on a firepit now stands at the front of the fire, where it is seen in the world as well as in the firepit's view. When it is done it hops from there onto its stone.

# Hands-On TerraFirmaCraft 1.0.34 (Minecraft 1.21.1, NeoForge)

## Fixed

- With logs all of one wood, the firepit's logs never rolled down the pile or tumbled into the fire: when the fire took a log, the last one just vanished. The fire takes the front log and moves the rest down in the same moment, so the pile looked the same as one with its back log taken out. The firepit now goes by the fire's own burning time, which jumps up as it takes a log, so the front log tumbles in and the rest roll down whatever the wood, when lit and as each log burns out.

# Hands-On TerraFirmaCraft 1.0.33 (Minecraft 1.21.1, NeoForge)

## Fixed

- The firepit's logs could jump instead of rolling or falling. The game often stalls for a moment as the firepit changes, and the movement skipped ahead past it; now each firepit's movement waits out a stall instead, so the logs always roll down the pile and tumble into the fire. The movement is a little slower too.
- When the fire takes two logs at once (as it often does when lit), they tumbled in on top of each other; now one goes in after the other.
- A new firepit in the place of an old one could start by showing the old one's logs falling.
- Changes made while nobody was looking at the firepit are no longer played late when it comes into view.
- Shift clicking food into the firepit's view showed it on the place for logs, where it never went (the food stayed in the inventory). Shift clicks now go where the firepit takes them: logs to the logs, food over the fire. The same for the grill and the pot.

# Hands-On TerraFirmaCraft 1.0.32 (Minecraft 1.21.1, NeoForge)

## Changed

- When food finishes cooking on the firepit, it hops from over the fire onto its stone on the ring, in the firepit's view and in the world alike.

# Hands-On TerraFirmaCraft 1.0.31 (Minecraft 1.21.1, NeoForge)

## Fixed

- In 1.0.30 the firepit's finished food lost its movement in the firepit's view as it arrived on the stones and was taken. The view draws it again, with its movement, while it is open; the rest of the time the food lies on the stones in the world as before.

# Hands-On TerraFirmaCraft 1.0.30 (Minecraft 1.21.1, NeoForge)

## Changed

- What the firepit has finished cooking lies on the front stones of its ring in the world, where the firepit's view has it, not only while the view is open.

# Hands-On TerraFirmaCraft 1.0.29 (Minecraft 1.21.1, NeoForge)

## Changed

- The log burning in the firepit lies in the middle of the fire.
- When the firepit takes its next log, that log tumbles off the pile into the fire, and the logs behind it roll down the pile to their new places. The movement stays low, under anything cooking over the fire, and only on a plain firepit: a grill, a pot or a stove keeps TFC's own look.

# Hands-On TerraFirmaCraft 1.0.28 (Minecraft 1.21.1, NeoForge)

## Fixed

- The firepit hid one of its logs. TFC takes the log that burns out of its fuel slots as it catches, so the first slot holds the next log to burn, not the burning one. Now one log burns in the fire while it is lit, the next three wait on the pile beside it, each in its own wood, and the log the player puts in floats in front of the pile again, where it was.

# Hands-On TerraFirmaCraft 1.0.27 (Minecraft 1.21.1, NeoForge)

## Changed

- The place to put logs on the firepit is the top log of the pile beside it, instead of a log floating in front. All three waiting logs lean on the pile; click the top one to put logs in or take one back. While it is empty, TFC's oak log shows there in grey.

# Hands-On TerraFirmaCraft 1.0.26 (Minecraft 1.21.1, NeoForge)

## Changed

- The firepit's waiting logs show their bark and rings finer, two texture pixels to each pixel of the log, the same for every wood.

# Hands-On TerraFirmaCraft 1.0.25 (Minecraft 1.21.1, NeoForge)

## Fixed

- The firepit's view turned to whichever side the player came from, so the waiting logs and the paper for TFC's screen swapped sides. The firepit is now always seen from the same side, as the grill and pot are: the waiting logs and the place to put logs on the left, the paper on the right.
- Only two of the three waiting logs were shown. All three lean on the stones now.
- The waiting logs' bark was squeezed, differently for each wood. Each log now shows its bark at the block's own pixel size, the same for every wood.

# Hands-On TerraFirmaCraft 1.0.24 (Minecraft 1.21.1, NeoForge)

## Fixed

- The firepit's waiting logs lay on the wrong side of the pit, and showed TFC's burning-log colours: one looked burnt, and all of them glowed when the fire was lit. They now lean on the other side and are drawn as the logs they are, in their own wood (birch, kapok, oak and the rest), never alight. Only the log in the middle burns.

## Changed

- The log on the fuel place floats there as an item, to take back or add to, instead of leaning with the others.

# Hands-On TerraFirmaCraft 1.0.23 (Minecraft 1.21.1, NeoForge)

## Changed

- The firepit shows one log in the fire, the one burning. The logs waiting their turn lean on the stones beside the pit, close by, and change colour as they dry, as TFC's logs in the fire do.
- The place to put logs is the front of that pile. While it is empty it shows TFC's oak log in grey, see-through.
- The firepit's two finished-item places lie on the stones of the ring, under the food.

# Hands-On TerraFirmaCraft 1.0.22 (Minecraft 1.21.1, NeoForge)

## Fixed

- Right clicking a barrel with a bucket, jug or other fluid container opened the barrel instead of filling or emptying it. It now fills or empties the barrel as TFC does, without opening it.

# Hands-On TerraFirmaCraft 1.0.21 (Minecraft 1.21.1, NeoForge)

## Changed

- The barrel's lid is TFC's own lid, in the barrel's wood, instead of a wooden plank. It rests tilted just off the barrel's top, to the side, leaving the mouth clear.
- Putting the lid on swings it down onto the barrel, then seals it; taking it off lifts it back to where it rests.
- The places to set a bucket or jug, to fill or empty the barrel, sit higher, beside the barrel's upper half instead of on the ground.

## Fixed

- After sealing a barrel, the barrel looked open until the player left it and came back. The lid now stays on the barrel while it is sealed.

# Hands-On TerraFirmaCraft 1.0.20 (Minecraft 1.21.1, NeoForge)

## Fixed

- Knapping clicks could strike a square next to the one under the cursor. Each square's place to click is now exactly the square's top, flush with its neighbours, so the square under the cursor is always the one knocked off.

## Changed

- Knapping is seen from more above, so the piece faces the player.
- Holding the click and dragging across the piece knocks off every square the cursor passes over, as on TFC's knapping screen.

# Hands-On TerraFirmaCraft 1.0.19 (Minecraft 1.21.1, NeoForge)

## Fixed

- On a stone anvil, the pieces, flux and hammer landed away from where the player put them, and the hammer and flux lay upside down, whenever the anvil was used from any side but one. A stone anvil has no front, so its view turned to whichever side you came from, while the items always lay the same way. The view now keeps to one side, and the items lie as on a metal anvil, each on its own picture, from whatever side you use it.

# Hands-On TerraFirmaCraft 1.0.18 (Minecraft 1.21.1, NeoForge)

## Fixed

- Stone anvils now have a view of their own. The camera stands further back, so the whole top of the block shows above the work bar. The faint pictures of where the piece, the second piece, the flux and the hammer go now sit on the stone's top, where TFC lays those items. The weld button sits on the top's near corner, clear of the hammer.

## Checked

- Every metal anvil (copper, bronze, wrought iron, steel and the rest), facing any way, uses the same view as the copper anvil.

# Hands-On TerraFirmaCraft 1.0.17 (Minecraft 1.21.1, NeoForge)

## Fixed

- The faint slot pictures on the anvil were upside down; they read the right way up now.
- The two ingot pictures touched, and the main ingot as TFC draws it covered the second ingot's picture, which then looked like an empty box. The pictures are smaller and spaced apart, the second one at the far end, and the main ingot's place matches where TFC draws it.
- The flux lies on the place the player clicks to put it there.

## Changed

- The anvil's work bar sits a little higher.

# Hands-On TerraFirmaCraft 1.0.16 (Minecraft 1.21.1, NeoForge)

## Fixed

- The second ingot on the anvil (the one to weld) could not be taken off: the hidden weld zone lay over it, and the places to click were much smaller than the ingots as drawn. Both ingots now come off with a click anywhere on them, as in TFC's screen.

## Changed

- The weld button is TFC's own, lit when a weld can be struck, and sits on the tip of the anvil's horn (the right end).

# Hands-On TerraFirmaCraft 1.0.15 (Minecraft 1.21.1, NeoForge)

## Changed

- The anvil's plan book tilts toward you (1.0.14 had tilted it away by mistake).
- On the anvil, the flux lies a little toward the horn, clear of the ingots, and the hammer is mirrored so it points away from the flux. The station's flux place and its faint picture moved with it.

# Hands-On TerraFirmaCraft 1.0.14 (Minecraft 1.21.1, NeoForge)

## Changed

- The anvil's work bar sits a little higher, clear of the technique buttons, and the plan book is tilted further toward you.

# Hands-On TerraFirmaCraft 1.0.13 (Minecraft 1.21.1, NeoForge)

## Changed

- The anvil's work bar floats higher again, with the technique buttons moved up right under it and the plan's rules just above it.

# Hands-On TerraFirmaCraft 1.0.12 (Minecraft 1.21.1, NeoForge)

## Changed

- The hammer lies on the anvil a little further toward the horn and turned over, so it no longer covers the flux. Its place at the anvil station, and its faint slot picture, moved with it. (With the anvil station switched off, TFC lays the hammer as before.)

# Hands-On TerraFirmaCraft 1.0.11 (Minecraft 1.21.1, NeoForge)

## Fixed

- The count on a stack carried over a station (and on the hand tray) drew its grey shadow over the white number, at every station. The number is in front again, as the slot counts have been since 1.0.6.

# Hands-On TerraFirmaCraft 1.0.10 (Minecraft 1.21.1, NeoForge)

## Changed

- The anvil's view is higher and closer, looking down with the anvil at the top. The work bar sits right above the technique buttons, and the plan book is larger, on the left.
- Each empty place on the anvil shows TFC's own faint slot picture, see-through: the ingot, the second ingot, the flux and the hammer.
- The plan's rules sit over the bar and are drawn as on TFC's screen, with the frame that shows when the step must come (last, second last, third last, not last), green once met.
- Under a resource pack that writes numbers over TFC's work bar (such as Perfected Anvil Helper), the numbers show on the bar too. The buttons and rules always use TFC's own art, so they stay readable under packs made for another TFC version.

# Hands-On TerraFirmaCraft 1.0.9 (Minecraft 1.21.1, NeoForge)

## Changed

- The anvil is seen from its other side.
- The wooden scale with iron and copper pegs is gone. TFC's own work bar floats in front of the anvil, tilted to you, drawn from TFC's anvil texture exactly as TFC's screen draws it: the green work arrow and the red target mark (or TFC's range brackets, when the server gives one) sit on the same pixel as on the screen, one per point of work. A resource pack that adds ticks or numbers to TFC's anvil bar shows on it too.
- The plan's rules sit under the bar as TFC's icons on green buttons once met, red until then.

# Hands-On TerraFirmaCraft 1.0.8 (Minecraft 1.21.1, NeoForge)

## Changed

- The anvil is seen from its side. Its eight techniques are buttons lying in front of it, drawn with TFC's own button and icon for each and laid out as on TFC's anvil screen: light hit, medium hit, punch and bend over hard hit, draw, upset and shrink. Before, they were faint chalk marks spread over the anvil. The hammer comes down on the piece.
- The wooden work scale runs left to right in front of the anvil, as TFC's work bar does, and the plan book sits beside it.

# Hands-On TerraFirmaCraft 1.0.7 (Minecraft 1.21.1, NeoForge)

## Fixed

- Stepping away from the quern no longer flashes: for a moment no handstone was drawn, then TFC's jumped back to its own angle. Now TFC's handstone takes over exactly where your hand left it and turns smoothly back to its resting angle.
- The quern's view comes from the side you stand on, so stepping in and out no longer swings the camera round the quern. The handstone starts at the angle TFC shows it at.

# Hands-On TerraFirmaCraft 1.0.6 (Minecraft 1.21.1, NeoForge)

## Fixed

- The quern's handle could not be taken again once the stone had turned part way: its zone drifted away from the wooden peg. The zone now sits on the peg wherever the turn leaves it.
- Item counts at every station drew their dark shadow over the white number. The number is in front again.

# Hands-On TerraFirmaCraft 1.0.5 (Minecraft 1.21.1, NeoForge)

## Fixed

- The quern's flour can be taken at the station: it lies on the ledge with its count, and a click picks it up. Before, it could not be reached there.
- The grain on the quern showed twice, once with its count and once as TFC draws it, cutting through each other. While you work the quern, only the station's grain and flour are drawn.
- The quern's handle zone is the wooden peg on the handstone, and it goes round with the stone. Before, it covered the whole stone, so the grain and flour under it could not be clicked.

# Hands-On TerraFirmaCraft 1.0.4 (Minecraft 1.21.1, NeoForge)

## Fixed

- Turning the quern showed two handstones: the one in your hand, turning, and TFC's own, standing still and cutting through it. While you work the quern, TFC now leaves its handstone out, and only the turning one is drawn.

# Hands-On TerraFirmaCraft 1.0.3 (Minecraft 1.21.1, NeoForge)

## Fixed

- A station no longer draws its own parts on the block while nobody is working it. Before, an empty quern showed a handstone that was not there, and the barrel, large vessel and powderkeg had a loose lid of planks beside them, the anvil its board and paper, and every station with a TFC screen its sheet of paper. Now TFC draws the block as usual, and the station's parts appear only while someone works it.

# Hands-On TerraFirmaCraft 1.0.2 (Minecraft 1.21.1, NeoForge)

## Fixed

- On a dedicated server, changing a station switch in `handson_tfc-server.toml` while the server runs now reaches the players already online. Before, their game kept the old switch until they rejoined, and the block did nothing when clicked: the client took the click for a station the server no longer opened.

## Tested

- Two players on a dedicated server at the same quern, crucible, anvil and barrel: both see each other's changes live, and taking the same item at once neither copies nor loses it.
- On that server, the barrel switched off and on again while both players stayed online: both got TFC's barrel screen, then the station again, without rejoining.

# Hands-On TerraFirmaCraft 1.0.1 (Minecraft 1.21.1, NeoForge)

## Fixed

- A firestarter, torch, flint and steel, bucket, jug or any other tool or fluid container in hand no longer opens a device station (firepit, grill, pot, forge, crucible and the rest). It gets TFC's own use again: lighting the fire, filling the pot. Before, the pot took any of them as an ingredient and opened its station instead.
- The blast furnace's tuyere slot, and every other device slot, now also follows the slot rules TFC keeps on the block entity. Before, the tuyere slot took any item.
- Output slots (quern flour, barrel's returned container, firepit outputs, mold table casts) refuse items in the slot storage itself, not only in the station's rules.
- Logs and other fuel shift-clicked into a pot or grill go into the fire only. Before, the extra logs spilled into the soup ingredients or onto the grate.
- A mold or vessel shift-clicked into the crucible goes to the pouring spot, where TFC fills it. Before, it went into the melt.
- The grill, pot, nest box, charcoal forge and quern no longer draw their contents twice (once by TFC, once by the station). The station's slots now sit exactly where TFC draws the items.
- README: TFC's screen was documented as sneak and use, which gives TFC's sneak action instead. The config file is `config/handson_tfc-server.toml`, overridable per world in `serverconfig/`.

## New

- A sheet of paper beside every station that has a TFC screen (anvil, barrel, firepit, grill, pot, charcoal forge, crucible, large vessel, powderkeg, nest box, crate, blast furnace, firebox, log pile, sewing table, scribing table). Clicking it opens TFC's usual screen.

## Tests

- 20 GameTests (`gradlew runGameTestServer`, dev only, not in the jar). They run every station's own logic on real TFC blocks, with full crafts where the station drives one:
  - quern flour with handstone wear;
  - a copper sheet forged blow by blow by TFC's rules, and a weld;
  - a stone knife head, wool cloth over 16 loom passes, a scraped hide;
  - a creeper banner pattern sewn, a named item at the scribing table;
  - salads from bowls in hand, a panned deposit, a barrel filled from a bucket and sealed;
  - plus the config switches, the prospector's pick and sneak rules, and items given back on leaving.

# Hands-On TerraFirmaCraft 1.0.0 (Minecraft 1.21.1, NeoForge)

First release. A fork of Hands-On Fishing by Pocky (MIT), rebuilt for TerraFirmaCraft 4.2.16 on Pocky's Diegesis library.

## New

- In-world stations for 24 TFC blocks: quern, anvil (stone and metal, with welding and a plan book), knapping (rock, clay, fire clay, leather, goat horn, TFC Textile insulation), upright barrel, firepit and stove, grill, pot and stove pot, charcoal forge with bellows, crucible, blast furnace, firebox, mold table, loom, scraping, sewing table (with a pattern book), scribing table, salad bowl, sluice, gold pan, large vessel, powderkeg, nest box, crate and log pile.
- Every station works on TFC's own block entity inventory or TFC's own container. TFC's recipes, timers, heat, wear and rules decide every result, and hoppers and other automation keep working.
- Sneak and use keeps TFC's screen. Holding a prospector's pick, a firestarter, a bucket, a bowl or another item the block does not take keeps TFC's own block use.
- Server config `handson_tfc-server.toml`: one switch per station, synced to clients.
- Item tag `handson_tfc:knapping_inputs` for the items that open knapping.

## How it works (for modpack makers)

- Block stations bind Diegesis slot groups to ranges of TFC's item handler slots and call TFC's public methods: `AnvilBlockEntity.work/weld/chooseRecipe`, `QuernBlockEntity.startGrinding`, `BarrelBlock.toggleSeal`, `LoomBlockEntity.onRightClick`, `ScrapingBlockEntity.onClicked`, `BellowsBlockEntity.onRightClick`.
- Knapping, sewing, scribing and salads drive TFC's own containers (`KnappingContainer`, `SewingTableContainer`, `ScribingTableContainer`, `SaladContainer`), made on the server for the player and never shown.
- One mixin: an accessor for the quern's recipe timer, so a full turn of the handle finishes TFC's grind on its next tick.
- No recipe types of its own: KubeJS TFC and data-pack recipe changes apply as they are.
- Requires TerraFirmaCraft 4.2.16+ and Diegesis 1.0.0-beta.23+.

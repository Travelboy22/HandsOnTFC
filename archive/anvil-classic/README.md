# Classic anvil (archived)

The first hands-on anvil of Hands-On TerraFirmaCraft, as shipped up to 1.0.71: the piece on the anvil face, TFC's eight
technique buttons in front of it (drawn with TFC's own button art), TFC's work bar floating above them, the plan's three
rules, a weld button on the horn, and the plan book beside the anvil.

It was replaced in 1.0.72 by the hammer anvil (telegraphed light, medium and heavy blows). The user wanted this version kept,
not deleted. It is not compiled into the mod: this folder is outside `src`.

Also tagged in git: `anvil-classic` points at the last commit with this anvil live (`git checkout anvil-classic`).

## Files

- `java/station/AnvilStation.java`, `java/station/AnvilLogic.java`: the station type, slots, and the server's strike, weld and plan actions.
- `java/client/AnvilBehavior.java`: the client side (buttons, hammer blow, work bar, rules).
- `java/client/AnvilBook.java`: the plan book (still used by the new anvil, kept here as it was).
- `java/client/WorkBarPainter.java`, `TfcButtonPainter.java`, `RulePainter.java`, `WeldButtonPainter.java`, `SlotHintPainter.java`: painters for the bar, buttons, rules, weld button and slot pictures.
- `java/client/HandsOnTFCClient.java.txt`: the client setup as it registered this anvil (and reloaded the painters).
- `scenes/anvil.json`, `scenes/rock_anvil.json`: the two scenes (metal anvil, stone anvil).

## Restoring it

Copy the Java files back into `src/main/java/dev/travelboy/handson_tfc/` (station and client), the scenes into
`src/main/resources/assets/handson_tfc/diegesis/scenes/`, and register `AnvilBehavior` for `AnvilStation.ID` and
`AnvilStation.ROCK_ID` in `HandsOnTFCClient` as the archived copy shows. Or simply check out the `anvil-classic` tag.

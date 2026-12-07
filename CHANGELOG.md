# Changelog

## 2.0.0

- Works with current JEI again: JEI rewrote its ingredient list, which broke the old hooks.
- Now for Minecraft 26.3, 26.1.2, 1.21.1 and 1.20.1 (Fabric and NeoForge, Forge on 1.20.1), rebuilt on the new mod template.
- JEI and REI are hidden through their own "hide when not searching" behaviour, which this mod switches on. A future change in a recipe viewer now turns the hint off instead of crashing the game.
- Needs no other mod: Forge Config API Port, Fabric API and TxniLib are no longer used. Settings moved to `config/distraction_free_recipes.json` (the old `.toml` is not read).
- EMI is supported on 1.21.1 and 1.20.1, the versions it exists for.

## 1.2.0
- Added hide/show recipes button support
- Added help text support to EMI

## 1.1.0
- Added JEI and REI support
- Added option for help text rendering over the empty search list

## 1.0.0
- Initial release
# Fishing Made Better 1.20.1 Migration

## Source Baseline

- Original mod: Forge 1.12.2 in `../1.12.2`.
- Target template: multiloader Forge/Fabric 1.20.1 in this folder.
- A local git repository was initialized here and the untouched template was committed as `Baseline multiloader 1.20.1 template`.

## Completed

- Replaced the template mod id/package surface with `fishingmadebetter` and `net.theawesomegem.fishingmadebetter`.
- Added Forge and Fabric entrypoints.
- Added a common item definition list for the items registered by the 1.12.2 `ItemManager`.
- Added first-pass Forge and Fabric item registration for the migrated item ids.
- Copied the 1.12.2 `assets/fishingmadebetter` resources into the common module.
- Corrected assets into the `assets/fishingmadebetter` namespace folder.
- Converted `en_us.lang` to 1.20.1 `en_us.json` and updated basic item/block translation keys.
- Added a shared creative tab for the migrated item placeholders on both Forge and Fabric.
- Added icon assets for Fabric and Forge metadata.
- Registered the bait box block and BlockItem on both loaders.
- Added the bait box tooltip on its BlockItem.
- Updated the bait box blockstate/model JSON for 1.20.1 naming.
- Ported first-pass fish slice behavior: nutrition, saturation, display-name NBT tooltip helper.
- Ported first-pass fillet/scaling knife behavior: tier durability, shared tooltip, non-enchantable.
- Ported first-pass attachment item behavior for reels, bobbers, and hooks: old stat fields, durability/stack sizes, non-enchantable behavior, and tooltips.
- Ported first-pass fish tracker metadata and UI: vision/liquid/depth fields, tooltips, and basic water/lava/void right-click validation.
- Added default item-model aliases for registry ids that still use the old subfolder model files.
- Removed template `examplemod` entrypoints and mixin examples.
- Fixed Fabric remap packaging to use the development jar produced by Loom.
- Temporarily disabled Forge mixin reobf wiring until real mixins are migrated.
- Verified `gradlew build` succeeds for common, Fabric, and Forge.

## Migration Notes

- 1.12.2 Forge lifecycle/proxy code does not carry forward directly. The old `Primary`, `CommonProxy`, and `ClientProxy` responsibilities need to be split into common bootstrap, Forge event registration, Fabric callbacks, and client-only loader entrypoints.
- 1.12.2 capabilities need redesign. Forge capabilities still exist, but Fabric needs a separate storage/component approach or a common abstraction backed by loader-specific implementations.
- Custom fishing hook entities need a full 1.20.1 rewrite against modern entity registration, synced data, interaction, and renderer APIs.
- The old custom crafting recipe classes should be migrated to modern serializers or data-driven recipes where possible.
- Loot table paths and formats changed after 1.12.2. Existing JSON files need validation and likely relocation under `data/fishingmadebetter/loot_tables`.
- Resource loot tables were copied from 1.12.2 and still need in-game validation against 1.20.1 resource loading.
- Item behavior is partially ported. Bucket behavior, rod attachment storage/application, fish slicing/scaling recipes, tracker population result logic, and rod behavior still need to be ported from the old item subclasses.
- Tracker right-click validation is present, but actual fish detection results need the fishing data/storage layer.
- Knife crafting remainder behavior needs to be handled in modern recipe logic so crafting damages the tool instead of consuming it.
- The bait box block is registered, but its old block entity inventory/feed behavior has not been ported yet.
- JEI integration is not portable as-is. Re-add against a 1.20.1-compatible JEI API after core recipes/items are stable.

## Next Steps

- Convert language/resources to 1.20.1 formats and fix any broken model texture paths.
- Port item classes by behavior group: knives, fish slices, trackers, attachments, rods, buckets.
- Port the bait box block entity inventory/feed behavior.
- Rebuild fishing data storage and networking.
- Port custom hooks, renderers, HUD, and keybinds.
- Run `gradlew build` after each major slice and commit working checkpoints.

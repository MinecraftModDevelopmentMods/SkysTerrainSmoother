# Changelog

## 0.1.4.121012

- Smooth more natural soils, rock, terracotta and ice. Coarse dirt smooths without the BoP add-on and keeps its saved slab IDs.

## 0.1.3.121012

- Save unfinished terrain repairs so they can resume after a chunk unloads or the game restarts.
- Resume only recorded placements with unchanged blocks and supports; leave nearby player edits alone.
- Keep old terrain out of new smoothing passes when resuming a repair.
- Defer late terrain repairs until the surrounding chunks are fully loaded when Sable physics is installed.
- Start at most one owner repair per tick and bound readiness checks, while keeping unfinished work queued fairly.
- Keep normal block, physics and client notifications during repairs. Initial smoothing and ore rules are unchanged.

## 0.1.2.121012

- Choose separate smoothing settings for soil, sand and gravel, stone, snow, ice and other add-on materials.
- Add material and mod-support config pages with restart-safe saving and tooltips.
- Smooth gravel slopes with falling gravel slabs.
- Craft six gravel slabs from three gravel blocks, or combine two slabs back into gravel.
- Keep the pinned Mineralogy and OreSpawn jars available for Eclipse after sibling rebuilds.

## 0.1.1.121012

- Smooth packed ice and powder snow with matching pieces.
- Keep powder snow's sinking, freezing, leather-boot support and fog within each piece's footprint.
- Add powder-snow slab, step and corner recipes with bucket returns and volume-preserving rebuilding.
- Keep different crafting results on separate recipe-book buttons.
- Smooth full snow-block terrain with matching snow slabs, steps and corners.
- Keep grass transitions snowy beside higher snow-covered ground.
- Gentle surface terraces use full-width slabs at smoothing levels 2 and 3, giving each rise a wider tread.
- Grass slabs, steps and corners take on their snowy look as the surrounding terrain generates.

## 0.1.0.121012

- Updated for Minecraft 1.21.1 on NeoForge.
- Sand slabs keep their colour, orientation and waterlogging when upgrading.

## 0.1.0.120062 (unreleased)

- Bring surface and cave smoothing to Minecraft 1.20.6 on NeoForge.
- Use the matching Grass Slabs and Building Pieces versions.
- Use Mineralogy's natural rock pieces when its NeoForge build is installed.

## 0.1.0.120012 (unreleased)

- Bring surface and cave smoothing to Minecraft 1.20.1.
- Use the matching Grass Slabs and Building Pieces versions.

## 0.1.0.119041 (unreleased)

- Bring surface and cave smoothing to Minecraft 1.19.4.
- Use the matching Grass Slabs and Building Pieces versions.

## 0.1.0.118021 (unreleased)

- Bring surface and cave smoothing to Minecraft 1.18.2.
- Include the lower caves and taller terrain in newly generated chunks.
- Use the matching Grass Slabs and Building Pieces versions.

## 0.1.0.117011 (unreleased)

- Bring surface and cave smoothing to Minecraft 1.17.1.
- Use the matching Grass Slabs and Building Pieces versions.

## 0.1.0.116051 (unreleased)

- Bring surface and cave smoothing to Minecraft 1.16.5.
- Use the matching Grass Slabs and Building Pieces versions.

## 0.1.0.115021 (unreleased)

- Bring surface and cave smoothing to Minecraft 1.15.2.
- Use the matching Grass Slabs and Building Pieces releases.

## 0.1.0.114041

- Added Minecraft 1.14.4 support, including cave floors and all three smoothing levels.
- Kept existing sand slabs, colours, orientations and custom item data when upgrading from 1.12.2.
- Moved settings to TOML while preserving choices from the old CFG file.
- Added the native Mods Config screen and kept changes pending until Minecraft restarts.
- Kept Mineralogy's slabs and Building Pieces' steps and corners working together.

## 0.1.0.112021

- Added ingredient-based recipe unlocks, including slab recombination.

- Added Minecraft 1.12.2 support for new surface terrain and cave floors.
- Made level 3 the default for new configurations. Existing choices are kept.
- Used Building Pieces' built-in Mineralogy steps and corners at levels 2 and 3;
  no separate Mineralogy add-on is needed.
- Kept exposed grass beneath steps and corners, including snowy transitions.
- Improved narrow ledges without recreating full-block jumps. Fitting steps and
  corners can still smooth mixed uphill and downhill edges.
- Let thin snow, grass and flowers give way to valid transitions in new terrain.
  Deeper snow, trees, crops and existing saved chunks stay untouched.
- Added the Mods Config screen, help text and separate Mineralogy test profiles.
- Updated the dependency pins to released Grass Slabs 1.1.2.112021 and
  Building Pieces 0.3.8.112021, including the Eclipse development setup.

## 0.1.0.110021

- Added hardened clay transitions and smoothing for grass oasis patches added during decoration.
- Added smoothing on new cave floors, while preserving tunnel headroom.
- Kept pieces above ore veins introduced later during generation.
- Added falling ordinary and red sand slabs, including recombination recipes.
- Kept beach caps matched to terrain changed by biome decoration.
- Added support for the separate Biomes O Plenty terrain add-on.

- Added three smoothing levels for new dry Overworld surfaces.
- Reused Grass Slabs and Building Pieces, with optional Mineralogy rock slabs.
- Added an extension API for materials, finer shapes and protected areas.
- Kept existing chunks unchanged and avoided duplicate grass generation.

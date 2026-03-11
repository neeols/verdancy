
<img width="4000" height="1500" alt="Verdancy Thumbnail" src="https://github.com/user-attachments/assets/8e7d9bb5-130b-4b6d-b0df-20eeb63ac43a" />

**JSON-configurable custom plants for Minecraft 1.20.1 (Forge).**

Verdancy is a content framework mod for defining plants and special crops from JSON instead of hardcoding each one by hand. It loads config-driven definitions at startup, registers the corresponding blocks and items, generates the required assets and data, and injects them back into the game as runtime-generated packs.

## What Verdancy does

Verdancy is built around a simple idea: describe plant content in JSON, and let the mod handle registration and generated resources for you.

With the current source build, Verdancy supports:

- standard age-based crops
- ground plants
- bush crops with optional contact damage and status effects
- tall plants
- floating plants
- floating crops
- submerged plants
- submerged crops
- emergent plants
- special crops: **surface crops** and **gourd crops**

## Core workflow

1. Place JSON definition files in the Verdancy config folders.
2. Start the game.
3. Verdancy loads the definitions and registers blocks/items.
4. Verdancy generates blockstates, models, loot tables, recipes, language entries, and worldgen data as needed.
5. The generated resources are exposed through runtime-injected client/data packs.

That means the mod is effectively both a content loader and a startup-time asset/data generator.

## Supported config directories

Verdancy searches these locations at runtime:

- `config/verdancy/plants`
- `config/verdancy/crops`
- `config/verdancy/special_crops`

It also checks the same paths under `run/` in dev-style environments:

- `run/config/verdancy/plants`
- `run/config/verdancy/crops`
- `run/config/verdancy/special_crops`

## Generated output

At startup, Verdancy writes generated resources and data to a generated pack root (commonly under `run/verdancy_generated`) and injects that pack into both:

- **client resources**
- **server data**

This generated output includes, depending on the loaded definitions:

- blockstates
- block models
- item models
- loot tables
- language entries
- configured features
- placed features
- biome modifiers
- generated recipes
- pack metadata

## Quick start

### Example plant definition

```json
{
  "id": "wild_mint",
  "displayName": "Wild Mint",
  "type": "ground",
  "maxAge": 0,
  "textures": {
    "seedTexture": "minecraft:item/wheat_seeds",
    "lowerTexture": "minecraft:block/fern",
    "stageMappingMode": "direct"
  },
  "drops": [
    {
      "itemId": "verdancy:wild_mint",
      "chance": 1.0,
      "minCount": 1,
      "maxCount": 1,
      "requiresMaturity": false
    }
  ],
  "worldgen": {
    "enabled": true,
    "placement": "on_ground",
    "patchSize": 5,
    "tries": 4,
    "chance": 0.45,
    "clusterRadius": 3,
    "biomeTags": ["minecraft:is_overworld"],
    "dimensions": ["minecraft:overworld"],
    "minY": 50,
    "maxY": 140,
    "minWaterDepth": 0,
    "maxWaterDepth": 0,
    "allowedSupportBlocks": [],
    "forbiddenSupportBlocks": [],
    "requireSkyAccess": true,
    "requireNaturalBiomes": false,
    "requireShoreProximity": false,
    "minTemperature": 0.0,
    "maxTemperature": 2.0,
    "minDownfall": 0.0,
    "maxDownfall": 1.0
  }
}
```

### Example special crop definition
```json
{
  "id": "test_surface_crop",
  "displayName": "Test Surface Crop",
  "kind": "surface_crop",
  "textures": {
    "seedTexture": "minecraft:item/cocoa_beans",
    "cropTexture": "minecraft:block/cocoa_stage",
    "surfaceTexture": "minecraft:block/cocoa_stage"
  },
  "growth": {
    "stages": 4,
    "baseScale": 0.45,
    "maxScale": 0.95,
    "matureScale": 1.0,
    "useEaseScaling": true,
    "randomTickChance": 4,
    "bonemealable": true,
    "minHarvestCount": 1,
    "maxHarvestCount": 2,
    "harvestItemId": "minecraft:cocoa_beans"
  },
  "allowedSurfaceBlocks": [
    "minecraft:jungle_log",
    "minecraft:stripped_jungle_log"
  ],
  "worldgen": {
    "enabled": true,
    "chance": 0.20,
    "tries": 3,
    "clusterRadius": 4,
    "density": 10,
    "biomeTags": ["minecraft:is_jungle"],
    "attachmentBlocks": [
      "minecraft:jungle_log",
      "minecraft:stripped_jungle_log"
    ]
  }
}
```
## Content model
### Plant definitions

General plants are loaded from plants/ JSON files and can define both decorative and crop-like content. Current supported type values are:

- crop
- ground
- bush_crop
- tall
- floating
- floating_crop
- submerged
- emergent
- submerged_crop
- Special crop definitions

Special crops are loaded from crops/ or special_crops/ JSON files. In the current codebase, the active supported kind values are:

- surface_crop
- gourd_crop

The enum also contains tree_crop and tall_crop, but the current build currently skips those kinds during crop bootstrap.

## Asset conventions

Verdancy follows predictable generated naming:

- crop-like seed items use <id>_seeds
- most plant-like placed items use <id>
- crop blocks typically use <id>
- generated recipes use <id>_conversion

This makes it easy to reference content from datapacks, recipes, and other mod integrations.

## Worldgen

Verdancy includes generated feature groups for plant placement families, such as:

- ground plants
- tall plants
- floating plants
- submerged plants
- emergent plants
- surface crops
- gourd crops

Biome modifiers, configured features, and placed features are generated dynamically based on the currently loaded definitions.

## Debugging and testing

The current source includes a debug command suite under /verdancytest, including tools for:

- dumping loaded definitions
- biome reporting
- chunk scans
- placement traces
- nearby spawn/test reports
- targeted definition testing
- family-wide testing
- worldgen watch reporting

## Why Verdancy is useful

Verdancy is a strong fit for mod authors and pack developers who want:

- data-driven plant content
- rapid iteration without hand-authoring every model and blockstate
- many custom plants with consistent registration patterns
- generated worldgen and loot support tied to config definitions
- a cleaner workflow for experimental plant systems

---

See the API/reference file for the full JSON field reference, enums, defaults, and behaviour notes.
<img width="256" height="256" alt="Verdancy Logo Large" src="https://github.com/user-attachments/assets/53f49324-896a-4bab-8da2-dcebb9b16503" />

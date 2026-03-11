# Verdancy API / Config Reference

This file documents the JSON-facing API exposed by the current Verdancy source build.

It focuses on:

- config folder layout
- supported definition types
- JSON fields and defaults
- enum values
- generated naming rules
- runtime behaviour notes

---

# 1. Folder layout

## Plant definitions
Place general plant definitions in either of these directories:

- `config/verdancy/plants`
- `run/config/verdancy/plants`

## Special crop definitions
Place special crop definitions in either of these directories:

- `config/verdancy/crops`
- `config/verdancy/special_crops`
- `run/config/verdancy/crops`
- `run/config/verdancy/special_crops`

---

# 2. Plant definition schema

Plant definitions map to the `RawPlantDefinition` loader model.

## Root object

```json
{
  "id": "example_id",
  "displayName": "Example Plant",
  "type": "ground",
  "maxAge": 0,
  "walkable": false,
  "textures": {},
  "drops": [],
  "worldgen": {},
  "bushDamage": {},
  "recipe": {}
}
```

## Root fields

| Field | Type | Required | Notes |
|---|---|---:|---|
| `id` | string | yes | Registry base ID. Must be unique and non-blank. |
| `displayName` | string | no | Display name for generated lang usage / human-readable identification. |
| `type` | string | yes | One of the supported plant type enum values. |
| `maxAge` | int | type-dependent | Required for crop-like plants; must be `>= 1` for crop/floating_crop/submerged_crop. |
| `walkable` | boolean | no | Defaults to `false`. Mainly relevant for floating plant collision behaviour. |
| `textures` | object | yes | Texture set for the definition. |
| `drops` | array | yes | Drop definitions. |
| `worldgen` | object | no | Omit or set `enabled: false` to disable worldgen. |
| `bushDamage` | object | no | Only used for `bush_crop`. Defaults to a vanilla-style bush damage profile when omitted. |
| `recipe` | object | no | Optional generated conversion recipe. |

## Supported `type` values

- `crop`
- `ground`
- `bush_crop`
- `tall`
- `floating`
- `floating_crop`
- `submerged`
- `emergent`
- `submerged_crop`

---

# 3. Plant texture object

```json
{
  "seedTexture": "minecraft:item/wheat_seeds",
  "cropStageTextures": [
    "minecraft:block/wheat_stage0",
    "minecraft:block/wheat_stage1"
  ],
  "lowerTexture": "minecraft:block/fern",
  "upperTexture": "minecraft:block/tall_grass_top",
  "stageMappingMode": "direct"
}
```

## Fields

| Field | Type | Required | Notes |
|---|---|---:|---|
| `seedTexture` | string | usually yes | Resource location used for generated item model layer 0. |
| `cropStageTextures` | string[] | crop-like only | Required for `crop`, `floating_crop`, and `submerged_crop`. |
| `lowerTexture` | string | many types | Required for ground/floating/submerged/emergent/bush types and lower half of tall plants. |
| `upperTexture` | string | tall only | Required for `tall`. |
| `stageMappingMode` | string | yes in practice | Texture stage mapping strategy for crop-like content. |

## `stageMappingMode` values

- `direct`  
  Age maps directly to the same texture index. Requires enough textures for every age.

- `clamp`  
  Age maps directly until texture count is exhausted, then clamps to the last texture.

- `scale`  
  Ages are proportionally scaled across the available texture count.

- `final_stage_reserved`  
  Non-final ages are distributed across all but the last texture; the last texture is reserved for the mature stage.

---

# 4. Plant drops

```json
[
  {
    "itemId": "minecraft:wheat",
    "chance": 1.0,
    "minCount": 1,
    "maxCount": 1,
    "requiresMaturity": true
  }
]
```

## Drop fields

| Field | Type | Required | Default | Notes |
|---|---|---:|---:|---|
| `itemId` | string | yes | - | Item resource location to drop. |
| `chance` | float | no | `1.0` | Must be between `0` and `1`. |
| `minCount` | int | no | `1` | Must be `>= 0`. |
| `maxCount` | int | no | `1` | Must be `>= minCount`. |
| `requiresMaturity` | boolean | no | `false` | If true, this drop only occurs when the crop is mature. |

---

# 5. Plant worldgen object

```json
{
  "enabled": true,
  "biomes": ["minecraft:plains"],
  "biomeTags": ["minecraft:is_overworld"],
  "dimensions": ["minecraft:overworld"],
  "patchSize": 4,
  "tries": 3,
  "chance": 0.35,
  "clusterRadius": 3,
  "minY": 55,
  "maxY": 110,
  "minWaterDepth": 0,
  "maxWaterDepth": 0,
  "placement": "on_ground",
  "allowedSupportBlocks": ["minecraft:farmland"],
  "forbiddenSupportBlocks": [],
  "requireSkyAccess": true,
  "requireNaturalBiomes": false,
  "requireShoreProximity": false,
  "minTemperature": 0.0,
  "maxTemperature": 2.0,
  "minDownfall": 0.0,
  "maxDownfall": 1.0
}
```

## Fields

| Field | Type | Default | Notes |
|---|---|---:|---|
| `enabled` | boolean | `false` | Enables worldgen for this definition. |
| `biomes` | string[] | empty | Explicit biome IDs. |
| `biomeTags` | string[] | empty | Biome tag selectors such as `minecraft:is_overworld`. |
| `dimensions` | string[] | empty | Dimension IDs. |
| `patchSize` | int | `8` | Must be `>= 1`. |
| `tries` | int | `16` | Must be `>= 1`. |
| `chance` | float | `0.25` | Must be between `0` and `1`. |
| `clusterRadius` | int | `4` | Must be `>= 0`. |
| `minY` | int | `-64` | Minimum height bound. |
| `maxY` | int | `320` | Maximum height bound. |
| `minWaterDepth` | int | `0` | Minimum water depth requirement. |
| `maxWaterDepth` | int | `64` | Maximum water depth requirement. |
| `placement` | string | `on_ground` | Placement family selector. |
| `allowedSupportBlocks` | string[] | empty | Optional allow-list for support blocks. |
| `forbiddenSupportBlocks` | string[] | empty | Optional deny-list for support blocks. |
| `requireSkyAccess` | boolean | `false` | Requires sky access at placement. |
| `requireNaturalBiomes` | boolean | `false` | Treat as natural-biome restricted. |
| `requireShoreProximity` | boolean | `false` | Useful for shore-adjacent placements. |
| `minTemperature` | float | `0.0` | Climate filter minimum. |
| `maxTemperature` | float | `2.0` | Climate filter maximum. |
| `minDownfall` | float | `0.0` | Downfall filter minimum. |
| `maxDownfall` | float | `1.0` | Downfall filter maximum. |

## `placement` values

- `on_ground`
- `water_surface`
- `underwater`
- `above_water`

### Placement guidance

- `on_ground`: crops, ground plants, bush crops, and tall plants
- `water_surface`: floating plants and floating crops
- `underwater`: submerged plants and submerged crops
- `above_water`: emergent plants

---

# 6. Bush damage object

Used by `bush_crop` definitions.

```json
{
  "enabled": true,
  "damage": 2.0,
  "requireMovement": true,
  "minMovementDelta": 0.003,
  "effect": {
    "enabled": true,
    "effectId": "minecraft:poison",
    "duration": 100,
    "amplifier": 0,
    "chance": 1.0
  }
}
```

## Root fields

| Field | Type | Default | Notes |
|---|---|---:|---|
| `enabled` | boolean | `true` | Enables bush contact damage. |
| `damage` | float | `1.0` | Damage dealt. |
| `requireMovement` | boolean | `true` | Only damage moving entities if true. |
| `minMovementDelta` | double | `0.003` | Movement threshold for damage/effect checks. |
| `effect` | object | disabled | Optional status effect payload. |

## `effect` fields

| Field | Type | Default | Notes |
|---|---|---:|---|
| `enabled` | boolean | `false` | Enables the effect payload. |
| `effectId` | string | none | Potion/effect resource location. |
| `duration` | int | `60` | Effect duration in ticks. |
| `amplifier` | int | `0` | Effect amplifier. |
| `chance` | float | `1.0` | Chance from `0` to `1`. |

---

# 7. Recipe object

Both plant and special crop definitions can include a generated conversion recipe.

```json
{
  "enabled": true,
  "inputItemId": "minecraft:pumpkin",
  "outputItemIds": [
    "verdancy:test_gourd_crop_seeds",
    "verdancy:test_gourd_crop_seeds",
    "verdancy:test_gourd_crop_seeds",
    "verdancy:test_gourd_crop_seeds"
  ]
}
```

## Fields

| Field | Type | Default | Notes |
|---|---|---:|---|
| `enabled` | boolean | `false` | Enables generated recipe output. |
| `inputItemId` | string | inferred | Optional explicit input override. |
| `outputItemIds` | string[] | empty | Output items. Repeated IDs are collapsed into output counts. |

## Important recipe note

The generator writes vanilla shapeless recipes. It supports **one output item ID with a count**, not multiple different output item types in the same generated recipe.

Repeated identical IDs work well because they collapse into a count.

---

# 8. Special crop definition schema

Special crop definitions map to `RawSpecialCropDefinition`.

## Root object

```json
{
  "id": "test_surface_crop",
  "displayName": "Test Surface Crop",
  "kind": "surface_crop",
  "textures": {},
  "growth": {},
  "worldgen": {},
  "allowedGroundBlocks": [],
  "allowedSurfaceBlocks": [],
  "maxTallHeight": 3,
  "fruitSearchRadius": 4,
  "recipe": {}
}
```

## Root fields

| Field | Type | Required | Notes |
|---|---|---:|---|
| `id` | string | yes | Unique crop ID. |
| `displayName` | string | no | Human-readable name; falls back to a humanized ID. |
| `kind` | string | yes | Special crop kind. |
| `textures` | object | no | Texture set; reasonable defaults are inferred when missing. |
| `growth` | object | no | Growth/scaling/harvest settings. |
| `worldgen` | object | no | Special crop worldgen controls. |
| `allowedGroundBlocks` | string[] | no | Used mainly by ground-growing special crops such as gourds. |
| `allowedSurfaceBlocks` | string[] | no | Used mainly by surface-attached crops. |
| `maxTallHeight` | int | no | Present in schema. |
| `fruitSearchRadius` | int | no | Present in schema; relevant to fruit-style crop behaviours. |
| `recipe` | object | no | Optional conversion recipe. |

## `kind` values

Enum values present in source:

- `tree_crop`
- `tall_crop`
- `surface_crop`
- `gourd_crop`

## Current active support

In the provided source build:

- `surface_crop` is active
- `gourd_crop` is active
- `tree_crop` is currently skipped at load/bootstrap time
- `tall_crop` is currently skipped at load/bootstrap time

---

# 9. Special crop texture object

```json
{
  "seedTexture": "minecraft:item/cocoa_beans",
  "cropTexture": "minecraft:block/cocoa_stage",
  "surfaceTexture": "minecraft:block/cocoa_stage"
}
```

## Fields

| Field | Type | Default behaviour |
|---|---|---|
| `seedTexture` | string | Defaults to `verdancy:item/<id>_seeds` |
| `cropTexture` | string | Defaults to `verdancy:block/<id>` |
| `surfaceTexture` | string | Defaults to `cropTexture` when omitted |

---

# 10. Special crop growth object

```json
{
  "stages": 4,
  "baseScale": 0.35,
  "maxScale": 0.95,
  "matureScale": 1.0,
  "useEaseScaling": true,
  "randomTickChance": 5,
  "bonemealable": true,
  "minHarvestCount": 1,
  "maxHarvestCount": 2,
  "harvestItemId": "minecraft:wheat",
  "fruitBlockId": "minecraft:pumpkin"
}
```

## Fields

| Field | Type | Default | Notes |
|---|---|---:|---|
| `stages` | int | `4` | Total visual/growth stages. Internal max age is `stages - 1`. |
| `baseScale` | float | `0.35` | Scale at early growth. |
| `maxScale` | float | `0.95` | Scale used by interpolation curve. |
| `matureScale` | float | `1.0` | Minimum scale applied once mature. |
| `useEaseScaling` | boolean | `true` | Uses eased interpolation instead of purely linear scaling. |
| `randomTickChance` | int | `5` | Minimum clamp in loader is `1`. |
| `bonemealable` | boolean | `true` | Enables bonemeal support where applicable. |
| `minHarvestCount` | int | `1` | Minimum harvest count. |
| `maxHarvestCount` | int | `2` | Maximum harvest count; clamped to be `>= minHarvestCount`. |
| `harvestItemId` | string | `minecraft:wheat` | Item granted on harvest when applicable. |
| `fruitBlockId` | string | none | Used by gourd-style crops that spawn a fruit block. |

---

# 11. Special crop worldgen object

```json
{
  "enabled": true,
  "biomes": [],
  "biomeTags": ["minecraft:is_jungle"],
  "dimensions": [],
  "tries": 3,
  "chance": 0.20,
  "clusterRadius": 4,
  "density": 10,
  "minY": -2147483648,
  "maxY": 2147483647,
  "requireSkyAccess": false,
  "supportBlocks": [],
  "canopyLeafBlocks": [],
  "canopySearchHeight": 4,
  "canopyGapMin": 0,
  "canopyGapMax": 3,
  "attachmentBlocks": ["minecraft:jungle_log"],
  "requireWaterAdjacent": false,
  "minColumnHeight": 1,
  "maxColumnHeight": 1
}
```

## Fields

| Field | Type | Default | Notes |
|---|---|---:|---|
| `enabled` | boolean | `false` | Enables worldgen. |
| `biomes` | string[] | empty | Explicit biome IDs. |
| `biomeTags` | string[] | empty | Biome tag filters. |
| `dimensions` | string[] | empty | Dimension filters. |
| `tries` | int | `1` | Clamped to at least `1`. |
| `chance` | float | `0.1` | Clamped to be `>= 0`. |
| `clusterRadius` | int | `2` | Cluster radius. |
| `density` | int | `8` | Placement density. |
| `minY` | int | min int | Height minimum. |
| `maxY` | int | max int | Height maximum. |
| `requireSkyAccess` | boolean | `false` | Sky-access filter. |
| `supportBlocks` | string[] | empty | Ground support allow-list. |
| `canopyLeafBlocks` | string[] | empty | Canopy filter list for canopy-aware crop logic. |
| `canopySearchHeight` | int | `4` | Canopy search vertical range. |
| `canopyGapMin` | int | `0` | Minimum canopy gap. |
| `canopyGapMax` | int | `3` | Maximum canopy gap. |
| `attachmentBlocks` | string[] | empty | Surface attachment allow-list, useful for cocoa-like crops. |
| `requireWaterAdjacent` | boolean | `false` | Water adjacency requirement. |
| `minColumnHeight` | int | `1` | Column-height floor. |
| `maxColumnHeight` | int | `1` | Column-height ceiling. |

---

# 12. Generated naming conventions

## General plants

| Definition type | Generated block ID | Generated item ID |
|---|---|---|
| `crop` | `<id>` | `<id>_seeds` |
| `ground` | `<id>` | `<id>` |
| `bush_crop` | `<id>` | `<id>` |
| `tall` | `<id>` | `<id>` |
| `floating` | `<id>` | `<id>` |
| `floating_crop` | `<id>` | `<id>_seeds` |
| `submerged` | `<id>` | `<id>` |
| `emergent` | `<id>` | `<id>` |
| `submerged_crop` | `<id>` | `<id>_seeds` |

## Special crops

| Special crop kind | Generated block ID | Generated seed item ID |
|---|---|---|
| `surface_crop` | `<id>` | `<id>_seeds` |
| `gourd_crop` | `<id>` | `<id>_seeds` |

## Recipes

Generated recipe IDs follow:

- `<id>_conversion`

---

# 13. Runtime-generated packs

Verdancy generates and injects content at startup.

The generated pack normally contains:

- `assets/verdancy/blockstates/...`
- `assets/verdancy/models/block/...`
- `assets/verdancy/models/item/...`
- `assets/verdancy/lang/en_us.json`
- `data/verdancy/loot_tables/...`
- `data/verdancy/recipes/...`
- `data/verdancy/worldgen/configured_feature/...`
- `data/verdancy/worldgen/placed_feature/...`
- `data/verdancy/forge/biome_modifier/...`
- `pack.mcmeta`

This pack is injected for both client resources and server data.

---

# 14. Worldgen feature groups

Verdancy dynamically emits grouped worldgen features for active content families.

Possible generated feature groups in the current build:

- `ground_plants`
- `tall_plants`
- `floating_plants`
- `submerged_plants`
- `emergent_plants`
- `surface_crops`
- `gourd_crops`

These groups are only emitted when there is at least one active matching definition with worldgen enabled.

---

# 15. Debug command surface

The current source registers a `/verdancytest` debug command tree.

Useful subcommands include:

- `dump_definitions`
- `biome_report`
- `report_nearby`
- `spawn_all_nearby`
- `spawn_all_nearby_force`
- `test_definition`
- `test_family`
- `scan_chunk`
- `placement_trace`
- `probe_pos`
- `resource_probe`
- `worldgen_watch start`
- `worldgen_watch report`
- `worldgen_watch clear`

These are valuable for iterating on config-defined content and validating worldgen placement.

---

# 16. Practical authoring notes

## For normal crops

Use:

- `type: "crop"`
- `cropStageTextures`
- meaningful mature drops
- `stageMappingMode` aligned with your number of textures

## For floating content

Use:

- `type: "floating"` or `"floating_crop"`
- `placement: "water_surface"`
- `walkable: true` only when you want lily-pad-like walkability for floating plants

## For underwater content

Use:

- `type: "submerged"` or `"submerged_crop"`
- `placement: "underwater"`
- `minWaterDepth` / `maxWaterDepth`
- support block filters where needed

## For emergent content

Use:

- `type: "emergent"`
- `placement: "above_water"`
- shoreline and shallow-water constraints as needed

## For surface-attached crops

Use:

- `kind: "surface_crop"`
- `allowedSurfaceBlocks`
- `worldgen.attachmentBlocks`

## For gourds

Use:

- `kind: "gourd_crop"`
- `allowedGroundBlocks`
- `growth.fruitBlockId`

---

# 17. Current limitations in this source build

- `tree_crop` and `tall_crop` special crop kinds are not currently active in bootstrap/registration.
- The recipe generator does not emit recipes with multiple different output item IDs.
- The provided source includes traces of Jade compatibility work, but it should not be treated as a finished active API surface in this build.

---

# 18. Minimal examples

## Minimal ground plant

```json
{
  "id": "my_ground_plant",
  "displayName": "My Ground Plant",
  "type": "ground",
  "maxAge": 0,
  "textures": {
    "seedTexture": "minecraft:item/wheat_seeds",
    "lowerTexture": "minecraft:block/fern",
    "stageMappingMode": "direct"
  },
  "drops": [
    {
      "itemId": "verdancy:my_ground_plant",
      "chance": 1.0,
      "minCount": 1,
      "maxCount": 1,
      "requiresMaturity": false
    }
  ]
}
```

## Minimal crop

```json
{
  "id": "my_crop",
  "displayName": "My Crop",
  "type": "crop",
  "maxAge": 7,
  "textures": {
    "seedTexture": "minecraft:item/wheat_seeds",
    "cropStageTextures": [
      "minecraft:block/wheat_stage0",
      "minecraft:block/wheat_stage1",
      "minecraft:block/wheat_stage2",
      "minecraft:block/wheat_stage3",
      "minecraft:block/wheat_stage4",
      "minecraft:block/wheat_stage5",
      "minecraft:block/wheat_stage6",
      "minecraft:block/wheat_stage7"
    ],
    "stageMappingMode": "direct"
  },
  "drops": [
    {
      "itemId": "minecraft:wheat",
      "chance": 1.0,
      "minCount": 1,
      "maxCount": 1,
      "requiresMaturity": true
    },
    {
      "itemId": "verdancy:my_crop_seeds",
      "chance": 1.0,
      "minCount": 1,
      "maxCount": 3,
      "requiresMaturity": false
    }
  ]
}
```

## Minimal surface crop

```json
{
  "id": "my_surface_crop",
  "displayName": "My Surface Crop",
  "kind": "surface_crop",
  "textures": {
    "seedTexture": "minecraft:item/cocoa_beans",
    "cropTexture": "minecraft:block/cocoa_stage",
    "surfaceTexture": "minecraft:block/cocoa_stage"
  },
  "growth": {
    "stages": 4,
    "harvestItemId": "minecraft:cocoa_beans"
  },
  "allowedSurfaceBlocks": ["minecraft:jungle_log"]
}
```

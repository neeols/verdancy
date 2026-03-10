package com.neeols.verdancy.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.neeols.verdancy.Verdancy;
import com.neeols.verdancy.crop.CropRegistry;
import com.neeols.verdancy.crop.RegisteredSpecialCrop;
import com.neeols.verdancy.crop.SpecialCropDefinition;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;

public final class SpecialCropAssetGenerator {
    private SpecialCropAssetGenerator() {}

    public static void generateAll() {
        for (RegisteredSpecialCrop crop : CropRegistry.getRegistered()) {
            try {
                generateFor(crop.definition());
            } catch (Exception e) {
                Verdancy.LOGGER.error("[Verdancy] Failed generating assets for special crop {}", crop.id(), e);
            }
        }
    }

    private static void generateFor(SpecialCropDefinition def) throws IOException {
        generateBlockstate(def);
        generateStageModels(def);
        generateSeedItemModel(def);
    }

    private static int renderMaxAge(SpecialCropDefinition def) {
        if (def.isSurfaceCrop()) {
            return 2;
        }
        if (def.isGourdCrop()) {
            return 7;
        }
        return def.maxAge();
    }

    private static void generateBlockstate(SpecialCropDefinition def) throws IOException {
        JsonObject root = new JsonObject();
        JsonObject variants = new JsonObject();
        int maxAge = renderMaxAge(def);
        for (int age = 0; age <= maxAge; age++) {
            if (def.isSurfaceCrop()) {
                for (String facing : new String[]{"north", "south", "east", "west"}) {
                    JsonObject v = new JsonObject();
                    v.addProperty("model", Verdancy.MOD_ID + ":block/" + def.id() + "_stage" + age);
                    int rot = switch (facing) {
                        case "south" -> 180;
                        case "west" -> 270;
                        case "east" -> 90;
                        default -> 0;
                    };
                    if (rot != 0) {
                        v.addProperty("y", rot);
                    }
                    variants.add("age=" + age + ",facing=" + facing, v);
                }
            } else if (def.isGourdCrop()) {
                for (String facing : new String[]{"north", "south", "east", "west"}) {
                    for (String attached : new String[]{"false", "true"}) {
                        JsonObject v = new JsonObject();
                        boolean hasFruit = Boolean.parseBoolean(attached);
                        String modelName = Verdancy.MOD_ID + ":block/" + def.id() + "_stage" + age + (age >= maxAge && hasFruit ? "_attached" : "");
                        v.addProperty("model", modelName);
                        int rot = switch (facing) {
                            case "south" -> 180;
                            case "west" -> 270;
                            case "east" -> 90;
                            default -> 0;
                        };
                        if (rot != 0) {
                            v.addProperty("y", rot);
                        }
                        variants.add("age=" + age + ",facing=" + facing + ",has_fruit=" + attached, v);
                    }
                }
            } else {
                JsonObject variant = new JsonObject();
                variant.addProperty("model", Verdancy.MOD_ID + ":block/" + def.id() + "_stage" + age);
                variants.add("age=" + age, variant);
            }
        }
        root.add("variants", variants);
        JsonUtil.writeJson(GeneratedAssetPaths.getBlockstatesDir().resolve(def.id() + ".json"), root);
    }

    private static void generateStageModels(SpecialCropDefinition def) throws IOException {
        int maxAge = renderMaxAge(def);
        for (int age = 0; age <= maxAge; age++) {
            if (def.isSurfaceCrop()) {
                JsonUtil.writeJson(GeneratedAssetPaths.getBlockModelsDir().resolve(def.id() + "_stage" + age + ".json"), makeSurfaceModel(def, age));
            } else if (def.isGourdCrop()) {
                JsonUtil.writeJson(
                        GeneratedAssetPaths.getBlockModelsDir().resolve(def.id() + "_stage" + age + ".json"),
                        makeGourdStemModel(def, age, maxAge)
                );
                if (age >= maxAge) {
                    JsonUtil.writeJson(
                            GeneratedAssetPaths.getBlockModelsDir().resolve(def.id() + "_stage" + age + "_attached.json"),
                            makeAttachedGourdModel(def, age, maxAge)
                    );
                }
            } else {
                JsonUtil.writeJson(GeneratedAssetPaths.getBlockModelsDir().resolve(def.id() + "_stage" + age + ".json"), makeCrossModel(def, age, maxAge));
            }
        }
    }

    private static JsonObject makeCrossModel(SpecialCropDefinition def, int age, int maxAge) {
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:block/cross");
        root.addProperty("render_type", "cutout");
        JsonObject textures = new JsonObject();
        textures.addProperty("cross", def.textures().cropTexture().toString());
        root.add("textures", textures);
        JsonObject display = new JsonObject();
        JsonObject fixed = new JsonObject();
        float t = maxAge <= 0 ? 1.0f : (age / (float) maxAge);
        float scale = 0.25f + 0.75f * t;
        JsonArray s = new JsonArray();
        s.add(scale); s.add(scale); s.add(scale);
        fixed.add("scale", s);
        display.add("fixed", fixed);
        root.add("display", display);
        return root;
    }

    private static JsonObject makeSurfaceModel(SpecialCropDefinition def, int age) {
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:block/block");
        root.addProperty("render_type", "cutout");
        root.addProperty("ambientocclusion", false);

        JsonObject textures = new JsonObject();
        textures.addProperty("particle", surfaceTextureForAge(def, age).toString());
        textures.addProperty("surface", surfaceTextureForAge(def, age).toString());
        textures.addProperty("stem", surfaceTextureForAge(def, age).toString());
        root.add("textures", textures);

        JsonArray elements = new JsonArray();
        switch (age) {
            case 0 -> {
                elements.add(makeTexturedBox(6.0d, 7.0d, 1.0d, 10.0d, 12.0d, 5.0d, "#surface", false));
                elements.add(makeTexturedBox(7.0d, 8.0d, 0.0d, 9.0d, 10.0d, 1.0d, "#stem", false));
            }
            case 1 -> {
                elements.add(makeTexturedBox(5.0d, 5.0d, 1.0d, 11.0d, 12.0d, 7.0d, "#surface", false));
                elements.add(makeTexturedBox(7.0d, 7.0d, 0.0d, 9.0d, 9.0d, 1.0d, "#stem", false));
            }
            default -> {
                elements.add(makeTexturedBox(4.0d, 3.0d, 1.0d, 12.0d, 12.0d, 9.0d, "#surface", false));
                elements.add(makeTexturedBox(7.0d, 6.0d, 0.0d, 9.0d, 8.0d, 1.0d, "#stem", false));
            }
        }
        root.add("elements", elements);
        return root;
    }

    private static ResourceLocation surfaceTextureForAge(SpecialCropDefinition def, int age) {
        ResourceLocation base = def.textures().surfaceTexture();
        String path = base.getPath();
        int stageIndex = path.lastIndexOf("_stage");
        if (stageIndex >= 0 && stageIndex + 6 < path.length()) {
            String suffix = path.substring(stageIndex + 6);
            boolean numeric = !suffix.isEmpty() && suffix.chars().allMatch(Character::isDigit);
            if (numeric) {
                return ResourceLocation.fromNamespaceAndPath(base.getNamespace(), path.substring(0, stageIndex + 6) + age);
            }
        }
        return base;
    }

    private static JsonObject makeGourdStemModel(SpecialCropDefinition def, int age, int maxAge) {
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:block/block");
        root.addProperty("render_type", "cutout");

        JsonObject textures = new JsonObject();
        textures.addProperty("stem", def.textures().surfaceTexture().toString());
        root.add("textures", textures);

        JsonArray elements = new JsonArray();
        double height = 2.0d + (14.0d * (maxAge <= 0 ? 1.0d : age / (double) maxAge));
        elements.add(makeTexturedBox(7.0d, 0.0d, 7.0d, 9.0d, height, 9.0d, "#stem", true));
        root.add("elements", elements);
        return root;
    }

    private static JsonObject makeAttachedGourdModel(SpecialCropDefinition def, int age, int maxAge) {
        JsonObject root = makeGourdStemModel(def, age, maxAge);
        JsonArray elements = root.getAsJsonArray("elements");
        elements.add(makeTexturedBox(7.0d, 10.0d, 0.0d, 9.0d, 12.0d, 8.0d, "#stem", true));
        return root;
    }

    private static JsonObject makeTexturedBox(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, String texture, boolean tinted) {
        JsonObject element = new JsonObject();
        JsonArray from = new JsonArray();
        from.add(minX); from.add(minY); from.add(minZ);
        JsonArray to = new JsonArray();
        to.add(maxX); to.add(maxY); to.add(maxZ);
        element.add("from", from);
        element.add("to", to);

        JsonObject faces = new JsonObject();
        for (String d : new String[]{"north", "south", "east", "west", "up", "down"}) {
            JsonObject face = new JsonObject();
            face.addProperty("texture", texture);
            if (tinted) {
                face.addProperty("tintindex", 0);
            }
            faces.add(d, face);
        }
        element.add("faces", faces);
        return element;
    }

    private static void generateSeedItemModel(SpecialCropDefinition def) throws IOException {
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:item/generated");
        JsonObject tex = new JsonObject();
        tex.addProperty("layer0", def.textures().seedTexture().toString());
        root.add("textures", tex);
        JsonUtil.writeJson(GeneratedAssetPaths.getItemModelsDir().resolve(def.id() + "_seeds.json"), root);
    }
}

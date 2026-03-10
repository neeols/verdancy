package com.neeols.verdancy.plant.config;

import com.neeols.verdancy.recipe.RawItemConversionRecipeDefinition;

import java.util.List;

public class RawPlantDefinition {
    public String id;
    public String displayName;
    public String type;
    public int maxAge;
    public boolean walkable = false;
    public RawPlantTextureSet textures;
    public List<RawPlantDropDefinition> drops;
    public RawPlantWorldgenDefinition worldgen;
    public RawBushDamageDefinition bushDamage;
    public RawItemConversionRecipeDefinition recipe;
}

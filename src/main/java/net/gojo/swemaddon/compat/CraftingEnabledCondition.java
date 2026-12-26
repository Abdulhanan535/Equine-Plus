package net.gojo.swemaddon.compat;

import com.google.gson.JsonObject;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;

import net.gojo.swemaddon.SWEMAddonConfig;

public class CraftingEnabledCondition implements ICondition {

    public static final ResourceLocation ID = new ResourceLocation("swem_addon", "crafting_enabled");
    public static final CraftingEnabledCondition INSTANCE = new CraftingEnabledCondition();

    @Override
    public ResourceLocation getID() {
        return ID;
    }

    @Override
    public boolean test(IContext context) {
        try {
            if (SWEMAddonConfig.SPEC.isLoaded()) {
                return SWEMAddonConfig.ENABLE_CRAFTING_RECIPES.get();
            }
        } catch (Exception ignored) {
        }
        return true;
    }

    public static class Serializer implements IConditionSerializer<CraftingEnabledCondition> {

        @Override
        public ResourceLocation getID() {
            return ID;
        }

        @Override
        public void write(JsonObject json, CraftingEnabledCondition value) {

        }

        @Override
        public CraftingEnabledCondition read(JsonObject json) {
            return INSTANCE;
        }
    }
}

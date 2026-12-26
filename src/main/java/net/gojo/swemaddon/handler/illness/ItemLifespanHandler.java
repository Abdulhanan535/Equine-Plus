package net.gojo.swemaddon.handler.illness;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;

import java.util.Set;

@Mod.EventBusSubscriber
public class ItemLifespanHandler {

    private static final long LIFESPAN_MILLIS = 7L * 24L * 60L * 60L * 1000L;

    private static final Set<String> EXPIRABLE_ITEMS = Set.of(
            "gastrogard",
            "antibiotics_pills",
            "medicated_shampoo",
            "terramycin_spray",
            "thrush_buster",
            "vet_wraps",
            "epsom_salt_bag",
            "anti_inflammatory_pills",
            "pain_relief_pills",
            "ivermectin",
            "vaccine");

    private static final String TIMESTAMP_KEY = "swem_addon_created";

}

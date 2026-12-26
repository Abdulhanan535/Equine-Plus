package net.gojo.swemaddon.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.world.item.Item;

import net.gojo.swemaddon.SwemAddonMod;

public class SwemAddonItems {
        public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS,
                        SwemAddonMod.MODID);

        public static final RegistryObject<Item> IMMORTALITY_TOKEN = REGISTRY.register("immortality_token",
                        () -> new Item(new Item.Properties()));
        public static final RegistryObject<Item> ETERNAL_WELLNESS_TOKEN = REGISTRY.register("eternal_wellness_token",
                        () -> new Item(new Item.Properties()));
        public static final RegistryObject<Item> INSTANT_HEALTH_TOKEN = REGISTRY.register("instant_health_token",
                        () -> new Item(new Item.Properties()));
        public static final RegistryObject<Item> TEMPORARY_IMMORTALITY_TOKEN = REGISTRY.register("temporary_immortality_token",
                        () -> new Item(new Item.Properties()));

        public static final RegistryObject<Item> HOOF_PICK = REGISTRY.register("hoof_pick",
                        () -> new Item(new Item.Properties().stacksTo(64)));
        public static final RegistryObject<Item> SHAMPOO = REGISTRY.register("shampoo",
                        () -> new Item(new Item.Properties().stacksTo(16)));
        public static final RegistryObject<Item> SWEAT_SCRAPER = REGISTRY.register("sweat_scraper",
                        () -> new Item(new Item.Properties().stacksTo(16)));
        public static final RegistryObject<Item> MANE_TAIL_BRUSH = REGISTRY.register("mane_tail_brush",
                        () -> new Item(new Item.Properties().stacksTo(64)));
        public static final RegistryObject<Item> HOOF_OIL = REGISTRY.register("hoof_oil",
                        () -> new Item(new Item.Properties().stacksTo(16)));

        public static final RegistryObject<Item> MEDICATED_SHAMPOO = REGISTRY.register("medicated_shampoo",
                        () -> new Item(new Item.Properties().stacksTo(16)));
        public static final RegistryObject<Item> TERRAMYCIN_SPRAY = REGISTRY.register("terramycin_spray",
                        () -> new Item(new Item.Properties().stacksTo(64)));
        public static final RegistryObject<Item> THRUSH_BUSTER = REGISTRY.register("thrush_buster",
                        () -> new Item(new Item.Properties().stacksTo(64)));
        public static final RegistryObject<Item> VET_WRAPS = REGISTRY.register("vet_wraps",
                        () -> new Item(new Item.Properties().stacksTo(64)));

        public static final RegistryObject<Item> GASTROGARD = REGISTRY.register("gastrogard",
                        () -> new Item(new Item.Properties().stacksTo(64)));
        public static final RegistryObject<Item> ANTIBIOTICS_PILLS = REGISTRY.register("antibiotics_pills",
                        () -> new Item(new Item.Properties().stacksTo(64)));
        public static final RegistryObject<Item> IVERMECTIN = REGISTRY.register("ivermectin",
                        () -> new Item(new Item.Properties().stacksTo(64)));
        public static final RegistryObject<Item> EPSOM_SALT_BAG = REGISTRY.register("epsom_salt_bag",
                        () -> new Item(new Item.Properties().stacksTo(64)));
        public static final RegistryObject<Item> ANTI_INFLAMMATORY_PILLS = REGISTRY.register("anti_inflammatory_pills",
                        () -> new Item(new Item.Properties().stacksTo(64)));
        public static final RegistryObject<Item> PAIN_RELIEF_PILLS = REGISTRY.register("pain_relief_pills",
                        () -> new Item(new Item.Properties().stacksTo(64)));
        public static final RegistryObject<Item> SYRINGE = REGISTRY.register("syringe",
                        () -> new Item(new Item.Properties()));

        public static final RegistryObject<Item> VACCINE = REGISTRY.register("vaccine",
                        () -> new Item(new Item.Properties()));
        public static final RegistryObject<Item> DEWORMER = REGISTRY.register("dewormer",
                        () -> new Item(new Item.Properties()));

        public static final RegistryObject<Item> CLIPBOARD = REGISTRY.register("clipboard",
                        () -> new ClipboardItem(new Item.Properties()));
        public static final RegistryObject<Item> XRAY = REGISTRY.register("xray",
                        () -> new XRayItem(new Item.Properties()));
        public static final RegistryObject<Item> STETHOSCOPE = REGISTRY.register("stethoscope",
                        () -> new Item(new Item.Properties()));
        public static final RegistryObject<Item> XRAY_MACHINE = REGISTRY.register("xray_machine",
                        () -> new Item(new Item.Properties()));
        public static final RegistryObject<Item> SURGERY_KIT = REGISTRY.register("surgery_kit",
                        () -> new Item(new Item.Properties()));
        public static final RegistryObject<Item> MEMORY_HORSESHOE = REGISTRY.register("memory_horseshoe",
                        () -> new MemoryHorseshoeItem(new Item.Properties()));
        public static final RegistryObject<Item> ICE_PACK = REGISTRY.register("ice_pack",
                        () -> new Item(new Item.Properties()));
        public static final RegistryObject<Item> HORSE_SHOE = REGISTRY.register("horse_shoe",
                        () -> new Item(new Item.Properties().stacksTo(64)));
        public static final RegistryObject<Item> NIPPERS = REGISTRY.register("nippers",
                        () -> new Item(new Item.Properties().durability(50)));
        public static final RegistryObject<Item> HOOF_KNIFE = REGISTRY.register("hoof_knife",
                        () -> new Item(new Item.Properties().durability(50)));
        public static final RegistryObject<Item> RASP = REGISTRY.register("rasp",
                        () -> new Item(new Item.Properties().durability(50)));

        public static final RegistryObject<Item> PINCERS = REGISTRY.register("pincers",
                        () -> new Item(new Item.Properties().durability(50)));
        public static final RegistryObject<Item> HAMMER = REGISTRY.register("hammer",
                        () -> new Item(new Item.Properties().durability(50)));
}

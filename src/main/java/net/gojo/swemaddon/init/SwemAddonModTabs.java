package net.gojo.swemaddon.init;

import net.minecraftforge.registries.RegistryObject;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;

import net.gojo.swemaddon.SwemAddonMod;

public class SwemAddonModTabs {
        public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister
                        .create(Registries.CREATIVE_MODE_TAB, SwemAddonMod.MODID);

        public static final RegistryObject<CreativeModeTab> SWEM_ADDON_TAB = REGISTRY.register("swem_addon_tab",
                        () -> CreativeModeTab.builder()
                                        .title(Component.translatable("item_group.swem_addon.swem_addon_tab"))
                                        .icon(() -> new ItemStack(SwemAddonItems.HOOF_PICK.get()))
                                        .displayItems((parameters, tabData) -> {
                                                tabData.accept(SwemAddonItems.HOOF_PICK.get());
                                                tabData.accept(SwemAddonItems.SHAMPOO.get());
                                                tabData.accept(SwemAddonItems.SWEAT_SCRAPER.get());
                                                tabData.accept(SwemAddonItems.MANE_TAIL_BRUSH.get());
                                                tabData.accept(SwemAddonItems.HOOF_OIL.get());
                                                tabData.accept(SwemAddonItems.MEDICATED_SHAMPOO.get());
                                                tabData.accept(SwemAddonItems.TERRAMYCIN_SPRAY.get());
                                                tabData.accept(SwemAddonItems.THRUSH_BUSTER.get());
                                                tabData.accept(SwemAddonItems.VET_WRAPS.get());

                                                tabData.accept(SwemAddonItems.GASTROGARD.get());
                                                tabData.accept(SwemAddonItems.ANTIBIOTICS_PILLS.get());
                                                tabData.accept(SwemAddonItems.IVERMECTIN.get());
                                                tabData.accept(SwemAddonItems.EPSOM_SALT_BAG.get());
                                                tabData.accept(SwemAddonItems.ANTI_INFLAMMATORY_PILLS.get());
                                                tabData.accept(SwemAddonItems.PAIN_RELIEF_PILLS.get());
                                                tabData.accept(SwemAddonItems.SYRINGE.get());

                                                tabData.accept(SwemAddonItems.IMMORTALITY_TOKEN.get());
                                                tabData.accept(SwemAddonItems.TEMPORARY_IMMORTALITY_TOKEN.get());
                                                tabData.accept(SwemAddonItems.ETERNAL_WELLNESS_TOKEN.get());
                                                tabData.accept(SwemAddonItems.INSTANT_HEALTH_TOKEN.get());

                                                tabData.accept(SwemAddonItems.NIPPERS.get());
                                                tabData.accept(SwemAddonItems.HOOF_KNIFE.get());
                                                tabData.accept(SwemAddonItems.RASP.get());
                                                tabData.accept(SwemAddonItems.PINCERS.get());
                                                tabData.accept(SwemAddonItems.HAMMER.get());
                                                tabData.accept(SwemAddonItems.HORSE_SHOE.get());

                                                tabData.accept(SwemAddonItems.STETHOSCOPE.get());
                                                tabData.accept(SwemAddonItems.XRAY_MACHINE.get());
                                                tabData.accept(SwemAddonItems.SURGERY_KIT.get());

                                                tabData.accept(SwemAddonItems.CLIPBOARD.get());
                                                tabData.accept(SwemAddonItems.XRAY.get());
                                                tabData.accept(SwemAddonItems.ICE_PACK.get());
                                                tabData.accept(SwemAddonItems.MEMORY_HORSESHOE.get());
                                        }).build());
}

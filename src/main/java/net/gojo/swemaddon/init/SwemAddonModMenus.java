
package net.gojo.swemaddon.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.common.extensions.IForgeMenuType;

import net.minecraft.world.inventory.MenuType;

import net.gojo.swemaddon.world.inventory.SwemGUIMenu;
import net.gojo.swemaddon.SwemAddonMod;

public class SwemAddonModMenus {
	public static final DeferredRegister<MenuType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.MENU_TYPES, SwemAddonMod.MODID);
	public static final RegistryObject<MenuType<SwemGUIMenu>> SWEM_GUI = REGISTRY.register("swem_gui", () -> IForgeMenuType.create(SwemGUIMenu::new));
}

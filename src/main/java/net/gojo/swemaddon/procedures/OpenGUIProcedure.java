package net.gojo.swemaddon.procedures;

import net.minecraftforge.network.NetworkHooks;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.MenuProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.FriendlyByteBuf;

import net.gojo.swemaddon.world.inventory.SwemGUIMenu;

import io.netty.buffer.Unpooled;

public class OpenGUIProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
		if (entity.isPassenger()) {
			if (net.gojo.swemaddon.util.HorseHelper.isSupportedHorse(entity.getVehicle())) {
				if (entity instanceof ServerPlayer _ent) {
					Entity horse = entity.getVehicle();
					net.gojo.swemaddon.procedures.SyncProcedure.execute(horse);
					NetworkHooks.openScreen((ServerPlayer) _ent, new MenuProvider() {
						@Override
						public Component getDisplayName() {
							return Component.literal("SwemGUI");
						}

						@Override
						public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
							FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
							buf.writeByte(0xFE);
							buf.writeInt(horse.getId());
							return new SwemGUIMenu(id, inventory, buf);
						}
					}, buf -> {
						buf.writeByte(0xFE);
						buf.writeInt(horse.getId());
					});
				}
			}
		}
	}
}

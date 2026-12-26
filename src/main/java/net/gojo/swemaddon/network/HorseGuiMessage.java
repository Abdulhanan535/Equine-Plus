package net.gojo.swemaddon.network;

import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.NetworkHooks;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.MenuProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.FriendlyByteBuf;

import net.gojo.swemaddon.world.inventory.SwemGUIMenu;
import net.gojo.swemaddon.util.HorseHelper;
import net.gojo.swemaddon.SwemAddonMod;

import java.util.function.Supplier;

import io.netty.buffer.Unpooled;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class HorseGuiMessage {

    private final int target;
    private final int horseId;

    public HorseGuiMessage(int target, int horseId) {
        this.target = target;
        this.horseId = horseId;
    }

    public HorseGuiMessage(FriendlyByteBuf buffer) {
        this.target = buffer.readInt();
        this.horseId = buffer.readInt();
    }

    public static void buffer(HorseGuiMessage message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.target);
        buffer.writeInt(message.horseId);
    }

    public static void handler(HorseGuiMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            Player player = context.getSender();
            if (player == null)
                return;
            Level level = player.level();
            Entity horse = level.getEntity(message.horseId);
            if (horse == null || !HorseHelper.isSupportedHorse(horse))
                return;

            if (message.target == 0) {
                if (player instanceof ServerPlayer _ent) {
                    net.gojo.swemaddon.procedures.SyncProcedure.execute(horse);
                    NetworkHooks.openScreen(_ent, new MenuProvider() {
                        @Override
                        public Component getDisplayName() {
                            return Component.literal("SwemGUI");
                        }

                        @Override
                        public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, Inventory inventory, Player p) {
                            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
                            buf.writeByte(0xFE);
                            buf.writeInt(message.horseId);
                            return new SwemGUIMenu(id, inventory, buf);
                        }
                    }, buf -> {
                        buf.writeByte(0xFE);
                        buf.writeInt(message.horseId);
                    });
                }
            } else if (message.target == 1) {

                if (horse instanceof net.minecraft.world.entity.animal.horse.AbstractHorse abstractHorse) {
                    abstractHorse.openCustomInventoryScreen(player);
                } else {
                    try {
                        horse.getClass().getMethod("openCustomInventoryScreen", Player.class).invoke(horse, player);
                    } catch (ReflectiveOperationException | LinkageError ignored) {
                    }
                }
            }
        });
        context.setPacketHandled(true);
    }

    public int getTarget() {
        return target;
    }

    public int getHorseId() {
        return horseId;
    }

    @SubscribeEvent
    public static void registerMessage(FMLCommonSetupEvent event) {
        SwemAddonMod.addNetworkMessage(HorseGuiMessage.class, HorseGuiMessage::buffer, HorseGuiMessage::new,
                HorseGuiMessage::handler);
    }
}

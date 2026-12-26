package net.gojo.swemaddon.network;

import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;

import net.gojo.swemaddon.SwemAddonMod;
import net.gojo.swemaddon.init.SwemAddonItems;
import net.gojo.swemaddon.illness.ShoeType;

import java.util.function.Supplier;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class ItemTypeSelectMessage {
    private final String category;
    private final String value;

    public ItemTypeSelectMessage(String category, String value) {
        this.category = category;
        this.value = value;
    }

    public ItemTypeSelectMessage(FriendlyByteBuf buffer) {
        this.category = buffer.readUtf();
        this.value = buffer.readUtf();
    }

    public static void buffer(ItemTypeSelectMessage message, FriendlyByteBuf buffer) {
        buffer.writeUtf(message.category);
        buffer.writeUtf(message.value);
    }

    public static void handler(ItemTypeSelectMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            if (context.getSender() == null)
                return;
            net.minecraft.server.level.ServerPlayer player = context.getSender();
            ItemStack held = player.getMainHandItem();
            if (held.isEmpty() || (!held.is(SwemAddonItems.HORSE_SHOE.get()) && !held.is(SwemAddonItems.SYRINGE.get()) && !held.is(SwemAddonItems.VACCINE.get())))
                return;

            if ("shoe".equals(message.category)) {
                ShoeType shoe = ShoeType.fromId(message.value);
                if (shoe == ShoeType.NONE)
                    return;
                held.getOrCreateTag().putString("swemaddon_shoe_type", shoe.getId());
                held.setHoverName(Component.literal(shoe.getDisplayName()));
                player.displayClientMessage(Component.literal("§aTyped as " + shoe.getDisplayName() + "."), true);
            } else {

                held.getOrCreateTag().putString("swemaddon_vaccine_for", message.value);
                held.setHoverName(Component.literal(message.value + " Vaccine"));
                player.displayClientMessage(Component.literal("§aTyped as " + message.value + " Vaccine."), true);
            }
        });
        context.setPacketHandled(true);
    }

    @SubscribeEvent
    public static void registerMessage(FMLCommonSetupEvent event) {
        SwemAddonMod.addNetworkMessage(ItemTypeSelectMessage.class, ItemTypeSelectMessage::buffer,
                ItemTypeSelectMessage::new, ItemTypeSelectMessage::handler);
    }
}

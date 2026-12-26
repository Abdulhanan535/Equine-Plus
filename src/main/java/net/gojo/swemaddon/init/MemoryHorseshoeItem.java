package net.gojo.swemaddon.init;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class MemoryHorseshoeItem extends Item {
    public static final String TAG_NAME = "swemaddon_memory_name";
    public static final String TAG_GENDER = "swemaddon_memory_gender";
    public static final String TAG_PERSONALITY = "swemaddon_memory_personality";
    public static final String TAG_BRAND = "swemaddon_memory_brand";
    public static final String TAG_AGE = "swemaddon_memory_age";

    public MemoryHorseshoeItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        if (!stack.hasTag() || !stack.getTag().contains(TAG_NAME)) {
            tooltip.add(Component.literal("§7A keepsake from a beloved horse."));
            return;
        }
        tooltip.add(Component.literal("§7Name: §f" + stack.getTag().getString(TAG_NAME)));
        tooltip.add(Component.literal("§7Gender: §f" + stack.getTag().getString(TAG_GENDER)));
        tooltip.add(Component.literal("§7Personality: §f" + stack.getTag().getString(TAG_PERSONALITY)));
        tooltip.add(Component.literal("§7Brand: §f" + stack.getTag().getString(TAG_BRAND)));
        tooltip.add(Component.literal("§7Age: §f" + stack.getTag().getString(TAG_AGE)));
        tooltip.add(Component.literal("§8Right-click in the air to remember."));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            if (stack.hasTag() && stack.getTag().contains(TAG_NAME)) {
                player.displayClientMessage(Component.literal("§6=== " + stack.getTag().getString(TAG_NAME) + " ==="), false);
                player.displayClientMessage(Component.literal("§7Gender: §f" + stack.getTag().getString(TAG_GENDER)), false);
                player.displayClientMessage(Component.literal("§7Personality: §f" + stack.getTag().getString(TAG_PERSONALITY)), false);
                player.displayClientMessage(Component.literal("§7Brand: §f" + stack.getTag().getString(TAG_BRAND)), false);
                player.displayClientMessage(Component.literal("§7Age: §f" + stack.getTag().getString(TAG_AGE)), false);
            } else {
                player.displayClientMessage(Component.literal("§7The horseshoe gleams with old memories."), true);
            }
            level.playSound(null, player.blockPosition(), SoundEvents.METAL_PLACE, SoundSource.NEUTRAL, 0.6F, 1.6F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}

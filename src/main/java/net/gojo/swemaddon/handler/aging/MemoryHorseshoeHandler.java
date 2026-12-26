package net.gojo.swemaddon.handler.aging;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import net.gojo.swemaddon.init.SwemAddonItems;
import net.gojo.swemaddon.init.MemoryHorseshoeItem;
import net.gojo.swemaddon.procedures.AgeProcedure;
import net.gojo.swemaddon.util.HorseHelper;

public final class MemoryHorseshoeHandler {

    private static final String TAG_DROPPED = "swemaddon_memoryDropped";

    private MemoryHorseshoeHandler() {
    }

    public static void dropMemoryHorseshoe(Entity horse) {
        if (horse == null || !(horse.level() instanceof ServerLevel level))
            return;

        CompoundTag data = horse.getPersistentData();
        if (data.getBoolean(TAG_DROPPED))
            return;
        data.putBoolean(TAG_DROPPED, true);

        ItemStack memory = createMemoryHorseshoe(horse);
        ItemStack paper = createRainbowPaper(horse);
        BlockPos pos = horse.blockPosition();
        BlockState state = level.getBlockState(pos);

        if (state.isAir() || state.canBeReplaced()) {
            level.setBlock(pos, Blocks.CHEST.defaultBlockState(), 3);
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof ChestBlockEntity chest) {
                chest.setItem(13, memory);
                chest.setItem(14, paper);
                return;
            }
        }

        ItemEntity drop = new ItemEntity(level, horse.getX(), horse.getY(), horse.getZ(), memory);
        drop.setPickUpDelay(0);
        level.addFreshEntity(drop);
    }

    public static ItemStack createMemoryHorseshoe(Entity horse) {
        ItemStack stack = new ItemStack(SwemAddonItems.MEMORY_HORSESHOE.get());
        CompoundTag data = horse.getPersistentData();

        String name = horse.hasCustomName() ? horse.getCustomName().getString() : "Horse";
        String gender = HorseHelper.getGenderDisplay(horse);
        if (gender == null || gender.isEmpty())
            gender = "Unknown";

        String personality = data.getString("personality");
        if (personality.isEmpty())
            personality = "Unknown";

        String brand = data.getString("swemaddon_brand");
        if (brand.isEmpty())
            brand = "None";

        String age = AgeProcedure.fromHorse(horse);
        if (age == null || age.isEmpty())
            age = data.getString("age");
        if (age.isEmpty())
            age = "Unknown";

        CompoundTag tag = stack.getOrCreateTag();
        tag.putString(MemoryHorseshoeItem.TAG_NAME, name);
        tag.putString(MemoryHorseshoeItem.TAG_GENDER, gender);
        tag.putString(MemoryHorseshoeItem.TAG_PERSONALITY, personality);
        tag.putString(MemoryHorseshoeItem.TAG_BRAND, brand);
        tag.putString(MemoryHorseshoeItem.TAG_AGE, age);
        stack.setHoverName(Component.literal("§7" + name + "'s Horseshoe"));
        return stack;
    }

    private static ItemStack createRainbowPaper(Entity horse) {
        String name = horse.hasCustomName() ? horse.getCustomName().getString() : "Horse";
        ItemStack paper = new ItemStack(Items.PAPER);
        paper.setHoverName(Component.literal(name + " has peacefully crossed the rainbow bridge."));
        return paper;
    }
}

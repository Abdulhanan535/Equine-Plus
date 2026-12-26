package net.gojo.swemaddon.init;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import net.gojo.swemaddon.util.HorseHelper;
import net.gojo.swemaddon.util.HorseInfoUtil;

import javax.annotation.Nullable;
import java.util.List;

public class ClipboardItem extends Item {

    public ClipboardItem(Properties properties) {
        super(properties);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
            TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);

        Player player = net.minecraft.client.Minecraft.getInstance().player;
        if (player == null)
            return;

        var horse = HorseHelper.getTargetedHorse(player);
        if (horse == null) {
            tooltip.add(Component.literal("§7Right-click a supported horse to print its record,"));
            tooltip.add(Component.literal("§7or look at one to preview it here."));
            return;
        }

        String info = HorseInfoUtil.buildInfo(horse);
        for (String line : info.split("\n")) {
            tooltip.add(Component.literal(line));
        }
    }
}

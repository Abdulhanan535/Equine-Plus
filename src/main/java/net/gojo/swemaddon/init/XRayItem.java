package net.gojo.swemaddon.init;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class XRayItem extends Item {
    public static final String TAG_HORSE = "swemaddon_xray_horse";
    public static final String TAG_RESULT = "swemaddon_xray_result";
    public static final String CLEAR = "No abnormalities detected";

    public XRayItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        if (!stack.hasTag() || !stack.getTag().contains(TAG_HORSE)) {
            tooltip.add(Component.literal("§7A blank scan. Run the X-Ray Machine"));
            tooltip.add(Component.literal("§7on a supported horse to produce a film."));
            return;
        }
        String horse = stack.getTag().getString(TAG_HORSE);
        String result = stack.getTag().getString(TAG_RESULT);
        tooltip.add(Component.literal("§7Horse: §f" + horse));
        if (CLEAR.equals(result)) {
            tooltip.add(Component.literal("§7Diagnosis: §a" + result));
        } else {
            tooltip.add(Component.literal("§7Diagnosis: §c" + result));
        }
        tooltip.add(Component.literal("§8Right-click in the air to review the film."));
    }
}

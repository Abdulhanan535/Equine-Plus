package net.gojo.swemaddon.procedures;

import net.minecraft.world.entity.Entity;

public class GetIDProcedure {
    public static String execute(Entity entity) {
        if (entity == null)
            return "";

        int id = 0;
        if (entity.isPassenger()) {
            Entity mount = entity.getVehicle();
            if (mount != null)
                id = mount.getPersistentData().getInt("swem_addon_id");
        } else {
            id = entity.getPersistentData().getInt("swem_addon_id");
        }

        if (id == 0)
            return "";

        return String.format("#%04d", id);
    }

    public static String fromHorse(Entity horse) {
        if (horse == null)
            return "";
        int id = horse.getPersistentData().getInt("swem_addon_id");
        if (id == 0)
            return "";
        return String.format("#%04d", id);
    }
}

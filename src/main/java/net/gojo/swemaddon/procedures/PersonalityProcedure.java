package net.gojo.swemaddon.procedures;

import net.minecraft.world.entity.Entity;

public class PersonalityProcedure {
	public static String execute(Entity entity) {
		if (entity == null)
			return "";
		if (entity.isPassenger()) {
			return fromHorse(entity.getVehicle());
		}
		return "";
	}

	public static String fromHorse(Entity horse) {
		if (horse == null)
			return "";
		return horse.getPersistentData().getString("personality");
	}
}

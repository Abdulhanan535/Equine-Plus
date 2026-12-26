package net.gojo.swemaddon.procedures;

import net.minecraft.world.entity.Entity;

import net.gojo.swemaddon.illness.IllnessHelper;
import net.gojo.swemaddon.illness.IllnessInstance;
import net.gojo.swemaddon.SWEMAddonConfig;

import java.util.List;

public class IllnessProcedure {
	public static String execute(Entity entity) {
		if (entity == null)
			return "";
		if (!entity.isPassenger())
			return "";

		return fromHorse(entity.getVehicle());
	}

	public static String fromHorse(Entity horse) {
		if (horse == null)
			return "";

		if (SWEMAddonConfig.SPEC.isLoaded() && !SWEMAddonConfig.ENABLE_ILLNESS.get())
			return "§7[Disabled]";

		List<IllnessInstance> illnesses = IllnessHelper.getIllnesses(horse);
		if (illnesses.isEmpty())
			return "Healthy";

		StringBuilder sb = new StringBuilder();
		for (IllnessInstance illness : illnesses) {
			if (sb.length() > 0)
				sb.append(", ");
			if (illness.isDiagnosed()) {
				sb.append(illness.getType().getDisplayName());
			} else {
				sb.append("Undiagnosed");
			}
		}
		return sb.toString();
	}
}

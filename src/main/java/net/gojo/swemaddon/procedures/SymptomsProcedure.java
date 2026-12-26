package net.gojo.swemaddon.procedures;

import net.minecraft.world.entity.Entity;

import net.gojo.swemaddon.illness.IllnessHelper;
import net.gojo.swemaddon.illness.IllnessInstance;
import net.gojo.swemaddon.illness.Symptom;
import net.gojo.swemaddon.SWEMAddonConfig;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class SymptomsProcedure {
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

		Set<String> symptoms = new LinkedHashSet<>();
		for (IllnessInstance illness : illnesses) {
			if (illness.isSymptomsHidden())
				continue;
			for (Symptom symptom : illness.getType().getSymptoms()) {
				symptoms.add(symptom.getDisplayName());
			}
		}

		if (symptoms.isEmpty())
			return "Healthy";

		return String.join(", ", symptoms);
	}
}

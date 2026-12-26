package net.gojo.swemaddon.procedures;

import net.minecraft.world.entity.Entity;
import net.gojo.swemaddon.SWEMAddonConfig;
import net.gojo.swemaddon.util.TimeHelper;

public class AgeProcedure {
	public static String execute(Entity entity) {
		if (entity == null)
			return "";
		if (SWEMAddonConfig.SPEC.isLoaded() && !SWEMAddonConfig.ENABLE_AGING.get())
			return "§7Age: [Disabled]";
		if (entity.isPassenger()) {
			return fromHorse(entity.getVehicle());
		}
		return "";
	}

	public static String fromHorse(Entity mount) {
		if (mount == null)
			return "";
		if (SWEMAddonConfig.SPEC.isLoaded() && !SWEMAddonConfig.ENABLE_AGING.get())
			return "§7Age: [Disabled]";

		var data = mount.getPersistentData();
		String baseAge = data.getString("age");
		if (baseAge == null || baseAge.isEmpty())
			return "";

		boolean irlMode = SWEMAddonConfig.SPEC.isLoaded() && SWEMAddonConfig.ENABLE_PASSAGE_OF_TIME.get();
		long totalDays = 0;

		if (irlMode) {
			long birthStamp = data.getLong("swemaddon_birthStamp");
			if (birthStamp > 0) {
				long elapsed = System.currentTimeMillis() - birthStamp;
				totalDays = elapsed / 86400000L;
			}
		} else {
			long ticks = data.getLong("ageTimer");
			totalDays = ticks / 24000L;
		}

		int daysPerDay = SWEMAddonConfig.SPEC.isLoaded() ? SWEMAddonConfig.DAYS_PER_DAY.get() : 1;
		int daysPerMonth = SWEMAddonConfig.SPEC.isLoaded() ? SWEMAddonConfig.DAYS_PER_MONTH.get() : 7;
		int daysPerYear = SWEMAddonConfig.SPEC.isLoaded() ? SWEMAddonConfig.DAYS_PER_YEAR.get() : 84;

		long years = totalDays / daysPerYear;
		long rem1 = totalDays % daysPerYear;
		long months = rem1 / daysPerMonth;
		long rem2 = rem1 % daysPerMonth;
		long days = rem2 / daysPerDay;

		return baseAge + " (" + years + "y " + months + "m " + days + "d)";
	}
}

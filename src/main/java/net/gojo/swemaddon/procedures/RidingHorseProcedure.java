package net.gojo.swemaddon.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Display;

public class RidingHorseProcedure {
	public static Entity execute(LevelAccessor world, Entity entity) {
		if (entity == null)
			return null;
		if (entity.isPassenger()) {
			return entity.getVehicle();
		}
		return world instanceof Level _level ? new Display.TextDisplay(EntityType.TEXT_DISPLAY, _level) : null;
	}
}

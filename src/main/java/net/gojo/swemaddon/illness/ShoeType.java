package net.gojo.swemaddon.illness;

import net.gojo.swemaddon.SWEMAddonConfig;

public enum ShoeType {
    NONE("none", "Barefoot", null),
    RACING_PLATES("racing_plates", "Racing Plates", "racing_plates") {
        @Override
        public double getSpeedBoost() {
            return SWEMAddonConfig.SPEC.isLoaded()
                    ? SWEMAddonConfig.RACING_PLATE_SPEED_BOOST.get() / 100.0
                    : 0.0;
        }
    },
    KEG_HORSESHOES("keg_horseshoes", "Keg Horseshoes", "keg_horseshoes") {
        @Override
        public double getSpeedBoost() {
            return SWEMAddonConfig.SPEC.isLoaded()
                    ? SWEMAddonConfig.KEG_HORSESHOE_SPEED_BOOST.get() / 100.0
                    : 0.0;
        }
    },
    EGG_BAR_SHOES("egg_bar_shoes", "Egg Bar Shoes", "egg_bar_shoes"),
    HEART_BAR_SHOES("heart_bar_shoes", "Heart Bar Shoes", "heart_bar_shoes");

    private final String id;
    private final String displayName;
    private final String commandName;

    ShoeType(String id, String displayName, String commandName) {
        this.id = id;
        this.displayName = displayName;
        this.commandName = commandName;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getCommandName() {
        return commandName;
    }

    public double getSpeedBoost() {
        return 0.0;
    }

    public static ShoeType fromId(String id) {
        if (id == null || id.isEmpty())
            return NONE;
        for (ShoeType type : values()) {
            if (type.id.equalsIgnoreCase(id))
                return type;
        }
        return NONE;
    }
}

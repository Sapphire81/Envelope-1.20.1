package io.github.mortuusars.envelope.integration;

import net.minecraft.world.item.DyeColor;

import java.util.Set;

public final class DyeDepot {
    public static final String ID = "dye_depot";

    private static final Set<String> COLORS = Set.of(
            "maroon", "rose", "coral", "indigo", "navy", "slate", "olive", "amber",
            "beige", "teal", "mint", "aqua", "verdant", "forest", "ginger", "tan");

    private DyeDepot() {
    }

    public static boolean isDyeDepotColor(DyeColor color) {
        return COLORS.contains(color.getSerializedName());
    }
}

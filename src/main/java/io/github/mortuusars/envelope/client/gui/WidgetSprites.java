package io.github.mortuusars.envelope.client.gui;

import net.minecraft.resources.ResourceLocation;

public record WidgetSprites(ResourceLocation normal, ResourceLocation highlighted, ResourceLocation disabled) {
    public static WidgetSprites threeStates(ResourceLocation normal) {
        return new WidgetSprites(normal, normal.withSuffix("_highlighted"), normal.withSuffix("_disabled"));
    }

    public static WidgetSprites normalAndHighlighted(ResourceLocation normal) {
        return normalAndHighlighted(normal, normal.withSuffix("_highlighted"));
    }

    public static WidgetSprites normalAndHighlighted(ResourceLocation normal, ResourceLocation highlighted) {
        return new WidgetSprites(normal, highlighted, normal);
    }

    public static WidgetSprites normalOnly(ResourceLocation normal) {
        return new WidgetSprites(normal, normal, normal);
    }

    public ResourceLocation get(boolean enabled, boolean focused) {
        return enabled ? focused ? highlighted : normal : disabled;
    }
}

package io.github.mortuusars.envelope.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.client.gui.GuiSprites;
import io.github.mortuusars.envelope.world.item.component.seal.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

public class SealRenderer {
    public static final ResourceLocation IRON_DIE_SPRITE = Envelope.resource("seal/die/iron");
    public static final ResourceLocation SEAL_GLINT_SPRITE = Envelope.resource("seal/glint");
    public static final ResourceLocation LOCK_SPRITE = Envelope.resource("seal/lock");
    public static final ResourceLocation LOCKED_OVERLAY_SPRITE = Envelope.resource("seal/locked_overlay");

    public void render(Seal seal, GuiGraphics guiGraphics, int x, int y) {
        SealMaterial material = seal.material().value();
        ShadingPalette colors = material.impressionPalette();

        ResourceLocation materialTexture = material.sprite();
        ResourceLocation impressionTexture = seal.impression().value().sprite();

        // Background
        GuiSprites.blit(guiGraphics, materialTexture, x, y, 32, 32);

        // Side
        setShaderTintColor(colors.side());
        GuiSprites.blit(guiGraphics, impressionTexture, x + 1, y + 2, 32, 32);
        GuiSprites.blit(guiGraphics, impressionTexture, x, y + 2, 32, 32);
        GuiSprites.blit(guiGraphics, impressionTexture, x - 1, y + 2, 32, 32);
        GuiSprites.blit(guiGraphics, impressionTexture, x + 1, y + 1, 32, 32);
        GuiSprites.blit(guiGraphics, impressionTexture, x, y + 1, 32, 32);
        GuiSprites.blit(guiGraphics, impressionTexture, x - 1, y + 1, 32, 32);
        GuiSprites.blit(guiGraphics, impressionTexture, x + 1, y, 32, 32);
        GuiSprites.blit(guiGraphics, impressionTexture, x, y, 32, 32);
        GuiSprites.blit(guiGraphics, impressionTexture, x - 1, y, 32, 32);
        GuiSprites.blit(guiGraphics, impressionTexture, x + 1, y - 1, 32, 32);
        GuiSprites.blit(guiGraphics, impressionTexture, x, y - 1, 32, 32);
        GuiSprites.blit(guiGraphics, impressionTexture, x - 1, y - 1, 32, 32);
        GuiSprites.blit(guiGraphics, impressionTexture, x, y - 2, 32, 32);

        // Shadow
        setShaderTintColor(colors.shadow());
        GuiSprites.blit(guiGraphics, impressionTexture, x, y + 1, 32, 32);

        // Highlight
        setShaderTintColor(colors.highlight());
        GuiSprites.blit(guiGraphics, impressionTexture, x, y - 1, 32, 32);

        // Base
        setShaderTintColor(colors.base());
        GuiSprites.blit(guiGraphics, impressionTexture, x, y, 32, 32);

        RenderSystem.setShaderColor(1, 1, 1, 1);

        if (material.hasGlint()) {
            RenderSystem.enableBlend();
            GuiSprites.blit(guiGraphics, SEAL_GLINT_SPRITE, 32, 32, 0, 0, x + 1, y + 1, 32, 32);
            RenderSystem.disableBlend();
        }

        seal.lock().ifPresent(lock -> {
            if (lock.isLocked(Minecraft.getInstance().level)) {
                // Heartbeat pulsing effect:
                double time = (Minecraft.getInstance().level.getGameTime() + Minecraft.getInstance().getFrameTime()) / 20.0;
                double beat = Math.pow((Math.sin(time * Math.PI * 2 * 1) + 1.0) * 0.5, 10);
                float brightness = (float) Mth.lerp(beat, 1.0, 1.4);
                RenderSystem.setShaderColor(brightness, brightness, brightness, 1.0f);

                RenderSystem.enableBlend();
                GuiSprites.blit(guiGraphics, LOCKED_OVERLAY_SPRITE, 34, 34,
                      0, 0, x - 1, y - 1, 34, 34);
                RenderSystem.disableBlend();

                GuiSprites.blit(guiGraphics, LOCK_SPRITE, 34, 34,
                      0, 0, x - 1, y - 1, 34, 34);
                RenderSystem.setShaderColor(1, 1, 1, 1);
            }
        });
    }

    public void renderDie(SealSymbol impression, ShadingPalette colors, GuiGraphics guiGraphics, int x, int y) {
        // Background
        GuiSprites.blit(guiGraphics, IRON_DIE_SPRITE, x, y, 30, 30);

        ResourceLocation impressionSprite = impression.sprite();

        // flipping the sprite on the X axis is a bit tricky, hopefully it'll not break

        y--;

        // Side
        setShaderTintColor(colors.side());
        GuiSprites.blit(guiGraphics, impressionSprite, -30, 30, -30, 0, x + 1, y + 1, 30, 30);
        GuiSprites.blit(guiGraphics, impressionSprite, -30, 30, -30, 0, x, y + 1, 30, 30);
        GuiSprites.blit(guiGraphics, impressionSprite, -30, 30, -30, 0, x - 1, y + 1, 30, 30);
        GuiSprites.blit(guiGraphics, impressionSprite, -30, 30, -30, 0, x + 1, y, 30, 30);
        GuiSprites.blit(guiGraphics, impressionSprite, -30, 30, -30, 0, x, y, 30, 30);
        GuiSprites.blit(guiGraphics, impressionSprite, -30, 30, -30, 0, x - 1, y, 30, 30);
        GuiSprites.blit(guiGraphics, impressionSprite, -30, 30, -30, 0, x + 1, y - 1, 30, 30);
        GuiSprites.blit(guiGraphics, impressionSprite, -30, 30, -30, 0, x, y - 1, 30, 30);
        GuiSprites.blit(guiGraphics, impressionSprite, -30, 30, -30, 0, x - 1, y - 1, 30, 30);
        GuiSprites.blit(guiGraphics, impressionSprite, -30, 30, -30, 0, x + 1, y - 2, 30, 30);
        GuiSprites.blit(guiGraphics, impressionSprite, -30, 30, -30, 0, x, y - 2, 30, 30);
        GuiSprites.blit(guiGraphics, impressionSprite, -30, 30, -30, 0, x - 1, y - 2, 30, 30);

        // Highlight
        setShaderTintColor(colors.highlight());
        GuiSprites.blit(guiGraphics, impressionSprite, -30, 30, -30, 0, x, y + 1, 30, 30);

        // Shadow
        setShaderTintColor(colors.shadow());
        GuiSprites.blit(guiGraphics, impressionSprite, -30, 30, -30, 0, x, y - 1, 30, 30);

        // Base
        setShaderTintColor(colors.base());
        GuiSprites.blit(guiGraphics, impressionSprite, -30, 30, -30, 0, x, y, 30, 30);

        RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    public static void setShaderTintColor(int color) {
        RenderSystem.setShaderColor(tintFactor(FastColor.ARGB32.red(color)), tintFactor(FastColor.ARGB32.green(color)),
                tintFactor(FastColor.ARGB32.blue(color)), tintFactor(FastColor.ARGB32.alpha(color)));
    }

    private static float tintFactor(int channel) {
        // Mortaar's TintColor treats 127 as neutral so brighter values can lighten the gray symbol.
        return (channel - 127) / 127f + 1f;
    }

    // Have you seen someone rendering textures this way? Now you have.
    // Patent Pending ™
}

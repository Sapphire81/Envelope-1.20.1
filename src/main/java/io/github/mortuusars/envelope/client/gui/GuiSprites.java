package io.github.mortuusars.envelope.client.gui;

import io.github.mortuusars.envelope.Envelope;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.TextureAtlasHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;

public final class GuiSprites extends TextureAtlasHolder {
    private static final ResourceLocation ATLAS = Envelope.resource("textures/atlas/envelope_gui.png");
    private static GuiSprites instance;

    private GuiSprites() {
        super(Minecraft.getInstance().getTextureManager(), ATLAS, Envelope.resource("gui"));
    }

    public static void register(RegisterClientReloadListenersEvent event) {
        instance = new GuiSprites();
        event.registerReloadListener(instance);
    }

    public static void blit(GuiGraphics graphics, ResourceLocation id, int x, int y, int width, int height) {
        blit(graphics, id, x, y, 0, width, height);
    }

    public static void blit(GuiGraphics graphics, ResourceLocation id, int x, int y, int z, int width, int height) {
        graphics.blit(x, y, z, width, height, instance.getSprite(id));
    }

    public static void blit(GuiGraphics graphics, ResourceLocation id, int spriteWidth, int spriteHeight,
                            int u, int v, int x, int y, int width, int height) {
        TextureAtlasSprite sprite = instance.getSprite(id);
        int pixelWidth = sprite.contents().width();
        int pixelHeight = sprite.contents().height();
        int atlasWidth = Math.round(pixelWidth / (sprite.getU1() - sprite.getU0()));
        int atlasHeight = Math.round(pixelHeight / (sprite.getV1() - sprite.getV0()));
        float atlasU = sprite.getX() + (float) u * pixelWidth / spriteWidth;
        float atlasV = sprite.getY() + (float) v * pixelHeight / spriteHeight;
        int regionWidth = Math.round((float) width * pixelWidth / spriteWidth);
        int regionHeight = Math.round((float) height * pixelHeight / spriteHeight);
        graphics.blit(ATLAS, x, y, width, height, atlasU, atlasV, regionWidth, regionHeight, atlasWidth, atlasHeight);
    }
}

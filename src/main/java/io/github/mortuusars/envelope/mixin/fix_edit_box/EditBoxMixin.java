package io.github.mortuusars.envelope.mixin.fix_edit_box;

import io.github.mortuusars.envelope.client.gui.screen.AddressTagScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EditBox.class)
public abstract class EditBoxMixin extends AbstractWidget {
    public EditBoxMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @ModifyConstant(method = "renderWidget(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", constant = @Constant(intValue = 0xFF808080))
    private int onRenderWidget(int constant) {
        if (Minecraft.getInstance().screen instanceof AddressTagScreen addressTagScreen) {
            return addressTagScreen.getSuggestionTextColor();
        }
        return constant;
    }

    @Inject(method = "renderWidget(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"))
    private void onRenderWidgetHead(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (Minecraft.getInstance().screen instanceof AddressTagScreen) {
            guiGraphics.enableScissor(getX() - 1, getY(), getX() + getWidth() + 1, getY() + getHeight());
        }
    }

    @Inject(method = "renderWidget(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("RETURN"))
    private void onRenderWidgetReturn(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (Minecraft.getInstance().screen instanceof AddressTagScreen) {
            guiGraphics.disableScissor();
        }
    }
}
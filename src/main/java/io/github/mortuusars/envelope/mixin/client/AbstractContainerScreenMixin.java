package io.github.mortuusars.envelope.mixin.client;

import io.github.mortuusars.envelope.client.gui.screen.AbstractInHandContainerScreen;
import io.github.mortuusars.envelope.client.gui.screen.MailboxScreen;
import io.github.mortuusars.envelope.client.gui.screen.PaybackTagScreen;
import io.github.mortuusars.envelope.world.item.ApplicatorItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
    @Shadow
    private ItemStack lastQuickMoved;

    @Shadow
    protected Slot hoveredSlot;

    @Inject(method = "renderSlot(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/inventory/Slot;)V", at = @At("RETURN"))
    private void envelope$renderSlotOverlays(GuiGraphics graphics, Slot slot, CallbackInfo callback) {
        Object screen = this;
        if (screen instanceof AbstractInHandContainerScreen<?> inHand) {
            inHand.renderSlotOverlays(graphics, slot);
        } else if (screen instanceof MailboxScreen mailbox) {
            mailbox.renderSlotOverlays(graphics, slot);
        }
    }

    @Inject(method = "mouseReleased(DDI)Z", at = @At("HEAD"))
    private void envelope$clearQuickMove(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> callback) {
        if ((Object) this instanceof PaybackTagScreen) {
            lastQuickMoved = ItemStack.EMPTY;
        }
    }

    @Inject(method = "renderTooltip(Lnet/minecraft/client/gui/GuiGraphics;II)V", at = @At("RETURN"))
    private void envelope$renderApplicatorTooltip(GuiGraphics graphics, int x, int y, CallbackInfo callback) {
        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
        Minecraft minecraft = Minecraft.getInstance();
        ItemStack carried = screen.getMenu().getCarried();
        if (minecraft.player != null && hoveredSlot != null && hoveredSlot.hasItem() && !carried.isEmpty()
                && carried.getItem() instanceof ApplicatorItem applicator
                && applicator.canBeAppliedTo(minecraft.player, screen.getMenu(), hoveredSlot, carried)) {
            Font font = minecraft.font;
            graphics.renderTooltip(font, hoveredSlot.getItem(), x, y);
        }
    }
}

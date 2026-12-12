package io.github.mortuusars.envelope.mixin.shears_clearing;

import io.github.mortuusars.envelope.world.item.mail.Mail;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "overrideStackedOnOther(Lnet/minecraft/world/inventory/Slot;Lnet/minecraft/world/inventory/ClickAction;Lnet/minecraft/world/entity/player/Player;)Z",
            at = @At("RETURN"), cancellable = true)
    private void envelope$useShears(Slot slot, ClickAction action, Player player, CallbackInfoReturnable<Boolean> callback) {
        ItemStack stack = (ItemStack) (Object) this;
        if (!callback.getReturnValue() && stack.getItem() instanceof ShearsItem && Mail.handleShearsUse(stack, slot, action, player)) {
            callback.setReturnValue(true);
        }
    }
}

package io.github.mortuusars.envelope.mixin.tooltip;

import io.github.mortuusars.envelope.event.CommonEvents;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "getTooltipImage()Ljava/util/Optional;", at = @At("RETURN"), cancellable = true)
    private void envelope$modifyTooltipImage(CallbackInfoReturnable<Optional<TooltipComponent>> callback) {
        callback.setReturnValue(CommonEvents.modifyTooltipImage(callback.getReturnValue(), (ItemStack) (Object) this));
    }
}

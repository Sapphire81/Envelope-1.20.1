package io.github.mortuusars.envelope.mixin.paper_box_fall;

import io.github.mortuusars.envelope.world.block.PaperBoxBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Shadow
    public float fallDistance;

    @Unique
    private Float envelope$reducedFallDistance;

    @Inject(method = "checkFallDamage(DZLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)V", at = @At("HEAD"))
    private void envelope$beforeFall(double y, boolean onGround, BlockState state, BlockPos pos, CallbackInfo ci) {
        Entity entity = (Entity) (Object) this;
        if (state.getBlock() instanceof PaperBoxBlock block
                && fallDistance > block.getFallDistanceToBreak(state, pos, entity)) {
            envelope$reducedFallDistance = block.reduceFallDistance(state, pos, entity, fallDistance);
        }
    }

    @Inject(method = "checkFallDamage(DZLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)V", at = @At("RETURN"))
    private void envelope$afterFall(double y, boolean onGround, BlockState state, BlockPos pos, CallbackInfo ci) {
        if (envelope$reducedFallDistance != null) {
            fallDistance = envelope$reducedFallDistance;
            envelope$reducedFallDistance = null;
        }
    }
}

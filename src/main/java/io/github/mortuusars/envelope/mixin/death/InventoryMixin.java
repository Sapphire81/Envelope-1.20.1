package io.github.mortuusars.envelope.mixin.death;

import io.github.mortuusars.envelope.init.ModSoundEvents;
import io.github.mortuusars.envelope.world.item.component.ItemData;
import io.github.mortuusars.envelope.world.item.component.seal.Seal;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(Inventory.class)
public abstract class InventoryMixin {
    @Unique
    private @Nullable ItemStack envelope$keptItem = null;

    @Redirect(method = "dropAll", at = @At(value = "INVOKE",
          target = "Lnet/minecraft/world/entity/player/Player;drop(Lnet/minecraft/world/item/ItemStack;ZZ)Lnet/minecraft/world/entity/item/ItemEntity;"))
    public @Nullable ItemEntity onDropAllDrop(Player instance, ItemStack droppedItem, boolean dropAround, boolean includeThrowerName) {
        Seal seal = ItemData.SEAL.get(droppedItem);
        if (instance.isDeadOrDying()
              && seal != null
              && seal.lock().map(lock -> lock.isOwnedBy(instance) && lock.isLocked(instance.level())).orElse(false)) {
            Vec3 pos = instance.position();
            instance.level().playSound(null, pos.x, pos.y, pos.z, ModSoundEvents.SOULBOUND_SEAL_STAMP_UNLOCK.get(), SoundSource.PLAYERS,
                  1f, instance.getRandom().nextFloat() * 0.3f + 0.85f);
            if (instance.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SCULK_SOUL, pos.x, pos.y, pos.z, 5, 0.3, 0.3, 0.3, 0);
            }

            droppedItem.getOrCreateTag().putBoolean("envelope_keep_in_inventory_on_transfer", true);

            envelope$keptItem = droppedItem;
            return null;
        }
        return instance.drop(droppedItem, dropAround, includeThrowerName);
    }

    @SuppressWarnings("unchecked")
    @Redirect(method = "dropAll", at = @At(value = "INVOKE", target = "Ljava/util/List;set(ILjava/lang/Object;)Ljava/lang/Object;"))
    private <E> E onDropAllSet(List<E> instance, int i, E e) {
        if (envelope$keptItem != null) {
            e = (E) envelope$keptItem;
            envelope$keptItem = null;
        }

        return instance.set(i, e);
    }
}

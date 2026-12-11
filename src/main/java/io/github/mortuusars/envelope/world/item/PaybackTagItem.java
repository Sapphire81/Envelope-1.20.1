package io.github.mortuusars.envelope.world.item;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.init.ModItems;
import io.github.mortuusars.envelope.init.ModSoundEvents;
import io.github.mortuusars.envelope.world.inventory.PaybackTagMenu;
import io.github.mortuusars.envelope.world.item.component.ItemData;
import io.github.mortuusars.envelope.world.item.component.PaybackRequest;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

public class PaybackTagItem extends Item implements ApplicatorItem {
    public PaybackTagItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return Optional.ofNullable(ItemData.PAYBACK_TAG_CONTENTS.get(stack));
    }

    @Override
    public boolean canBeAppliedTo(Player player, AbstractContainerMenu menu, Slot slot, ItemStack carried) {
        if (!slot.allowModification(player)) {
            return false;
        }

        if (slot.getItem().is(Envelope.Tags.Items.MAILABLE)) {
            return !Objects.equals(
                  ItemData.PAYBACK_TAG_CONTENTS.get(carried),
                  ItemData.MAIL_PAYBACK_TAG.get(slot.getItem()));
        }

        if (slot.getItem().is(ModItems.PAYBACK_TAG.get())) {
            return !Objects.equals(
                  ItemData.PAYBACK_TAG_CONTENTS.get(carried),
                  ItemData.PAYBACK_TAG_CONTENTS.get(slot.getItem()));
        }

        return false;
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY) return false;
        if (!slot.allowModification(player)) return false;
        ItemStack target = slot.getItem();

        @Nullable PaybackRequest request = ItemData.PAYBACK_TAG_CONTENTS.get(stack);

        if (target.is(Envelope.Tags.Items.MAILABLE)) {
            @Nullable PaybackRequest existingTag = ItemData.MAIL_PAYBACK_TAG.get(target);
            if (request != null) {
                if (stack.getCount() < target.getCount()) {
                    player.playSound(ModSoundEvents.UI_ACTION_BLOCKED.get(), 1, 1);
                    return true;
                }

                if (request.equals(existingTag)) {
                    player.playSound(ModSoundEvents.UI_ACTION_BLOCKED.get(), 1, 1);
                    return true;
                }
                ItemData.MAIL_PAYBACK_TAG.set(target, request);
            } else {
                if (existingTag == null) {
                    player.playSound(ModSoundEvents.UI_ACTION_BLOCKED.get(), 1, 1);
                    return true;
                }
                ItemData.MAIL_PAYBACK_TAG.remove(target);
            }

            slot.setChanged();
            if (request != null && !player.isCreative()) {
                stack.shrink(target.getCount());
            }
            player.playSound(SoundEvents.ARMOR_EQUIP_GENERIC, 1, 1);
            return true;
        }

        // Copy request from carried item to target, but only if requests are different (to not block usual stack splitting behavior)
        if (target.is(ModItems.PAYBACK_TAG.get())
              && !Objects.equals(request, ItemData.PAYBACK_TAG_CONTENTS.get(target))) {
            ItemData.PAYBACK_TAG_CONTENTS.set(target, request);
            player.playSound(ModSoundEvents.UI_WRITE.get(), 1, 1);
            return true;
        }

        return false;
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player.isSecondaryUseActive()) {
            @Nullable PaybackRequest removedRequest = ItemData.PAYBACK_TAG_CONTENTS.remove(player.getItemInHand(hand));
            if (removedRequest != null) {
                player.playSound(ModSoundEvents.UI_WRITE.get(), 0.35f, 1);
                return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
            }
        }

        if (player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(
                  serverPlayer,
                  new SimpleMenuProvider((id, inventory, pl) ->
                        new PaybackTagMenu(id, inventory, hand), Component.translatable("container.envelope.payback_tag")),
                  buffer -> buffer.writeEnum(hand));
            player.getCooldowns().addCooldown(this, 5);
        }

        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }
}

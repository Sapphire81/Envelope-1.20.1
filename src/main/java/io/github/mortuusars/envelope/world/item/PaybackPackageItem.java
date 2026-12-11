package io.github.mortuusars.envelope.world.item;

import io.github.mortuusars.envelope.init.ModSoundEvents;
import io.github.mortuusars.envelope.util.Colors;
import io.github.mortuusars.envelope.util.GameTimeText;
import io.github.mortuusars.envelope.world.inventory.PaybackPackageMenu;
import io.github.mortuusars.envelope.world.item.component.ItemData;
import io.github.mortuusars.envelope.world.item.component.PaybackSubject;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class PaybackPackageItem extends Item {
    public PaybackPackageItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public @NotNull Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return Optional.ofNullable(ItemData.PACKAGE_CONTENTS.get(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level context, List<Component> components, TooltipFlag flag) {
        appendPaybackHoverText(stack, context, components, flag);
    }

    public static void appendPaybackHoverText(ItemStack stack, @Nullable Level context, List<Component> components, TooltipFlag flag) {
        appendPaybackSubjectHoverText(components, ItemData.PAYBACK_SUBJECT.get(stack), context);
    }

    public static void appendPaybackSubjectHoverText(List<Component> components, @Nullable PaybackSubject subject, @Nullable Level context) {
        if (subject == null || subject.mail().isEmpty()) {
            return;
        }

        long remainingTicks = subject.expiresAt() - Optional.ofNullable(context).map(Level::getGameTime).orElse(0L);
        if (remainingTicks < 1) {
            components.add(Component.translatable("gui.envelope.payback.expired").withStyle(style -> style.withColor(Colors.TOOLTIP_RED)));
        } else {
            MutableComponent time = Screen.hasShiftDown()
                  ? GameTimeText.format(remainingTicks, false)
                  : GameTimeText.format(remainingTicks, true);

            components.add(Component.literal("⌛ ").append(time).withStyle(style -> style.withColor(Colors.TOOLTIP_RED)));
        }
    }

    // --

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player instanceof ServerPlayer serverPlayer) {
            ItemData.OPEN.set(stack, Unit.INSTANCE);
            SimpleMenuProvider menuProvider = new SimpleMenuProvider(
                  (id, inventory, pl) -> new PaybackPackageMenu(id, inventory, hand), stack.getHoverName());
            NetworkHooks.openScreen(serverPlayer, menuProvider, buffer -> buffer.writeEnum(hand));
        }

        player.level().playSound(player, player, ModSoundEvents.PAPER_TEAR.get(), SoundSource.PLAYERS, 0.6f, 0.95f);
        return InteractionResultHolder.success(stack);
    }
}

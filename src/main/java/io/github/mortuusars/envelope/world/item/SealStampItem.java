package io.github.mortuusars.envelope.world.item;

import io.github.mortuusars.envelope.Config;
import io.github.mortuusars.envelope.init.ModSoundEvents;
import io.github.mortuusars.envelope.init.ModStats;
import io.github.mortuusars.envelope.util.RegistryValues;
import io.github.mortuusars.envelope.world.inventory.tooltip.SealDieTooltip;
import io.github.mortuusars.envelope.world.item.component.EitherHolder;
import io.github.mortuusars.envelope.world.item.component.ItemData;
import io.github.mortuusars.envelope.world.item.component.seal.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class SealStampItem extends Item implements ApplicatorItem {
    private final @Nullable ResourceKey<SealMaterial> defaultMaterial;

    public SealStampItem(Properties properties) {
        this(properties, null);
    }

    public SealStampItem(Properties properties, @Nullable ResourceKey<SealMaterial> defaultMaterial) {
        super(properties);
        this.defaultMaterial = defaultMaterial;
    }

    // -- Material

    public Optional<EitherHolder<SealMaterial>> getMaterial(ItemStack stack) {
        return Optional.ofNullable(ItemData.SEAL_STAMP_MATERIAL.get(stack))
                .or(() -> Optional.ofNullable(defaultMaterial).map(EitherHolder::new));
    }

    public Holder<SealMaterial> getMaterialOrDefault(ItemStack stack, HolderLookup.Provider registries) {
        return getMaterial(stack)
              .flatMap(eitherHolder -> eitherHolder.unwrap(registries))
              .orElseGet(() -> RegistryValues.getOrThrow(SealMaterial.WAX, registries));
    }

    public boolean canDyeWith(ItemStack stack, DyeColor color) {
        if (!ItemData.SEAL_STAMP_MATERIAL.has(stack)) {
            return true;
        }

        return getMaterial(stack)
              .map(e -> !e.key().equals(SealMaterial.fromDyeColor(color)))
              .orElse(false);
    }

    public boolean canApplyGold(ItemStack stack, Player player) {
        // TODO: next layer
        return false;
    }

    // -- Die

    public Optional<EitherHolder<SealSymbol>> getDie(ItemStack stack) {
        return Optional.ofNullable(ItemData.SEAL_STAMP_DIE.get(stack));
    }

    public Holder<SealSymbol> getDieOrDefault(ItemStack stack, HolderLookup.Provider registries, @Nullable Player player) {
        return getDie(stack)
              .flatMap(eitherHolder -> eitherHolder.unwrap(registries))
              .orElseGet(() -> RegistryValues.getOrThrow(SealSymbol.firstCharOrDefault(player), registries));
    }

    // --

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level context, List<Component> components, TooltipFlag flag) {
        HolderLookup.Provider registries = context == null ? ItemData.registryAccess() : context.registryAccess();
        if (flag.isAdvanced() && registries != null) {
            getMaterial(stack)
                  .flatMap(t -> t.unwrap(registries))
                  .flatMap(Holder::unwrapKey)
                  .ifPresent(key -> {
                      components.add(Component.literal("Material: ").withStyle(ChatFormatting.DARK_GRAY)
                            .append(Component.literal(key.location().toString()).withStyle(ChatFormatting.GRAY)));
                  });

            getDie(stack)
                  .flatMap(t -> t.unwrap(registries))
                  .flatMap(Holder::unwrapKey)
                  .ifPresent(key -> {
                      components.add(Component.literal("Die: ").withStyle(ChatFormatting.DARK_GRAY)
                            .append(Component.literal(key.location().toString()).withStyle(ChatFormatting.GRAY)));
                  });
        }
    }

    @Override
    public @NotNull Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        if (ItemData.SEAL_STAMP_DIE.has(stack)
              || net.minecraftforge.fml.loading.FMLEnvironment.dist != net.minecraftforge.api.distmarker.Dist.CLIENT
              || !Config.Client.HIDE_DEFAULT_SEAL_STAMP_DIE_TOOLTIP_OUTSIDE_OF_INVENTORY.get()
              || Client.isInInventory(stack)) {
            return Optional.of(new SealDieTooltip(getDie(stack)));
        }

        return Optional.empty();
    }

    @Override
    public boolean canBeAppliedTo(Player player, AbstractContainerMenu menu, Slot slot, ItemStack carried) {
        if (!slot.allowModification(player)) {
            return false;
        }

        Seal existingSeal = ItemData.SEAL.get(slot.getItem());
        if (existingSeal != null) {
            return existingSeal.getSignatureAsId().equals(player.getScoreboardName())
                  && canApplyGold(carried, player)
                  && (existingSeal.lock().isEmpty() || !existingSeal.lock().get().isLocked(player.level()));
        }

        return slot.getItem().getItem() instanceof SealableItem sealable && sealable.canSeal(player.level(), slot.getItem());
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY) {
            return false;
        }

        if (!slot.allowModification(player)) {
            player.playSound(ModSoundEvents.UI_ACTION_BLOCKED.get());
            return true;
        }

        ItemStack target = slot.getItem();

        Seal existingSeal = ItemData.SEAL.get(target);
        if (existingSeal != null
              && existingSeal.getSignatureAsId().equals(player.getScoreboardName())
              && canApplyGold(stack, player)
              && (existingSeal.lock().isEmpty() || !existingSeal.lock().get().isLocked(player.level()))) {
            Seal newSeal = Seal.copy(existingSeal, player.level().registryAccess())
                  .material(existingSeal.material().is(SealMaterial.GOLD)
                        ? getMaterialOrDefault(stack, player.level().registryAccess())
                        : RegistryValues.getOrThrow(SealMaterial.GOLD, player.level().registryAccess()))
                  .owner(player)
                  .build();

            ItemData.SEAL.set(target, newSeal);
            slot.set(target);
            player.playSound(ModSoundEvents.SEAL_STAMP_APPLY.get(), 1f, player.getRandom().nextFloat() * 0.4f + 0.80f);
            return true;
        }

        if (!(target.getItem() instanceof SealableItem sealable) || !sealable.canSeal(player.level(), target)) {
            player.playSound(ModSoundEvents.UI_ACTION_BLOCKED.get());
            return true;
        }

        Seal seal = createSeal(stack, player);
        ItemStack sealResult = applySealToItem(stack, player, sealable, target, seal);
        slot.set(sealResult);
        onSealApplied(stack, player, sealable, target, seal);

        return true;
    }

    // -- Seal

    public Seal createSeal(ItemStack stack, Player player) {
        return Seal.create(player.level().registryAccess())
              .material(getMaterialOrDefault(stack, player.level().registryAccess()))
              .impression(getDieOrDefault(stack, player.level().registryAccess(), player))
              .owner(player)
              .build();
    }

    protected ItemStack applySealToItem(ItemStack stack, Player player, SealableItem sealable, ItemStack target, Seal seal) {
        return sealable.seal(player.level(), target, seal);
    }

    protected void onSealApplied(ItemStack stack, Player player, SealableItem sealable, ItemStack target, Seal seal) {
        player.playSound(ModSoundEvents.SEAL_STAMP_APPLY.get(), 0.75f, player.getRandom().nextFloat() * 0.4f + 0.80f);
        player.awardStat(ModStats.SEALS_APPLIED.get());
    }

    // --

    public static class Client {
        public static boolean isInInventory(ItemStack stack) {
            Player player = Minecraft.getInstance().player;
            return player != null && player.containerMenu.slots.stream().anyMatch(slot -> slot.getItem() == stack);
        }
    }
}

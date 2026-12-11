package io.github.mortuusars.envelope.world.item.component;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import io.github.mortuusars.envelope.Envelope;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class PackageContents implements TooltipComponent {
    public static final int SLOTS = 6;

    public static final Codec<PackageContents> CODEC = CompoundTag.CODEC.xmap(PackageContents::load, PackageContents::save);

    public static final PackageContents EMPTY = new PackageContents(Collections.emptyList());

    private final NonNullList<ItemStack> items;

    public PackageContents(List<ItemStack> items) {
        this.items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        for (int i = 0; i < Math.min(items.size(), SLOTS); i++) {
            this.items.set(i, items.get(i).copy());
        }
    }

    public PackageContents(Container container) {
        this.items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        for (int i = 0; i < Math.min(container.getContainerSize(), SLOTS); i++) {
            this.items.set(i, container.getItem(i).copy());
        }
    }

    private static PackageContents load(CompoundTag tag) {
        NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items);
        return new PackageContents(items);
    }

    private CompoundTag save() {
        return ContainerHelper.saveAllItems(new CompoundTag(), items);
    }

    public static PackageContents of(ItemStack stack) {
        return ItemData.PACKAGE_CONTENTS.getOrDefault(stack, EMPTY);
    }

    // --

    public boolean isEmpty() {
        return this == EMPTY || getItems().isEmpty() || getItems().stream().allMatch(ItemStack::isEmpty);
    }

    public int size() {
        return items.size();
    }

    /**
     * Items should not be modified. Use {@link PackageContents#copyItems()} if modification is needed.
     */
    public List<ItemStack> getItems() {
        return items;
    }

    /**
     * Items without trailing empty stacks.
     * <br>
     * Items should not be modified. Use {@link PackageContents#copyItems()} if modification is needed.
     */
    public List<ItemStack> getItemsTrimmed() {
        List<ItemStack> list = new ArrayList<>(items);
        for (int i = list.size() - 1; i >= 0; i--) {
            if (!list.get(i).isEmpty()) {
                break;
            }
            list.remove(i);
        }
        return list;
    }

    /**
     * Item should not be modified. Copy the stack if modification is needed.
     */
    public @NotNull ItemStack getItem(int index) {
        return index < size() ? items.get(index) : ItemStack.EMPTY;
    }

    /**
     * Returned item can be modified safely.
     */
    public @NotNull ItemStack copyItem(int index) {
        return getItem(index).copy();
    }

    /**
     * Returned items can be modified safely.
     */
    public List<ItemStack> copyItems() {
        return Lists.transform(this.items, ItemStack::copy);
    }

    // --

    @SuppressWarnings("deprecation")
    public boolean equals(Object another) {
        return this == another ||
              (another instanceof PackageContents packageContents
                    && java.util.stream.IntStream.range(0, SLOTS)
                          .allMatch(i -> ItemStack.matches(items.get(i), packageContents.items.get(i))));
    }

    @SuppressWarnings("deprecation")
    public int hashCode() {
        return items.stream().mapToInt(stack -> Objects.hash(stack.getItem(), stack.getCount(), stack.getTag()))
                .reduce(1, (hash, item) -> 31 * hash + item);
    }

    public String toString() {
        return "PackageContents" + this.items;
    }

    // --

    public static boolean canHold(ItemStack stack) {
        return stack.getItem().canFitInsideContainerItems() && !stack.is(Envelope.Tags.Items.CANNOT_BE_PACKAGED);
    }
}

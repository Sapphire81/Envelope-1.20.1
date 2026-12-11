package io.github.mortuusars.envelope.world.item.crafting.mail;

import io.github.mortuusars.envelope.world.item.component.PackageContents;
import io.github.mortuusars.envelope.world.mail.MailService;
import io.github.mortuusars.envelope.world.mail.address.Address;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class MailRecipeInput extends SimpleContainer {
    private final MailService service;
    private final Address sender;
        private StackedContents stackedContents;
    private int ingredientCount;

    public MailRecipeInput(MailService service, Address sender, List<ItemStack> items) {
        super(items.stream().map(ItemStack::copy).toArray(ItemStack[]::new));
        this.service = service;
        this.sender = sender;
        updateIngredients();
    }

    public MailRecipeInput(MailService service, Address sender, PackageContents contents) {
        this(service, sender, contents.copyItems());
    }

    private void updateIngredients() {
        stackedContents = new StackedContents();
        int i = 0;
        for (ItemStack itemStack : items()) {
            if (!itemStack.isEmpty()) {
                i++;
                this.stackedContents.accountStack(itemStack, 1);
            }
        }
        this.ingredientCount = i;
    }

    // --

    public MailService service() {
        return service;
    }

    public ServerLevel level() {
        return service.getLevel();
    }

    public Address sender() {
        return sender;
    }

    public List<ItemStack> items() {
        return java.util.stream.IntStream.range(0, getContainerSize()).mapToObj(this::getItem).toList();
    }

    public void setItem(int index, ItemStack item) {
        super.setItem(index, item);
        updateIngredients();
    }

    public int size() {
        return getContainerSize();
    }

    public StackedContents stackedContents() {
        return stackedContents;
    }

    public int ingredientCount() {
        return ingredientCount;
    }

    public PackageContents toPackageContents() {
        return new PackageContents(items());
    }

    // --

    @Override
    public String toString() {
        return "MailingInput{" +
              "sender=" + sender +
              ", items=" + items() +
              '}';
    }

    @SuppressWarnings("deprecation")
    public boolean equals(Object object) {
        if (object == this) {
            return true;
        }

        return object instanceof MailRecipeInput input
              && sender.equals(input.sender)
              && ingredientCount == input.ingredientCount
              && size() == input.size()
              && java.util.stream.IntStream.range(0, size()).allMatch(slot -> ItemStack.matches(getItem(slot), input.getItem(slot)));
    }

    @SuppressWarnings("deprecation")
    public int hashCode() {
        return sender.hashCode() + items().stream().mapToInt(stack -> java.util.Objects.hash(stack.getItem(), stack.getCount(), stack.getTag())).sum();
    }
}

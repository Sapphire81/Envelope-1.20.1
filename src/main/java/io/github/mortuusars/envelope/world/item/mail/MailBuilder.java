package io.github.mortuusars.envelope.world.item.mail;

import com.google.common.base.Preconditions;
import io.github.mortuusars.envelope.world.item.SealedItem;
import io.github.mortuusars.envelope.world.item.component.ItemData;
import io.github.mortuusars.envelope.world.item.component.LetterContent;
import io.github.mortuusars.envelope.world.item.component.ServiceLetterMeaning;
import io.github.mortuusars.envelope.world.item.component.mail.log.DeliveryLog;
import io.github.mortuusars.envelope.world.item.component.mail.log.DeliveryRecord;
import io.github.mortuusars.envelope.world.item.component.seal.Seal;
import io.github.mortuusars.envelope.world.mail.address.Address;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.UnaryOperator;

public class MailBuilder<T extends MailBuilder<T>> {
    private final @NotNull ItemStack item;

    public MailBuilder(@NotNull ItemStack item) {
        Preconditions.checkNotNull(item);
        this.item = item;
    }

    public MailBuilder(@NotNull Item item) {
        Preconditions.checkNotNull(item);
        this.item = new ItemStack(item);
    }

    @SuppressWarnings("unchecked")
    T self() {
        return (T) this;
    }

    public T sender(Address sender) {
        Mail.setSender(item, sender);
        return self();
    }

    public T recipient(Address recipient) {
        Mail.setRecipient(item, recipient);
        return self();
    }

    public T setLog(DeliveryLog log) {
        Mail.setLog(item, log);
        return self();
    }

    public T writeToLog(DeliveryRecord record) {
        Mail.writeToLog(item, record);
        return self();
    }

    public T apply(Consumer<MailBuilder<?>> consumer) {
        consumer.accept(this);
        return self();
    }

    // --

    public <V> T set(ItemData.Key<V> type, @Nullable V value) {
        type.set(item, value);
        return self();
    }

    public <V> T update(ItemData.Key<V> type, V defaultValue, @NotNull UnaryOperator<V> updater) {
        type.set(item, updater.apply(type.getOrDefault(item, defaultValue)));
        return self();
    }

    // Base

    public T name(Component component) {
        if (component == null) item.resetHoverName();
        else item.setHoverName(component);
        return self();
    }

    public T addressTag(Address address) {
        set(ItemData.MAIL_ADDRESS_TAG, address);
        return self();
    }

    // Letter

    public T letterContent(LetterContent content) {
        set(ItemData.LETTER_CONTENT, content);
        return self();
    }

    public T letterContent(Component component) {
        return letterContent(new LetterContent(component));
    }

    public T serviceLetterMeaning(ServiceLetterMeaning meaning) {
        set(ItemData.SERVICE_LETTER_MEANING, meaning);
        return self();
    }

    // Sealable

    public T seal(Seal seal) {
        Preconditions.checkState(item.getItem() instanceof SealedItem, "Seal is only applicable to SealedItem's");
        set(ItemData.SEAL, seal);
        return self();
    }

    // --

    public @NotNull ItemStack itemStack() {
        return item;
    }
}

package io.github.mortuusars.envelope.world.item.component.mail.log;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.github.mortuusars.envelope.util.Colors;
import io.github.mortuusars.envelope.util.GameTimeText;
import io.github.mortuusars.envelope.world.item.component.mail.log.record.ArrivedRecord;
import io.github.mortuusars.envelope.world.item.component.mail.log.record.MessageRecord;
import io.github.mortuusars.envelope.world.item.component.mail.log.record.ReturnedRecord;
import io.github.mortuusars.envelope.world.item.component.mail.log.record.SentRecord;
import io.github.mortuusars.envelope.world.mail.address.Address;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;
import java.util.function.IntFunction;

public interface DeliveryRecord {
    Codec<DeliveryRecord> CODEC = DeliveryRecord.Type.CODEC.dispatch(DeliveryRecord::getType, type -> type.getCodec().codec());

    DeliveryRecord.Type getType();

    MutableComponent getDisplayComponent();

    default Optional<Component> getElapsedTime(long timestamp) {
        if (timestamp <= 0) return Optional.empty();
        return getCurrentGameTime().map(time -> GameTimeText.format(time - timestamp, true)
              .withStyle(ChatFormatting.DARK_GRAY));
    }

    // --

    static DeliveryRecord sentFrom(Address address, long timestamp) {
        return new SentRecord(Objects.requireNonNull(address), timestamp);
    }

    /**
     * Uses current server time as timestamp.
     */
    static DeliveryRecord sentFrom(Address address) {
        return new SentRecord(Objects.requireNonNull(address), getCurrentGameTime().orElse(-1L));
    }

    static DeliveryRecord arrivedTo(Address address, long timestamp) {
        return new ArrivedRecord(Objects.requireNonNull(address), timestamp);
    }

    /**
     * Uses current server time as timestamp.
     */
    static DeliveryRecord arrivedTo(Address address) {
        return new ArrivedRecord(Objects.requireNonNull(address), getCurrentGameTime().orElse(-1L));
    }

    static DeliveryRecord returned(Component message) {
        return new ReturnedRecord(Objects.requireNonNull(message));
    }

    static DeliveryRecord message(Component message) {
        return new MessageRecord(Objects.requireNonNull(message));
    }

    // --

    static Optional<Long> getCurrentGameTime() {
        @Nullable MinecraftServer server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
        if (server == null) return Optional.empty();
        return Optional.of(server.overworld().getGameTime());
    }

    // --

    enum Type implements StringRepresentable {
        SENT("sent", SentRecord.CODEC),
        ARRIVED("arrived", ArrivedRecord.CODEC),
        RETURNED("returned", ReturnedRecord.CODEC),
        MESSAGE("message", MessageRecord.CODEC);

        public static final Codec<DeliveryRecord.Type> CODEC = StringRepresentable.fromEnum(DeliveryRecord.Type::values);
        public static final IntFunction<DeliveryRecord.Type> BY_ID = ByIdMap.continuous(DeliveryRecord.Type::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);

        private final String name;
        private final MapCodec<? extends DeliveryRecord> codec;

        Type(String name, MapCodec<? extends DeliveryRecord> codec) {
            this.name = name;
            this.codec = codec;
        }

        @Override
        public @NotNull String getSerializedName() {
            return name;
        }

        public MapCodec<? extends DeliveryRecord> getCodec() {
            return codec;
        }

    }

    interface Message {
        Component RECIPIENT_NOT_FOUND = Component.translatable("gui.envelope.delivery_log.message.recipient_not_found").withStyle(style -> style.withColor(Colors.TOOLTIP_RED));
        Component RECIPIENT_IS_UNKNOWN = Component.translatable("gui.envelope.delivery_log.message.recipient_unknown").withStyle(style -> style.withColor(Colors.TOOLTIP_RED));
        Component RECIPIENT_INBOX_IS_FULL = Component.translatable("gui.envelope.delivery_log.message.recipient_inbox_is_full").withStyle(style -> style.withColor(Colors.TOOLTIP_RED));
        Component UNABLE_TO_REACH = Component.translatable("gui.envelope.delivery_log.message.unable_to_reach").withStyle(style -> style.withColor(Colors.TOOLTIP_RED));
        Component REJECTED = Component.translatable("gui.envelope.delivery_log.message.rejected").withStyle(style -> style.withColor(Colors.TOOLTIP_RED));
        Component UNAVAILABLE = Component.translatable("gui.envelope.delivery_log.message.unavailable").withStyle(style -> style.withColor(Colors.TOOLTIP_RED));

        Component PAYBACK_FULFILLED = Component.translatable("gui.envelope.delivery_log.message.payback_fulfilled").withStyle(style -> style.withColor(Colors.TOOLTIP_GREEN));
        Component PAYBACK_SUBJECT_NOT_FOUND = Component.translatable("gui.envelope.delivery_log.message.payback.subject_not_found").withStyle(style -> style.withColor(Colors.TOOLTIP_RED));
        Component PAYBACK_IS_NOT_VALID = Component.translatable("gui.envelope.delivery_log.message.payback.is_not_valid").withStyle(style -> style.withColor(Colors.TOOLTIP_RED));
        Component PAYBACK_EXPIRED = Component.translatable("gui.envelope.delivery_log.message.payback.expired").withStyle(style -> style.withColor(Colors.TOOLTIP_RED));
        Component PAYBACK_CANCELED = Component.translatable("gui.envelope.delivery_log.message.payback.canceled").withStyle(style -> style.withColor(Colors.TOOLTIP_RED));

        Component CRAFTING_UNPROCESSED_ITEMS = Component.translatable("gui.envelope.delivery_log.message.crafting.unprocessed_items").withStyle(style -> style.withColor(Colors.TOOLTIP_RED));
        Component CRAFTING_UNABLE_TO_PROCESS = Component.translatable("gui.envelope.delivery_log.message.crafting.unable_to_process").withStyle(style -> style.withColor(Colors.TOOLTIP_RED));
    }
}

package io.github.mortuusars.envelope.world.item.component.mail.log.record;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mortuusars.envelope.world.item.component.mail.log.DeliveryRecord;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.ExtraCodecs;

public record MessageRecord(Component message) implements DeliveryRecord {
    public static final MapCodec<MessageRecord> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
          ExtraCodecs.COMPONENT.fieldOf("message").forGetter(MessageRecord::message)
    ).apply(i, MessageRecord::new));

    @Override
    public Type getType() {
        return Type.MESSAGE;
    }

    @Override
    public MutableComponent getDisplayComponent() {
        return Component.translatable("gui.envelope.delivery_log.record.message", message);
    }
}

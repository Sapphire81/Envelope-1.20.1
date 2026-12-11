package io.github.mortuusars.envelope.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;

public record LetterAndQuillContent(String text) {
    public static final int MAX_LENGTH = 4096;

    public static final Codec<LetterAndQuillContent> CODEC = RecordCodecBuilder.create(i -> i.group(
          net.minecraft.util.ExtraCodecs.sizeLimitedString(0, MAX_LENGTH).optionalFieldOf("text", "").forGetter(LetterAndQuillContent::text)
    ).apply(i, LetterAndQuillContent::new));

    public static final LetterAndQuillContent EMPTY = new LetterAndQuillContent("");

    public boolean isEmpty() {
        return this.equals(EMPTY);
    }

    public LetterContent toWritten() {
        return new LetterContent(Component.literal(text));
    }
}

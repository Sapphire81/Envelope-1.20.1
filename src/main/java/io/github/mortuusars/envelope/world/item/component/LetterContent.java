package io.github.mortuusars.envelope.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ExtraCodecs;

public record LetterContent(Component text) {
    public static final Codec<LetterContent> CODEC = RecordCodecBuilder.create(i -> i.group(
          ExtraCodecs.COMPONENT.optionalFieldOf("text", CommonComponents.EMPTY).forGetter(LetterContent::text)
    ).apply(i, LetterContent::new));

    public static final LetterContent EMPTY = new LetterContent(CommonComponents.EMPTY);

    public boolean isEmpty() {
        return this.equals(EMPTY) || text().getString().isEmpty();
    }
}

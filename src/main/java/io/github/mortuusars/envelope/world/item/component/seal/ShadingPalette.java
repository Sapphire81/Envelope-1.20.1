package io.github.mortuusars.envelope.world.item.component.seal;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record ShadingPalette(int base, int highlight, int shadow, int side) {

    static final Codec<Integer> COLOR_CODEC = Codec.either(Codec.INT, Codec.STRING)
            .xmap(value -> value.map(i -> i, hex -> (int) Long.parseUnsignedLong(hex.replaceFirst("^#|^0x", ""), 16)),
                    com.mojang.datafixers.util.Either::left);

    public static final Codec<ShadingPalette> CODEC = RecordCodecBuilder.create(i -> i.group(
          COLOR_CODEC.fieldOf("base").forGetter(ShadingPalette::base),
          COLOR_CODEC.fieldOf("highlight").forGetter(ShadingPalette::highlight),
          COLOR_CODEC.fieldOf("shadow").forGetter(ShadingPalette::shadow),
          COLOR_CODEC.fieldOf("side").forGetter(ShadingPalette::side)
    ).apply(i, ShadingPalette::new));

    public static final ShadingPalette IRON_DIE = new ShadingPalette(0xFFA0A3A9, 0xFFE5E6E8, 0xFF6C717B, 0xFFC4C5C8);
}

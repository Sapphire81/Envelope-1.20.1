package io.github.mortuusars.envelope.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

public record PackageLoot(ResourceLocation table, long seed) {
    public static final Codec<PackageLoot> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("loot_table").forGetter(PackageLoot::table),
            Codec.LONG.optionalFieldOf("seed", 0L).forGetter(PackageLoot::seed)
    ).apply(instance, PackageLoot::new));
}

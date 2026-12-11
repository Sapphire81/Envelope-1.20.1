package io.github.mortuusars.envelope.world.item.component;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

import java.util.Optional;

public record EitherHolder<T>(Either<ResourceKey<T>, T> value) {
    public EitherHolder(ResourceKey<T> key) {
        this(Either.left(key));
    }

    public EitherHolder(Holder<T> holder) {
        this(holder.unwrap());
    }

    public ResourceKey<T> key() {
        return value.left().orElse(null);
    }

    public Optional<Holder<T>> unwrap(HolderLookup.Provider registries) {
        return value.map(key -> registries.lookup(ResourceKey.<T>createRegistryKey(key.registry())).flatMap(registry -> registry.get(key))
                .<Holder<T>>map(holder -> holder), direct -> Optional.of(Holder.direct(direct)));
    }

    public static <T> Codec<EitherHolder<T>> codec(ResourceKey<? extends Registry<T>> registry, Codec<T> direct) {
        return Codec.either(ResourceKey.codec(registry), direct).xmap(EitherHolder::new, EitherHolder::value);
    }
}

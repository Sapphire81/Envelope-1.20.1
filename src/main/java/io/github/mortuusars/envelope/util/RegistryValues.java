package io.github.mortuusars.envelope.util;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;

import java.util.Optional;

public final class RegistryValues {
    private RegistryValues() {
    }

    public static <T> Optional<Holder<T>> get(ResourceKey<T> key, HolderLookup.Provider registries) {
        return registries.lookup(ResourceKey.<T>createRegistryKey(key.registry())).flatMap(registry -> registry.get(key)).map(holder -> holder);
    }

    public static <T> Holder<T> getOrThrow(ResourceKey<T> key, HolderLookup.Provider registries) {
        return get(key, registries).orElseThrow(() -> new IllegalStateException("Missing registry value " + key.location()));
    }
}

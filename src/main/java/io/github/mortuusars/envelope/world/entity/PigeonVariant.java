package io.github.mortuusars.envelope.world.entity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mortuusars.envelope.Config;
import io.github.mortuusars.envelope.Envelope;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.level.biome.Biome;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

public record PigeonVariant(ResourceLocation texture, HolderSet<Biome> biomes, SpawningWeights weights, boolean inheritable) {
    public static final ResourceKey<PigeonVariant> GRAY =
          ResourceKey.create(Envelope.Registries.PIGEON_VARIANT, Envelope.resource("gray"));
    public static final ResourceKey<PigeonVariant> BROWN =
          ResourceKey.create(Envelope.Registries.PIGEON_VARIANT, Envelope.resource("brown"));
    public static final ResourceKey<PigeonVariant> WHITE =
          ResourceKey.create(Envelope.Registries.PIGEON_VARIANT, Envelope.resource("white"));
    public static final ResourceKey<PigeonVariant> PASSENGER =
          ResourceKey.create(Envelope.Registries.PIGEON_VARIANT, Envelope.resource("passenger"));
    public static final ResourceKey<PigeonVariant> CHARRED =
          ResourceKey.create(Envelope.Registries.PIGEON_VARIANT, Envelope.resource("charred"));
    public static final ResourceKey<PigeonVariant> ARCHIMEDES =
          ResourceKey.create(Envelope.Registries.PIGEON_VARIANT, Envelope.resource("archimedes"));
    public static final ResourceKey<PigeonVariant> GHOST =
          ResourceKey.create(Envelope.Registries.PIGEON_VARIANT, Envelope.resource("ghost"));
    public static final ResourceKey<PigeonVariant> DEFAULT = GRAY;

    // --

    public static final Codec<PigeonVariant> DIRECT_CODEC = RecordCodecBuilder.create(i -> i.group(
          ResourceLocation.CODEC.fieldOf("texture").forGetter(PigeonVariant::texture),
          RegistryCodecs.homogeneousList(Registries.BIOME).optionalFieldOf("spawn_biomes", HolderSet.direct()).forGetter(PigeonVariant::biomes),
          SpawningWeights.CODEC.optionalFieldOf("spawn_weights", SpawningWeights.DEFAULT).forGetter(PigeonVariant::weights),
          Codec.BOOL.optionalFieldOf("inheritable", true).forGetter(PigeonVariant::inheritable)
    ).apply(i, PigeonVariant::new));

    // Login only has built-in registries available. Clients need the texture, while spawning and breeding run on the server.
    public static final Codec<PigeonVariant> NETWORK_CODEC = ResourceLocation.CODEC.fieldOf("texture")
          .xmap(texture -> new PigeonVariant(texture, HolderSet.direct(), SpawningWeights.DEFAULT, true),
                PigeonVariant::texture)
          .codec();

    public static final Codec<Holder<PigeonVariant>> CODEC =
          RegistryFileCodec.create(Envelope.Registries.PIGEON_VARIANT, DIRECT_CODEC);

    // --

    public static Optional<Holder.Reference<PigeonVariant>> get(RegistryAccess registries, ResourceKey<PigeonVariant> key) {
        return registries.registry(Envelope.Registries.PIGEON_VARIANT).flatMap(registry -> registry.getHolder(key));
    }

    public static Holder<PigeonVariant> getOrThrow(RegistryAccess registries, ResourceKey<PigeonVariant> key) {
        return withFallback(registries, get(registries, key).map(holder -> holder));
    }

    public static Holder<PigeonVariant> getRandomSpawnVariant(RegistryAccess registries, RandomSource random, Holder<Biome> biome) {
        return getRandomVariant(registries, random,
              variant -> variant.biomes().contains(biome),
              variant -> variant.weights().biome())
              .orElseGet(() -> getRandomCommonVariant(registries, random));
    }

    public static Holder<PigeonVariant> getRandomCommonVariant(RegistryAccess registries, RandomSource random) {
        return withFallback(registries,
              getRandomVariant(registries, random, variant -> variant.weights().common()));
    }

    public static Holder<PigeonVariant> getRandomServiceVariant(RegistryAccess registries, RandomSource random) {
        if (Config.Server.PIGEON_GHOST_HALLOWEEN.get() && io.github.mortuusars.envelope.util.Seasons.isHalloween() && random.nextBoolean()) {
            Optional<Holder.Reference<PigeonVariant>> ghost = get(registries, GHOST);
            if (ghost.isPresent()) {
                return ghost.get();
            }
        }

        return withFallback(registries,
              getRandomVariant(registries, random, variant -> variant.weights().service()));
    }

    public static Optional<Holder<PigeonVariant>> getRandomVariant(RegistryAccess registries, RandomSource random, Function<PigeonVariant, Integer> weightGetter) {
        return getRandomVariant(registries, random, variant -> true, weightGetter);
    }

    public static Optional<Holder<PigeonVariant>> getRandomVariant(RegistryAccess registries, RandomSource random, Predicate<PigeonVariant> filter, Function<PigeonVariant, Integer> weightGetter) {
        var variants = registries.registry(Envelope.Registries.PIGEON_VARIANT).stream().flatMap(Registry::holders)
              .filter(holder -> filter.test(holder.value()))
              .map(variant -> WeightedEntry.wrap(variant, weightGetter.apply(variant.value())))
              .toList();
        return WeightedRandomList.create(variants)
              .getRandom(random)
              .map(entry -> entry.getData());
    }

    public static Holder<PigeonVariant> withFallback(RegistryAccess registries, Optional<Holder<PigeonVariant>> variant) {
        return variant
              .or(() -> get(registries, DEFAULT).map(holder -> holder))
              .or(() -> registries.registry(Envelope.Registries.PIGEON_VARIANT).stream()
                      .flatMap(Registry::holders).<Holder<PigeonVariant>>map(holder -> holder).findFirst())
              .orElseGet(() -> Holder.direct(new PigeonVariant(Envelope.resource("textures/entity/pigeon/pigeon_gray.png"),
                      HolderSet.direct(), SpawningWeights.DEFAULT, true)));
    }

    public static String fromLegacyId(int variant) {
        var key = switch (variant) {
            case 1 -> BROWN;
            case 2 -> WHITE;
            case 3 -> PASSENGER;
            default -> DEFAULT;
        };
        return key.location().toString();
    }

    public record SpawningWeights(int biome, int service, int common) {
        public static final Codec<SpawningWeights> CODEC = RecordCodecBuilder.create(i -> i.group(
              ExtraCodecs.POSITIVE_INT.optionalFieldOf("biome", 1).forGetter(SpawningWeights::biome),
              ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("service", 0).forGetter(SpawningWeights::service),
              ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("common", 0).forGetter(SpawningWeights::common)
        ).apply(i, SpawningWeights::new));

        public static final SpawningWeights DEFAULT = new SpawningWeights(1, 0, 0);

        public SpawningWeights(int service, int common) {
            this(1, service, common);
        }
    }

    // --

    public static void bootstrap(BootstapContext<PigeonVariant> context) {
        register(context, GRAY, "gray", HolderSet.direct(), new SpawningWeights(12, 10), true);
        register(context, BROWN, "brown", HolderSet.direct(), new SpawningWeights(6, 5), true);
        register(context, WHITE, "white", HolderSet.direct(), new SpawningWeights(2, 1), true);
        register(context, PASSENGER, "passenger", Envelope.Tags.Biomes.SPAWNS_PASSENGER_PIGEONS, new SpawningWeights(1, 0), true);
        register(context, CHARRED, "charred", HolderSet.direct(), new SpawningWeights(0, 0), false);
        register(context, ARCHIMEDES, "archimedes", HolderSet.direct(), new SpawningWeights(0, 0), false);
        register(context, GHOST, "ghost", HolderSet.direct(), new SpawningWeights(0, 0), false);
    }

    static void register(BootstapContext<PigeonVariant> context, ResourceKey<PigeonVariant> key,
                         String name, ResourceKey<Biome> spawnBiome, SpawningWeights weights, boolean inheritable) {
        register(context, key, name,
              HolderSet.direct(context.lookup(Registries.BIOME).getOrThrow(spawnBiome)), weights, inheritable);
    }

    static void register(BootstapContext<PigeonVariant> context, ResourceKey<PigeonVariant> key,
                         String name, TagKey<Biome> spawnBiomes, SpawningWeights weights, boolean inheritable) {
        register(context, key, name,
              context.lookup(Registries.BIOME).getOrThrow(spawnBiomes), weights, inheritable);
    }

    static void register(BootstapContext<PigeonVariant> context, ResourceKey<PigeonVariant> key,
                         String name, HolderSet<Biome> spawnBiomes, SpawningWeights weights, boolean inheritable) {
        context.register(key, new PigeonVariant(Envelope.resource("textures/entity/pigeon/pigeon_" + name + ".png"),
              spawnBiomes, weights, inheritable));
    }
}

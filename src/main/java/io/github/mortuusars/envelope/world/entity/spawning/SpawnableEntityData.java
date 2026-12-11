package io.github.mortuusars.envelope.world.entity.spawning;

import com.google.common.base.Preconditions;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public record SpawnableEntityData(CompoundTag data) {
    public static final Codec<SpawnableEntityData> CODEC = CompoundTag.CODEC.comapFlatMap(tag ->
            hasValidId(tag) ? DataResult.success(new SpawnableEntityData(tag))
                    : DataResult.error(() -> "Spawnable entity data requires a valid id: " + tag),
            SpawnableEntityData::data);

    private static final Logger LOGGER = LogUtils.getLogger();

    public SpawnableEntityData {
        Preconditions.checkArgument(hasValidId(data), "Spawnable entity data requires a valid id: %s", data);
        data = data.copy();
    }

    private static boolean hasValidId(CompoundTag tag) {
        return tag.contains("id", Tag.TAG_STRING) && !tag.getString("id").isEmpty()
                && ResourceLocation.tryParse(tag.getString("id")) != null;
    }

    @Override
    public CompoundTag data() {
        return data.copy();
    }

    public static SpawnableEntityData of(Entity entity, List<String> ignoredTags) {
        Preconditions.checkArgument(!entity.isRemoved(),
              "Cannot create SpawnableEntityData: entity '" + entity + "' is removed.");
        Preconditions.checkArgument(!entity.isPassenger(),
              "Cannot create SpawnableEntityData: entity '" + entity + "' is passenger.");
        Preconditions.checkArgument(entity.getType().canSerialize(),
              "Cannot create SpawnableEntityData: entity '" + entity + "' type is not serializable.");

        CompoundTag tag = new CompoundTag();

        if (!entity.save(tag)) {
            LOGGER.error("Failed to save entity '{}' to a tag. Entity is passenger, " +
                  "about to be removed or entity type is not serializable.", entity);
        }

        ignoredTags.forEach(tag::remove);
        return new SpawnableEntityData(tag);
    }

    // --

    @SuppressWarnings("deprecation")
    public @Nullable Entity createEntity(ServerLevel level) {
        @Nullable Entity entity = EntityType.loadEntityRecursive(data(), level, Function.identity());
        if (entity == null) {
            LOGGER.error("Failed to create spawnable entity. Tag: {}", data);
        }
        return entity;
    }

    @SuppressWarnings("deprecation")
    public Optional<EntityType<?>> getEntityType() {
        return EntityType.by(data);
    }
}

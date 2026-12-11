package io.github.mortuusars.envelope.world.block;

import com.mojang.logging.LogUtils;
import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.init.ModBlockEntityTypes;
import io.github.mortuusars.envelope.init.ModItems;
import io.github.mortuusars.envelope.world.item.component.PackageLoot;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public class LetterBlockEntity extends BlockEntity implements Nameable {
    private static final Logger LOGGER = LogUtils.getLogger();

    protected @Nullable PackageLoot loot = null;
    protected @NotNull ItemStack letter = ItemStack.EMPTY;

    public LetterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public LetterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.LETTER.get(), pos, state);
    }

    public ItemStack getLetter(@Nullable Player player) {
        unpackLootTableIfPresent(player);
        return !letter.isEmpty() ? letter : new ItemStack(ModItems.LETTER.get());
    }

    public void setLetter(ItemStack letter) {
        this.letter = letter;
        this.loot = null;
        setChanged();
    }

    protected void unpackLootTableIfPresent(@Nullable Player player) {
        if (loot != null && level instanceof ServerLevel serverLevel) {
            if (!letter.isEmpty()) {
                Envelope.LOGGER.warn("Unpacking loot-table of the Letter block, that already has letter defined. " +
                      "Existing letter will be overriden.");
            }

            LootParams.Builder params = new LootParams.Builder(serverLevel)
                  .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(getBlockPos()));

            if (player != null) {
                params.withLuck(player.getLuck()).withParameter(LootContextParams.THIS_ENTITY, player);
            }

            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.GENERATE_LOOT.trigger(serverPlayer, loot.table());
            }

            ItemStack rolled = serverLevel.getServer().getLootData().getLootTable(loot.table())
                  .getRandomItems(params.create(LootContextParamSets.CHEST), loot.seed())
                  .stream()
                  .findFirst()
                  .orElse(ItemStack.EMPTY);
            setLetter(rolled);
        }
    }

    // --

    @Override
    public @NotNull Component getName() {
        return letter.getHoverName();
    }

    @Override
    public boolean hasCustomName() {
        return Nameable.super.hasCustomName() || letter.hasCustomHoverName();
    }

    @Override
    public @Nullable Component getCustomName() {
        return (letter.hasCustomHoverName() ? letter.getHoverName() : null);
    }

    // -- Sync

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    // -- Save/Load

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (loot != null) {
            PackageLoot.CODEC.encodeStart(NbtOps.INSTANCE, loot)
                  .resultOrPartial(LOGGER::error)
                  .ifPresent(lootTag -> tag.put("Loot", lootTag));
        }
        if (!letter.isEmpty()) {
            tag.put("Letter", letter.save(new CompoundTag()));
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        loot = tag.contains("Loot", CompoundTag.TAG_COMPOUND)
                ? PackageLoot.CODEC.parse(NbtOps.INSTANCE, tag.getCompound("Loot"))
                  .resultOrPartial(LOGGER::error)
                  .orElse(null)
                : null;
        letter = ItemStack.of(tag.getCompound("Letter"));
    }
}

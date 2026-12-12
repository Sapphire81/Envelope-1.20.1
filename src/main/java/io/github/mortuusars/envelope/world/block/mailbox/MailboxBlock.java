package io.github.mortuusars.envelope.world.block.mailbox;

import io.github.mortuusars.envelope.network.packet.clientbound.ClientboundOpenMailboxAddressTagScreenPacket;
import io.github.mortuusars.envelope.Config;
import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.init.ModBlockEntityTypes;
import io.github.mortuusars.envelope.init.ModEntityTypes;
import io.github.mortuusars.envelope.init.ModItems;
import io.github.mortuusars.envelope.init.ModSoundEvents;
import io.github.mortuusars.envelope.init.ModStats;
import io.github.mortuusars.envelope.world.Position;
import io.github.mortuusars.envelope.world.entity.CourierBat;
import io.github.mortuusars.envelope.world.entity.Pigeon;
import io.github.mortuusars.envelope.world.item.AddressTagItem;
import io.github.mortuusars.envelope.world.item.component.ItemData;
import io.github.mortuusars.envelope.world.item.component.mail.log.DeliveryRecord;
import io.github.mortuusars.envelope.world.item.mail.Mail;
import io.github.mortuusars.envelope.world.mail.MailService;
import io.github.mortuusars.envelope.world.mail.address.AllAddresses;
import io.github.mortuusars.envelope.world.mail.address.BlockAddressValidation;
import io.github.mortuusars.envelope.world.mail.address.type.BlockAddress;
import io.github.mortuusars.envelope.world.mail.address.type.PlayerAddress;
import io.github.mortuusars.envelope.world.mail.delivery.CourierOrigin;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class MailboxBlock extends BaseEntityBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty HANGING = BlockStateProperties.HANGING;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty HAS_MAIL = BooleanProperty.create("has_mail");

    public static final VoxelShape SHAPE_Z = Shapes.or(
          Block.box(3, 2, 3, 13, 11.5, 13),
          Block.box(6, 11.5, 3, 10, 12, 13),
          Block.box(2, 0, 2, 14, 2, 14));
    public static final VoxelShape SHAPE_X = Shapes.or(
          Block.box(3, 2, 3, 13, 11.5, 13),
          Block.box(3, 11.5, 6, 13, 12, 10),
          Block.box(2, 0, 2, 14, 2, 14));
    public static final VoxelShape SHAPE_HANGING_NORTH = Shapes.or(
          Block.box(2, 0, 7, 14, 2, 16),
          Block.box(3, 2, 8, 13, 11.5, 16),
          Block.box(6, 11.5, 8, 10, 12, 16));
    public static final VoxelShape SHAPE_HANGING_EAST = Shapes.or(
          Block.box(0, 0, 2, 9, 2, 14),
          Block.box(0, 2, 3, 8, 11.5, 13),
          Block.box(0, 11.5, 6, 8, 12, 10));
    public static final VoxelShape SHAPE_HANGING_SOUTH = Shapes.or(
          Block.box(2, 0, 0, 14, 2, 9),
          Block.box(3, 2, 0, 13, 11.5, 8),
          Block.box(6, 11.5, 0, 10, 12, 8));
    public static final VoxelShape SHAPE_HANGING_WEST = Shapes.or(
          Block.box(7, 0, 2, 16, 2, 14),
          Block.box(8, 2, 3, 16, 11.5, 13),
          Block.box(8, 11.5, 6, 16, 12, 10));

    public MailboxBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
              .setValue(FACING, Direction.NORTH)
              .setValue(HANGING, false)
              .setValue(OPEN, false)
              .setValue(HAS_MAIL, false));
    }

    @Override
    public @NotNull RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (state.hasProperty(HANGING) && state.getValue(HANGING)) {
            return switch (state.getValue(FACING)) {
                case SOUTH -> SHAPE_HANGING_SOUTH;
                case WEST -> SHAPE_HANGING_WEST;
                case EAST -> SHAPE_HANGING_EAST;
                default -> SHAPE_HANGING_NORTH;
            };
        }

        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? SHAPE_Z : SHAPE_X;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HANGING, OPEN, HAS_MAIL);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos attachPos = context.getClickedPos().relative(context.getClickedFace().getOpposite());
        boolean hanging = !context.replacingClickedOnBlock()
              && context.getClickedFace().getAxis().isHorizontal()
              && context.getLevel().getBlockState(attachPos).isFaceSturdy(context.getLevel(), attachPos, context.getClickedFace());

        return this.defaultBlockState()
              .setValue(FACING, hanging ? context.getClickedFace() : context.getHorizontalDirection().getOpposite())
              .setValue(HANGING, hanging);
    }

    @Override
    public @NotNull BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public @NotNull BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof MailboxBlockEntity blockEntity
              && !blockEntity.getAllMail().isEmpty()) {
            return 15;
        }
        return 0;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (placer != null && level.getBlockEntity(pos) instanceof MailboxBlockEntity blockEntity) {
            blockEntity.setOwner(placer.getUUID());
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.getBlock().equals(newState.getBlock()) && level instanceof ServerLevel serverLevel) {
            // Using MailboxBlockEntity#onBlockRemoved does not cover every case,
            // as block entity might not exist while the block is still placed.
            // This happens with CarryOn relocation for example, where block entity is removed first.
            // So we remove any registered mailbox at this position:
            if (MailService.operatesIn(serverLevel)) {
                MailService.of(serverLevel).getMailboxes().remove(pos);
            }

            if (level.getBlockEntity(pos) instanceof MailboxBlockEntity blockEntity) {
                blockEntity.onBlockRemoved(level, pos, state, newState);
            }
        }

        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public @NotNull InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        ItemStack stack = player.getItemInHand(hand);
        if (!MailService.operatesIn(level)) {
            player.displayClientMessage(Component.translatable("gui.envelope.mail_service.invalid_dimension")
                  .withStyle(ChatFormatting.RED), true);
            return InteractionResult.SUCCESS;
        }

        if (stack.getItem() instanceof AddressTagItem) {
            if (player instanceof ServerPlayer serverPlayer && level.getBlockEntity(pos) instanceof MailboxBlockEntity blockEntity) {
                AllAddresses knownAddresses = MailService.of(serverPlayer.serverLevel()).getKnownAddresses();
                new ClientboundOpenMailboxAddressTagScreenPacket(hand, knownAddresses, pos, blockEntity.getAddress()).sendToClient(serverPlayer);
            }
            return InteractionResult.SUCCESS;
        }

        if (player.isCreative()
              && stack.is(Envelope.Tags.Items.MAILABLE)
              && ItemData.MAIL_ADDRESS_TAG.get(stack) instanceof BlockAddress address
              && level.getBlockEntity(pos) instanceof MailboxBlockEntity blockEntity
              && blockEntity.getAddress().equals(address)) {
            if (!level.isClientSide()) {
                ItemStack mail = Mail.asDelivered(Mail.of(stack.copyWithCount(1))
                      .writeToLog(DeliveryRecord.sentFrom(new PlayerAddress(player)))
                      .writeToLog(DeliveryRecord.arrivedTo(address))
                      .sender(new PlayerAddress(player))
                      .itemStack());

                if (blockEntity.addMail(mail)) {
                    player.getItemInHand(hand).shrink(1);
                    blockEntity.onMailInserted(mail);
                }
            }
            return InteractionResult.SUCCESS;
        }

        if (player.isCreative()
              && stack.is(Items.DEBUG_STICK)
              && level.getBlockEntity(pos) instanceof MailboxBlockEntity blockEntity) {
            if (!level.isClientSide()) {
                if (blockEntity.getAllMail().size() > 64) {
                    blockEntity.clearMail();
                } else {
                    for (int i = 0; i < 12; i++) {
                        ItemStack mail = Mail.asDelivered(Mail.of(ModItems.LETTER)
                              .sender(new BlockAddress("Address " + i))
                              .recipient(blockEntity.getAddress())
                              .writeToLog(DeliveryRecord.sentFrom(new PlayerAddress(player)))
                              .writeToLog(DeliveryRecord.arrivedTo(blockEntity.getAddress()))
                              .name(Component.literal("Letter " + i))
                              .itemStack());

                        if (blockEntity.addMail(mail)) {
                            blockEntity.onMailInserted(mail);
                        }
                    }
                }
            }
            return InteractionResult.SUCCESS;
        }

        //TODO: refactor the hell out from this:

        if (stack.is(ModItems.PIGEON_SPAWN_EGG.get())) {
            if (level instanceof ServerLevel serverLevel) {
                if (level.isNight() || level.isRaining() || level.isThundering()) {
                    serverLevel.playSound(null, pos, ModSoundEvents.UI_ERROR.get(), SoundSource.BLOCKS, 1, 1);
                    player.displayClientMessage(Component.translatable("gui.envelope.mailbox.pigeon_wrong_time").withStyle(ChatFormatting.RED), true);
                    return InteractionResult.SUCCESS;
                }
                if (level.getBlockEntity(pos) instanceof MailboxBlockEntity blockEntity
                      && blockEntity.isAvailableForPickup()
                      && !blockEntity.getPigeonFoodItem().isEmpty()
                      && tryStartPigeonDelivery(serverLevel, pos, state, blockEntity, player)) {
                    if (!player.isCreative()) {
                        stack.shrink(1);
                    }
                } else {
                    serverLevel.playSound(null, pos, ModSoundEvents.UI_ERROR.get(), SoundSource.BLOCKS, 1, 1);
                }
            }

            return InteractionResult.SUCCESS;
        }

        //TODO: Don't consume food and mail in creative
        if (stack.is(Items.BAT_SPAWN_EGG)) {
            if (!(level instanceof ServerLevel serverLevel)) {
                return InteractionResult.SUCCESS;
            }

            if (!(level.getBlockEntity(pos) instanceof MailboxBlockEntity blockEntity)) {
                serverLevel.playSound(null, pos, ModSoundEvents.UI_ERROR.get(), SoundSource.BLOCKS, 1, 1);
                return InteractionResult.SUCCESS;
            }

            if (!blockEntity.isAvailableForPickup()) {
                serverLevel.playSound(null, pos, ModSoundEvents.UI_ERROR.get(), SoundSource.BLOCKS, 1, 1);
                player.displayClientMessage(Component.translatable("gui.envelope.mailbox.no_mail_or_food").withStyle(ChatFormatting.RED), true);
                return InteractionResult.SUCCESS;
            }

            if (blockEntity.getBatFoodItem().isEmpty()) {
                serverLevel.playSound(null, pos, ModSoundEvents.UI_ERROR.get(), SoundSource.BLOCKS, 1, 1);
                player.displayClientMessage(Component.translatable("gui.envelope.mailbox.bat_wrong_food").withStyle(ChatFormatting.RED), true);
                return InteractionResult.SUCCESS;
            }

            if (level.isDay() || level.isRaining() || level.isThundering()) {
                serverLevel.playSound(null, pos, ModSoundEvents.UI_ERROR.get(), SoundSource.BLOCKS, 1, 1);
                player.displayClientMessage(Component.translatable("gui.envelope.mailbox.bat_wrong_time").withStyle(ChatFormatting.RED), true);
                return InteractionResult.SUCCESS;
            }

            @Nullable CourierBat bat = ModEntityTypes.COURIER_BAT.get().spawn(serverLevel, pos.relative(state.getValue(FACING)), MobSpawnType.SPAWN_EGG);
            if (bat != null) {
                bat.setSpawnPos(Position.ascendTowards(level, pos, Optional.empty(),
                      Config.Server.DELIVERY_ASCEND_DISTANCE.get(), level.getRandom().nextInt()));
                bat.getMailboxHandler().setTargetPos(pos);
                if (!player.isCreative()) {
                    stack.shrink(1);
                }
            } else {
                serverLevel.playSound(null, pos, ModSoundEvents.UI_ERROR.get(), SoundSource.BLOCKS, 1, 1);
                player.displayClientMessage(Component.translatable("gui.envelope.mailbox.bat_spawn_failed").withStyle(ChatFormatting.RED), true);
            }

            return InteractionResult.SUCCESS;
        }

        return useMailbox(state, level, pos, player, hitResult);
    }

    private static boolean tryStartPigeonDelivery(ServerLevel level, BlockPos pos, BlockState state,
                                                  MailboxBlockEntity mailbox, Player player) {
        Pigeon pigeon = ModEntityTypes.PIGEON.get().spawn(level, pos.relative(state.getValue(FACING)), MobSpawnType.SPAWN_EGG);
        if (pigeon == null) return false;
        pigeon.setOrigin(player.isCreative() ? CourierOrigin.service() : CourierOrigin.regular(pos));
        if (mailbox.tryStartDelivery(pigeon)) return true;
        pigeon.discard();
        return false;
    }

    private @NotNull InteractionResult useMailbox(BlockState state, Level level, BlockPos pos,
                                                        Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof MailboxBlockEntity blockEntity)) {
            return InteractionResult.PASS;
        }

        if (!MailService.operatesIn(level)) {
            player.displayClientMessage(Component.translatable("gui.envelope.mail_service.invalid_dimension")
                  .withStyle(ChatFormatting.RED), true);
            return InteractionResult.SUCCESS;
        }

        blockEntity.openMenu(player);
        player.awardStat(ModStats.INTERACT_WITH_MAILBOX.get());

        return InteractionResult.SUCCESS;
    }

    // --

    public void changeAddress(Player player, BlockPos pos, InteractionHand hand, String addressId) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }

        ItemStack stack = player.getItemInHand(hand);

        if (!(stack.getItem() instanceof AddressTagItem)) {
            Envelope.LOGGER.error("Failed change address: item in hand is not AddressTagItem, but {}", stack);
            return;
        }

        if (!(level.getBlockEntity(pos) instanceof MailboxBlockEntity blockEntity)) {
            Envelope.LOGGER.error("Failed change address: block entity at pos is not a MailboxBlockEntity.");
            return;
        }

        BlockAddressValidation.forMailbox(MailService.of(level).getKnownAddresses(), player)
              .test(addressId)
              .ifPresentOrElse(
                    id -> {
                        applyAddress(player, blockEntity, new BlockAddress(id), stack);
                        player.swing(hand, true);

                        if (!player.isCreative()) {
                            stack.shrink(1);
                        }
                    },
                    error -> {
                        player.displayClientMessage(error.getTranslation(), true);
                        player.playSound(ModSoundEvents.UI_ERROR.get(), 0.75f, 1f);
                    });
    }

    public static void placeBlockWithAddress(Player player, InteractionHand hand, BlockPlaceContext context, String addressId) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }

        BlockPos pos = context.getClickedPos();
        ItemStack stack = player.getItemInHand(hand);

        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            player.playSound(ModSoundEvents.UI_ERROR.get(), 0.75f, 1f);
            Envelope.LOGGER.error("Failed to place mailbox: item in hand is not a BlockItem, but {}", stack);
            return;
        }

        BlockAddressValidation.forMailbox(MailService.of(level).getKnownAddresses(), player)
              .test(addressId)
              .ifPresentOrElse(
                    id -> {
                        if (!blockItem.place(context).consumesAction()) {
                            return;
                        }

                        if (!(level.getBlockEntity(pos) instanceof MailboxBlockEntity blockEntity)) {
                            player.playSound(ModSoundEvents.UI_ERROR.get(), 0.75f, 1f);
                            Envelope.LOGGER.error("Failed to place mailbox: be at pos [{}] is not MailboxBlockEntity", pos.toShortString());
                            return;
                        }

                        applyAddress(player, blockEntity, new BlockAddress(id), stack);
                        player.swing(hand, true);
                    },
                    error -> {
                        player.displayClientMessage(error.getTranslation(), true);
                        player.playSound(ModSoundEvents.UI_ERROR.get(), 0.75f, 1f);
                    });
    }

    private static void applyAddress(Player player, MailboxBlockEntity blockEntity, BlockAddress address, ItemStack stack) {
        blockEntity.setAddress(address);

        if (Config.Server.MAILBOX_ADDRESS_EXPERIENCE_LEVELS_COST.get() > 0) {
            player.level().playSound(player, blockEntity.getBlockPos(), ModSoundEvents.MAILBOX_CONNECT.get(), SoundSource.BLOCKS);
        }

        if (!player.isCreative()) {
            player.giveExperienceLevels(-Config.Server.MAILBOX_ADDRESS_EXPERIENCE_LEVELS_COST.get());
        }
    }

    // --

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MailboxBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return level.isClientSide
              ? null
              : createTickerHelper(blockEntityType, ModBlockEntityTypes.MAILBOX.get(),
              (lvl, blockPos, blockState, blockEntity) -> blockEntity.serverTick(((ServerLevel) lvl), blockPos, state));
    }
}

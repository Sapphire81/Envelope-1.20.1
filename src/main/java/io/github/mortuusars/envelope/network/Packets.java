package io.github.mortuusars.envelope.network;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.network.packet.clientbound.*;
import io.github.mortuusars.envelope.network.packet.serverbound.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Function;

public final class Packets {
    private static final String PROTOCOL_VERSION = "1";
    private static SimpleChannel channel;

    private Packets() {
    }

    public static void init() {
        channel = NetworkRegistry.ChannelBuilder
                .named(Envelope.resource("main"))
                .networkProtocolVersion(() -> PROTOCOL_VERSION)
                .clientAcceptedVersions(PROTOCOL_VERSION::equals)
                .serverAcceptedVersions(PROTOCOL_VERSION::equals)
                .simpleChannel();

        register(0, ServerboundMailboxMenuInboxActionPacket.class, NetworkDirection.PLAY_TO_SERVER, ServerboundMailboxMenuInboxActionPacket::fromBuffer);
        register(1, ServerboundLetterEditPacket.class, NetworkDirection.PLAY_TO_SERVER, ServerboundLetterEditPacket::fromBuffer);
        register(2, ServerboundItemClosedPacket.class, NetworkDirection.PLAY_TO_SERVER, ServerboundItemClosedPacket::fromBuffer);
        register(3, ServerboundAddressTagApplyPacket.class, NetworkDirection.PLAY_TO_SERVER, ServerboundAddressTagApplyPacket::fromBuffer);
        register(4, ServerboundPackingMenuPresetAddressPacket.class, NetworkDirection.PLAY_TO_SERVER, ServerboundPackingMenuPresetAddressPacket::fromBuffer);
        register(5, ServerboundMailboxPlacePacket.class, NetworkDirection.PLAY_TO_SERVER, ServerboundMailboxPlacePacket::fromBuffer);
        register(6, ServerboundMailboxAddressTagApplyPacket.class, NetworkDirection.PLAY_TO_SERVER, ServerboundMailboxAddressTagApplyPacket::fromBuffer);
        register(7, ServerboundPaybackTagMenuSetSlotPacket.class, NetworkDirection.PLAY_TO_SERVER, ServerboundPaybackTagMenuSetSlotPacket::fromBuffer);
        register(8, ClientboundMailboxHasNewMailPacket.class, NetworkDirection.PLAY_TO_CLIENT, ClientboundMailboxHasNewMailPacket::fromBuffer);
        register(9, ClientboundMailboxMenuSetMailPacket.class, NetworkDirection.PLAY_TO_CLIENT, ClientboundMailboxMenuSetMailPacket::fromBuffer);
        register(10, ClientboundMailboxMenuMailRemovedPacket.class, NetworkDirection.PLAY_TO_CLIENT, ClientboundMailboxMenuMailRemovedPacket::fromBuffer);
        register(11, ClientboundOpenLetterEditScreenPacket.class, NetworkDirection.PLAY_TO_CLIENT, ClientboundOpenLetterEditScreenPacket::fromBuffer);
        register(12, ClientboundOpenLetterBlockViewScreenPacket.class, NetworkDirection.PLAY_TO_CLIENT, ClientboundOpenLetterBlockViewScreenPacket::fromBuffer);
        register(13, ClientboundOpenLetterViewScreenPacket.class, NetworkDirection.PLAY_TO_CLIENT, ClientboundOpenLetterViewScreenPacket::fromBuffer);
        register(14, ClientboundOpenAddressTagScreenPacket.class, NetworkDirection.PLAY_TO_CLIENT, ClientboundOpenAddressTagScreenPacket::fromBuffer);
        register(15, ClientboundOpenMailboxAddressTagScreenPacket.class, NetworkDirection.PLAY_TO_CLIENT, ClientboundOpenMailboxAddressTagScreenPacket::fromBuffer);
        register(16, ClientboundOpenMailboxPlacingScreenPacket.class, NetworkDirection.PLAY_TO_CLIENT, ClientboundOpenMailboxPlacingScreenPacket::fromBuffer);
        register(17, ClientboundSyncDeathLockDataPacket.class, NetworkDirection.PLAY_TO_CLIENT, ClientboundSyncDeathLockDataPacket::fromBuffer);
    }

    private static <T extends IPacket> void register(int id, Class<T> type, NetworkDirection direction,
                                                    Function<FriendlyByteBuf, T> decoder) {
        channel.messageBuilder(type, id, direction)
                .encoder(IPacket::toBuffer)
                .decoder(decoder)
                .consumerMainThread((packet, context) -> packet.handle(context.get()))
                .add();
    }

    public static void sendToServer(IPacket packet) {
        channel.sendToServer(packet);
    }

    public static void sendToClient(IPacket packet, ServerPlayer player) {
        channel.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static void sendToAllClients(IPacket packet) {
        channel.send(PacketDistributor.ALL.noArg(), packet);
    }
}

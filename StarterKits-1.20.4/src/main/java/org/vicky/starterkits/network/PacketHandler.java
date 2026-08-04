package org.vicky.starterkits.network;


import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import org.vicky.core.starterkits.network.*;
import org.vicky.core.starterkits.platform.player.PlatformPlayer;
import org.vicky.starterkits.StarterKits;
import org.vicky.starterkits.platform.ForgePlayer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class PacketHandler implements PlatformNetwork {
    private static final int PROTOCOL_VERSION = 2;
    public static final SimpleChannel INSTANCE =
            ChannelBuilder.named(ResourceLocation.fromNamespaceAndPath(StarterKits.MOD_ID, "main"))
                    .networkProtocolVersion(PROTOCOL_VERSION)
                    .clientAcceptedVersions((status, version) -> PROTOCOL_VERSION == version)
                    .serverAcceptedVersions((status, version) -> PROTOCOL_VERSION == version)
                    .simpleChannel();

    private static int packetId = 0;
    private List<Class<NetworkPacket>> packets = new ArrayList<>();

    public PacketHandler() {

    }

    @Override
    public void build() {
        packets = Collections.unmodifiableList(packets);
    }

    @Override
    public <T extends NetworkPacket> void register(PacketType<T> type, PacketCodec<T> codec, PacketReceiver<T> receiver) {
        INSTANCE.messageBuilder(type.packetClass(), packetId++, switch (type.direction()) {
                    case CLIENT_TO_SERVER -> NetworkDirection.PLAY_TO_SERVER;
                    case SERVER_TO_CLIENT -> NetworkDirection.PLAY_TO_CLIENT;
                })
                .encoder((packet, buf) -> codec.encode(packet, new ForgeByteBuffer(buf)))
                .decoder((buf) -> codec.decode(new ForgeByteBuffer(buf)))
                .consumerMainThread((packet, context) -> {
                    receiver.receive(packet, new PacketContext() {
                        @Override
                        public PacketDirection direction() {
                            return switch (context.getDirection()) {
                                case PLAY_TO_CLIENT, LOGIN_TO_CLIENT -> PacketDirection.SERVER_TO_CLIENT;
                                case PLAY_TO_SERVER, LOGIN_TO_SERVER -> PacketDirection.CLIENT_TO_SERVER;
                            };
                        }

                        @Override
                        public Optional<PlatformPlayer> sender() {
                            return Optional.ofNullable(context.getSender() != null ? new ForgePlayer(context.getSender()) : null);
                        }

                        @Override
                        public void execute(Runnable task) {
                            context.enqueueWork(task);
                            context.setPacketHandled(true);
                        }
                    });
                })
                .add();

        packets.add((Class<NetworkPacket>) type.packetClass());
    }

    @Override
    public <T extends NetworkPacket> void sendToServer(T packet) {
        if (packets.contains(packet.getClass()))
            INSTANCE.send(packet, PacketDistributor.SERVER.noArg());
    }

    @Override
    public <T extends NetworkPacket> void sendToPlayer(PlatformPlayer player, T packet) {
        if (packets.contains(packet.getClass()))
            if (player instanceof ForgePlayer indent)
                INSTANCE.send(packet, PacketDistributor.PLAYER.with(((ServerPlayer) indent.delegate())));
    }

    @Override
    public <T extends NetworkPacket> void sendToAll(T packet) {
        if (packets.contains(packet.getClass()))
            INSTANCE.send(packet, PacketDistributor.ALL.noArg());
    }
}
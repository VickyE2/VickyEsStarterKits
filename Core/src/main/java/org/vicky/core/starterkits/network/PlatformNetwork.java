package org.vicky.core.starterkits.network;

import org.vicky.core.starterkits.platform.player.PlatformPlayer;

public interface PlatformNetwork {

    void build();

    <T extends NetworkPacket> void register(
            PacketType<T> type,
            PacketCodec<T> codec,
            PacketReceiver<T> receiver
    );

    <T extends NetworkPacket> void sendToServer(
            T packet
    );

    <T extends NetworkPacket> void sendToPlayer(
            PlatformPlayer player,
            T packet
    );

    <T extends NetworkPacket> void sendToAll(
            T packet
    );
}
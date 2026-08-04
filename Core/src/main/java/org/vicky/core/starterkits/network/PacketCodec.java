package org.vicky.core.starterkits.network;

public interface PacketCodec<T extends NetworkPacket> {

    void encode(T packet, PacketBuffer buffer);

    T decode(PacketBuffer buffer);
}
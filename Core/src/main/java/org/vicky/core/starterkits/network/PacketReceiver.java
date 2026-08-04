package org.vicky.core.starterkits.network;

@FunctionalInterface
public interface PacketReceiver<T extends NetworkPacket> {
    void receive(T packet, PacketContext context);
}
package org.vicky.core.starterkits.network;

import java.util.Objects;

public record PacketType<T extends NetworkPacket>(
        String id,
        Class<T> packetClass,
        PacketDirection direction
) {
    public PacketType {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(packetClass, "packetClass");
        Objects.requireNonNull(direction, "direction");
    }
}
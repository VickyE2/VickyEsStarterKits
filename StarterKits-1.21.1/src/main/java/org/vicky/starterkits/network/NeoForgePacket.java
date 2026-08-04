package org.vicky.starterkits.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jspecify.annotations.NonNull;
import org.vicky.core.starterkits.network.NetworkPacket;

public record NeoForgePacket<T extends NetworkPacket>(
        T packet,
        CustomPacketPayload.Type<NeoForgePacket<T>> type
) implements CustomPacketPayload {
    @Override
    public @NonNull Type<NeoForgePacket<T>> type() {
        return type;
    }
}
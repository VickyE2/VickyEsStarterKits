package org.vicky.starterkits.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jspecify.annotations.NonNull;
import org.vicky.core.starterkits.network.NetworkPacket;
import org.vicky.core.starterkits.network.PacketCodec;

public final class CodecAdapter<T extends NetworkPacket>
        implements StreamCodec<RegistryFriendlyByteBuf, NeoForgePacket<T>> {

    private final PacketCodec<T> codec;
    private final CustomPacketPayload.Type<NeoForgePacket<T>> type;

    public CodecAdapter(PacketCodec<T> codec, CustomPacketPayload.Type<NeoForgePacket<T>> type) {
        this.codec = codec;
        this.type = type;
    }

    @Override
    public @NonNull NeoForgePacket<T> decode(@NonNull RegistryFriendlyByteBuf buf) {
        return new NeoForgePacket<>(codec.decode(new NeoForgePacketBuffer(buf)), type);
    }

    @Override
    public void encode(@NonNull RegistryFriendlyByteBuf buf, @NonNull NeoForgePacket<T> value) {
        codec.encode(value.packet(), new NeoForgePacketBuffer(buf));
    }
}
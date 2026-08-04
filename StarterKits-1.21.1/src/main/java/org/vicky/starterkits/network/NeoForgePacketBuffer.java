package org.vicky.starterkits.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import org.vicky.core.starterkits.network.PacketBuffer;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;
import org.vicky.starterkits.platform.NeoForgeItemStack;

import java.util.UUID;

public class NeoForgePacketBuffer implements PacketBuffer {
    private final RegistryFriendlyByteBuf buf;

    public NeoForgePacketBuffer(RegistryFriendlyByteBuf buf) {
        this.buf = buf;
    }

    @Override
    public void writeBoolean(boolean value) {
        buf.writeBoolean(value);
    }

    @Override
    public boolean readBoolean() {
        return buf.readBoolean();
    }

    @Override
    public void writeInt(int value) {
        buf.writeInt(value);
    }

    @Override
    public int readInt() {
        return buf.readInt();
    }

    @Override
    public void writeLong(long value) {
        buf.writeLong(value);
    }

    @Override
    public long readLong() {
        return buf.readLong();
    }

    @Override
    public void writeString(String value) {
        buf.writeUtf(value);
    }

    @Override
    public String readString() {
        return buf.readUtf();
    }

    @Override
    public void writeVarInt(int value) {
        buf.writeVarInt(value);
    }

    @Override
    public int readVarInt() {
        return buf.readVarInt();
    }

    @Override
    public void writeItem(PlatformItemStack value) {
        if (value instanceof NeoForgeItemStack(net.minecraft.world.item.ItemStack delegate))
            ItemStack.STREAM_CODEC.encode(buf, delegate);
    }

    @Override
    public PlatformItemStack readItem() {
        return new NeoForgeItemStack(ItemStack.STREAM_CODEC.decode(buf));
    }

    @Override
    public void writeUuid(UUID value) {
        buf.writeUUID(value);
    }

    @Override
    public UUID readUuid() {
        return buf.readUUID();
    }

    @Override
    public <T extends Enum<T>> void writeEnum(T payload) {
        buf.writeEnum(payload);
    }

    @Override
    public <T extends Enum<T>> T readEnum(Class<T> payload) {
        return buf.readEnum(payload);
    }
}

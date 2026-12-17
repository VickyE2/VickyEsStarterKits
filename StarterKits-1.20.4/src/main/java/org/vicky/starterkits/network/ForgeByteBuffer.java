package org.vicky.starterkits.network;

import net.minecraft.network.FriendlyByteBuf;
import org.vicky.core.starterkits.network.PacketBuffer;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;
import org.vicky.starterkits.platform.ForgeItemStack;

import java.util.UUID;

public class ForgeByteBuffer implements PacketBuffer {
    private final FriendlyByteBuf buf;

    public ForgeByteBuffer(FriendlyByteBuf buf) {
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
        if (value instanceof ForgeItemStack stack)
            buf.writeItemStack(stack.delegate(), false);
    }

    @Override
    public PlatformItemStack readItem() {
        return new ForgeItemStack(buf.readItem());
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

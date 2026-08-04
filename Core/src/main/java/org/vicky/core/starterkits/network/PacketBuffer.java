package org.vicky.core.starterkits.network;

import org.vicky.core.starterkits.platform.item.PlatformItemStack;

import java.util.List;
import java.util.UUID;

public interface PacketBuffer {

    void writeBoolean(boolean value);

    boolean readBoolean();

    void writeInt(int value);

    int readInt();

    void writeLong(long value);

    long readLong();

    void writeString(String value);

    String readString();

    void writeVarInt(int value);

    int readVarInt();

    void writeItem(PlatformItemStack value);

    PlatformItemStack readItem();

    void writeUuid(UUID value);

    UUID readUuid();

    default void writeStringList(List<String> values) {
        writeInt(values.size());

        for (String value : values) {
            writeString(value);
        }
    }

    default List<String> readStringList() {
        int size = readInt();
        var result = new java.util.ArrayList<String>(size);

        for (int index = 0; index < size; index++) {
            result.add(readString());
        }

        return List.copyOf(result);
    }

    <T extends Enum<T>> void writeEnum(T payload);

    <T extends Enum<T>> T readEnum(Class<T> payload);
}
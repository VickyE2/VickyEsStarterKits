package org.vicky.starterkits.platform;

import net.minecraft.nbt.*;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import org.vicky.core.starterkits.platform.tags.CompoundData;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public record NeoForgeCompoundData(CompoundTag delegate) implements CompoundData {
    @Override
    public @NonNull String toString() {
        return delegate.toString();
    }

    @Override
    public boolean contains(String key) {
        return delegate.contains(key);
    }

    @Override
    public boolean isEmpty() {
        return delegate.isEmpty();
    }

    @Override
    public Set<String> keys() {
        return new HashSet<>(delegate.getAllKeys());
    }

    @Override
    public void remove(String key) {
        delegate.remove(key);
    }

    @Override
    public void clear() {
        keys().forEach(delegate::remove);
    }

    @Override
    public CompoundData copy() {
        return new NeoForgeCompoundData(delegate.copy());
    }

    @Override
    public void putString(String key, String value) {
        delegate.putString(key, value);
    }

    @Override
    public String getString(String key) {
        return delegate.getString(key);
    }

    @Override
    public String getString(String key, String fallback) {
        return delegate.contains(key, Tag.TAG_STRING) ? delegate.getString(key) : fallback;
    }

    @Override
    public void putInt(String key, int value) {
        delegate.putInt(key, value);
    }

    @Override
    public int getInt(String key) {
        return delegate.getInt(key);
    }

    @Override
    public int getInt(String key, int fallback) {
        return delegate.contains(key, Tag.TAG_INT) ? delegate.getInt(key) : fallback;
    }

    @Override
    public void putBoolean(String key, boolean value) {
        delegate.putBoolean(key, value);
    }

    @Override
    public boolean getBoolean(String key) {
        return delegate.getBoolean(key);
    }

    @Override
    public boolean getBoolean(String key, boolean fallback) {
        return delegate.contains(key, Tag.TAG_BYTE) ? delegate.getBoolean(key) : fallback;
    }

    @Override
    public void putLong(String key, long value) {
        delegate.putLong(key, value);
    }

    @Override
    public long getLong(String key) {
        return delegate.getLong(key);
    }

    @Override
    public long getLong(String key, long fallback) {
        return delegate.contains(key, Tag.TAG_LONG) ? delegate.getLong(key) : fallback;
    }

    @Override
    public void putFloat(String key, float value) {
        delegate.putFloat(key, value);
    }

    @Override
    public float getFloat(String key) {
        return delegate.getFloat(key);
    }

    @Override
    public float getFloat(String key, float fallback) {
        return delegate.contains(key, Tag.TAG_FLOAT) ? delegate.getFloat(key) : fallback;
    }

    @Override
    public void putDouble(String key, double value) {
        delegate.putDouble(key, value);
    }

    @Override
    public double getDouble(String key) {
        return delegate.getDouble(key);
    }

    @Override
    public double getDouble(String key, double fallback) {
        return delegate.contains(key, Tag.TAG_DOUBLE) ? delegate.getDouble(key) : fallback;
    }

    @Override
    public void putByteArray(String key, byte[] value) {
        delegate.putByteArray(key, value);
    }

    @Override
    public byte[] getByteArray(String key) {
        return delegate.getByteArray(key);
    }

    @Override
    public void putIntArray(String key, int[] value) {
        delegate.putIntArray(key, value);
    }

    @Override
    public int[] getIntArray(String key) {
        return delegate.getIntArray(key);
    }

    @Override
    public void putLongArray(String key, long[] value) {
        delegate.putLongArray(key, value);
    }

    @Override
    public long[] getLongArray(String key) {
        return delegate.getLongArray(key);
    }

    @Override
    public void putStringList(String key, List<String> value) {
        var tag = new ListTag();
        value.forEach((item) -> tag.add(StringTag.valueOf(item)));

        delegate.put(key, tag);
    }

    @Override
    public List<String> getStringList(String key) {
        return new ArrayList<>(delegate.getList(key, StringTag.TAG_STRING).stream().map(Tag::toString).toList());
    }

    @Override
    public void putIntList(String key, List<Integer> value) {
        var tag = new ListTag();
        value.forEach((item) -> tag.add(IntTag.valueOf(item)));

        delegate.put(key, tag);
    }

    @Override
    public List<Integer> getIntList(String key) {
        return new ArrayList<>(delegate.getList(key, StringTag.TAG_STRING).stream()
                .map((it) -> (IntTag) it).map(IntTag::getAsInt).toList());
    }

    @Override
    public void putCompound(String key, CompoundData value) {
        if (value instanceof NeoForgeCompoundData) {
            delegate.put(key, ((NeoForgeCompoundData) value).delegate);
        }
    }

    @Override
    public @Nullable CompoundData findCompound(String key) {
        return delegate.contains(key, Tag.TAG_COMPOUND) ? new NeoForgeCompoundData(delegate.getCompound(key)) : null;
    }

    @Override
    public CompoundData getCompound(String key) {
        return new NeoForgeCompoundData(delegate.getCompound(key));
    }

    @Override
    public CompoundData getOrCreateCompound(String key) {
        if (delegate.contains(key, Tag.TAG_COMPOUND)) {
            return new NeoForgeCompoundData(delegate.getCompound(key));
        }
        delegate.put(key, new CompoundTag());
        return new NeoForgeCompoundData(delegate.getCompound(key));
    }

    @Override
    public String asString() {
        return delegate.toString();
    }
}

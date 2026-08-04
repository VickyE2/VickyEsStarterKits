package org.vicky.core.starterkits.platform.item;

import org.jetbrains.annotations.Nullable;
import org.vicky.core.starterkits.platform.ResourceId;
import org.vicky.core.starterkits.platform.item.data.SerializedItemStack;

public interface PlatformItemFactory {

    @Deprecated
    PlatformItemStack create(
            ResourceId item,
            int count,
            @Nullable String data
    ) throws InvalidItemException;

    @Deprecated
    default PlatformItemStack create(
            ResourceId item
    ) throws InvalidItemException {
        return create(item, 1, null);
    }

    @Deprecated
    default @Nullable PlatformItemStack createSafe(
            ResourceId item
    ) {
        try {
            return create(item, 1, null);
        } catch (InvalidItemException e) {
            return null;
        }
    }

    SerializedItemStack serialize(
            PlatformItemStack stack
    );

    PlatformItemStack deserialize(
            SerializedItemStack serialized
    ) throws ItemDeserializationException;

    PlatformItemStack getEmpty();

    class InvalidItemException extends Exception {
        public InvalidItemException(String itemID) {
            super("Invalid item: " + itemID);
        }

        public InvalidItemException(ResourceId itemID) {
            super("Invalid item: " + itemID);
        }

        public InvalidItemException() {
        }
    }

    final class ItemDeserializationException
            extends Exception {

        public ItemDeserializationException(String message) {
            super(message);
        }

        public ItemDeserializationException(
                String message,
                Throwable cause
        ) {
            super(message, cause);
        }
    }
}
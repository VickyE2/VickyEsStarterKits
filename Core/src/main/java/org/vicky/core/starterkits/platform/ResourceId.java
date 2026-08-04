package org.vicky.core.starterkits.platform;

import org.jetbrains.annotations.NotNull;

public record ResourceId(String namespace, String path) {
    public static final String DEFAULT_NAMESPACE = "minecraft";

    /**
     * Parses a string into a ResourceId.
     * <p>
     * Examples:
     * - "modid:item_path" -> ResourceId("modid", "item_path")
     * - "item_path"       -> ResourceId("minecraft", "item_path")
     *
     * @param item The string representation of the resource identifier
     * @return A valid ResourceId instance
     * @throws IllegalArgumentException if the input is null, empty, or malformed
     */
    public static ResourceId parse(String item) {
        if (item == null || item.isBlank()) {
            throw new IllegalArgumentException("Resource location string cannot be null or blank");
        }

        int colonIndex = item.indexOf(':');

        if (colonIndex == -1) {
            // No namespace supplied -> default to "minecraft"
            return new ResourceId(DEFAULT_NAMESPACE, item);
        }

        // Handles edge cases like ":path" or "namespace:"
        if (colonIndex == 0 || colonIndex == item.length() - 1) {
            throw new IllegalArgumentException("Invalid resource location format: '" + item + "'");
        }

        // Handles cases with multiple colons like "namespace:path:extra"
        if (item.indexOf(':', colonIndex + 1) != -1) {
            throw new IllegalArgumentException("Resource location cannot contain multiple colons: '" + item + "'");
        }

        String namespace = item.substring(0, colonIndex);
        String path = item.substring(colonIndex + 1);

        return new ResourceId(namespace, path);
    }

    @NotNull
    @Override
    public String toString() {
        return namespace + ":" + path;
    }
}
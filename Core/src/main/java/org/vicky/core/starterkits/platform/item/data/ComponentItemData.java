package org.vicky.core.starterkits.platform.item.data;

import org.jetbrains.annotations.Nullable;
import org.vicky.core.starterkits.platform.item.ItemData;
import org.vicky.core.starterkits.platform.tags.ItemDataFormat;

import java.util.Map;
import java.util.Set;

public interface ComponentItemData extends ItemData {

    Set<String> componentIds();

    boolean containsComponent(String componentId);

    void removeComponent(String componentId);

    /**
     * Returns the platform-encoded representation of a component.
     * <p>
     * The result may be SNBT, JSON, or another codec-backed representation.
     */
    @Nullable
    String getEncodedComponent(String componentId);

    /**
     * Decodes and installs a component using the platform's component codec.
     */
    void setEncodedComponent(
            String componentId,
            String encodedValue
    );

    Map<String, String> encodedComponents();

    @Override
    default ItemDataFormat format() {
        return ItemDataFormat.DATA_COMPONENTS;
    }
}
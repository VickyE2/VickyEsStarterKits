package org.vicky.core.starterkits.platform.item;

import org.vicky.core.starterkits.platform.tags.ItemDataFormat;
import org.vicky.core.starterkits.platform.tags.SerializedItemData;

public interface ItemData {

    ItemDataFormat format();

    boolean isEmpty();

    ItemData copy();

    SerializedItemData serialize();
}
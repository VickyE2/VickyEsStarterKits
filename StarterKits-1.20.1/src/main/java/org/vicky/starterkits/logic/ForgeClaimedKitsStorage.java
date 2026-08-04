package org.vicky.starterkits.logic;

import net.minecraft.nbt.CompoundTag;
import org.vicky.core.starterkits.platform.player.ClaimedKitsStorage;

public class ForgeClaimedKitsStorage extends ClaimedKitsStorage {

    public CompoundTag saveNBT() {
        CompoundTag tag = new CompoundTag();
        int index = 0;
        for (String kit : claimedKits) {
            tag.putString("Kit_" + index++, kit);
        }
        tag.putInt("Count", claimedKits.size());
        tag.putBoolean("HasGottenItem", hasGottenFirstJoinKit);
        tag.putBoolean("HasRolledOnceAndClaimed", hasRolledOnceAndClaimed);
        return tag;
    }

    public void loadNBT(CompoundTag tag) {
        claimedKits.clear();
        int count = tag.getInt("Count");
        for (int i = 0; i < count; i++) {
            claimedKits.add(tag.getString("Kit_" + i));
        }
        hasGottenFirstJoinKit = tag.getBoolean("HasGottenItem");
        hasRolledOnceAndClaimed = tag.getBoolean("HasRolledOnceAndClaimed");
    }
}

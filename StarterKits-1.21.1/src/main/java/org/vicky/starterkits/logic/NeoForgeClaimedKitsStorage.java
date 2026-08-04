package org.vicky.starterkits.logic;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;
import org.jetbrains.annotations.NotNull;
import org.vicky.core.starterkits.platform.player.ClaimedKitsStorage;

public class NeoForgeClaimedKitsStorage extends ClaimedKitsStorage implements INBTSerializable<CompoundTag> {

    @Override
    public @NotNull CompoundTag serializeNBT(@NotNull HolderLookup.Provider provider) {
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

    @Override
    public void deserializeNBT(@NotNull HolderLookup.Provider provider, @NotNull CompoundTag tag) {
        claimedKits.clear();
        int count = tag.getInt("Count");
        for (int i = 0; i < count; i++) {
            claimedKits.add(tag.getString("Kit_" + i));
        }
        hasGottenFirstJoinKit = tag.getBoolean("HasGottenItem");
        hasRolledOnceAndClaimed = tag.getBoolean("HasRolledOnceAndClaimed");
    }
}

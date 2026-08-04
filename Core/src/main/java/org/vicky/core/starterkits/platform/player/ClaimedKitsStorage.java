package org.vicky.core.starterkits.platform.player;

import org.vicky.core.starterkits.PlatformStarterKits;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

public class ClaimedKitsStorage {
    protected final Set<String> claimedKits = new HashSet<>();
    protected boolean hasGottenFirstJoinKit = false;
    protected boolean hasRolledOnceAndClaimed = false;

    public boolean hasClaimed(String kitName) {
        if (!PlatformStarterKits.getInstance().getConfig().common().allowInfiniteKits.get()) {
            return claimedKits.contains(kitName);
        }
        return false;
    }

    public boolean hasRolledOnceAndClaimed() {
        return hasRolledOnceAndClaimed;
    }

    public void claimKit(String kitName) {
        claimedKits.add(kitName);
    }

    public void setHasGottenFirstJoinKit(boolean hasGottenFirstJoinKit) {
        this.hasGottenFirstJoinKit = hasGottenFirstJoinKit;
    }

    public void setHasRolledOnceAndClaimed(boolean hasRolledOnceAndClaimed) {
        this.hasRolledOnceAndClaimed = hasRolledOnceAndClaimed;
    }

    public boolean hasGottenFirstJoinKit() {
        return hasGottenFirstJoinKit;
    }

    public Set<String> getClaimedKits() {
        if (!PlatformStarterKits.getInstance().getConfig().common().allowInfiniteKits.get()) {
            return new HashSet<>(claimedKits);
        } else {
            return new HashSet<>();
        }
    }

    public void with(Consumer<ClaimedKitsStorage> consumer) {
        consumer.accept(this);
    }
}

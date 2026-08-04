package org.vicky.core.starterkits.platform.client;

import org.vicky.core.starterkits.data.Kit;
import org.vicky.core.starterkits.platform.item.ScreenType;
import org.vicky.core.starterkits.platform.player.PlatformPlayer;

import java.util.List;
import java.util.Optional;

public interface PlatformClient {
    ClientKitManager getKitManager();

    ClientClaimedKitsManager getClaimedKitsManager();

    ClientConfigHolder getConfigHolder();

    void openScreen(ScreenType type);

    void openRandomKitConfirmation(
            String kitName,
            int rollsLeft
    );

    Optional<PlatformPlayer> currentPlayer();

    interface ClientKitManager {
        void acceptKits(List<Kit> newKits);

        List<Kit> getKits();

        void clearKits();
    }

    interface ClientClaimedKitsManager {
        void updateClaimed(List<String> kits);

        boolean isClaimed(String kitName);

        void clear();
    }

    class ClientConfigHolder {
        public String kitSelectorItemName;
        public List<String> kitSelectorItemLore;
        public int kitMaxUsages;
        public boolean kitIsSelectable;
        public boolean allowRollableKits;
        public boolean autoRollOnRightClick;
        public boolean allowInfiniteKits;
    }

}
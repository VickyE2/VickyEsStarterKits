package org.vicky.starterkits.platform;

import net.minecraft.client.Minecraft;
import org.vicky.core.starterkits.client.ComponentUtil;
import org.vicky.core.starterkits.data.Kit;
import org.vicky.core.starterkits.platform.client.PlatformClient;
import org.vicky.core.starterkits.platform.item.ScreenType;
import org.vicky.core.starterkits.platform.player.PlatformPlayer;
import org.vicky.starterkits.StarterKits;
import org.vicky.starterkits.client.gui.KitCreationScreen;
import org.vicky.starterkits.client.gui.KitSelectionScreen;
import org.vicky.starterkits.client.gui.RandomKitConfirmationScreen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class ForgeClient implements PlatformClient {
    public static final ForgeClient INSTANCE = new ForgeClient();

    private ForgeClient() {
    }

    private final ClientKitManager manager = new ClientKitManager() {
        private final List<Kit> kits = new ArrayList<>();

        @Override
        public void acceptKits(List<Kit> newKits) {
            kits.addAll(newKits);
        }

        @Override
        public List<Kit> getKits() {
            return Collections.unmodifiableList(kits);
        }

        @Override
        public void clearKits() {
            kits.clear();
        }
    };

    private final ClientClaimedKitsManager claimedKits = new ClientClaimedKitsManager() {
        private final List<String> claimedKits = new ArrayList<>();

        @Override
        public void updateClaimed(List<String> kits) {
            claimedKits.addAll(kits);
        }

        @Override
        public boolean isClaimed(String kitName) {
            return claimedKits.contains(kitName);
        }

        @Override
        public void clear() {
            claimedKits.clear();
        }
    };

    private final ClientConfigHolder configHolder = new ClientConfigHolder() {
    };

    @Override
    public ClientKitManager getKitManager() {
        return manager;
    }

    @Override
    public ClientClaimedKitsManager getClaimedKitsManager() {
        return claimedKits;
    }

    @Override
    public ClientConfigHolder getConfigHolder() {
        return configHolder;
    }

    @Override
    public void openScreen(ScreenType type) {
        switch (type) {
            case KIT_SELECTION_SCREEN -> Minecraft.getInstance().setScreen(new KitSelectionScreen());
            case KIT_CREATION_SCREEN -> Minecraft.getInstance().setScreen(new KitCreationScreen());
        }
        ;
    }

    @Override
    public void openRandomKitConfirmation(String kitName, int rollsLeft) {
        if (Minecraft.getInstance().player != null) {
            var kit = StarterKits.KIT_DATA.getResourceLoader().getKit(kitName);
            if (kit != null)
                Minecraft.getInstance().setScreen(new RandomKitConfirmationScreen(kit, rollsLeft));
            else
                Minecraft.getInstance().player.sendMessage(ForgeHacks.component(ComponentUtil.createTranslated("A sever desync error has occurred. please retry")), Minecraft.getInstance().player.getUUID());
        }
    }

    @Override
    public Optional<PlatformPlayer> currentPlayer() {
        return Optional.ofNullable(Minecraft.getInstance().player != null ? new ForgePlayer(Minecraft.getInstance().player) : null);
    }
}

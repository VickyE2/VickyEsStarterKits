package org.vicky.core.starterkits;

import org.vicky.core.starterkits.commons.PermissionProvider;
import org.vicky.core.starterkits.commons.slotable_helpers.SlotHelper;
import org.vicky.core.starterkits.data.KitDataManager;
import org.vicky.core.starterkits.init.DefaultInits;
import org.vicky.core.starterkits.logic.achievement.PlatformAdvancementManager;
import org.vicky.core.starterkits.logic.achievement.PlatformAdvancementRegistrar;
import org.vicky.core.starterkits.logic.achievement.StarterKitAdvancements;
import org.vicky.core.starterkits.logic.command.ArgumentCreator;
import org.vicky.core.starterkits.network.PlatformNetwork;
import org.vicky.core.starterkits.network.StarterKitsNetworkRegistrar;
import org.vicky.core.starterkits.platform.*;
import org.vicky.core.starterkits.platform.client.PlatformClient;
import org.vicky.core.starterkits.platform.item.PlatformItemFactory;
import org.vicky.core.starterkits.platform.server.PlatformServer;

import java.util.Optional;

public interface PlatformStarterKits {

    class Holder {
        private static PlatformStarterKits INSTANCE;
    }

    String MOD_ID = "starterkits";

    Logger getLogger();

    PlatformItemFactory getItemFactory();

    SlotHelper getSlotHelper();

    ConfigProvider getConfig();

    LoggerFactory getLoggerFactory();

    KitDataManager getKitManager();

    PlatformNetwork network();

    PlatformPaths paths();

    PermissionProvider permissions();

    PlatformAdvancementRegistrar advancementRegistry();

    PlatformAdvancementManager advancements();

    PlatformEnvironment environment();

    PlatformClient client();

    Optional<PlatformServer> server();

    ArgumentCreator command();

    static PlatformStarterKits getInstance() {
        return Holder.INSTANCE;
    }

    static void setInstance(PlatformStarterKits instance) {
        Holder.INSTANCE = instance;
        StarterKitAdvancements.register(instance.advancementRegistry());
    }

    default void commonSetup() {
        DefaultInits.ensureDefaultKits();
        new StarterKitsNetworkRegistrar(network()).init();
    }
}

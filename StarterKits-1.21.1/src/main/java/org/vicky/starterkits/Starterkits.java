package org.vicky.starterkits;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.vicky.core.starterkits.PlatformStarterKits;
import org.vicky.core.starterkits.commons.PermissionProvider;
import org.vicky.core.starterkits.commons.slotable_helpers.SlotHelper;
import org.vicky.core.starterkits.config.StarterKitsConfig;
import org.vicky.core.starterkits.data.KitDataManager;
import org.vicky.core.starterkits.init.DefaultInits;
import org.vicky.core.starterkits.logic.achievement.PlatformAdvancementManager;
import org.vicky.core.starterkits.logic.achievement.PlatformAdvancementRegistrar;
import org.vicky.core.starterkits.logic.command.ArgumentCreator;
import org.vicky.core.starterkits.network.PlatformNetwork;
import org.vicky.core.starterkits.platform.ConfigProvider;
import org.vicky.core.starterkits.platform.LoggerFactory;
import org.vicky.core.starterkits.platform.PlatformEnvironment;
import org.vicky.core.starterkits.platform.PlatformPaths;
import org.vicky.core.starterkits.platform.client.PlatformClient;
import org.vicky.core.starterkits.platform.item.PlatformItemFactory;
import org.vicky.core.starterkits.platform.server.PlatformServer;
import org.vicky.starterkits.commons.slotable_helpers.NeoForgeSlotHelper;
import org.vicky.starterkits.config.PlatformStarterKitsConfig;
import org.vicky.starterkits.data.NeoForgeJsonReloadListener;
import org.vicky.starterkits.init.ModItems;
import org.vicky.starterkits.logic.ModAttachments;
import org.vicky.starterkits.logic.NeoForgeArgumentCreator;
import org.vicky.starterkits.logic.advancement.NeoForgeAdvancementManager;
import org.vicky.starterkits.logic.advancement.NeoForgeAdvancementRegistrar;
import org.vicky.starterkits.network.PacketHandler;
import org.vicky.starterkits.platform.NeoForgeClient;
import org.vicky.starterkits.platform.NeoForgeItemFactory;
import org.vicky.starterkits.platform.NeoForgeLogger;
import org.vicky.starterkits.platform.NeoForgeServer;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

import static org.vicky.core.starterkits.PlatformStarterKits.MOD_ID;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(MOD_ID)
public class Starterkits implements PlatformStarterKits {
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);
    public static StarterKitsConfig.CommonConfig COMMON;
    public static NeoForgeJsonReloadListener<KitDataManager> KIT_DATA =
            new NeoForgeJsonReloadListener<>(new KitDataManager());

    public Starterkits(IEventBus modEventBus, ModContainer modContainer) {
        PlatformStarterKits.setInstance(this);
        registerSetup(modEventBus);

        ModItems.ITEMS.register(modEventBus);
        ModAttachments.ATTACHMENT_TYPES.register(modEventBus);

        modContainer.registerConfig(
                ModConfig.Type.COMMON,
                PlatformStarterKitsConfig.COMMON_SPEC
        );
        modContainer.registerConfig(
                ModConfig.Type.CLIENT,
                PlatformStarterKitsConfig.ClientConfig.SPEC
        );
        COMMON = PlatformStarterKitsConfig.COMMON;
        NeoForge.EVENT_BUS.addListener(this::onAddReloadListener);
    }

    private void onAddReloadListener(AddReloadListenerEvent event) {
        event.addListener(KIT_DATA);
    }

    private void registerSetup(IEventBus modBus) {
        modBus.addListener(this::platformCommonSetup);
        modBus.<FMLLoadCompleteEvent>addListener((event) -> onLoadComplete(event, modBus));
    }

    private void onLoadComplete(FMLLoadCompleteEvent event, IEventBus bus) {
        KIT_DATA.getResourceLoader().reloadKitsFromConfigFolder();
        try {
            DefaultInits.startFileWatcher();
        } catch (IOException e) {
            LOGGER.error("Failed to start file watcher for kits.... did something go wrong?");
            e.printStackTrace();
        }
    }

    private void platformCommonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(this::commonSetup);
    }

    @Override
    public org.vicky.core.starterkits.platform.Logger getLogger() {
        return new NeoForgeLogger(LOGGER);
    }

    @Override
    public PlatformItemFactory getItemFactory() {
        return NeoForgeItemFactory.INSTANCE;
    }


    @Override
    public SlotHelper getSlotHelper() {
        return new NeoForgeSlotHelper();
    }

    @Override
    public ConfigProvider getConfig() {
        return () -> PlatformStarterKitsConfig.COMMON;
    }

    @Override
    public LoggerFactory getLoggerFactory() {
        return clazz -> new NeoForgeLogger(LOGGER);
    }

    @Override
    public KitDataManager getKitManager() {
        return KIT_DATA.getResourceLoader();
    }

    private final PacketHandler PACKET_HANDLER = new PacketHandler();

    @Override
    public PlatformNetwork network() {
        return PACKET_HANDLER;
    }

    @Override
    public PlatformPaths paths() {
        return new PlatformPaths() {
            @Override
            public Path configDirectory() {
                return FMLPaths.CONFIGDIR.get();
            }

            @Override
            public Path dataDirectory() {
                return FMLPaths.MODSDIR.get();
            }

            @Override
            public Path cacheDirectory() {
                return FMLPaths.GAMEDIR.get().resolve("StarterKitsCache");
            }
        };
    }

    @Override
    public PermissionProvider permissions() {
        return (player, permission) -> {
            try {
                LuckPerms api = LuckPermsProvider.get();
                User user = api.getUserManager().getUser(player.uuid());
                if (user != null) {
                    return user.getCachedData().getPermissionData().checkPermission(permission).asBoolean();
                }
            } catch (IllegalStateException ignored) {/* Do nothing lol */}
            return player.hasPermissions(2);
        };
    }

    public static final NeoForgeAdvancementRegistrar registrar
            = new NeoForgeAdvancementRegistrar();

    @Override
    public PlatformAdvancementRegistrar advancementRegistry() {
        return registrar;
    }

    public static final NeoForgeAdvancementManager manager
            = new NeoForgeAdvancementManager();

    @Override
    public PlatformAdvancementManager advancements() {
        return manager;
    }

    @Override
    public PlatformEnvironment environment() {
        return new PlatformEnvironment() {
            @Override
            public boolean isClient() {
                return FMLEnvironment.dist == Dist.CLIENT;
            }

            @Override
            public boolean isServer() {
                return FMLEnvironment.dist == Dist.DEDICATED_SERVER;
            }

            @Override
            public void runOnClient(Runnable runnable) {
                if (FMLEnvironment.dist == Dist.CLIENT) {
                    runnable.run();
                }
            }
        };
    }

    @Override
    public PlatformClient client() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            return NeoForgeClient.INSTANCE;
        } else {
            return null;
        }
    }

    @Override
    public Optional<PlatformServer> server() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.getSingleplayerServer() != null) {
                return Optional.of(new NeoForgeServer(mc.getSingleplayerServer()));
            }
            return Optional.empty();
        } else {
            return Optional.of(new NeoForgeServer());
        }
    }

    @Override
    public ArgumentCreator<?> command() {
        return new NeoForgeArgumentCreator();
    }
}

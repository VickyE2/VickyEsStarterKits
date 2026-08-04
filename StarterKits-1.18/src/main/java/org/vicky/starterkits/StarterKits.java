package org.vicky.starterkits;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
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
import org.vicky.starterkits.commons.slotable_helpers.ForgeSlotHelper;
import org.vicky.starterkits.config.PlatformStarterKitsConfig;
import org.vicky.starterkits.data.ForgeJsonReloadListener;
import org.vicky.starterkits.init.ModItems;
import org.vicky.starterkits.logic.ForgeArgumentCreator;
import org.vicky.starterkits.logic.advancement.ForgeAdvancementManager;
import org.vicky.starterkits.logic.advancement.ForgeAdvancementRegistrar;
import org.vicky.starterkits.network.PacketHandler;
import org.vicky.starterkits.platform.ForgeClient;
import org.vicky.starterkits.platform.ForgeItemFactory;
import org.vicky.starterkits.platform.ForgeLogger;
import org.vicky.starterkits.platform.ForgeServer;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

@Mod(StarterKits.MOD_ID)
public class StarterKits implements PlatformStarterKits {

    public static final String MOD_ID = PlatformStarterKits.MOD_ID;
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public static StarterKitsConfig.CommonConfig COMMON;

    public static ForgeJsonReloadListener<KitDataManager> KIT_DATA =
            new ForgeJsonReloadListener<>(new KitDataManager());

    public StarterKits() {
        StarterKits.LOGGER.debug("Called init on MainClass");
        PlatformStarterKits.setInstance(this);
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        registerSetup(modBus);
        ModItems.ITEMS.register(modBus);
        MinecraftForge.EVENT_BUS.register(this);
        ModLoadingContext.get().registerConfig(
                net.minecraftforge.fml.config.ModConfig.Type.COMMON,
                PlatformStarterKitsConfig.COMMON_SPEC
        );
        ModLoadingContext.get().registerConfig(
                ModConfig.Type.CLIENT,
                PlatformStarterKitsConfig.ClientConfig.SPEC
        );
        COMMON = PlatformStarterKitsConfig.COMMON;
        MinecraftForge.EVENT_BUS.addListener((AddReloadListenerEvent e) -> e.addListener(KIT_DATA));
    }


    private void registerSetup(IEventBus modBus) {
        modBus.addListener(this::platformCommonSetup);
        modBus.addListener(this::onLoadComplete);
    }

    private void onLoadComplete(FMLLoadCompleteEvent event) {
        KIT_DATA.getResourceLoader().reloadKitsFromConfigFolder();
        try {
            DefaultInits.startFileWatcher();
        }
        catch (IOException e) {
            LOGGER.error("Failed to start file watcher for kits.... did something go wrong?");
            e.printStackTrace();
        }
    }

    private void platformCommonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(this::commonSetup);
    }

    @Override
    public org.vicky.core.starterkits.platform.Logger getLogger() {
        return new ForgeLogger(LOGGER);
    }

    @Override
    public PlatformItemFactory getItemFactory() {
        return ForgeItemFactory.INSTANCE;
    }

    @Override
    public SlotHelper getSlotHelper() {
        return new ForgeSlotHelper();
    }

    @Override
    public ConfigProvider getConfig() {
        return () -> PlatformStarterKitsConfig.COMMON;
    }

    @Override
    public LoggerFactory getLoggerFactory() {
        return clazz -> new ForgeLogger(LOGGER);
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

    public static final ForgeAdvancementRegistrar registrar
            = new ForgeAdvancementRegistrar();

    @Override
    public PlatformAdvancementRegistrar advancementRegistry() {
        return registrar;
    }

    public static final ForgeAdvancementManager manager
            = new ForgeAdvancementManager();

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
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> runnable);
            }
        };
    }

    @Override
    public PlatformClient client() {
        return DistExecutor.unsafeRunForDist(
                () -> () -> ForgeClient.INSTANCE,  // Client physical side
                () -> () -> null                 // Server physical side
        );
    }

    @Override
    public Optional<PlatformServer> server() {
        return Optional.ofNullable(DistExecutor.unsafeRunForDist(
                () -> () -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.getSingleplayerServer() != null) {
                        return new ForgeServer(mc.getSingleplayerServer());
                    }
                    return null;
                },
                () -> ForgeServer::new                 // Server physical side
        ));
    }

    @Override
    public ArgumentCreator<?> command() {
        return new ForgeArgumentCreator();
    }
}

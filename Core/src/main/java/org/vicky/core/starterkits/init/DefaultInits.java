package org.vicky.core.starterkits.init;

import net.kyori.adventure.text.Component;
import org.vicky.core.starterkits.PlatformStarterKits;
import org.vicky.core.starterkits.client.ComponentUtil;
import org.vicky.core.starterkits.network.packets.KitListPacket;
import org.vicky.core.starterkits.platform.ResourceId;
import org.vicky.core.starterkits.platform.item.PlatformItemFactory;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;
import org.vicky.core.starterkits.platform.player.PlatformPlayer;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.vicky.core.starterkits.PlatformStarterKits.getInstance;
import static org.vicky.core.starterkits.data.KitDataManager.isInternalWrite;

public class DefaultInits {
    public static Thread kitWatcherThread;
    public static WatchService kitWatcher;
    private static boolean running = true;

    public DefaultInits() {
    }

    public static void ensureDefaultKits() {
        Path configFolder = getInstance().paths().configDirectory().resolve("starterkits/kits");
        try {
            if (Files.notExists(configFolder)) {
                Files.createDirectories(configFolder);
            }
            try (DirectoryStream<Path> dirStream = Files.newDirectoryStream(configFolder)) {
                if (!dirStream.iterator().hasNext()) {
                    getInstance().getLogger().info("No kits found in config; copying defaults...");
                    copyDefaultKitsFromJar(configFolder);
                }
            }
        } catch (IOException e) {
            getInstance().getLogger().error("Failed to prepare kits config folder", e);
        }
    }

    public static void copyDefaultKitsFromJar(Path targetFolder) {
        String defaultsPath = "data/starterkits/kits";

        try {
            // ClassLoader from mod
            ClassLoader classLoader = PlatformStarterKits.class.getClassLoader();

            // Hardcoded default file names (best if you know them)
            List<String> defaultFiles = List.of("default.json"); // replace with yours

            for (String fileName : defaultFiles) {
                try (InputStream in = classLoader.getResourceAsStream(defaultsPath + "/" + fileName)) {
                    if (in != null) {
                        Path targetFile = targetFolder.resolve(fileName);
                        Files.copy(in, targetFile, StandardCopyOption.REPLACE_EXISTING);
                        PlatformStarterKits.getInstance().getLogger().info("Copied default kit: {}", fileName);
                    } else {
                        PlatformStarterKits.getInstance().getLogger().warn("Default kit file not found in jar: {}", fileName);
                    }
                }
            }

        } catch (IOException e) {
            PlatformStarterKits.getInstance().getLogger().error("Failed to copy default kits from jar", e);
        }
    }

    // public static final Set<Path> ignoredWrites = ConcurrentHashMap.newKeySet();

    private static final Object RELOAD_LOCK = new Object();

    public static void startFileWatcher() throws IOException {
        if (kitWatcherThread != null) {
            running = false;
            kitWatcherThread.interrupt();

            if (kitWatcher != null) {
                kitWatcher.close();
            }
        }

        Path kitsFolder = getInstance()
                .paths()
                .configDirectory()
                .resolve("starterkits")
                .resolve("kits");

        kitWatcher = FileSystems.getDefault().newWatchService();

        kitsFolder.register(
                kitWatcher,
                StandardWatchEventKinds.ENTRY_CREATE,
                StandardWatchEventKinds.ENTRY_MODIFY,
                StandardWatchEventKinds.ENTRY_DELETE
        );

        running = true;

        kitWatcherThread = new Thread(() -> {

            ScheduledExecutorService scheduler =
                    Executors.newSingleThreadScheduledExecutor();

            AtomicReference<ScheduledFuture<?>> pending =
                    new AtomicReference<>();

            try {

                while (running) {

                    WatchKey key = kitWatcher.take();

                    key.pollEvents();
                    key.reset();

                    // Ignore our own writes
                    if (isInternalWrite()) {
                        continue;
                    }

                    ScheduledFuture<?> old = pending.getAndSet(
                            scheduler.schedule(() -> {
                                if (!isInternalWrite()) {
                                    reload();
                                }
                            }, 300, TimeUnit.MILLISECONDS)
                    );

                    if (old != null) {
                        old.cancel(false);
                    }
                }

            } catch (InterruptedException ignored) {

            } finally {
                scheduler.shutdownNow();
            }

        }, "StarterKits File Watcher");

        kitWatcherThread.setDaemon(true);
        kitWatcherThread.start();
    }

    private static void reload() {
        synchronized (RELOAD_LOCK) {
            getInstance().getKitManager().reloadKitsFromConfigFolder();
            PlatformStarterKits.getInstance().getLogger().info("Kit config reloaded!");

            getInstance().server().ifPresent((server) -> server.executeOnServer(() -> {
                var kits = PlatformStarterKits.getInstance().getKitManager().getAllKits();
                for (PlatformPlayer player : server.getPlayers()) {
                    getInstance().network().sendToPlayer(player, new KitListPacket(kits.stream().toList()));
                }
                PlatformStarterKits.getInstance().getLogger().info("'Packeted' players'");
            }));
        }
    }

    public static PlatformItemStack makeKitSelectorItem(ResourceId item, String name, List<String> loreStrings, int maxUsages) throws PlatformItemFactory.InvalidItemException {
        PlatformItemStack stack = getInstance().getItemFactory().create(item);
        stack.setTooltipName(ComponentUtil.colorize(name));
        List<Component> loreComponents = new ArrayList<>(loreStrings.stream()
                .map(ComponentUtil::colorize)
                .toList());
        loreComponents.add(Component.empty());
        loreComponents.add(Component.text("§6Usages Left: " + maxUsages));
        stack.edit().addLore(loreComponents);
        stack.edit().customData((tag) -> {
            tag.putInt("MaxUses", maxUsages);
            tag.putInt("UsesLeft", maxUsages);
        });
        return stack;
    }
}
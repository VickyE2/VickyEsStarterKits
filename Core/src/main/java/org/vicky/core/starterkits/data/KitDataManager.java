package org.vicky.core.starterkits.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import org.vicky.core.starterkits.PlatformStarterKits;
import org.vicky.core.starterkits.data.gson.LocalDateTimeAdapter;
import org.vicky.core.starterkits.platform.JsonResourceLoader;
import org.vicky.core.starterkits.platform.ResourceId;
import org.vicky.core.starterkits.platform.item.PlatformItemFactory;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;
import org.vicky.core.starterkits.platform.item.data.SerializedItemStack;
import org.vicky.core.starterkits.platform.item.data.SerializedItemStackDeserializer;
import org.vicky.core.starterkits.platform.player.PlatformPlayer;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class KitDataManager implements JsonResourceLoader {

    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .registerTypeAdapter(Kit.class, new KitDeserializer())
            .registerTypeAdapter(SerializedItemStack.class, new SerializedItemStackDeserializer())
            .registerTypeAdapter(Kit.KitSlotable.class, new KitDeserializer.KitSlotableDeserializer())
            .setPrettyPrinting()
            .create();
    private static final Integer CURRENT_FORMAT = 2;

    private Map<String, Kit> kits = new HashMap<>();

    public KitDataManager() {
    }

    public void giveKitToPlayer(PlatformPlayer player, String kitName) throws PlatformItemFactory.InvalidItemException, PlatformItemFactory.ItemDeserializationException {
        Kit kit = kits.get(kitName);
        if (kit != null) {
            for (SerializedItemStack item : kit.items) {
                PlatformItemStack stack =
                        PlatformStarterKits.getInstance().getItemFactory().deserialize(item);
                player.giveItem(stack);
            }
            for (Kit.KitSlotable slotable : kit.slotables) {
                String[] parts = slotable.item.item().split(":");
                ResourceId itemId = new ResourceId(parts[0], parts[1]);
                int count = parts.length >= 3 ? Integer.parseInt(parts[2]) : 1;
                PlatformItemStack stack = PlatformStarterKits.getInstance().getItemFactory().deserialize(new SerializedItemStack(itemId.toString(), count, slotable.item.payload()));

                PlatformStarterKits.getInstance().getSlotHelper().giveToSlot(player, slotable.slot, stack);
            }
        } else {
            PlatformStarterKits.getInstance().getLogger().error("An unexpected error occurred. (packet contains unknown kits)");
        }
    }

    public Kit getRandomKit(PlatformPlayer player) {
        List<Kit> kits = getAllAvailableKitsFor(player); // filter by permission, usage etc
        if (kits.isEmpty()) return null;
        int totalWeight = kits.stream().mapToInt(k -> k.weight).sum();
        int roll = player.random().nextInt(totalWeight);
        int cumulative = 0;
        for (Kit kit : kits) {
            cumulative += kit.weight;
            if (roll < cumulative) {
                return kit;
            }
        }
        return kits.get(0);
    }

    private List<Kit> getAllAvailableKitsFor(PlatformPlayer player) {
        List<Kit> available = new ArrayList<>();
        for (var kit : kits.values()) {
            var claimed = player.getKitsStorage();
            if (kit.canClaimKit(player) && !claimed.hasClaimed(kit.name)) {
                available.add(kit);
            }
        }
        return available;
    }

    private static final AtomicInteger internalWrites = new AtomicInteger();

    private static void beginInternalWrite() {
        internalWrites.incrementAndGet();
    }

    private static void endInternalWrite() {
        internalWrites.decrementAndGet();
    }

    public static boolean isInternalWrite() {
        return internalWrites.get() > 0;
    }

    @Override
    public void reload(Map<ResourceId, JsonElement> jsonMap) {
        reloadKitsFromConfigFolder();
    }

    @Override
    public Gson getGson() {
        return GSON;
    }

    @Override
    public String name() {
        return "kits";
    }

    public Kit getKit(String name) {
        return kits.get(name);
    }

    public Collection<Kit> getAllKits() {
        return kits.values();
    }

    public void reloadKitsFromConfigFolder() {
        PlatformStarterKits.getInstance().server().ifPresent(server -> {
            Map<String, Kit> newKits = new HashMap<>();
            Map<Kit, Path> kitsToMigrate = new HashMap<>();

            Path kitsFolder = Paths.get(PlatformStarterKits.getInstance().paths().configDirectory().toString(), "starterkits", "kits");
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(kitsFolder, "*.json")) {
                for (Path entry : stream) {
                    try (Reader reader = Files.newBufferedReader(entry)) {
                        Kit kit = GSON.fromJson(reader, Kit.class);
                        if (kit != null && kit.name != null) {
                            if (kit.format == null || kit.format < CURRENT_FORMAT) {
                                kit.format = CURRENT_FORMAT;
                                kitsToMigrate.put(kit, entry);
                            }

                            newKits.put(kit.name, kit);
                        }
                    } catch (Exception e) {
                        PlatformStarterKits.getInstance().getLogger().error("Failed to load kit {}", entry.getFileName(), e);
                    }
                }
            } catch (IOException e) {
                PlatformStarterKits.getInstance().getLogger().error("Failed to read kits folder", e);
            }

            kits = newKits;
            for (var kit : kitsToMigrate.entrySet()) {
                try {
                    beginInternalWrite();
                    try {
                        var factory = PlatformStarterKits.getInstance().getItemFactory();
                        var copy = new ArrayList<>(kit.getKey().items);
                        var neww = new ArrayList<SerializedItemStack>();
                        for (var item : copy) {
                            var split = item.item().split(":");
                            if (split.length > 2) {
                                item = new SerializedItemStack(split[0] + ":" + split[1],
                                        Integer.parseInt(split[2]), item.format(),
                                        item.payload(), item.dataVersion());
                            }
                            neww.add(factory.serialize(factory.deserialize(item)));
                        }
                        kit.getKey().items = neww;

                        var copys = new ArrayList<>(kit.getKey().slotables);
                        var newws = new ArrayList<Kit.KitSlotable>();
                        for (var slotable : copys) {
                            var newSlotable = new Kit.KitSlotable();
                            newSlotable.slot = slotable.slot;
                            var targetItem = slotable.item;
                            var split = targetItem.item().split(":");
                            if (split.length > 2) {
                                targetItem = new SerializedItemStack(split[0] + ":" + split[1],
                                        Integer.parseInt(split[2]), targetItem.format(),
                                        targetItem.payload(), targetItem.dataVersion());
                            }
                            newSlotable.item = factory.serialize(factory.deserialize(targetItem));
                            newws.add(newSlotable);
                        }
                        kit.getKey().slotables = newws;

                        PlatformStarterKits.getInstance().getLogger().info("Attempting to 'DataFixerUp' a kit");
                        saveKitToDisk(kit.getKey(), kit.getValue());
                    } finally {
                        endInternalWrite();
                    }
                } catch (IOException | PlatformItemFactory.ItemDeserializationException e) {
                    PlatformStarterKits.getInstance().getLogger().error("Failed to save kit {}", kit.getKey().name, e);
                }
            }
            PlatformStarterKits.getInstance().getLogger().info("Reloaded {} kits from config folder!", kits.size());
        });
    }


    public static String cleanName(String in) {
        return in.replace("!@#$%^&*()-+={}[]\\;:'\",<>.?/", "")
                .toLowerCase()
                .replace(" ", "_")
                .trim();
    }

    public static void saveKitToDisk(Kit kit, Path path) throws IOException {
        // Use your Gson instance that has the LocalDateTime adapter registered!
        String jsonOutput = GSON.toJson(kit, Kit.class);

        File jsonKitFile = path.toFile();
        Files.writeString(jsonKitFile.toPath(), jsonOutput);
    }

    public static void saveKitToDisk(Kit kit) throws IOException {
        Path kitsFolder = PlatformStarterKits.getInstance()
                .paths()
                .configDirectory()
                .resolve("starterkits")
                .resolve("kits");

        if (!Files.exists(kitsFolder)) {
            Files.createDirectories(kitsFolder);
        }

        // Use your Gson instance that has the LocalDateTime adapter registered!
        String jsonOutput = GSON.toJson(kit, Kit.class);

        File jsonKitFile = new File(kitsFolder.toString(), cleanName(kit.name) + "_generated.json");
        Files.writeString(jsonKitFile.toPath(), jsonOutput);
    }
}

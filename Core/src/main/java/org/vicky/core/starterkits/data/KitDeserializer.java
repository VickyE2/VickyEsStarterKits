package org.vicky.core.starterkits.data;

import com.google.gson.*;
import org.vicky.core.starterkits.PlatformStarterKits;
import org.vicky.core.starterkits.platform.item.data.SerializedItemStack;

import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class KitDeserializer implements JsonDeserializer<Kit> {
    public static final boolean DEBUG = false; // I might add this to the configs instead...

    @Override
    public Kit deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        if (DEBUG) PlatformStarterKits.getInstance().getLogger().info("Deserializing Kit: {}", json);

        JsonObject obj = json.getAsJsonObject();
        Kit kit = new Kit();

        kit.name = obj.get("name").getAsString();
        if (DEBUG) PlatformStarterKits.getInstance().getLogger().info("Parsed name: {}", kit.name);

        kit.description = obj.get("description").getAsString();
        if (DEBUG) PlatformStarterKits.getInstance().getLogger().info("Parsed description: {}", kit.description);

        JsonElement createdAtEl = obj.get("createdAt");
        kit.createdAt = (createdAtEl == null || createdAtEl.isJsonNull())
                ? LocalDateTime.now()
                : context.deserialize(createdAtEl, LocalDateTime.now().getClass());
        if (DEBUG) PlatformStarterKits.getInstance().getLogger().info("Parsed createdAt: {}", kit.createdAt);

        kit.weight = obj.has("weight") ? obj.get("weight").getAsInt() : 1;
        if (DEBUG) PlatformStarterKits.getInstance().getLogger().info("Parsed weight: {}", kit.weight);

        JsonArray itemsArray = obj.has("items") ? obj.getAsJsonArray("items") : new JsonArray();
        if (DEBUG) PlatformStarterKits.getInstance().getLogger().info("Found {} items", itemsArray.size());

        List<SerializedItemStack> items = new ArrayList<>();
        for (JsonElement el : itemsArray) {
            SerializedItemStack item = context.deserialize(el, SerializedItemStack.class);
            if (DEBUG) PlatformStarterKits.getInstance().getLogger().info("Parsed KitItem: item={}, count={}, nbt={}",
                    item.item(), item.count(), item.payload());
            items.add(item);
        }
        kit.items = items;

        JsonArray slotablesArray = obj.has("slotables") ? obj.getAsJsonArray("slotables") : new JsonArray();
        if (DEBUG) PlatformStarterKits.getInstance().getLogger().info("Found {} slotables", itemsArray.size());

        List<Kit.KitSlotable> slotables = new ArrayList<>();
        for (JsonElement el : slotablesArray) {
            Kit.KitSlotable slotable = context.deserialize(el, Kit.KitSlotable.class);
            if (DEBUG)
                PlatformStarterKits.getInstance().getLogger().info("Parsed KitSlotable: item={}, slot={}, nbt={}",
                        slotable.item, slotable.slot);
            slotables.add(slotable);
        }
        kit.slotables = slotables;

        kit.textColor = obj.has("textColor") ? parseHexColor(obj.get("textColor").getAsString()) : 0xFFFFFFFF;
        if (DEBUG)
            PlatformStarterKits.getInstance().getLogger().info("Parsed textColor: 0x{}", String.format("%08X", kit.textColor));

        kit.descriptionColor = obj.has("descriptionColor") ? parseHexColor(obj.get("descriptionColor").getAsString()) : 0xFFFFFFFF;
        if (DEBUG)
            PlatformStarterKits.getInstance().getLogger().info("Parsed descriptionColor: 0x{}", String.format("%08X", kit.descriptionColor));

        JsonArray permissionsArray = obj.has("permissions") ? obj.getAsJsonArray("permissions") : new JsonArray();
        if (DEBUG) PlatformStarterKits.getInstance().getLogger().info("Found {} permissions", itemsArray.size());

        List<String> permissions = new ArrayList<>();
        for (JsonElement el : permissionsArray) {
            String perm = el.getAsString();
            if (DEBUG) PlatformStarterKits.getInstance().getLogger().info("Parsed Permission: name={}",
                    perm);
            permissions.add(perm);
        }
        kit.requiredPermissions = permissions;

        kit.format = obj.has("format") ? obj.get("format").getAsInt() : null;

        return kit;
    }

    public static int parseHexColor(String hex) {
        if (DEBUG) PlatformStarterKits.getInstance().getLogger().info("parseHexColor input: {}", hex);

        if (hex.startsWith("#")) hex = hex.substring(1);

        int rgb = Integer.parseInt(hex, 16);
        int colorWithAlpha = (0xFF << 24) | rgb;

        if (DEBUG) PlatformStarterKits.getInstance().getLogger().info("parseHexColor parsed: rgb=0x{}, final=0x{}",
                String.format("%06X", rgb), String.format("%08X", colorWithAlpha));

        return colorWithAlpha;
    }

    /**
     * Converts ARGB int color back to #RRGGBB string.
     * Always strips alpha (assumes it’s 0xFF).
     */
    public static String colorToHexString(int color) {
        String hex = String.format("#%06X", color & 0xFFFFFF);
        if (DEBUG) PlatformStarterKits.getInstance().getLogger().info("colorToHexString: input=0x{}, output={}",
                String.format("%08X", color), hex);
        return hex;
    }

    public static class KitSlotableDeserializer implements JsonDeserializer<Kit.KitSlotable> {
        @Override
        public Kit.KitSlotable deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            JsonObject obj = json.getAsJsonObject();
            Kit.KitSlotable kitSlotable = new Kit.KitSlotable();

            if (!obj.has("slot")) {
                throw new IllegalArgumentException("KitSlotable must specify a slot");
            }
            if (!obj.has("item")) {
                throw new IllegalArgumentException("KitSlotable must specify an item");
            }

            kitSlotable.slot = obj.get("slot").getAsString();
            JsonElement itemElement = obj.get("item");

            // Check if it's the old format (item is a raw string)
            if (itemElement.isJsonPrimitive() && itemElement.getAsJsonPrimitive().isString()) {
                String itemName = itemElement.getAsString();
                String nbt = obj.has("nbt") ? obj.get("nbt").getAsString() : null;

                // Automatically map old flat structure into the new SerializedItemStack record
                kitSlotable.item = new SerializedItemStack(itemName, null, nbt);
            }
            // Otherwise, handle the new format (item is a JSON object matching SerializedItemStack)
            else if (itemElement.isJsonObject()) {
                kitSlotable.item = context.deserialize(itemElement, SerializedItemStack.class);
            } else {
                throw new JsonParseException("Invalid 'item' field format in KitSlotable");
            }

            return kitSlotable;
        }
    }
}

package org.vicky.starterkits.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import org.vicky.core.starterkits.client.animations.Easing;
import org.vicky.core.starterkits.client.animations.SlideDirection;
import org.vicky.core.starterkits.data.Kit;
import org.vicky.core.starterkits.platform.item.data.SerializedItemStack;
import org.vicky.starterkits.client.gui.utils.AnimatedTooltip;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;

/**
 * Filterable, sortable and density-aware kit browser.
 * <p>
 * The backing list keeps the server-provided order so NEWEST/OLDEST still work
 * even when Kit does not expose a date field. When a common date field is found
 * (createdAt, creationDate, date, updatedAt), it is used automatically.
 */
@OnlyIn(Dist.CLIENT)
public class KitList extends ContainerObjectSelectionList<KitListEntry> {

    public enum ViewMode {
        DETAILS("Details", 1, 9, 76),
        COMPACT("Two per row", 2, 5, 68),
        GRID("Three per row", 3, 3, 62),
        ICONS("Icon grid", 10, 1, 54);

        public final String label;
        public final int columns;
        public final int visibleItems;
        public final int rowHeight;

        ViewMode(String label, int columns, int visibleItems, int rowHeight) {
            this.label = label;
            this.columns = columns;
            this.visibleItems = visibleItems;
            this.rowHeight = rowHeight;
        }

        public ViewMode next() {
            ViewMode[] values = values();
            return values[(ordinal() + 1) % values.length];
        }
    }

    public enum SortMode {
        NEWEST("Newest"),
        OLDEST("Oldest"),
        NAME_ASC("Name A-Z"),
        NAME_DESC("Name Z-A"),
        MOST_ITEMS("Most items"),
        FEWEST_ITEMS("Fewest items");

        public final String label;

        SortMode(String label) {
            this.label = label;
        }

        public SortMode next() {
            SortMode[] values = values();
            return values[(ordinal() + 1) % values.length];
        }
    }

    private final boolean allowSelection;
    private final List<Kit> allKits = new ArrayList<>();
    private final Map<Kit, Integer> sourceOrder = new IdentityHashMap<>();

    private String query = "";
    private ViewMode viewMode = ViewMode.COMPACT;
    private SortMode sortMode = SortMode.NEWEST;
    private Kit selectedKit;

    private final AnimatedTooltip itemTooltip;

    private final Minecraft mc = Minecraft.getInstance();

    public KitList(Minecraft mc, boolean allowSelection, int width, int height, int y, int slotHeight) {
        super(mc, width, height, y, slotHeight);
        this.allowSelection = allowSelection;

        itemTooltip = new AnimatedTooltip(
                Minecraft.getInstance(),
                new org.vicky.core.starterkits.client.animations.TooltipAnimationSpec(
                        200L,
                        150L,
                        14.0F,
                        SlideDirection.UP,
                        SlideDirection.DOWN,
                        Easing.EASE_OUT_CUBIC,
                        Easing.EASE_IN_CUBIC
                )
        );
    }

    public void setEntries(List<Kit> kits) {
        allKits.clear();
        sourceOrder.clear();

        if (kits != null) {
            for (int i = 0; i < kits.size(); i++) {
                Kit kit = kits.get(i);
                if (kit != null) {
                    allKits.add(kit);
                    sourceOrder.put(kit, i);
                }
            }
        }
        rebuildEntries();
    }

    public void setQuery(String query) {
        String normalized = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (!Objects.equals(this.query, normalized)) {
            this.query = normalized;
            rebuildEntries();
        }
    }

    public void setSortMode(SortMode sortMode) {
        if (sortMode != null && this.sortMode != sortMode) {
            this.sortMode = sortMode;
            rebuildEntries();
        }
    }

    public SortMode getSortMode() {
        return sortMode;
    }

    public void setViewMode(ViewMode viewMode) {
        if (viewMode != null && this.viewMode != viewMode) {
            this.viewMode = viewMode;
            rebuildEntries();
        }
    }

    public ViewMode getViewMode() {
        return viewMode;
    }

    public int getVisibleKitCount() {
        int count = 0;
        for (KitListEntry row : children()) {
            count += row.getKits().size();
        }
        return count;
    }

    public int getTotalKitCount() {
        return allKits.size();
    }

    @Nullable
    public Kit getSelectedKit() {
        return allowSelection ? selectedKit : null;
    }

    public boolean isSelected(Kit kit) {
        return allowSelection && selectedKit == kit;
    }

    public void selectKit(Kit kit) {
        if (allowSelection) {
            selectedKit = kit;
        }
    }

    public void tick() {
        for (KitListEntry entry : children()) {
            entry.tick();
        }
    }

    private void rebuildEntries() {
        double previousScroll = getScrollAmount();
        clearEntries();

        List<Kit> visible = allKits.stream()
                .filter(this::matchesQuery)
                .sorted(comparatorFor(sortMode))
                .toList();

        int columns = Math.max(1, getEffectiveColumns());
        for (int i = 0; i < visible.size(); i += columns) {
            int end = Math.min(i + columns, visible.size());
            addEntry(new KitListEntry(new ArrayList<>(visible.subList(i, end)), itemTooltip, this));
        }

        setScrollAmount(Math.clamp(getMaxScroll(), 0.0D, previousScroll));
    }

    private int getEffectiveColumns() {
        // Avoid microscopic cards on narrow GUI scales.
        int desired = viewMode.columns;
        int usableWidth = Math.max(1, width - 32);
        while (desired > 1 && usableWidth / desired < 118) {
            desired--;
        }
        return desired;
    }

    private boolean matchesQuery(Kit kit) {
        if (query.isEmpty()) {
            return true;
        }

        if (contains(kit.name, query) || contains(kit.description, query)) {
            return true;
        }

        for (SerializedItemStack item : kit.items) {
            if (contains(item.item(), query)) {
                return true;
            }
        }

        for (Kit.KitSlotable slotable : kit.slotables) {
            if (contains(slotable.item.item(), query) || contains(slotable.slot, query)) {
                return true;
            }
        }
        return false;
    }

    private static boolean contains(String text, String query) {
        return text != null && text.toLowerCase(Locale.ROOT).contains(query);
    }

    private Comparator<Kit> comparatorFor(SortMode mode) {
        Comparator<Kit> byName = Comparator.comparing(
                kit -> kit.name == null ? "" : kit.name,
                String.CASE_INSENSITIVE_ORDER
        );
        Comparator<Kit> byItems = Comparator.comparingInt(this::totalItems);
        Comparator<Kit> byDateOrOrder = Comparator
                .comparingLong(this::dateValue)
                .thenComparingInt(kit -> sourceOrder.getOrDefault(kit, 0));

        return switch (mode) {
            case OLDEST -> byDateOrOrder.thenComparing(byName);
            case NAME_ASC -> byName;
            case NAME_DESC -> byName.reversed();
            case MOST_ITEMS -> byItems.reversed().thenComparing(byName);
            case FEWEST_ITEMS -> byItems.thenComparing(byName);
            case NEWEST -> byDateOrOrder.reversed().thenComparing(byName);
        };
    }

    private int totalItems(Kit kit) {
        return kit.items.size() + kit.slotables.size();
    }

    private long dateValue(Kit kit) {
        if (kit.createdAt == null) return 0L;
        return convertDate(kit.createdAt);
    }


    @Override
    public void renderWidget(@NonNull GuiGraphics guiGraphics, int p_283242_, int p_282891_, float p_283683_) {
        itemTooltip.beginFrame();
        super.renderWidget(guiGraphics, p_283242_, p_282891_, p_283683_);
        itemTooltip.endFrame();

        itemTooltip.render(guiGraphics, mc.screen.width, mc.screen.height);
    }

    @Nullable
    private static Long convertDate(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value instanceof Instant instant) {
            return instant.toEpochMilli();
        }
        if (value instanceof LocalDateTime dateTime) {
            return dateTime.toInstant(ZoneOffset.UTC).toEpochMilli();
        }
        if (value instanceof LocalDate date) {
            return date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli();
        }
        return null;
    }

    @Override
    public int getRowLeft() {
        return 12;
    }

    @Override
    public int getRowWidth() {
        return width - 24;
    }

    @Override
    protected int getScrollbarPosition() {
        return width - 8;
    }
}

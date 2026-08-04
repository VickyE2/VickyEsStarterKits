package org.vicky.starterkits.client.gui.widgets;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Consumer;

/**
 * Displays every registered item in a searchable, scrollable grid.
 * <p>
 * The selected item is returned as a copied ItemStack through the callback.
 */
public final class ItemBrowserWidget extends AbstractWidget {

    private static final int SLOT_SIZE = 18;
    private static final int ITEM_SIZE = 16;
    private static final int SEARCH_HEIGHT = 20;
    private static final int SEARCH_GRID_GAP = 4;

    private static final int SLOT_BACKGROUND = 0xFF444444;
    private static final int SLOT_HOVERED = 0xFF777777;
    private static final int SLOT_SELECTED = 0xFFB89436;
    private static final int EMPTY_BACKGROUND = 0xFF222222;

    private final Minecraft minecraft;
    private final ItemRenderer itemRenderer;
    private final HintEditBox searchBox;
    private final Consumer<ItemStack> onItemSelected;

    private final List<ItemEntry> allItems = new ArrayList<>();
    private final List<ItemEntry> filteredItems = new ArrayList<>();

    private final int columns;
    private final int visibleRows;

    private int scrollRow;
    private ItemStack selectedStack = ItemStack.EMPTY;

    public ItemBrowserWidget(
            int x,
            int y,
            int width,
            int height,
            Consumer<ItemStack> onItemSelected
    ) {
        super(
                x,
                y,
                width,
                height,
                TextComponent.EMPTY
        );

        this.minecraft = Minecraft.getInstance();
        this.itemRenderer = minecraft.getItemRenderer();
        this.onItemSelected = onItemSelected;

        this.columns = Math.max(1, width / SLOT_SIZE);

        int gridHeight =
                height - SEARCH_HEIGHT - SEARCH_GRID_GAP;

        this.visibleRows =
                Math.max(1, gridHeight / SLOT_SIZE);

        this.searchBox = new HintEditBox(
                minecraft.font,
                x,
                y,
                width,
                SEARCH_HEIGHT,
                new TranslatableComponent("translations.gui.item_edit.field.search_box"),
                new TranslatableComponent("translations.gui.item_edit.field.search_box.hint")
        );

        searchBox.setHint(
                new TranslatableComponent("translations.gui.item_edit.field.search_box.hint")
        );

        searchBox.setResponder(this::filterItems);

        loadItems();
        filterItems("");
    }

    /**
     * Loads all registered items once.
     */
    private void loadItems() {
        allItems.clear();

        for (Item item : ForgeRegistries.ITEMS.getValues()) {
            if (item == Items.AIR) {
                continue;
            }

            ResourceLocation registryName =
                    ForgeRegistries.ITEMS.getKey(item);

            if (registryName == null) {
                continue;
            }

            ItemStack stack = item.getDefaultInstance();

            if (stack.isEmpty()) {
                continue;
            }

            String displayName =
                    stack.getHoverName()
                            .getString()
                            .toLowerCase(Locale.ROOT);

            String registryId =
                    registryName.toString()
                            .toLowerCase(Locale.ROOT);

            allItems.add(
                    new ItemEntry(
                            stack,
                            displayName,
                            registryId
                    )
            );
        }

        allItems.sort(
                Comparator.comparing(ItemEntry::registryId)
        );
    }

    /**
     * Filters by either translated display name or registry ID.
     * <p>
     * Examples:
     * - diamond
     * - minecraft:diamond
     * - sword
     */
    private void filterItems(String query) {
        String normalized =
                query == null
                        ? ""
                        : query.trim()
                          .toLowerCase(Locale.ROOT);

        filteredItems.clear();

        if (normalized.isEmpty()) {
            filteredItems.addAll(allItems);
        } else {
            for (ItemEntry entry : allItems) {
                if (entry.displayName().contains(normalized)
                        || entry.registryId().contains(normalized)) {

                    filteredItems.add(entry);
                }
            }
        }

        scrollRow = 0;
    }

    @Override
    public void render(
            @NotNull PoseStack poseStack,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        searchBox.render(
                poseStack,
                mouseX,
                mouseY,
                partialTick
        );

        renderItemGrid(
                poseStack,
                mouseX,
                mouseY
        );
    }

    private void renderItemGrid(
            PoseStack poseStack,
            int mouseX,
            int mouseY
    ) {
        int gridX = x;
        int gridY = y + SEARCH_HEIGHT + SEARCH_GRID_GAP;

        ItemStack hoveredStack = ItemStack.EMPTY;

        int firstIndex = scrollRow * columns;
        int visibleSlotCount = visibleRows * columns;

        for (int visibleIndex = 0;
             visibleIndex < visibleSlotCount;
             visibleIndex++) {

            int itemIndex = firstIndex + visibleIndex;

            int row = visibleIndex / columns;
            int column = visibleIndex % columns;

            int slotX = gridX + column * SLOT_SIZE;
            int slotY = gridY + row * SLOT_SIZE;

            boolean hovered = isInsideSlot(
                    mouseX,
                    mouseY,
                    slotX,
                    slotY
            );

            if (itemIndex >= filteredItems.size()) {
                fill(
                        poseStack,
                        slotX,
                        slotY,
                        slotX + SLOT_SIZE,
                        slotY + SLOT_SIZE,
                        EMPTY_BACKGROUND
                );

                continue;
            }

            ItemStack stack =
                    filteredItems.get(itemIndex).stack();

            boolean selected =
                    !selectedStack.isEmpty()
                            && ItemStack.isSame(
                            stack,
                            selectedStack
                    );

            int background;

            if (selected) {
                background = SLOT_SELECTED;
            } else if (hovered) {
                background = SLOT_HOVERED;
            } else {
                background = SLOT_BACKGROUND;
            }

            fill(
                    poseStack,
                    slotX,
                    slotY,
                    slotX + SLOT_SIZE,
                    slotY + SLOT_SIZE,
                    background
            );

            itemRenderer.renderAndDecorateItem(
                    stack,
                    slotX + 1,
                    slotY + 1
            );

            itemRenderer.renderGuiItemDecorations(
                    minecraft.font,
                    stack,
                    slotX + 1,
                    slotY + 1
            );

            if (hovered) {
                hoveredStack = stack;
            }
        }

        renderScrollbar(poseStack, gridY);

        if (!hoveredStack.isEmpty()
                && minecraft.screen != null) {

            minecraft.screen.renderTooltip(
                    poseStack,
                    minecraft.screen.getTooltipFromItem(
                            hoveredStack
                    ),
                    Optional.empty(),
                    mouseX,
                    mouseY
            );
        }
    }

    private void renderScrollbar(
            PoseStack poseStack,
            int gridY
    ) {
        int totalRows = getTotalRows();

        if (totalRows <= visibleRows) {
            return;
        }

        int scrollbarX = x + width - 3;
        int scrollbarHeight = visibleRows * SLOT_SIZE;

        fill(
                poseStack,
                scrollbarX,
                gridY,
                scrollbarX + 3,
                gridY + scrollbarHeight,
                0xFF222222
        );

        int thumbHeight = Math.max(
                8,
                scrollbarHeight * visibleRows / totalRows
        );

        int maximumScroll = getMaximumScrollRow();
        int availableTravel =
                scrollbarHeight - thumbHeight;

        int thumbOffset =
                maximumScroll == 0
                        ? 0
                        : availableTravel * scrollRow
                          / maximumScroll;

        fill(
                poseStack,
                scrollbarX,
                gridY + thumbOffset,
                scrollbarX + 3,
                gridY + thumbOffset + thumbHeight,
                0xFFAAAAAA
        );
    }

    @Override
    public boolean mouseClicked(
            double mouseX,
            double mouseY,
            int button
    ) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            player.playSound(SoundEvents.UI_BUTTON_CLICK, 0.25F, 1.0F);
        }

        if (searchBox.mouseClicked(
                mouseX,
                mouseY,
                button
        )) {
            setFocused(true);
            return true;
        }

        searchBox.setFocus(false);

        if (button != 0) {
            return false;
        }

        int gridY =
                y + SEARCH_HEIGHT + SEARCH_GRID_GAP;

        if (!isInsideGrid(mouseX, mouseY, gridY)) {
            return false;
        }

        int column =
                (int) (mouseX - x) / SLOT_SIZE;

        int row =
                (int) (mouseY - gridY) / SLOT_SIZE;

        if (column < 0
                || column >= columns
                || row < 0
                || row >= visibleRows) {

            return false;
        }

        int itemIndex =
                scrollRow * columns
                        + row * columns
                        + column;

        if (itemIndex < 0
                || itemIndex >= filteredItems.size()) {

            return false;
        }

        ItemStack clicked =
                filteredItems
                        .get(itemIndex)
                        .stack()
                        .copy();

        selectedStack = clicked.copy();

        if (onItemSelected != null) {
            onItemSelected.accept(clicked);
        }

        return true;
    }

    @Override
    public boolean mouseScrolled(
            double mouseX,
            double mouseY,
            double amount
    ) {
        int gridY =
                y + SEARCH_HEIGHT + SEARCH_GRID_GAP;

        if (!isInsideGrid(mouseX, mouseY, gridY)) {
            return false;
        }

        if (amount > 0) {
            scrollRow--;
        } else if (amount < 0) {
            scrollRow++;
        }

        scrollRow = Math.max(
                0,
                Math.min(
                        scrollRow,
                        getMaximumScrollRow()
                )
        );

        return true;
    }

    @Override
    public boolean keyPressed(
            int keyCode,
            int scanCode,
            int modifiers
    ) {
        if (searchBox.keyPressed(
                keyCode,
                scanCode,
                modifiers
        )) {
            return true;
        }

        return super.keyPressed(
                keyCode,
                scanCode,
                modifiers
        );
    }

    @Override
    public boolean charTyped(
            char codePoint,
            int modifiers
    ) {
        if (searchBox.charTyped(
                codePoint,
                modifiers
        )) {
            return true;
        }

        return super.charTyped(
                codePoint,
                modifiers
        );
    }

    public void tick() {
        searchBox.tick();
    }

    public ItemStack getSelectedStack() {
        return selectedStack.copy();
    }

    public void clearSelection() {
        selectedStack = ItemStack.EMPTY;
    }

    public void refreshItems() {
        loadItems();
        filterItems(searchBox.getValue());
    }

    public EditBox getSearchBox() {
        return searchBox;
    }

    private int getTotalRows() {
        return (filteredItems.size() + columns - 1)
                / columns;
    }

    private int getMaximumScrollRow() {
        return Math.max(
                0,
                getTotalRows() - visibleRows
        );
    }

    private boolean isInsideGrid(
            double mouseX,
            double mouseY,
            int gridY
    ) {
        return mouseX >= x
                && mouseX < x + columns * SLOT_SIZE
                && mouseY >= gridY
                && mouseY < gridY
                + visibleRows * SLOT_SIZE;
    }

    private static boolean isInsideSlot(
            double mouseX,
            double mouseY,
            int slotX,
            int slotY
    ) {
        return mouseX >= slotX
                && mouseX < slotX + SLOT_SIZE
                && mouseY >= slotY
                && mouseY < slotY + SLOT_SIZE;
    }

    @Override
    public void updateNarration(
            @NotNull NarrationElementOutput output
    ) {
        // Narration can be added later.
    }

    private record ItemEntry(
            ItemStack stack,
            String displayName,
            String registryId
    ) {
    }
}
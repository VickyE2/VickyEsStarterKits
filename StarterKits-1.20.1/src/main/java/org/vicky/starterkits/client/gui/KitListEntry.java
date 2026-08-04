package org.vicky.starterkits.client.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.vicky.core.starterkits.client.ComponentUtil;
import org.vicky.core.starterkits.data.Kit;
import org.vicky.core.starterkits.platform.item.data.SerializedItemStack;
import org.vicky.starterkits.client.gui.utils.AnimatedTooltip;
import org.vicky.starterkits.client.gui.utils.ItemTooltipResult;
import org.vicky.starterkits.config.PlatformStarterKitsConfig;
import org.vicky.starterkits.platform.ForgeClient;
import org.vicky.starterkits.platform.ForgeHacks;
import org.vicky.starterkits.platform.ForgePlayer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static net.minecraft.client.gui.screens.Screen.getTooltipFromItem;

/**
 * One visual row containing one or more kit cards.
 */
public class KitListEntry extends ContainerObjectSelectionList.Entry<KitListEntry> {
    private static final int CARD_GAP = 6;
    private static final int CARD_PADDING = 8;

    private final List<Kit> kits;
    private final KitList list;
    private final ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
    private final AnimatedTooltip itemTooltip;

    private int lastX;
    private int lastY;
    private int lastWidth;
    private int lastHeight;
    private int blinkTicksRemaining;
    private Kit blinkingKit;
    private boolean denialSoundPlayed;

    public KitListEntry(List<Kit> kits, AnimatedTooltip itemTooltip, KitList list) {
        this.kits = kits;
        this.list = list;

        this.itemTooltip = itemTooltip;
    }

    public List<Kit> getKits() {
        return Collections.unmodifiableList(kits);
    }

    private final Minecraft mc = Minecraft.getInstance();

    @Override
    public void render(@NonNull GuiGraphics poseStack, int index, int y, int x, int width, int height,
                       int mouseX, int mouseY, boolean hovered, float partialTicks) {
        lastX = x;
        lastY = y;
        lastWidth = width;
        lastHeight = height;

        int columns = Math.max(1, kits.size());
        int cardWidth = Math.max(1, (width - CARD_GAP * (columns - 1)) / columns);

        ItemTooltipResult hoveredItemTooltip = null;

        for (int i = 0; i < kits.size(); i++) {
            int cardX = x + i * (cardWidth + CARD_GAP);
            int actualWidth = i == kits.size() - 1 ? x + width - cardX : cardWidth;
            boolean cardHovered = mouseX >= cardX && mouseX < cardX + actualWidth
                    && mouseY >= y + 2 && mouseY < y + height - 2;

            var result = renderCard(mc, poseStack, kits.get(i), cardX, y + 2, actualWidth, height - 4,
                    mouseX, mouseY, cardHovered);

            if (result != null) {
                hoveredItemTooltip = result;
            }
        }

        if (hoveredItemTooltip != null) {
            itemTooltip.request(
                    hoveredItemTooltip.lines(),
                    hoveredItemTooltip.x(),
                    hoveredItemTooltip.y()
            );
        }
    }

    private ItemTooltipResult renderCard(Minecraft mc, GuiGraphics poseStack, Kit kit, int x, int y, int width, int height,
                                         int mouseX, int mouseY, boolean hovered) {
        boolean selected = list.isSelected(kit);
        boolean itemHovered = false;
        boolean claimed = ForgeClient.INSTANCE.getClaimedKitsManager().isClaimed(kit.name) &&
                !ForgeClient.INSTANCE.getConfigHolder().allowInfiniteKits;
        boolean permitted = mc.player != null && kit.canClaimKit(new ForgePlayer(mc.player));
        boolean blinking = blinkingKit == kit && blinkTicksRemaining > 0 && (blinkTicksRemaining / 3) % 2 == 0;

        int background = blinking ? 0xB04A1717
                : (!permitted || claimed) ? 0xFF77170e
                  : selected ? 0xD0224937
                    : hovered ? 0xD02B3039
                      : 0xC81C2027;
        int border = blinking ? 0xFFFF6868
                : selected ? 0xFF65D99A
                  : hovered ? 0xFF697483
                    : 0xFF3A414C;

        poseStack.fill(x, y, x + width, y + height, background);
        drawBorder(poseStack, x, y, width, height, border);

        if (selected) {
            poseStack.fill(x, y, x + 3, y + height, 0xFF65D99A);
        }

        int textX = x + CARD_PADDING + (selected ? 2 : 0);
        int textY = y + 7;
        String name = trim(mc, kit.name, Math.max(20, width - CARD_PADDING * 2 - 28));
        poseStack.drawString(Minecraft.getInstance().font, name, textX, textY, kit.textColor | 0xFF000000);

        String countLabel = String.valueOf(kit.items.size() + kit.slotables.size());
        poseStack.drawString(Minecraft.getInstance().font, countLabel, x + width - CARD_PADDING - mc.font.width(countLabel), textY, 0xFF9CA8B8);

        if (list.getViewMode() != KitList.ViewMode.ICONS) {
            String description = trim(mc, kit.description, Math.max(20, width - CARD_PADDING * 2));
            poseStack.drawString(Minecraft.getInstance().font, description, textX, textY + 11, kit.descriptionColor | 0xFF000000);
        }

        int iconY = list.getViewMode() == KitList.ViewMode.ICONS ? y + 27 : y + 35;
        int iconX = textX;
        int maxIcons = Math.max(1, Math.min(list.getViewMode().visibleItems,
                Math.max(1, (width - CARD_PADDING * 2) / 18)));

        List<PreviewItem> previews = createPreviews(kit);
        int shown = Math.min(maxIcons, previews.size());

        ItemTooltipResult result = null;

        for (int i = 0; i < shown; i++) {
            PreviewItem preview = previews.get(i);
            poseStack.renderItem(preview.stack, iconX, iconY);
            poseStack.renderItemDecorations(mc.font, preview.stack, iconX, iconY);

            if (mouseX >= iconX && mouseX < iconX + 16 && mouseY >= iconY && mouseY < iconY + 16) {
                itemHovered = true;

                List<Component> tooltip =
                        new ArrayList<>(getTooltipFromItem(mc, preview.stack));

                if (preview.slot != null) {
                    tooltip.add(Component.empty());

                    tooltip.add(Component.literal(
                            "Equipped in the " + preview.slot + " slot"
                    ).withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC));
                }

                result = new ItemTooltipResult(
                        tooltip,
                        mouseX + 12,
                        mouseY - 8
                );
            }
            iconX += 18;
        }

        int remaining = previews.size() - shown;
        if (remaining > 0 && width >= 72) {
            poseStack.drawString(Minecraft.getInstance().font, "+" + remaining, iconX + 1, iconY + 5, 0xFFB9C2CE);
        }

        if (hovered && (!permitted || claimed) && !itemHovered) {
            String message = claimed
                    ? "§cYou have already claimed this kit."
                    : "§6You don't have sufficient permissions for this kit.";
            poseStack.renderTooltip(
                    Minecraft.getInstance().font,
                    List.of(ForgeHacks.component(ComponentUtil.colorize(message))),
                    Optional.empty(),
                    mouseX,
                    mouseY
            );
        }

        return result;
    }

    private List<PreviewItem> createPreviews(Kit kit) {
        List<PreviewItem> previews = new ArrayList<>();

        for (SerializedItemStack kitItem : kit.items) {
            ItemStack stack = createStack(kitItem.item(), kitItem.count(), kitItem.payload());
            if (!stack.isEmpty()) {
                previews.add(new PreviewItem(stack, null));
            }
        }

        for (Kit.KitSlotable slotable : kit.slotables) {
            ItemStack stack = createStack(slotable.item.item(), slotable.item.count(), slotable.item.payload());
            if (!stack.isEmpty()) {
                previews.add(new PreviewItem(stack, slotable.slot));
            }
        }
        return previews;
    }

    private ItemStack createStack(String id, int count, String nbt) {
        try {
            ResourceLocation location = ResourceLocation.parse(id);
            Item item = ForgeRegistries.ITEMS.getValue(location);
            if (item == null) {
                return ItemStack.EMPTY;
            }

            ItemStack stack = new ItemStack(item, Math.max(1, count));
            if (nbt != null && !nbt.isBlank()) {
                stack.setTag(TagParser.parseTag(nbt));
            }
            return stack;
        } catch (Exception ignored) {
            return ItemStack.EMPTY;
        }
    }

    private ParsedItem parseSlotableId(String raw) {
        if (raw == null || raw.isBlank()) {
            return new ParsedItem("minecraft:air", 1);
        }

        String[] parts = raw.split(":");
        if (parts.length < 2) {
            return new ParsedItem(raw, 1);
        }

        int count = 1;
        if (parts.length >= 3) {
            try {
                count = Integer.parseInt(parts[parts.length - 1]);
            } catch (NumberFormatException ignored) {
            }
        }
        return new ParsedItem(parts[0] + ":" + parts[1], count);
    }

    private void renderTooltipInsideScreen(GuiGraphics poseStack,
                                           List<net.minecraft.network.chat.Component> tooltips,
                                           int mouseX, int mouseY) {
        Minecraft mc = Minecraft.getInstance();
        int tooltipWidth = tooltips.stream().mapToInt(mc.font::width).max().orElse(0) + 8;
        int tooltipHeight = tooltips.size() * 10;
        int x = Math.min(mouseX, mc.getWindow().getGuiScaledWidth() - tooltipWidth);
        int y = Math.min(mouseY, mc.getWindow().getGuiScaledHeight() - tooltipHeight);
        poseStack.renderTooltip(Minecraft.getInstance().font, tooltips, Optional.empty(), Math.max(0, x), Math.max(0, y));
    }

    private static String trim(Minecraft mc, String value, int maxWidth) {
        String safe = value == null ? "" : value;
        return mc.font.width(safe) <= maxWidth ? safe : mc.font.plainSubstrByWidth(safe, Math.max(0, maxWidth - 8)) + "…";
    }

    private static void drawBorder(GuiGraphics poseStack, int x, int y, int width, int height, int color) {
        poseStack.fill(x, y, x + width, y + 1, color);
        poseStack.fill(x, y + height - 1, x + width, y + height, color);
        poseStack.fill(x, y, x + 1, y + height, color);
        poseStack.fill(x + width - 1, y, x + width, y + height, color);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || !PlatformStarterKitsConfig.COMMON.kitIsSelectable.get()) {
            return false;
        }

        Kit clicked = kitAt(mouseX, mouseY);
        if (clicked == null) {
            return false;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return false;
        }

        boolean claimed = ForgeClient.INSTANCE.getClaimedKitsManager().isClaimed(clicked.name);
        boolean permitted = clicked.canClaimKit(new ForgePlayer(mc.player));
        if (claimed || !permitted) {
            blinkingKit = clicked;
            blinkTicksRemaining = 18;
            denialSoundPlayed = false;
        } else {
            list.selectKit(clicked);
        }
        return true;
    }

    private Kit kitAt(double mouseX, double mouseY) {
        if (mouseY < lastY || mouseY >= lastY + lastHeight || kits.isEmpty()) {
            return null;
        }

        int columns = kits.size();
        int cardWidth = Math.max(1, (lastWidth - CARD_GAP * (columns - 1)) / columns);
        for (int i = 0; i < kits.size(); i++) {
            int x = lastX + i * (cardWidth + CARD_GAP);
            int width = i == kits.size() - 1 ? lastX + lastWidth - x : cardWidth;
            if (mouseX >= x && mouseX < x + width) {
                return kits.get(i);
            }
        }
        return null;
    }

    public void tick() {
        if (blinkTicksRemaining > 0) {
            if (!denialSoundPlayed && Minecraft.getInstance().player != null) {
                Minecraft.getInstance().player.playSound(SoundEvents.NOTE_BLOCK_BASS.value(), 0.7F, 0.65F);
                denialSoundPlayed = true;
            }
            blinkTicksRemaining--;
            if (blinkTicksRemaining == 0) {
                blinkingKit = null;
            }
        }
    }

    @Override
    public @NotNull List<? extends GuiEventListener> children() {
        return Collections.emptyList();
    }

    @Override
    public @NotNull List<? extends NarratableEntry> narratables() {
        return Collections.emptyList();
    }

    private record PreviewItem(ItemStack stack, String slot) {
    }

    private record ParsedItem(String id, int count) {
    }
}

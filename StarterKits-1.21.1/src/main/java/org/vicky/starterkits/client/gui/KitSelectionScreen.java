package org.vicky.starterkits.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jspecify.annotations.NonNull;
import org.vicky.core.starterkits.client.ComponentUtil;
import org.vicky.core.starterkits.network.packets.ChooseKitPacket;
import org.vicky.core.starterkits.network.packets.RequestRandomKitPacket;
import org.vicky.starterkits.config.PlatformStarterKitsConfig;
import org.vicky.starterkits.platform.NeoForgeClient;
import org.vicky.starterkits.platform.NeoForgeHacks;

import java.util.List;
import java.util.Optional;

@OnlyIn(Dist.CLIENT)
public class KitSelectionScreen extends Screen {
    public static final boolean allowConfirmRollable =
            NeoForgeClient.INSTANCE.getConfigHolder().kitIsSelectable
                    && NeoForgeClient.INSTANCE.getConfigHolder().allowRollableKits;

    private static final int HEADER_HEIGHT = 66;
    private static final int FOOTER_HEIGHT = 38;

    private KitList kitList;
    private EditBox searchBox;
    private Button sortButton;
    private Button viewButton;
    private Button confirmButton;

    private KitList.SortMode sortMode = PlatformStarterKitsConfig.ClientConfig.SORT_MODE.get();
    private KitList.ViewMode viewMode = PlatformStarterKitsConfig.ClientConfig.VIEW_MODE.get();

    public KitSelectionScreen() {
        super(NeoForgeHacks.component(ComponentUtil.createTranslated("translations.gui.title.selection")));
    }

    @Override
    protected void init() {
        clearWidgets();

        int horizontalPadding = Math.max(12, Math.min(24, width / 30));
        int toolbarY = 32;
        int controlHeight = 20;
        int availableWidth = width - horizontalPadding * 2;
        int viewWidth = Math.min(112, Math.max(90, availableWidth / 5));
        int searchWidth = Math.max(90, availableWidth - viewWidth - viewWidth - 12);

        searchBox = new EditBox(
                font,
                horizontalPadding,
                toolbarY,
                searchWidth,
                controlHeight,
                NeoForgeHacks.component(ComponentUtil.createTranslated("translations.gui.button.search"))
        );
        searchBox.setHint(NeoForgeHacks.component(ComponentUtil.createTranslated("translations.gui.button.search.hint")));
        searchBox.setMaxLength(96);
        addRenderableWidget(searchBox);

        sortButton = addRenderableWidget(new Button.Builder(
                sortLabel(),
                button -> {
                    sortMode = sortMode.next();
                    kitList.setSortMode(sortMode);
                    PlatformStarterKitsConfig.ClientConfig.SORT_MODE.set(sortMode);
                    PlatformStarterKitsConfig.ClientConfig.SPEC.save();
                    button.setMessage(sortLabel());
                }
        ).bounds(
                horizontalPadding + searchWidth + 6,
                toolbarY,
                viewWidth,
                controlHeight
        ).build());

        viewButton = addRenderableWidget(new Button.Builder(
                viewLabel(),
                button -> {
                    viewMode = viewMode.next();
                    rebuildList();
                    PlatformStarterKitsConfig.ClientConfig.VIEW_MODE.set(viewMode);
                    PlatformStarterKitsConfig.ClientConfig.SPEC.save();
                    button.setMessage(viewLabel());
                }
        ).bounds(
                horizontalPadding + searchWidth + viewWidth + 12,
                toolbarY,
                viewWidth,
                controlHeight
        ).build());

        rebuildList();

        int buttonY = height - 29;
        int confirmWidth = 116;
        int confirmX = width / 2 - confirmWidth / 2;

        if (allowConfirmRollable && NeoForgeClient.INSTANCE.getConfigHolder().kitIsSelectable) {
            confirmX -= 14;
            addRenderableWidget(new Button.Builder(
                    NeoForgeHacks.component(ComponentUtil.createTranslated("↻")),
                    button -> requestRandomSelection()
            ).bounds(
                    confirmX + confirmWidth + 6,
                    buttonY,
                    24,
                    20
            ).build());
        }

        confirmButton = addRenderableWidget(new Button.Builder(
                NeoForgeClient.INSTANCE.getConfigHolder().kitIsSelectable
                        ? NeoForgeHacks.component(ComponentUtil.createTranslated("translations.gui.button.confirm.a"))
                        : NeoForgeHacks.component(ComponentUtil.createTranslated("translations.gui.button.confirm.b")),
                button -> {
                    if (NeoForgeClient.INSTANCE.getConfigHolder().kitIsSelectable) {
                        confirmSelection();
                    } else {
                        requestRandomSelection();
                    }
                }
        ).bounds(
                confirmX,
                buttonY,
                confirmWidth,
                20
        ).build());

        addRenderableWidget(new Button.Builder(
                NeoForgeHacks.component(ComponentUtil.createTranslated("×")),
                button -> onClose()
        )
                .bounds(
                        width - horizontalPadding - 24,
                        8,
                        24,
                        20
                ).build());
    }

    private void rebuildList() {
        String query = searchBox == null ? "" : searchBox.getValue();
        if (kitList != null) {
            removeWidget(kitList);
        }

        kitList = new KitList(
                Minecraft.getInstance(),
                true,
                width,
                height,
                HEADER_HEIGHT,
                viewMode.rowHeight
        );
        kitList.setViewMode(viewMode);
        kitList.setSortMode(sortMode);
        kitList.setEntries(NeoForgeClient.INSTANCE.getKitManager().getKits());
        kitList.setQuery(query);
        addRenderableWidget(kitList);

        if (searchBox != null) {
            searchBox.setResponder(kitList::setQuery);
        }
    }

    private net.minecraft.network.chat.Component sortLabel() {
        return NeoForgeHacks.component(ComponentUtil.createTranslated("translations.gui.label.sort", sortMode.label));
    }

    private net.minecraft.network.chat.Component viewLabel() {
        return NeoForgeHacks.component(ComponentUtil.createTranslated("translations.gui.label.view", viewMode.label));
    }

    private void requestRandomSelection() {
        onClose();
        org.vicky.starterkits.network.PacketHandler.INSTANCE
                .sendToServer(new RequestRandomKitPacket());
    }

    private void confirmSelection() {
        var selected = kitList.getSelectedKit();
        if (selected == null) {
            return;
        }

        org.vicky.starterkits.network.PacketHandler.INSTANCE.sendToServer(
                new ChooseKitPacket(selected.name, true, false)
        );
        onClose();
    }

    @Override
    public void renderBackground(@NonNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        graphics.fill(0, 0, width, height, 0x5512151B);
        // graphics.fill(0, 0, width, HEADER_HEIGHT - 4, 0xE0181D25);
        // graphics.fill(0, height - FOOTER_HEIGHT, width, height, 0xE0181D25);
        // graphics.fill(0, HEADER_HEIGHT - 4, width, HEADER_HEIGHT - 3, 0xFF343C48);
        // graphics.fill(0, height - FOOTER_HEIGHT, width, height - FOOTER_HEIGHT + 1, 0xFF343C48);
    }

    @Override
    public void tick() {
        super.tick();
        if (kitList != null) {
            kitList.tick();
        }
    }

    @Override
    public void render(@NonNull GuiGraphics poseStack, int mouseX, int mouseY, float partialTicks) {
        renderBackground(poseStack, mouseX, mouseY, partialTicks);
        poseStack.drawString(font, title, 14, 12, 0xFFF4F7FA);

        if (kitList != null) {
            String resultText = kitList.getVisibleKitCount() + " of " + kitList.getTotalKitCount() + " kits";
            poseStack.drawString(font, resultText, 14, 56, 0xFF9CA8B8);
        }

        if (confirmButton != null) {
            confirmButton.active = !NeoForgeClient.INSTANCE.getConfigHolder().kitIsSelectable
                    || (kitList != null && kitList.getSelectedKit() != null);
        }

        super.render(poseStack, mouseX, mouseY, partialTicks);

        int randomX = width / 2 + 44;
        int randomY = height - 29;
        if (allowConfirmRollable
                && mouseX >= randomX && mouseX <= randomX + 24
                && mouseY >= randomY && mouseY <= randomY + 20) {
            poseStack.renderTooltip(
                    Minecraft.getInstance().font,
                    List.of(NeoForgeHacks.component(ComponentUtil.createTranslated("translations.gui.lore.random_kit"))),
                    Optional.empty(),
                    mouseX,
                    mouseY
            );
        }
    }
}

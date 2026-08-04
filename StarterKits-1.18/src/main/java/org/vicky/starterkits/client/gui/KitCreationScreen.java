package org.vicky.starterkits.client.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.vicky.core.starterkits.client.ComponentUtil;
import org.vicky.core.starterkits.network.packets.CreateKitPacket;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;
import org.vicky.starterkits.client.gui.widgets.ColorPickerWidget;
import org.vicky.starterkits.client.gui.widgets.ItemBrowserWidget;
import org.vicky.starterkits.client.gui.widgets.PlayerInventoryWidget;
import org.vicky.starterkits.client.gui.widgets.TintableEditBox;
import org.vicky.starterkits.commons.slotable_helpers.CuriosHelper;
import org.vicky.starterkits.network.PacketHandler;
import org.vicky.starterkits.platform.ForgeHacks;
import org.vicky.starterkits.platform.ForgeItemStack;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class KitCreationScreen extends Screen {
    private final Minecraft mc = Minecraft.getInstance();

    private static final List<net.minecraft.network.chat.Component> possibleSlotsExplanation = buildExplanation();

    private ItemStack inputStack = ItemStack.EMPTY;
    private final List<ItemStack> kitItems = new ArrayList<>();
    private final List<String> perms = new ArrayList<>();
    private final Map<ItemStack, String> slotables = new HashMap<>();
    private ColorPickerWidget nameColorPicker, descriptionColorPicker;

    private TintableEditBox nameField, descField, slotNameField, permissionField, weight;
    private ItemBrowserWidget itemBrowser;
    private int slotY;
    private long lastKitClickTime = 0L;
    private int lastKitClickIndex = -1;
    private int kitContainer = 0x44447777;
    private int slotableContainer = 0x44447777;

    public KitCreationScreen() {
        super(ForgeHacks.component(ComponentUtil.createTranslated("translations.gui.title.create")));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;

        int y = 20;
        int spacing = 10;

        nameField = new TintableEditBox(this.font, centerX - 140, y, 120, 20, ForgeHacks.component(ComponentUtil.createTranslated("translations.gui.button.kit_name")));
        nameField.setOnClick(() -> nameField.setCustomBorderColor(-1));
        this.addRenderableWidget(nameField);
        descField = new TintableEditBox(this.font, centerX + 20, y, 120, 20, ForgeHacks.component(ComponentUtil.createTranslated("translations.gui.button.description")));
        this.addRenderableWidget(descField);
        y += 20 + spacing;

        nameColorPicker = new ColorPickerWidget(centerX - 140, y, 105, (colorInt) -> nameField.setTextColor(colorInt));
        this.addRenderableWidget(nameColorPicker);
        descriptionColorPicker = new ColorPickerWidget(centerX + 20, y, 105, (colorInt) -> descField.setTextColor(colorInt));
        this.addRenderableWidget(descriptionColorPicker);
        y += 100 + spacing;  // adjust for color picker height

        itemBrowser = new ItemBrowserWidget(
                centerX - 140, y, 280, 170,
                clickedStack -> inputStack = clickedStack
        );
        this.addRenderableWidget(itemBrowser);

        permissionField = new TintableEditBox(this.font, 10, y, 130, 20, ForgeHacks.component(ComponentUtil.createTranslated("translations.gui.button.permission")));
        this.addRenderableWidget(permissionField);
        this.addRenderableWidget(new Button(permissionField.x + permissionField.getWidth() + 10, permissionField.y, 20, 20, ForgeHacks.component(ComponentUtil.createTranslated("+")), btn -> {
            if (!permissionField.getValue().isEmpty()) {
                perms.add(permissionField.getValue());
                permissionField.setValue("");
            }
        }));

        slotY = 4*18 + 30;

        int invX = this.width - 9*18 - 10;
        int invY = 10;

        this.addRenderableWidget(new PlayerInventoryWidget(invX, invY, clickedStack -> {
            itemBrowser.clearSelection();
            inputStack = clickedStack;
        }));
        slotNameField = new TintableEditBox(this.font, invX, 4 * 18 + 30, 9 * 18 - 67, 20, ForgeHacks.component(ComponentUtil.createTranslated("translations.gui.button.slot_name")));
        slotNameField.setTextColor(0xFF888888);
        this.addRenderableWidget(slotNameField);

        this.addRenderableWidget(new Button(width - 30, 4 * 18 + 30, 20, 20, ForgeHacks.component(ComponentUtil.createTranslated("+")), btn -> {
            if (!inputStack.isEmpty()) {
                if (!slotNameField.getValue().isEmpty()) {
                    slotables.put(inputStack.copy(), slotNameField.getValue());
                } else {
                    kitItems.add(inputStack.copy());
                }
                inputStack = ItemStack.EMPTY;
                itemBrowser.clearSelection();

                slotNameField.setValue("");
            }
        }));

        this.addRenderableWidget(new Button(width - 50, 4 * 18 + 30, 20, 20, ForgeHacks.component(ComponentUtil.createTranslated("✒️")), btn -> {
            if (!inputStack.isEmpty()) {
                Minecraft.getInstance().setScreen(
                        new ItemEditScreen(
                                this,
                                inputStack.copy(),
                                null,
                                editedStack -> inputStack = editedStack.copy(),
                                () -> Minecraft.getInstance()
                                        .setScreen(this)
                        )
                );
            }
        }));

        // Confirm button
        weight = new TintableEditBox(this.font, width - 9 * 18, height - 60, 9 * 18 - 10, 20, ForgeHacks.component(ComponentUtil.createTranslated("translations.gui.button.weight")));
        weight.setValue(String.valueOf(1));
        weight.setResponder(text -> {
            if (!text.matches("\\d*")) {
                weight.setValue(text.replaceAll("^\\d", ""));
            }
        });
        this.addRenderableWidget(weight);
        this.addRenderableWidget(new Button(width - 9 * 18, height - 30, 9 * 18 - 10, 20, ForgeHacks.component(ComponentUtil.createTranslated("translations.gui.button.confirm")), btn -> {
            confirmKit();
        }));
    }

    ScheduledExecutorService slotablesScheduler;
    AtomicInteger slotablesToggleCount;

    ScheduledExecutorService fieldScheduler;
    AtomicInteger fieldToggleCount;

    private void confirmKit() {
        String name = nameField.getValue().trim();
        String desc = descField.getValue().trim();
        if (name.isEmpty()) {
            int maxToggles = 6;

            if (fieldScheduler != null) fieldScheduler.shutdown();
            fieldScheduler = Executors.newSingleThreadScheduledExecutor();
            fieldToggleCount = new AtomicInteger(0);

            fieldScheduler.scheduleAtFixedRate(() -> {
                int currentCount = fieldToggleCount.incrementAndGet();

                if (currentCount % 2 == 0) {
                    nameField.setCustomBorderColor(-1);
                } else {
                    Minecraft.getInstance().player
                            .playSound(SoundEvents.NOTE_BLOCK_BASS, 1.0F, 0.5F);
                    nameField.setCustomBorderColor(0xFF4b0006);
                }

                if (currentCount >= maxToggles) {
                    nameField.setCustomBorderColor(-1);
                    fieldScheduler.shutdown();
                }
            }, 0, 100, TimeUnit.MILLISECONDS);
            return;
        }
        if (slotables.isEmpty() && kitItems.isEmpty()) {
            int maxToggles = 6;

            if (slotablesScheduler != null) slotablesScheduler.shutdown();
            slotablesScheduler = Executors.newSingleThreadScheduledExecutor();
            slotablesToggleCount = new AtomicInteger(0);

            slotablesScheduler.scheduleAtFixedRate(() -> {
                int currentCount = slotablesToggleCount.incrementAndGet();

                if (currentCount % 2 == 0) {
                    this.kitContainer = 0x44447777;
                    this.slotableContainer = 0x44447777;
                } else {
                    Minecraft.getInstance().player
                            .playSound(SoundEvents.NOTE_BLOCK_BASS, 1.0F, 0.5F);
                    this.kitContainer = 0x44772c2b;
                    this.slotableContainer = 0x44772c2b;
                }

                if (currentCount >= maxToggles) {
                    this.kitContainer = 0x44447777;
                    this.slotableContainer = 0x44447777;
                    slotablesScheduler.shutdown();
                }
            }, 0, 100, TimeUnit.MILLISECONDS);
            return;
        }
        CreateKitPacket packet = new CreateKitPacket(
                name, desc, kitItems.stream().map(ForgeItemStack::new).map(PlatformItemStack::cast).toList(),
                slotables.entrySet().stream().collect(Collectors.toMap(
                        (it) -> new ForgeItemStack(it.getKey()),
                        Map.Entry::getValue
                )), perms, nameColorPicker.getHex(), descriptionColorPicker.getHex(), Integer.parseInt(weight.getValue())
        );
        PacketHandler.INSTANCE.sendToServer(packet);
        this.onClose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // left click double-click detection for kitItems
        if (button == 0) {
            int idx = getKitItemIndexAt(mouseX, mouseY);
            if (idx != -1) {
                long now = System.currentTimeMillis();
                if (idx == lastKitClickIndex && (now - lastKitClickTime) <= 300) {
                    // double-click detected -> open editor for this kit item
                    ItemStack clicked = kitItems.get(idx);
                    Minecraft.getInstance().setScreen(new ItemEditScreen(this, clicked.copy(), null, (editedStack) -> {
                        kitItems.set(idx, editedStack.copy());
                    }, () -> {
                        Minecraft.getInstance().setScreen(this);
                    }));
                    lastKitClickIndex = -1;
                    lastKitClickTime = 0L;
                    return true;
                } else {
                    lastKitClickIndex = idx;
                    lastKitClickTime = now;
                }
            } else {
                // reset tracking if clicked outside
                lastKitClickIndex = -1;
                lastKitClickTime = 0L;
            }
        }

        int slotX = slotNameField.x + slotNameField.getWidth() + 5;
        if (button == 0 || button == 1) {
            if (!inputStack.isEmpty()) {
                // Check if mouse cursor is within the 16x16 slot bounds
                if (mouseX >= slotX && mouseX < slotX + 16 && mouseY >= slotY && mouseY < slotY + 16) {

                    // Clear the input stack
                    this.inputStack = ItemStack.EMPTY;
                    itemBrowser.clearSelection();

                    // Play vanilla inventory click sound (optional, nice feedback)
                    LocalPlayer player = Minecraft.getInstance().player;
                    if (player != null) {
                        player.playSound(SoundEvents.UI_BUTTON_CLICK, 0.25F, 1.0F);
                    }

                    return true; // Consume the click event so it doesn't propagate
                }
            }
        }

        int permission = getPermissionIndexAt(mouseX, mouseY);

        if (permission != -1) {
            perms.remove(permission);

            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null) {
                player.playSound(SoundEvents.UI_BUTTON_CLICK, 0.25F, 1.0F);
            }

            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean isHovered(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    private int getPermissionIndexAt(double mouseX, double mouseY) {
        int padding = 2;
        int lineHeight = this.font.lineHeight + 2;

        int startX = permissionField.x;
        int startY = permissionField.y + 30;

        int bgWidth = 160;

        for (int i = 0; i < perms.size(); i++) {
            int y = (startY + padding) + i * lineHeight;

            int xSize = 10;
            int xX = startX + bgWidth - xSize - 2;

            // only the red X is clickable
            if (mouseX >= xX &&
                    mouseX <= xX + xSize &&
                    mouseY >= y &&
                    mouseY <= y + lineHeight) {
                return i;
            }
        }

        return -1;
    }

    private long hoverTime = 0;
    private long lastRenderTime = System.currentTimeMillis();
    private float tooltipAlpha = 0.0f;

    @Override
    public void render(@NotNull PoseStack stack, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(stack);
        assert mc.screen != null;
        if (inputStack == null) inputStack = ItemStack.EMPTY;

        this.font.draw(stack, this.title, (float) this.width / 2, this.height - 10, 0xFFFFFF);
        this.font.draw(stack, ForgeHacks.component(ComponentUtil.createTranslated("translations.gui.field.kit_name")), nameField.x, nameField.y - 15, 0xFFFFFF);
        this.font.draw(stack, ForgeHacks.component(ComponentUtil.createTranslated("translations.gui.field.description")), descField.x, descField.y - 15, 0xFFFFFF);
        this.font.draw(stack, ForgeHacks.component(ComponentUtil.createTranslated("translations.gui.field.slot_name")), slotNameField.x, slotNameField.y - 15, 0xFFFFFF);
        this.font.draw(stack, ForgeHacks.component(ComponentUtil.createTranslated("translations.gui.field.permission_name")), permissionField.x, permissionField.y - 15, 0xFFFFFF);
        this.font.draw(stack, ForgeHacks.component(ComponentUtil.createTranslated("translations.gui.field.items_search")), itemBrowser.x, itemBrowser.y - 15, 0xFFFFFF);
        this.font.draw(stack, ForgeHacks.component(ComponentUtil.createTranslated("translations.gui.field.pull_weight")), weight.x, weight.y - 15, 0xFFFFFF);
        super.render(stack, mouseX, mouseY, partialTicks);
        int slotX = slotNameField.x + slotNameField.getWidth() + 5;
        fill(stack, slotX, 4*18 + 30, slotX + 20, 4*18 + 30 + 20, 0x44447777); // slot border

        int slotSize = 18;
        int padding = 4;
        int itemsPerRow = 9;
        int startX = 10;
        int startY = 10;
        int rows = (kitItems.size() + itemsPerRow - 1) / itemsPerRow;
        rows = Math.max(rows, 1);
        int bgWidth = itemsPerRow * slotSize + padding * 2;
        int bgHeight = rows * slotSize + padding * 2;
        fill(stack, startX - padding, startY - padding,
                startX - padding + bgWidth, startY - padding + bgHeight,
                kitContainer); // semi-transparent black
        for (int i = 0; i < kitItems.size(); i++) {
            int row = i / itemsPerRow;
            int col = i % itemsPerRow;
            int x = startX + col * slotSize;
            int y = startY + row * slotSize;

            ItemStack s = kitItems.get(i);
            itemRenderer.renderAndDecorateItem(s, x, y);

            // Fix your tooltip check Y to be y
            if (mouseX >= x && mouseX <= x + 16 && mouseY >= y && mouseY <= y + 16) {
                mc.screen.renderTooltip(stack, getTooltipFromItem(s), Optional.empty(), mouseX, mouseY);
            }
        }

        startX = width - 10 - 9*18;
        startY = 4*18 + 60;
        rows = (slotables.size() + itemsPerRow - 1) / itemsPerRow;
        rows = Math.max(rows, 1);
        bgWidth = itemsPerRow * slotSize + padding * 2;
        bgHeight = rows * slotSize + padding * 2;
        fill(stack, startX - padding, startY - padding,
                startX - padding + bgWidth, startY - padding + bgHeight,
                slotableContainer); // semi-transparent black
        for (int i = 0; i < slotables.size(); i++) {
            int row = i / itemsPerRow;
            int col = i % itemsPerRow;
            int x = startX + col * slotSize;
            int y = startY + row * slotSize;

            ItemStack s = slotables.keySet().stream().toList().get(i);
            itemRenderer.renderAndDecorateItem(s, x, y);
            var tooltip = getTooltipFromItem(s);
            tooltip.add(ForgeHacks.component(ComponentUtil.createTranslated("translations.gui.lore.placement", slotables.get(s))));
            if (mouseX >= x && mouseX <= x + 16 && mouseY >= y && mouseY <= y + 16) {
                mc.screen.renderTooltip(stack, tooltip, Optional.empty(), mouseX, mouseY);
            }
        }

        padding = 2;

        int lineHeight = this.font.lineHeight + 2;

        rows = Math.max(perms.size(), 1);
        bgWidth = 160; // Fixed width for the permission list
        bgHeight = rows * lineHeight + padding * 2;
        startX = permissionField.x;
        startY = permissionField.y + 30;

        fill(
                stack,
                startX,
                startY,
                startX + bgWidth,
                startY + bgHeight,
                0x88444444 // Semi-transparent dark gray
        );

        for (int i = 0; i < perms.size(); i++) {
            int y = (startY + padding) + i * lineHeight;

            boolean hovered =
                    mouseX >= startX &&
                            mouseX <= startX + bgWidth &&
                            mouseY >= y &&
                            mouseY <= y + lineHeight;
            if (hovered) {
                fill(stack,
                        startX,
                        y,
                        startX + bgWidth,
                        y + lineHeight,
                        0x55FFFFFF);

                int xSize = 10;
                int xX = startX + bgWidth - xSize - 2;

                font.draw(stack, "✖", xX, y, 0xFFFF5555);
            }

            this.font.draw(
                    stack,
                    perms.get(i),
                    startX + padding,
                    y,
                    0xFFFFFFFF
            );
        }

        long currentTime = System.currentTimeMillis();
        long delta = currentTime - this.lastRenderTime;
        this.lastRenderTime = currentTime;

        boolean isHovering = this.slotNameField.isMouseOver(mouseX, mouseY);

        // 2. Update timers and calculate Target Alpha
        if (isHovering) {
            this.hoverTime += delta;
            if (this.hoverTime >= 500) { // 500ms delay has passed
                // Fade In: Reaches full visibility (1.0f) in 150ms
                this.tooltipAlpha = Math.min(1.0f, this.tooltipAlpha + (delta / 150.0f));
            }
        } else {
            this.hoverTime = 0; // Mouse left, reset the delay timer
            // Fade Out: Reaches full transparency (0.0f) in 150ms
            this.tooltipAlpha = Math.max(0.0f, this.tooltipAlpha - (delta / 150.0f));
        }

        // 3. Render Tooltip with Alpha Blending
        if (this.tooltipAlpha > 0.0f) {
            // Tell OpenGL to allow transparency and set the global shader alpha
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, this.tooltipAlpha);

            // Render your tooltip at the mouse coordinates
            this.renderTooltip(
                    stack,
                    possibleSlotsExplanation,
                    Optional.empty(),
                    mouseX,
                    mouseY
            );

            // CRITICAL: Reset the shader color back to 100% opaque.
            // If you forget this, the entire rest of the game's UI will fade out too!
            com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }

        if (!inputStack.isEmpty()) {
            itemRenderer.renderAndDecorateItem(inputStack, slotX + 2, slotY + 2);
            if (mouseX >= slotX && mouseX <= slotX + 16 && mouseY >= slotY && mouseY <= slotY + 16) {
                mc.screen.renderTooltip(stack, mc.screen.getTooltipFromItem(inputStack), Optional.empty(), mouseX, mouseY);
            }
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (itemBrowser != null) {
            itemBrowser.tick();
        }
    }

    private int getKitItemIndexAt(double mouseX, double mouseY) {
        int slotSize = 18;
        int itemsPerRow = 9;
        int startX = 10;
        int startY = 10;

        // bounding box for kitItems grid
        int rows = (kitItems.size() + itemsPerRow - 1) / itemsPerRow;
        rows = Math.max(rows, 1);
        int bgWidth = itemsPerRow * slotSize;
        int bgHeight = rows * slotSize;

        if (mouseX < startX || mouseX > startX + bgWidth || mouseY < startY || mouseY > startY + bgHeight) {
            return -1;
        }

        int relX = (int) (mouseX - startX);
        int relY = (int) (mouseY - startY);
        int col = relX / slotSize;
        int row = relY / slotSize;
        int idx = row * itemsPerRow + col;
        return (idx >= 0 && idx < kitItems.size()) ? idx : -1;
    }

    // TODO
    private static List<net.minecraft.network.chat.Component> buildExplanation() {
        List<net.minecraft.network.chat.Component> lines = new ArrayList<>();

        lines.add(ForgeHacks.component(ComponentUtil
                .createTranslated("translations.gui.lore.slots_present").style(Style.style(TextColor.color(Color.ORANGE.getRGB())))));

        lines.add(net.minecraft.network.chat.TextComponent.EMPTY);
        lines.add(ForgeHacks.component(ComponentUtil.createTranslated("translations.gui.lore.vanilla")
                .style(Style.style(TextColor.color(Color.YELLOW.getRGB()), TextDecoration.BOLD, TextDecoration.ITALIC))));

        lines.add(new TextComponent("   \"head\", \"helmet\": ")
                .append(new TextComponent("Equips headgear/helmets. Replaces and returns any item currently worn in the head armor slot")));

        lines.add(new TextComponent("   \"chest\", \"chestplate\": ")
                .append(new TextComponent("Equips chestplates/elytras. Replaces and returns any item currently worn in the body armor slot")));

        lines.add(new TextComponent("   \"legs\", \"leggings\": ")
                .append(new TextComponent("Equips leggings/pants. Replaces and returns any item currently worn in the leg armor slot")));

        lines.add(new TextComponent("   \"feet\", \"boots\": ")
                .append(new TextComponent("Equips boots/footwear. Replaces and returns any item currently worn in the foot armor slot")));

        lines.add(new TextComponent("   \"offhand\": ")
                .append(new TextComponent("Equips items directly to the player's offhand (shield/secondary) slot, returning any existing offhand item")));

        lines.add(new TextComponent("   \"mainhand\", \"hand\": ")
                .append(new TextComponent("Places the item into the player's active main hand slot (returns previous item if present)")));

        if (CuriosHelper.isPresent()) {
            lines.add(TextComponent.EMPTY); // Empty line spacer
            lines.add(ForgeHacks.component(ComponentUtil.createTranslated("translations.gui.lore.curios")
                    .style(Style.style(TextColor.color(Color.YELLOW.getRGB()), TextDecoration.BOLD, TextDecoration.ITALIC))));

            if (!CuriosHelper.listAllSlots().isEmpty())
                for (var slot : CuriosHelper.listAllSlots()) {
                    lines.add(new TextComponent("   \"" + slot + "\": ")
                            .append(new TextComponent("Equips items into the Curios " + slot + " slot.")));
                }
            else lines.add(new TextComponent("No SLOTS found."));
        }

        return lines;
    }
}

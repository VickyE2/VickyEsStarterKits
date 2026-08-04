package org.vicky.starterkits.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.vicky.core.starterkits.client.ComponentUtil;
import org.vicky.starterkits.platform.ForgeHacks;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Editor for a single ItemStack.
 * <p>
 * The editor works on a copy of the original stack.
 * Saving passes the edited copy to onSave.
 * Cancelling returns to the previous screen without changing the original.
 */
public final class ItemEditScreen extends Screen {

    private static final int FIELD_HEIGHT = 20;
    private static final int LABEL_COLOR = 0xFFFFFFFF;
    private static final int ERROR_COLOR = 0xFFFF5555;
    private static final int SUCCESS_COLOR = 0xFF55FF55;

    private final Minecraft minecraft = Minecraft.getInstance();

    private final Screen parent;
    private final ItemStack originalStack;
    private final ItemStack editedStack;
    private final ItemStack postStack;

    private final Consumer<ItemStack> onSave;
    private final Runnable onCancel;

    private EditBox nameField;
    private EditBox countField;
    private EditBox damageField;
    private EditBox loreField;
    private EditBox rawNbtField;

    private final List<String> loreLines = new ArrayList<>();

    private boolean unbreakable;
    private boolean hideFlags;

    private Button unbreakableButton;
    private Button hideFlagsButton;

    private Component statusMessage = Component.empty();
    private int statusColor = LABEL_COLOR;

    private int loreStartX;
    private int loreStartY;
    private int loreWidth;
    private int loreLineHeight;

    public ItemEditScreen(
            Screen parent,
            ItemStack stack,
            Consumer<ItemStack> onSave,
            Runnable onCancel
    ) {
        super(Component.translatable("translations.gui.title.item_edit"));

        this.parent = parent;
        this.originalStack = stack.copy();
        this.editedStack = stack.copy();
        this.postStack = stack.copy();
        this.onSave = onSave;
        this.onCancel = onCancel;

        readStackData();
    }

    /**
     * Compatible constructor with the call pattern from your current screen.
     * <p>
     * The third argument is unused and can later become an editor context.
     */
    public ItemEditScreen(
            Screen parent,
            ItemStack stack,
            Object ignoredContext,
            Consumer<ItemStack> onSave,
            Runnable onCancel
    ) {
        this(parent, stack, onSave, onCancel);
    }

    @Override
    protected void init() {
        super.init();

        int centerX = width / 2;
        int leftX = centerX - 155;
        int rightX = centerX + 10;
        int fieldWidth = 145;

        int y = 35;

        nameField = new EditBox(
                font,
                leftX,
                y,
                fieldWidth,
                FIELD_HEIGHT,
                Component.translatable("translations.gui.field.item_edit.name")
        );

        nameField.setValue(
                editedStack.hasCustomHoverName()
                        ? editedStack.getHoverName().getString()
                        : ""
        );

        addRenderableWidget(nameField);

        countField = new EditBox(
                font,
                rightX,
                y,
                65,
                FIELD_HEIGHT,
                Component.translatable("translations.gui.field.item_edit.count")
        );

        countField.setValue(
                Integer.toString(editedStack.getCount())
        );

        countField.setResponder(value -> {
            sanitizeIntegerField(countField, value);
            applyPostFeatures();
        });

        addRenderableWidget(countField);

        damageField = new EditBox(
                font,
                rightX + 80,
                y,
                65,
                FIELD_HEIGHT,
                Component.translatable("translations.gui.field.item_edit.damage")
        );

        damageField.setValue(
                Integer.toString(editedStack.getDamageValue())
        );

        damageField.setResponder(value -> {
            sanitizeIntegerField(damageField, value);
            applyPostFeatures();
        });

        addRenderableWidget(damageField);

        y += 45;

        unbreakableButton = addRenderableWidget(
                new Button.Builder(
                        getUnbreakableButtonText(),
                        button -> {
                            unbreakable = !unbreakable;
                            button.setMessage(
                                    getUnbreakableButtonText()
                            );
                            applyPostFeatures();
                        }
                ).bounds(
                        leftX,
                        y,
                        fieldWidth,
                        FIELD_HEIGHT
                ).build()
        );

        hideFlagsButton = addRenderableWidget(
                new Button.Builder(
                        getHideFlagsButtonText(),
                        button -> {
                            hideFlags = !hideFlags;
                            button.setMessage(
                                    getHideFlagsButtonText()
                            );
                            applyPostFeatures();
                        }
                ).bounds(
                        rightX,
                        y,
                        fieldWidth,
                        FIELD_HEIGHT
                ).build()
        );

        y += 45;

        loreField = new EditBox(
                font,
                leftX,
                y,
                265,
                FIELD_HEIGHT,
                Component.translatable("translations.gui.field.item_edit.lore")
        );

        loreField.setHint(
                Component.translatable("translations.gui.field.item_edit.lore.hint")
        );

        addRenderableWidget(loreField);

        addRenderableWidget(
                new Button.Builder(
                        Component.literal("+"),
                        button -> {
                            addLoreLine();
                            applyPostFeatures();
                        }
                ).bounds(
                        leftX + 270,
                        y,
                        40,
                        FIELD_HEIGHT
                ).build()
        );

        loreStartX = leftX;
        loreStartY = y + 34;
        loreWidth = 310;
        loreLineHeight = font.lineHeight + 5;

        y = loreStartY + 95;

        rawNbtField = new EditBox(
                font,
                leftX,
                y,
                310,
                FIELD_HEIGHT,
                Component.translatable("translations.gui.field.item_edit.nbt")
        );

        rawNbtField.setMaxLength(32767);
        rawNbtField.setValue(getRawNbtText());

        addRenderableWidget(rawNbtField);

        int bottomY = height - 30;

        addRenderableWidget(
                new Button.Builder(
                        Component.translatable("translations.gui.button.item_edit.save"),
                        button -> saveChanges()
                ).bounds(
                        centerX - 155,
                        bottomY,
                        95,
                        FIELD_HEIGHT
                ).build()
        );

        addRenderableWidget(
                new Button.Builder(
                        Component.translatable("translations.gui.button.item_edit.reset"),
                        button -> resetChanges()
                ).bounds(
                        centerX - 50,
                        bottomY,
                        95,
                        FIELD_HEIGHT
                ).build()
        );

        addRenderableWidget(
                new Button.Builder(
                        Component.translatable("translations.gui.button.item_edit.cancel"),
                        button -> cancelEditing()
                ).bounds(
                        centerX + 55,
                        bottomY,
                        100,
                        FIELD_HEIGHT
                ).build()
        );
    }

    private void applyPostFeatures() {
        try {
            applyRawNbt(postStack);
            applyBasicFields(postStack);
            applyLore(postStack);
            applyFlags(postStack);
        } catch (Exception exception) {
            setStatus(
                    "translations.gui.statuses.fail_preview", ERROR_COLOR, exception.getMessage()
            );
        }
    }

    private void readStackData() {
        CompoundTag tag = editedStack.getTag();

        if (tag == null) {
            return;
        }

        unbreakable = tag.getBoolean("Unbreakable");
        hideFlags = tag.contains("HideFlags");

        CompoundTag display = tag.getCompound("display");

        if (!display.contains("Lore", 9)) {
            return;
        }

        ListTag loreTag = display.getList("Lore", 8);

        for (int index = 0; index < loreTag.size(); index++) {
            String rawJson = loreTag.getString(index);

            try {
                Component component =
                        Component.Serializer.fromJson(rawJson);

                if (component != null) {
                    loreLines.add(component.getString());
                }
            } catch (RuntimeException exception) {
                loreLines.add(rawJson);
            }
        }
    }

    private void addLoreLine() {
        String value = loreField.getValue().trim();

        if (value.isEmpty()) {
            setStatus(
                    "translations.gui.statuses.no_lore",
                    ERROR_COLOR
            );
            return;
        }

        loreLines.add(value);
        loreField.setValue("");

        setStatus(
                "translations.gui.statuses.lore_added",
                SUCCESS_COLOR
        );
    }

    private void saveChanges() {
        try {
            applyRawNbt(editedStack);
            applyBasicFields(editedStack);
            applyLore(editedStack);
            applyFlags(editedStack);

            if (onSave != null) {
                onSave.accept(editedStack.copy());
            }

            returnToParent();
        } catch (Exception exception) {
            setStatus(
                    "translations.gui.statuses.not_save", ERROR_COLOR, exception.getMessage()
            );
        }
    }

    /**
     * Raw NBT is applied first. The dedicated editor fields then override
     * name, count, damage, lore and flags.
     */
    private void applyRawNbt(ItemStack editedStack) throws Exception {
        String rawNbt = rawNbtField.getValue().trim();

        if (rawNbt.isEmpty() || rawNbt.equals("{}")) {
            editedStack.setTag(null);
            return;
        }

        CompoundTag parsed = TagParser.parseTag(rawNbt);
        editedStack.setTag(parsed);
    }

    private void applyBasicFields(ItemStack editedStack) {
        String customName = nameField.getValue().trim();

        if (customName.isEmpty()) {
            editedStack.resetHoverName();
        } else {
            editedStack.setHoverName(
                    Component.literal(customName)
            );
        }

        int count = parseInteger(
                countField.getValue(),
                1
        );

        count = Math.max(
                1,
                Math.min(count, editedStack.getMaxStackSize())
        );

        editedStack.setCount(count);

        int damage = parseInteger(
                damageField.getValue(),
                0
        );

        if (editedStack.isDamageableItem()) {
            damage = Math.max(
                    0,
                    Math.min(
                            damage,
                            editedStack.getMaxDamage()
                    )
            );

            editedStack.setDamageValue(damage);
        }
    }

    private void applyLore(ItemStack editedStack) {
        CompoundTag tag = editedStack.getOrCreateTag();
        CompoundTag display = tag.getCompound("display");

        if (loreLines.isEmpty()) {
            display.remove("Lore");

            if (display.isEmpty()) {
                tag.remove("display");
            } else {
                tag.put("display", display);
            }

            return;
        }

        ListTag loreTag = new ListTag();

        for (String loreLine : loreLines) {
            if (Objects.equals(loreLine, "<>")) {
                loreTag.add(StringTag.valueOf("\u200E"));
            } else {
                Component line = ForgeHacks.component(ComponentUtil.colorize(loreLine));

                loreTag.add(
                        StringTag.valueOf(
                                Component.Serializer.toJson(line)
                        )
                );
            }
        }

        display.put("Lore", loreTag);
        tag.put("display", display);
    }

    private void applyFlags(ItemStack editedStack) {
        CompoundTag tag = editedStack.getOrCreateTag();

        if (unbreakable) {
            tag.putBoolean("Unbreakable", true);
        } else {
            tag.remove("Unbreakable");
        }

        if (hideFlags) {
            /*
             * 127 hides all normal tooltip flags in this Minecraft generation.
             */
            tag.putInt("HideFlags", 127);
        } else {
            tag.remove("HideFlags");
        }

        if (tag.isEmpty()) {
            editedStack.setTag(null);
        }
    }

    private void resetChanges() {
        editedStack.setCount(originalStack.getCount());
        editedStack.setTag(
                originalStack.hasTag()
                        ? originalStack.getTag().copy()
                        : null
        );

        loreLines.clear();
        unbreakable = false;
        hideFlags = false;

        readStackData();

        nameField.setValue(
                originalStack.hasCustomHoverName()
                        ? originalStack.getHoverName().getString()
                        : ""
        );

        countField.setValue(
                Integer.toString(originalStack.getCount())
        );

        damageField.setValue(
                Integer.toString(originalStack.getDamageValue())
        );

        rawNbtField.setValue(getRawNbtText());

        unbreakableButton.setMessage(
                getUnbreakableButtonText()
        );

        hideFlagsButton.setMessage(
                getHideFlagsButtonText()
        );

        setStatus(
                "translations.gui.statuses.change_reset",
                SUCCESS_COLOR
        );

        applyPostFeatures();
    }

    private void cancelEditing() {
        if (onCancel != null) {
            onCancel.run();
            return;
        }

        returnToParent();
    }

    private void returnToParent() {
        minecraft.setScreen(parent);
    }

    @Override
    public void onClose() {
        cancelEditing();
    }

    @Override
    public boolean mouseClicked(
            double mouseX,
            double mouseY,
            int button
    ) {
        if (button == 0) {
            int loreIndex = getLoreIndexAt(
                    mouseX,
                    mouseY
            );

            if (loreIndex >= 0) {
                loreLines.remove(loreIndex);

                setStatus(
                        "translations.gui.statuses.lore_removed",
                        SUCCESS_COLOR
                );

                applyPostFeatures();

                return true;
            }
        }

        return super.mouseClicked(
                mouseX,
                mouseY,
                button
        );
    }

    private int getLoreIndexAt(
            double mouseX,
            double mouseY
    ) {
        for (int index = 0;
             index < loreLines.size();
             index++) {

            int lineY =
                    loreStartY
                            + index * loreLineHeight;

            int removeX =
                    loreStartX
                            + loreWidth
                            - 14;

            if (mouseX >= removeX
                    && mouseX <= removeX + 12
                    && mouseY >= lineY
                    && mouseY <= lineY + loreLineHeight) {

                return index;
            }
        }

        return -1;
    }

    @Override
    public void render(
            @NotNull GuiGraphics poseStack,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        renderBackground(poseStack, mouseX, mouseY, partialTick);

        poseStack.drawCenteredString(
                font,
                title,
                width / 2,
                10,
                LABEL_COLOR
        );

        int centerX = width / 2;
        int leftX = centerX - 155;
        int rightX = centerX + 10;

        poseStack.drawString(
                font,
                "Custom name:",
                leftX,
                22,
                LABEL_COLOR
        );

        poseStack.drawString(
                font,
                "Count:",
                rightX,
                22,
                LABEL_COLOR
        );

        poseStack.drawString(
                font,
                "Damage:",
                rightX + 80,
                22,
                LABEL_COLOR
        );

        poseStack.drawString(
                font,
                "Lore — click the red X to remove:",
                loreStartX,
                loreStartY - 12,
                LABEL_COLOR
        );

        renderLoreList(
                poseStack,
                mouseX,
                mouseY
        );

        poseStack.drawString(
                font,
                "Raw NBT:",
                rawNbtField.getX(),
                rawNbtField.getY() - 12,
                LABEL_COLOR
        );

        renderItemPreview(
                poseStack,
                mouseX,
                mouseY
        );

        renderPostItemPreview(
                poseStack,
                mouseX,
                mouseY
        );

        if (!statusMessage.getString().isEmpty()) {
            poseStack.drawCenteredString(
                    font,
                    statusMessage,
                    width / 2,
                    height - 45,
                    statusColor
            );
        }

        super.render(
                poseStack,
                mouseX,
                mouseY,
                partialTick
        );
    }

    private void renderLoreList(
            GuiGraphics poseStack,
            int mouseX,
            int mouseY
    ) {
        int visibleRows = 5;

        poseStack.fill(
                loreStartX - 2,
                loreStartY - 2,
                loreStartX + loreWidth,
                loreStartY
                        + visibleRows * loreLineHeight,
                0x88444444
        );

        for (int index = 0;
             index < loreLines.size()
                     && index < visibleRows;
             index++) {

            int lineY =
                    loreStartY
                            + index * loreLineHeight;

            int removeX =
                    loreStartX
                            + loreWidth
                            - 14;

            boolean hovered =
                    mouseX >= loreStartX
                            && mouseX <= loreStartX + loreWidth
                            && mouseY >= lineY
                            && mouseY <= lineY + loreLineHeight;

            if (hovered) {
                poseStack.fill(
                        loreStartX,
                        lineY,
                        loreStartX + loreWidth - 2,
                        lineY + loreLineHeight,
                        0x44FFFFFF
                );
            }

            String loreLine = loreLines.get(index);

            String trimmed =
                    font.width(loreLine)
                            > loreWidth - 28
                            ? font.plainSubstrByWidth(
                            loreLine,
                            loreWidth - 32
                    ) + "..."
                            : loreLine;

            poseStack.drawString(
                    font,
                    trimmed,
                    loreStartX + 3,
                    lineY + 2,
                    LABEL_COLOR
            );

            poseStack.drawString(
                    font,
                    "✖",
                    removeX,
                    lineY + 2,
                    0xFFFF5555
            );
        }

        if (loreLines.isEmpty()) {
            poseStack.drawString(
                    font,
                    "No lore lines",
                    loreStartX + 4,
                    loreStartY + 3,
                    0xFFAAAAAA
            );
        }
    }

    private void renderItemPreview(
            GuiGraphics poseStack,
            int mouseX,
            int mouseY
    ) {
        int previewX = width / 2 + 165;
        int previewY = 35;

        poseStack.fill(
                previewX - 4,
                previewY - 4,
                previewX + 20,
                previewY + 20,
                0x88444444
        );

        poseStack.renderItem(
                editedStack,
                previewX,
                previewY
        );
        poseStack.renderItemDecorations(
                Minecraft.getInstance().font,
                editedStack,
                previewX,
                previewY
        );

        if (mouseX >= previewX
                && mouseX <= previewX + 16
                && mouseY >= previewY
                && mouseY <= previewY + 16) {

            poseStack.renderTooltip(
                    Minecraft.getInstance().font,
                    editedStack,
                    mouseX,
                    mouseY
            );
        }
    }

    private void renderPostItemPreview(
            GuiGraphics poseStack,
            int mouseX,
            int mouseY
    ) {
        int previewX = width / 2 + 190;
        int previewY = 35;

        poseStack.fill(
                previewX - 4,
                previewY - 4,
                previewX + 20,
                previewY + 20,
                0x88444444
        );

        poseStack.renderItem(
                editedStack,
                previewX,
                previewY
        );
        poseStack.renderItemDecorations(
                font,
                editedStack,
                previewX,
                previewY
        );

        poseStack.renderItem(
                postStack,
                previewX,
                previewY
        );
        poseStack.renderItemDecorations(
                font,
                postStack,
                previewX,
                previewY
        );

        if (mouseX >= previewX
                && mouseX <= previewX + 16
                && mouseY >= previewY
                && mouseY <= previewY + 16) {

            poseStack.renderTooltip(
                    font,
                    postStack,
                    mouseX,
                    mouseY
            );
        }
    }

    private Component getUnbreakableButtonText() {
        return Component.translatable("translations.gui.label.item_edit.unbreakable")
                .append(Component.translatable(unbreakable ? "translations.gui.label.item_edit.state_a" : "translations.gui.label.item_edit.state_b"));
    }

    private Component getHideFlagsButtonText() {
        return Component.translatable("translations.gui.label.item_edit.hide_tooltip")
                .append(Component.translatable(hideFlags ? "translations.gui.label.item_edit.state_a" : "translations.gui.label.item_edit.state_b"));
    }

    private String getRawNbtText() {
        CompoundTag tag = editedStack.getTag();

        return tag == null
                ? "{}"
                : tag.toString();
    }

    private void setStatus(
            String message,
            int color,
            Object... objects
    ) {
        statusMessage = Component.translatable(message, objects);
        statusColor = color;
    }

    private static int parseInteger(
            String value,
            int fallback
    ) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    /**
     * Prevents non-number input without recursively modifying forever.
     */
    private static void sanitizeIntegerField(
            EditBox field,
            String value
    ) {
        String sanitized =
                value.replaceAll("[^0-9]", "");

        if (!sanitized.equals(value)) {
            field.setValue(sanitized);
        }
    }
}
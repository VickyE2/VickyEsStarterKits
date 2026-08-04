package org.vicky.starterkits.client.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.vicky.core.starterkits.client.ComponentUtil;
import org.vicky.starterkits.client.gui.widgets.HintEditBox;
import org.vicky.starterkits.platform.ForgeHacks;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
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
    private HintEditBox loreField;
    private EditBox rawNbtField;

    private final List<String> loreLines = new ArrayList<>();

    private boolean unbreakable;
    private boolean hideFlags;

    private Button unbreakableButton;
    private Button hideFlagsButton;

    private Component statusMessage = TextComponent.EMPTY;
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
        super(new TextComponent("Edit Item"));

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
                new TextComponent("Custom Name")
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
                new TextComponent("Count")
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
                new TextComponent("Damage")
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
                new Button(
                        leftX,
                        y,
                        fieldWidth,
                        FIELD_HEIGHT,
                        getUnbreakableButtonText(),
                        button -> {
                            unbreakable = !unbreakable;
                            button.setMessage(
                                    getUnbreakableButtonText()
                            );
                            applyPostFeatures();
                        }
                )
        );

        hideFlagsButton = addRenderableWidget(
                new Button(
                        rightX,
                        y,
                        fieldWidth,
                        FIELD_HEIGHT,
                        getHideFlagsButtonText(),
                        button -> {
                            hideFlags = !hideFlags;
                            button.setMessage(
                                    getHideFlagsButtonText()
                            );
                            applyPostFeatures();
                        }
                )
        );

        y += 45;

        loreField = new HintEditBox(
                font,
                leftX,
                y,
                265,
                FIELD_HEIGHT,
                new TextComponent("Lore Line")
        );

        loreField.setHint(
                new TextComponent("Enter a lore line, <> Means Empty")
        );

        addRenderableWidget(loreField);

        addRenderableWidget(
                new Button(
                        leftX + 270,
                        y,
                        40,
                        FIELD_HEIGHT,
                        new TextComponent("+"),
                        button -> {
                            addLoreLine();
                            applyPostFeatures();
                        }
                )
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
                new TextComponent("Raw NBT")
        );

        rawNbtField.setMaxLength(32767);
        rawNbtField.setValue(getRawNbtText());

        addRenderableWidget(rawNbtField);

        int bottomY = height - 30;

        addRenderableWidget(
                new Button(
                        centerX - 155,
                        bottomY,
                        95,
                        FIELD_HEIGHT,
                        new TextComponent("Save"),
                        button -> saveChanges()
                )
        );

        addRenderableWidget(
                new Button(
                        centerX - 50,
                        bottomY,
                        95,
                        FIELD_HEIGHT,
                        new TextComponent("Reset"),
                        button -> resetChanges()
                )
        );

        addRenderableWidget(
                new Button(
                        centerX + 55,
                        bottomY,
                        100,
                        FIELD_HEIGHT,
                        new TextComponent("Cancel"),
                        button -> cancelEditing()
                )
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
                    new TextComponent(customName)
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
            @NotNull PoseStack poseStack,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        renderBackground(poseStack);

        drawCenteredString(
                poseStack,
                font,
                title,
                width / 2,
                10,
                LABEL_COLOR
        );

        int centerX = width / 2;
        int leftX = centerX - 155;
        int rightX = centerX + 10;

        font.draw(
                poseStack,
                "Custom name:",
                leftX,
                22,
                LABEL_COLOR
        );

        font.draw(
                poseStack,
                "Count:",
                rightX,
                22,
                LABEL_COLOR
        );

        font.draw(
                poseStack,
                "Damage:",
                rightX + 80,
                22,
                LABEL_COLOR
        );

        font.draw(
                poseStack,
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

        font.draw(
                poseStack,
                "Raw NBT:",
                rawNbtField.x,
                rawNbtField.y - 12,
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
            drawCenteredString(
                    poseStack,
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
            PoseStack poseStack,
            int mouseX,
            int mouseY
    ) {
        int visibleRows = 5;

        fill(
                poseStack,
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
                fill(
                        poseStack,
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

            font.draw(
                    poseStack,
                    trimmed,
                    loreStartX + 3,
                    lineY + 2,
                    LABEL_COLOR
            );

            font.draw(
                    poseStack,
                    "✖",
                    removeX,
                    lineY + 2,
                    0xFFFF5555
            );
        }

        if (loreLines.isEmpty()) {
            font.draw(
                    poseStack,
                    "No lore lines",
                    loreStartX + 4,
                    loreStartY + 3,
                    0xFFAAAAAA
            );
        }
    }

    private void renderItemPreview(
            PoseStack poseStack,
            int mouseX,
            int mouseY
    ) {
        int previewX = width / 2 + 165;
        int previewY = 35;

        fill(
                poseStack,
                previewX - 4,
                previewY - 4,
                previewX + 20,
                previewY + 20,
                0x88444444
        );

        minecraft.getItemRenderer()
                .renderAndDecorateItem(
                        editedStack,
                        previewX,
                        previewY
                );

        minecraft.getItemRenderer()
                .renderGuiItemDecorations(
                        font,
                        editedStack,
                        previewX,
                        previewY
                );

        if (mouseX >= previewX
                && mouseX <= previewX + 16
                && mouseY >= previewY
                && mouseY <= previewY + 16) {

            renderTooltip(
                    poseStack,
                    getTooltipFromItem(editedStack),
                    Optional.empty(),
                    mouseX,
                    mouseY
            );
        }
    }

    private void renderPostItemPreview(
            PoseStack poseStack,
            int mouseX,
            int mouseY
    ) {
        int previewX = width / 2 + 190;
        int previewY = 35;

        fill(
                poseStack,
                previewX - 4,
                previewY - 4,
                previewX + 20,
                previewY + 20,
                0x88444444
        );

        minecraft.getItemRenderer()
                .renderAndDecorateItem(
                        postStack,
                        previewX,
                        previewY
                );

        minecraft.getItemRenderer()
                .renderGuiItemDecorations(
                        font,
                        postStack,
                        previewX,
                        previewY
                );

        if (mouseX >= previewX
                && mouseX <= previewX + 16
                && mouseY >= previewY
                && mouseY <= previewY + 16) {

            renderTooltip(
                    poseStack,
                    getTooltipFromItem(postStack),
                    Optional.empty(),
                    mouseX,
                    mouseY
            );
        }
    }

    private Component getUnbreakableButtonText() {
        return new TranslatableComponent("translations.gui.label.item_edit.unbreakable")
                .append(new TranslatableComponent(unbreakable ? "translations.gui.label.item_edit.state_a" : "translations.gui.label.item_edit.state_b"));
    }

    private Component getHideFlagsButtonText() {
        return new TranslatableComponent("translations.gui.label.item_edit.hide_tooltip")
                .append(new TranslatableComponent(unbreakable ? "translations.gui.label.item_edit.state_a" : "translations.gui.label.item_edit.state_b"));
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
        statusMessage = new TranslatableComponent(message, objects);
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
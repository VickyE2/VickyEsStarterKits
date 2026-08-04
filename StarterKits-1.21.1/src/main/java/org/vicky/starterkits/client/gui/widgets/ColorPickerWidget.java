package org.vicky.starterkits.client.gui.widgets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import org.jspecify.annotations.NonNull;
import org.vicky.core.starterkits.client.ComponentUtil;
import org.vicky.starterkits.platform.NeoForgeHacks;

import java.util.function.Consumer;

public class ColorPickerWidget extends AbstractWidget {
    private final Minecraft mc = Minecraft.getInstance();
    private final SimpleSlider redSlider, greenSlider, blueSlider;
    private final Consumer<Integer> onChange;
    private SimpleSlider activeSlider = null;

    private int red = 255, green = 255, blue = 255;

    public ColorPickerWidget(int x, int y, Consumer<Integer> onChange) {
        super(x, y, 0, 0, NeoForgeHacks.component(ComponentUtil.createTranslated("translations.gui.widget.color_picker")));

        int sliderWidth = 120;
        int sliderHeight = 20;
        int spacing = 25;

        redSlider = new SimpleSlider(x, y, sliderWidth, sliderHeight, "translations.gui.color.red", red / 255.0, (value) -> {
            red = (int) (value * 255);
            onChange.accept(getColorInt());
        });
        greenSlider = new SimpleSlider(x, y + spacing, sliderWidth, sliderHeight, "translations.gui.color.green", green / 255.0, (value) -> {
            green = (int) (value * 255);
            onChange.accept(getColorInt());
        });
        blueSlider = new SimpleSlider(x, y + spacing * 2, sliderWidth, sliderHeight, "translations.gui.color.blue", blue / 255.0, (value) -> {
            blue = (int) (value * 255);
            onChange.accept(getColorInt());
        });

        this.onChange = onChange;
    }

    public ColorPickerWidget(int x, int y, int sliderWidth, Consumer<Integer> onChange) {
        super(x, y, 0, 0, NeoForgeHacks.component(ComponentUtil.createTranslated("translations.gui.widget.color_picker")));

        int sliderHeight = 20;
        int spacing = 25;

        redSlider = new SimpleSlider(x, y, sliderWidth, sliderHeight, "translations.gui.color.red", red / 255.0, (value) -> {
            red = (int) (value * 255);
            onChange.accept(getColorInt());
        });
        greenSlider = new SimpleSlider(x, y + spacing, sliderWidth, sliderHeight, "translations.gui.color.green", green / 255.0, (value) -> {
            green = (int) (value * 255);
            onChange.accept(getColorInt());
        });
        blueSlider = new SimpleSlider(x, y + spacing * 2, sliderWidth, sliderHeight, "translations.gui.color.blue", blue / 255.0, (value) -> {
            blue = (int) (value * 255);
            onChange.accept(getColorInt());
        });

        this.onChange = onChange;
    }

    @Override
    protected void renderWidget(@NonNull GuiGraphics poseStack, int mouseX, int mouseY, float partialTicks) {
        redSlider.render(poseStack, mouseX, mouseY, partialTicks);
        greenSlider.render(poseStack, mouseX, mouseY, partialTicks);
        blueSlider.render(poseStack, mouseX, mouseY, partialTicks);

        int previewX = getX() + blueSlider.getWidth() + 5;
        int previewY = getY();
        int previewW = 5;
        int previewH = 70;

        String hex = getHex();

        poseStack.fill(previewX, previewY, previewX + previewW, previewY + previewH, getColorInt());
        int index = 0;
        for (var letter : hex.split("")) {
            poseStack.drawString(mc.font, letter,
                    previewX + previewW + 5, previewY + 4 + (mc.font.lineHeight * index), 0xffffffff);
            index++;
        }
    }

    public int getColorInt() {
        return 0xFF000000 | (red << 16) | (green << 8) | blue;
    }

    public int getInvertedColorInt() {
        return getColorInt() ^ 0x00FFFFFF;
    }

    public String getHex() {
        return String.format("#%02X%02X%02X", red, green, blue);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (redSlider.mouseClicked(mouseX, mouseY, button)) {
            activeSlider = redSlider;
            return true;
        }
        if (greenSlider.mouseClicked(mouseX, mouseY, button)) {
            activeSlider = greenSlider;
            return true;
        }
        if (blueSlider.mouseClicked(mouseX, mouseY, button)) {
            activeSlider = blueSlider;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (activeSlider != null) {
            return activeSlider.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        }
        return false;
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput p_259858_) {

    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (activeSlider != null) {
            boolean handled = activeSlider.mouseReleased(mouseX, mouseY, button);
            activeSlider = null;
            return handled;
        }
        return false;
    }

    public void setValue(int itemColor) {
        this.red = (itemColor >> 16) & 0xFF;
        this.green = (itemColor >> 8) & 0xFF;
        this.blue = itemColor & 0xFF;

        redSlider.setValue(red / 255.0);
        greenSlider.setValue(green / 255.0);
        blueSlider.setValue(blue / 255.0);

        if (onChange != null) onChange.accept(getColorInt());
    }

    public void setHex(String itemColor) {
        if (itemColor.startsWith("#")) itemColor = itemColor.substring(1);

        int rgb = Integer.parseInt(itemColor, 16);
        setValue(0xFF000000 | rgb);
    }
}

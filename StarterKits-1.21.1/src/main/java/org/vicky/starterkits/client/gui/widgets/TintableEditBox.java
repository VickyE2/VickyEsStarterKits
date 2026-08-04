package org.vicky.starterkits.client.gui.widgets;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class TintableEditBox extends EditBox {
    public TintableEditBox(Font font, int x, int y, int width, int height, Component title) {
        super(font, x, y, width, height, title);
    }

    private int customBorderColor = -1;
    private Runnable onClick;

    public void setCustomBorderColor(int color) {
        this.customBorderColor = color;
    }

    public void setOnClick(Runnable onClick) {
        this.onClick = onClick;
    }

    @Override
    public boolean mouseClicked(double p_94125_, double p_94126_, int button) {
        if (onClick != null && button == 0)
            onClick.run();
        return super.mouseClicked(p_94125_, p_94126_, button);
    }

    @Override
    public void renderWidget(@NonNull GuiGraphics poseStack, int mouseX, int mouseY, float partialTicks) {
        super.renderWidget(poseStack, mouseX, mouseY, partialTicks);

        // 4. Draw your custom glowing/flashing border lines directly over the box's default border
        if (customBorderColor != -1) {
            // 3. Get the bounds of the EditBox (x, y, width, height are accessible)
            int x = this.getX();
            int y = this.getY();
            int w = this.getWidth();
            int h = this.getHeight();

            poseStack.pose().pushPose();
            poseStack.pose().translate(x, y, 500);

            poseStack.fill(x - 1, y - 1, x + w + 1, y, customBorderColor);         // Top border
            poseStack.fill(x - 1, y + h, x + w + 1, y + h + 1, customBorderColor); // Bottom border
            poseStack.fill(x - 1, y, x, y + h, customBorderColor);                 // Left border
            poseStack.fill(x + w, y, x + w + 1, y + h, customBorderColor);

            poseStack.pose().popPose();
        }
    }
}
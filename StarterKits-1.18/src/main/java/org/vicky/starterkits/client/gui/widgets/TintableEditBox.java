package org.vicky.starterkits.client.gui.widgets;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class TintableEditBox extends HintEditBox {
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
    public void renderButton(@NonNull PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
        super.renderButton(poseStack, mouseX, mouseY, partialTicks);

        // 4. Draw your custom glowing/flashing border lines directly over the box's default border
        if (customBorderColor != -1) {
            // 3. Get the bounds of the EditBox (x, y, width, height are accessible)
            int x = this.x;
            int y = this.y;
            int w = this.getWidth();
            int h = this.getHeight();

            fill(poseStack, x - 1, y - 1, x + w + 1, y, customBorderColor);         // Top border
            fill(poseStack, x - 1, y + h, x + w + 1, y + h + 1, customBorderColor); // Bottom border
            fill(poseStack, x - 1, y, x, y + h, customBorderColor);                 // Left border
            fill(poseStack, x + w, y, x + w + 1, y + h, customBorderColor);
        }
    }
}
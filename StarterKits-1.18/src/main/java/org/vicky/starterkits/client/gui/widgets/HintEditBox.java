package org.vicky.starterkits.client.gui.widgets;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class HintEditBox extends EditBox {
    private Component hint;

    public HintEditBox(Font font, int x, int y, int width, int height, Component title, Component hint) {
        super(font, x, y, width, height, title);
        this.hint = hint;
    }

    public HintEditBox(Font font, int x, int y, int width, int height, Component title) {
        super(font, x, y, width, height, title);
        this.hint = null;
    }

    public void setHint(Component hint) {
        this.hint = hint;
    }

    @Override
    public void renderButton(@NonNull PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
        super.renderButton(poseStack, mouseX, mouseY, partialTicks);

        // Render hint text if the box is empty
        if (this.getValue().isEmpty() && this.hint != null) {
            // Standard padding inside an EditBox is 4 pixels from x, vertically centered
            int textX = this.x + 4;
            int textY = this.y + (this.height - 8) / 2;

            // Render text in faint gray (0x707070 or 0x808080)
            Font font = net.minecraft.client.Minecraft.getInstance().font;
            font.draw(poseStack, this.hint, textX, textY, 0x808080);
        }
    }
}
package org.vicky.starterkits.client.gui.utils;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import org.vicky.core.starterkits.client.animations.HoverAnimation;

import java.util.ArrayList;
import java.util.List;

import static net.minecraft.client.gui.GuiComponent.fill;
import static org.vicky.starterkits.client.gui.Utils.toComponent;

public final class AnimatedTooltip {
    private final Minecraft minecraft;
    private final HoverAnimation animation;

    private final List<Component> lines = new ArrayList<>();

    private int anchorX;
    private int anchorY;

    private int padding = 6;
    private int lineSpacing = 2;
    private int maxWidth = 240;

    private boolean requestedThisFrame;
    private List<Component> pendingLines;
    private int pendingX;
    private int pendingY;

    public AnimatedTooltip(
            Minecraft minecraft,
            org.vicky.core.starterkits.client.animations.TooltipAnimationSpec spec
    ) {
        this.minecraft = minecraft;
        this.animation = new HoverAnimation(spec);
    }

    private void show(
            List<Component> tooltipLines,
            int anchorX,
            int anchorY
    ) {
        lines.clear();
        lines.addAll(tooltipLines);

        this.anchorX = anchorX;
        this.anchorY = anchorY;

        animation.setHovered(true);
    }

    private void hide() {
        animation.setHovered(false);
    }

    public void beginFrame() {
        requestedThisFrame = false;
    }

    public void request(List<Component> lines, int x, int y) {
        requestedThisFrame = true;
        pendingLines = lines;
        pendingX = x;
        pendingY = y;
    }

    public void endFrame() {
        if (requestedThisFrame) {
            show(pendingLines, pendingX, pendingY);
        } else {
            hide();
        }
    }

    public void render(
            PoseStack graphics,
            int screenWidth,
            int screenHeight
    ) {
        animation.update();

        if (!animation.shouldRender() || lines.isEmpty()) {
            return;
        }

        graphics.pushPose();
        graphics.translate(0, 0, 500);
        Font font = minecraft.font;

        List<Component> wrappedLines = wrapLines(font);
        int tooltipWidth = calculateWidth(font, wrappedLines);
        int tooltipHeight = calculateHeight(font, wrappedLines);

        float animatedX = anchorX + animation.offsetX();
        float animatedY = anchorY + animation.offsetY();

        int x = clamp(
                Math.round(animatedX),
                4,
                Math.max(4, screenWidth - tooltipWidth - 4)
        );

        int y = clamp(
                Math.round(animatedY),
                4,
                Math.max(4, screenHeight - tooltipHeight - 4)
        );

        int alpha = Math.round(animation.alpha() * 255.0F);

        renderPanel(
                graphics,
                x,
                y,
                tooltipWidth,
                tooltipHeight,
                alpha
        );

        renderText(
                graphics,
                font,
                wrappedLines,
                x,
                y,
                alpha
        );
        graphics.popPose();
    }

    private List<Component> wrapLines(Font font) {
        List<Component> output = new ArrayList<>();

        for (Component line : lines) {
            font.split(line, maxWidth)
                    .forEach(sequence ->
                            output.add(new TextComponent("")
                                    .append(toComponent(sequence)))
                    );
        }

        return output;
    }

    private int calculateWidth(
            Font font,
            List<Component> wrappedLines
    ) {
        int contentWidth = wrappedLines.stream()
                .mapToInt(font::width)
                .max()
                .orElse(0);

        return contentWidth + padding * 2;
    }

    private int calculateHeight(
            Font font,
            List<Component> wrappedLines
    ) {
        if (wrappedLines.isEmpty()) {
            return padding * 2;
        }

        int contentHeight =
                wrappedLines.size() * font.lineHeight
                        + Math.max(0, wrappedLines.size() - 1)
                        * lineSpacing;

        return contentHeight + padding * 2;
    }

    private void renderPanel(
            PoseStack graphics,
            int x,
            int y,
            int width,
            int height,
            int alpha
    ) {
        int backgroundAlpha = Math.round(alpha * 0.88F);
        int borderAlpha = alpha;

        int background = argb(
                backgroundAlpha,
                16,
                16,
                24
        );

        int outerBorder = argb(
                borderAlpha,
                80,
                160,
                220
        );

        int innerBorder = argb(
                Math.round(borderAlpha * 0.55F),
                45,
                85,
                130
        );

        // Shadow
        fill(
                graphics,
                x + 3,
                y + 3,
                x + width + 3,
                y + height + 3,
                argb(Math.round(alpha * 0.35F), 0, 0, 0)
        );

        // Outer border
        fill(graphics,
                x,
                y,
                x + width,
                y + height,
                outerBorder
        );

        // Inner border
        fill(graphics,
                x + 1,
                y + 1,
                x + width - 1,
                y + height - 1,
                innerBorder
        );

        // Background
        fill(graphics,
                x + 2,
                y + 2,
                x + width - 2,
                y + height - 2,
                background
        );
    }

    private void renderText(
            PoseStack graphics,
            Font font,
            List<Component> wrappedLines,
            int x,
            int y,
            int alpha
    ) {
        if (alpha <= 2) { // or <= 5
            return;
        }

        int textY = y + padding;
        int color = argb(alpha, 255, 255, 255);

        for (Component line : wrappedLines) {
            font.draw(
                    graphics,
                    line,
                    x + padding,
                    textY,
                    color
            );

            textY += font.lineHeight + lineSpacing;
        }
    }

    private static int argb(
            int alpha,
            int red,
            int green,
            int blue
    ) {
        return ((alpha & 0xFF) << 24)
                | ((red & 0xFF) << 16)
                | ((green & 0xFF) << 8)
                | (blue & 0xFF);
    }

    private static int clamp(
            int value,
            int minimum,
            int maximum
    ) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
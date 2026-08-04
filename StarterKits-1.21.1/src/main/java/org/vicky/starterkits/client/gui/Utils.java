package org.vicky.starterkits.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class Utils {
    public static void drawBorder(GuiGraphics guiGraphics, int x, int y, int width, int height, int thickness, int color) {
        // Top
        guiGraphics.fill(x, y, x + width, y + thickness, color);
        // Bottom
        guiGraphics.fill(x, y + height - thickness, x + width, y + height, color);
        // Left
        guiGraphics.fill(x, y + thickness, x + thickness, y + height - thickness, color);
        // Right
        guiGraphics.fill(x + width - thickness, y + thickness, x + width, y + height - thickness, color);
    }

    public static MutableComponent toComponent(FormattedCharSequence sequence) {
        MutableComponent root = Component.empty();

        // Create a custom sink to process the character stream
        class ComponentRebuilderSink implements FormattedCharSink {
            private final StringBuilder buffer = new StringBuilder();
            private Style currentStyle = Style.EMPTY;

            @Override
            public boolean accept(int index, Style style, int codePoint) {
                // If the style changes, flush the buffer to a new component sibling
                if (!style.equals(this.currentStyle)) {
                    flush();
                    this.currentStyle = style;
                }
                this.buffer.appendCodePoint(codePoint);
                return true; // Continue processing
            }

            public void flush() {
                if (!this.buffer.isEmpty()) {
                    root.append(Component.literal(this.buffer.toString()).withStyle(this.currentStyle));
                    this.buffer.setLength(0);
                }
            }
        }

        ComponentRebuilderSink sink = new ComponentRebuilderSink();
        sequence.accept(sink); // Feed the sequence into our sink
        sink.flush(); // Flush the final remaining characters

        return root;
    }
}

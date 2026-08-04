package org.vicky.starterkits.client.gui;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;

public class Utils {
    public static MutableComponent toComponent(FormattedCharSequence sequence) {
        MutableComponent root = new TextComponent("");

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
                    root.append(new TextComponent(this.buffer.toString()).withStyle(this.currentStyle));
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

package org.vicky.starterkits.client.gui.utils;

import net.minecraft.network.chat.Component;

import java.util.List;

public record ItemTooltipResult(
        List<Component> lines,
        int x,
        int y
) {
}
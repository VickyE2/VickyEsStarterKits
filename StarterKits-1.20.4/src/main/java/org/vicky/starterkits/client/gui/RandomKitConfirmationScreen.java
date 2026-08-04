package org.vicky.starterkits.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.network.PacketDistributor;
import org.jspecify.annotations.NonNull;
import org.vicky.core.starterkits.client.ComponentUtil;
import org.vicky.core.starterkits.data.Kit;
import org.vicky.core.starterkits.network.packets.ChooseKitPacket;
import org.vicky.core.starterkits.network.packets.RequestRandomKitPacket;
import org.vicky.starterkits.platform.ForgeHacks;

import java.util.List;

public class RandomKitConfirmationScreen extends Screen {
    private final Kit kit;
    private final int rollsLeft;
    private KitList kitList;
    private boolean resolved;

    public RandomKitConfirmationScreen(Kit kit, int rollsLeft) {
        super(ForgeHacks.component(ComponentUtil.createTranslated("translations.gui.title.random")));
        this.kit = kit;
        this.rollsLeft = rollsLeft;
    }

    @Override
    protected void init() {
        clearWidgets();

        kitList = new KitList(Minecraft.getInstance(), false, width, height, 46, 82);
        kitList.setViewMode(KitList.ViewMode.DETAILS);
        kitList.setEntries(List.of(kit));
        addRenderableWidget(kitList);

        int buttonY = height - 31;
        int groupWidth = 210;
        int startX = width / 2 - groupWidth / 2;

        Button retryButton = addRenderableWidget(new Button.Builder(
                        ForgeHacks.component(ComponentUtil.createTranslated("translations.gui.button.retry", rollsLeft)),
                        button -> requestRetry()
                )
                        .bounds(
                                startX,
                                buttonY,
                                102,
                                20
                        ).build()
        );
        retryButton.active = rollsLeft > 0;

        addRenderableWidget(new Button.Builder(
                ForgeHacks.component(ComponentUtil.createTranslated("translations.gui.button.keep")),
                button -> confirmSelection()
        )
                .bounds(
                        startX + 108,
                        buttonY,
                        102,
                        20
                ).build());
    }

    private void requestRetry() {
        if (resolved || rollsLeft <= 0) {
            return;
        }
        resolved = true;
        org.vicky.starterkits.network.PacketHandler.INSTANCE.send(new RequestRandomKitPacket(), PacketDistributor.SERVER.noArg());
        super.onClose();
    }

    private void confirmSelection() {
        if (resolved) {
            return;
        }
        resolved = true;
        org.vicky.starterkits.network.PacketHandler.INSTANCE.send(
                new ChooseKitPacket(kit.name, false, true),
                PacketDistributor.SERVER.noArg()
        );
        super.onClose();
    }

    @Override
    public void onClose() {
        // Closing the final roll must still award it, but never double-send after Confirm/Reroll.
        if (!resolved && rollsLeft < 1) {
            confirmSelection();
            return;
        }
        super.onClose();
    }

    @Override
    public void renderBackground(GuiGraphics stack, int mouseX, int mouseY, float partialTicks) {
        stack.fill(0, 0, width, height, 0xD012151B);
        stack.fill(0, 0, width, 42, 0xE0181D25);
        stack.fill(0, height - 40, width, height, 0xE0181D25);
        stack.fill(0, 41, width, 42, 0xFF343C48);
        stack.fill(0, height - 40, width, height - 39, 0xFF343C48);
    }

    @Override
    public void tick() {
        super.tick();
        if (kitList != null) {
            kitList.tick();
        }
    }

    @Override
    public void render(@NonNull GuiGraphics poseStack, int mouseX, int mouseY, float partialTicks) {
        renderBackground(poseStack, mouseX, mouseY, partialTicks);
        poseStack.drawCenteredString(font, title, width / 2, 12, 0xFFF4F7FA);
        super.render(poseStack, mouseX, mouseY, partialTicks);
    }
}

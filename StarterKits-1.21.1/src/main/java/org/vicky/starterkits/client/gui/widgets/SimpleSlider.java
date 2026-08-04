package org.vicky.starterkits.client.gui.widgets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import org.vicky.core.starterkits.client.ComponentUtil;
import org.vicky.starterkits.platform.NeoForgeHacks;

public class SimpleSlider extends AbstractSliderButton {
    private final String label;
    private final ValueChanged onValueChanged;

    public interface ValueChanged {
        void onChange(double value);
    }

    public SimpleSlider(int x, int y, int width, int height, String label, double initialValue, ValueChanged onValueChanged) {
        super(x, y, width, height, NeoForgeHacks.component(ComponentUtil.createTranslated(label, (int) (initialValue * 255))), initialValue);
        this.label = label;
        this.onValueChanged = onValueChanged;
    }

    @Override
    protected void updateMessage() {
        this.setMessage(NeoForgeHacks.component(ComponentUtil.createTranslated(label, (int) (value * 255))));
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        super.onClick(mouseX, mouseY);
        playClickSound();
    }

    @Override
    public void onRelease(double mouseX, double mouseY) {
        super.onRelease(mouseX, mouseY);
        playClickSound(); // Or keep it only in onClick
    }

    private void playClickSound() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.25F, 1.0F);
        }
    }

    @Override
    protected void applyValue() {
        onValueChanged.onChange(value);
    }

    public void setValue(double value) {
        this.value = value;
    }
}

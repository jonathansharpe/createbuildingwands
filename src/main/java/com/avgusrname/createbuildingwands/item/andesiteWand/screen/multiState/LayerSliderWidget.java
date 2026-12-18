package com.avgusrname.createbuildingwands.item.andesiteWand.screen.multiState;

import com.avgusrname.createbuildingwands.CreateBuildingWands;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class LayerSliderWidget extends AbstractSliderButton {
    private final int min, max;
    private final String label;
    private final IntConsumer onCommit;

    public LayerSliderWidget(int x, int y, int width, int height, String label, int min, int max, int initial, IntConsumer onCommit) {
        super(x, y, width, height, Component.empty(), (double)(initial - min) / (max - min));
        this.min = min; this.max = max; this.label = label; this.onCommit = onCommit;
        updateMessage();
    }

    public int getValue() {
        return min + (int) Math.round(value * (max - min));
    }

    public void setValueSilently(int v) {
        this.value = (double) (Math.clamp(v, min, max) - min) / (max - min);
        updateMessage();
    }

    @Override
    protected void updateMessage() {
        setMessage(Component.literal(label + ": " + getValue()));
    }

    @Override
    protected void applyValue() {
        // sent on mouse release instead
    }

    public boolean isDragging() { return this.isFocused() && Minecraft.getInstance().mouseHandler.isLeftPressed(); }

    @Override
    public void onRelease(double mouseX, double mouseY) {
        super.onRelease(mouseX, mouseY);
        CreateBuildingWands.LOGGER.info("[onRelease] triggered");
        onCommit.accept(getValue());
    }

    public void setValue(int newValue) {
        this.value = (double)(newValue - min) / (max - min);
        updateMessage();
    }
}

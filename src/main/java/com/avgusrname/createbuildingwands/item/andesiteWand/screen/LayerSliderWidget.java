package com.avgusrname.createbuildingwands.item.andesiteWand.screen;

import com.avgusrname.createbuildingwands.CreateBuildingWands;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class LayerSliderWidget extends AbstractSliderButton {
    private final int min, max;
    private final String label;
    private final Consumer<Integer> onValueChanged;
    private int lastSent;

    public LayerSliderWidget(int x, int y, int width, int height, String label, int min, int max, int initial, Consumer<Integer> onValueChanged) {
        super(x, y, width, height, Component.empty(), (double)(initial - min) / (max - min));
        this.min = min; this.max = max; this.label = label; this.onValueChanged = onValueChanged;
        this.lastSent = initial;
        updateMessage();
    }

    public int getValue() {
        return min + (int) Math.round(value * (max - min));
    }

    @Override
    protected void updateMessage() {
        setMessage(Component.literal(label + ": " + getValue()));
    }

    @Override
    protected void applyValue() {
        int v = getValue();
        if (v == lastSent) return;
        lastSent = v;
        onValueChanged.accept(v);
    }

    public void setValue(int newValue) {
        int v = Math.clamp(newValue, min, max);
        this.value = (double)(newValue - min) / (max - min);
        this.lastSent = v;
        updateMessage();
    }
}

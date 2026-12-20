package com.avgusrname.createbuildingwands.item.andesiteWand.screen;

import com.avgusrname.createbuildingwands.networking.packet.MultiStateTogglePacket;
import net.minecraft.client.gui.components.AbstractWidget;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.swing.*;
import java.util.function.Consumer;

public class SliderControl implements ConfigControl {
    private final int partIndex;
    private final String propKey;
    private final String label;
    private final int min, max, defaultValue;
    private final String activeCheckKey;
    private LayerSliderWidget slider;
    private int lastSynced = -1;

    public SliderControl(int partIndex, String propKey, String label, int min, int max, int defaultValue) {
        this.partIndex = partIndex; this.propKey = propKey; this.label = label;
        this.min = min; this.max = max; this.defaultValue = defaultValue;
        this.activeCheckKey = propKey;
    }

    @Override public int partIndex() { return partIndex; }
    @Override public int height() { return 20; }

    @Override
    public void init(Consumer<AbstractWidget> add, int x, int y) {
        slider = new LayerSliderWidget(x, y, 80, 20, label, min, max, defaultValue,
                v -> PacketDistributor.sendToServer(
                        new MultiStateTogglePacket("property", propKey + ":" + v)));
        add.accept(slider);
    }

    private int parse(String s) {
        try { return s == null ? 0 : Integer.parseInt(s); } catch (NumberFormatException e) { return 0; }
    }

    @Override
    public void update(WandMaterialComponent c) {
        int current = parse(c.blockStateProps().get(propKey));
        slider.active = current > 0;

        if (current > 0 && current != lastSynced) {
            lastSynced = current;
            slider.setValue(current);
        }
    }
}

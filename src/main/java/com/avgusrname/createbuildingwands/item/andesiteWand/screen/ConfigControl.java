package com.avgusrname.createbuildingwands.item.andesiteWand.screen;

import net.minecraft.client.gui.components.AbstractWidget;

import java.util.function.Consumer;

public interface ConfigControl {
    void init (Consumer<AbstractWidget> add, int originX, int originY);
    void update (WandMaterialComponent component);
    int height();
    default int partIndex() { return -1; }
}

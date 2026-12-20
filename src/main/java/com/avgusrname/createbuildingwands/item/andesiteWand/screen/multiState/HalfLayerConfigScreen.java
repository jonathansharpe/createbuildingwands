package com.avgusrname.createbuildingwands.item.andesiteWand.screen.multiState;

import com.avgusrname.createbuildingwands.item.andesiteWand.screen.ConfigControl;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.LayerSliderWidget;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.SliderControl;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;


public abstract class HalfLayerConfigScreen extends MultiStateConfigScreen<HalfLayerConfigMenu> {

    public HalfLayerConfigScreen(HalfLayerConfigMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 268;
        this.imageHeight = 214;
    }

    @Override
    protected void init() {
        super.init();
    }

    protected String formatKeyName(String key) {
        return switch(key) {
            case "negative_layers" -> "Negative";
            case "positive_layers" -> "Positive";
            default -> key;
        };
    }

    @Override
    protected List<ConfigControl> buildControls() {
        List<ConfigControl> controls = new ArrayList<>(buildPropertyControls());
        controls.add(new SliderControl(0, HalfLayerConfigMenu.NEGATIVE_LAYERS_KEY, "Layers", HalfLayerConfigMenu.MIN_LAYERS, HalfLayerConfigMenu.MAX_LAYERS, HalfLayerConfigMenu.DEFAULT_LAYERS));
        controls.add(new SliderControl(1, HalfLayerConfigMenu.POSITIVE_LAYERS_KEY, "Layers", HalfLayerConfigMenu.MIN_LAYERS, HalfLayerConfigMenu.MAX_LAYERS, HalfLayerConfigMenu.DEFAULT_LAYERS));
        return controls;
    }

    protected abstract List<ConfigControl> buildPropertyControls();

    protected abstract ResourceLocation getTexture();

}

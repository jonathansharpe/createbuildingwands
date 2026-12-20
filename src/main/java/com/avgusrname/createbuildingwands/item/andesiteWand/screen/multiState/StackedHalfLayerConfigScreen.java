package com.avgusrname.createbuildingwands.item.andesiteWand.screen.multiState;

import com.avgusrname.createbuildingwands.CreateBuildingWands;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.ChoiceControl;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.ConfigControl;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public class StackedHalfLayerConfigScreen extends HalfLayerConfigScreen{
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(CreateBuildingWands.MODID, "textures/gui/stacked_half_layer_config.png");

    @Override
    protected void init() {
        super.init();
    }

    @Override
    protected List<ConfigControl> buildPropertyControls() {
        return List.of(new ChoiceControl("facing", List.of("north", "south", "east", "west"), "north"));
    }

    public StackedHalfLayerConfigScreen(HalfLayerConfigMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected ResourceLocation getTexture() { return TEXTURE; }

}

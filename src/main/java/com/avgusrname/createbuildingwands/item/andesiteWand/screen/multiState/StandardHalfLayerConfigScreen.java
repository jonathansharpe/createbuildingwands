package com.avgusrname.createbuildingwands.item.andesiteWand.screen.multiState;

import com.avgusrname.createbuildingwands.CreateBuildingWands;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.ChoiceControl;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.ConfigControl;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.network.chat.Component;

import java.util.List;

public class StandardHalfLayerConfigScreen extends HalfLayerConfigScreen {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(CreateBuildingWands.MODID, "textures/gui/half_layer_config.png");

    public StandardHalfLayerConfigScreen(HalfLayerConfigMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void init() {
        super.init();
    }

    @Override
    protected List<ConfigControl> buildPropertyControls() {
        return List.of(
                new ChoiceControl("axis", List.of("x", "z"), "x"),
                new ChoiceControl("half", List.of("top", "bottom"), "bottom"));
    }

    @Override
    protected ResourceLocation getTexture() { return TEXTURE; }
}

package com.avgusrname.createbuildingwands.item.andesiteWand.screen.multiState;

import com.avgusrname.createbuildingwands.CreateBuildingWands;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.ChoiceControl;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.ConfigControl;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Set;

public class CogConfigScreen extends MultiStateConfigScreen<CogConfigMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(CreateBuildingWands.MODID, "textures/gui/cog_config.png");

    public CogConfigScreen(CogConfigMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        CreateBuildingWands.LOGGER.info("[WandDebug] CogConfigScreen constructor called");
        this.imageWidth = 200;
        this.imageHeight = 180;
    }

    @Override
    protected List<ConfigControl> buildControls() {
        return List.of(new ChoiceControl("axis", List.of("x","y","z"), "y"));
    }

    @Override
    protected ResourceLocation getTexture() { return TEXTURE; }

    @Override protected boolean isPartToggleable(int index) { return false;}

    @Override
    protected String formatKeyName(String key) {
        return switch (key) {
            case "cogwheel" -> "Cogwheel";
            case "shaft" -> "Shaft";
            default -> key;
        };
    }

}

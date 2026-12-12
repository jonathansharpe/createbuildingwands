package com.avgusrname.createbuildingwands.item.andesiteWand.screen.multiState;

import com.avgusrname.createbuildingwands.CreateBuildingWands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class BytePanelConfigScreen extends MultiStateConfigScreen<BytePanelConfigMenu> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(CreateBuildingWands.MODID, "textures/gui/byte_panel_config.png");

    public BytePanelConfigScreen(BytePanelConfigMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 268;
        this.imageHeight = 214;
    }

    @Override
    protected ResourceLocation getTexture() { return TEXTURE; }

    @Override
    protected String formatKeyName(String key) {
        return switch (key) {
            case "bottom_left" -> "Bottom Left";
            case "bottom_right" -> "Bottom Right";
            case "top_left" -> "Top Left";
            case "top_right" -> "Top Right";
            default -> key;
        };
    }
}

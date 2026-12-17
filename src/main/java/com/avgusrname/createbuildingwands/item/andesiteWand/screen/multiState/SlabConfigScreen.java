package com.avgusrname.createbuildingwands.item.andesiteWand.screen.multiState;

import com.avgusrname.createbuildingwands.CreateBuildingWands;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.ChoiceControl;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.ConfigControl;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.WandMaterialComponent;
import com.avgusrname.createbuildingwands.networking.packet.MultiStateTogglePacket;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

public class SlabConfigScreen extends MultiStateConfigScreen<SlabConfigMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            CreateBuildingWands.MODID, "textures/gui/slab_config.png");

    public SlabConfigScreen(SlabConfigMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        CreateBuildingWands.LOGGER.info("[WandDebug] SlabConfigScreen constructor called");
        this.imageWidth = 200;
        this.imageHeight = 180;
    }

    @Override
    protected List<ConfigControl> buildControls() {
        return List.of(new ChoiceControl("axis", List.of("x", "y", "z"), "y"));
    }

    @Override
    protected ResourceLocation getTexture() { return TEXTURE; }

    @Override
    protected String formatKeyName(String key) {
        return switch (key) {
            case "top" -> "Top";
            case "bottom" -> "Bottom";
            default -> key;
        };
    }
}

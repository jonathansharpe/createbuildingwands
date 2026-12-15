package com.avgusrname.createbuildingwands.item.andesiteWand.screen.multiState;

import com.avgusrname.createbuildingwands.CreateBuildingWands;
import com.avgusrname.createbuildingwands.networking.packet.MultiStateTogglePacket;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

public class BytePanelConfigScreen extends MultiStateConfigScreen<BytePanelConfigMenu> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(CreateBuildingWands.MODID, "textures/gui/byte_panel_config.png");

    protected Button btnFacingSouth, btnFacingNorth, btnFacingWest, btnFacingEast, btnFacingUp, btnFacingDown;

    public BytePanelConfigScreen(BytePanelConfigMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 268;
        this.imageHeight = 214;
    }

    protected void initExtraWidgets() {
        int axisY = this.topPos + 70;
        int axisX = this.leftPos + MultiStateConfigMenu.PANEL_INNER_X;

        int btnWidth = 30;

        btnFacingNorth = Button.builder(Component.literal("North"), btn -> sendFacingChange("north")).bounds(axisX, axisY, btnWidth, 20).build();

        btnFacingSouth = Button.builder(Component.literal("South"), btn -> sendFacingChange("south")).bounds(axisX + btnWidth, axisY, btnWidth, 20).build();

        btnFacingWest = Button.builder(Component.literal("West"), btn -> sendFacingChange("west")).bounds(axisX + 2 * btnWidth, axisY, btnWidth, 20).build();

        btnFacingEast = Button.builder(Component.literal("East"), btn -> sendFacingChange("east")).bounds(axisX + 3 * btnWidth, axisY, btnWidth, 20).build();

        btnFacingUp = Button.builder(Component.literal("Up"), btn -> sendFacingChange("up")).bounds(axisX + 4 * btnWidth, axisY, btnWidth, 20).build();

        btnFacingDown = Button.builder(Component.literal("Down"), btn -> sendFacingChange("down")).bounds(axisX + 5 * btnWidth, axisY, btnWidth, 20).build();

        this.addRenderableWidget(btnFacingNorth);
        this.addRenderableWidget(btnFacingSouth);
        this.addRenderableWidget(btnFacingWest);
        this.addRenderableWidget(btnFacingEast);
        this.addRenderableWidget(btnFacingUp);
        this.addRenderableWidget(btnFacingDown);
    }

    private void sendFacingChange(String direction) {
        PacketDistributor.sendToServer(new MultiStateTogglePacket("facing", direction));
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

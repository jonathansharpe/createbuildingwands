package com.avgusrname.createbuildingwands.item.andesiteWand.screen.menus;

import com.avgusrname.createbuildingwands.item.WandMode;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.uiUtils.WandModeScrollWidget;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.copycatUtils.CopycatSpecs;
import com.avgusrname.createbuildingwands.networking.packet.WandPacket;
import com.avgusrname.createbuildingwands.networking.packet.WandPacket.WandCommand;
import com.avgusrname.createbuildingwands.util.WandUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.avgusrname.createbuildingwands.util.WandUtils.INVENTORY_LABEL_HEIGHT;

public class WandConfigScreen extends AbstractContainerScreen<WandConfigMenu> {
    // private static final ResourceLocation GUI_TEXTURE = ResourceLocation.fromNamespaceAndPath(CreateBuildingWands.MODID, "textures/gui/wandconfig/wand_gui.png");

    private static final int MODE_WIDGET_WIDTH = 80;
    private Button configureButton;

    private static final List<Component> WAND_MODE_NAMES = Arrays.stream(WandMode.values())
        .map(WandMode::getDisplayName)
        .collect(Collectors.toList());
    
    // constructor for the wand config screen
    // sets the image width and height, may need to change to not hardcoded
    public WandConfigScreen(WandConfigMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);

        this.imageWidth = WandConfigMenu.PANEL_WIDTH;
        this.imageHeight = menu.getPanelHeight();
    }

    // initializes the screen and adds the mode scroll widget
    @Override
    protected void init() {
        super.init();

        this.titleLabelX = WandConfigMenu.TITLE_X;
        this.titleLabelY = WandConfigMenu.TITLE_Y;
        this.inventoryLabelX = WandConfigMenu.PANEL_PADDING;
        this.inventoryLabelY = menu.getInventoryY() - WandConfigMenu.INVENTORY_LABEL_HEIGHT;

        int modeX = leftPos + WandConfigMenu.MODE_WIDGET_X;
        int modeY = topPos + WandConfigMenu.MODE_ROW_Y;

        WandModeScrollWidget modeWidget = new WandModeScrollWidget(
                modeX, modeY, WAND_MODE_NAMES, menu.getInitialModeIndex(), this::onModeScroll);
        addRenderableWidget(modeWidget);

        int btnX = modeWidget.getX() + modeWidget.getWidth() + WandConfigMenu.SECTION_GAP * 2;
        int btnRight = leftPos + imageWidth - WandConfigMenu.PANEL_PADDING;
        configureButton = Button.builder(Component.literal("No configurable copycat"), b -> {
                    PacketDistributor.sendToServer(new WandPacket(
                            WandCommand.OPEN_MULTISTATE_CONFIG_MENU,
                            0,
                            Optional.empty(),
                            this.menu.getWandHand()));
                })
                .bounds(btnX, modeY, btnRight - btnX, WandConfigMenu.MODE_WIDGET_HEIGHT)
                .build();
        addRenderableWidget(configureButton);
        updateConfigureButton();
    }

    @Override
    public void render(@NotNull GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        updateConfigureButton();
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }

    private void updateConfigureButton() {
        if (configureButton == null) return;
        boolean configurable = CopycatSpecs.forWand(this.menu.getWandItem()).isPresent();

        configureButton.active = configurable;
        configureButton.setMessage(Component.literal(
                configurable ? "Configure Copycat" : "No configurable copycat"));
    }

    // renders all of the labels for the menu
    @Override
    protected void renderLabels(GuiGraphics g, int pMouseX, int pMouseY) {
        super.renderLabels(g, pMouseX, pMouseY);

        int labelX = 8 + (MODE_WIDGET_WIDTH / 2);
        int labelY = 20;

        g.drawCenteredString(
            this.font,
            Component.literal("Mode Selector"),
            labelX,
            labelY,
            0xFFFFFF
        );
    }

    /**
     * handles setting the new mode on the server when the scroll widget is interacted with
     * @param newIndex the index for the new option to be updated to
     */
    private void onModeScroll(int newIndex) {
        WandMode selectedMode = WandMode.values()[newIndex];
        InteractionHand hand = this.menu.getWandHand();

        assert Minecraft.getInstance().player != null;
        Minecraft.getInstance().player.displayClientMessage(
            Component.literal("Wand Mode Set to: " + selectedMode.getDisplayName().getString()),
            true
        );
        
        PacketDistributor.sendToServer(new WandPacket(WandPacket.WandCommand.SET_MODE, 0, Optional.of(selectedMode), hand));
    }

    private void drawSlotFrame(GuiGraphics g, Slot slot) {
        int x = this.leftPos + slot.x - 1;
        int y = this.topPos + slot.y - 1;

        g.fill(x, y, x + 18, y + 18, WandUtils.BORDER_DARK);
        g.fill(x, y, x + 17, y + 17, WandUtils.BORDER_LIGHT);
        g.fill(x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
    }
    
    @Override
    protected void renderBg(GuiGraphics g, float pPartialTick, int pMouseX, int pMouseY) {
        int x = leftPos, y = topPos, r = x + imageWidth, b = y + imageHeight;
        g.fill(x, y, r, b, WandUtils.BORDER_DARK);
        g.fill(x, y, r - 1, b - 1, WandUtils.BORDER_LIGHT);
        g.fill(x + 1, y + 1, r - 1, b - 1, WandUtils.PANEL_COLOR);

        drawSlotFrame(g, this.menu.slots.get(0));
        drawSlotFrame(g, this.menu.slots.get(1));
    }
}

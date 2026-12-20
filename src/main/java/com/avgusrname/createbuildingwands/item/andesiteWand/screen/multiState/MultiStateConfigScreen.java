package com.avgusrname.createbuildingwands.item.andesiteWand.screen.multiState;

import com.avgusrname.createbuildingwands.CreateBuildingWands;
import com.avgusrname.createbuildingwands.component.ModDataComponents;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.ConfigControl;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.LayerSliderWidget;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.WandMaterialComponent;
import com.avgusrname.createbuildingwands.networking.packet.MultiStateTogglePacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public abstract class MultiStateConfigScreen<T extends MultiStateConfigMenu> extends AbstractContainerScreen<T> {
    private List<ConfigControl> controls = List.of();
    protected List<ConfigControl> buildControls() {
        return List.of();
    }

    protected int controlsOriginX() { return MultiStateConfigMenu.PANEL_INNER_X; }
    protected int controlsOriginY() { return 70; }

    protected final Button[] partButtons;

    protected boolean isPartToggleable(int index) { return true; }

    protected MultiStateConfigScreen(T menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.partButtons = new Button[menu.slotCount];
    }

    @Override
    protected void init() {
        super.init();
        CreateBuildingWands.LOGGER.info("[WandDebug] MultiStateConfigScreen init called, slotCount: {}", menu.slotCount);
        this.renderables.clear();

        for (int i = 0; i < menu.slotCount; i++) {
            int[] c = menu.getComponentCoordinates(i);
            int x = leftPos + c[0];
            int y = topPos + c[1];
            String key = menu.getOrderedKeys().get(i);

            if (isPartToggleable(i)) {
                final int index = i;
                partButtons[i] = Button.builder(Component.literal(formatKeyName(key)),
                        b -> onPartButtonClicked(index))
                        .bounds(x, y, MultiStateConfigMenu.PART_WIDGET_WIDTH, MultiStateConfigMenu.BTN_HEIGHT)
                        .build();
                addRenderableWidget(partButtons[i]);
            }
            else {
                StringWidget label = new StringWidget(
                        x, y, MultiStateConfigMenu.PART_WIDGET_WIDTH, MultiStateConfigMenu.BTN_HEIGHT, Component.literal(formatKeyName(key)), this.font);
                label.alignLeft();
                addRenderableWidget(label);
            }
        }

        controls = buildControls();
        int freeY = topPos + controlsOriginY();
        for (ConfigControl control : controls) {
            int part = control.partIndex();
            if (part >= 0) {
                int[] c =  menu.getComponentCoordinates(part);
                int x = leftPos + MultiStateConfigMenu.slotX(c[0]) + MultiStateConfigMenu.SLOT_SIZE + MultiStateConfigMenu.SLOT_GAP;
                int y = topPos + c[1];
                control.init(this::addRenderableWidget, x, y);
            }
            else {
                control.init(this::addRenderableWidget, leftPos + controlsOriginX(), freeY);
                freeY += control.height() + 6;
            }
        }

        updateButtonMessages();
    }

    private int renderCount = 0;
    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (renderCount < 5) {
            CreateBuildingWands.LOGGER.info("[WandDebug] MultiStateConfigScreen render called");
            renderCount++;
        }
        updateButtonMessages();
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
       // int x = (this.width - this.imageWidth) / 2;
       // int y = (this.height - this.imageHeight) / 2;
       // graphics.blit(getTexture(), x, y, 0, 0, this.imageWidth, this.imageHeight);
    }

    private void updateButtonMessages() {
        if (this.minecraft == null || this.minecraft.player == null) return;

        ItemStack syncedWand = this.minecraft.player.getItemInHand(this.menu.getWandHand());
        WandMaterialComponent component = syncedWand.getOrDefault(
                ModDataComponents.WAND_MATERIALS.get(),
                WandMaterialComponent.createEmptyDefault()
        );

        for (int i = 0; i < partButtons.length; i++) {
            Button btn = partButtons[i];
            if (btn == null) continue;

            String key = menu.getOrderedKeys().get(i);
            boolean isActive = menu.isPartActiveFromComponent(component, i);
            btn.setMessage(Component.literal(formatKeyName(key) + (isActive ? ": ON" : ": OFF")));
        }

        controls.forEach(c -> c.update(component));
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        GuiEventListener focused = this.getFocused();
        if (focused instanceof LayerSliderWidget slider && this.isDragging()) {
            return slider.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased (double mouseX, double mouseY, int button) {
        GuiEventListener focused = this.getFocused();
        if (focused instanceof LayerSliderWidget slider) {
            slider.mouseReleased(mouseX, mouseY, button);
            this.setDragging(false);
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (GuiEventListener child: this.children()) {
            if (child instanceof LayerSliderWidget slider && slider.mouseClicked(mouseX, mouseY, button)) {
                this.setFocused(slider);
                this.setDragging(true);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    protected void onPartButtonClicked(int index) {
        PacketDistributor.sendToServer(new MultiStateTogglePacket("toggle", String.valueOf(index)));
    }

    protected void initExtraWidgets() {}
    protected void updateExtraWidgets(WandMaterialComponent component) {}

    protected abstract ResourceLocation getTexture();
    protected abstract String formatKeyName(String key);
}

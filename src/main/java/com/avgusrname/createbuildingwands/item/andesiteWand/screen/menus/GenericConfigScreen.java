package com.avgusrname.createbuildingwands.item.andesiteWand.screen.menus;

import com.avgusrname.createbuildingwands.component.ModDataComponents;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.copycatUtils.PartStyle;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.WandMaterialComponent;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.copycatUtils.CopycatConfigSpec;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.uiUtils.ChoiceControl;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.uiUtils.ConfigControl;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.uiUtils.SliderControl;
import com.avgusrname.createbuildingwands.networking.packet.MultiStateTogglePacket;
import com.avgusrname.createbuildingwands.networking.packet.WandPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GenericConfigScreen extends AbstractContainerScreen<GenericConfigMenu> {

    private static final int PANEL_COLOR = 0xFFC6C6C6;
    private static final int BORDER_LIGHT = 0xFFFFFFFF;
    private static final int BORDER_DARK = 0xFF555555;

    private final CopycatConfigSpec spec;
    private final Button[] partButtons;
    private List<ConfigControl> controls = List.of();

    public GenericConfigScreen(GenericConfigMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.spec = menu.spec();
        this.partButtons = new Button[menu.slotCount];

        int cols = spec.columns();
        int colWidth = MultiStateConfigMenu.PART_WIDGET_WIDTH + MultiStateConfigMenu.SLOT_GAP + MultiStateConfigMenu.SLOT_SIZE + MultiStateConfigMenu.H_SPACING;
        int sliderSpace = spec.partStyle() == PartStyle.COUNT ? 84 : 0;
        this.imageWidth = Math.max(176, MultiStateConfigMenu.PANEL_INNER_X * 2 + cols * (colWidth + sliderSpace));
        this.imageHeight = menu.getHotbarY() + 26;
    }

    @Override
    protected void init() {
        super.init();
        this.inventoryLabelX = 8;
        this.inventoryLabelY = menu.getInventoryY() - 11;
        this.renderables.clear();

        buildPartRows();
        buildControls();
        buildBackButton();
        refresh();
    }

    private void buildBackButton() {
        final int margin = 6;
        final int width = 40;
        final int height = 14;

        int x = this.leftPos + this.imageWidth - margin - width;
        int y = this.topPos + 4;

        addRenderableWidget(Button.builder(Component.literal("Back"), b ->
                PacketDistributor.sendToServer(new WandPacket(
                        WandPacket.WandCommand.OPEN_WAND_CONFIG_MENU,
                        0,
                        Optional.empty(),
                        this.menu.getWandHand())))
                .bounds(x, y, width, height)
                .build());
    }

    private void buildPartRows() {
        for (int i = 0; i < menu.slotCount; i++) {
            int[] c = menu.getComponentCoordinates(i);
            int x = leftPos + c[0];
            int y = topPos + c[1];
            String key = menu.getOrderedKeys().get(i);
            int w = MultiStateConfigMenu.PART_WIDGET_WIDTH;
            int h = MultiStateConfigMenu.BTN_HEIGHT;

            if (spec.partStyle() == PartStyle.FIXED) {
                StringWidget label = new StringWidget(x, y, w, h, Component.literal(formatKey(key)), font);
                label.alignLeft();
                addRenderableWidget(label);
            }
            else {
                final int index = i;
                partButtons[i] = Button.builder(Component.literal(formatKey(key)),
                        b -> PacketDistributor.sendToServer(
                                new MultiStateTogglePacket("toggle", String.valueOf(index))))
                        .bounds(x, y, w, h).build();
                addRenderableWidget(partButtons[i]);
            }
        }
    }

    private void buildControls() {
        List<ConfigControl> all = new ArrayList<>();

        spec.choices().forEach((prop, options) -> {
          String fallback = spec.defaults().getOrDefault(prop, options.get(0));
          all.add(new ChoiceControl(prop, options, fallback));
        });

        if (spec.partStyle().hasSlider()) {
            for (int i = 0; i < spec.partKeys().size(); i++) {
                all.add(new SliderControl(i, spec.partKeys().get(i), "Layers", spec.minCount(), spec.maxCount(), spec.minCount()));
            }
        }
        controls = all;

        int freeY = topPos + controlsOriginY();
        for (ConfigControl control : controls) {
            int part = control.partIndex();
            if (part >= 0) {
                int [] c = menu.getComponentCoordinates(part);
                int x = spec.partStyle().hasMaterialSlot()
                        ? leftPos + MultiStateConfigMenu.slotX(c[0]) + MultiStateConfigMenu.SLOT_SIZE + MultiStateConfigMenu.SLOT_GAP
                        : leftPos + c[0];
                control.init(this::addRenderableWidget, x, topPos + c[1]);
            }
            else {
                control.init(this::addRenderableWidget, leftPos + MultiStateConfigMenu.PANEL_INNER_X, freeY);
                freeY += control.height() + 6;
            }
        }
    }

    private int controlsOriginY() {
        int parts = Math.max(1, spec.partKeys().size());
        int rows = (int) Math.ceil(parts / (double) spec.columns());
        return MultiStateConfigMenu.PANEL_INNER_Y + rows * (MultiStateConfigMenu.BTN_HEIGHT + MultiStateConfigMenu.V_SPACING) + 4;
    }

    private WandMaterialComponent syncedComponent() {
        if (minecraft == null || minecraft.player == null) return WandMaterialComponent.createEmptyDefault();
        return minecraft.player.getItemInHand(menu.getWandHand())
                .getOrDefault(ModDataComponents.WAND_MATERIALS.get(), WandMaterialComponent.createEmptyDefault());
    }

    private void refresh() {
        WandMaterialComponent component = syncedComponent();

        for (int i = 0; i < partButtons.length; i++) {
            Button b = partButtons[i];
            if (b == null) continue;
            boolean on = menu.isPartActiveFromComponent(component, i);
            b.setMessage(Component.literal(formatKey(menu.getOrderedKeys().get(i)) + (on ? ": ON" : ": OFF")));
        }

        controls.forEach(c -> c.update(component));
    }

    @Override
    public void render(@NotNull GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        refresh();
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos, r = x + imageWidth, b = y + imageHeight;
        g.fill(x, y, r, b, BORDER_DARK);
        g.fill(x, y, r - 1, b - 1, BORDER_LIGHT);
        g.fill(x + 1, y + 1, r - 1, b - 1, PANEL_COLOR);

        for (Slot slot : menu.slots) {
            int sx = x + slot.x - 1, sy = y + slot.y - 1;
            g.fill(sx, sy, sx + 18, sy + 18, BORDER_DARK);
            g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF8B8B8B);
        }
    }

    private static String formatKey(String key) {
        StringBuilder sb = new StringBuilder();
        for (String part : key.replace("_layers", "").split("_")) {
            if (part.isEmpty()) continue;
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return sb.toString();
    }
}

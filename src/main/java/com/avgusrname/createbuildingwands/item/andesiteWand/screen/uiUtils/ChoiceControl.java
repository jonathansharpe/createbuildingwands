package com.avgusrname.createbuildingwands.item.andesiteWand.screen.uiUtils;

import com.avgusrname.createbuildingwands.item.andesiteWand.screen.WandMaterialComponent;
import com.avgusrname.createbuildingwands.networking.packet.MultiStateTogglePacket;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class ChoiceControl implements ConfigControl {

    private static final int BUTTON_WIDTH = 30;
    private static final int BUTTON_HEIGHT = 20;
    private static final int GAP = 4;

    private final String propKey;
    private final List<String> options;
    private final String defaultValue;
    private final Map<String, Button> buttons = new LinkedHashMap<>();

    public ChoiceControl(String propKey, List<String> options, String defaultValue) {
        this.propKey = propKey;
        this.options = List.copyOf(options);
        this.defaultValue = defaultValue;
    }

    @Override
    public void init(Consumer<AbstractWidget> addWidget, int x, int y) {
        buttons.clear();
        int cursorX = x;

        for (String option : options) {
            Button button = Button.builder(Component.literal(option.toUpperCase()), btn ->
                    PacketDistributor.sendToServer(
                            new MultiStateTogglePacket("property", propKey + ":" + option)))
                    .bounds(cursorX, y, BUTTON_WIDTH, BUTTON_HEIGHT).build();
            buttons.put(option, button);
            addWidget.accept(button);
            cursorX += BUTTON_WIDTH + GAP;
        }
    }

    private void select(String option) {
        PacketDistributor.sendToServer(
                new MultiStateTogglePacket("property", propKey + ":" + option));
    }

    @Override
    public void update(WandMaterialComponent c) {
        String current = c.blockStateProps().getOrDefault(propKey, defaultValue);
        buttons.forEach((opt, btn) -> btn.active = !opt.equals(current));
    }

    @Override
    public int height() {
        return BUTTON_HEIGHT;
    }
}

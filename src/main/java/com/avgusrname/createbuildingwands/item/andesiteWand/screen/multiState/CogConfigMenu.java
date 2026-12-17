package com.avgusrname.createbuildingwands.item.andesiteWand.screen.multiState;

import com.avgusrname.createbuildingwands.component.ModDataComponents;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.ModMenuTypes;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.WandMaterialComponent;
import com.avgusrname.createbuildingwands.util.WandUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.avgusrname.createbuildingwands.util.WandUtils.getCurrentComponent;

public class CogConfigMenu extends MultiStateConfigMenu{
    public static final List<String> ORDERED_KEYS = List.of("cogwheel", "shaft");
    public static final String AXIS_KEY = "axis";
    public static final String DEFAULT_AXIS = "y";

    public CogConfigMenu(int containerId, Inventory playerInventory, InteractionHand hand) {
        super(ModMenuTypes.COG_CONFIG_MENU.get(), containerId, playerInventory, hand, 2);
        loadSlotsFromWand();
    }

    public CogConfigMenu(int pContainerId, Inventory pPlayerInventory, FriendlyByteBuf pExtraData) {
        this(pContainerId, pPlayerInventory, WandUtils.deserializeHand(pExtraData));
    }

    public static WandMaterialComponent createEmptyDefault() {
        Map<String, String> defaults = new HashMap<>();
        for (String key : ORDERED_KEYS) defaults.put(key, "true");
        defaults.put(AXIS_KEY, DEFAULT_AXIS);
        return new WandMaterialComponent(new CompoundTag(), defaults);
    }

    @Override
    protected int[] getComponentCoordinates(int index) {
        int x = PANEL_INNER_X;
        int y = PANEL_INNER_Y + (index * (BTN_HEIGHT + V_SPACING));
        return new int[]{x, y};
    }

    @Override
    protected Set<String> getEditableProperties() {
        return Set.of("axis");
    }

    @Override
    protected int getInventoryY() { return 100; }

    @Override
    protected int getHotbarY() { return 158; }

    @Override
    protected void onMaterialChanged(int slot, ItemStack stack) {
        saveSlotMaterialToWand(ORDERED_KEYS.get(slot), stack);
    }

    public void handleServerAxisChange(String axis) {
        if (this.wandItem.isEmpty()) return;

        WandMaterialComponent current = getCurrentComponent(this.wandItem);
        this.wandItem.set(ModDataComponents.WAND_MATERIALS.get(), current.withBlockStateProp(AXIS_KEY, axis));
        this.broadcastChanges();
    }

    @Override
    protected boolean isPartActive(int slot) {
        return true;
    }

    @Override
    public List<String> getOrderedKeys() {
        return ORDERED_KEYS;
    }
    @Override
    public @NotNull MenuType<?> getType() { return ModMenuTypes.COG_CONFIG_MENU.get(); }
}

package com.avgusrname.createbuildingwands.item.andesiteWand.screen.multiState;

import com.avgusrname.createbuildingwands.component.ModDataComponents;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.ModMenuTypes;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.WandMaterialComponent;
import com.avgusrname.createbuildingwands.util.WandUtils;
import com.copycatsplus.copycats.content.copycat.byte_panel.CopycatBytePanelBlock;
import net.createmod.ponder.api.PonderPalette;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

import static com.avgusrname.createbuildingwands.util.WandUtils.getCurrentComponent;

public class BytePanelConfigMenu extends MultiStateConfigMenu {
    public static final int SLOT_SIZE = 18;
    public static final int H_SPACING = 12;
    public static final int V_SPACING = 6;

    public static final int PANEL_INNER_X = 12;
    public static final int PANEL_INNER_Y = 18;

    public static final List<String> ORDERED_KEYS = List.of(
            CopycatBytePanelBlock.BOTTOM_LEFT.getName(),
            CopycatBytePanelBlock.BOTTOM_RIGHT.getName(),
            CopycatBytePanelBlock.TOP_LEFT.getName(),
            CopycatBytePanelBlock.TOP_RIGHT.getName()
    );

    public final String FACING_KEY = "facing";
    public final String DEFAULT_FACING = "south";

    public BytePanelConfigMenu(int pContainerId, Inventory pPlayerInventory, FriendlyByteBuf pExtraData) {
        this(pContainerId, pPlayerInventory, WandUtils.deserializeHand(pExtraData));
    }

    public BytePanelConfigMenu(int pContainerId, Inventory pPlayerInventory, InteractionHand pHand) {
        super(ModMenuTypes.BYTE_PANEL_CONFIG_MENU.get(), pContainerId, pPlayerInventory, pHand, 4);
        loadSlotsFromWand();
    }

    @Override
    protected int[] getComponentCoordinates(int index) {
        int row = index % 4;
        int col = index / 4;

        int columnWidth = BTN_WIDTH + 4 + SLOT_SIZE + H_SPACING;

        int x = PANEL_INNER_X + (col * columnWidth);
        int y = PANEL_INNER_Y + (row * (BTN_HEIGHT + V_SPACING));

        return new int[]{x, y};
    }

    @Override
    protected int getInventoryY() { return 132; }

    @Override
    protected int getHotbarY() { return 190; }

    @Override
    protected void onMaterialChanged(int slot, ItemStack stack) {
        saveSlotMaterialToWand(ORDERED_KEYS.get(slot), stack);
    }

    public void handleServerFacingChange(String direction) {
        if (this.wandItem.isEmpty()) return;

        WandMaterialComponent current = getCurrentComponent(this.wandItem);

        this.wandItem.set(ModDataComponents.WAND_MATERIALS.get(), current.withBlockStateProp(FACING_KEY, direction));
        this.broadcastChanges();
    }

    @Override
    protected boolean isPartActive(int slot) {
        WandMaterialComponent component = getCurrentComponent(this.wandItem);
        return component.isActive(ORDERED_KEYS.get(slot));
    }

    @Override
    public List<String> getOrderedKeys() { return ORDERED_KEYS; }

    @Override
    public @NotNull MenuType<?> getType() { return ModMenuTypes.BYTE_PANEL_CONFIG_MENU.get(); }
}

package com.avgusrname.createbuildingwands.item.andesiteWand.screen.menus;

import com.avgusrname.createbuildingwands.CreateBuildingWands;
import com.avgusrname.createbuildingwands.component.ModDataComponents;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.ModMenuTypes;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.copycatUtils.PartStyle;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.WandMaterialComponent;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.copycatUtils.CopycatConfigSpec;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.copycatUtils.CopycatSpecs;
import com.avgusrname.createbuildingwands.util.WandUtils;
import com.copycatsplus.copycats.foundation.copycat.multistate.MaterialItemStorage;
import com.simibubi.create.AllBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.List;

import static com.avgusrname.createbuildingwands.util.WandUtils.getCurrentComponent;

public class GenericConfigMenu extends MultiStateConfigMenu {
    public static final int CHOICE_ROW_HEIGHT = 26;

    public GenericConfigMenu(int id, Inventory inv, InteractionHand hand) {
        super(ModMenuTypes.GENERIC_CONFIG_MENU.get(), id, inv, hand);
    }

    public GenericConfigMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, WandUtils.deserializeHand(buf));
    }

    private static CopycatConfigSpec specFor(Inventory inv, InteractionHand hand) {
        Block block = inv.player.getItemInHand(hand).get(ModDataComponents.WAND_BLOCK_COPYCAT.get());
        return CopycatSpecs.getCopycatItemFromWand(inv.player.getItemInHand(hand)).orElseThrow(
                () -> new IllegalStateException("No config spec for wand block " + block));
    }
    private static int slotCountFor(Inventory inv, InteractionHand hand) {
        return specFor(inv, hand).partKeys().size();
    }

    public CopycatConfigSpec spec() {
        return specFor(player.getInventory(), wandHand);
    }

    public Block getCopycatBlock() {
        return getWandItem().get(ModDataComponents.WAND_BLOCK_COPYCAT.get());
    }

    @Override
    public List<String> getOrderedKeys() {
        return spec().partKeys();
    }

    @Override
    public int[] getComponentCoordinates(int index) {
        CopycatConfigSpec s = spec();
        int rows = rowCount(s);
        int row = index % rows;
        int col = index / rows;
        int colWidth = PART_WIDGET_WIDTH + SLOT_GAP + SLOT_SIZE + H_SPACING + (s.partStyle() == PartStyle.COUNT ? 84 : 0);
        return new int[]{
                PANEL_INNER_X + col * colWidth,
                PANEL_INNER_Y + row * (BTN_HEIGHT + V_SPACING)};
    }

    private static int rowCount(CopycatConfigSpec s) {
        return (int) Math.ceil(s.partKeys().size() / (double) s.columns());
    }

    private static int choiceRows(CopycatConfigSpec s) {
        return (int) s.editableProps().stream()
                .filter(p -> !s.partKeys().contains(p))
                .count();
    }

    @Override
    protected int getInventoryY() {
        CopycatConfigSpec s = spec();
        return PANEL_INNER_Y
                + rowCount(s) * (BTN_HEIGHT + V_SPACING)
                + choiceRows(s) * CHOICE_ROW_HEIGHT
                + 12;
    }

    @Override
    public int getHotbarY() {
        return getInventoryY() + 58;
    }

    @Override
    public boolean isPartActiveFromComponent(WandMaterialComponent c, int slot) {
        CopycatConfigSpec s = spec();
        String value = c.blockStateProps().get(s.partKeys().get(slot));
        return switch (s.partStyle()) {
            case FIXED, SLIDER, NONE -> true;
            case TOGGLE -> "true".equals(value);
            case COUNT -> parseIntOr(value, 0) > 0;
        };
    }

    @Override
    protected boolean isPartActive(int slot) {
        return isPartActiveFromComponent(getCurrentComponent(getWandStack()), slot);
    }

    @Override
    protected void onMaterialChanged(int slot, ItemStack stack) {
        if (isLoading) return;
        saveSlotMaterialToWand(getOrderedKeys().get(slot), stack);;
    }

    @Override
    public void handleServerToggle(int slotId) {
        CopycatConfigSpec s = spec();
        if (!spec.partStyle().hasToggle()) return;
        if (slotId < 0  || slotId >= s.partKeys().size()) return;
        if (getWandItem().isEmpty()) return;

        String key = s.partKeys().get(slotId);
        WandMaterialComponent current = getCurrentComponent(getWandStack());
        boolean nowActive = !isPartActiveFromComponent(current, slotId);

        String value = switch(s.partStyle()) {
            case TOGGLE -> String.valueOf(nowActive);
            case COUNT -> nowActive ? String.valueOf(s.minCount()) : "0";
            default -> throw new IllegalStateException();
        };

        WandMaterialComponent updated = current.withBlockStateProp(key, value);

        if (!nowActive) {
            HolderLookup.Provider registries = player.level().registryAccess();
            MaterialItemStorage storage = updated.toStorage(WandUtils.storageKeys(this.getWandStack()), registries);
            storage.storeMaterialItem(key, new MaterialItemStorage.MaterialItem(
                    AllBlocks.COPYCAT_BASE.getDefaultState(), ItemStack.EMPTY));
            updated = WandMaterialComponent.fromStorage(storage, updated.blockStateProps(), registries);
            materialSlotHandler.setStackInSlot(slotId, ItemStack.EMPTY);
        }
        WandMaterialComponent result = withDerived(updated);
        CreateBuildingWands.LOGGER.info("[toggle] slot={} key={} props={}", slotId, key, result.blockStateProps());

        getWandItem().set(ModDataComponents.WAND_MATERIALS.get(), result);
        broadcastChanges();
    }

    @Override
    public void handleServerPropertyChange(String propKey, String value) {
        CopycatConfigSpec s = spec();
        if (getWandItem().isEmpty()) return;
        if (!s.editableProps().contains(propKey)) return;

        if (s.partStyle() == PartStyle.COUNT && s.partKeys().contains(propKey)) {
            int v = parseIntOr(value, -1);
            if (v < s.minCount() || v > s.maxCount()) return;
        }

        getWandItem().set(ModDataComponents.WAND_MATERIALS.get(),
                getCurrentComponent(getWandStack()).withBlockStateProp(propKey, value));
        broadcastChanges();
    }

    public static int parseIntOr(String s, int fallback) {
        try { return s == null ? fallback : Integer.parseInt(s); }
        catch (NumberFormatException e) { return fallback; }
    }
}


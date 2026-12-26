package com.avgusrname.createbuildingwands.item.andesiteWand.screen.menus;

import com.avgusrname.createbuildingwands.component.ModDataComponents;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.WandMaterialComponent;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.copycatUtils.CopycatConfigSpec;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.copycatUtils.CopycatSpecs;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.copycatUtils.MultiStateMaterialSlotHandler;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.copycatUtils.PartStyle;
import com.avgusrname.createbuildingwands.util.WandUtils;
import com.copycatsplus.copycats.Copycats;
import com.copycatsplus.copycats.foundation.copycat.multistate.MaterialItemStorage;
import com.simibubi.create.AllBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

import java.util.List;

import static com.avgusrname.createbuildingwands.item.andesiteWand.screen.menus.GenericConfigMenu.CHOICE_ROW_HEIGHT;
import static com.avgusrname.createbuildingwands.util.WandUtils.*;

public class MultiStateConfigMenu extends AbstractContainerMenu {

    public static final int BTN_WIDTH = 80, BTN_HEIGHT = 20, SLOT_SIZE = 18;
    public static final int H_SPACING = 12, V_SPACING = 6;
    public static final int PANEL_INNER_X = 12, PANEL_INNER_Y = 18;
    public static final int PART_WIDGET_WIDTH = BTN_WIDTH, SLOT_GAP = 4;
    public static final int SLIDER_SPACE = 84;

    public static int slotX(int widgetX) {
        return widgetX + PART_WIDGET_WIDTH + SLOT_GAP;
    }
    public static int slotY(int widgetY ) {
        return widgetY + (BTN_HEIGHT - SLOT_SIZE) / 2 + 1;
    }

    protected final CopycatConfigSpec spec;
    protected final InteractionHand wandHand;
    protected final Player player;
    protected final MultiStateMaterialSlotHandler materialSlotHandler;
    public final int slotCount;
    protected boolean isLoading = false;

    public MultiStateConfigMenu(MenuType<?> type, int id, Inventory inv, InteractionHand hand) {
        super(type, id);
        this.player = inv.player;
        this.wandHand = hand;
        this.spec = CopycatSpecs.forWand(player.getItemInHand(hand)).orElseThrow(
                () -> new IllegalStateException("No config spec for wand copycat")
        );
        this.slotCount = spec.partStyle().hasMaterialSlot() ? spec.partKeys().size() : 0;

        this.materialSlotHandler = new MultiStateMaterialSlotHandler(
                slotCount, this, this::onMaterialChanged, this::isPartActive);

        for (int i = 0; i < slotCount; i++) {
            int[] c = getComponentCoordinates(i);
            addSlot(new SlotItemHandler(materialSlotHandler, i, slotX(c[0]), slotY(c[1])));
        }
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, getInventoryY() + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, col, 8 + col * 18, getHotbarY()));

        loadSlotsFromWand();
    }

    public CopycatConfigSpec spec() { return spec; }
    public InteractionHand getWandHand() { return wandHand; }
    public ItemStack getWandStack() { return player.getItemInHand(wandHand);}
    public ItemStack getWandItem() { return getWandStack(); }
    public Block getCopycatBlock() { return getWandStack().get(ModDataComponents.WAND_BLOCK_COPYCAT.get()); }
    public List<String> getOrderedKeys() { return spec.partKeys(); }

    private int rowCount() {
        return Math.max(1, (int) Math.ceil(spec.partKeys().size() / (double) spec.columns()));
    }
    private int choiceRows() {
        return (int) spec.editableProps().stream().filter(p -> !spec.partKeys().contains(p)).count();
    }

    protected int[] getComponentCoordinates(int i) {
        int rows = rowCount();
        int row = i % rows, col = i / rows;
        int colWidth = PART_WIDGET_WIDTH + SLOT_GAP + SLOT_SIZE + H_SPACING
                + (spec.partStyle() == PartStyle.COUNT ? SLIDER_SPACE : 0);
        return new int[]{PANEL_INNER_X + col * colWidth, PANEL_INNER_Y + row * (BTN_HEIGHT + V_SPACING)};
    }

    protected int getInventoryY() {
        int partsBottom = PANEL_INNER_Y + rowCount() * (BTN_HEIGHT + V_SPACING);
        int choicesBottom = partsBottom + choiceRows() * CHOICE_ROW_HEIGHT;
        return choicesBottom + SECTION_GAP + INVENTORY_LABEL_HEIGHT;
    }

    public int getHotbarY() { return getInventoryY() + 58; }

    public boolean isPartActiveFromComponent(WandMaterialComponent c, int slot) {
        String v = c.blockStateProps().get(spec.partKeys().get(slot));
        return switch (spec.partStyle()) {
            case FIXED, SLIDER, NONE -> true;
            case TOGGLE -> "true".equals(v);
            case COUNT -> parseIntOr(v, 0) > 0;
        };
    }

    protected boolean isPartActive(int slot) {
        return isPartActiveFromComponent(getCurrentComponent(getWandStack()), slot);
    }

    protected void onMaterialChanged(int slot, ItemStack stack) {
        if (isLoading) return;
        saveSlotMaterialToWand(getOrderedKeys().get(slot), stack);;
    }

    protected static int parseIntOr(String s, int fallback) {
        try { return s == null ? fallback : Integer.parseInt(s); }
        catch (NumberFormatException e) { return fallback; }
    }

    protected void loadSlotsFromWand() {
        isLoading = true;
        try {
            MaterialItemStorage storage = getCurrentComponent(getWandStack())
                    .toStorage(WandUtils.storageKeys(this.getWandStack()), player.level().registryAccess());
            for (int i = 0; i < slotCount; i++) {
                MaterialItemStorage.MaterialItem item = storage.getMaterialItem(getOrderedKeys().get(i));
                if (item == null || item.consumedItem().isEmpty()) continue;
                materialSlotHandler.setStackInSlot(i, item.consumedItem().copy());
            }
        }
        finally {
            isLoading = false;
        }
    }

    protected void saveSlotMaterialToWand(String key, ItemStack consumed) {
        ItemStack wand = getWandStack();
        if (wand.isEmpty()) return;

        WandMaterialComponent current = getCurrentComponent(wand);
        HolderLookup.Provider registries = player.level().registryAccess();
        MaterialItemStorage storage = current.toStorage(WandUtils.storageKeys(wand), registries);

        BlockState newMaterial = AllBlocks.COPYCAT_BASE.getDefaultState();
        if (!consumed.isEmpty() && consumed.getItem() instanceof BlockItem bi) {
            newMaterial = bi.getBlock().defaultBlockState();
        }

        storage.storeMaterialItem(key, new MaterialItemStorage.MaterialItem(
                newMaterial, consumed.isEmpty() ? ItemStack.EMPTY : consumed.copyWithCount(1)));

        wand.set(ModDataComponents.WAND_MATERIALS.get(),
                WandMaterialComponent.fromStorage(storage, current.blockStateProps(), registries));

        this.broadcastChanges();
    }

    protected WandMaterialComponent withDerived(WandMaterialComponent c) {
        return new WandMaterialComponent(c.materialData(), spec.derive().apply(c.blockStateProps()));
    }

    public void handleServerPropertyChange(String propKey, String value) {
        ItemStack wand = getWandStack();
        if (wand.isEmpty() || !spec.editableProps().contains(propKey)) return;

        if (spec.partStyle() == PartStyle.COUNT && spec.partKeys().contains(propKey)) {
            int v = parseIntOr(value, -1);
            if (v < spec.minCount() || v > spec.maxCount()) return;
        }

        WandMaterialComponent updated = getCurrentComponent(getWandStack()).withBlockStateProp(propKey, value);
        wand.set(ModDataComponents.WAND_MATERIALS.get(), withDerived(updated));
        broadcastChanges();
    }

    public void handleServerToggle(int slotId) {
        ItemStack wand = getWandStack();
        if (wand.isEmpty() || spec.partStyle() == PartStyle.FIXED) return;
        if (slotId < 0 || slotId >= slotCount) return;

        String key = spec.partKeys().get(slotId);
        WandMaterialComponent current = getCurrentComponent(wand);
        boolean nowActive = !isPartActiveFromComponent(current, slotId);

        String value = switch (spec.partStyle()) {
            case TOGGLE -> String.valueOf(nowActive);
            case COUNT -> nowActive ? String.valueOf(spec.minCount()) : "0";
            default -> throw new IllegalStateException();
        };

        WandMaterialComponent updated = current.withBlockStateProp(key, value);

        if (!nowActive) {
            HolderLookup.Provider registries = player.level().registryAccess();
            MaterialItemStorage storage = updated.toStorage(WandUtils.storageKeys(wand), registries);
            storage.storeMaterialItem(key, new MaterialItemStorage.MaterialItem(
                    AllBlocks.COPYCAT_BASE.getDefaultState(), ItemStack.EMPTY));
            updated = WandMaterialComponent.fromStorage(storage, updated.blockStateProps(), registries);
            materialSlotHandler.setStackInSlot(slotId, ItemStack.EMPTY);
        }

        wand.set(ModDataComponents.WAND_MATERIALS.get(), withDerived(updated));
        broadcastChanges();
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index >= slotCount) {
            Slot sourceSlot = this.slots.get(index);
            if (sourceSlot.hasItem()) {
                ItemStack stackInSource = sourceSlot.getItem();
                ItemStack stackToMove = stackInSource.copyWithCount(1);

                for (int i = 0; i < slotCount; i++) {
                    if (this.materialSlotHandler.getStackInSlot(i).isEmpty()) {
                        ItemStack result = this.materialSlotHandler.insertItem(i, stackToMove, false);
                        if (!result.isEmpty()) {
                            this.broadcastChanges();
                            break;
                        }
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void clicked(int slotId, int button, @NotNull ClickType clickType, @NotNull Player player) {
        if (slotId >= 0 && slotId < slotCount) {
            Slot targetSlot = this.slots.get(slotId);
            ItemStack carriedStack = this.getCarried();
            String propertyKey = getOrderedKeys().get(slotId);

            if (!carriedStack.isEmpty() && carriedStack.getItem() instanceof BlockItem) {
                if (clickType == ClickType.CLONE || clickType == ClickType.SWAP || clickType == ClickType.THROW) {
                    super.clicked(slotId, button, clickType, player);
                    return;
                }
                ItemStack ghostCopy = carriedStack.copyWithCount(1);
                ItemStack result = this.materialSlotHandler.insertItem(slotId, ghostCopy, false);
                if (!result.isEmpty()) {
                    targetSlot.setChanged();
                    this.saveSlotMaterialToWand(propertyKey, ghostCopy);
                }
                return;
            } else if (carriedStack.isEmpty() && !targetSlot.getItem().isEmpty()) {
                this.materialSlotHandler.setStackInSlot(slotId, ItemStack.EMPTY);
                targetSlot.setChanged();
                this.saveSlotMaterialToWand(propertyKey, ItemStack.EMPTY);
                return;
            }
            return;
        }
        super.clicked(slotId, button, clickType, player);
    }


    @Override
    public boolean stillValid(@NotNull Player player) {
        return true;
    }
}

package com.avgusrname.createbuildingwands.item.andesiteWand.screen.multiState;

import com.avgusrname.createbuildingwands.CreateBuildingWands;
import com.avgusrname.createbuildingwands.component.ModDataComponents;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.WandConfigMenu;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.WandMaterialComponent;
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
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;

import static com.avgusrname.createbuildingwands.util.WandUtils.getCurrentComponent;

public abstract class MultiStateConfigMenu extends AbstractContainerMenu {

    protected final ItemStack wandItem;
    protected final InteractionHand wandHand;
    protected final Player player;
    protected final MultiStateMaterialSlotHandler materialSlotHandler;
    public final int slotCount;

    public static final int BTN_WIDTH = 80;
    public static final int BTN_HEIGHT = 20;
    public static final int SLOT_SIZE = 18;
    public static final int H_SPACING = 12;
    public static final int V_SPACING = 6;
    public static final int PANEL_INNER_X = 12;
    public static final int PANEL_INNER_Y = 18;

    public static final int PART_WIDGET_WIDTH = BTN_WIDTH;
    public static final int SLOT_GAP = 4;

    public static int slotX(int widgetX) { return widgetX + PART_WIDGET_WIDTH + SLOT_GAP; }
    public static int slotY(int widgetY) { return widgetY + (BTN_HEIGHT - SLOT_SIZE) / 2 + 1; }

    protected MultiStateConfigMenu(MenuType<?> type, int containerId, Inventory playerInventory, InteractionHand hand, int slotCount) {
        super(type, containerId);
        this.wandHand = hand;
        this.wandItem = playerInventory.player.getItemInHand(hand);
        this.player = playerInventory.player;
        this.slotCount = slotCount;

        this.materialSlotHandler = new MultiStateMaterialSlotHandler(
                slotCount, this, wandItem, this::onMaterialChanged, this::isPartActive
        );

        for (int i = 0; i < slotCount; i++) {
            int[] c = getComponentCoordinates(i);
            this.addSlot(new SlotItemHandler(materialSlotHandler, i, slotX(c[0]), slotY(c[1])));
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, col * 18, getInventoryY() + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, getHotbarY()));
        }
    }

    public InteractionHand getWandHand() {
        return wandHand;
    }

    public ItemStack getWandItem() {
        return wandItem;
    }

    protected void loadSlotsFromWand() {
        MaterialItemStorage storage = getCurrentComponent(this.wandItem).toStorage(wandItem.get(ModDataComponents.WAND_BLOCK_COPYCAT), player.level().registryAccess());

        for (int i = 0; i < getOrderedKeys().size(); i++) {
            MaterialItemStorage.MaterialItem item = storage.getMaterialItem(getOrderedKeys().get(i));
            if (item == null || item.consumedItem().isEmpty()) continue;
            materialSlotHandler.setStackInSlot(i, item.consumedItem().copy());
        }
    }

    protected void saveSlotMaterialToWand(String propertyKey, ItemStack newConsumedItem) {
        if (this.wandItem.isEmpty()) return;

        WandMaterialComponent current = getCurrentComponent(this.wandItem);
        HolderLookup.Provider registries = player.level().registryAccess();
        MaterialItemStorage storage = current.toStorage(wandItem.get(ModDataComponents.WAND_BLOCK_COPYCAT), registries);

        BlockState newMaterial = AllBlocks.COPYCAT_BASE.getDefaultState();
        if (!newConsumedItem.isEmpty() && newConsumedItem.getItem() instanceof BlockItem blockItem) {
            newMaterial = blockItem.getBlock().defaultBlockState();
        }

        storage.storeMaterialItem(propertyKey, new MaterialItemStorage.MaterialItem(
                newMaterial, newConsumedItem.isEmpty() ? ItemStack.EMPTY : newConsumedItem.copyWithCount(1)));

        this.wandItem.set(ModDataComponents.WAND_MATERIALS.get(),
                WandMaterialComponent.fromStorage(storage, current.blockStateProps(), registries));

        this.broadcastChanges();
    }

    protected Set<String> getEditableProperties() {
        return Set.of();
    }

    // TODO fix the sliders not changing the value
    public void handleServerPropertyChange(String propKey, String value) {
        if (wandItem.isEmpty()) return;
        if (!getEditableProperties().contains(propKey)) return;
        // if statement to check if the property is a positive layers or negative layers
        if (propKey.endsWith("_layers")) {
            try {
                CreateBuildingWands.LOGGER.info("[handleServerPropertyChange] propKey: {}", propKey);
                CreateBuildingWands.LOGGER.info("[handleServerPropertyChange] value: {}", value);
                int v = Integer.parseInt(value);
                CreateBuildingWands.LOGGER.info("[handleServerPropertyChange] v: {}", v);
                if (v < HalfLayerConfigMenu.MIN_LAYERS || v > HalfLayerConfigMenu.MAX_LAYERS) return;
            }
            catch (NumberFormatException e) { return; }
        }

        wandItem.set(ModDataComponents.WAND_MATERIALS.get(),
                getCurrentComponent(wandItem).withBlockStateProp(propKey, value));
        broadcastChanges();
    }

    public void handleServerToggle(int slotId) {
        if (this.wandItem.isEmpty()) return;

        String propertyKey = getOrderedKeys().get(slotId);
        WandMaterialComponent current = getCurrentComponent(this.wandItem);

        boolean nowActive = !current.isActive(propertyKey);
        WandMaterialComponent updated = current.withPartActive(propertyKey, nowActive);

        if (!nowActive) {
            HolderLookup.Provider registries = player.level().registryAccess();
            MaterialItemStorage storage = updated.toStorage(wandItem.get(ModDataComponents.WAND_BLOCK_COPYCAT), registries);
            storage.storeMaterialItem(propertyKey, new MaterialItemStorage.MaterialItem(
                    AllBlocks.COPYCAT_BASE.getDefaultState(), ItemStack.EMPTY
            ));
            updated = WandMaterialComponent.fromStorage(storage, updated.blockStateProps(), registries);
            materialSlotHandler.setStackInSlot(slotId, ItemStack.EMPTY);
        }

        this.wandItem.set(ModDataComponents.WAND_MATERIALS.get(), updated);
        this.broadcastChanges();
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

    protected boolean isPartActiveForDisplay(int slot) {
        return isPartActive(slot);
    }

    public boolean isPartActiveFromComponent(WandMaterialComponent component, int slot) {
        return component.isActive(getOrderedKeys().get(slot));
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return true;
    }

    protected abstract int[] getComponentCoordinates(int index);
    protected abstract int getInventoryY();
    protected abstract int getHotbarY();
    protected abstract void onMaterialChanged(int slot, ItemStack stack);
    protected abstract boolean isPartActive(int slot);
    public abstract List<String> getOrderedKeys();

    public void handleServerAxisChange(String axis) {}
    public void handleServerHalfChange(String half) {}
    public void handleServerFacingChange(String facing) {}
}

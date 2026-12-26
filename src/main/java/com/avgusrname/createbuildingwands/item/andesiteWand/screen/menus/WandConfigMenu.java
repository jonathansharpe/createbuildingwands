package com.avgusrname.createbuildingwands.item.andesiteWand.screen.menus;

import com.avgusrname.createbuildingwands.item.andesiteWand.screen.ModMenuTypes;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.uiUtils.WandBlockSlot;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.WandMaterialComponent;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.uiUtils.WandSlotHandler;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.copycatUtils.CopycatSpecs;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.simibubi.create.content.decoration.copycat.CopycatBlock;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.Block;

import com.avgusrname.createbuildingwands.component.ModDataComponents;
import com.avgusrname.createbuildingwands.item.WandMode;
import com.avgusrname.createbuildingwands.util.WandUtils;

import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.Blocking;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

import static com.avgusrname.createbuildingwands.util.WandUtils.INVENTORY_LABEL_HEIGHT;
import static com.avgusrname.createbuildingwands.util.WandUtils.SECTION_GAP;

public class WandConfigMenu extends AbstractContainerMenu{

    private final InteractionHand wandHand;
    private final ItemStack wandItem;

    private final int initialModeIndex;

    public static final int PANEL_WIDTH = 176;
    public static final int PANEL_PADDING = 8;
    public static final int SECTION_GAP = 4;

    public static final int SLOT_ITEM_SIZE = 16;
    public static final int SLOT_FRAME_INSET = 1;

    public static final int TITLE_X = PANEL_PADDING;
    public static final int TITLE_Y = 6;
    public static final int TITLE_HEIGHT = 1;

    public static final int SLOTS_ROW_Y = TITLE_Y + TITLE_HEIGHT + SECTION_GAP + SLOT_FRAME_INSET;
    public static final int COPYCAT_WAND_SLOT_X = PANEL_WIDTH - PANEL_PADDING - SLOT_FRAME_INSET - SLOT_ITEM_SIZE;
    public static final int REGULAR_WAND_SLOT_X = COPYCAT_WAND_SLOT_X - WandUtils.SLOT_PITCH;
    public static final int REGULAR_WAND_SLOT_Y = SLOTS_ROW_Y;
    public static final int COPYCAT_WAND_SLOT_Y = SLOTS_ROW_Y;

    public static final int MODE_WIDGET_X = PANEL_PADDING;
    public static final int MODE_WIDGET_HEIGHT = 20;
    public static final int MODE_ROW_Y = SLOTS_ROW_Y + SLOT_ITEM_SIZE + SLOT_FRAME_INSET + SECTION_GAP;

    public static final int INVENTORY_LABEL_HEIGHT = 11;

    public WandConfigMenu(int pContainerId, Inventory inv, InteractionHand hand) {
        super (ModMenuTypes.WAND_CONFIG_MENU.get(), pContainerId);

        this.wandHand = hand;
        this.wandItem = inv.player.getItemInHand(hand);

        this.initialModeIndex = this.wandItem.getOrDefault(
                ModDataComponents.WAND_MODE.get(), WandMode.SINGLE).ordinal();

        loadBlockIntoSlot(regularSlotHandler, ModDataComponents.WAND_BLOCK_REGULAR.get());
        this.addSlot(new WandBlockSlot(regularSlotHandler, 0, REGULAR_WAND_SLOT_X, REGULAR_WAND_SLOT_Y));

        Item storedCopycat = WandUtils.getCopycatItem(wandItem);
        if (storedCopycat != null) {
            copycatSlotHandler.setStackInSlot(0, new ItemStack(storedCopycat));
        }
        this.addSlot(new WandBlockSlot(copycatSlotHandler, 0, COPYCAT_WAND_SLOT_X, COPYCAT_WAND_SLOT_Y));

        WandUtils.addPlayerInventory(this::addSlot, inv, 8, getInventoryY());
    }

    private static int contentBottomY() {
        return MODE_ROW_Y + MODE_WIDGET_HEIGHT;
    }

    public int getInventoryY() {
        return contentBottomY() + SECTION_GAP + INVENTORY_LABEL_HEIGHT;
    }

    public int getHotbarY() {
        return WandUtils.hotbarY(getInventoryY());
    }

    public int getPanelHeight() {
        return getHotbarY() + WandUtils.SLOT_PITCH + PANEL_PADDING;
    }

    private void loadBlockIntoSlot(WandSlotHandler handler, DataComponentType<Block> component) {
        Block block = this.wandItem.get(component);
        if (block != null) {
            handler.setStackInSlot(0, new ItemStack(block.asItem()));
        }
    }

    private final WandSlotHandler regularSlotHandler = new WandSlotHandler(
            stack -> stack.getItem() instanceof BlockItem blockItem
                    && !(blockItem.getBlock() instanceof ICopycatBlock)
                    && !(blockItem.getBlock() instanceof CopycatBlock)
                    && (!this.getWandItem().has(ModDataComponents.WAND_BLOCK_COPYCAT.get())
                    || WandUtils.isFullBlock(blockItem.getBlock())),
            this::onRegularSlotChanged
    );

    private void onRegularSlotChanged() {
        ItemStack storedStack = regularSlotHandler.getStackInSlot(0);
        if (storedStack.isEmpty()) {
            wandItem.remove(ModDataComponents.WAND_BLOCK_REGULAR.get());
        } else if (storedStack.getItem() instanceof BlockItem blockItem) {
            wandItem.set(ModDataComponents.WAND_BLOCK_REGULAR.get(), blockItem.getBlock());
        }
        broadcastChanges();
    }

    private final WandSlotHandler copycatSlotHandler = new WandSlotHandler(
            stack -> stack.getItem() instanceof BlockItem blockItem
            && (blockItem.getBlock() instanceof ICopycatBlock
            || blockItem.getBlock() instanceof CopycatBlock),
            this::onCopycatSlotChanged
    );

    private void onCopycatSlotChanged() {
        ItemStack storedStack = copycatSlotHandler.getStackInSlot(0);
        Item newItem = storedStack.isEmpty() ? null : storedStack.getItem();
        Block newBlock = (newItem instanceof BlockItem bi) ? bi.getBlock() : null;
        Item currentItem = WandUtils.getCopycatItem(wandItem);

        if (newItem != currentItem) {
            if (newBlock == null) {
                wandItem.remove(ModDataComponents.WAND_BLOCK_COPYCAT.get());
                wandItem.remove(ModDataComponents.WAND_ITEM_COPYCAT.get());
                wandItem.set(ModDataComponents.WAND_MATERIALS.get(), WandMaterialComponent.createEmptyDefault());
            } else {
                wandItem.set(ModDataComponents.WAND_BLOCK_COPYCAT.get(), newBlock);
                wandItem.set(ModDataComponents.WAND_ITEM_COPYCAT.get(), storedStack.getItem());
                wandItem.set(ModDataComponents.WAND_MATERIALS.get(),
                        CopycatSpecs.get(newItem)
                                .map(s -> new WandMaterialComponent(new CompoundTag(), new HashMap<>(s.defaults())))
                                .orElse(WandMaterialComponent.createEmptyDefault()));
            }
        }
        broadcastChanges();
    }

    private void handleWandSlotClick(int slotId, int button, ClickType clickType, Player player) {
        Slot slot = this.slots.get(slotId);
        WandSlotHandler handler = slotId == 0 ? regularSlotHandler : copycatSlotHandler;
        ItemStack carriedStack = this.getCarried();

        if (clickType == ClickType.THROW || clickType == ClickType.CLONE || clickType == ClickType.SWAP) {
            super.clicked(slotId, button, clickType, player);
            return;
        }
        if (!carriedStack.isEmpty() && carriedStack.getItem() instanceof BlockItem) {
            handler.insertItem(0, carriedStack, false);
            slot.setChanged();
        } else if (carriedStack.isEmpty() && !slot.getItem().isEmpty()) {
            handler.extractItem(0, 1, false);
            slot.setChanged();
        }
    }

    @Override
    public void clicked(int slotId, int button, @NotNull ClickType clickType, @NotNull Player player) {
        if (slotId == 0 || slotId == 1) {
            handleWandSlotClick(slotId, button, clickType, player);
            return;
        }
        super.clicked(slotId, button, clickType, player);
    }

    // getters and setters
    public int getInitialModeIndex() {
        return initialModeIndex;
    }

    public InteractionHand getWandHand() {
        return wandHand;
    }

    public ItemStack getWandItem() {
        return wandItem;
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return pPlayer.getItemInHand(this.wandHand) == this.wandItem;
    }

    /**
     * basically gets the data from the hand that is used elsewhere in packets and stuff
     * @param pExtraData the data from the packet that is then converted to the hand
     * @return the hand that is passed for use later in another constructor
     */
    private static InteractionHand deserializeHand(FriendlyByteBuf pExtraData) {
        if (pExtraData != null) {
            return pExtraData.readEnum(InteractionHand.class);
        }
        return InteractionHand.MAIN_HAND;
    }

    public WandConfigMenu(int pContainerId, Inventory pPlayerInventory, FriendlyByteBuf pExtraData) {
        this(pContainerId, pPlayerInventory, deserializeHand(pExtraData));
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;

        ItemStack stackToMove = slot.getItem().copyWithCount(1);

        if (index == 0 || index == 1) {
            WandSlotHandler handler = index == 0 ? regularSlotHandler : copycatSlotHandler;
            handler.extractItem(0, 1, false);
            slot.setChanged();
            return ItemStack.EMPTY;
        }

        if (!(stackToMove.getItem() instanceof BlockItem)) return ItemStack.EMPTY;

        WandSlotHandler targetHandler = copycatSlotHandler.isItemValid(0, stackToMove)
                ? copycatSlotHandler : regularSlotHandler;
        int targetSlot = copycatSlotHandler.isItemValid(0, stackToMove) ? 1 : 0;

        if (this.slots.get(targetSlot).getItem().isEmpty()) {
            targetHandler.insertItem(0, stackToMove, false);
            this.broadcastChanges();
        }
        return ItemStack.EMPTY;
    }
}

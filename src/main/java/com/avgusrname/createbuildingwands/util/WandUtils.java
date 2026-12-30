package com.avgusrname.createbuildingwands.util;

import com.avgusrname.createbuildingwands.component.ModDataComponents;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.WandMaterialComponent;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.copycatUtils.CopycatSpecs;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.Set;
import java.util.function.Consumer;

public class WandUtils {

    public static final int PANEL_COLOR = 0xFFC6C6C6;
    public static final int BORDER_LIGHT = 0xFFFFFFFF;
    public static final int BORDER_DARK = 0xFF555555;
    public static final int HOTBAR_GAP = 4;
    public static final int SLOT_PITCH = 18;
    public static final int SECTION_GAP = 4;
    public static final int INVENTORY_LABEL_HEIGHT = 11;

    public static boolean isFullBlock(Block block) {
        BlockState state = block.defaultBlockState();
        return Block.isShapeFullBlock(state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
    }
    public static InteractionHand deserializeHand(FriendlyByteBuf pExtraData) {
        if (pExtraData != null) {
            return pExtraData.readEnum(InteractionHand.class);
        }
        return InteractionHand.MAIN_HAND;
    }
    public static Block getCopycatBlock(ItemStack wandStack) {
        return wandStack.get(ModDataComponents.WAND_BLOCK_COPYCAT.get());
    }

    public static Set<String> storageKeys(ItemStack wand) {
        Block block = wand.get(ModDataComponents.WAND_BLOCK_COPYCAT.get());
        if (block instanceof IMultiStateCopycatBlock ms) return ms.storageProperties();

        return CopycatSpecs.getCopycatItemFromWand(wand)
                .filter(s -> s.partStyle().hasMaterialSlot())
                .map(s -> Set.copyOf(s.partKeys()))
                .orElse(Set.of(WandMaterialComponent.SINGLE_PART_KEY));
    }

    @Nullable
    public static Item getCopycatItem(ItemStack wand) {
        Item item = wand.get(ModDataComponents.WAND_ITEM_COPYCAT.get());
        if (item != null) return item;

        Block block = wand.get(ModDataComponents.WAND_BLOCK_COPYCAT.get());
        return block == null ? null : block.asItem();
    }

    public static WandMaterialComponent getCurrentComponent(ItemStack wandItem) {
        return wandItem.getOrDefault(
                ModDataComponents.WAND_MATERIALS.get(),
                WandMaterialComponent.createEmptyDefault()
        );
    }
    public static int hotbarY(int topY) {
        return topY + 3 * SLOT_PITCH + HOTBAR_GAP;
    }
    public static void addPlayerInventory(Consumer<Slot> addSlot, Inventory inv, int x, int topY) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot.accept(new Slot(inv, col + row * 9 + 9, x + col * SLOT_PITCH, topY  + row * SLOT_PITCH));
            }
        }
        int hotbarY = topY + 3 * SLOT_PITCH + HOTBAR_GAP;
        for (int col = 0; col < 9; col++) {
            addSlot.accept(new Slot(inv, col, x + col * SLOT_PITCH, hotbarY));
        }
    }
}

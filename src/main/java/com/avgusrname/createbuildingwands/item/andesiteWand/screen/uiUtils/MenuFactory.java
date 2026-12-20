package com.avgusrname.createbuildingwands.item.andesiteWand.screen.uiUtils;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

@FunctionalInterface
public interface MenuFactory {
    AbstractContainerMenu create(int id, Inventory inv, InteractionHand hand);
}


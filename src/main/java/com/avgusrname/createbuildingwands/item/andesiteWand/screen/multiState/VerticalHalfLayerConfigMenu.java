package com.avgusrname.createbuildingwands.item.andesiteWand.screen.multiState;

import com.avgusrname.createbuildingwands.item.andesiteWand.screen.ModMenuTypes;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.WandMaterialComponent;
import com.avgusrname.createbuildingwands.util.WandUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class VerticalHalfLayerConfigMenu extends HalfLayerConfigMenu {
    public VerticalHalfLayerConfigMenu(int containerId, Inventory playerInventory, InteractionHand hand) {
        super(ModMenuTypes.VERTICAL_HALF_LAYER_CONFIG_MENU.get(), containerId, playerInventory, hand, 2);
        loadSlotsFromWand();
    }

    public VerticalHalfLayerConfigMenu(int pContainerId, Inventory pPlayerInventory, FriendlyByteBuf pExtraData) {
        this(pContainerId, pPlayerInventory, WandUtils.deserializeHand(pExtraData));
    }

    public static WandMaterialComponent createEmptyDefault() {
        Map<String, String> defaults = new HashMap<>();

        defaults.put(FACING_KEY, DEFAULT_FACING);
        defaults.put(NEGATIVE_LAYERS_KEY, String.valueOf(DEFAULT_LAYERS));
        defaults.put(POSITIVE_LAYERS_KEY, String.valueOf(DEFAULT_LAYERS));

        return new WandMaterialComponent(new CompoundTag(), defaults);
    }

    @Override
    public @NotNull MenuType<?> getType() { return ModMenuTypes.VERTICAL_HALF_LAYER_CONFIG_MENU.get(); }
}

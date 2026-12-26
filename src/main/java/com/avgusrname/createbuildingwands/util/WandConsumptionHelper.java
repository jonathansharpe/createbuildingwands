package com.avgusrname.createbuildingwands.util;

import com.avgusrname.createbuildingwands.CreateBuildingWands;
import com.avgusrname.createbuildingwands.component.ModDataComponents;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.copycatUtils.CopycatConfigSpec;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.copycatUtils.CopycatSpecs;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.WandMaterialComponent;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.multistate.MaterialItemStorage;
import com.ibm.icu.impl.ReplaceableUCharacterIterator;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.*;

import static com.avgusrname.createbuildingwands.item.andesiteWand.screen.menus.GenericConfigMenu.parseIntOr;

public class WandConsumptionHelper {
    public WandConsumptionHelper() {
    }

    /**
     * attempts to consume items for placement, and if it doesn't work it sends a message in chat telling the player.
     * will return true if player is in creative and no items will be consumed
     *
     * @param player       the player attempting to place
     * @param wand         the wand trying to place
     * @param blockToPlace block attempting to be placed
     * @param count        number of blocks attempting to be placed
     * @return true if the placement can go through, false if not
     */
    public boolean consumeItemsForPlacement(ServerPlayer player, ItemStack wand, Block blockToPlace, int count) {
        if (player.isCreative()) return true;

        List<ItemStack> required = getRequiredItemsForPlacement(wand, blockToPlace, count, player.level().registryAccess());
        if (!consumeItems(player.getInventory(), required)) {
            player.displayClientMessage(
                    Component.literal("Not enough blocks to complete the placement").withStyle(ChatFormatting.RED), true);
            return false;
        }
        return true;
    }

    /**
     * gets the required materials for placement
     *
     * @param wand         wands data being accessed
     * @param copycatBlock the copycat block
     * @param count        number of full blocks being placed
     * @param registries   the regstries, which gives more context
     * @return list of items that are required for placement
     */
    List<ItemStack> getRequiredItemsForPlacement(ItemStack wand, Block copycatBlock, int count, HolderLookup.Provider registries) {
        List<ItemStack> required = new ArrayList<>();

        // if its a multi state copycat
        if (!(copycatBlock instanceof IMultiStateCopycatBlock multiState)) {
            WandMaterialComponent component = wand.getOrDefault(
                    ModDataComponents.WAND_MATERIALS.get(), WandMaterialComponent.createEmptyDefault()
            );

            int perPlacement = CopycatSpecs.forWand(wand)
                    .filter(s -> s.partStyle().hasSlider())
                    .map(s -> s.partKeys().stream()
                            .mapToInt(k -> parseIntOr(component.blockStateProps().get(k), 0))
                            .sum())
                    .orElse(1);

            perPlacement = Math.max(1, perPlacement);

            required.add(new ItemStack(WandUtils.getCopycatItem(wand), count * perPlacement));

            Block regularBlock = wand.get(ModDataComponents.WAND_BLOCK_REGULAR.get());
            if (regularBlock != null) required.add(new ItemStack(regularBlock.asItem(), count));
            return required;
        }
        WandMaterialComponent component = WandUtils.getCurrentComponent(wand);

        long activeParts = getActiveParts(multiState, component);

        boolean multiply = CopycatSpecs.forWand(wand)
                .map(CopycatConfigSpec::partsMultiplyItemCost)
                .orElse(true);
        int perPlacement = multiply ? (int) activeParts : 1;

        required.add(new ItemStack(WandUtils.getCopycatItem(wand), count * perPlacement));

        MaterialItemStorage storage = component.toStorage(WandUtils.storageKeys(wand), registries);
        Set<Item> seen = new HashSet<>();
        for (String key : multiState.storageProperties()) {
            if (!isValueActive(component.blockStateProps().get(key))) {
                continue;
            }
            MaterialItemStorage.MaterialItem item = storage.getMaterialItem(key);
            if (item == null || item.consumedItem().isEmpty()) {
                continue;
            }
            if (seen.add(item.consumedItem().getItem())) {
                required.add(new ItemStack(item.consumedItem().getItem(), count));
            }
        }

        return required;
    }

    /**
     * returns the number of active parts in a single block, which will tell other methods how many multistate copycat
     * items need to be consumed
     *
     * @param multiState the multistate block attempted to be placed
     * @param component  the wand data
     * @return number of total active parts
     */
    static long getActiveParts(IMultiStateCopycatBlock multiState, WandMaterialComponent component) {
        return multiState.storageProperties().stream()
                .mapToLong(key -> {
                    String value = component.blockStateProps().get(key);
                    if (value == null) return 0;
                    try {
                        return Integer.parseInt(value);
                    } catch (NumberFormatException e) {
                        return "true".equals(value) ? 1 : 0;
                    }
                })
                .sum();
    }

    /**
     * checks if a value is active
     *
     * @param value the value to check in the component
     * @return true if the value is "true", false if not
     */
    boolean isValueActive(String value) {
        if (value == null) return false;
        try {
            return Integer.parseInt(value) > 0;
        } catch (NumberFormatException e) {
            return "true".equals(value);
        }
    }

    /**
     * determines how many instances of a block there are inside a multi state copycat
     *
     * @param wandStorage existing wand storage of the copycat
     * @param beStorage   new storage of the copycat
     */
    static void getSeenItems(MaterialItemStorage wandStorage, MaterialItemStorage beStorage) {
        Set<Item> seenItems = new HashSet<Item>();
        for (String key : wandStorage.getAllProperties()) {
            MaterialItemStorage.MaterialItem item = wandStorage.getMaterialItem(key);
            if (item == null || !item.hasCustomMaterial()) {
                continue;
            }

            Item consumedItemType = item.consumedItem().getItem();
            boolean isDuplicate = !item.consumedItem().isEmpty() && !seenItems.add(consumedItemType);

            MaterialItemStorage.MaterialItem toStore = isDuplicate
                    ? new MaterialItemStorage.MaterialItem(item.material(), ItemStack.EMPTY, item.enableCT())
                    : item;

            beStorage.storeMaterialItem(key, toStore);
        }
    }

    /**
     * checks if any parts of the copycat are active
     *
     * @param copycatBlock      the block to search the storage properties of
     * @param materialComponent the data on the wand that decides what block state/block entity to place
     * @return true if any parts are active, false if none are active
     */

    static boolean isAnyActive(IMultiStateCopycatBlock copycatBlock, WandMaterialComponent materialComponent) {
        return copycatBlock.storageProperties().stream().anyMatch(key -> {
            String value = materialComponent.blockStateProps().get(key);
            if (value == null) return false;
            try {
                return Integer.parseInt(value) > 0;
            } catch (NumberFormatException e) {
                return "true".equals(value);
            }
        });
    }

    /**
     * will check if the items cant be consumed, like if the player doesn't have enough
     *
     * @param inventory players inventory
     * @param required  items required for consumption
     * @return false if items can be consumed, true if they cant
     */
    boolean consumeItems(Inventory inventory, List<ItemStack> required) {
        List<ItemStack> needs = mergeRequirements(required);
        List<int[]> plan = new ArrayList<>();

        for (ItemStack need : needs) {
            int remaining = need.getCount();
            for (int i = 0; i < inventory.getContainerSize() && remaining > 0; i++) {
                ItemStack slot = inventory.getItem(i);
                if (slot.isEmpty() || !ItemStack.isSameItem(slot, need)) continue;
                int take = Math.min(remaining, slot.getCount());
                plan.add(new int[]{i, take});
                remaining -= take;
            }
            if (remaining > 0) return false;
        }

        for (int[] step : plan) {
            inventory.getItem(step[0]).shrink(step[1]);
        }
        return true;
    }

    public boolean canAfford(ServerPlayer player, ItemStack wand, Block block, int count) {
        if (player.isCreative()) return true;
        Inventory inv = player.getInventory();
        for (ItemStack need : mergeRequirements(getRequiredItemsForPlacement(wand, block, count, player.level().registryAccess()))) {
            int have = 0;
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack s = inv.getItem(i);
                if (ItemStack.isSameItem(s, need)) have += s.getCount();
            }
            if (have < need.getCount()) return false;
        }
        return true;
    }

    public void consume(ServerPlayer player, ItemStack wand, Block block, int count) {
        if (player.isCreative()) return;

        consumeItems(player.getInventory(),
                getRequiredItemsForPlacement(wand, block, count, player.level().registryAccess()));
    }

    private static List<ItemStack> mergeRequirements(List<ItemStack> required) {
        List<ItemStack> merged = new ArrayList<>();
        outer:
        for (ItemStack req : required) {
            if (req.isEmpty()) continue;
            for (ItemStack m : merged) {
                if (ItemStack.isSameItem(m, req)) {
                    m.grow(req.getCount());
                    continue outer;
                }
            }
            merged.add(req.copy());
        }
        return merged;
    }
}
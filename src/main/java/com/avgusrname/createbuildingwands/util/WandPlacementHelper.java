package com.avgusrname.createbuildingwands.util;

import com.avgusrname.createbuildingwands.component.ModDataComponents;
import com.avgusrname.createbuildingwands.item.WandMode;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.WandMaterialComponent;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.WandPlacementContext;
import com.avgusrname.createbuildingwands.item.andesiteWand.screen.copycatUtils.CopycatMaterialHelper;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.multistate.MaterialItemStorage;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.core.jmx.Server;

import javax.annotation.Nullable;
import java.util.*;

public class WandPlacementHelper {
    private final CopycatMaterialHelper copycatMaterialHelper;
    private final WandConsumptionHelper wandConsumptionHelper;

    public WandPlacementHelper(CopycatMaterialHelper copycatMaterialHelper, WandConsumptionHelper wandConsumptionHelper) {
        this.copycatMaterialHelper = copycatMaterialHelper;
        this.wandConsumptionHelper = wandConsumptionHelper;
    }

    private boolean placeDoor(Level level, BlockPos pos, BlockState baseState, ItemStack wand) {
        BlockPos upperPos = pos.above();
        BlockState lower = baseState.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
        BlockState upper = baseState.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);

        if (upperPos.getY() >= level.getMaxBuildHeight()) return false;
        if (!level.getBlockState(upperPos).canBeReplaced()) return false;
        if (!lower.canSurvive(level, pos)) return false;

        BlockState oldLower = level.getBlockState(pos);
        BlockState oldUpper = level.getBlockState(upperPos);

        if (!level.setBlock(pos, lower, Block.UPDATE_ALL)) return false;
        if (!level.setBlock(upperPos, upper, Block.UPDATE_ALL)) {
            level.setBlock(pos, oldLower, Block.UPDATE_ALL);
            return false;
        }

        WandMaterialComponent component = wand.getOrDefault(
                ModDataComponents.WAND_MATERIALS.get(), WandMaterialComponent.createEmptyDefault());
        MaterialItemStorage storage = component.toStorage(
                WandUtils.storageKeys(wand), level.registryAccess());

        MaterialItemStorage.MaterialItem lowerItem = storage.getMaterialItem("lower");
        MaterialItemStorage.MaterialItem upperItem = storage.getMaterialItem("upper");

        if (lowerItem != null && upperItem != null && !upperItem.consumedItem().isEmpty()
                && ItemStack.isSameItem(lowerItem.consumedItem(), upperItem.consumedItem())) {
            upperItem = new MaterialItemStorage.MaterialItem(
                    upperItem.material(), ItemStack.EMPTY, upperItem.enableCT()
            );
        }

        copycatMaterialHelper.applyStoredMaterial(level, pos, lowerItem);
        copycatMaterialHelper.applyStoredMaterial(level, upperPos, upperItem);

        copycatMaterialHelper.syncBE(level, pos, level.getBlockEntity(pos), oldLower, lower);
        copycatMaterialHelper.syncBE(level, upperPos, level.getBlockEntity(upperPos), oldUpper, upper);
        return true;
    }

    private boolean placeViaItem(ServerPlayer player, BlockPos pos, Direction face, Item item) {
        ItemStack dummy = new ItemStack(item);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), face, pos, false);
        UseOnContext context = new UseOnContext(player.level(), player, InteractionHand.MAIN_HAND, dummy, hit);

        InteractionResult result = dummy.useOn(context);
        return result.consumesAction();
    }

    @Nullable
    private BlockState getOrientedBlockState(Block block, BlockPlaceContext context) {
        BlockState state = block.getStateForPlacement(context);
        return state != null ? state : block.defaultBlockState();
    }


    /**
     * places one or multiple blocks
     *
     * @param player the player holding the wand
     * @param pos    the position right-clicked by the player holding the wand
     * @param ctx    more context that contains information for the block placement, exists to cut down on parameters
     * @return true if the placement succeeded, false if not
     */

    public boolean placeBlock(ServerPlayer player, BlockPos pos, WandPlacementContext ctx) {

        Level level = player.level();
        if (!level.getBlockState(pos).canBeReplaced()) return false;

        Direction face = ctx.blockPlaceContext().getClickedFace();

        if (!ctx.isCopycat()) {
            return placeViaItem(player, pos, face, ctx.blockToPlace().asItem());
        }

        Block block = ctx.blockToPlace();
        ItemStack wand = player.getItemInHand(InteractionHand.MAIN_HAND);
        WandMaterialComponent component = wand.getOrDefault(ModDataComponents.WAND_MATERIALS.get(), WandMaterialComponent.createEmptyDefault());

        BlockPlaceContext localContext = BlockPlaceContext.at(ctx.blockPlaceContext(), pos, face);
        BlockState finalState = getOrientedBlockState(block, localContext);
        if (finalState == null) return false;

        Set<String> storageKeys = block instanceof IMultiStateCopycatBlock ms ? ms.storageProperties() : Set.of();

        for (Property<?> prop : block.defaultBlockState().getProperties()) {
            if (prop instanceof BooleanProperty b && storageKeys.contains(b.getName())) {
                finalState = finalState.setValue(b, false);
            }
            String value = component.blockStateProps().get(prop.getName());
            if (value != null) {
                finalState = CopycatMaterialHelper.applyProperty(finalState, prop, value);
            }
        }

        if (block instanceof IMultiStateCopycatBlock ms && !WandConsumptionHelper.isAnyActive(ms, component)) {
            player.displayClientMessage(
                    Component.literal("No parts are enabled, cannot place block").withStyle(ChatFormatting.RED), true);
            return false;
        }

        if (finalState.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
            return placeDoor(level, pos, finalState, wand);
        }

        if (!finalState.canSurvive(level, pos)) return false;

        BlockState oldState = level.getBlockState(pos);
        if (!level.setBlock(pos, finalState, Block.UPDATE_NEIGHBORS | Block.UPDATE_KNOWN_SHAPE)) return false;

        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof IMultiStateCopycatBlockEntity multi) {
            multi.init();
            MaterialItemStorage wandStorage = component.toStorage(WandUtils.storageKeys(wand), level.registryAccess());
            WandConsumptionHelper.getSeenItems(wandStorage, multi.getMaterialItemStorage());
        }
        else if (be instanceof ICopycatBlockEntity) {
            Block texture = wand.get(ModDataComponents.WAND_BLOCK_REGULAR.get());
            if (texture != null) {
                copycatMaterialHelper.applyCopycatMaterial(
                        level, pos, texture.defaultBlockState(), new ItemStack(texture.asItem()));
            }
        }
        else {
            return false;
        }

        copycatMaterialHelper.syncBE(level, pos, be, oldState, finalState);
        return true;
    }

    /**
     * places many blocks at a time, according to the user-defined shape
     *
     * @param mode    the shape the player wants to place blocks in, like line, single, plane, etc
     * @param player  player holding the wand
     * @param wand    wand held by the player
     * @param context context or something
     * @return true if the placement succeeded, false if not
     */
    public boolean placeMultiple(WandMode mode, ServerPlayer player, ItemStack wand, BlockPlaceContext context) {
        Level level = player.level();
        if (level.isClientSide) {
            return false;
        }

        Block regularBlock = wand.get(ModDataComponents.WAND_BLOCK_REGULAR.get());
        Block copycatBlock = wand.get(ModDataComponents.WAND_BLOCK_COPYCAT.get());
        boolean useCopycat = copycatBlock != null;
        Block blockToPlace = useCopycat ? copycatBlock : regularBlock;

        if (blockToPlace == null) {
            player.displayClientMessage(
                    Component.literal("No block configured in wand").withStyle(ChatFormatting.RED), true);
            return false;
        }

        if (player.isShiftKeyDown()) {
            if (wand.has(ModDataComponents.WAND_START_POS.get())) {
                wand.remove(ModDataComponents.WAND_START_POS.get());
                player.displayClientMessage(
                        Component.literal(mode.name() + " selection cancelled.").withStyle(ChatFormatting.RED), true);
            }
            return true;
        }

        if (!wand.has(ModDataComponents.WAND_START_POS.get())) {
            wand.set(ModDataComponents.WAND_START_POS.get(), context.getClickedPos());
            player.displayClientMessage(Component.literal("Start position set"), true);
            return true;
        }

        BlockPos startPos = wand.get(ModDataComponents.WAND_START_POS.get());
        BlockPos clickedPos = context.getClickedPos();
        Direction face = context.getClickedFace();

        List<BlockPos> positions = switch (mode) {
            case LINE -> BlockPlaceHelper.lineBlockPositions(startPos, clickedPos);
            case PLANE -> BlockPlaceHelper.planeBlockPositions(startPos, clickedPos, face);
            case CUBE -> BlockPlaceHelper.cubeBlockPositions(startPos, clickedPos);
            default -> List.of();
        };

        if (positions.isEmpty()) return false;

        positions = new ArrayList<>(positions);
        positions.sort(Comparator.comparingInt(BlockPos::getY));

        ItemStack regularStack = regularBlock != null ? new ItemStack(regularBlock.asItem()) : ItemStack.EMPTY;
        WandPlacementContext ctx = new WandPlacementContext(blockToPlace, regularStack, useCopycat, context);

        int placed = 0;
        for (BlockPos p : positions) {
            if (!wandConsumptionHelper.canAfford(player, wand, blockToPlace, 1)) {
                player.displayClientMessage(
                        Component.literal("Ran out of materials").withStyle(ChatFormatting.RED), true);
                break;
            }
            if (placeBlock(player, p, ctx)) {
                wandConsumptionHelper.consume(player, wand, blockToPlace, 1);
                placed++;
            }
        }

        wand.remove(ModDataComponents.WAND_START_POS.get());
        player.displayClientMessage(
                Component.literal("Placed " + placed + " of " + positions.size() + " blocks in a " + mode.name().toLowerCase())
                        .withStyle(ChatFormatting.GREEN), true);
        return placed > 0;
    }
}
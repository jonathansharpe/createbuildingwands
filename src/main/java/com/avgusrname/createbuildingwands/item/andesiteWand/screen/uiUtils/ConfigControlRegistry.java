package com.avgusrname.createbuildingwands.item.andesiteWand.screen.uiUtils;

import com.copycatsplus.copycats.content.copycat.byte_panel.CopycatBytePanelBlock;
import com.copycatsplus.copycats.content.copycat.cogwheel.CopycatCogWheelBlock;
import com.copycatsplus.copycats.content.copycat.corner_slice.CopycatCornerSliceBlock;
import com.copycatsplus.copycats.content.copycat.door.CopycatDoorBlock;
import com.copycatsplus.copycats.content.copycat.half_layer.CopycatHalfLayerBlock;
import com.copycatsplus.copycats.content.copycat.layer.CopycatLayerBlock;
import com.copycatsplus.copycats.content.copycat.slab.CopycatSlabBlock;
import com.copycatsplus.copycats.content.copycat.slice.CopycatSliceBlock;
import com.copycatsplus.copycats.content.copycat.sliding_door.CopycatSlidingDoorBlock;
import com.copycatsplus.copycats.content.copycat.slope_layer.CopycatSlopeLayerBlock;
import com.copycatsplus.copycats.content.copycat.stacked_half_layer.CopycatStackedHalfLayerBlock;
import com.copycatsplus.copycats.content.copycat.vertical_half_layer.CopycatVerticalHalfLayerBlock;
import net.minecraft.world.level.block.Block;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class ConfigControlRegistry {
    private static final Map<Class<? extends Block>, Supplier<List<ConfigControl>>> MAP = new LinkedHashMap<>();

    static {
        MAP.put(CopycatCogWheelBlock.class, () -> List.of(
                new ChoiceControl("axis", List.of("x", "y", "z"), "y") ));
        MAP.put(CopycatHalfLayerBlock.class, () -> List.of(
                new ChoiceControl("axis", List.of("x", "z"), "x"),
                new ChoiceControl("half", List.of("top", "bottom"), "bottom")));
        MAP.put(CopycatSlabBlock.class, () -> List.of(
                new ChoiceControl("axis", List.of("x", "y", "z"), "y")));
        MAP.put(CopycatStackedHalfLayerBlock.class, () -> List.of(
                new ChoiceControl("facing", List.of("north", "south", "east", "west"), "north")));
        MAP.put(CopycatVerticalHalfLayerBlock.class, () -> List.of(
                new ChoiceControl("facing", List.of("north", "south", "east", "west"), "north")));
        MAP.put(CopycatBytePanelBlock.class, () -> List.of(
                new ChoiceControl("facing", List.of("north", "south", "east", "west", "up", "down"), "north")));
        MAP.put(CopycatSliceBlock.class, () -> List.of(
                new ChoiceControl("facing", List.of("north", "south", "east", "west"), "north"),
                new ChoiceControl("half", List.of("top", "bottom"), "bottom")));
        MAP.put(CopycatCornerSliceBlock.class, () -> List.of(
                new ChoiceControl("facing", List.of("north", "south", "east", "west"), "north"),
                new ChoiceControl("half", List.of("top", "bottom"), "bottom")));
        MAP.put(CopycatLayerBlock.class, () -> List.of(
                new ChoiceControl("facing", List.of("north", "south", "east", "west", "up", "down"), "north")));
        MAP.put(CopycatSlopeLayerBlock.class, () -> List.of(
                new ChoiceControl("facing", List.of("north", "south", "east", "west"), "north"),
                new ChoiceControl("half", List.of("top", "bottom"), "bottom")));
        MAP.put(CopycatDoorBlock.class, () -> List.of(
                new ChoiceControl("facing", List.of("north", "south", "east", "west"), "north"),
                new ChoiceControl("hinge", List.of("left", "right"), "left")));
        MAP.put(CopycatSlidingDoorBlock.class, () -> List.of(
                new ChoiceControl("facing", List.of("north", "south", "east", "west"), "north"),
                new ChoiceControl("hinge", List.of("left", "right"), "left")));
    }

    public static List<ConfigControl> get(Block block) {
        for (var e : MAP.entrySet()) {
            if (e.getKey().isInstance(block)) return e.getValue().get();
        }
        return List.of();
    }
}

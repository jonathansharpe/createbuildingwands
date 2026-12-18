package com.avgusrname.createbuildingwands.item.andesiteWand.screen;

import com.copycatsplus.copycats.content.copycat.cogwheel.CopycatCogWheelBlock;
import com.copycatsplus.copycats.content.copycat.half_layer.CopycatHalfLayerBlock;
import com.copycatsplus.copycats.content.copycat.slab.CopycatSlabBlock;
import net.minecraft.world.level.block.Block;

import java.util.*;

public final class CopycatSpecs {
    private static final Map<Class<? extends Block>, CopycatConfigSpec> SPECS = new HashMap<>();
    static {
        SPECS.put(CopycatCogWheelBlock.class, new CopycatConfigSpec(
                List.of("shaft", "cogwheel"),
                false,
                Map.of("axis", "y"),
                Set.of("axis"),
                false,
                "Configure Cog"
        ));
        SPECS.put(CopycatSlabBlock.class, new CopycatConfigSpec(
                List.of("top","bottom"),
                true,
                Map.of("axis", "y"),
                Set.of("axis"),
                true,
                "Configure Slab"
        ));
        SPECS.put(CopycatHalfLayerBlock.class, new CopycatConfigSpec(
                List.of("negative_layers", "positive_layers"),
                true,
                Map.of("axis", "x", "half", "bottom"),
                Set.of("axis", "half"),
                true,
                "Configure Half Layer"
        ));
    }

    private CopycatSpecs() {}

    public static Optional<CopycatConfigSpec> get(Block block) {
        if (block == null) return Optional.empty();

        Class<?> type = block.getClass();
        while (type != null && Block.class.isAssignableFrom(type)) {
            CopycatConfigSpec spec = SPECS.get(type);
            if (spec != null) return Optional.of(spec);
            type = type.getSuperclass();
        }
        return Optional.empty();
    }
}

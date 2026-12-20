package com.avgusrname.createbuildingwands.item.andesiteWand.screen.copycatUtils;

import com.avgusrname.createbuildingwands.item.andesiteWand.screen.menus.GenericConfigMenu;
import com.copycatsplus.copycats.content.copycat.byte_panel.CopycatBytePanelBlock;
import com.copycatsplus.copycats.content.copycat.bytes.CopycatByteBlock;
import com.copycatsplus.copycats.content.copycat.cogwheel.CopycatCogWheelBlock;
import com.copycatsplus.copycats.content.copycat.half_layer.CopycatHalfLayerBlock;
import com.copycatsplus.copycats.content.copycat.slab.CopycatSlabBlock;
import com.copycatsplus.copycats.content.copycat.slice.CopycatSliceBlock;
import com.copycatsplus.copycats.content.copycat.stacked_half_layer.CopycatStackedHalfLayerBlock;
import com.copycatsplus.copycats.content.copycat.vertical_half_layer.CopycatVerticalHalfLayerBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.level.block.Block;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class CopycatSpecs {
    private static final Map<Class< ? extends Block>, CopycatConfigSpec> SPECS = new LinkedHashMap<>();

    // add copycat specs here so the menu knows what to build and the block knows how to place it
    static {
        SPECS.put(CopycatCogWheelBlock.class,
                CopycatConfigSpec.of("Cog", GenericConfigMenu::new)
                        .parts(PartStyle.FIXED, "shaft", "cogwheel")
                        .defaults(Map.of("axis", "y", "shaft", "true", "cogwheel", "true"))
                        .editable("axis")
                        .fixedParts());
        SPECS.put(CopycatByteBlock.class,
                CopycatConfigSpec.of("Byte", GenericConfigMenu::new)
                        .parts(PartStyle.TOGGLE, "top_northwest", "top_northeast", "top_southeast", "top_southwest", "bottom_northwest", "bottom_northeast", "bottom_southeast", "bottom_southwest")
                        .defaults(Map.of())
                        .columns(2)
                        .editable("top_northwest", "top_northeast", "top_southeast", "top_southwest", "bottom_northwest", "bottom_northeast", "bottom_southeast", "bottom_southwest"));
        SPECS.put(CopycatSlabBlock.class,
                CopycatConfigSpec.of("Slab", GenericConfigMenu::new)
                        .parts(PartStyle.TOGGLE, "top", "bottom")
                        .defaults(Map.of("axis", "y"))
                        .editable("axis")
                        .derive(props -> {
                            Map<String, String> m = new HashMap<>(props);
                            boolean top = "true".equals(m.get("top"));
                            boolean bottom = "true".equals(m.get("bottom"));
                            if (top && bottom) m.put("type", "double");
                            else if (top) m.put ("type", "top");
                            else if (bottom) m.put ("type", "bottom");
                            else m.remove("type");
                            return m;
                        }));
        SPECS.put(CopycatHalfLayerBlock.class,
                CopycatConfigSpec.of("Half Layer", GenericConfigMenu::new)
                        .parts(PartStyle.COUNT, "negative_layers", "positive_layers")
                        .defaults(Map.of("axis", "x", "half", "bottom", "negative_layers", "1", "positive_layers", "1"))
                        .editable("axis", "half", "negative_layers", "positive_layers"));
        SPECS.put(CopycatStackedHalfLayerBlock.class,
                CopycatConfigSpec.of("Stacked Half Layer", GenericConfigMenu::new)
                        .parts(PartStyle.COUNT, "negative_layers", "positive_layers")
                        .defaults(Map.of("facing", "north", "negative_layers", "1", "positive_layers", "1"))
                        .editable("facing", "negative_layers", "positive_layers"));
        SPECS.put(CopycatVerticalHalfLayerBlock.class,
                CopycatConfigSpec.of("Vertical Half Layer", GenericConfigMenu::new)
                        .parts(PartStyle.COUNT, "negative_layers", "positive_layers")
                        .defaults(Map.of("facing", "north", "negative_layers", "1", "positive_layers", "1"))
                        .editable("facing", "negative_layers", "positive_layers"));
        SPECS.put(CopycatBytePanelBlock.class,
                CopycatConfigSpec.of("Byte Panel", GenericConfigMenu::new)
                        .parts(PartStyle.TOGGLE, "bottom_left", "bottom_right", "top_left", "top_right")
                        .defaults(Map.of("facing", "south"))
                        .editable("facing", "bottom_left", "bottom_right", "top_left", "top_right"));
        SPECS.put(CopycatSliceBlock.class,
                CopycatConfigSpec.of("Slice", GenericConfigMenu::new)
                        .parts(PartStyle.SLIDER, "layers")
                        .defaults(Map.of("facing", "north", "layers", "1", "half", "bottom"))
                        .editable("facing", "layers", "half"));
    }

    private CopycatSpecs() {}

    public static Optional<CopycatConfigSpec> get (Block block) {
        if (block == null) return Optional.empty();
        for (Map.Entry<Class<? extends Block>, CopycatConfigSpec> e : SPECS.entrySet()) {
            if (e.getKey().isInstance(block)) return Optional.of(e.getValue());
        }
        return Optional.empty();
    }

    public static boolean open(ServerPlayer player, Block block, InteractionHand hand) {
        Optional<CopycatConfigSpec> spec = get(block);
        if (spec.isEmpty()) return false;

        CopycatConfigSpec s = spec.get();
        player.openMenu(new SimpleMenuProvider(
                (id, inv, p) -> s.menuFactory().create(id, inv, hand),
                Component.literal(s.title())
        ), buf -> buf.writeEnum(hand));
        return true;
    }
}

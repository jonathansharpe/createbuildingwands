package com.avgusrname.createbuildingwands.item.andesiteWand.screen.copycatUtils;

import com.avgusrname.createbuildingwands.item.andesiteWand.screen.menus.GenericConfigMenu;
import com.avgusrname.createbuildingwands.util.WandUtils;
import com.copycatsplus.copycats.content.copycat.board.CopycatBoardBlock;
import com.copycatsplus.copycats.content.copycat.byte_panel.CopycatBytePanelBlock;
import com.copycatsplus.copycats.content.copycat.bytes.CopycatByteBlock;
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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.*;
import java.util.function.Predicate;

public final class CopycatSpecs {
    private record Entry(Predicate<Item> matcher, CopycatConfigSpec spec) {}
    private static final List<Entry> ENTRIES = new ArrayList<>();

    private static final String[] FACES = {"up", "down", "north", "south", "east", "west"};

    private static void register(Predicate<Item> matcher, CopycatConfigSpec spec) {
        ENTRIES.add(new Entry(matcher, spec));
    }

    private static Predicate<Item> byClass(Class<? extends Block> c) {
        return i -> i instanceof BlockItem bi && c.isInstance(bi.getBlock());
    }

    private static Predicate<Item> byItemId(String path) {
        return i -> BuiltInRegistries.ITEM.getKey(i).getPath().equals(path);
    }

    private static Map<String, String> allTrue(String... keys) {
        Map<String, String> m = new HashMap<>();
        for (String k : keys) m.put(k, "true");
        return Map.copyOf(m);
    }

    // add copycat specs here so the menu knows what to build and the block knows how to place it
    static {
        register(byClass(CopycatCogWheelBlock.class),
                CopycatConfigSpec.of("Cog", GenericConfigMenu::new)
                        .parts(PartStyle.FIXED, "shaft", "cogwheel")
                        .defaults(Map.of("axis", "y", "shaft", "true", "cogwheel", "true"))
                        .editable("axis")
                        .fixedParts());
        register(byClass(CopycatByteBlock.class),
                CopycatConfigSpec.of("Byte", GenericConfigMenu::new)
                        .parts(PartStyle.TOGGLE, "top_northwest", "top_northeast", "top_southeast", "top_southwest", "bottom_northwest", "bottom_northeast", "bottom_southeast", "bottom_southwest")
                        .defaults(Map.of())
                        .columns(2)
                        .editable("top_northwest", "top_northeast", "top_southeast", "top_southwest", "bottom_northwest", "bottom_northeast", "bottom_southeast", "bottom_southwest"));
        register(byClass(CopycatSlabBlock.class),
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
        register(byClass(CopycatHalfLayerBlock.class),
                CopycatConfigSpec.of("Half Layer", GenericConfigMenu::new)
                        .parts(PartStyle.COUNT, "negative_layers", "positive_layers")
                        .defaults(Map.of("axis", "x", "half", "bottom", "negative_layers", "1", "positive_layers", "1"))
                        .editable("axis", "half", "negative_layers", "positive_layers"));
        register(byClass(CopycatStackedHalfLayerBlock.class),
                CopycatConfigSpec.of("Stacked Half Layer", GenericConfigMenu::new)
                        .parts(PartStyle.COUNT, "negative_layers", "positive_layers")
                        .defaults(Map.of("facing", "north", "negative_layers", "1", "positive_layers", "1"))
                        .editable("facing", "negative_layers", "positive_layers"));
        register(byClass(CopycatVerticalHalfLayerBlock.class),
                CopycatConfigSpec.of("Vertical Half Layer", GenericConfigMenu::new)
                        .parts(PartStyle.COUNT, "negative_layers", "positive_layers")
                        .defaults(Map.of("facing", "north", "negative_layers", "1", "positive_layers", "1"))
                        .editable("facing", "negative_layers", "positive_layers"));
        register(byClass(CopycatBytePanelBlock.class),
                CopycatConfigSpec.of("Byte Panel", GenericConfigMenu::new)
                        .parts(PartStyle.TOGGLE, "bottom_left", "bottom_right", "top_left", "top_right")
                        .defaults(Map.of("facing", "south"))
                        .editable("facing", "bottom_left", "bottom_right", "top_left", "top_right"));
        register(byClass(CopycatSliceBlock.class),
                CopycatConfigSpec.of("Slice", GenericConfigMenu::new)
                        .parts(PartStyle.SLIDER, "layers")
                        .defaults(Map.of("facing", "north", "layers", "1", "half", "bottom"))
                        .editable("facing", "layers", "half"));
        register(byClass(CopycatCornerSliceBlock.class),
                CopycatConfigSpec.of("Corner Slice", GenericConfigMenu::new)
                        .parts(PartStyle.SLIDER, "layers")
                        .defaults(Map.of("facing", "north", "layers", "1", "half", "bottom"))
                        .editable("facing", "layers", "half"));
        register(byClass(CopycatLayerBlock.class),
                CopycatConfigSpec.of("Layer", GenericConfigMenu::new)
                        .parts(PartStyle.SLIDER, "layers")
                        .defaults(Map.of("facing", "up", "layers", "1"))
                        .editable("facing", "layers"));
        register(byItemId("copycat_catwalk"),
                CopycatConfigSpec.of("Catwalk", GenericConfigMenu::new)
                        .parts(PartStyle.FIXED, "down", "east", "west")
                        .defaults(allTrue("down", "east", "west"))
                        .fixedParts());
        register(byItemId("copycat_box"),
                CopycatConfigSpec.of("Box", GenericConfigMenu::new)
                        .parts(PartStyle.FIXED, FACES).columns(2)
                        .defaults(allTrue(FACES))
                        .fixedParts());
        register(byItemId("copycat_board"),
                CopycatConfigSpec.of("Board", GenericConfigMenu::new)
                        .columns(2)
                        .parts(PartStyle.TOGGLE, FACES));
        register(byClass(CopycatSlopeLayerBlock.class),
                CopycatConfigSpec.of("Slope Layer", GenericConfigMenu::new)
                        .parts(PartStyle.SLIDER, "layers")
                        .defaults(Map.of("facing", "up", "layers", "1", "half", "bottom"))
                        .editable("layers", "facing", "half"));
        register(byClass(CopycatDoorBlock.class),
                CopycatConfigSpec.of("Door", GenericConfigMenu::new)
                        .parts(PartStyle.FIXED, "lower", "upper")
                        .defaults(Map.of("facing", "north", "hinge", "left"))
                        .editable("facing", "hinge"));
        register(byClass(CopycatSlidingDoorBlock.class),
                CopycatConfigSpec.of("Sliding Door", GenericConfigMenu::new)
                        .parts(PartStyle.FIXED, "lower", "upper")
                        .defaults(Map.of("facing", "north", "hinge", "left"))
                        .editable("facing", "hinge"));
    }

    private CopycatSpecs() {}

    public static Optional<CopycatConfigSpec> get (Item item) {
        if (item == null) return Optional.empty();
        for (Entry e : ENTRIES) {
            if (e.matcher().test(item)) return Optional.of(e.spec());
        }
        return Optional.empty();
    }

    public static Optional<CopycatConfigSpec> forWand(ItemStack wand) {
        return get(WandUtils.getCopycatItem(wand));
    }

    public static boolean open(ServerPlayer player, ItemStack wand, InteractionHand hand) {
        Optional<CopycatConfigSpec> spec = forWand(wand);
        if (spec.isEmpty()) return false;
        CopycatConfigSpec s = spec.get();
        player.openMenu(new SimpleMenuProvider(
                (id, inv, p) -> s.menuFactory().create(id, inv, hand),
                Component.literal(s.title())
        ), buf -> buf.writeEnum(hand));
        return true;
    }
}

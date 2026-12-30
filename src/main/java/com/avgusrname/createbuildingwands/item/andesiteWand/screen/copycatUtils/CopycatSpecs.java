package com.avgusrname.createbuildingwands.item.andesiteWand.screen.copycatUtils;

import com.avgusrname.createbuildingwands.item.andesiteWand.screen.menus.GenericConfigMenu;
import com.avgusrname.createbuildingwands.util.WandUtils;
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
import java.util.*;
import java.util.function.Predicate;

import com.copycatsplus.copycats.content.copycat.vertical_slice.CopycatVerticalSliceBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/**
 * This class defines what specifications each copycat block should have, setting the groundwork for the menu layout.
 */
public final class CopycatSpecs {
  private record Entry(Predicate<Item> matcher, CopycatConfigSpec spec) {
  }

  private static final List<Entry> ENTRIES = new ArrayList<>();

  private static final String[] FACES = {
      "up",
      "down",
      "north",
      "south",
      "east",
      "west"
  };

  private static final String[] BYTE_PARTS = {
      "top_northwest",
      "top_northeast",
      "top_southeast",
      "top_southwest",
      "bottom_northwest",
      "bottom_northeast",
      "bottom_southeast",
      "bottom_southwest"
  };

  private static final String[] BOTH_LAYERS = {
      "negative_layers",
      "positive_layers"
  };

  private static final Map<String, String> DOOR_DEFAULTS = Map.of(
      "facing", "north",
      "hinge", "left"
  );

  private static final String[] DOOR_PARTS = {
      "upper",
      "lower"
  };

  private static final String[] DOOR_PARTS_EDITABLE = {
      "hinge",
      "facing"
  };

  private static void register(final Predicate<Item> matcher, final CopycatConfigSpec spec) {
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
    for (String k : keys) {
      m.put(k, "true");
    }
    return Map.copyOf(m);
  }

  // add copycat specs here so the menu knows what to build and the block knows how to place it
  static {
    register(byClass(CopycatCogWheelBlock.class),
        CopycatConfigSpec.of("Cog", GenericConfigMenu::new)
            .parts(PartStyle.FIXED, "shaft", "cogwheel")
            .defaults(Map.of("axis", "y", "shaft", "true", "cogwheel", "true"))
            .choice("axis", "x", "y", "z")
            .fixedParts());
    register(byClass(CopycatByteBlock.class),
        CopycatConfigSpec.of("Byte", GenericConfigMenu::new)
            .parts(PartStyle.TOGGLE, BYTE_PARTS)
            .defaults(Map.of())
            .columns(2)
            .editable(BYTE_PARTS));
    register(byClass(CopycatSlabBlock.class),
        CopycatConfigSpec.of("Slab", GenericConfigMenu::new)
            .parts(PartStyle.TOGGLE, "top", "bottom")
            .defaults(Map.of("axis", "y"))
            .choice("axis", "x", "y", "z")
            .derive(props -> {
              Map<String, String> m = new HashMap<>(props);
              boolean top = "true".equals(m.get("top"));
              boolean bottom = "true".equals(m.get("bottom"));
              if (top && bottom) {
                m.put("type", "double");
              } else if (top) {
                m.put("type", "top");
              } else if (bottom) {
                m.put("type", "bottom");
              } else {
                m.remove("type");
              }
              return m;
            }));
    register(byClass(CopycatHalfLayerBlock.class),
        CopycatConfigSpec.of("Half Layer", GenericConfigMenu::new)
            .parts(PartStyle.COUNT, BOTH_LAYERS)
            .defaults(Map.of("axis", "x", "half", "bottom", "negative_layers", "1", "positive_layers", "1"))
            .choice("axis", "x", "z")
            .choice("half", "top", "bottom")
            .editable("negative_layers", "positive_layers"));
    register(byClass(CopycatStackedHalfLayerBlock.class),
        CopycatConfigSpec.of("Stacked Half Layer", GenericConfigMenu::new)
            .parts(PartStyle.COUNT, BOTH_LAYERS)
            .choice("facing", "north", "south", "east", "west")
            .defaults(Map.of("facing", "north", "negative_layers", "1", "positive_layers", "1"))
            .editable("negative_layers", "positive_layers"));
    register(byClass(CopycatVerticalHalfLayerBlock.class),
        CopycatConfigSpec.of("Vertical Half Layer", GenericConfigMenu::new)
            .parts(PartStyle.COUNT, BOTH_LAYERS)
            .defaults(Map.of("facing", "north", "negative_layers", "1", "positive_layers", "1"))
            .choice("facing", "north", "south", "east", "west")
            .editable("negative_layers", "positive_layers"));
    register(byClass(CopycatBytePanelBlock.class),
        CopycatConfigSpec.of("Byte Panel", GenericConfigMenu::new)
            .parts(PartStyle.TOGGLE, "bottom_left", "bottom_right", "top_left", "top_right")
            .defaults(Map.of("facing", "south"))
            .choice("facing", "north", "south", "east", "west")
            .editable("bottom_left", "bottom_right", "top_left", "top_right"));
    register(byClass(CopycatSliceBlock.class),
        CopycatConfigSpec.of("Slice", GenericConfigMenu::new)
            .parts(PartStyle.SLIDER, "layers")
            .defaults(Map.of("facing", "north", "layers", "1", "half", "bottom"))
            .choice("facing", "north", "south", "east", "west")
            .choice("half", "top", "bottom")
            .editable("layers"));
    register(byClass(CopycatVerticalSliceBlock.class),
        CopycatConfigSpec.of("Slice", GenericConfigMenu::new)
            .parts(PartStyle.SLIDER, "layers")
            .defaults(Map.of("facing", "north", "layers", "1"))
            .choice("facing", "north", "south", "east", "west")
            .editable("layers"));
    register(byClass(CopycatCornerSliceBlock.class),
        CopycatConfigSpec.of("Corner Slice", GenericConfigMenu::new)
            .parts(PartStyle.SLIDER, "layers")
            .defaults(Map.of("facing", "north", "layers", "1", "half", "bottom"))
            .choice("half", "top", "bottom")
            .choice("facing", "north", "south", "east", "west")
            .editable("layers"));
    register(byClass(CopycatLayerBlock.class),
        CopycatConfigSpec.of("Layer", GenericConfigMenu::new)
            .parts(PartStyle.SLIDER, "layers")
            .defaults(Map.of("facing", "up", "layers", "1"))
            .choice("facing", "up", "down", "north", "south", "east", "west")
            .editable("layers"));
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
            .choice("facing", "north", "south", "east", "west")
            .choice("half", "top", "bottom")
            .editable("layers"));
    register(byClass(CopycatDoorBlock.class),
        CopycatConfigSpec.of("Door", GenericConfigMenu::new)
            .parts(PartStyle.FIXED, DOOR_PARTS)
            .choice("facing", "north", "south", "east", "west")
            .choice("hinge", "left", "right")
            .defaults(DOOR_DEFAULTS));
    register(byClass(CopycatSlidingDoorBlock.class),
        CopycatConfigSpec.of("Sliding Door", GenericConfigMenu::new)
            .parts(PartStyle.FIXED, DOOR_PARTS)
            .choice("facing", "north", "south", "east", "west")
            .choice("hinge", "left", "right")
            .defaults(DOOR_DEFAULTS));
  }

  private CopycatSpecs() {
  }

  /**
   * Yields the specifications of a given copycat item.
   * @param item The copycat whose specifications are being requested of.
   * @return The specifications of the copycat.
   */
  public static Optional<CopycatConfigSpec> get(Item item) {
    if (item == null) return Optional.empty();
    for (Entry e : ENTRIES) {
      if (e.matcher().test(item)) return Optional.of(e.spec());
    }
    return Optional.empty();
  }

  /**
   * Yields the copycat item inside the given wand.
   * @param wand The wand ItemStack.
   * @return The copycat item, if any, contained within the given wand.
   */
  public static Optional<CopycatConfigSpec> getCopycatItemFromWand(ItemStack wand) {
    return get(WandUtils.getCopycatItem(wand));
  }

  /**
   * Used to open the menu for a copycat configuration.
   * @param player The player needed for the operation.
   * @param wand The wand needed for the operation.
   * @param hand The hand needed for the operation.
   * @return Returns true if the menu exists, false if it doesn't.
   */
  public static boolean open(ServerPlayer player, ItemStack wand, InteractionHand hand) {
    Optional<CopycatConfigSpec> spec = getCopycatItemFromWand(wand);
    if (spec.isEmpty()) return false;
    CopycatConfigSpec s = spec.get();
    player.openMenu(new SimpleMenuProvider(
        (id, inv, p) -> s.menuFactory().create(id, inv, hand),
        Component.literal(s.title())
    ), buf -> buf.writeEnum(hand));
    return true;
  }
}

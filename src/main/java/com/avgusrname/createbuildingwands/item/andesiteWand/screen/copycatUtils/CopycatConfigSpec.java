package com.avgusrname.createbuildingwands.item.andesiteWand.screen.copycatUtils;

import com.avgusrname.createbuildingwands.item.andesiteWand.screen.uiUtils.MenuFactory;

import java.lang.reflect.Array;
import java.util.*;
import java.util.function.UnaryOperator;

public record CopycatConfigSpec(
        String name,
        MenuFactory menuFactory,
        List<String> partKeys,
        PartStyle partStyle,
        int columns,
        Map<String, String> defaults,
        Set<String> editableProps,
        boolean partsMultiplyItemCost,
        int minCount,
        int maxCount,
        UnaryOperator<Map<String, String>> derive,
        Map<String, List<String>> choices) {

    public static CopycatConfigSpec of (String name, MenuFactory f) {
        return new CopycatConfigSpec(name, f, List.of(), PartStyle.TOGGLE, 1, Map.of(), Set.of(), true, 1, 8,
            UnaryOperator.identity(), Map.of());
    }

    public CopycatConfigSpec parts (PartStyle style, String... keys) {
        return new CopycatConfigSpec(name, menuFactory, List.of(keys), style, columns, defaults, editableProps,
            partsMultiplyItemCost, minCount, maxCount, UnaryOperator.identity(), choices);
    }

    public CopycatConfigSpec columns(int c) {
        return new CopycatConfigSpec(name, menuFactory, partKeys, partStyle, c, defaults, editableProps,
            partsMultiplyItemCost, minCount, maxCount, UnaryOperator.identity(),choices);
    }

    public CopycatConfigSpec defaults(Map<String, String> d) {
        return new CopycatConfigSpec(name, menuFactory, partKeys, partStyle, columns, Map.copyOf(d), editableProps,
            partsMultiplyItemCost, minCount, maxCount, UnaryOperator.identity(), choices);
    }

    public CopycatConfigSpec editable(String... keys) {
      Set<String> merged = new HashSet<>(editableProps);
      merged.addAll(Arrays.asList(keys));
        return new CopycatConfigSpec(name, menuFactory, partKeys, partStyle, columns, defaults, Set.copyOf(merged),
            partsMultiplyItemCost, minCount, maxCount, UnaryOperator.identity(), choices);
    }

    public CopycatConfigSpec fixedParts() {
        return new CopycatConfigSpec(name, menuFactory, partKeys, partStyle, columns, defaults, editableProps, false,
            minCount, maxCount, UnaryOperator.identity(), choices);
    }

    public CopycatConfigSpec countRange(int min, int max) {
        return new CopycatConfigSpec(name, menuFactory, partKeys, partStyle, columns, defaults, editableProps,
            partsMultiplyItemCost, min, max, UnaryOperator.identity(), choices);
    }

    public CopycatConfigSpec derive(UnaryOperator<Map<String, String>> d) {
        return new CopycatConfigSpec(name, menuFactory, partKeys, partStyle, columns, defaults, editableProps,
            partsMultiplyItemCost, minCount, maxCount, d, choices);
    }

    public CopycatConfigSpec choice(String prop, String... options) {
      Map<String, List<String>> c = new LinkedHashMap<>(choices);
      c.put(prop, List.of(options));

      Set<String> editable = new HashSet<>(editableProps);
      editable.add(prop);

      return new CopycatConfigSpec(name, menuFactory, partKeys, partStyle, columns, defaults, Set.copyOf(editable),
          partsMultiplyItemCost, minCount, maxCount, derive, Collections.unmodifiableMap(c));
    }

    public String title() {
        return name + " Configuration";
    }

    public String buttonLabel() {
        return "Configure " + name;
    }

}

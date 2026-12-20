package com.avgusrname.createbuildingwands.item.andesiteWand.screen.copycatUtils;

import com.avgusrname.createbuildingwands.item.andesiteWand.screen.uiUtils.MenuFactory;

import java.util.List;
import java.util.Map;
import java.util.Set;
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
        UnaryOperator<Map<String, String>> derive) {

    public static CopycatConfigSpec of (String name, MenuFactory f) {
        return new CopycatConfigSpec(name, f, List.of(), PartStyle.TOGGLE, 1, Map.of(), Set.of(), true, 1, 8, UnaryOperator.identity());
    }

    public CopycatConfigSpec parts (PartStyle style, String... keys) {
        return new CopycatConfigSpec(name, menuFactory, List.of(keys), style, columns, defaults, editableProps, partsMultiplyItemCost, minCount, maxCount, UnaryOperator.identity());
    }

    public CopycatConfigSpec columns(int c) {
        return new CopycatConfigSpec(name, menuFactory, partKeys, partStyle, c, defaults, editableProps, partsMultiplyItemCost, minCount, maxCount, UnaryOperator.identity());
    }

    public CopycatConfigSpec defaults(Map<String, String> d) {
        return new CopycatConfigSpec(name, menuFactory, partKeys, partStyle, columns, Map.copyOf(d), editableProps, partsMultiplyItemCost, minCount, maxCount, UnaryOperator.identity());
    }

    public CopycatConfigSpec editable(String... keys) {
        return new CopycatConfigSpec(name, menuFactory, partKeys, partStyle, columns, defaults, Set.of(keys), partsMultiplyItemCost, minCount, maxCount, UnaryOperator.identity());
    }

    public CopycatConfigSpec fixedParts() {
        return new CopycatConfigSpec(name, menuFactory, partKeys, partStyle, columns, defaults, editableProps, false, minCount, maxCount, UnaryOperator.identity());
    }

    public CopycatConfigSpec countRange(int min, int max) {
        return new CopycatConfigSpec(name, menuFactory, partKeys, partStyle, columns, defaults, editableProps, partsMultiplyItemCost, min, max, UnaryOperator.identity());
    }

    public CopycatConfigSpec derive(UnaryOperator<Map<String, String>> d) {
        return new CopycatConfigSpec(name, menuFactory, partKeys, partStyle, columns, defaults, editableProps, partsMultiplyItemCost, minCount, maxCount, d);
    }

    public String title() {
        return name + " Configuration";
    }

    public String buttonLabel() {
        return "Configure " + name;
    }

}

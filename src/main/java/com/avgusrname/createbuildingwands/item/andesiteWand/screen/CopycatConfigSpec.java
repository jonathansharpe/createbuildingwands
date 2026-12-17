package com.avgusrname.createbuildingwands.item.andesiteWand.screen;

import java.util.List;
import java.util.Map;
import java.util.Set;

public record CopycatConfigSpec(
    List<String> partKeys,
    boolean toggleableParts,
    Map<String, String> defaults,
    Set<String> editableProps,
    boolean partsMultiplyItemCost,
    String label
) {}
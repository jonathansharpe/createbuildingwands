package com.avgusrname.createbuildingwands.item.andesiteWand.screen.copycatUtils;

public enum PartStyle {
    TOGGLE  (true,  true,   false),
    COUNT   (true,  true,   true),
    FIXED   (false, true,   false),
    SLIDER  (false, false,  true),
    NONE    (false, false,  false);

    private final boolean toggle, materialSlot, slider;
    PartStyle(boolean t, boolean m, boolean s) { toggle = t; materialSlot = m; slider = s; }
    public boolean hasToggle()          { return toggle; }
    public boolean hasMaterialSlot()    { return materialSlot; }
    public boolean hasSlider()          { return slider; }
}

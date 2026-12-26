package com.koma.client.module;

public enum ModuleCategory {
    COMBAT("Combat"),
    VISUALS("Visuals"),
    HUD("HUD"),
    PERFORMANCE("Performance"),
    INTERFACE("Interface");

    private final String displayName;

    ModuleCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

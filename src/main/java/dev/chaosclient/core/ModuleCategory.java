package dev.chaosclient.core;

public enum ModuleCategory {
    COMBAT("Combat"),
    MOVEMENT("Movement"),
    WORLD("World"),
    PLAYER("Player"),
    TROLLING("Trolling");

    private final String displayName;

    ModuleCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

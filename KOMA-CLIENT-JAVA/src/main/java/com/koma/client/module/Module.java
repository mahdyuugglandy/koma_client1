package com.koma.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Base class for every KOMA CLIENT 1.0 feature module.
 */
public abstract class Module {
    private final String id;
    private final String name;
    private final ModuleCategory category;
    private final String description;
    private final List<ModuleSetting> settings = new ArrayList<ModuleSetting>();

    private boolean enabled;
    private int keyCode;

    protected Module(String id, String name, ModuleCategory category, String description, boolean defaultEnabled, int defaultKey) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.enabled = defaultEnabled;
        this.keyCode = defaultKey;
    }

    protected ModuleSetting addSetting(ModuleSetting setting) {
        settings.add(setting);
        return setting;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public ModuleCategory getCategory() { return category; }
    public String getDescription() { return description; }
    public boolean isEnabled() { return enabled; }
    public int getKeyCode() { return keyCode; }
    public List<ModuleSetting> getSettings() { return Collections.unmodifiableList(settings); }

    public void setEnabled(boolean enabled) {
        if (this.enabled != enabled) {
            this.enabled = enabled;
            if (enabled) {
                onEnable();
            } else {
                onDisable();
            }
        }
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setKeyCode(int keyCode) {
        this.keyCode = keyCode;
    }

    protected void onEnable() {}
    protected void onDisable() {}
}

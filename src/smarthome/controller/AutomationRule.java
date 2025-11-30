package smarthome.controller;

import java.util.function.BooleanSupplier;

public class AutomationRule {
    private String ruleName;
    private BooleanSupplier condition;
    private Runnable action;
    private boolean enabled;
    
    public AutomationRule(String ruleName, BooleanSupplier condition, Runnable action) {
        this.ruleName = ruleName;
        this.condition = condition;
        this.action = action;
        this.enabled = true;
    }
    
    public void execute() {
        if (enabled && condition.getAsBoolean()) {
            action.run();
        }
    }
    
    public boolean checkCondition() {
        return condition.getAsBoolean();
    }
    
    public void enable() {
        this.enabled = true;
    }
    
    public void disable() {
        this.enabled = false;
    }
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public String getRuleName() {
        return ruleName;
    }
    
    @Override
    public String toString() {
        return ruleName + " (" + (enabled ? "Enabled" : "Disabled") + ")";
    }
}
 // Modified for Yamikaze
package com.waenhancer.config;

/**
 * Policy constants and normalization helpers for hooking initialization modes.
 */
public final class HookingModePolicy {
    public static final String KEY = "hooking_mode";
    public static final String CUSTOMIZATIONS_KEY = "hooking_mode_customizations";
    public static final String LIGHTWEIGHT = "lightweight";
    public static final String BALANCED = "balanced";
    public static final String COMPATIBILITY = "compatibility";
    public static final String CUSTOMIZED = "customized";

    private HookingModePolicy() {}

    public static String normalize(String mode) {
        return normalize(mode, true);
    }

    public static String normalize(String mode, boolean ignoredIsPro) {
        if (LIGHTWEIGHT.equals(mode)
                || BALANCED.equals(mode)
                || COMPATIBILITY.equals(mode)
                || CUSTOMIZED.equals(mode)) {
            return mode;
        }
        return BALANCED;
    }
}

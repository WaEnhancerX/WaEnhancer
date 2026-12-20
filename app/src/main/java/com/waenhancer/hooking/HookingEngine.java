 // Modified for Yamikaze
package com.waenhancer.hooking;

import android.content.SharedPreferences;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.waenhancer.config.HookingModePolicy;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Open-source hooking installation policy engine controlling startup vs. lazy screen loading.
 */
public final class HookingEngine {
    public enum Installation {
        STARTUP,
        LAZY_HOME,
        LAZY_CONVERSATION,
        LAZY_MEDIA
    }

    public static final class FeaturePolicy {
        @FunctionalInterface
        public interface PreHook {
            void apply(@NonNull SharedPreferences prefs);
        }

        @NonNull public final Installation balancedInstallation;
        @NonNull public final Installation lightweightInstallation;
        @Nullable public final PreHook preHook;

        public FeaturePolicy(
                @NonNull Installation balancedInstallation,
                @NonNull Installation lightweightInstallation,
                @Nullable PreHook preHook) {
            this.balancedInstallation = balancedInstallation;
            this.lightweightInstallation = lightweightInstallation;
            this.preHook = preHook;
        }
    }

    private static final Set<String> STARTUP_HOOKS = new HashSet<>(Arrays.asList(
            "PropsOverrideHook",
            "HideScreenCaptureHook",
            "PinnedLimitHook"
    ));

    private static final Set<String> HOME_HOOKS = new HashSet<>(Arrays.asList(
            "FloatingBottomBarHook",
            "FloatingNavigationHook",
            "HomeScreenHeaderActionsHook",
            "HideHomeTabsHook",
            "ArchivedChatsHook",
            "HideChatsVaultHook",
            "DndModeHook",
            "FilterItemsHook",
            "SeparateGroupsHook",
            "TopBarSearchRemovalHook",
            "ChannelsHook",
            "RemoveCommunityTabHook",
            "PinLimitHook",
            "StatusStyleHook",
            "HideIgStatusHook",
            "AntiUpdateHook"
    ));

    private static final Set<String> MEDIA_HOOKS = new HashSet<>(Arrays.asList(
            "MediaQualityHook",
            "MediaPreviewHook",
            "MediaDownloadHook",
            "StatusDownloadHook",
            "ViewOnceHook",
            "ViewOnceDownloadHook",
            "ProfilePhotoDownloadHook",
            "VideoNoteDownloadHook",
            "ParallelDownloadHook",
            "AutoNextStatusHook",
            "CopyStatusTextHook",
            "StatusTextComposerHook",
            "ProximitySensorHook"
    ));

    private HookingEngine() {}

    @NonNull
    public static FeaturePolicy policyFor(@Nullable String className) {
        if (className == null || STARTUP_HOOKS.contains(className)) {
            return new FeaturePolicy(Installation.STARTUP, Installation.STARTUP, null);
        }
        if (HOME_HOOKS.contains(className)) {
            return new FeaturePolicy(Installation.STARTUP, Installation.LAZY_HOME, null);
        }
        if (MEDIA_HOOKS.contains(className)) {
            return new FeaturePolicy(Installation.LAZY_MEDIA, Installation.LAZY_MEDIA, null);
        }
        return new FeaturePolicy(Installation.LAZY_CONVERSATION, Installation.LAZY_CONVERSATION, null);
    }

    @NonNull
    public static Installation effectiveInstallation(
            @Nullable FeaturePolicy policy,
            @Nullable String hookingMode) {
        if (HookingModePolicy.COMPATIBILITY.equals(hookingMode)) {
            return Installation.STARTUP;
        }
        FeaturePolicy resolved = policy != null
                ? policy
                : new FeaturePolicy(Installation.STARTUP, Installation.LAZY_CONVERSATION, null);
        if (HookingModePolicy.LIGHTWEIGHT.equals(hookingMode)) {
            return resolved.lightweightInstallation;
        }
        return resolved.balancedInstallation;
    }

    @NonNull
    public static LazyHookCoordinator.Screen screenFor(@NonNull Installation installation) {
        switch (installation) {
            case LAZY_HOME:
                return LazyHookCoordinator.Screen.HOME;
            case LAZY_MEDIA:
                return LazyHookCoordinator.Screen.MEDIA;
            case LAZY_CONVERSATION:
            default:
                return LazyHookCoordinator.Screen.CONVERSATION;
        }
    }
}

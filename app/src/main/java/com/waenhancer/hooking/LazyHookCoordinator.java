 // Modified for Yamikaze
package com.waenhancer.hooking;

import android.app.Activity;
import androidx.annotation.NonNull;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Coordinates screen-scoped lazy hook installation and cleanup across target Activities.
 */
public final class LazyHookCoordinator {
    public enum Screen {
        HOME,
        CONVERSATION,
        MEDIA,
        SETTINGS
    }

    private final Map<Screen, List<Runnable>> installers = new EnumMap<>(Screen.class);
    private final Map<Screen, List<Consumer<Activity>>> disposers = new EnumMap<>(Screen.class);
    private final Map<Screen, Set<Activity>> activeActivities = new EnumMap<>(Screen.class);

    public LazyHookCoordinator() {
        for (Screen screen : Screen.values()) {
            installers.put(screen, new CopyOnWriteArrayList<>());
            disposers.put(screen, new CopyOnWriteArrayList<>());
            activeActivities.put(screen, Collections.newSetFromMap(new WeakHashMap<>()));
        }
    }

    public void register(@NonNull Screen screen, @NonNull Runnable installer) {
        List<Runnable> list = installers.get(screen);
        if (list != null) list.add(installer);
    }

    public void registerDisposer(@NonNull Screen screen, @NonNull Consumer<Activity> disposer) {
        List<Consumer<Activity>> list = disposers.get(screen);
        if (list != null) list.add(disposer);
    }

    public void onActivityCreated(@NonNull Activity activity) {
        activateFor(activity);
    }

    public void onActivityResumed(@NonNull Activity activity) {
        activateFor(activity);
    }

    public void onActivityDestroyed(@NonNull Activity activity) {
        Screen screen = classifyActivity(activity);
        if (screen == null) return;
        boolean emptyAfterRemoval;
        synchronized (activeActivities) {
            Set<Activity> active = activeActivities.get(screen);
            if (active != null) active.remove(activity);
            emptyAfterRemoval = active == null || active.isEmpty();
        }
        if (emptyAfterRemoval) {
            List<Consumer<Activity>> list = disposers.get(screen);
            if (list != null) {
                for (Consumer<Activity> disposer : list) {
                    disposer.accept(activity);
                }
            }
        }
    }

    private void activateFor(@NonNull Activity activity) {
        Screen screen = classifyActivity(activity);
        if (screen == null) return;
        synchronized (activeActivities) {
            Set<Activity> active = activeActivities.get(screen);
            if (active != null) active.add(activity);
        }
        List<Runnable> list = installers.get(screen);
        if (list != null) {
            for (Runnable installer : list) {
                installer.run();
            }
        }
    }

    private static Screen classifyActivity(@NonNull Activity activity) {
        String name = activity.getClass().getName();
        String simple = activity.getClass().getSimpleName();
        if (simple.contains("HomeActivity") || name.endsWith(".HomeActivity")) {
            return Screen.HOME;
        }
        if (simple.contains("Conversation") || name.contains(".conversation.")) {
            return Screen.CONVERSATION;
        }
        if (simple.contains("Media")
                || simple.contains("Status")
                || simple.contains("Gallery")
                || simple.contains("Camera")
                || simple.contains("Photo")
                || simple.contains("Video")
                || simple.contains("ViewOnce")) {
            return Screen.MEDIA;
        }
        if (simple.contains("Settings") || name.contains(".settings.")) {
            return Screen.SETTINGS;
        }
        return null;
    }
}

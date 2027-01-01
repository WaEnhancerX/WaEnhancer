package com.waenhancer.config;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/** A leading minus keeps the action in overflow. Missing actions retain their legacy placement. */
public enum HomeActionLayout {
    GHOST("ghostmode"), FREEZE("freezelastseen"), DND("show_dndmode"),
    RESTART("restartbutton"), SETTINGS("open_wae");

    public static final String KEY = "home_action_layout";
    public final String toggle;

    HomeActionLayout(String toggle) {
        this.toggle = toggle;
    }

    public record Entry(HomeActionLayout action, boolean pinned) {
        public String token() {
            return (pinned ? "" : "-") + action.toggle;
        }
    }

    public static List<Entry> parse(String saved) {
        List<Entry> entries = new ArrayList<>();
        EnumSet<HomeActionLayout> remaining = EnumSet.allOf(HomeActionLayout.class);
        if (saved != null && !saved.isEmpty()) {
            for (String token : saved.split(",")) {
                boolean pinned = !token.startsWith("-");
                String name = pinned ? token : token.substring(1);
                for (HomeActionLayout action : values()) {
                    if (action.toggle.equals(name) && remaining.remove(action)) {
                        entries.add(new Entry(action, pinned));
                    }
                }
            }
        }
        for (HomeActionLayout action : remaining) entries.add(new Entry(action, true));
        return entries;
    }
}

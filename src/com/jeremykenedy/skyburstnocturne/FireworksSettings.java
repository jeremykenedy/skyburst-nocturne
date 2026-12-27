package com.jeremykenedy.skyburstnocturne;

/** The same setting choices are used by the remote menu and settings provider. */
final class FireworksSettings {
    static final String[][] EXTRA = {
        {"shell", "Shell pattern", "mixed", "mixed|peony|chrysanthemum|willow|palm|ring|crackle", "Mixed display|Peony|Chrysanthemum|Willow|Palm|Ring|Crackle"},
        {"sparks", "Spark detail", "rich", "light|rich|dense", "Light|Rich|Dense"},
        {"smoke", "Smoke density", "natural", "off|light|natural|heavy", "Off|Light|Natural|Heavy"},
        {"trails", "Ember trails", "long", "short|long|lingering", "Short|Long|Lingering"},
        {"wind", "Wind", "breeze", "still|breeze|left|right", "Still|Changing breeze|Left|Right"},
        {"gravity", "Gravity", "natural", "light|natural|heavy", "Light|Natural|Heavy"},
        {"backdrop", "Backdrop", "lake", "sky|lake|coast", "Open sky|Mountain lake|Coastal water"},
        {"reflections", "Water reflections", "natural", "off|natural|bright", "Off|Natural|Bright"},
        {"bloom", "Spark glow", "natural", "soft|natural|bright", "Soft|Natural|Bright"},
        {"show", "Display choreography", "varied", "solo|varied|salvos", "Solo shells|Varied display|Salvos"},
        {"quality", "Render resolution", "high", "efficient|balanced|high", "Efficient 960 pixels wide|Balanced 1280 pixels wide|High 1920 pixels wide"},
        {"fps", "Frame rate", "30", "24|30|60", "24 fps|30 fps|60 fps"}
    };

    private FireworksSettings() {}

    static String[] values(String[] row) { return row[3].split("\\|"); }

    static boolean supports(String key, String value) {
        for (String[] row : EXTRA) if (row[0].equals(key)) {
            if ("random".equals(value)) return true;
            for (String option : values(row)) if (option.equals(value)) return true;
        }
        return false;
    }
}

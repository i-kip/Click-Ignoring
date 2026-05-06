package koff.clickignoring;

import java.util.regex.Pattern;

public final class Config {
    private Config() {}

    public static final boolean SNEAK_TO_DYE_SIGNS = true;
    public static final boolean ONLY_TO_CONTAINERS = false;

    private static final Pattern[] IGNORE = new Pattern[] {
            compile("\\[\\D+\\]"),
            null,
            compile("b\\s*\\d+|b\\s*\\d+\\s*:\\s*\\d+\\s*s|\\d+\\s*s"),
            null,
    };

    public static Pattern getIgnorePattern(int row) {
        if (row < 0 || row >= IGNORE.length) return null;
        return IGNORE[row];
    }

    public static boolean sneakToDyeSigns() { return SNEAK_TO_DYE_SIGNS; }
    public static boolean onlyToContainers() { return ONLY_TO_CONTAINERS; }

    public static boolean isDyeOnSign = false;
    public static boolean needToSneakAgain = false;

    private static Pattern compile(String s) {
        if (s == null || s.isEmpty()) return null;
        try { return Pattern.compile(s, Pattern.CASE_INSENSITIVE); }
        catch (Exception e) { return null; }
    }
}

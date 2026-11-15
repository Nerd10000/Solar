package dragon.me.solar.application;

import java.util.Map;

/** Pure version comparison with no Bukkit dependency, so it can be unit tested in isolation. */
public final class VersionComparator {

    /** Word segments are ranked so "0.1.3.release.3" sorts after "0.1.3.beta.3". */
    private static final int RANK_UNKNOWN = 0; // Unknown words rank lowest, so we never nag by mistake

    private static final Map<String, Integer> WORD_RANK = Map.of(
            "snapshot", 1,
            "dev", 1,
            "alpha", 2,
            "beta", 3,
            "rc", 4,
            "release", 5);

    /** Segments are separated by dots or dashes. */
    private static final String SEPARATOR_REGEX = "[.\\-]";

    /** Cap on digits per segment so Integer.parseInt can never overflow. */
    private static final int MAX_DIGITS = 9;

    private VersionComparator() {}

    /** Returns true if {@code latest} is strictly newer than {@code current}. Ignores a leading "v". */
    public static boolean isNewer(String current, String latest) {
        int[] a = toNumbers(current);
        int[] b = toNumbers(latest);
        int length = Math.max(a.length, b.length);
        for (int i = 0; i < length; i++) {
            int x = i < a.length ? a[i] : 0; // Missing segments count as 0
            int y = i < b.length ? b[i] : 0;
            if (x != y) return y > x;
        }
        return false;
    }

    /** Numbers stay numbers, words become their rank. Position in the string is what matters. */
    private static int[] toNumbers(String version) {
        String cleaned = version == null ? "" : version.trim().replaceFirst("^[vV]", "");
        if (cleaned.isEmpty()) return new int[] {0};

        String[] parts = cleaned.split(SEPARATOR_REGEX);
        int[] result = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = toNumber(parts[i]);
        }
        return result;
    }

    private static int toNumber(String part) {
        if (part.matches("\\d{1," + MAX_DIGITS + "}")) {
            return Integer.parseInt(part);
        }
        return WORD_RANK.getOrDefault(part.toLowerCase(), RANK_UNKNOWN);
    }
}

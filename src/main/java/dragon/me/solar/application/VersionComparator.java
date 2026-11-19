package dragon.me.solar.application;

import java.util.Locale;
import java.util.Map;

/**
 * Pure version comparison with no Bukkit dependency.
 *
 * Supports versions such as:
 * 0.1.3.snapshot.1
 * 0.1.3.beta.2
 * 0.1.3.rc.1
 * 0.1.3.release.1
 */
public final class VersionComparator {

    private static final Map<String, Integer> WORD_RANK = Map.of(
            "snapshot", 1,
            "dev", 1,
            "alpha", 2,
            "beta", 3,
            "rc", 4,
            "release", 5);

    private static final String SEPARATOR_REGEX = "[.\\-]";

    private VersionComparator() {}

    /**
     * Returns true if latest is strictly newer than current.
     * Ignores a leading v/V.
     */
    public static boolean isNewer(String current, String latest) {
        String[] a = normalize(current);
        String[] b = normalize(latest);

        int length = Math.max(a.length, b.length);

        for (int i = 0; i < length; i++) {
            String x = i < a.length ? a[i] : "0";
            String y = i < b.length ? b[i] : "0";

            int comparison = compareSegment(x, y);

            if (comparison != 0) {
                return comparison < 0;
            }
        }

        return false;
    }

    private static String[] normalize(String version) {
        if (version == null || version.isBlank()) {
            return new String[] {"0"};
        }

        String cleaned = version.trim().replaceFirst("^[vV]", "");

        return cleaned.toLowerCase(Locale.ROOT).split(SEPARATOR_REGEX);
    }

    private static int compareSegment(String a, String b) {
        boolean aNumeric = a.matches("\\d+");
        boolean bNumeric = b.matches("\\d+");

        if (aNumeric && bNumeric) {
            return compareNumbers(a, b);
        }

        if (aNumeric != bNumeric) {
            return aNumeric ? 1 : -1;
        }

        int aRank = WORD_RANK.getOrDefault(a, 0);
        int bRank = WORD_RANK.getOrDefault(b, 0);

        return Integer.compare(aRank, bRank);
    }

    private static int compareNumbers(String a, String b) {
        a = a.replaceFirst("^0+(?!$)", "");
        b = b.replaceFirst("^0+(?!$)", "");

        int lengthComparison = Integer.compare(a.length(), b.length());

        return lengthComparison != 0 ? lengthComparison : a.compareTo(b);
    }
}

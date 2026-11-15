package dragon.me.solar.application;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class VersionComparatorTest {

    @Test
    void newerBuildNumber() {
        assertTrue(VersionComparator.isNewer("0.1.3.release.3", "v0.1.3.release.4"));
        assertTrue(VersionComparator.isNewer("0.1.3.release.9", "v0.1.3.release.10")); // numbers, not text
    }

    @Test
    void newerMinorOrPatch() {
        assertTrue(VersionComparator.isNewer("0.1.3.release.3", "v0.1.4.release.1"));
        assertTrue(VersionComparator.isNewer("0.1.9.release.1", "v0.2.0.release.1"));
    }

    @Test
    void releaseBeatsBeta() {
        assertTrue(VersionComparator.isNewer("0.1.3.beta.5", "v0.1.3.release.1"));
        assertFalse(VersionComparator.isNewer("0.1.3.release.1", "v0.1.3.beta.5"));
    }

    @Test
    void sameOrOlderIsNotAnUpdate() {
        assertFalse(VersionComparator.isNewer("0.1.3.release.3", "v0.1.3.release.3"));
        assertFalse(VersionComparator.isNewer("0.1.3.release.3", "v0.1.2.release.9"));
    }

    @Test
    void garbageNeverThrows() {
        assertFalse(VersionComparator.isNewer("0.1.3.release.3", "not a version"));
        assertFalse(VersionComparator.isNewer("0.1.3.release.3", null));
        assertFalse(
                VersionComparator.isNewer("0.1.3.release.3", "99999999999.0")); // Too long to parse, treated as unknown
    }
}

package netapi;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NetEaseCdnFallbackTest {

    private static final String PATH = "/20261226173125/abc/song.mp3?vuutv=abc%2Bdef%3D&cdntag=test";

    private static String url(String host) {
        return "http://" + host + ".music.126.net" + PATH;
    }

    @Test
    void switchesToOtherThreeDigitCdnHosts() {
        List<String> backups = NetEaseCdnFallback.backupUrls(url("m701"));
        assertEquals(Arrays.asList(
                url("m702"), url("m703"), url("m704"),
                url("m801"), url("m802"), url("m803")), backups);
        assertTrue(!backups.contains(url("m701")));
    }

    @Test
    void threeDigitHostsAreCappedAtSix() {
        List<String> backups = NetEaseCdnFallback.backupUrls(url("m801"));
        assertEquals(6, backups.size());
        assertTrue(!backups.contains(url("m801")));
        assertEquals(url("m701"), backups.get(0));
        assertEquals(url("m802"), backups.get(4));
    }

    @Test
    void switchesBetweenTwoDigitCdnHosts() {
        assertEquals(Arrays.asList(url("m11")),
                NetEaseCdnFallback.backupUrls(url("m10")));
        assertEquals(Arrays.asList(url("m10")),
                NetEaseCdnFallback.backupUrls(url("m11")));
    }

    @Test
    void keepsSchemePathAndQuery() {
        String original = "https://m702.music.126.net" + PATH + "&host=m702.music.126.net";
        List<String> backups = NetEaseCdnFallback.backupUrls(original);
        assertEquals(url("m701").replace("http://", "https://") + "&host=m702.music.126.net", backups.get(0));
    }

    @Test
    void ignoresUnknownHostsAndInvalidInput() {
        assertTrue(NetEaseCdnFallback.backupUrls("http://example.com/a.mp3").isEmpty());
        assertTrue(NetEaseCdnFallback.backupUrls(url("m705")).isEmpty());
        assertTrue(NetEaseCdnFallback.backupUrls(url("m12")).isEmpty());
        assertTrue(NetEaseCdnFallback.backupUrls("m701.music.126.net/a.mp3").isEmpty());
        assertTrue(NetEaseCdnFallback.backupUrls(null).isEmpty());
        assertTrue(NetEaseCdnFallback.backupUrls("  ").isEmpty());
    }
}
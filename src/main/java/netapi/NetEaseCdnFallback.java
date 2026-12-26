package netapi;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 网易云音乐 CDN 备用节点生成。
 * <p>
 * 网易云播放地址的主机名是 m701-m704、m801-m804（三位）或 m10、m11（两位）这类
 * CDN 节点，同一份音频在同类节点上的路径一致。主地址请求失败时，可换上同类节点重试。
 * 这里只做字符串替换，不会请求网络。
 */
final class NetEaseCdnFallback {

    /** 服务端一次最多接受的备用地址数量。 */
    private static final int MAX_BACKUP_URLS = 6;

    private static final List<String> THREE_DIGIT_HOSTS = Collections.unmodifiableList(Arrays.asList(
            "m701.music.126.net", "m702.music.126.net", "m703.music.126.net", "m704.music.126.net",
            "m801.music.126.net", "m802.music.126.net", "m803.music.126.net", "m804.music.126.net"));

    private static final List<String> TWO_DIGIT_HOSTS = Collections.unmodifiableList(Arrays.asList(
            "m10.music.126.net", "m11.music.126.net"));

    private NetEaseCdnFallback() {
    }

    /**
     * 根据主播放地址生成同内容 CDN 节点的备用地址。
     *
     * @param url 主播放地址
     * @return 备用地址列表；无法识别主机或没有其他节点时返回空列表
     */
    static List<String> backupUrls(String url) {
        if (url == null) {
            return Collections.emptyList();
        }
        String trimmed = url.trim();
        int scheme = trimmed.indexOf("://");
        if (scheme <= 0) {
            return Collections.emptyList();
        }

        int hostStart = scheme + 3;
        int hostEnd = hostStart;
        while (hostEnd < trimmed.length()) {
            char ch = trimmed.charAt(hostEnd);
            if (ch == '/' || ch == '?' || ch == '#') {
                break;
            }
            hostEnd++;
        }
        if (hostEnd <= hostStart) {
            return Collections.emptyList();
        }

        String host = trimmed.substring(hostStart, hostEnd).toLowerCase(Locale.ROOT);
        List<String> family;
        if (THREE_DIGIT_HOSTS.contains(host)) {
            family = THREE_DIGIT_HOSTS;
        } else if (TWO_DIGIT_HOSTS.contains(host)) {
            family = TWO_DIGIT_HOSTS;
        } else {
            return Collections.emptyList();
        }

        String prefix = trimmed.substring(0, hostStart);
        String suffix = trimmed.substring(hostEnd);
        List<String> backups = new ArrayList<>();
        for (String candidate : family) {
            if (candidate.equals(host)) {
                continue;
            }
            backups.add(prefix + candidate + suffix);
            if (backups.size() >= MAX_BACKUP_URLS) {
                break;
            }
        }
        return backups;
    }
}
package local.pilinara.bridge;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ClientRules {
    private static final String[] FAMILIES = {
        "piliplus", "pilinara", "pilipala", "bilimiao", "bilipai", "purebilibili", "bilby"
    };
    private static final Pattern AV = Pattern.compile(
        "(?i)https?://(?:(?:www|m)\\.)?bilibili\\.com/video/av([0-9]+)/?([?#].*)?");

    public static boolean matches(String pkg) {
        String name = pkg.toLowerCase(Locale.ROOT);
        for (String family : FAMILIES) if (name.contains(family)) return true;
        return false;
    }

    private static final Pattern BILBY_LINK = Pattern.compile(
        "(?i)bilibili://(video|live|space)/([0-9]+|av[0-9]+|BV[0-9A-Za-z]{10})/?([?#].*)?");

    private static String bilbyUrl(String url) {
        Matcher link = BILBY_LINK.matcher(url);
        if (!link.matches()) return url;
        String id = link.group(2);
        String suffix = link.group(3) == null ? "" : link.group(3);
        if ("video".equalsIgnoreCase(link.group(1))) {
            if (Character.isDigit(id.charAt(0))) id = "av" + id;
            else if (id.regionMatches(true, 0, "BV", 0, 2)) id = "BV" + id.substring(2);
            return "https://www.bilibili.com/video/" + id + suffix;
        }
        if (!Character.isDigit(id.charAt(0))) return url;
        return "https://" + link.group(1).toLowerCase(Locale.ROOT) + ".bilibili.com/" + id + suffix;
    }

    public static String targetUrl(String pkg, String url) {
        if (pkg.equals("dev.bilby") || pkg.equals("dev.bilby.debug")) return bilbyUrl(url);
        // bilimiao declares bilibili:// but no web URL filter. Preserve page and timestamp.
        if (pkg.equals("com.a10miaomiao.bilimiao") || pkg.equals("com.a10miaomiao.bilimiao.dev")) {
            Matcher av = AV.matcher(url);
            if (av.matches()) return "bilibili://video/" + av.group(1)
                + (av.group(2) == null ? "" : av.group(2));
        }
        return url;
    }

    private ClientRules() {}
}

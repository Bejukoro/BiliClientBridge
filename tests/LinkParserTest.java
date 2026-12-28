import local.pilinara.bridge.ClientRules;
import local.pilinara.bridge.LinkParser;

public class LinkParserTest {
    private static int count;
    private static void check(String raw, String expected) {
        String actual = LinkParser.extract(raw);
        if (!java.util.Objects.equals(actual, expected)) throw new AssertionError(raw + " -> " + actual);
        count++;
    }
    public static void main(String[] args) {
        check("bilibili://video/123?p=2", "bilibili://video/123?p=2");
        check("bilibili://bangumi/play/ep123", "bilibili://bangumi/play/ep123");
        check("https://www.bilibili.com/video/BV123?p=2&t=30", "https://www.bilibili.com/video/BV123?p=2&t=30");
        check("分享：https://b23.tv/abc。", "https://b23.tv/abc");
        check("https://live.bilibili.com/123", "https://live.bilibili.com/123");
        check("intent://video/123#Intent;scheme=bilibili;package=tv.danmaku.bili;end", "bilibili://video/123");
        check("intent://video/123#Intent;scheme=evil;end", null);
        check("https://bilibili.com.evil.test/video/123", null);
        check("https://bilibili.com@evil.test/", null);
        check("https://evil.test/ bilibili://live/123", "bilibili://live/123");
        check("file:///secret", null);
        check("content://secret", null);
        check("not a link", null);
        check(null, null);
        for (String pkg : new String[]{"com.bejukoro.pilinara", "org.MyPiliPlusDev", "org.fork.PiliPalaNext", "dev.pilipala.beta", "com.android.purebilibili", "dev.bilipai.debug", "com.a10miaomiao.bilimiao"}) {
            if (!ClientRules.matches(pkg)) throw new AssertionError(pkg);
        }
        for (String pkg : new String[]{"tv.danmaku.bili", "com.example.pili", "com.android.chrome"})
            if (ClientRules.matches(pkg)) throw new AssertionError(pkg);
        String av = "https://www.bilibili.com/video/av170001?p=2&t=30";
        String miao = "com.a10miaomiao.bilimiao";
        if (!ClientRules.targetUrl(miao, av).equals("bilibili://video/170001?p=2&t=30")
            || !ClientRules.targetUrl("com.example.pilinara", av).equals(av)
            || !ClientRules.targetUrl(miao, "https://b23.tv/abc").equals("https://b23.tv/abc"))
            throw new AssertionError("AV conversion");
        check("https://bili2233.cn/abc", "https://bili2233.cn/abc");
        check("https://bili2233.cn.example.org/abc", null);
        if (!ClientRules.matches("dev.bilby") || !ClientRules.matches("dev.Bilby.debug"))
            throw new AssertionError("Bilby discovery");
        String[][] routes = {
            {"bilibili://video/170001?p=2&t=30", av},
            {"bilibili://video/av170001", "https://www.bilibili.com/video/av170001"},
            {"bilibili://video/BV17x411w7KC", "https://www.bilibili.com/video/BV17x411w7KC"},
            {"bilibili://live/123", "https://live.bilibili.com/123"},
            {"bilibili://space/456", "https://space.bilibili.com/456"},
            {"bilibili://space/av123", "bilibili://space/av123"},
            {"bilibili://bangumi/play/ep123", "bilibili://bangumi/play/ep123"},
            {"https://b23.tv/test", "https://b23.tv/test"}
        };
        for (String[] pair : routes) {
            for (String pkg : new String[]{"dev.bilby", "dev.bilby.debug"})
                if (!ClientRules.targetUrl(pkg, pair[0]).equals(pair[1])) throw new AssertionError(pair[0]);
            if (!ClientRules.targetUrl("com.example.pilinara", pair[0]).equals(pair[0]))
                throw new AssertionError("PiliNara regression");
        }
        System.out.println("Passed Bilby discovery and routing checks");
        System.out.println("Passed 13 client checks");
        System.out.println("Passed " + count + " link routing checks");
    }
}

import app.sluice.Links;

/** Plain-JVM checks for URL tidying and naming. Run: java -cp out LinksTest */
public class LinksTest {
    private static int passed = 0, failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) { passed++; System.out.println("ok   " + name); }
        else { failed++; System.out.println("FAIL " + name); }
    }

    public static void main(String[] args) {
        check("adds https", "https://example.com/file.zip".equals(Links.clean("example.com/file.zip")));
        check("keeps http", "http://example.com/a".equals(Links.clean("http://example.com/a")));
        check("trims spaces", "https://example.com/a".equals(Links.clean("  https://example.com/a  ")));
        check("drops trailing dot", "https://example.com/a".equals(Links.clean("https://example.com/a.")));
        check("rejects ftp", Links.clean("ftp://example.com/a") == null);
        check("rejects file", Links.clean("file:///etc/passwd") == null);
        check("rejects empty", Links.clean("   ") == null);
        check("rejects null", Links.clean(null) == null);
        check("rejects bare word", Links.clean("hello") == null);
        check("rejects host with space", Links.clean("https://exa mple.com/a") == null);
        check("rejects leading dot host", Links.clean("https://.example.com") == null);

        check("name from path", "file.zip".equals(Links.fileName("https://example.com/files/file.zip")));
        check("name ignores query", "file.zip".equals(Links.fileName("https://example.com/file.zip?token=abc")));
        check("name ignores fragment", "file.zip".equals(Links.fileName("https://example.com/file.zip#part")));
        check("name decodes percent", "my report.pdf".equals(Links.fileName("https://example.com/my%20report.pdf")));
        check("name keeps plus", "a+b.txt".equals(Links.fileName("https://example.com/a+b.txt")));
        check("root becomes download", "download".equals(Links.fileName("https://example.com/")));
        check("empty path becomes download", "download".equals(Links.fileName("https://example.com")));
        check("dots are not names", "download".equals(Links.fileName("https://example.com/..")));
        check("long names trimmed", Links.fileName("https://example.com/" + repeat("a", 200) + ".zip").length() <= 120);
        check("long name keeps extension", Links.fileName("https://example.com/" + repeat("a", 200) + ".zip").endsWith(".zip"));

        check("bytes", Links.humanBytes(512).equals("512 B"));
        check("kilobytes", Links.humanBytes(2048).equals("2.0 KB"));
        check("megabytes", Links.humanBytes(5L * 1024 * 1024).equals("5.0 MB"));
        check("gigabytes", Links.humanBytes(3L * 1024 * 1024 * 1024).equals("3.00 GB"));
        check("unknown size", Links.humanBytes(-1).equals("unknown"));

        check("percent", Links.percent(50, 200).equals("25%"));
        check("percent unknown total", Links.percent(50, 0).equals("\u2014"));
        check("percent caps", Links.percent(500, 100).equals("100%"));
        check("percent floor", Links.percent(-5, 100).equals("0%"));

        check("states", Links.stateName(2).equals("running") && Links.stateName(8).equals("done")
                && Links.stateName(16).equals("failed") && Links.stateName(99).equals("queued"));

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    private static String repeat(String value, int times) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < times; i++) builder.append(value);
        return builder.toString();
    }
}

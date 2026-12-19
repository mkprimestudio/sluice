package app.sluice;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Locale;

/**
 * URL tidying and naming, as plain Java so the rules that decide what gets
 * downloaded and what the file is called can be tested without a phone.
 */
public final class Links {

    private Links() {}

    /**
     * Normalises what someone typed or pasted. Returns null when it cannot be a
     * web address, so the UI can say so instead of handing garbage to the
     * download manager.
     */
    public static String clean(String raw) {
        if (raw == null) return null;
        String value = raw.trim();
        if (value.isEmpty()) return null;
        while (value.endsWith(".") || value.endsWith(",") || value.endsWith(")")) {
            value = value.substring(0, value.length() - 1).trim();
        }
        String lower = value.toLowerCase(Locale.US);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
            if (lower.startsWith("ftp://") || lower.startsWith("file://") || lower.contains("://")) return null;
            value = "https://" + value;
            lower = value.toLowerCase(Locale.US);
        }
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return null;

        int schemeEnd = value.indexOf("://") + 3;
        int pathStart = value.indexOf('/', schemeEnd);
        String host = pathStart < 0 ? value.substring(schemeEnd) : value.substring(schemeEnd, pathStart);
        if (host.isEmpty() || host.contains(" ")) return null;
        if (!host.contains(".") && !host.equals("localhost")) return null;
        if (host.startsWith(".") || host.endsWith(".")) return null;
        return value;
    }

    /** A safe file name for the download, derived from the URL path. */
    public static String fileName(String url) {
        String cleaned = clean(url);
        if (cleaned == null) return "download";
        String path = cleaned;
        int schemeEnd = path.indexOf("://") + 3;
        int pathStart = path.indexOf('/', schemeEnd);
        path = pathStart < 0 ? "" : path.substring(pathStart);
        int cut = path.indexOf('?');
        if (cut >= 0) path = path.substring(0, cut);
        cut = path.indexOf('#');
        if (cut >= 0) path = path.substring(0, cut);
        while (path.endsWith("/")) path = path.substring(0, path.length() - 1);
        if (path.isEmpty()) return "download";
        String name = path.substring(path.lastIndexOf('/') + 1);
        try {
            name = URLDecoder.decode(name.replace("+", "%2B"), "UTF-8");
        } catch (UnsupportedEncodingException ignored) {
            // UTF-8 always exists; leave the raw name if it somehow does not.
        }
        name = name.replace('/', '_').replace('\\', '_').replace('\u0000', '_').trim();
        if (name.isEmpty() || name.equals(".") || name.equals("..")) return "download";
        if (name.length() > 120) {
            int dot = name.lastIndexOf('.');
            String extension = dot > 0 && name.length() - dot <= 12 ? name.substring(dot) : "";
            name = name.substring(0, 120 - extension.length()) + extension;
        }
        return name;
    }

    public static String humanBytes(long bytes) {
        if (bytes < 0) return "unknown";
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        if (bytes < 1024L * 1024L * 1024L) return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
        return String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }

    /** "45%", or "—" when the total size is not known yet. */
    public static String percent(long downloaded, long total) {
        if (total <= 0) return "\u2014";
        long value = Math.round(downloaded * 100.0 / total);
        if (value < 0) value = 0;
        if (value > 100) value = 100;
        return value + "%";
    }

    public static String stateName(int status) {
        switch (status) {
            case 1: return "pending";
            case 2: return "running";
            case 4: return "paused";
            case 8: return "done";
            case 16: return "failed";
            default: return "queued";
        }
    }
}

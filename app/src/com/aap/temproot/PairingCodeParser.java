package com.aap.temproot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Extracts the address/port and six-digit code from Android's pairing dialog text. */
final class PairingCodeParser {
    static final class Info {
        final String host;
        final int port;
        final String code;

        Info(String host, int port, String code) {
            this.host = host;
            this.port = port;
            this.code = code;
        }
    }

    private static final Pattern HOST_PORT = Pattern.compile(
            "(?<!\\d)((?:\\d{1,3}\\.){3}\\d{1,3}):(\\d{2,5})(?!\\d)");
    private static final Pattern LABELED_CODE = Pattern.compile(
            "(?:配对码|pairing code|pairing-code|pairingcode)[^0-9]{0,30}"
                    + "(\\d(?:[ \\t-]?\\d){5})(?!\\d)",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern SIX_DIGIT_LINE = Pattern.compile(
            "^[0-9](?:[ \\t-]?[0-9]){5}$");

    static Info parse(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        String lower = text.toLowerCase(Locale.ROOT);
        if (!(lower.contains("配对码") || lower.contains("pairing code")
                || lower.contains("pair device") || lower.contains("wireless debugging"))) {
            return null;
        }

        String host = null;
        int port = -1;
        Matcher hp = HOST_PORT.matcher(text);
        if (hp.find()) {
            host = hp.group(1);
            try {
                int p = Integer.parseInt(hp.group(2));
                if (p > 0 && p <= 65535) port = p;
                else host = null;
            } catch (Throwable ignored) {
                host = null;
            }
        }

        String code = null;
        Matcher lc = LABELED_CODE.matcher(text);
        if (lc.find()) {
            code = digits(lc.group(1));
            if (code.length() != 6) code = null;
        }
        if (code == null) {
            List<String> singles = new ArrayList<>();
            for (String raw : text.split("\\r?\\n")) {
                String line = raw.trim();
                if (line.isEmpty()) {
                    singles.clear();
                    continue;
                }
                if (SIX_DIGIT_LINE.matcher(line).matches()) {
                    String d = digits(line);
                    if (d.length() == 6) {
                        code = d;
                        break;
                    }
                }
                if (line.matches("[0-9]")) {
                    singles.add(line);
                    if (singles.size() >= 6) {
                        StringBuilder sb = new StringBuilder();
                        for (int i = singles.size() - 6; i < singles.size(); i++) {
                            sb.append(singles.get(i));
                        }
                        code = sb.toString();
                        break;
                    }
                } else {
                    singles.clear();
                }
            }
        }

        if (code == null) return null;
        return new Info(host, port, code);
    }

    private static final Pattern IPV4 = Pattern.compile(
            "(?<!\\d)((?:\\d{1,3}\\.){3}\\d{1,3})(?!\\d)");
    private static final Pattern HOST_PORT_RELAXED = Pattern.compile(
            "(?<!\\d)((?:\\d{1,3}\\.){3}\\d{1,3})\\s*[:：]\\s*(\\d{2,5})(?![\\d.])");
    // Must not match an octet of an IPv4 address (the old pattern turned
    // "192.168.5.24" into port 192 when the IP and port were separate rows).
    private static final Pattern LABELED_PORT = Pattern.compile(
            "(?:连接端口|端口|port)[^0-9]{0,20}(?<![\\d.])(\\d{2,5})(?![\\d.])",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern PORT_TOKEN = Pattern.compile(
            "(?<![\\d.])(\\d{2,5})(?![\\d.])");
    private static final Pattern BARE_PORT_LINE = Pattern.compile(
            "^\\d{2,5}$");

    /**
     * Reads the connection address/port from the Wireless debugging main page.
     * Returns null while the pairing-code dialog (with a six-digit code) is
     * open or when only the pairing port is visible.ROMs may render the
     * value as one "host:port" node, or as separate IP and port rows.
     */
    static Info parseConnectionPort(String text) {
        return parseConnectionPort(text, -1);
    }

    private static int validPort(String value, int excludePort) {
        try {
            int v = Integer.parseInt(value.trim());
            // Android ephemeral debugging ports are always >= 1024; this also
            // rejects stray IPv4 octets such as 192/168/5/24.
            if (v < 1024 || v > 65535 || v == excludePort) return -1;
            return v;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    static Info parseConnectionPort(String text, int excludePort) {
        if (text == null || text.trim().isEmpty()) return null;
        Info pairing = parse(text);
        if (pairing != null && pairing.code != null) return null;
        for (Pattern pat : new Pattern[]{HOST_PORT, HOST_PORT_RELAXED}) {
            Matcher hp = pat.matcher(text);
            while (hp.find()) {
                int port = validPort(hp.group(2), excludePort);
                if (port > 0) return new Info(hp.group(1), port, null);
            }
        }
        // Separate rows: an IPv4 somewhere plus a labeled or bare port line.
        String ipv4 = null;
        Matcher ip = IPV4.matcher(text);
        if (ip.find()) ipv4 = ip.group(1);
        if (ipv4 == null) return null;
        Matcher lp = LABELED_PORT.matcher(text);
        while (lp.find()) {
            int v = validPort(lp.group(1), excludePort);
            if (v > 0) return new Info(ipv4, v, null);
        }
        for (String raw : text.split("\\r?\\n")) {
            String line = raw.trim();
            if (!BARE_PORT_LINE.matcher(line).matches()) continue;
            int v = validPort(line, excludePort);
            if (v > 0) return new Info(ipv4, v, null);
        }
        // The port may be shown on the line right after the IPv4 value with
        // extra text around it (e.g. "36363 (点击复制)").
        String[] lines = text.split("\\r?\\n");
        for (int i = 0; i < lines.length; i++) {
            if (!lines[i].contains(ipv4)) continue;
            for (int j = i; j < Math.min(i + 3, lines.length); j++) {
                Matcher tok = PORT_TOKEN.matcher(lines[j]);
                while (tok.find()) {
                    int v = validPort(tok.group(1), excludePort);
                    if (v > 0) return new Info(ipv4, v, null);
                }
            }
            break;
        }
        return null;
    }

    private static String digits(String value) {
        return value == null ? "" : value.replaceAll("[^0-9]", "");
    }

    private PairingCodeParser() {}
}

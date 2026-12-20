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

    /**
     * Reads the connection address/port from the Wireless debugging main page.
     * Returns null while the pairing-code dialog (with a six-digit code) is open.
     */
    static Info parseConnectionPort(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        Info pairing = parse(text);
        if (pairing != null && pairing.code != null) return null;
        String lower = text.toLowerCase(Locale.ROOT);
        if (!(lower.contains("无线调试") || lower.contains("wireless debugging"))) {
            return null;
        }
        Matcher hp = HOST_PORT.matcher(text);
        if (!hp.find()) return null;
        String host = hp.group(1);
        try {
            int port = Integer.parseInt(hp.group(2));
            if (port > 0 && port <= 65535) return new Info(host, port, null);
        } catch (Throwable ignored) {}
        return null;
    }

    private static String digits(String value) {
        return value == null ? "" : value.replaceAll("[^0-9]", "");
    }

    private PairingCodeParser() {}
}

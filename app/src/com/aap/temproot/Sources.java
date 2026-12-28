package com.aap.temproot;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

/**
 * Switchable download / update sources: GitHub direct, Gitee (码云) mirror,
 * or GitHub through a public China proxy (ghproxy). All URLs used by the
 * app's update check and download buttons go through this class so the user
 * can switch sources without rebuilding.
 */
public final class Sources {
    public static final int SRC_GITHUB = 0;
    public static final int SRC_GITEE = 1;
    public static final int SRC_MIRROR = 2;

    public static final String GITHUB_REPO = "LJ6776/HonorTempRoot";
    public static final String DEFAULT_GITEE_REPO = "LJ67/HonorTempRoot";
    public static final String BRANCH = "main";

    private static final String PREF = "temp_root";
    private static final String KEY_SOURCE = "download_source";
    private static final String KEY_GITEE_REPO = "gitee_repo";

    /** Public GitHub proxies (China); tried in this order. */
    private static final String[] MIRROR_BASES = {
            "https://ghproxy.net/",
            "https://ghfast.top/",
            "https://gh-proxy.com/"
    };

    private Sources() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public static int source(Context c) {
        int v = prefs(c).getInt(KEY_SOURCE, SRC_GITHUB);
        return (v == SRC_GITEE || v == SRC_MIRROR) ? v : SRC_GITHUB;
    }

    public static void setSource(Context c, int v) {
        int n = (v == SRC_GITEE || v == SRC_MIRROR) ? v : SRC_GITHUB;
        prefs(c).edit().putInt(KEY_SOURCE, n).apply();
    }

    public static String sourceLabel(Context c) {
        switch (source(c)) {
            case SRC_GITEE:
                return "码云 Gitee";
            case SRC_MIRROR:
                return "国内加速镜像";
            default:
                return "GitHub";
        }
    }

    public static String sourceLabelFor(int v) {
        switch (v) {
            case SRC_GITEE:
                return "码云 Gitee";
            case SRC_MIRROR:
                return "国内加速镜像";
            default:
                return "GitHub";
        }
    }

    public static String giteeRepo(Context c) {
        String r = prefs(c).getString(KEY_GITEE_REPO, DEFAULT_GITEE_REPO);
        if (r == null) r = DEFAULT_GITEE_REPO;
        r = r.trim();
        if (r.startsWith("https://gitee.com/")) r = r.substring("https://gitee.com/".length());
        if (r.startsWith("http://gitee.com/")) r = r.substring("http://gitee.com/".length());
        while (r.endsWith("/")) r = r.substring(0, r.length() - 1);
        return r.isEmpty() ? DEFAULT_GITEE_REPO : r;
    }

    public static void setGiteeRepo(Context c, String repo) {
        String r = repo == null ? "" : repo.trim();
        if (r.startsWith("https://gitee.com/")) r = r.substring("https://gitee.com/".length());
        if (r.startsWith("http://gitee.com/")) r = r.substring("http://gitee.com/".length());
        while (r.endsWith("/")) r = r.substring(0, r.length() - 1);
        prefs(c).edit().putString(KEY_GITEE_REPO, r.isEmpty() ? DEFAULT_GITEE_REPO : r).apply();
    }

    public static String mirrorBase() {
        return MIRROR_BASES[0];
    }

    public static String githubRaw(String path) {
        return "https://raw.githubusercontent.com/" + GITHUB_REPO + "/" + BRANCH + "/" + path;
    }

    public static String githubReleasePage(String tag) {
        return "https://github.com/" + GITHUB_REPO + "/releases/tag/" + tag;
    }

    public static String githubReleaseAsset(String tag, String asset) {
        return "https://github.com/" + GITHUB_REPO + "/releases/download/" + tag + "/" + asset;
    }

    public static String rawUrlFor(int src, String path, Context c) {
        switch (src) {
            case SRC_GITEE:
                return "https://gitee.com/" + giteeRepo(c) + "/raw/" + BRANCH + "/" + path;
            case SRC_MIRROR:
                return mirrorBase() + "https://github.com/" + GITHUB_REPO + "/raw/" + BRANCH + "/" + path;
            default:
                return githubRaw(path);
        }
    }

    private static boolean hugeAssetTag(String tag) {
        // The device-image release is ~600 MB; Gitee caps single attachments at
        // 100 MB, so keep those files on the GitHub mirror instead of Gitee.
        return tag != null && tag.startsWith("device-resources");
    }

    public static String releasePageFor(int src, String tag, Context c) {
        switch (src) {
            case SRC_GITEE:
                if (hugeAssetTag(tag)) return mirrorBase() + githubReleasePage(tag);
                return "https://gitee.com/" + giteeRepo(c) + "/releases/tag/" + tag;
            case SRC_MIRROR:
                return mirrorBase() + githubReleasePage(tag);
            default:
                return githubReleasePage(tag);
        }
    }

    public static String releaseAssetFor(int src, String tag, String asset, Context c) {
        switch (src) {
            case SRC_GITEE:
                if (hugeAssetTag(tag)) {
                    return mirrorBase() + githubReleaseAsset(tag, asset);
                }
                return "https://gitee.com/" + giteeRepo(c) + "/releases/download/" + tag
                        + "/" + asset;
            case SRC_MIRROR:
                return mirrorBase() + githubReleaseAsset(tag, asset);
            default:
                return githubReleaseAsset(tag, asset);
        }
    }

    public static String githubRepoUrl() {
        return "https://github.com/" + GITHUB_REPO;
    }

    public static String githubReleasePageUrl(String tag) {
        return githubReleasePage(tag);
    }

    public static String giteeRepoUrl(Context c) {
        return "https://gitee.com/" + giteeRepo(c);
    }

    public static String giteeReleasePageUrl(Context c, String tag) {
        return "https://gitee.com/" + giteeRepo(c) + "/releases/tag/" + tag;
    }

    public static String giteeReleasesUrl(Context c) {
        return "https://gitee.com/" + giteeRepo(c) + "/releases";
    }

    public static String repoWebUrl(Context c) {
        switch (source(c)) {
            case SRC_GITEE:
                return "https://gitee.com/" + giteeRepo(c);
            case SRC_MIRROR:
                return mirrorBase() + "https://github.com/" + GITHUB_REPO;
            default:
                return "https://github.com/" + GITHUB_REPO;
        }
    }

    public static String rawUrl(Context c, String path) {
        return rawUrlFor(source(c), path, c);
    }

    public static String releasePageUrl(Context c, String tag) {
        return releasePageFor(source(c), tag, c);
    }

    public static String releaseAssetUrl(Context c, String tag, String asset) {
        return releaseAssetFor(source(c), tag, asset, c);
    }

    /**
     * Third-party projects (KernelSU / SukiSU / Shizuku) live on GitHub; with
     * the Gitee or mirror source selected we route GitHub links through the
     * China proxy so they stay reachable without a VPN.
     */
    public static String thirdPartyUrl(Context c, String url) {
        if (url == null) return null;
        if (source(c) == SRC_GITHUB) return url;
        if (url.startsWith("https://github.com/")
                || url.startsWith("https://raw.githubusercontent.com/")) {
            return mirrorBase() + url;
        }
        return url;
    }

    /** Order of sources to try when fetching a file: selected first, then GitHub, then Gitee, then mirror. */
    public static List<Integer> tryOrder(Context c) {
        int sel = source(c);
        List<Integer> out = new ArrayList<>();
        out.add(sel);
        if (!out.contains(SRC_MIRROR)) out.add(SRC_MIRROR);
        if (!out.contains(SRC_GITEE)) out.add(SRC_GITEE);
        if (!out.contains(SRC_GITHUB)) out.add(SRC_GITHUB);
        return out;
    }

    /** Candidate URLs for a release asset, selected source first. */
    public static List<String> releaseAssetCandidates(Context c, String tag, String asset) {
        List<String> out = new ArrayList<>();
        for (int s : tryOrder(c)) {
            String u = releaseAssetFor(s, tag, asset, c);
            if (!out.contains(u)) out.add(u);
        }
        return out;
    }
}

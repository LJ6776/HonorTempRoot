package com.aap.temproot;

import android.content.Context;
import android.content.res.AssetManager;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** Extract embedded exploit assets to an app-external directory the shell can read. */
public final class Assets {
    private static final String REL = "6.12.58-android16-6-g142ddad31e60-abogki576095858-4k";
    private static final String[] FILES = {
        "exp", "kernelsu.ko", "ksud",
        "ko-syms-" + REL + ".txt",
        "profile.json", "extract_manager.sh"
    };
    private static final String[] FILES_53361 = {
        "cve53361", "ksu_chain.sh", "cve53361-post.sh",
        "hb-manager.ko", "ko_patch", "ksud-cleanroom",
        "syms_kernel.txt", "run_53361.sh",
        "LICENSE", "NOTICE", "THIRD-PARTY-NOTICES.md"
    };
    private static final String[] FILES_98260 = {
        "libmagicroot.so", "magicroot", "run.sh", "root_stage.sh", "clean.sh",
        "ko-syms-6.12.38-android16-5-gfde7767f6ef6-abogki481467632-4k.txt",
        "ko-syms-6.12.58-android16-6-g142ddad31e60-abogki576095858-4k.txt",
        "ko-syms-6.12.58-android16-6-g3a7ac1674240-abogki541502914-4k.txt"
    };
    private static final String[] FILES_143204 = {
        "uar", "profile-aap-6.12.81.json", "profile-g142-6.12.58.json",
        "ksyms_raw-aap-6.12.81.txt", "ksyms_raw-g142-6.12.58.txt",
        "pwn_stage", "pwn_stage_c24t2", "root_payload", "root_socket_client", "ko_patch",
        "ksu-uar.ko", "ksud", "root_stage.sh", "ksu_grant", "ksu_grant.sh",
        "extract_manager_ksud.sh",
        "LICENSE", "NOTICE", "LICENSE-HOneClick", "HONECLICK-NOTICE.txt"
    };
    private static final String[] FILES_HAPT = {
        "exp99491", "LICENSE", "SOURCE-OFFER.txt"
    };
    private static final String[] FILES_BUILTIN = {
        "profile.json", "syms.txt", "LICENSE", "README.txt"
    };
    private static final String[] FILES_43499 = {
        "setup.sh", "ksu_loader.tmpl", "ksu_rules", "kernelsu.ko",
        "load_ko", "magiskpolicy", "ksud", "kmsg_dumper",
        "manifest", "LICENSE", "README.txt"
    };
    private static final String[] FILES_HONEY125 = {
        "ko_patch", "ksu_grant", "ksu_grant.sh",
        "ksud", "root_stage.sh", "extract_manager_ksud.sh"
    };

    private static File binDir(Context ctx, String name) throws IOException {
        File d = new File(ctx.getExternalFilesDir(null), name);
        if (!d.exists() && !d.mkdirs()) throw new IOException("mkdir " + d);
        return d;
    }

    private static File binDir(Context ctx) throws IOException {
        return binDir(ctx, "bin");
    }

    private static void copy(Context ctx, String name, File f) throws IOException {
        AssetManager am = ctx.getAssets();
        InputStream in = am.open(name);
        OutputStream out = new FileOutputStream(f);
        byte[] b = new byte[65536];
        int k;
        while ((k = in.read(b)) > 0) out.write(b, 0, k);
        out.close();
        in.close();
    }

    public static String extractAll(Context ctx) throws IOException {
        File d = binDir(ctx);
        for (String n : FILES) {
            copy(ctx, n, new File(d, n));
        }
        return d.getAbsolutePath();
    }

    /**
     * Extract the experimental CVE-2026-53361 fallback chain.  This is kept
     * separate from the verified 99491 payload because it has its own engine,
     * KernelSU LKM and on-device orchestration scripts.
     */
    public static String extract53361(Context ctx) throws IOException {
        File d = binDir(ctx, "bin53361");
        for (String n : FILES_53361) {
            copy(ctx, "cve53361/" + n, new File(d, n));
        }
        return d.getAbsolutePath();
    }

    /** Extract the CVE-2026-98260 (YLP-W00) experimental fallback chain. */
    public static String extract98260(Context ctx) throws IOException {
        File d = binDir(ctx, "bin98260");
        for (String n : FILES_98260) {
            copy(ctx, "cve98260/" + n, new File(d, n));
        }
        return d.getAbsolutePath();
    }

    /** Extract the experimental CVE-2026-143204 chain (Honor 6.12.81 / g142). */
    public static String extract143204(Context ctx) throws IOException {
        File d = binDir(ctx, "bin143204");
        for (String n : FILES_143204) {
            copy(ctx, "cve143204/" + n, new File(d, n));
        }
        return d.getAbsolutePath();
    }

    /**
     * Extract the HOneClick PNM-125 assets that were verified on
     * 6.12.81-android16-6-g890797cbdad4-abogki586174351-4k.  These keep
     * their original on-device names because exp125 looks them up in
     * /data/local/tmp.
     */
    public static String extractHoneClick125(Context ctx, String label) throws IOException {
        File d = binDir(ctx, "honeclick125");
        for (String n : FILES_HONEY125) {
            copy(ctx, "honeclick125/" + n, new File(d, n));
        }
        copy(ctx, "honeclick125/exp/" + label, new File(d, "exp125"));
        copy(ctx, "honeclick125/lkm/" + label + ".ko",
                new File(d, "ksu-template-125.ko"));
        copy(ctx, "honeclick125/syms/" + label + ".txt",
                new File(d, "ko_syms-125.txt"));
        return d.getAbsolutePath();
    }

    /** Extract the CVE-2026-43499 GhostLock bundle for HONOR 90 (REA-NX9). */
    public static String extract43499(Context ctx) throws IOException {
        File d = binDir(ctx, "bin43499");
        for (String n : FILES_43499) {
            copy(ctx, "cve43499/" + n, new File(d, n));
        }
        File ex = new File(d, "exploits/9.0.0.211");
        if (!ex.exists() && !ex.mkdirs()) throw new IOException("mkdir " + ex);
        copy(ctx, "cve43499/exploits/9.0.0.211/exploit", new File(ex, "exploit"));
        return d.getAbsolutePath();
    }

    /** Extract a built-in JSON-profile kernel (profile + ko-syms) by name. */
    public static String extractBuiltin99491(Context ctx, String name) throws IOException {
        File d = binDir(ctx, "builtin99491_" + name);
        for (String n : FILES_BUILTIN) {
            copy(ctx, "cve99491builtin/" + name + "/" + n, new File(d, n));
        }
        return d.getAbsolutePath();
    }

    /** Extract the HAPT 99491 engine and the per-kernel profile + syms. */
    public static String extractHapt99491(Context ctx, String token) throws IOException {
        File d = binDir(ctx, "hapt99491");
        for (String n : FILES_HAPT) {
            copy(ctx, "hapt99491/" + n, new File(d, n));
        }
        copy(ctx, "hapt99491/profile-" + token, new File(d, "profile"));
        copy(ctx, "hapt99491/syms-" + token, new File(d, "syms"));
        return d.getAbsolutePath();
    }

    /** Extract just the cleanup shell script for the temp-file cleanup button. */
    public static String extractCleanScript(Context ctx) throws IOException {
        File d = binDir(ctx);
        File f = new File(d, "clean.sh");
        copy(ctx, "clean.sh", f);
        return f.getAbsolutePath();
    }
}

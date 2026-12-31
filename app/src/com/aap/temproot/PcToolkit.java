package com.aap.temproot;

import android.content.Context;
import android.content.res.AssetManager;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Builds the PC-side direct USB root package from the app's embedded payload. */
final class PcToolkit {
    static final String TOP_DIR = "pc-usb-root";
    static final String ZIP_NAME = "pc-usb-root.zip";
    static final String REMOTE_ZIP =
            "/sdcard/Android/data/com.aap.temproot/files/" + ZIP_NAME;
    private static final String REL =
            "6.12.58-android16-6-g142ddad31e60-abogki576095858-4k";
    private static final String SYMS = "ko-syms-" + REL + ".txt";
    private static final String[] TOP_FILES = {
            "README.txt", "usb_root.sh", "usb_root.ps1", "usb_root.bat"
    };
    private static final String[] PAYLOAD_FILES = {
            "exp", "ksud", "kernelsu.ko", "profile.json",
            "extract_manager.sh", SYMS
    };
    private static final String[] FILES_98260 = {
            "LICENSE", "THIRD_PARTY_NOTICES.md",
            "libmagicroot.so", "magicroot", "run.sh", "root_stage.sh", "clean.sh",
            "ko-syms-6.12.38-android16-5-gfde7767f6ef6-abogki481467632-4k.txt",
            "ko-syms-6.12.58-android16-6-g142ddad31e60-abogki576095858-4k.txt",
            "ko-syms-6.12.58-android16-6-g3a7ac1674240-abogki541502914-4k.txt"
    };
    private static final String[] FILES_53361 = {
            "LICENSE", "NOTICE", "THIRD-PARTY-NOTICES.md",
            "cve53361", "ksu_chain.sh", "cve53361-post.sh",
            "hb-manager.ko", "ko_patch", "ksud-cleanroom",
            "syms_kernel.txt", "run_53361.sh"
    };
    private static final String[] FILES_143204 = {
            "uar", "profile-aap-6.12.81.json", "profile-g142-6.12.58.json",
            "ksyms_raw-aap-6.12.81.txt", "ksyms_raw-g142-6.12.58.txt",
            "LICENSE", "NOTICE"
    };
    private static final String[] FILES_43499 = {
            "setup.sh", "ksu_loader.tmpl", "ksu_rules", "kernelsu.ko",
            "load_ko", "magiskpolicy", "ksud", "kmsg_dumper",
            "manifest", "LICENSE", "README.txt"
    };

    static File buildZip(Context ctx) throws IOException {
        File dir = ctx.getExternalFilesDir(null);
        if (dir == null) throw new IOException("外部文件目录不可用");
        if (!dir.exists() && !dir.mkdirs()) throw new IOException("无法创建外部文件目录");
        File tmp = new File(dir, ZIP_NAME + ".tmp");
        File out = new File(dir, ZIP_NAME);
        ZipOutputStream zos = null;
        try {
            zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(tmp)));
            AssetManager am = ctx.getAssets();
            for (String name : TOP_FILES) {
                addAsset(zos, am, "pc-usb-root/" + name, TOP_DIR + "/" + name);
            }
            for (String name : PAYLOAD_FILES) {
                addAsset(zos, am, name, TOP_DIR + "/payload/" + name);
            }
            for (String name : FILES_98260) {
                addAsset(zos, am, "cve98260/" + name,
                        TOP_DIR + "/payload/cve98260/" + name);
            }
            for (String name : FILES_53361) {
                addAsset(zos, am, "cve53361/" + name,
                        TOP_DIR + "/payload/cve53361/" + name);
            }
            for (String name : FILES_143204) {
                addAsset(zos, am, "cve143204/" + name,
                        TOP_DIR + "/payload/cve143204/" + name);
            }
            for (String name : FILES_43499) {
                addAsset(zos, am, "cve43499/" + name,
                        TOP_DIR + "/payload/cve43499/" + name);
            }
            addAsset(zos, am, "cve43499/exploits/9.0.0.211/exploit",
                    TOP_DIR + "/payload/cve43499/exploits/9.0.0.211/exploit");
            zos.finish();
        } finally {
            if (zos != null) {
                try { zos.close(); } catch (Throwable ignored) {}
            }
        }
        if (out.exists() && !out.delete()) throw new IOException("无法替换旧的电脑端提权包");
        if (!tmp.renameTo(out)) throw new IOException("无法生成电脑端提权包");
        return out;
    }

    private static void addAsset(ZipOutputStream zos, AssetManager am,
                                 String assetName, String entryName) throws IOException {
        InputStream in = null;
        try {
            in = am.open(assetName);
            zos.putNextEntry(new ZipEntry(entryName));
            byte[] buf = new byte[65536];
            int n;
            while ((n = in.read(buf)) > 0) zos.write(buf, 0, n);
            zos.closeEntry();
        } finally {
            if (in != null) {
                try { in.close(); } catch (Throwable ignored) {}
            }
        }
    }

    static String windowsCommand(String managerToken, String chainToken) {
        return "adb pull " + REMOTE_ZIP + " .; "
                + "Expand-Archive -Path \".\\pc-usb-root.zip\" -DestinationPath \".\" -Force; "
                + "& \".\\" + TOP_DIR + "\\usb_root.bat\" -Manager " + managerToken
                + " -Chain " + chainToken;
    }

    static String unixCommand(String managerToken, String chainToken) {
        return "adb pull " + REMOTE_ZIP + " /tmp/ && cd /tmp && rm -rf " + TOP_DIR
                + " && unzip -o " + ZIP_NAME
                + " && chmod +x " + TOP_DIR + "/usb_root.sh"
                + " && ./" + TOP_DIR + "/usb_root.sh --manager " + managerToken
                + " --chain " + chainToken;
    }

    private PcToolkit() {}
}

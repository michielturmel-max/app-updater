package nl.michiel.updater;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public final class Updater {

    public interface Logger {
        void log(String line);
    }

    public static final String PREFS = "updater";

    private Updater() {
    }

    public static void runAll(Context ctx, Logger log) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int updated = 0;
        int failed = 0;

        for (Tracked t : Tracked.ALL) {
            String installed = installedVersion(ctx, t.pkg);
            if (installed == null) {
                log.log("— " + t.name + ": niet geïnstalleerd, overslaan");
                continue;
            }
            try {
                Github.Release release = Github.latest(t.repo);
                Github.Asset asset = pick(release.assets, t.asset);
                String seen = prefs.getString("tag:" + t.pkg, null);

                if (versionMatches(installed, release.tag)) {
                    prefs.edit().putString("tag:" + t.pkg, release.tag).apply();
                    log.log("— " + t.name + ": up-to-date (" + installed + ")");
                    continue;
                }
                if (asset == null) {
                    log.log("— " + t.name + ": geen geschikte APK in " + release.tag);
                    continue;
                }
                if (release.tag.equals(seen)) {
                    log.log("— " + t.name + ": " + release.tag + " al geprobeerd, installatie mislukt?");
                }

                log.log("— " + t.name + ": update " + installed + " → " + release.tag
                        + " (" + (asset.size / 1048576) + " MB)");
                File apk = new File(ctx.getCacheDir(), "update-" + t.pkg + ".apk");
                download(asset.url, apk);
                String result = install(apk);
                apk.delete();

                if (result.startsWith("OK")) {
                    prefs.edit().putString("tag:" + t.pkg, release.tag).apply();
                    log.log("   geïnstalleerd");
                    updated++;
                } else {
                    prefs.edit().putString("tag:" + t.pkg, release.tag).apply();
                    log.log("   mislukt: " + result);
                    failed++;
                }
            } catch (Exception e) {
                log.log("— " + t.name + ": fout (" + e.getMessage() + ")");
                failed++;
            }
        }
        prefs.edit().putLong("lastRun", System.currentTimeMillis()).apply();
        log.log(updated == 0 && failed == 0
                ? "Klaar: alles up-to-date."
                : "Klaar: " + updated + " bijgewerkt, " + failed + " mislukt.");
    }

    static Github.Asset pick(Github.Asset[] assets, String want) {
        Github.Asset arm64 = null;
        Github.Asset plain = null;
        for (Github.Asset a : assets) {
            String n = a.name.toLowerCase();
            if (!n.endsWith(".apk")) continue;
            if (n.contains("armeabi") || n.contains("x86") || n.contains("v7a")) continue;
            if (!n.contains(want.toLowerCase())) continue;
            if (n.contains("arm64")) {
                if (arm64 == null) arm64 = a;
            } else if (plain == null) {
                plain = a;
            }
        }
        return arm64 != null ? arm64 : plain;
    }

    static boolean versionMatches(String installed, String tag) {
        String norm = tag.startsWith("v") || tag.startsWith("V") ? tag.substring(1) : tag;
        int dash = norm.indexOf('-');
        if (dash > 0) norm = norm.substring(0, dash);
        norm = norm.trim();
        if (norm.isEmpty()) return false;
        return installed.startsWith(norm) || norm.startsWith(installed);
    }

    static String installedVersion(Context ctx, String pkg) {
        try {
            return ctx.getPackageManager().getPackageInfo(pkg, 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        }
    }

    static void download(String url, File out) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(20000);
        c.setReadTimeout(60000);
        c.setRequestProperty("User-Agent", "AppUpdater/1.0 (Android)");
        c.setInstanceFollowRedirects(true);
        try {
            int code = c.getResponseCode();
            if (code != 200) throw new IOException("download HTTP " + code);
            try (InputStream in = c.getInputStream(); OutputStream os = new FileOutputStream(out)) {
                byte[] buf = new byte[65536];
                int n;
                while ((n = in.read(buf)) > 0) {
                    os.write(buf, 0, n);
                }
            }
        } finally {
            c.disconnect();
        }
    }

    static String install(File apk) {
        String tmp = "/data/local/tmp/updater-" + System.currentTimeMillis() + ".apk";
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"su", "-c", "cat > " + tmp});
            try (OutputStream os = p.getOutputStream(); FileInputStream in = new FileInputStream(apk)) {
                byte[] buf = new byte[65536];
                int n;
                while ((n = in.read(buf)) > 0) {
                    os.write(buf, 0, n);
                }
                os.flush();
            }
            if (p.waitFor() != 0) return "root geweigerd";

            Process q = Runtime.getRuntime().exec(new String[]{
                    "su", "-c", "pm install -r -d " + tmp + " 2>&1; rm -f " + tmp});
            String out = read(q.getInputStream()) + read(q.getErrorStream());
            int code = q.waitFor();
            if (code == 0 && out.contains("Success")) return "OK";
            return out.trim().isEmpty() ? "pm install faalde" : out.trim();
        } catch (Exception e) {
            return e.toString();
        }
    }

    private static String read(InputStream in) throws IOException {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = in.read(buf)) > 0) {
            out.write(buf, 0, n);
        }
        return out.toString("UTF-8");
    }
}

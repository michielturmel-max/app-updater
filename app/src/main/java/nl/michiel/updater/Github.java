package nl.michiel.updater;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public final class Github {

    public static final class Asset {
        public final String name;
        public final String url;
        public final long size;

        Asset(String name, String url, long size) {
            this.name = name;
            this.url = url;
            this.size = size;
        }
    }

    public static final class Release {
        public final String tag;
        public final Asset[] assets;

        Release(String tag, Asset[] assets) {
            this.tag = tag;
            this.assets = assets;
        }
    }

    private Github() {
    }

    public static Release latest(String repo) throws IOException, JSONException {
        JSONObject json = new JSONObject(get("https://api.github.com/repos/" + repo + "/releases/latest"));
        if (!json.has("tag_name")) {
            throw new IOException("geen release: " + json.optString("message", repo));
        }
        JSONArray list = json.optJSONArray("assets");
        Asset[] assets = new Asset[list == null ? 0 : list.length()];
        for (int i = 0; i < assets.length; i++) {
            JSONObject a = list.getJSONObject(i);
            assets[i] = new Asset(a.getString("name"), a.getString("browser_download_url"), a.optLong("size"));
        }
        return new Release(json.getString("tag_name"), assets);
    }

    public static String get(String url) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(20000);
        c.setReadTimeout(30000);
        c.setRequestProperty("User-Agent", "AppUpdater/1.0 (Android)");
        c.setRequestProperty("Accept", "application/vnd.github+json");
        try {
            int code = c.getResponseCode();
            if (code != 200) {
                throw new IOException("HTTP " + code);
            }
            try (InputStream in = c.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[16384];
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                }
                return out.toString("UTF-8");
            }
        } finally {
            c.disconnect();
        }
    }
}

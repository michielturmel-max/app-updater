package nl.michiel.updater;

public final class Tracked {

    public final String name;
    public final String pkg;
    public final String repo;
    public final String asset;
    public final boolean required;

    public Tracked(String name, String pkg, String repo, String asset) {
        this(name, pkg, repo, asset, false);
    }

    public Tracked(String name, String pkg, String repo, String asset, boolean required) {
        this.name = name;
        this.pkg = pkg;
        this.repo = repo;
        this.asset = asset;
        this.required = required;
    }

    public static final Tracked[] ALL = {
        new Tracked("Metrolist", "com.metrolist.music", "mostafaalagamy/Metrolist", "metrolist-izzy"),
        new Tracked("SimpMusic", "com.maxrave.simpmusic", "maxrave-dev/SimpMusic", "foss-arm64"),
        new Tracked("Spotube", "org.spotube.spotube", "KRTirtho/spotube", "android-all-arch"),
        new Tracked("Cromite", "org.cromite.cromite", "uazo/cromite", "arm64_chromepublic"),
        new Tracked("Shizuku", "moe.shizuku.privileged.api", "RikkaApps/Shizuku", "release.apk"),
        new Tracked("ReVanced Manager Plus", "com.revanced.net.revancedmanager",
                "vancedto/vanced-manager-plus", "revanced_manager_plus"),
        new Tracked("LightCraft", "io.github.artcraftandroid.lightcraft",
                "bearcraft-studios/lightcraft-android", "-android-"),
        new Tracked("PhotoCraft", "io.github.artcraftandroid.procraft",
                "bearcraft-studios/procraft", "android-arm64"),
        new Tracked("WordCraft", "io.github.artcraftandroid.wordcraft",
                "bearcraft-studios/wordcraft-android", "-android-"),
        new Tracked("PdfCraft", "io.github.artcraftandroid.pdfcraft",
                "bearcraft-studios/pdfcraft-android", "-android-"),
        new Tracked("GridCraft", "io.github.artcraftandroid.gridcraft",
                "bearcraft-studios/gridcraft-android", "-android-"),
        new Tracked("CapCraft", "io.github.artcraftandroid.capcraft",
                "bearcraft-studios/capcraft-android", "-android-"),
        new Tracked("FilmCraft", "io.github.artcraftandroid.filmcraft",
                "bearcraft-studios/filmcraft-android", "-android-"),
        new Tracked("ToonCraft", "io.github.artcraftandroid.tooncraft",
                "bearcraft-studios/tooncraft", "android-arm64"),
        new Tracked("App Updater", "nl.michiel.updater",
                "michielturmel-max/app-updater", "updater.apk")
    };
}

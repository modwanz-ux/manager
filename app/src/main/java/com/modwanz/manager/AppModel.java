package com.modwanz.manager;

public class AppModel {

    public String name;
    public String description;
    public String latest;
    public String installed;
    public String icon;
    public String apk;
    public String packageName;
    public String infoKey;

    // ➤ Constructor kosong (WAJIB agar tidak error ketika new AppModel() )
    public AppModel() {
    }

    // ➤ Constructor lengkap
    public AppModel(String name, String description, String latest,
                    String installed, String icon, String apk,
                    String packageName, String infoKey) {

        this.name = name;
        this.description = description;
        this.latest = latest;
        this.installed = installed;
        this.icon = icon;
        this.apk = apk;
        this.packageName = packageName;
        this.infoKey = infoKey;
    }
}
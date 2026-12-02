package com.vandenheste.klikr.bean;

/* JADX INFO: loaded from: classes.dex */
public class SearchDeviceBean implements Comparable<SearchDeviceBean> {
    public int id;
    public String name;

    @Override // java.lang.Comparable
    public int compareTo(SearchDeviceBean another) {
        return this.name.compareToIgnoreCase(another.name);
    }
}

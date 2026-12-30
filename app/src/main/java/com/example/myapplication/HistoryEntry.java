package com.example.myapplication;

public class HistoryEntry {
    public final long id;
    public final String cityId,time,raw;
    public final int aqi;
    public HistoryEntry(long id,String cityId,String time,int aqi,String raw) {
        this.id=id; this.cityId=cityId; this.time=time; this.aqi=aqi; this.raw=raw;
    }
}

package com.example.myapplication;

public class City {
    public final String id, name;
    public final double lat, lon;
    public City(String id, String name, double lat, double lon) {
        this.id=id; this.name=name; this.lat=lat; this.lon=lon;
    }
    @Override public String toString() { return name; }
}

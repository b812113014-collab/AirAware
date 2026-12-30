package com.example.myapplication;

import java.io.Serializable;
public class ForecastPoint implements Serializable {
    public final String time;
    public final int aqi;
    public final double pm25;
    public ForecastPoint(String time, int aqi, double pm25) {
        this.time=time; this.aqi=aqi; this.pm25=pm25;
    }
}

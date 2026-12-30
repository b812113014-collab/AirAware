package com.example.myapplication;

import java.util.ArrayList;
import java.io.Serializable;

public class AirReading implements Serializable {
    public final String cityId, time;
    public final int aqi;
    public final double pm25, pm10;
    public final ArrayList<ForecastPoint> forecast;
    public AirReading(String cityId, String time, int aqi, double pm25,
                      double pm10, ArrayList<ForecastPoint> forecast) {
        this.cityId=cityId; this.time=time; this.aqi=aqi;
        this.pm25=pm25; this.pm10=pm10; this.forecast=forecast;
    }
}

package com.example.myapplication;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import org.json.*;

public class AirApi {
    public String fetch(City city) throws IOException {
        String url = "https://air-quality-api.open-meteo.com/v1/air-quality"
            + "?latitude=" + city.lat + "&longitude=" + city.lon
            + "&current=us_aqi,pm2_5,pm10&hourly=us_aqi,pm2_5"
            + "&forecast_days=2&timezone=Asia%2FTaipei";
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(12000);
        conn.setReadTimeout(15000);
        conn.setRequestProperty("Accept", "application/json");
        try {
            int status=conn.getResponseCode();
            if(status!=200) throw new IOException("HTTP " + status);
            try(BufferedReader reader=new BufferedReader(new InputStreamReader(
                    conn.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder sb=new StringBuilder(); String line;
                while((line=reader.readLine())!=null) sb.append(line);
                return sb.toString();
            }
        } finally { conn.disconnect(); }
    }

    public AirReading parse(String cityId, String raw) throws JSONException {
        JSONObject root=new JSONObject(raw);
        JSONObject cur=root.getJSONObject("current");
        String time=cur.getString("time");
        int aqi=cur.isNull("us_aqi") ? -1 : cur.getInt("us_aqi");
        double pm25=cur.optDouble("pm2_5", Double.NaN);
        double pm10=cur.optDouble("pm10", Double.NaN);
        if(aqi<0) throw new JSONException("API 未提供 AQI");
        JSONObject hour=root.getJSONObject("hourly");
        JSONArray times=hour.getJSONArray("time");
        JSONArray aqis=hour.getJSONArray("us_aqi");
        JSONArray pm=hour.getJSONArray("pm2_5");
        ArrayList<ForecastPoint> points=new ArrayList<>();
        for(int i=0;i<times.length() && points.size()<12;i++) {
            String t=times.getString(i);
            if(t.compareTo(time)<0 || aqis.isNull(i)) continue;
            points.add(new ForecastPoint(t, aqis.getInt(i),
                    pm.optDouble(i,Double.NaN)));
        }
        return new AirReading(cityId,time,aqi,pm25,pm10,points);
    }
}

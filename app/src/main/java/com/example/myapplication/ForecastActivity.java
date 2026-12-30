package com.example.myapplication;

import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import java.util.ArrayList;

public class ForecastActivity extends Activity {
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved); setContentView(R.layout.activity_forecast);
        findViewById(R.id.back).setOnClickListener(v -> finish());
        TextView title=findViewById(R.id.page_title), info=findViewById(R.id.info);
        ListView list=findViewById(R.id.list);
        try {
            String id=getIntent().getStringExtra("city_id");
            AirReading r=new AirApi().parse(id,getIntent().getStringExtra("raw"));
            title.setText(Cities.byId(id).name+"｜小時預報");
            info.setText("依 "+r.time.replace("T"," ")+" 模型資料，顯示最多 12 筆");
            ArrayList<RowAdapter.Row> rows=new ArrayList<>();
            for(ForecastPoint p:r.forecast) rows.add(new RowAdapter.Row(
                p.time.replace("T"," "),Aqi.label(p.aqi)+"  PM2.5 "+Aqi.number(p.pm25)+" μg/m³",
                "AQI "+p.aqi));
            list.setAdapter(new RowAdapter(this,rows));
            if(rows.isEmpty()) info.setText("此筆資料沒有可用預報");
        }catch(Exception e){info.setText("無法讀取預報");}
    }
}

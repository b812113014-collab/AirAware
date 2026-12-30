package com.example.myapplication;

import android.app.*;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import java.util.ArrayList;

public class HistoryActivity extends Activity {
    private AirDb db;
    private ListView list;
    private TextView info;
    private ArrayList<HistoryEntry> entries;
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);setContentView(R.layout.activity_history);
        db=new AirDb(this);list=findViewById(R.id.list);info=findViewById(R.id.info);
        findViewById(R.id.back).setOnClickListener(v -> finish());
        findViewById(R.id.clear_history).setOnClickListener(v ->
            new AlertDialog.Builder(this).setTitle("清除所有查詢紀錄？")
                .setMessage("清除後無法使用舊的離線快取，收藏不受影響。")
                .setNegativeButton("取消",null).setPositiveButton("清除",(d,w)->{
                    db.clearHistory();render();
                }).show());
        list.setOnItemClickListener((p,v,pos,id)->{
            HistoryEntry e=entries.get(pos);
            Intent intent=new Intent(this,ForecastActivity.class);
            intent.putExtra("city_id",e.cityId); intent.putExtra("raw",e.raw);
            startActivity(intent);
        });render();
    }
    private void render(){
        entries=db.history();ArrayList<RowAdapter.Row> rows=new ArrayList<>();
        for(HistoryEntry e:entries) rows.add(new RowAdapter.Row(
            Cities.byId(e.cityId).name,e.time.replace("T"," ")+"  "+Aqi.label(e.aqi),
            "AQI "+e.aqi));
        list.setAdapter(new RowAdapter(this,rows));
        info.setText(entries.isEmpty()?"尚無成功查詢資料":"共 "+entries.size()+" 筆模型時間紀錄");
    }
    @Override protected void onDestroy(){db.close();super.onDestroy();}
}

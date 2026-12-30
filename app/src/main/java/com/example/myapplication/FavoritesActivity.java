package com.example.myapplication;

import android.app.*;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import java.util.ArrayList;

public class FavoritesActivity extends Activity {
    private AirDb db;
    private ListView list;
    private TextView info;
    private ArrayList<City> cities;
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);setContentView(R.layout.activity_favorites);
        db=new AirDb(this);list=findViewById(R.id.list);info=findViewById(R.id.info);
        findViewById(R.id.back).setOnClickListener(v -> finish());
        list.setOnItemClickListener((p,v,pos,id)-> {
            Intent result=new Intent();result.putExtra("city_id",cities.get(pos).id);
            setResult(RESULT_OK,result);finish();
        });
        list.setOnItemLongClickListener((p,v,pos,id)->{
            City city=cities.get(pos);
            new AlertDialog.Builder(this).setTitle("移除 "+city.name+"？")
                .setNegativeButton("取消",null).setPositiveButton("移除",(d,w)->{
                    db.removeFavorite(city.id);render();
                }).show();return true;
        });render();
    }
    private void render(){
        cities=db.favorites();
        ArrayList<RowAdapter.Row> rows=new ArrayList<>();
        for(City c:cities) rows.add(new RowAdapter.Row(c.name,"點擊返回查詢，長按移除","收藏"));
        list.setAdapter(new RowAdapter(this,rows));
        info.setText(cities.isEmpty()?"尚無收藏，請從首頁加入城市":"共 "+cities.size()+" 個城市");
    }
    @Override protected void onDestroy(){db.close();super.onDestroy();}
}

package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import com.airbnb.lottie.LottieAnimationView;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private Spinner citySpinner;
    private TextView status,aqi,category,pm25,pm10,time;
    private Button refresh,favorite,forecast,speech;
    private LottieAnimationView animation;
    private AirDb db;
    private SpeechHelper voice;
    private AirReading reading;
    private String rawReading;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private int generation;
    private boolean destroyed;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        setContentView(R.layout.activity_main);
        db=new AirDb(this); voice=new SpeechHelper(this);
        citySpinner=findViewById(R.id.city_spinner);
        status=findViewById(R.id.status); aqi=findViewById(R.id.aqi);
        category=findViewById(R.id.category); pm25=findViewById(R.id.pm25);
        pm10=findViewById(R.id.pm10); time=findViewById(R.id.model_time);
        refresh=findViewById(R.id.refresh); favorite=findViewById(R.id.favorite);
        forecast=findViewById(R.id.forecast); speech=findViewById(R.id.speech);
        animation=findViewById(R.id.air_anim);
        animation.setAnimation(R.raw.air_pulse);
        animation.setRepeatCount(-1);

        ArrayAdapter<City> adapter=new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,Cities.ALL);
        citySpinner.setAdapter(adapter);

        String id=getIntent().getStringExtra("city_id");
        if(saved!=null) id=saved.getString("city_id",id);
        citySpinner.setSelection(Cities.indexOf(id));

        citySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p,View v,int pos,long row) {
                load(Cities.ALL[pos]);
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });
        refresh.setOnClickListener(v -> load(selected()));
        favorite.setOnClickListener(v -> {
            City city=selected();
            if(db.favorite(city.id)) {
                db.removeFavorite(city.id); toast("已移除收藏");
            } else {
                db.addFavorite(city.id); toast("已加入收藏");
            }
            updateStar();
        });
        forecast.setOnClickListener(v -> {
            if(reading==null || rawReading==null) return;
            Intent i=new Intent(this,ForecastActivity.class);
            i.putExtra("city_id",reading.cityId);
            i.putExtra("raw",rawReading); startActivity(i);
        });
        speech.setOnClickListener(v -> {
            if(reading!=null && !voice.speak(reading))
                toast("中文語音尚未就緒，請確認裝置已安裝中文語音引擎");
        });
        findViewById(R.id.open_favorites).setOnClickListener(v ->
                startActivityForResult(new Intent(this,FavoritesActivity.class),11));
        findViewById(R.id.open_history).setOnClickListener(v ->
                startActivity(new Intent(this,HistoryActivity.class)));
        findViewById(R.id.open_about).setOnClickListener(v ->
                startActivity(new Intent(this,AboutActivity.class)));
    }

    private City selected(){return Cities.ALL[Math.max(0,citySpinner.getSelectedItemPosition())];}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private void updateStar(){favorite.setText(db.favorite(selected().id)?"移除收藏":"加入收藏");}

    private void load(City city) {
        final int ticket=++generation;
        reading=null; rawReading=null;
        aqi.setText("—"); category.setText("查詢中"); category.setTextColor(0xFF53676A);
        pm25.setText("—"); pm10.setText("—"); time.setText("—");
        forecast.setEnabled(false); speech.setEnabled(false); refresh.setEnabled(false);
        status.setText("正在連線至 Open-Meteo…");
        animation.setRepeatCount(-1); animation.setVisibility(View.VISIBLE); animation.playAnimation();
        updateStar();
        worker.execute(() -> {
            AirApi api=new AirApi();
            AirReading result=null; String raw=null; String message;
            // Each background task owns its DB connection.
            try(AirDb taskDb=new AirDb(getApplicationContext())) {
                try {
                    raw=api.fetch(city); result=api.parse(city.id,raw);
                    taskDb.save(result,raw);
                    message="已取得 API 資料";
                } catch(Exception e) {
                    android.util.Log.w("AirAware","API request failed: "+e.getMessage());
                    String cached=taskDb.latest(city.id);
                    if(cached!=null) {
                        try {
                            result=api.parse(city.id,cached); raw=cached;
                        } catch(Exception ignored) { result=null; raw=null; }
                    }
                    message=result==null?"連線失敗，且尚無快取。請重試。"
                            :"連線失敗，顯示先前成功的離線快取";
                }
            } catch(Exception e) {
                message="資料庫錯誤："+e.getClass().getSimpleName();
            }
            final AirReading finalResult=result;
            final String finalRaw=raw, finalMessage=message;
            runOnUiThread(() -> {
                if(destroyed || ticket!=generation) return;
                animation.cancelAnimation(); animation.setVisibility(View.GONE);
                refresh.setEnabled(true); status.setText(finalMessage);
                if(finalResult==null) {category.setText("無資料");return;}
                reading=finalResult; rawReading=finalRaw;
                aqi.setText(String.valueOf(reading.aqi));
                category.setText(Aqi.label(reading.aqi));
                category.setTextColor(Aqi.color(reading.aqi));
                pm25.setText(Aqi.number(reading.pm25));
                pm10.setText(Aqi.number(reading.pm10));
                time.setText("模型時間："+reading.time.replace("T"," ")+" (臺灣)");
                forecast.setEnabled(true); speech.setEnabled(true);
            });
        });
    }
    @Override protected void onResume(){super.onResume(); if(db!=null) updateStar();}
    @Override protected void onActivityResult(int req,int res,Intent data) {
        super.onActivityResult(req,res,data);
        if(req==11 && res==RESULT_OK && data!=null) {
            int pos=Cities.indexOf(data.getStringExtra("city_id"));
            if(citySpinner.getSelectedItemPosition()==pos) load(Cities.ALL[pos]);
            else citySpinner.setSelection(pos);
        }
    }
    @Override protected void onSaveInstanceState(Bundle out) {
        out.putString("city_id",selected().id);super.onSaveInstanceState(out);
    }
    @Override protected void onDestroy() {
        destroyed=true; generation++; worker.shutdownNow();
        animation.cancelAnimation(); voice.close(); db.close(); super.onDestroy();
    }
}

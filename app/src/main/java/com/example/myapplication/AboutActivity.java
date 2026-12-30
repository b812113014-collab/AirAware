package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

public class AboutActivity extends Activity {
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);setContentView(R.layout.activity_about);
        findViewById(R.id.back).setOnClickListener(v -> finish());
        findViewById(R.id.source).setOnClickListener(v -> {
            try { startActivity(new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://open-meteo.com/en/docs/air-quality-api"))); }
            catch(Exception e){android.widget.Toast.makeText(this,"裝置沒有瀏覽器",
                android.widget.Toast.LENGTH_SHORT).show();}
        });
    }
}

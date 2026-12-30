package com.example.myapplication;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import java.util.Locale;

public class SpeechHelper {
    private TextToSpeech tts;
    private boolean ready=false, closed=false;
    public SpeechHelper(Context ctx) {
        tts=new TextToSpeech(ctx.getApplicationContext(),status -> {
            if(closed || tts==null || status!=TextToSpeech.SUCCESS) return;
            int result=tts.setLanguage(Locale.TAIWAN);
            ready=result>=TextToSpeech.LANG_AVAILABLE;
        });
    }
    public boolean speak(AirReading r) {
        if(!ready || closed) return false;
        String words=Cities.byId(r.cityId).name+"，美國空氣品質指標 "+r.aqi
            +"，"+Aqi.label(r.aqi)+"，細懸浮微粒 "+
            Aqi.number(r.pm25)+" 微克每立方公尺。";
        return tts.speak(words,TextToSpeech.QUEUE_FLUSH,null,"air") == TextToSpeech.SUCCESS;
    }
    public void close() {
        closed=true; ready=false;
        if(tts!=null) { tts.stop(); tts.shutdown(); tts=null; }
    }
}

package com.example.myapplication;

import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import java.util.ArrayList;

public class AirDb extends SQLiteOpenHelper {
    public AirDb(Context ctx) { super(ctx, "airaware.db", null, 1); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE favorite(city_id TEXT PRIMARY KEY)");
        db.execSQL("CREATE TABLE history(id INTEGER PRIMARY KEY AUTOINCREMENT,"
            +"city_id TEXT NOT NULL, model_time TEXT NOT NULL, aqi INTEGER NOT NULL,"
            +"raw TEXT NOT NULL, UNIQUE(city_id,model_time))");
    }
    @Override public void onUpgrade(SQLiteDatabase db,int oldV,int newV) {
        // Version 1 has no migration.
    }

    public boolean favorite(String id) {
        try(Cursor c=getReadableDatabase().rawQuery(
            "SELECT 1 FROM favorite WHERE city_id=?",new String[]{id})) {
            return c.moveToFirst();
        }
    }
    public void addFavorite(String id) {
        ContentValues v=new ContentValues(); v.put("city_id",id);
        getWritableDatabase().insertWithOnConflict("favorite",null,v,
            SQLiteDatabase.CONFLICT_IGNORE);
    }
    public void removeFavorite(String id) {
        getWritableDatabase().delete("favorite","city_id=?",new String[]{id});
    }
    public ArrayList<City> favorites() {
        ArrayList<City> out=new ArrayList<>();
        try(Cursor c=getReadableDatabase().rawQuery(
                "SELECT city_id FROM favorite ORDER BY city_id",null)) {
            while(c.moveToNext()) out.add(Cities.byId(c.getString(0)));
        }
        return out;
    }
    public void save(AirReading reading,String raw) {
        ContentValues v=new ContentValues();
        v.put("city_id",reading.cityId); v.put("model_time",reading.time);
        v.put("aqi",reading.aqi); v.put("raw",raw);
        getWritableDatabase().insertWithOnConflict("history",null,v,
            SQLiteDatabase.CONFLICT_REPLACE);
    }
    public String latest(String id) {
        try(Cursor c=getReadableDatabase().rawQuery(
                "SELECT raw FROM history WHERE city_id=? ORDER BY model_time DESC LIMIT 1",
                new String[]{id})) {
            return c.moveToFirst()?c.getString(0):null;
        }
    }
    public ArrayList<HistoryEntry> history() {
        ArrayList<HistoryEntry> out=new ArrayList<>();
        try(Cursor c=getReadableDatabase().rawQuery(
                "SELECT id,city_id,model_time,aqi,raw FROM history ORDER BY id DESC",null)) {
            while(c.moveToNext()) out.add(new HistoryEntry(c.getLong(0),c.getString(1),
                    c.getString(2),c.getInt(3),c.getString(4)));
        }
        return out;
    }
    public void clearHistory() { getWritableDatabase().delete("history",null,null); }
}

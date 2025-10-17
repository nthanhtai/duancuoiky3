package com.example.duancuoiky3;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class FavoritesStore extends SQLiteOpenHelper {
    private static final String DB="fav.db";
    public FavoritesStore(Context c){ super(c, DB, null, 1); }
    @Override public void onCreate(SQLiteDatabase db){
        db.execSQL("CREATE TABLE fav(id INTEGER PRIMARY KEY AUTOINCREMENT, note TEXT, ts INTEGER)");
    }
    @Override public void onUpgrade(SQLiteDatabase db,int o,int n){
        db.execSQL("DROP TABLE IF EXISTS fav"); onCreate(db);
    }
    public void addAuto(String note){
        ContentValues cv=new ContentValues(); cv.put("note",note); cv.put("ts",System.currentTimeMillis());
        getWritableDatabase().insert("fav",null,cv);
    }
    public List<String> listAll(){
        ArrayList<String> out = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT id,note,ts FROM fav ORDER BY ts DESC",null);
        while (c.moveToNext()){
            long id=c.getLong(0); String n=c.getString(1); long ts=c.getLong(2);
            out.add("#"+id+" • "+android.text.format.DateFormat.format("dd/MM HH:mm", ts)+" • "+n);
        }
        c.close(); return out;
    }
}

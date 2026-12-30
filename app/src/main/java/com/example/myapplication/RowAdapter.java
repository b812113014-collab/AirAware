package com.example.myapplication;

import android.content.Context;
import android.view.*;
import android.widget.*;
import java.util.ArrayList;

public class RowAdapter extends BaseAdapter {
    public static class Row {
        public final String title,detail,badge;
        public Row(String title,String detail,String badge) {
            this.title=title; this.detail=detail; this.badge=badge;
        }
    }
    private final Context ctx;
    private final ArrayList<Row> rows;
    public RowAdapter(Context ctx,ArrayList<Row> rows) { this.ctx=ctx; this.rows=rows; }
    @Override public int getCount(){return rows.size();}
    @Override public Row getItem(int i){return rows.get(i);}
    @Override public long getItemId(int i){return i;}
    @Override public View getView(int i,View v,ViewGroup parent) {
        if(v==null) v=LayoutInflater.from(ctx).inflate(R.layout.item_row,parent,false);
        Row row=getItem(i);
        ((TextView)v.findViewById(R.id.row_title)).setText(row.title);
        ((TextView)v.findViewById(R.id.row_detail)).setText(row.detail);
        ((TextView)v.findViewById(R.id.row_badge)).setText(row.badge);
        return v;
    }
}

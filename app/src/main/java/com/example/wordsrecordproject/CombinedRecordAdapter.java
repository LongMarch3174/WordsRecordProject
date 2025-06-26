package com.example.wordsrecordproject;

import android.annotation.SuppressLint;
import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CursorAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

public class CombinedRecordAdapter extends CursorAdapter {

    public CombinedRecordAdapter(Context context, Cursor c, int flags) {
        super(context, c, flags);
    }

    @Override
    public View newView(Context context, Cursor cursor, ViewGroup parent) {
        // Inflate the note_item.xml 布局
        LayoutInflater inflater = LayoutInflater.from(context);
        return inflater.inflate(R.layout.note_item, parent, false);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void bindView(View view, Context context, Cursor cursor) {
        // 公共头部：显示日期和记录类型
        TextView tvHeader = view.findViewById(R.id.RecordTypeTime);
        // 酒店记录容器
        LinearLayout hotelDetails = view.findViewById(R.id.hotelDetails);
        TextView tvRecordFloor = view.findViewById(R.id.RecordFloor);
        TextView tvRecordTable = view.findViewById(R.id.RecordTable);
        TextView tvRecordPeople = view.findViewById(R.id.RecordPeople);
        TextView tvRecordRemark = view.findViewById(R.id.RecordRemark);
        // 厂记录容器
        LinearLayout otherDetails = view.findViewById(R.id.otherDetails);
        TextView tvRecordFactory = view.findViewById(R.id.RecordFactory);
        TextView tvRecordDuration = view.findViewById(R.id.RecordDuration);
        TextView tvRecordRemarkOther = view.findViewById(R.id.RecordRemarkOther);

        // 从 cursor 中读取数据
        @SuppressLint("Range") String date = cursor.getString(cursor.getColumnIndex("date"));
        @SuppressLint("Range") String recordType = cursor.getString(cursor.getColumnIndex("record_type"));
        @SuppressLint("Range") String field1 = cursor.getString(cursor.getColumnIndex("field1"));
        @SuppressLint("Range") String field2 = cursor.getString(cursor.getColumnIndex("field2"));
        @SuppressLint("Range") String field3 = cursor.getString(cursor.getColumnIndex("field3"));
        @SuppressLint("Range") String remark = cursor.getString(cursor.getColumnIndex("remark"));

        // 头部显示：日期和记录类型
        tvHeader.setText(date + " " + recordType);

        // 根据记录类型显示不同的详情容器
        if ("酒店".equals(recordType)) {
            hotelDetails.setVisibility(View.VISIBLE);
            otherDetails.setVisibility(View.GONE);
            // 酒店记录：field1=楼厅，field2=桌数，field3=人数
            tvRecordFloor.setText(field1);
            tvRecordTable.setText(field2);
            tvRecordPeople.setText(field3);
            tvRecordRemark.setText(remark);
        } else if ("厂".equals(recordType)) {
            hotelDetails.setVisibility(View.GONE);
            otherDetails.setVisibility(View.VISIBLE);
            // 厂记录：field1=厂名，field2=工作时长
            tvRecordFactory.setText(field1);
            tvRecordDuration.setText(field2);
            tvRecordRemarkOther.setText(remark);
        }
    }
}

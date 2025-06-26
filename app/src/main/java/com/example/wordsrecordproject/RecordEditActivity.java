package com.example.wordsrecordproject;

import android.content.ContentValues;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.Toast;
import android.database.Cursor;
import android.view.Menu;


import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class RecordEditActivity extends AppCompatActivity {
    private DBService dbService;
    private EditText FloorEdit = null;
    private EditText RemarkEdit = null;
    private String noteId = null;
    private EditText TableEdit = null;
    private EditText PeopleEdit = null;
    private CalendarView DateCalendarView = null;
    private String formattedDate = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.note_editor);

        dbService = new DBService(this);

        FloorEdit = (EditText) RecordEditActivity.this
                .findViewById(R.id.floor_hall);
        RemarkEdit = (EditText) RecordEditActivity.this
                .findViewById(R.id.remark);
        TableEdit = (EditText) RecordEditActivity.this.
                findViewById(R.id.table_count);
        PeopleEdit = (EditText) RecordEditActivity.this.
                findViewById(R.id.number_of_people);
        DateCalendarView =  (CalendarView) RecordEditActivity.this.
                findViewById(R.id.calendarView);

        initNoteEditValue();

        // 获取当前日期（默认日期）
        long currentDateMillis = DateCalendarView.getDate();
        Date currentDate = new Date(currentDateMillis);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        formattedDate = dateFormat.format(currentDate);

        // 获取选择日期
        DateCalendarView.setOnDateChangeListener(
                new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(CalendarView view, int year, int month, int dayOfMonth) {
                // 在这里处理用户选择的日期
                Calendar selectedDate = Calendar.getInstance();
                selectedDate.set(year, month, dayOfMonth);
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                formattedDate = dateFormat.format(selectedDate.getTime());
            }
        });

        //取消按钮监听
        this.findViewById(R.id.cancel).setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View arg0) {
                        RecordEditActivity.this.finish();
                    }
                });

        this.findViewById(R.id.save).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {

                final String floor = FloorEdit.getText().toString();
                final String remark = RemarkEdit.getText().toString();
                final String table = TableEdit.getText().toString();
                final String people = PeopleEdit.getText().toString();

                int TableInt;
                int PeopleInt;

                // 判断是否为空，不为空才能保存
                if ("".equals(formattedDate) || "".equals(floor) || "".equals(table) || "".equals(people)) {
                    Toast.makeText(RecordEditActivity.this, "楼厅, 桌数, 人数不能为空! !",
                            Toast.LENGTH_LONG).show();
                    return;
                }

                // 判断是否为数字
                try {
                    TableInt = Integer.parseInt(table);
                    PeopleInt = Integer.parseInt(people);
                } catch (NumberFormatException e) {
                    Toast.makeText(RecordEditActivity.this, "桌数, 人数只能为数字! !",
                            Toast.LENGTH_LONG).show();
                    return;
                }

                //提示保存
                new AlertDialog.Builder(RecordEditActivity.this)
                        .setTitle("提示框")
                        .setMessage("确定保存工作记录吗 ? ?")
                        .setPositiveButton("确定",
                                new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface arg0,
                                                        int arg1) {
                                        //如果noteId不为空那么就是更新操作，为空就是添加操作
                                        if (null == noteId || "".equals(noteId))
                                            dbService.addRecord(formattedDate, floor, TableInt, PeopleInt, remark);
                                        else
                                            dbService.updateRecordById(Integer.valueOf(noteId), formattedDate, floor, TableInt, PeopleInt, remark);
                                        //结束当前activity
                                        RecordEditActivity.this.finish();
                                        Toast.makeText(RecordEditActivity.this, "保存成功！！",
                                                Toast.LENGTH_LONG).show();
                                    }
                                }).setNegativeButton("取消", null).show();

            }
        });
    }

    /**
     * 初始化编辑页面的值（如果进入该页面时存在一个id的话），比如标题，内容。
     */
    private void initNoteEditValue() {
        // 从Intent中获取id的值
        long id = this.getIntent().getLongExtra("id", -1L);
        // 如果有传入id那么id！=-1
        if (id != -1L) {
            // 使用noteId保存id
            noteId = String.valueOf(id);
            // 查询该id的笔记
            try (Cursor cursor = dbService.queryRecordById((int) id)) {
                if (cursor.moveToFirst()) {
                    // 将内容提取出来
                    FloorEdit.setText(cursor.getString(2));
                    TableEdit.setText(cursor.getString(3));
                    PeopleEdit.setText(cursor.getString(4));
                    RemarkEdit.setText(cursor.getString(5));

                    SimpleDateFormat tsdf = new SimpleDateFormat("yyyy-MM-dd");
                    Date date = tsdf.parse(cursor.getString(1));
                    DateCalendarView.setDate(date.getTime());
                }
            }catch (Exception e){
                System.out.println(e);
            }
        }
    }

    /*@Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }*/
}

package com.example.wordsrecordproject;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class RecordOtherEditActivity extends AppCompatActivity {
    private DBService dbService;
    private CalendarView calendarView;
    private EditText factoryNameEdit;
    private EditText durationEdit;
    private EditText remarkEdit;
    private String formattedDate = null;
    private String noteId = null; // 用于标识是否是修改操作

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.note_editor_other);

        dbService = new DBService(this);
        calendarView = findViewById(R.id.calendarView_other);
        factoryNameEdit = findViewById(R.id.factory_name);
        durationEdit = findViewById(R.id.duration);
        remarkEdit = findViewById(R.id.remark_other);

        // 默认日期设置
        long currentDateMillis = calendarView.getDate();
        Date currentDate = new Date(currentDateMillis);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        formattedDate = dateFormat.format(currentDate);

        // 监听日期变化
        calendarView.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(CalendarView view, int year, int month, int dayOfMonth) {
                Calendar selectedDate = Calendar.getInstance();
                selectedDate.set(year, month, dayOfMonth);
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                formattedDate = dateFormat.format(selectedDate.getTime());
            }
        });

        // 初始化编辑页面的值（如果有传入 id，则为修改操作）
        initNoteEditValue();

        // 取消按钮
        findViewById(R.id.cancel_other).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // 保存按钮逻辑
        findViewById(R.id.save_other).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String factoryName = factoryNameEdit.getText().toString();
                final String duration = durationEdit.getText().toString();
                final String remark = remarkEdit.getText().toString();

                if ("".equals(formattedDate) || "".equals(factoryName) || "".equals(duration)) {
                    Toast.makeText(RecordOtherEditActivity.this, "日期、厂名和工作时长不能为空！", Toast.LENGTH_LONG).show();
                    return;
                }

                new AlertDialog.Builder(RecordOtherEditActivity.this)
                        .setTitle("提示框")
                        .setMessage("确定保存工作记录吗？")
                        .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                if (noteId == null || "".equals(noteId))
                                    dbService.addOtherRecord(formattedDate, duration, factoryName, remark);
                                else
                                    dbService.updateOtherRecordById(Integer.valueOf(noteId), formattedDate, duration, factoryName, remark);
                                Toast.makeText(RecordOtherEditActivity.this, "保存成功！！", Toast.LENGTH_LONG).show();
                                finish();
                            }
                        })
                        .setNegativeButton("取消", null)
                        .show();
            }
        });
    }

    /**
     * 初始化编辑页面的值（如果进入该页面时存在一个 id，则说明为修改操作）
     */
    @SuppressLint("Range")
    private void initNoteEditValue() {
        // 从 Intent 中获取 id
        long id = getIntent().getLongExtra("id", -1L);
        if (id != -1L) {
            noteId = String.valueOf(id);
            // 查询该 id 的记录，假设 dbService.queryOtherById(id) 返回 Cursor
            try (Cursor cursor = dbService.queryOtherById((int) id)) {
                if (cursor != null && cursor.moveToFirst()) {
                    // 设置日期：解析存储的日期字符串并更新 CalendarView
                    @SuppressLint("Range") String dateStr = cursor.getString(cursor.getColumnIndex("date"));
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    Date date = sdf.parse(dateStr);
                    calendarView.setDate(date.getTime());
                    formattedDate = dateStr;

                    // 设置厂名、工作时长和备注
                    factoryNameEdit.setText(cursor.getString(cursor.getColumnIndex("factory_name")));
                    durationEdit.setText(cursor.getString(cursor.getColumnIndex("duration")));
                    remarkEdit.setText(cursor.getString(cursor.getColumnIndex("remark")));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}

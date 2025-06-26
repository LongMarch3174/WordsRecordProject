package com.example.wordsrecordproject;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {
    private DBService dbService;
    private CombinedRecordAdapter adapter;
    private Cursor listItemCursor;
    private String currentRecordType = "厂"; // 默认选择“厂”

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbService = new DBService(this);

        // 初始化下拉菜单 Spinner
        Spinner recordTypeSpinner = findViewById(R.id.recordTypeSpinner);
        String[] recordTypes = {"酒店", "厂"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, recordTypes);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        recordTypeSpinner.setAdapter(spinnerAdapter);
        // 默认选择“厂”
        recordTypeSpinner.setSelection(1);
        currentRecordType = "厂";
        recordTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentRecordType = (String) parent.getItemAtPosition(position);
                updateList();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        // 添加按钮点击事件，根据当前选择的记录类型直接进入对应编辑界面
        findViewById(R.id.addNote).setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                if ("酒店".equals(currentRecordType)) {
                    Intent intent = new Intent(MainActivity.this, RecordEditActivity.class);
                    startActivity(intent);
                } else if ("厂".equals(currentRecordType)) {
                    Intent intent = new Intent(MainActivity.this, RecordOtherEditActivity.class);
                    startActivity(intent);
                }
            }
        });

        // 初始化数据并设置自定义适配器 CombinedRecordAdapter
        listItemCursor = dbService.queryCombinedByType(currentRecordType);
        adapter = new CombinedRecordAdapter(this, listItemCursor, 0);
        ListView listView = findViewById(R.id.listNote);
        listView.setAdapter(adapter);

        // 点击列表项进入修改操作
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener(){
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Cursor cursor = (Cursor) adapter.getItem(position);
                @SuppressLint("Range") String recordType = cursor.getString(cursor.getColumnIndex("record_type"));
                Intent intent = new Intent();
                if ("酒店".equals(recordType)) {
                    intent.setClass(MainActivity.this, RecordEditActivity.class);
                } else if ("厂".equals(recordType)) {
                    intent.setClass(MainActivity.this, RecordOtherEditActivity.class);
                }
                intent.putExtra("id", id);
                startActivity(intent);
            }
        });

        // 长按删除操作，根据记录类型调用不同的删除方法
        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener(){
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, final long id) {
                Cursor cursor = (Cursor) adapter.getItem(position);
                @SuppressLint("Range") final String recordType = cursor.getString(cursor.getColumnIndex("record_type"));
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("提示框")
                        .setMessage("确认删除该工作记录吗？")
                        .setPositiveButton("确定", new DialogInterface.OnClickListener(){
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                if ("酒店".equals(recordType)) {
                                    dbService.deleteRecordById((int) id);
                                } else if ("厂".equals(recordType)) {
                                    dbService.deleteOtherRecordById((int) id);
                                }
                                Toast.makeText(MainActivity.this, "删除成功！！", Toast.LENGTH_LONG).show();
                                updateList();
                            }
                        })
                        .setNegativeButton("取消", null)
                        .show();
                return true;
            }
        });
    }

    // 根据当前记录类型重新查询数据并更新列表
    private void updateList() {
        if (listItemCursor != null && !listItemCursor.isClosed()) {
            listItemCursor.close();
        }
        listItemCursor = dbService.queryCombinedByType(currentRecordType);
        adapter.changeCursor(listItemCursor);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateList();
    }
}

package com.example.pz17_chernenkoyaroslav_pr24106;

import androidx.appcompat.app.AppCompatActivity;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    final String LOG_TAG = "myLogs";

    EditText etName;
    EditText etEmail;
    EditText etID;
    Button btnAdd;
    Button btnRead;
    Button btnClear;
    Button btnUpdate;
    Button btnDelete;

    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // находим элементы
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etID = findViewById(R.id.etID);

        btnAdd = findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(this);

        btnRead = findViewById(R.id.btnRead);
        btnRead.setOnClickListener(this);

        btnClear = findViewById(R.id.btnClear);
        btnClear.setOnClickListener(this);

        btnUpdate = findViewById(R.id.btnUpdate);
        btnUpdate.setOnClickListener(this);

        btnDelete = findViewById(R.id.btnDelete);
        btnDelete.setOnClickListener(this);

        // создаем объект для создания и управления версиями БД
        dbHelper = new DBHelper(this);
    }

    @Override
    public void onClick(View v) {
        // создаем объект для данных
        ContentValues cv = new ContentValues();

        // получаем данные из полей ввода
        String name = etName.getText().toString();
        String email = etEmail.getText().toString();
        String id = etID.getText().toString();

        // подключаемся к БД
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // определяем нажатую кнопку
        if (v.getId() == R.id.btnAdd) {
            Log.d(LOG_TAG, "--- Добавление записи ---");

            // подготовим данные для вставки
            cv.put("name", name);
            cv.put("email", email);

            // вставляем запись и получаем ее ID
            long rowID = db.insert("mytable", null, cv);
            Log.d(LOG_TAG, "row inserted, ID = " + rowID);
            Toast.makeText(this, "Запись добавлена, ID = " + rowID, Toast.LENGTH_SHORT).show();

        } else if (v.getId() == R.id.btnRead) {
            Log.d(LOG_TAG, "--- Чтение всех записей ---");

            // делаем запрос всех данных из таблицы mytable, получаем Cursor
            Cursor c = db.query("mytable", null, null, null, null, null, null);

            // ставим позицию курсора на первую строку выборки
            if (c.moveToFirst()) {

                // определяем номера столбцов по имени в выборке
                int idColIndex = c.getColumnIndex("id");
                int nameColIndex = c.getColumnIndex("name");
                int emailColIndex = c.getColumnIndex("email");

                do {
                    // получаем значения по номерам столбцов и пишем все в лог
                    Log.d(LOG_TAG,
                            "ID = " + c.getInt(idColIndex) +
                                    ", name = " + c.getString(nameColIndex) +
                                    ", email = " + c.getString(emailColIndex));
                } while (c.moveToNext());
            } else {
                Log.d(LOG_TAG, "0 rows");
                Toast.makeText(this, "В базе нет записей", Toast.LENGTH_SHORT).show();
            }
            c.close();

        } else if (v.getId() == R.id.btnClear) {
            Log.d(LOG_TAG, "--- Очистка таблицы ---");

            // удаляем все записи
            int clearCount = db.delete("mytable", null, null);
            Log.d(LOG_TAG, "deleted rows count = " + clearCount);
            Toast.makeText(this, "Удалено записей: " + clearCount, Toast.LENGTH_SHORT).show();

        } else if (v.getId() == R.id.btnUpdate) {
            if (id.isEmpty()) {
                Toast.makeText(this, "Введите ID", Toast.LENGTH_SHORT).show();
            } else {
                Log.d(LOG_TAG, "--- Обновление записи ---");

                // подготовим значения для обновления
                cv.put("name", name);
                cv.put("email", email);

                // обновляем по id
                int updCount = db.update("mytable", cv, "id = ?",
                        new String[] { id });
                Log.d(LOG_TAG, "updated rows count = " + updCount);
                Toast.makeText(this, "Обновлено записей: " + updCount, Toast.LENGTH_SHORT).show();
            }

        } else if (v.getId() == R.id.btnDelete) {
            if (id.isEmpty()) {
                Toast.makeText(this, "Введите ID", Toast.LENGTH_SHORT).show();
            } else {
                Log.d(LOG_TAG, "--- Удаление записи ---");

                // удаляем по id
                int delCount = db.delete("mytable", "id = " + id, null);
                Log.d(LOG_TAG, "deleted rows count = " + delCount);
                Toast.makeText(this, "Удалено записей: " + delCount, Toast.LENGTH_SHORT).show();
            }
        }

        // закрываем подключение к БД
        dbHelper.close();
    }

    // Внутренний класс для работы с БД
    class DBHelper extends SQLiteOpenHelper {

        public DBHelper(Context context) {
            // конструктор суперкласса
            super(context, "myDB", null, 1);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            Log.d(LOG_TAG, "--- onCreate database ---");
            // создаем таблицу с полями
            db.execSQL("create table mytable ("
                    + "id integer primary key autoincrement,"
                    + "name text,"
                    + "email text" + ");");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            // пока не используем
        }
    }
}
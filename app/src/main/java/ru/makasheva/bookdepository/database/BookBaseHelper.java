package ru.makasheva.bookdepository.database;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import ru.makasheva.bookdepository.database.BookDbSchema.BookTable;

// DAY 13: SQLiteOpenHelper для создания и управления базой данных
public class BookBaseHelper extends SQLiteOpenHelper {

    private static final int VERSION = 1;
    private static final String DATABASE_NAME = "bookBase.db";

    public BookBaseHelper(Context context) {
        super(context, DATABASE_NAME, null, VERSION);
    }

    // DAY 13: Создание таблицы при первом запуске
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("create table " + BookTable.NAME + "(" +
                "_id integer primary key autoincrement, " +
                BookTable.Cols.UUID + ", " +
                BookTable.Cols.TITLE + ", " +
                BookTable.Cols.DATE + ", " +
                BookTable.Cols.READED +
                ")"
        );
    }

    // DAY 13: Обновление схемы БД (при изменении VERSION)
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // При изменении схемы БД увеличиваем VERSION и здесь удаляем старую таблицу
        // db.execSQL("drop table if exists " + BookTable.NAME);
        // onCreate(db);
    }
}



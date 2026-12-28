package com.example.lab15

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase

data class Record(val id: Int, var name: String)

class Db(context: Context) {
    private val db: SQLiteDatabase =
        context.openOrCreateDatabase("DBName", Context.MODE_PRIVATE, null)

    init {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS MyTable5 " +
                    "(_id INTEGER PRIMARY KEY AUTOINCREMENT, Name VARCHAR);"
        )
    }

    fun getAll(): MutableList<Record> {
        val list = mutableListOf<Record>()
        val cursor = db.rawQuery("SELECT _id, Name FROM MyTable5", null)
        while (cursor.moveToNext()) {
            list.add(Record(cursor.getInt(0), cursor.getString(1)))
        }
        cursor.close()
        return list
    }

    fun insert(name: String): Record {
        val values = ContentValues()
        values.put("Name", name)
        val id = db.insert("MyTable5", null, values)   // _id назначается автоматически
        return Record(id.toInt(), name)
    }

    fun update(id: Int, name: String) {
        val values = ContentValues()
        values.put("Name", name)
        db.update("MyTable5", values, "_id=?", arrayOf(id.toString()))
    }

    fun delete(id: Int) {
        db.delete("MyTable5", "_id=?", arrayOf(id.toString()))
    }

    fun close() {
        db.close()
    }
}
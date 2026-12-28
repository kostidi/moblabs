package com.example.lab15

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {
    private lateinit var edit1: EditText
    private lateinit var db: Db
    private lateinit var adapter: MyCursorAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // ---------- SharedPreferences: восстанавливаем сохранённый текст ----------
        edit1 = findViewById(R.id.editTextText)
        val save = getSharedPreferences("SAVE", 0)
        edit1.setText(save.getString("text", ""))

        // ---------- SQLite: список всех записей ----------
        db = Db(this)
        adapter = MyCursorAdapter(db, db.getAll())
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // ---------- INSERT по кнопке Add ----------
        findViewById<Button>(R.id.addButton).setOnClickListener {
            val text = edit1.text.toString()
            if (text.isBlank()) {
                Toast.makeText(this, "Введите текст", Toast.LENGTH_SHORT).show()
            } else {
                adapter.addRecord(db.insert(text))
                Toast.makeText(this, "a row added to the table", Toast.LENGTH_LONG).show()
            }
        }
    }

    // текст из поля сохраняется, когда приложение закрывают или сворачивают
    override fun onStop() {
        super.onStop()
        val editor = getSharedPreferences("SAVE", 0).edit()
        editor.putString("text", edit1.text.toString())
        editor.apply()
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }

    // ---------- меню: «Настройки» и «О программе» ----------
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.settings) {
            startActivity(Intent(this@MainActivity, SettingsActivity::class.java))
        }
        if (item.itemId == R.id.about) {
            val dialog = AlertDialog.Builder(this)
            try {
                dialog.setMessage(
                    title.toString() + " версия " +
                            packageManager.getPackageInfo(packageName, 0).versionName +
                            "\r\n\nПрограмма с примером работы с настройками и БД" +
                            "\r\n\nАвтор - Камышанов К.А., гр. БОМ41ПИА"
                )
            } catch (e: PackageManager.NameNotFoundException) {
                e.printStackTrace()
            }
            dialog.setTitle("О программе")
            dialog.setNeutralButton("OK") { dialogInterface, _ ->
                dialogInterface.dismiss()
            }
            dialog.setIcon(R.mipmap.ic_launcher_round)
            dialog.create().show()
        }
        return super.onOptionsItemSelected(item)
    }
}
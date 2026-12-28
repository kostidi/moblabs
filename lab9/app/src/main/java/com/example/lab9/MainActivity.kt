package com.example.lab9

import android.graphics.Color
import android.os.Bundle
import android.view.ContextMenu
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity


class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val textView = findViewById<TextView>(R.id.text1)
        registerForContextMenu(textView)
        registerForContextMenu(findViewById<TextView>(R.id.author))
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.show_text -> {
                val textView = findViewById<TextView>(R.id.text1)
                item.isChecked = !item.isChecked
                textView.visibility = if (item.isChecked) View.INVISIBLE else View.VISIBLE
            }
            R.id.about -> Toast.makeText(this, R.string.fio, Toast.LENGTH_LONG).show()
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onCreateContextMenu(
        menu: ContextMenu, v: View, menuInfo: ContextMenu.ContextMenuInfo?
    ) {
        super.onCreateContextMenu(menu, v, menuInfo)
        if (v.id == R.id.author) {
            menuInflater.inflate(R.menu.contextmenu_author, menu)
        } else {
            menuInflater.inflate(R.menu.contextmenu, menu)
        }
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        val textView = findViewById<TextView>(R.id.text1)
        val author = findViewById<TextView>(R.id.author)
        when (item.itemId) {
            R.id.color_red -> textView.setTextColor(Color.RED)
            R.id.color_black -> textView.setTextColor(Color.BLACK)
            R.id.color_red_author -> author.setTextColor(Color.RED)
            R.id.color_black_author -> author.setTextColor(Color.BLACK)
        }
        return super.onContextItemSelected(item)
    }
}
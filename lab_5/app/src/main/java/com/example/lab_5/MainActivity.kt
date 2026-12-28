package com.example.lab_5

import android.app.ListActivity
import android.os.Bundle

class MainActivity : ListActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        listAdapter = MyAdapter(
            this,
            android.R.layout.simple_list_item_1,
            R.id.textView,
            resources.getStringArray(R.array.images)
        )
    }
}
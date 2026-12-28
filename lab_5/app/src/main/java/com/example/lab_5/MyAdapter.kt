package com.example.lab_5

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView

class MyAdapter(
    context: Context,
    resource: Int,
    textViewResourceId: Int,
    private val items: Array<String>
) : ArrayAdapter<String>(context, resource, textViewResourceId, items) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val inflater = LayoutInflater.from(context)
        val row = inflater.inflate(R.layout.list_item, parent, false)
        val image = row.findViewById<ImageView>(R.id.imageView)
        val text = row.findViewById<TextView>(R.id.textView)
        text.text = items[position]

        when (items[position]) {
            "Image 1" -> image.setImageResource(R.drawable.image1)
            "Image 2" -> image.setImageResource(R.drawable.image2)
            "Image 3" -> image.setImageResource(R.drawable.image3)
            "Image 4" -> image.setImageResource(R.drawable.image4)
        }
        return row
    }
}
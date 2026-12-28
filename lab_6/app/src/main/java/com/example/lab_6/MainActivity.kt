package com.example.lab_6

import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val button = findViewById<Button>(R.id.button)
        button.setOnClickListener {
            val animation = AnimationUtils.loadAnimation(this, R.anim.tween_anim)
            button.startAnimation(animation)
        }

        val spinText = findViewById<TextView>(R.id.spinText)
        spinText.setOnClickListener {
            val animation = AnimationUtils.loadAnimation(this, R.anim.rotate_anim)
            spinText.startAnimation(animation)
        }
    }
}
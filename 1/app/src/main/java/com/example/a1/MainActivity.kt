package com.example.a1

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var etFirst: EditText
    private lateinit var etSecond: EditText
    private lateinit var tvResult: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etFirst = findViewById(R.id.etFirst)
        etSecond = findViewById(R.id.etSecond)
        tvResult = findViewById(R.id.tvResult)

        val btnPlus = findViewById<Button>(R.id.btnPlus)
        val btnMinus = findViewById<Button>(R.id.btnMinus)

        btnPlus.setOnClickListener { calculate('+') }
        btnMinus.setOnClickListener { calculate('-') }
    }

    fun onMultiplyClick(view: View) {
        calculate('*')
    }

    fun onDivideClick(view: View) {
        calculate('/')
    }

    private fun calculate(operator: Char) {
        val text1 = etFirst.text.toString()
        val text2 = etSecond.text.toString()

        if (text1.isEmpty() || text2.isEmpty()) {
            tvResult.text = "Ошибка: введите оба числа"
            return
        }

        val num1 = text1.toDoubleOrNull()
        val num2 = text2.toDoubleOrNull()

        if (num1 == null || num2 == null) {
            tvResult.text = "Ошибка: некорректный ввод"
            return
        }

        val result: Double = when (operator) {
            '*' -> num1 * num2
            '/' -> {
                if (num2 == 0.0) {
                    tvResult.text = "Ошибка: деление на ноль"
                    return
                }
                num1 / num2
            }
            '+' -> num1 + num2
            '-' -> num1 - num2
            else -> 0.0
        }
        tvResult.text = if (result == result.toLong().toDouble())
            result.toLong().toString()
        else
            result.toString()
    }
}
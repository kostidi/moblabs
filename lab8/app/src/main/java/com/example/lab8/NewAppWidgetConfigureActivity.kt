package com.example.lab8

import android.app.Activity
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RemoteViews

class NewAppWidgetConfigureActivity : Activity() {
    private var widgetID = AppWidgetManager.INVALID_APPWIDGET_ID

    public override fun onCreate(icicle: Bundle?) {
        super.onCreate(icicle)
        setResult(RESULT_CANCELED)
        setContentView(R.layout.new_app_widget_configure)

        widgetID = intent.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (widgetID == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val editText = findViewById<EditText>(R.id.appwidget_text)
        val button = findViewById<Button>(R.id.add_button)

        button.setOnClickListener {
            // адрес из поля; если забыли http:// - добавляем сами
            var url = editText.text.toString().trim()
            if (!url.startsWith("http")) {
                url = "http://$url"
            }

            val widgetManager = AppWidgetManager.getInstance(this)
            val views = RemoteViews(packageName, R.layout.new_app_widget)

            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val pending = PendingIntent.getActivity(
                this, widgetID, intent, PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.appwidget_text, pending)
            views.setOnClickPendingIntent(R.id.widget_root, pending)
            // показываем на виджете, какой сайт он открывает
            views.setTextViewText(R.id.appwidget_text, url)
            widgetManager.updateAppWidget(widgetID, views)

            val resultValue = Intent()
            resultValue.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetID)
            setResult(RESULT_OK, resultValue)
            finish()
        }
    }
}
package com.widjet.app.widgets

import android.content.Context
import android.content.Intent
import com.widjet.app.MainActivity

fun openAppIntent(context: Context, widgetKey: String? = null): Intent =
    Intent(context, MainActivity::class.java).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        if (widgetKey != null) putExtra(MainActivity.EXTRA_OPEN_WIDGET, widgetKey)
    }

fun openCategoryIntent(context: Context, categoryKey: String? = null): Intent =
    Intent(context, MainActivity::class.java).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        if (categoryKey != null) putExtra(MainActivity.EXTRA_OPEN_CATEGORY, categoryKey)
    }

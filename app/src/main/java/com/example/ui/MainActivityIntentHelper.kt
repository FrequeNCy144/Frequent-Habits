package com.example.ui

import android.content.Intent
import com.example.FocusTimerService

object MainActivityIntentHelper {

    fun handleWidgetIntent(intent: Intent?, viewModel: HabitsViewModel) {
        if (intent?.action == "com.example.widget.ACTION_WIDGET_ADD_VALUE") {
            val habitId = intent.getIntExtra("com.example.widget.EXTRA_HABIT_ID", -1)
            if (habitId != -1) {
                viewModel.setPendingWidgetHabitId(habitId)
            }
        } else if (intent != null && intent.hasExtra(FocusTimerService.EXTRA_OPEN_HABIT_ID)) {
            val habitId = intent.getLongExtra(FocusTimerService.EXTRA_OPEN_HABIT_ID, -1L)
            if (habitId != -1L) {
                viewModel.setPendingWidgetHabitId(habitId.toInt())
            }
            intent.removeExtra(FocusTimerService.EXTRA_OPEN_HABIT_ID)
        }
    }

    fun handleReviewIntent(intent: Intent?, viewModel: HabitsViewModel) {
        if (intent != null && intent.hasExtra("OPEN_REVIEW_TYPE")) {
            val reviewType = intent.getStringExtra("OPEN_REVIEW_TYPE")
            val year = intent.getIntExtra("REVIEW_YEAR", -1)
            val month = intent.getIntExtra("REVIEW_MONTH", -1)
            if (reviewType == "MONTHLY" && year != -1 && month != -1) {
                viewModel.setDeepLinkReviewMonth(year to month)
            } else if (reviewType == "YEARLY" && year != -1) {
                viewModel.setDeepLinkReviewYear(year)
            }
            intent.removeExtra("OPEN_REVIEW_TYPE")
        }
    }
}

package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.frequent.habits.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Frequent Habits", appName)
  }

  @Test
  fun `launch MainActivity`() {
    val controller = org.robolectric.Robolectric.buildActivity(MainActivity::class.java)
    val activity = controller.setup().get()
    assertNotNull(activity)
  }

  @Test
  fun `launch MainActivity when onboarded`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    context.getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE)
      .edit()
      .putBoolean("has_onboarded", true)
      .commit()

    val controller = org.robolectric.Robolectric.buildActivity(MainActivity::class.java)
    val activity = controller.setup().get()
    assertNotNull(activity)
  }

  @Test
  fun `launch MainActivity with corrupted prefs does not crash`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    context.getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE)
      .edit()
      .putInt("theme_mode", 123)
      .putString("dark_mode_enabled", "corrupted")
      .putString("known_unlocked_achievement_ids", "corrupted")
      .putInt("has_onboarded", 1)
      .commit()
    context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
      .edit()
      .putString("e_ink_mode_enabled", "corrupted")
      .commit()

    val controller = org.robolectric.Robolectric.buildActivity(MainActivity::class.java)
    val activity = controller.setup().get()
    assertNotNull(activity)
  }
}

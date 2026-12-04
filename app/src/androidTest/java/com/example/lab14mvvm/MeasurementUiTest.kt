package com.example.lab14mvvm

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MeasurementUiTest {
    @get:Rule val scenario = ActivityScenarioRule(MainActivity::class.java)
    @Test fun enterValueClickAddShowsEntry() {
        onView(withId(R.id.measurement_input)).perform(replaceText("-72.5"), closeSoftKeyboard())
        onView(withId(R.id.measurement_add)).perform(click())
        // Небольшая синхронизация с асинхронным Room Flow; в продакшне лучше IdlingResource.
        Thread.sleep(1200)
        onView(withText("-72.5 дБм  •  удалить")).check(matches(isDisplayed()))
    }
}

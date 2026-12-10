package com.tuinstituto.fasteat;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.tuinstituto.fasteat.view.MainActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class MainActivityEspressoTest {

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void mainScreenComponents_areDisplayed() {
        onView(withId(R.id.rvMenu)).check(matches(isDisplayed()));
        onView(withId(R.id.tvTotalCarrito)).check(matches(isDisplayed()));
        onView(withId(R.id.btnConfirmarPedido)).check(matches(isDisplayed()));
    }
}
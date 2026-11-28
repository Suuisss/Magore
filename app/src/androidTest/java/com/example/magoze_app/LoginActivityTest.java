package com.example.magoze_app;

import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.assertion.ViewAssertions;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.magoze_app.ui.auth.Login;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

@RunWith(AndroidJUnit4.class)
public class LoginActivityTest {

    @Rule
    public ActivityScenarioRule<Login> activityRule =
            new ActivityScenarioRule<>(Login.class);

    @Test
    public void loginSuccess_shouldNavigateToHomeScreen() {
        //Nhập thông tin
        onView(withId(R.id.edt_email_login))
                .perform(typeText("test@gmail.com"), closeSoftKeyboard());

        onView(withId(R.id.edt_password_login))
                .perform(typeText("123456"), closeSoftKeyboard());

        // Nhấn nút Đăng nhập
        onView(withId(R.id.btn_continue_login)).perform(click());

        try {
            Thread.sleep(5000); // Chờ 5s
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Xác minh đã chuyển màn hình (Kiểm tra view của trang Home)
        onView(withId(R.id.top_carousel_recycler_view)).check(matches(isDisplayed()));
    }
}

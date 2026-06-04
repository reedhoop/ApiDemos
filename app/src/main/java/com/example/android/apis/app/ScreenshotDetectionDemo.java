/*
 * Copyright (C) 2024 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.android.apis.app;

import com.example.android.apis.EdgeToEdgeHelper;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Demonstrates the Android 14 (API 34) Screenshot Detection API.
 *
 * <p>This API allows apps to be notified when the user takes a screenshot
 * while the app's activity is visible. This is useful for apps that display
 * sensitive content and want to inform users or log the event.</p>
 *
 * <p>Note: The callback does NOT provide the screenshot image - it only
 * notifies that a screenshot was taken.</p>
 *
 * <p>Requires API 34+ and the DETECT_SCREEN_CAPTURE permission.</p>
 *
 * <p>Note: Uses reflection to access API 34+ methods that have different
 * signatures in compileSdk 35.</p>
 */
public class ScreenshotDetectionDemo extends Activity {

    private TextView mLogView;
    private ScrollView mScrollView;
    private SimpleDateFormat mTimeFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
    private Runnable mScreenshotRemoval;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scrollView = new ScrollView(this);
        mScrollView = scrollView;

        mLogView = new TextView(this);
        mLogView.setPadding(32, 32, 32, 32);
        mLogView.setTextSize(16);
        mLogView.setText("Screenshot Detection Demo (API 34+)\n\n"
                + "Take a screenshot while this activity is visible.\n"
                + "On Android 14+, the system will notify this app.\n\n"
                + "Note: This requires the DETECT_SCREEN_CAPTURE permission "
                + "which is granted automatically on API 34+.\n\n"
                + "--- Log ---\n");

        scrollView.addView(mLogView);
        setContentView(scrollView);
        EdgeToEdgeHelper.enable(this);

        logMsg("Activity created.");
    }

    @SuppressWarnings("PrivateApi")
    @Override
    protected void onStart() {
        super.onStart();
        registerScreenshotCallback();
    }

    @Override
    protected void onStop() {
        super.onStop();
        unregisterScreenshotCallback();
    }

    private void registerScreenshotCallback() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            try {
                // Window.addScreenshotCallback(Executor, Runnable) returns Runnable
                // The Runnable return value is used to remove the callback
                Method addCallback = android.view.Window.class.getMethod(
                        "addScreenshotCallback",
                        java.util.concurrent.Executor.class,
                        Runnable.class);
                mScreenshotRemoval = (Runnable) addCallback.invoke(
                        getWindow(),
                        getMainExecutor(),
                        (Runnable) () -> logMsg("Screenshot detected! User took a screenshot of this activity.")
                );
                logMsg("ScreenshotCallback registered (API 34+).");
            } catch (NoSuchMethodException e) {
                // Try the Consumer<ScreenCapture> variant (different API signature)
                try {
                    Class<?> screenCaptureClass = Class.forName("android.view.ScreenCapture");
                    Method addCallback = android.view.Window.class.getMethod(
                            "addScreenshotCallback",
                            java.util.concurrent.Executor.class,
                            Consumer.class);
                    Consumer<Object> consumer = capture -> logMsg("Screenshot detected! User took a screenshot.");
                    Object result = addCallback.invoke(getWindow(), getMainExecutor(), consumer);
                    if (result instanceof Runnable) {
                        mScreenshotRemoval = (Runnable) result;
                    }
                    logMsg("ScreenshotCallback registered (Consumer variant).");
                } catch (Exception e2) {
                    logMsg("ScreenshotCallback not available: " + e2.getMessage());
                }
            } catch (Exception e) {
                logMsg("ScreenshotCallback error: " + e.getMessage());
            }
        } else {
            logMsg("ScreenshotCallback not available (requires API 34+).");
        }
    }

    private void unregisterScreenshotCallback() {
        if (mScreenshotRemoval != null) {
            mScreenshotRemoval.run();
            mScreenshotRemoval = null;
            logMsg("ScreenshotCallback removed.");
        }
    }

    private void logMsg(String msg) {
        String timestamp = mTimeFormat.format(new Date());
        mLogView.append("[" + timestamp + "] " + msg + "\n");
        mScrollView.post(() -> mScrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }
}

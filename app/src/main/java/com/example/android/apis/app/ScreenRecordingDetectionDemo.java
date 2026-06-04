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
 * Demonstrates the Android 15 (API 35) Screen Recording Detection API.
 *
 * <p>This API allows apps to detect when the screen is being recorded
 * while the app's activity is visible. Apps can use this to protect
 * sensitive content by hiding it during screen recording.</p>
 *
 * <p>The callback receives a state value:
 * <ul>
 *   <li>SCREEN_RECORDING_STATE_VISIBLE (1) - being recorded</li>
 *   <li>0 (or other values) - not being recorded</li>
 * </ul>
 * </p>
 *
 * <p>Requires API 35+</p>
 *
 * <p>Note: Uses reflection to access API 35+ methods that may not be
 * available at compile time with compileSdk 35.</p>
 */
public class ScreenRecordingDetectionDemo extends Activity {

    private TextView mLogView;
    private ScrollView mScrollView;
    private SimpleDateFormat mTimeFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
    private Object mScreenRecordingCallback;

    private final Consumer<Integer> mRecordingStateConsumer = state -> {
        if (state == 1) { // SCREEN_RECORDING_STATE_VISIBLE
            logMsg("Screen recording DETECTED! Your content is being recorded.");
            mLogView.setBackgroundColor(0x40FF0000); // Semi-transparent red
        } else {
            logMsg("Screen recording stopped or not active.");
            mLogView.setBackgroundColor(0x00000000); // Transparent
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scrollView = new ScrollView(this);
        mScrollView = scrollView;

        mLogView = new TextView(this);
        mLogView.setPadding(32, 32, 32, 32);
        mLogView.setTextSize(16);
        mLogView.setText("Screen Recording Detection Demo (API 35+)\n\n"
                + "Start screen recording while this activity is visible.\n"
                + "On Android 15+, the system will notify this app.\n\n"
                + "The background will turn red when recording is detected.\n\n"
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
        if (Build.VERSION.SDK_INT >= 35) {
            try {
                // Window.addScreenRecordingCallback(Executor, Consumer<Integer>)
                Method addCallback = android.view.Window.class.getMethod(
                        "addScreenRecordingCallback", java.util.concurrent.Executor.class, Consumer.class);
                int initialState = (int) addCallback.invoke(getWindow(), getMainExecutor(), mRecordingStateConsumer);
                mScreenRecordingCallback = mRecordingStateConsumer;
                mRecordingStateConsumer.accept(initialState);
                logMsg("ScreenRecordingCallback registered (API 35+).");
            } catch (Exception e) {
                logMsg("Failed to register ScreenRecordingCallback: " + e.getMessage());
            }
        } else {
            logMsg("ScreenRecordingCallback not available (requires API 35+).");
        }
    }

    @SuppressWarnings("PrivateApi")
    @Override
    protected void onStop() {
        super.onStop();
        if (Build.VERSION.SDK_INT >= 35 && mScreenRecordingCallback != null) {
            try {
                Method removeCallback = android.view.Window.class.getMethod(
                        "removeScreenRecordingCallback", Consumer.class);
                removeCallback.invoke(getWindow(), mScreenRecordingCallback);
                mScreenRecordingCallback = null;
                logMsg("ScreenRecordingCallback unregistered.");
            } catch (Exception e) {
                logMsg("Failed to unregister ScreenRecordingCallback: " + e.getMessage());
            }
        }
    }

    private void logMsg(String msg) {
        String timestamp = mTimeFormat.format(new Date());
        mLogView.append("[" + timestamp + "] " + msg + "\n");
        mScrollView.post(() -> mScrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }
}

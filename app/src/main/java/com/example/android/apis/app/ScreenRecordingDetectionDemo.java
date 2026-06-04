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
import com.example.android.apis.R;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.RequiresApi;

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
 *   <li>{@link WindowManager#SCREEN_RECORDING_STATE_VISIBLE} - being recorded</li>
 *   <li>0 (or other values) - not being recorded</li>
 * </ul>
 * </p>
 *
 * <p>Requires API 35+</p>
 */
public class ScreenRecordingDetectionDemo extends Activity {

    private TextView mLogView;
    private ScrollView mScrollView;
    private SimpleDateFormat mTimeFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());

    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    private final Consumer<Integer> mScreenRecordingCallback = state -> {
        if (state == WindowManager.SCREEN_RECORDING_STATE_VISIBLE) {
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

    @Override
    protected void onStart() {
        super.onStart();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            int initialState = getWindow().addScreenRecordingCallback(
                    getMainExecutor(), mScreenRecordingCallback);
            mScreenRecordingCallback.accept(initialState);
            logMsg("ScreenRecordingCallback registered (API 35+).");
        } else {
            logMsg("ScreenRecordingCallback not available (requires API 35+).");
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            getWindow().removeScreenRecordingCallback(mScreenRecordingCallback);
            logMsg("ScreenRecordingCallback unregistered.");
        }
    }

    private void logMsg(String msg) {
        String timestamp = mTimeFormat.format(new Date());
        mLogView.append("[" + timestamp + "] " + msg + "\n");
        mScrollView.post(() -> mScrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }
}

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
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Demonstrates the Android 14+ Predictive Back Gesture API.
 *
 * <p>Starting from Android 14, apps can opt into predictive back animations
 * that show the user a preview of where the back gesture will take them.
 * The manifest attribute {@code android:enableOnBackInvokedCallback="true"}
 * enables this for the entire application.</p>
 *
 * <p>This demo shows how to use {@link OnBackPressedDispatcher} and
 * {@link OnBackPressedCallback} to handle back navigation with
 * predictive back support.</p>
 *
 * <p>Note: Our AndroidManifest.xml already has enableOnBackInvokedCallback=true
 * at the application level, so all activities benefit from predictive back.</p>
 *
 * <p>Key APIs:</p>
 * <ul>
 *   <li>AndroidManifest: android:enableOnBackInvokedCallback="true"</li>
 *   <li>Activity.getOnBackPressedDispatcher()</li>
 *   <li>OnBackPressedCallback with enabled state</li>
 *   <li>overrideActivityTransition() for custom transitions (API 34+)</li>
 * </ul>
 */
public class PredictiveBackDemo extends Activity {

    private TextView mLogView;
    private ScrollView mScrollView;
    private SimpleDateFormat mTimeFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
    private int mBackPressCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 32);

        TextView header = new TextView(this);
        header.setTextSize(20);
        header.setPadding(0, 0, 0, 24);
        header.setText("Predictive Back Gesture Demo\n(API 34+)");
        layout.addView(header);

        TextView info = new TextView(this);
        info.setTextSize(14);
        info.setPadding(0, 0, 0, 24);
        info.setText("This activity demonstrates predictive back gestures.\n\n"
                + "1. Swipe back from the edge to see the predictive animation\n"
                + "2. The first two back presses are intercepted by the callback\n"
                + "3. After 2 presses, the callback is disabled and normal back navigation occurs\n\n"
                + "The app manifest has enableOnBackInvokedCallback=true,\n"
                + "enabling predictive back for all activities.\n");
        layout.addView(info);

        mLogView = new TextView(this);
        mLogView.setTextSize(14);
        mLogView.setText("--- Log ---\n");
        layout.addView(mLogView);

        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(layout);
        mScrollView = scrollView;

        setContentView(scrollView);
        EdgeToEdgeHelper.enable(this);

        // Set up a back pressed callback that intercepts the first 2 back presses
        getOnBackPressedDispatcher().addCallback(this,
                new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackStarted() {
                logMsg("Back gesture STARTED (predictive animation begins)");
            }

            @Override
            public void handleOnBackProgressed() {
                logMsg("Back gesture PROGRESSED");
            }

            @Override
            public void handleOnBackCancelled() {
                logMsg("Back gesture CANCELLED (user released)");
            }

            @Override
            public void handleOnBackPressed() {
                mBackPressCount++;
                logMsg("Back PRESSED! Count: " + mBackPressCount + "/2");

                if (mBackPressCount >= 2) {
                    logMsg("Disabling callback - next back will exit the activity");
                    setEnabled(false);
                }
            }
        });

        logMsg("OnBackPressedCallback registered. Intercepts first 2 back presses.");
        logMsg("Try swiping from the left edge to see predictive back animation.");
    }

    private void logMsg(String msg) {
        String timestamp = mTimeFormat.format(new Date());
        mLogView.append("[" + timestamp + "] " + msg + "\n");
        mScrollView.post(() -> mScrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }
}

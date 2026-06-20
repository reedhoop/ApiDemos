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

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.widget.ScrollView;
import android.widget.TextView;

import com.example.android.apis.EdgeToEdgeHelper;
import com.example.android.apis.R;

import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Demonstrates the Android 15 (API 35) ApplicationStartInfo API
 * and the ProfilingManager API.
 *
 * <p>ApplicationStartInfo provides detailed information about how an app was started,
 * including:</p>
 * <ul>
 *   <li>Startup state (cold, warm, hot)</li>
 *   <li>Startup phases and timestamps</li>
 *   <li>The component that triggered the start</li>
 *   <li>Process startup time</li>
 * </ul>
 *
 * <p>ProfilingManager (also API 35) allows in-app performance profiling:
 * heap dumps, heap profiles, stack sampling.</p>
 *
 * <p>Requires API 35+</p>
 *
 * <p>Note: Uses reflection to access API 35+ classes that may not be
 * available at compile time with compileSdk 35.</p>
 */
public class ApplicationStartInfoDemo extends Activity {

    private TextView mLogView;
    private ScrollView mScrollView;
    private SimpleDateFormat mTimeFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scrollView = new ScrollView(this);
        mScrollView = scrollView;

        mLogView = new TextView(this);
        mLogView.setPadding(32, 32, 32, 32);
        mLogView.setTextSize(14);
        mLogView.setText(getString(R.string.app_application_start_info_demo_title));

        scrollView.addView(mLogView);
        setContentView(scrollView);
        EdgeToEdgeHelper.enable(this);

        displayStartInfo();
    }

    @SuppressWarnings("PrivateApi")
    private void displayStartInfo() {
        logMsg("=== ApplicationStartInfo API ===\n");

        if (Build.VERSION.SDK_INT >= 35) {
            try {
                // Use reflection: Activity.getApplicationStartInfo()
                Method getAppStartInfo = Activity.class.getMethod("getApplicationStartInfo");
                Object startInfo = getAppStartInfo.invoke(this);

                if (startInfo != null) {
                    Class<?> cls = startInfo.getClass();

                    // getStartState()
                    int startState = (int) cls.getMethod("getStartState").invoke(startInfo);
                    logMsg("Startup State: " + startupStateToString(startState));

                    // getStartTimeMillis()
                    long startTime = (long) cls.getMethod("getStartTimeMillis").invoke(startInfo);
                    logMsg("Start Time: " + new Date(startTime));

                    // getStartComponent()
                    int startComponent = (int) cls.getMethod("getStartComponent").invoke(startInfo);
                    logMsg("Startup Component: " + startComponentToString(startComponent));

                    // getStartPhases() / getStartPhaseTimestamps()
                    @SuppressWarnings("unchecked")
                    List<Integer> phases = (List<Integer>) cls.getMethod("getStartPhases").invoke(startInfo);
                    @SuppressWarnings("unchecked")
                    List<Long> timestamps = (List<Long>) cls.getMethod("getStartPhaseTimestamps").invoke(startInfo);
                    if (phases != null && timestamps != null) {
                        logMsg("\nStartup Phases:");
                        for (int i = 0; i < phases.size(); i++) {
                            logMsg("  Phase " + phases.get(i) + " at " + new Date(timestamps.get(i)));
                        }
                    }

                    // getUptimeMillis()
                    long uptime = (long) cls.getMethod("getUptimeMillis").invoke(startInfo);
                    logMsg("\nProcess Uptime: " + uptime + "ms");
                } else {
                    logMsg("ApplicationStartInfo is null for this launch.");
                }
            } catch (SecurityException e) {
                logMsg("SecurityException: " + e.getMessage());
            } catch (Exception e) {
                logMsg("Error: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        } else {
            logMsg("ApplicationStartInfo requires API 35+ (Android 15).");
            logMsg("Current API level: " + Build.VERSION.SDK_INT);
        }

        logMsg("\n=== ProfilingManager API ===\n");

        if (Build.VERSION.SDK_INT >= 35) {
            try {
                Class<?> profilingClass = Class.forName("android.app.ProfilingManager");
                Object pm = getSystemService(profilingClass);
                if (pm != null) {
                    logMsg("ProfilingManager available.");
                    logMsg("Supports requesting:");
                    logMsg("  - Heap dumps");
                    logMsg("  - Heap profiles");
                    logMsg("  - Stack sampling");
                } else {
                    logMsg("ProfilingManager is null on this device.");
                }
            } catch (Exception e) {
                logMsg("ProfilingManager error: " + e.getMessage());
            }
        } else {
            logMsg("ProfilingManager requires API 35+ (Android 15).");
        }
    }

    private String startupStateToString(int state) {
        switch (state) {
            case 1: return "COLD (process created from scratch)";
            case 2: return "WARM (process existed, Activity created)";
            case 3: return "HOT (Activity brought to foreground)";
            default: return "UNKNOWN (" + state + ")";
        }
    }

    private String startComponentToString(int component) {
        switch (component) {
            case 1: return "ACTIVITY";
            case 2: return "SERVICE";
            case 3: return "BROADCAST_RECEIVER";
            case 4: return "CONTENT_PROVIDER";
            default: return "UNKNOWN (" + component + ")";
        }
    }

    private void logMsg(String msg) {
        String timestamp = mTimeFormat.format(new Date());
        mLogView.append("[" + timestamp + "] " + msg + "\n");
        mScrollView.post(() -> mScrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }
}

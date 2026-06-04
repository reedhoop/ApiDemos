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
import android.app.ApplicationStartInfo;
import android.app.ProfilingManager;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.example.android.apis.EdgeToEdgeHelper;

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
 *   <li>The component that triggered the start (Activity, Service, BroadcastReceiver, etc.)</li>
 *   <li>Process startup time</li>
 * </ul>
 *
 * <p>This is extremely useful for understanding and optimizing app startup performance.</p>
 *
 * <p>ProfilingManager (also API 35) allows in-app performance profiling:</p>
 * <ul>
 *   <li>Heap dumps</li>
 *   <li>Heap profiles</li>
 *   <li>Stack sampling</li>
 *   <li>System-triggered profiling (API 36+)</li>
 * </ul>
 *
 * <p>Requires API 35+</p>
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
        mLogView.setText("Application Start Info Demo (API 35+)\n\n");

        scrollView.addView(mLogView);
        setContentView(scrollView);
        EdgeToEdgeHelper.enable(this);

        displayStartInfo();
    }

    private void displayStartInfo() {
        logMsg("=== ApplicationStartInfo API ===\n");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            try {
                ApplicationStartInfo startInfo = getApplicationStartInfo();

                if (startInfo != null) {
                    logMsg("Startup State: " + startupStateToString(startInfo.getStartState()));
                    logMsg("Start Time: " + new Date(startInfo.getStartTimeMillis()));
                    logMsg("Startup Component: "
                            + startComponentToString(startInfo.getStartComponent()));

                    // List all startup phases
                    List<Integer> phases = startInfo.getStartPhases();
                    List<Long> timestamps = startInfo.getStartPhaseTimestamps();
                    if (phases != null && timestamps != null) {
                        logMsg("\nStartup Phases:");
                        for (int i = 0; i < phases.size(); i++) {
                            logMsg("  Phase " + phases.get(i)
                                    + " at " + new Date(timestamps.get(i)));
                        }
                    }

                    logMsg("\nProcess Uptime: " + startInfo.getUptimeMillis() + "ms");
                } else {
                    logMsg("ApplicationStartInfo is null for this launch.");
                    logMsg("This can happen if the system hasn't collected start info yet.");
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

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            try {
                ProfilingManager pm = getSystemService(ProfilingManager.class);
                if (pm != null) {
                    logMsg("ProfilingManager available.");
                    logMsg("Supports requesting:");
                    logMsg("  - Heap dumps");
                    logMsg("  - Heap profiles");
                    logMsg("  - Stack sampling");
                    logMsg("\nAPI 36+ additions:");
                    logMsg("  - System-triggered profiling (cold start, ANR)");
                } else {
                    logMsg("ProfilingManager is null on this device.");
                }
            } catch (Exception e) {
                logMsg("ProfilingManager error: " + e.getMessage());
            }
        } else {
            logMsg("ProfilingManager requires API 35+ (Android 15).");
        }

        logMsg("\n=== StorageStats Improvements ===\n");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            logMsg("Android 15 adds StorageStats.getAppBytesByDataType()");
            logMsg("Breaks down storage usage by:");
            logMsg("  - APK file chunks");
            logMsg("  - AOT / compiled code");
            logMsg("  - DEX metadata");
            logMsg("  - Libraries");
            logMsg("  - Reference profiles");
        }
    }

    private String startupStateToString(int state) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            switch (state) {
                case ApplicationStartInfo.STARTUP_STATE_COLD:
                    return "COLD (process created from scratch)";
                case ApplicationStartInfo.STARTUP_STATE_WARM:
                    return "WARM (process existed, Activity created)";
                case ApplicationStartInfo.STARTUP_STATE_HOT:
                    return "HOT (Activity brought to foreground)";
                default:
                    return "UNKNOWN (" + state + ")";
            }
        }
        return "N/A (API < 35)";
    }

    private String startComponentToString(int component) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            switch (component) {
                case ApplicationStartInfo.START_COMPONENT_ACTIVITY:
                    return "ACTIVITY";
                case ApplicationStartInfo.START_COMPONENT_SERVICE:
                    return "SERVICE";
                case ApplicationStartInfo.START_COMPONENT_BROADCAST_RECEIVER:
                    return "BROADCAST_RECEIVER";
                case ApplicationStartInfo.START_COMPONENT_CONTENT_PROVIDER:
                    return "CONTENT_PROVIDER";
                default:
                    return "UNKNOWN (" + component + ")";
            }
        }
        return "N/A (API < 35)";
    }

    private void logMsg(String msg) {
        String timestamp = mTimeFormat.format(new Date());
        mLogView.append("[" + timestamp + "] " + msg + "\n");
        mScrollView.post(() -> mScrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }
}

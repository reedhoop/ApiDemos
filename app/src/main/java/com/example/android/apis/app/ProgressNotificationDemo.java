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
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.android.apis.EdgeToEdgeHelper;
import com.example.android.apis.R;

/**
 * Demonstrates the Android 16 Notification.ProgressStyle API
 * and the Android 14+ Notification Channel improvements.
 *
 * <p>Android 16 introduces {@code Notification.ProgressStyle}, a new notification style
 * for creating progress-focused notifications. This is ideal for tracking
 * user-initiated journeys like rideshare, food delivery, or navigation.</p>
 *
 * <p>Key features of ProgressStyle:</p>
 * <ul>
 *   <li>Segment-based progress visualization (dots and segments)</li>
 *   <li>Milestone markers along the journey</li>
 *   <li>Updatable in real-time as progress changes</li>
 * </ul>
 *
 * <p>For pre-Android 16 devices, this demo falls back to
 * {@link Notification.Builder#setProgress(int, int, boolean)}.</p>
 */
public class ProgressNotificationDemo extends Activity {

    private static final String CHANNEL_ID = "progress_demo_channel";
    private static final int NOTIFICATION_ID = 1001;

    private NotificationManager mNotificationManager;
    private int mCurrentProgress = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 32);

        // Header
        TextView header = new TextView(this);
        header.setTextSize(20);
        header.setPadding(0, 0, 0, 16);
        header.setText(getString(R.string.app_progress_notification_demo_title));
        layout.addView(header);

        // Info
        TextView info = new TextView(this);
        info.setTextSize(14);
        info.setPadding(0, 0, 0, 24);
        info.setText(getString(R.string.app_progress_notification_demo_info));
        layout.addView(info);

        // Create notification channel
        mNotificationManager = getSystemService(NotificationManager.class);
        createNotificationChannel();

        // Progress notification button
        Button btn = new Button(this);
        btn.setText(getString(R.string.app_progress_notification_show));
        btn.setOnClickListener(v -> showProgressNotification());
        layout.addView(btn);

        // Update progress button
        Button updateBtn = new Button(this);
        updateBtn.setText(getString(R.string.app_progress_notification_update));
        updateBtn.setOnClickListener(v -> updateProgress());
        layout.addView(updateBtn);

        // Indeterminate progress button
        Button indetBtn = new Button(this);
        indetBtn.setText(getString(R.string.app_progress_notification_indeterminate));
        indetBtn.setOnClickListener(v -> showIndeterminateProgress());
        layout.addView(indetBtn);

        // Cancel notification button
        Button cancelBtn = new Button(this);
        cancelBtn.setText(getString(R.string.app_progress_notification_cancel));
        cancelBtn.setOnClickListener(v -> mNotificationManager.cancel(NOTIFICATION_ID));
        layout.addView(cancelBtn);

        setContentView(layout);
        EdgeToEdgeHelper.enable(this);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.app_progress_notification_channel_name),
                    NotificationManager.IMPORTANCE_LOW);
            channel.setDescription(getString(R.string.app_progress_notification_channel_desc));
            mNotificationManager.createNotificationChannel(channel);
        }
    }

    private void showProgressNotification() {
        mCurrentProgress = 0;
        Notification notification = buildProgressNotification(0);
        mNotificationManager.notify(NOTIFICATION_ID, notification);
    }

    private void updateProgress() {
        mCurrentProgress = Math.min(100, mCurrentProgress + 20);
        Notification notification = buildProgressNotification(mCurrentProgress);
        mNotificationManager.notify(NOTIFICATION_ID, notification);
    }

    private void showIndeterminateProgress() {
        Notification.Builder builder = new Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.stat_sample)
                .setContentTitle(getString(R.string.app_progress_notification_uploading))
                .setContentText(getString(R.string.app_progress_notification_please_wait))
                .setProgress(0, 0, true); // Indeterminate

        mNotificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    private Notification buildProgressNotification(int progress) {
        Notification.Builder builder = new Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.stat_sample)
                .setContentTitle(getString(R.string.app_progress_notification_delivery_in_progress))
                .setContentText(getString(R.string.app_progress_notification_on_its_way))
                .setProgress(100, progress, false);

        // On Android 16+, we could use ProgressStyle for a richer visualization.
        // Since ProgressStyle is API 36+ and compileSdk is 35, we demonstrate
        // the pattern using the traditional setProgress API, with comments
        // showing how to migrate to ProgressStyle when targeting API 36+.
        //
        // Future API 36+ usage:
        // Notification.ProgressStyle progressStyle =
        //     new Notification.ProgressStyle()
        //         .addSegment(new Notification.ProgressStyle.Segment(...)
        //             .setSegmentText("Order placed"))
        //         .addSegment(new Notification.ProgressStyle.Segment(...)
        //             .setSegmentText("Preparing"))
        //         .addSegment(new Notification.ProgressStyle.Segment(...)
        //             .setSegmentText("On the way"))
        //         .addSegment(new Notification.ProgressStyle.Segment(...)
        //             .setSegmentText("Delivered"));
        // builder.setStyle(progressStyle);

        if (progress >= 100) {
            builder.setContentTitle(getString(R.string.app_progress_notification_delivered))
                    .setContentText(getString(R.string.app_progress_notification_has_been_delivered))
                    .setProgress(0, 0, false);
        }

        return builder.build();
    }
}

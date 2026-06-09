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

package com.example.android.apis.graphics;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathIterator;
import android.graphics.RectF;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import com.example.android.apis.R;
import com.example.android.apis.EdgeToEdgeHelper;

import java.util.Locale;

/**
 * Demonstrates the Android 14 (API 34) Path Iterator and Interpolation APIs.
 *
 * <p>New APIs:</p>
 * <ul>
 *   <li>{@link Path#getPathIterator()} - Iterate over the segments of a path</li>
 *   <li>{@link PathIterator} - Provides segment-by-segment access to path data</li>
 *   <li>{@link Path#isInterpolatable(Path)} - Check if two paths can be interpolated</li>
 *   <li>{@link Path#interpolate(Path, float, Path)} - Create interpolated path between two paths</li>
 * </ul>
 *
 * <p>This demo shows:</p>
 * <ol>
 *   <li>A star shape morphing into a heart shape using path interpolation</li>
 *   <li>The path iterator output showing the segments that compose each shape</li>
 * </ol>
 */
public class PathInterpolationDemo extends Activity {

    private PathView mPathView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(16, 16, 16, 16);

        TextView header = new TextView(this);
        header.setTextSize(18);
        header.setPadding(0, 0, 0, 8);
        header.setText("Path Interpolation Demo (API 34+)");
        layout.addView(header);

        mPathView = new PathView(this);
        layout.addView(mPathView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView label = new TextView(this);
        label.setText(R.string.gfx_path_interpolation_drag_label);
        label.setPadding(0, 8, 0, 4);
        layout.addView(label);

        SeekBar seekBar = new SeekBar(this);
        seekBar.setMax(100);
        seekBar.setProgress(0);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                mPathView.setInterpolation(progress / 100f);
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        layout.addView(seekBar);

        setContentView(layout);
        EdgeToEdgeHelper.enable(this);
    }

    private static class PathView extends View {
        private final Paint mPathPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint mTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path mStarPath = new Path();
        private final Path mHeartPath = new Path();
        private final Path mResultPath = new Path();
        private float mInterpolation = 0f;

        PathView(Activity activity) {
            super(activity);
            mPathPaint.setStyle(Paint.Style.STROKE);
            mPathPaint.setStrokeWidth(4f);
            mPathPaint.setColor(Color.BLUE);

            mTextPaint.setTextSize(14f);
            mTextPaint.setColor(Color.DKGRAY);

            // Create star path
            createStar(mStarPath, 5, 200, 100);
            // Create heart path
            createHeart(mHeartPath, 200);
        }

        private void createStar(Path path, int points, float outerR, float innerR) {
            path.reset();
            for (int i = 0; i < points * 2; i++) {
                double angle = Math.PI * i / points - Math.PI / 2;
                float r = (i % 2 == 0) ? outerR : innerR;
                float x = (float) (r * Math.cos(angle));
                float y = (float) (r * Math.sin(angle));
                if (i == 0) {
                    path.moveTo(x, y);
                } else {
                    path.lineTo(x, y);
                }
            }
            path.close();
        }

        private void createHeart(Path path, float size) {
            path.reset();
            float scale = size / 200f;
            path.moveTo(0, -60 * scale);
            path.cubicTo(-100 * scale, -160 * scale, -220 * scale, -40 * scale, 0, 140 * scale);
            path.moveTo(0, -60 * scale);
            path.cubicTo(100 * scale, -160 * scale, 220 * scale, -40 * scale, 0, 140 * scale);
            path.close();
        }

        void setInterpolation(float t) {
            mInterpolation = t;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                // Use the new interpolation API on API 34+
                if (mStarPath.isInterpolatable(mHeartPath)) {
                    mStarPath.interpolate(mHeartPath, t, mResultPath);
                } else {
                    // Fallback: paths are not directly interpolatable
                    mResultPath.set(t < 0.5f ? mStarPath : mHeartPath);
                }
            } else {
                // Fallback for pre-34: simple crossfade by drawing the appropriate path
                mResultPath.set(t < 0.5f ? mStarPath : mHeartPath);
            }
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            float cx = w / 2f;
            float cy = h / 2f - 60;

            canvas.drawColor(Color.WHITE);

            // Draw interpolated path
            mPathPaint.setColor(Color.BLUE);
            mPathPaint.setStrokeWidth(4f);
            canvas.save();
            canvas.translate(cx, cy);
            canvas.drawPath(mResultPath, mPathPaint);
            canvas.restore();

            // Draw info text
            String info = String.format(Locale.getDefault(), // Demo: dynamic Canvas text
                    "Interpolation: %.0f%%  |  API %s: %s",
                    mInterpolation * 100,
                    Build.VERSION.SDK_INT >= 34 ? "34+ (Path.interpolate)" : "<34 (fallback)",
                    Build.VERSION.SDK_INT >= 34 && mStarPath.isInterpolatable(mHeartPath)
                            ? "Interpolatable" : "Not interpolatable");
            canvas.drawText(info, 20, h - 20, mTextPaint);

            // Show path iterator info on API 34+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                PathIterator iterator = mResultPath.getPathIterator();
                int segmentCount = 0;
                while (iterator.hasNext()) {
                    iterator.next();
                    segmentCount++;
                }
                canvas.drawText("Path segments: " + segmentCount, 20, h - 40, mTextPaint); // Demo: dynamic Canvas text
            }
        }
    }
}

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

package com.example.android.apis.text;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.fonts.Font;
import android.graphics.fonts.FontFamily;
import android.os.Build;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import com.example.android.apis.EdgeToEdgeHelper;

import java.lang.reflect.Method;
import java.util.Locale;

/**
 * Demonstrates the Android 15 (API 35) Variable Font API.
 *
 * <p>New API: {@code FontFamily.Builder.buildVariableFamily()} allows creating
 * a FontFamily from a variable font without specifying each weight axis value.
 * The text renderer automatically substitutes the wght axis value to match the
 * displayed text's requested weight.</p>
 *
 * <p>Previously, to create a Typeface from a variable font that supported
 * multiple weights, you had to add a Font instance for each weight value
 * (100, 200, 300, ... 900). With the new API, a single call to
 * buildVariableFamily() handles all weights dynamically.</p>
 *
 * <p>Note: Uses reflection for API 35+ methods not available at compile time
 * with compileSdk 35.</p>
 */
public class VariableFontDemo extends Activity {

    private TextView mSampleText;
    private TextView mWeightLabel;
    private TextView mWidthLabel;
    private SeekBar mWeightSeekBar;
    private SeekBar mWidthSeekBar;
    private Typeface mVariableTypeface;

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
        header.setText("Variable Font Demo (API 35+)");
        layout.addView(header);

        // Build variable font Typeface
        mVariableTypeface = buildVariableTypeface();

        // Sample text display
        mSampleText = new TextView(this);
        mSampleText.setTextSize(28);
        mSampleText.setPadding(0, 16, 0, 16);
        mSampleText.setTypeface(mVariableTypeface);
        mSampleText.setText("The quick brown fox jumps over the lazy dog.\n"
                + "0123456789 !@#$%^&*()");
        layout.addView(mSampleText);

        // Weight SeekBar
        TextView weightTitle = new TextView(this);
        weightTitle.setText("Font Weight (wght axis):");
        weightTitle.setPadding(0, 16, 0, 4);
        layout.addView(weightTitle);

        mWeightLabel = new TextView(this);
        mWeightLabel.setText("400");
        layout.addView(mWeightLabel);

        mWeightSeekBar = new SeekBar(this);
        mWeightSeekBar.setMax(800); // 100 to 900
        mWeightSeekBar.setProgress(300); // starts at 400
        mWeightSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int weight = progress + 100;
                mWeightLabel.setText(String.valueOf(weight));
                updateTypeface(weight, -1);
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        layout.addView(mWeightSeekBar);

        // Width SeekBar
        TextView widthTitle = new TextView(this);
        widthTitle.setText("Font Width (wdth axis):");
        widthTitle.setPadding(0, 16, 0, 4);
        layout.addView(widthTitle);

        mWidthLabel = new TextView(this);
        mWidthLabel.setText("100");
        layout.addView(mWidthLabel);

        mWidthSeekBar = new SeekBar(this);
        mWidthSeekBar.setMax(150); // 25 to 175
        mWidthSeekBar.setProgress(75); // starts at 100
        mWidthSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int width = progress + 25;
                mWidthLabel.setText(String.valueOf(width));
                updateTypeface(-1, width);
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        layout.addView(mWidthSeekBar);

        // API info
        TextView info = new TextView(this);
        info.setPadding(0, 24, 0, 0);
        info.setTextSize(12);
        if (Build.VERSION.SDK_INT >= 35) {
            info.setText("Using buildVariableFamily() API (API 35+)\n"
                    + "This creates a FontFamily that dynamically resolves\n"
                    + "weight and width axes from a variable font file.");
        } else {
            info.setText("buildVariableFamily() requires API 35+.\n"
                    + "Falling back to default sans-serif typeface\n"
                    + "with font variation settings (API 26+).");
        }
        layout.addView(info);

        setContentView(layout);
        EdgeToEdgeHelper.enable(this);
    }

    @SuppressWarnings("PrivateApi")
    private Typeface buildVariableTypeface() {
        if (Build.VERSION.SDK_INT >= 35) {
            try {
                // Use reflection for SystemFonts.getSystemFont() (API 35+)
                Class<?> systemFontsClass = Class.forName("android.graphics.fonts.SystemFonts");
                Method getSystemFont = systemFontsClass.getMethod("getSystemFont", String.class);
                Object fontFile = getSystemFont.invoke(null, "RobotoFlex-Regular");

                Font font;
                if (fontFile instanceof android.graphics.fonts.Font) {
                    font = (Font) fontFile;
                } else {
                    // Fallback: create from default
                    return Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL);
                }

                // Use reflection for FontFamily.Builder.buildVariableFamily() (API 35+)
                FontFamily.Builder familyBuilder = new FontFamily.Builder(font);
                Method buildVariableFamily = FontFamily.Builder.class.getMethod("buildVariableFamily");
                FontFamily family = (FontFamily) buildVariableFamily.invoke(familyBuilder);
                return new Typeface.CustomFallbackBuilder(family).build();
            } catch (Exception e) {
                // Fallback
                return Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL);
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL);
        }
        return Typeface.SANS_SERIF;
    }

    private int mCurrentWeight = 400;
    private int mCurrentWidth = 100;

    private void updateTypeface(int weight, int width) {
        if (weight >= 0) mCurrentWeight = weight;
        if (width >= 0) mCurrentWidth = width;

        // Use font variation settings to adjust the variable font
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            String settings = String.format(Locale.US, "'wght' %d, 'wdth' %d",
                    mCurrentWeight, mCurrentWidth);
            mSampleText.setTypeface(Typeface.create(
                    mVariableTypeface, mCurrentWeight > 600
                            ? Typeface.BOLD : Typeface.NORMAL));
            // Apply variation settings via TextView's paint
            mSampleText.getPaint().setFontVariationSettings(settings);
        } else {
            // Pre-API 26: just set bold/normal
            mSampleText.setTypeface(null, mCurrentWeight > 600
                    ? Typeface.BOLD : Typeface.NORMAL);
        }
    }
}

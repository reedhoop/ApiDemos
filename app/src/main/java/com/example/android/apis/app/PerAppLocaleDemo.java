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
import android.app.LocaleConfig;
import android.app.LocaleManager;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.LocaleList;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.example.android.apis.EdgeToEdgeHelper;

import java.text.NumberFormat;
import java.util.Currency;
import java.util.Date;
import java.util.Locale;

/**
 * Demonstrates the Android 13+ / Android 14 Per-App Language API.
 *
 * <p>Android 13 introduced the Per-App Language API allowing users to set
 * the language for individual apps independently of the system language.</p>
 *
 * <p>Android 14 added:</p>
 * <ul>
 *   <li>{@link LocaleManager#setOverrideLocaleConfig(LocaleConfig)} - Dynamic locale config</li>
 *   <li>{@link LocaleManager#getOverrideLocaleConfig()} - Get current override config</li>
 *   <li>AGP auto-generation of localeConfig from project resources</li>
 * </ul>
 *
 * <p>This demo shows how to:</p>
 * <ol>
 *   <li>Get the current app locale</li>
 *   <li>Set the app locale programmatically</li>
 *   <li>Reset to system default</li>
 *   <li>Display locale-sensitive formatting</li>
 * </ol>
 */
public class PerAppLocaleDemo extends Activity {

    private TextView mStatusText;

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
        header.setText("Per-App Locale Demo (API 33+)");
        layout.addView(header);

        // Status
        mStatusText = new TextView(this);
        mStatusText.setTextSize(14);
        mStatusText.setPadding(0, 0, 0, 24);
        layout.addView(mStatusText);

        // Language buttons
        String[][] locales = {
                {"English (US)", "en-US"},
                {"中文 (简体)", "zh-CN"},
                {"日本語", "ja-JP"},
                {"한국어", "ko-KR"},
                {"Français", "fr-FR"},
                {"Deutsch", "de-DE"},
                {"Español", "es-ES"},
        };

        for (String[] localeData : locales) {
            Button btn = new Button(this);
            btn.setText(localeData[0]);
            String localeTag = localeData[1];
            btn.setOnClickListener(v -> setAppLocale(localeTag));
            layout.addView(btn);
        }

        // Reset button
        Button resetBtn = new Button(this);
        resetBtn.setText("Reset to System Default");
        resetBtn.setOnClickListener(v -> setAppLocale(null));
        layout.addView(resetBtn);

        // Info about Android 14 API
        TextView apiInfo = new TextView(this);
        apiInfo.setPadding(0, 24, 0, 0);
        apiInfo.setTextSize(12);
        apiInfo.setText("Android 14 additions:\n"
                + "• LocaleManager.setOverrideLocaleConfig() - dynamic config\n"
                + "• LocaleManager.getOverrideLocaleConfig() - get override\n"
                + "• AGP auto-generates localeConfig from resources\n\n"
                + "Note: Requires locales-config.xml in res/xml/ and\n"
                + "android:localeConfig in AndroidManifest.xml");
        layout.addView(apiInfo);

        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(layout);
        setContentView(scrollView);
        EdgeToEdgeHelper.enable(this);

        updateStatus();
    }

    private void setAppLocale(String localeTag) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            LocaleManager localeManager = getSystemService(LocaleManager.class);
            if (localeManager != null) {
                if (localeTag != null) {
                    LocaleList localeList = new LocaleList(Locale.forLanguageTag(localeTag));
                    localeManager.setApplicationLocales(localeList);
                } else {
                    // Reset to system default
                    localeManager.setApplicationLocales(LocaleList.getEmptyLocaleList());
                }
            }
        } else {
            // Pre-33: use AppCompatDelegate
            // AppCompatDelegate.setApplicationLocales(localeList)
            mStatusText.setText("Per-app locale requires API 33+.\n"
                    + "Use AppCompatDelegate for backward compatibility.");
        }
        updateStatus();
    }

    private void updateStatus() {
        Locale currentLocale = getResources().getConfiguration().getLocales().get(0);
        StringBuilder sb = new StringBuilder();
        sb.append("Current App Locale:\n");
        sb.append("  Language: ").append(currentLocale.getDisplayName()).append("\n");
        sb.append("  Tag: ").append(currentLocale.toLanguageTag()).append("\n");
        sb.append("  Script: ").append(currentLocale.getScript()).append("\n\n");

        // Show locale-sensitive formatting examples
        NumberFormat nf = NumberFormat.getNumberInstance(currentLocale);
        sb.append("Number (1234567.89): ").append(nf.format(1234567.89)).append("\n");

        NumberFormat cf = NumberFormat.getCurrencyInstance(currentLocale);
        try {
            cf.setCurrency(Currency.getInstance(currentLocale));
        } catch (Exception e) {
            cf.setCurrency(Currency.getInstance("USD"));
        }
        sb.append("Currency (1234.56): ").append(cf.format(1234.56)).append("\n");

        sb.append("Date: ").append(currentLocale.getDisplayName()).append("\n");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            LocaleManager localeManager = getSystemService(LocaleManager.class);
            if (localeManager != null) {
                LocaleList appLocales = localeManager.getApplicationLocales();
                sb.append("\nApp Locales (LocaleManager): ");
                sb.append(appLocales.isEmpty() ? "System default" : appLocales.toLanguageTags());
            }
        }

        mStatusText.setText(sb.toString());
    }
}

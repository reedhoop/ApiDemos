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
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.android.apis.EdgeToEdgeHelper;
import com.example.android.apis.R;

/**
 * Demonstrates the Android 14 Credential Manager API.
 *
 * <p>Credential Manager provides a unified API for authentication, supporting:</p>
 * <ul>
 *   <li>Username/password credentials</li>
 *   <li>Passkeys (FIDO2/WebAuthn)</li>
 *   <li>Federated sign-in (e.g., "Sign in with Google")</li>
 * </ul>
 *
 * <p>Key classes (platform API 34+):</p>
 * <ul>
 *   <li>android.credentials.CredentialManager - The main entry point</li>
 *   <li>android.credentials.GetCredentialRequest - Request credentials</li>
 *   <li>android.credentials.CreateCredentialRequest - Register new credentials</li>
 * </ul>
 *
 * <p>Note: This demo shows the platform API usage. In production, use
 * the Jetpack androidx.credentials library for backward compat to API 21.</p>
 *
 * <p>Requires API 34+</p>
 */
public class CredentialManagerDemo extends Activity {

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
        header.setText(getString(R.string.app_credential_manager_demo_title));
        layout.addView(header);

        // Info text
        TextView info = new TextView(this);
        info.setTextSize(14);
        info.setPadding(0, 0, 0, 24);
        info.setText(getString(R.string.app_credential_manager_demo_info));
        layout.addView(info);

        // Status
        mStatusText = new TextView(this);
        mStatusText.setTextSize(14);
        mStatusText.setPadding(0, 0, 0, 24);
        layout.addView(mStatusText);

        // Get Credential button
        Button getCredentialBtn = new Button(this);
        getCredentialBtn.setText(getString(R.string.app_credential_manager_get_credential));
        getCredentialBtn.setOnClickListener(v -> getCredential());
        layout.addView(getCredentialBtn);

        // Create Passkey button
        Button createPasskeyBtn = new Button(this);
        createPasskeyBtn.setText(getString(R.string.app_credential_manager_create_passkey));
        createPasskeyBtn.setOnClickListener(v -> createPasskey());
        layout.addView(createPasskeyBtn);

        // Create Password button
        Button createPasswordBtn = new Button(this);
        createPasswordBtn.setText(getString(R.string.app_credential_manager_save_password));
        createPasswordBtn.setOnClickListener(v -> createPassword());
        layout.addView(createPasswordBtn);

        // Code sample
        TextView codeSample = new TextView(this);
        codeSample.setTextSize(12);
        codeSample.setPadding(0, 24, 0, 0);
        codeSample.setText("--- Platform API Usage (API 34+) ---\n\n" // Demo: code sample text
                + "// Get CredentialManager instance\n"
                + "CredentialManager cm = CredentialManager.create(context);\n\n"
                + "// Create a GetCredentialRequest\n"
                + "GetCredentialRequest request = new GetCredentialRequest.Builder()\n"
                + "    .addCredentialOption(\n"
                + "        new GetPasswordOption(),\n"
                + "        new GetPublicKeyCredentialOption(challenge, rpId, ...)\n"
                + "    )\n"
                + "    .build();\n\n"
                + "// Launch the request\n"
                + "cm.getCredential(activity, request, ...);\n\n"
                + "--- Jetpack API (recommended, compat to API 21) ---\n\n"
                + "CredentialManager cm = CredentialManager.create(context);\n"
                + "GetCredentialRequest request = new GetCredentialRequest.Builder()\n"
                + "    .addCredentialOption(new GetPasswordOption())\n"
                + "    .addCredentialOption(new GetPublicKeyCredentialOption(...))\n"
                + "    .build();\n"
                + "CredentialResponse result = cm.getCredential(request);\n");
        layout.addView(codeSample);

        setContentView(layout);
        EdgeToEdgeHelper.enable(this);

        updateStatus();
    }

    @SuppressWarnings("PrivateApi")
    private void updateStatus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            try {
                // Use reflection: CredentialManager.create(Context)
                Class<?> cmClass = Class.forName("android.credentials.CredentialManager");
                java.lang.reflect.Method createMethod = cmClass.getMethod("create", android.content.Context.class);
                Object cm = createMethod.invoke(null, this);
                if (cm != null) {
                    mStatusText.setText(getString(R.string.app_credential_manager_created_success));
                } else {
                    mStatusText.setText(getString(R.string.app_credential_manager_null));
                }
            } catch (Exception e) {
                mStatusText.setText(getString(R.string.app_credential_manager_error, e.getMessage()));
            }
        } else {
            mStatusText.setText(getString(R.string.app_credential_manager_requires_api34));
        }
    }

    private void getCredential() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            mStatusText.setText(getString(R.string.app_credential_manager_get_launched));
        }
    }

    private void createPasskey() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            mStatusText.setText(getString(R.string.app_credential_manager_passkey_launched));
        }
    }

    private void createPassword() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            mStatusText.setText(getString(R.string.app_credential_manager_password_launched));
        }
    }
}

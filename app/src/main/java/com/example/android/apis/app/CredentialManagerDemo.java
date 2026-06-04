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
        header.setText("Credential Manager Demo (API 34+)");
        layout.addView(header);

        // Info text
        TextView info = new TextView(this);
        info.setTextSize(14);
        info.setPadding(0, 0, 0, 24);
        info.setText("Credential Manager unifies sign-in flows:\n\n"
                + "\u2022 Passkeys (FIDO2/WebAuthn) - passwordless auth\n"
                + "\u2022 Passwords - traditional credentials\n"
                + "\u2022 Federated - e.g., Sign in with Google\n\n"
                + "Platform API: android.credentials.CredentialManager\n"
                + "Jetpack: androidx.credentials.CredentialManager\n"
                + "(Jetpack provides backward compat to API 21)");
        layout.addView(info);

        // Status
        mStatusText = new TextView(this);
        mStatusText.setTextSize(14);
        mStatusText.setPadding(0, 0, 0, 24);
        layout.addView(mStatusText);

        // Get Credential button
        Button getCredentialBtn = new Button(this);
        getCredentialBtn.setText("Get Credential (Sign In)");
        getCredentialBtn.setOnClickListener(v -> getCredential());
        layout.addView(getCredentialBtn);

        // Create Passkey button
        Button createPasskeyBtn = new Button(this);
        createPasskeyBtn.setText("Create Passkey (Register)");
        createPasskeyBtn.setOnClickListener(v -> createPasskey());
        layout.addView(createPasskeyBtn);

        // Create Password button
        Button createPasswordBtn = new Button(this);
        createPasswordBtn.setText("Save Password");
        createPasswordBtn.setOnClickListener(v -> createPassword());
        layout.addView(createPasswordBtn);

        // Code sample
        TextView codeSample = new TextView(this);
        codeSample.setTextSize(12);
        codeSample.setPadding(0, 24, 0, 0);
        codeSample.setText("--- Platform API Usage (API 34+) ---\n\n"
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
                    mStatusText.setText("CredentialManager instance created successfully.\n"
                            + "Ready to handle credential requests.");
                } else {
                    mStatusText.setText("CredentialManager.create() returned null.");
                }
            } catch (Exception e) {
                mStatusText.setText("CredentialManager error: " + e.getMessage());
            }
        } else {
            mStatusText.setText("CredentialManager requires API 34+.\n"
                    + "Use Jetpack androidx.credentials for backward compatibility.");
        }
    }

    private void getCredential() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            mStatusText.setText("GetCredential launched.\n"
                    + "In a real app, this would show the credential selector bottom sheet.\n\n"
                    + "Note: A real implementation requires:\n"
                    + "1. A relying party server to generate challenges\n"
                    + "2. Proper credential option configuration\n"
                    + "3. Handling the CredentialResponse callback");
        }
    }

    private void createPasskey() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            mStatusText.setText("CreatePasskey launched.\n"
                    + "In a real app, this would:\n"
                    + "1. Request a registration challenge from your server\n"
                    + "2. Create a CreatePublicKeyCredentialRequest\n"
                    + "3. Call cm.createCredential() to show the biometric prompt\n"
                    + "4. Send the public key credential to your server for storage");
        }
    }

    private void createPassword() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            mStatusText.setText("SavePassword launched.\n"
                    + "In a real app, this would:\n"
                    + "1. Create a CreatePasswordRequest with username/password\n"
                    + "2. Call cm.createCredential() to save to the credential provider\n"
                    + "3. The credential is stored securely for future sign-in");
        }
    }
}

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

package com.example.android.apis;

import android.app.Activity;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Utility class for enabling edge-to-edge display in View-based Android Activities.
 *
 * <p>Edge-to-edge display allows the app content to draw behind the system bars (status bar
 * and navigation bar), providing an immersive experience. This helper handles system bar
 * inset application to ensure content is not obscured by system bars.
 *
 * <p>Usage in Activity {@code onCreate()}:
 * <pre>{@code
 * setContentView(R.layout.main);
 * EdgeToEdgeHelper.enable(this);
 * }</pre>
 *
 * <p>Or with a specific content root view:
 * <pre>{@code
 * setContentView(R.layout.main);
 * EdgeToEdgeHelper.enable(this, findViewById(R.id.container));
 * }</pre>
 */
public class EdgeToEdgeHelper {

    // Tag key used to store original padding values on the view
    private static final int TAG_ORIGINAL_PADDING = android.R.id.custom;

    private EdgeToEdgeHelper() {
        // Utility class, no instantiation
    }

    /**
     * Enables edge-to-edge for the given Activity and applies system bar insets
     * to the content root view (android.R.id.content).
     *
     * @param activity the Activity to enable edge-to-edge for
     */
    public static void enable(Activity activity) {
        enableEdgeToEdge(activity);
        applyInsetsToContentRoot(activity);
    }

    /**
     * Enables edge-to-edge for the given Activity and applies system bar insets
     * to the specified root view.
     *
     * @param activity the Activity to enable edge-to-edge for
     * @param rootView the view to apply window insets padding to
     */
    public static void enable(Activity activity, View rootView) {
        enableEdgeToEdge(activity);
        applyInsets(activity, rootView);
    }

    /**
     * Sets up edge-to-edge display by allowing content to draw behind system bars.
     *
     * @param activity the Activity to configure
     */
    private static void enableEdgeToEdge(Activity activity) {
        Window window = activity.getWindow();

        // Allow content to draw behind system bars
        WindowCompat.setDecorFitsSystemWindows(window, false);

        // For SDK 29+, disable navigation bar contrast enforcement
        // to allow the app's bottom bar colors to extend to the screen bottom
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.setNavigationBarContrastEnforced(false);
        }
    }

    /**
     * Applies system bar insets as padding to the content root view,
     * preserving any existing layout padding.
     */
    private static void applyInsetsToContentRoot(Activity activity) {
        View contentRoot = activity.findViewById(android.R.id.content);
        if (contentRoot instanceof ViewGroup) {
            applyInsetsToViewGroup((ViewGroup) contentRoot);
        }
    }

    /**
     * Applies system bar insets as padding to the specified root view,
     * preserving any existing layout padding.
     */
    private static void applyInsets(Activity activity, View rootView) {
        if (rootView instanceof ViewGroup) {
            applyInsetsToViewGroup((ViewGroup) rootView);
        }
    }

    /**
     * Applies system bar insets to a ViewGroup using OnApplyWindowInsetsListener.
     *
     * <p>Key design decisions:
     * <ul>
     *   <li>Preserves original layout padding by saving it before the first inset application
     *       and adding system bar insets on top of it.</li>
     *   <li>Disables {@code fitsSystemWindows} on child views to prevent double-padding
     *       conflicts, since the root view now handles all inset management.</li>
     *   <li>Consumes system bar insets so children don't receive them via dispatch.</li>
     * </ul>
     */
    private static void applyInsetsToViewGroup(ViewGroup viewGroup) {
        // Save original padding so we can add insets on top without overwriting
        final int origLeft = viewGroup.getPaddingLeft();
        final int origTop = viewGroup.getPaddingTop();
        final int origRight = viewGroup.getPaddingRight();
        final int origBottom = viewGroup.getPaddingBottom();

        // Store original padding as a tag so the listener can reference it consistently.
        // Using a final array captured in the lambda closure is sufficient since
        // the listener is set once.
        ViewCompat.setOnApplyWindowInsetsListener(viewGroup, (v, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars());

            // Add system bar insets ON TOP of the original layout padding.
            // This preserves any padding defined in XML (e.g., android:paddingTop="16dp").
            v.setPadding(
                    origLeft + systemBars.left,
                    origTop + systemBars.top,
                    origRight + systemBars.right,
                    origBottom + systemBars.bottom
            );

            // Consume the system bar insets so children don't double-pad
            return new WindowInsetsCompat.Builder(windowInsets)
                    .setInsets(WindowInsetsCompat.Type.systemBars(),
                            Insets.of(0, 0, 0, 0))
                    .build();
        });

        // Disable fitsSystemWindows on child views that have it enabled in XML.
        // Since the root is now handling insets, children with fitsSystemWindows=true
        // would otherwise create conflicting padding.
        disableChildFitsSystemWindows(viewGroup);

        // Request initial insets application
        ViewCompat.requestApplyInsets(viewGroup);
    }

    /**
     * Disables {@code fitsSystemWindows} on child views that have it enabled.
     * This prevents double-padding when the root view is already handling system bar insets.
     */
    private static void disableChildFitsSystemWindows(ViewGroup root) {
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child.getFitsSystemWindows()) {
                child.setFitsSystemWindows(false);
            }
            if (child instanceof ViewGroup) {
                disableChildFitsSystemWindows((ViewGroup) child);
            }
        }
    }
}

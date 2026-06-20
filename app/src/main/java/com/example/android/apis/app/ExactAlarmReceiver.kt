/*
 * Copyright 2025 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.android.apis.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.example.android.apis.R

/**
 * BroadcastReceiver for the ExactAlarmPermissionDemo.
 *
 * Receives alarm broadcasts and shows a Toast indicating which type of alarm fired.
 */
class ExactAlarmReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_EXACT_ALARM = "com.example.android.apis.app.EXACT_ALARM"
        const val ACTION_INEXACT_ALARM = "com.example.android.apis.app.INEXACT_ALARM"
        const val EXTRA_ALARM_TYPE = "alarm_type"
        const val REQUEST_CODE_EXACT = 1001
        const val REQUEST_CODE_INEXACT = 1002
    }

    override fun onReceive(context: Context, intent: Intent) {
        val alarmType = intent.getStringExtra(EXTRA_ALARM_TYPE) ?: "unknown" // Demo: Intent extra
        val message = when (alarmType) {
            "exact" -> context.getString(R.string.app_exact_alarm_fired) // Demo: matches Intent extra
            "inexact" -> context.getString(R.string.app_inexact_alarm_fired) // Demo: matches Intent extra
            else -> context.getString(R.string.app_alarm_fired)
        }
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }
}

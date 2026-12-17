/*
 * Copyright 2018 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.samples.apps.sunflower

import android.app.AlertDialog
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.google.samples.apps.sunflower.compose.SunflowerApp
import com.google.samples.apps.sunflower.ui.SunflowerTheme
import com.google.samples.apps.sunflower.utilities.SecurityUtils
import com.google.samples.apps.sunflower.utils.isAdbEnabled
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GardenActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!BuildConfig.DEBUG && SecurityUtils.isDeveloperOptionsEnabled(this)) {
            finish()
            return
        }

        // Displaying edge-to-edge
        enableEdgeToEdge()
        setContent {
            SunflowerTheme {
                SunflowerApp()
            }
        }
        
    }

    override fun onResume() {
        super.onResume()
        warnIfThirdPartyImeActive()
        if (!BuildConfig.DEBUG && isAdbEnabled(this)) {
            finishAffinity()
        }
    }

    private fun warnIfThirdPartyImeActive() {
        val currentIme = Settings.Secure.getString(
            contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD
        ) ?: return
        val systemPackages = setOf("com.android.inputmethod.latin", "com.google.android.inputmethod.latin")
        val activePackage = currentIme.substringBefore("/")
        if (activePackage !in systemPackages) {
            AlertDialog.Builder(this).setTitle("Security Warning").setMessage("An untrusted third-party keyboard is active. Keystrokes may be captured.").setPositiveButton("Continue") { dialog, _ -> dialog.dismiss() }.show()
        }
    }
}

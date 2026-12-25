/*
 * Copyright (C) 2026 Udon OS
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

package com.android.settings.spa.app.appinfo

import android.content.pm.ApplicationInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.android.settings.R
import com.android.settings.applications.FreeformScalingStore
import com.android.settingslib.spa.widget.preference.SwitchPreference
import com.android.settingslib.spa.widget.preference.SwitchPreferenceModel

/**
 * Per-app floating window scaling switch inside SPA App Info -> Advanced.
 * OFF = Freeform (default resizable layout), ON = Proportional scaling.
 */
@Composable
fun AppFreeformScalingPreference(app: ApplicationInfo) {
    val context = LocalContext.current
    val isSupported = remember(context) { FreeformScalingStore.isFeatureSupported(context) }
    if (!isSupported || app.packageName.isNullOrEmpty()) return

    var proportional by remember(app.packageName) {
        mutableStateOf(FreeformScalingStore.isProportional(context, app.packageName))
    }
    val titleText = stringResource(R.string.freeform_scaling_mode_title)
    val summaryText =
        stringResource(
            if (proportional) {
                R.string.freeform_scaling_mode_proportional_desc
            } else {
                R.string.freeform_scaling_mode_freeform
            }
        )

    SwitchPreference(
        object : SwitchPreferenceModel {
            override val title = titleText
            override val summary = { summaryText }
            override val checked = { proportional }
            override val onCheckedChange: (Boolean) -> Unit = { newChecked ->
                FreeformScalingStore.setProportional(context, app.packageName, newChecked)
                proportional = newChecked
            }
        }
    )
}

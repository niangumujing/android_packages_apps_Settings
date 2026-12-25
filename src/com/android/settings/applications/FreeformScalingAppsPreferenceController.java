/*
 * Copyright (C) 2024 The LineageOS Project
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

package com.android.settings.applications;

import android.content.Context;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;

/**
 * Controller for the "Floating window mode" entry in Settings -> Apps.
 */
public class FreeformScalingAppsPreferenceController extends BasePreferenceController {

    public FreeformScalingAppsPreferenceController(Context context, String preferenceKey) {
        super(context, preferenceKey);
    }

    @Override
    public int getAvailabilityStatus() {
        return FreeformScalingStore.isFeatureSupported(mContext)
                ? AVAILABLE
                : UNSUPPORTED_ON_DEVICE;
    }

    @Override
    public CharSequence getSummary() {
        final int count = FreeformScalingStore.getProportionalCount(mContext);
        if (count <= 0) {
            return mContext.getString(R.string.freeform_scaling_apps_summary_default);
        }
        return mContext.getString(R.string.freeform_scaling_apps_summary_count, count);
    }
}

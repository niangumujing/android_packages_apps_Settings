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

package com.android.settings.applications.appinfo;

import android.content.Context;
import android.text.TextUtils;

import androidx.appcompat.app.AlertDialog;
import androidx.preference.Preference;

import com.android.settings.R;
import com.android.settings.applications.FreeformScalingStore;

/**
 * Per-app floating window mode selector inside App Info -> Advanced.
 * Lets the user pick Freeform (default) or Proportional scaling for the current app.
 */
public class AppFreeformScalingPreferenceController extends AppInfoPreferenceControllerBase {

    private String mPackageName;

    public AppFreeformScalingPreferenceController(Context context, String key) {
        super(context, key);
    }

    public void setPackageName(String packageName) {
        mPackageName = packageName;
    }

    @Override
    public int getAvailabilityStatus() {
        if (!FreeformScalingStore.isFeatureSupported(mContext)
                || TextUtils.isEmpty(mPackageName)) {
            return UNSUPPORTED_ON_DEVICE;
        }
        return AVAILABLE;
    }

    @Override
    public void updateState(Preference preference) {
        if (preference == null || TextUtils.isEmpty(mPackageName)) {
            return;
        }
        final boolean proportional = FreeformScalingStore.isProportional(mContext, mPackageName);
        preference.setSummary(proportional
                ? R.string.freeform_scaling_mode_proportional
                : R.string.freeform_scaling_mode_freeform_short);
    }

    @Override
    public boolean handlePreferenceTreeClick(Preference preference) {
        if (!TextUtils.equals(preference.getKey(), mPreferenceKey)
                || TextUtils.isEmpty(mPackageName) || mParent == null
                || mParent.getActivity() == null) {
            return false;
        }
        final CharSequence[] items = new CharSequence[] {
                mContext.getString(R.string.freeform_scaling_mode_freeform),
                mContext.getString(R.string.freeform_scaling_mode_proportional_desc)
        };
        final int checked = FreeformScalingStore.isProportional(mContext, mPackageName) ? 1 : 0;
        new AlertDialog.Builder(mParent.getActivity())
                .setTitle(R.string.freeform_scaling_mode_title)
                .setSingleChoiceItems(items, checked, (dialog, which) -> {
                    FreeformScalingStore.setProportional(mContext, mPackageName, which == 1);
                    updateState(preference);
                    dialog.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
        return true;
    }
}

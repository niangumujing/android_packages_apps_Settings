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
import android.provider.Settings;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Persists per-app floating window scaling mode (default freeform vs proportional scaling)
 * in {@link Settings.Secure}.
 */
public final class FreeformScalingStore {
    public static final String SETTING_KEY = "udon_freeform_proportional_packages";

    private FreeformScalingStore() {}

    public static boolean isFeatureSupported(@NonNull Context context) {
        return context.getResources().getBoolean(
                com.android.internal.R.bool.config_freeformProportionalScaling);
    }

    @NonNull
    public static Set<String> getProportionalPackages(@NonNull Context context) {
        final Set<String> result = new HashSet<>();
        final String raw = Settings.Secure.getString(context.getContentResolver(), SETTING_KEY);
        if (TextUtils.isEmpty(raw)) {
            return result;
        }
        for (String token : raw.split(",")) {
            final String pkg = token.trim();
            if (!pkg.isEmpty()) {
                result.add(pkg);
            }
        }
        return result;
    }

    public static boolean isProportional(@NonNull Context context, @Nullable String packageName) {
        if (TextUtils.isEmpty(packageName)) {
            return false;
        }
        return getProportionalPackages(context).contains(packageName);
    }

    public static void setProportional(
            @NonNull Context context, @NonNull String packageName, boolean proportional) {
        final Set<String> packages = getProportionalPackages(context);
        final boolean changed = proportional
                ? packages.add(packageName)
                : packages.remove(packageName);
        if (!changed) {
            return;
        }
        final List<String> sorted = new ArrayList<>(packages);
        Collections.sort(sorted);
        Settings.Secure.putString(
                context.getContentResolver(), SETTING_KEY, TextUtils.join(",", sorted));
    }

    public static int getProportionalCount(@NonNull Context context) {
        return getProportionalPackages(context).size();
    }
}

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

import android.app.settings.SettingsEnums;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.os.Bundle;

import androidx.preference.PreferenceScreen;
import androidx.preference.SwitchPreferenceCompat;

import com.android.settings.R;
import com.android.settings.SettingsPreferenceFragment;
import com.android.settingslib.utils.ThreadUtils;
import com.android.settingslib.widget.TopIntroPreference;

import java.text.Collator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Lets the user choose per-app floating window scaling mode:
 * OFF = Freeform (default resizable layout), ON = Proportional scaling.
 */
public class FreeformScalingAppsFragment extends SettingsPreferenceFragment {

    private static final class AppRow {
        final String packageName;
        final String label;
        final Drawable icon;
        final boolean proportional;

        AppRow(String packageName, String label, Drawable icon, boolean proportional) {
            this.packageName = packageName;
            this.label = label;
            this.icon = icon;
            this.proportional = proportional;
        }
    }

    @Override
    public int getMetricsCategory() {
        return SettingsEnums.MANAGE_APPLICATIONS;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getActivity() != null) {
            getActivity().setTitle(R.string.freeform_scaling_apps_title);
        }
        setPreferenceScreen(getPreferenceManager().createPreferenceScreen(getPrefContext()));
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAppsAsync();
    }

    private void loadAppsAsync() {
        final Context context = getContext();
        if (context == null) {
            return;
        }
        final Context appContext = context.getApplicationContext();
        ThreadUtils.postOnBackgroundThread(() -> {
            final PackageManager pm = appContext.getPackageManager();
            final Set<String> proportionalPackages =
                    FreeformScalingStore.getProportionalPackages(appContext);

            final Intent launcherIntent = new Intent(Intent.ACTION_MAIN);
            launcherIntent.addCategory(Intent.CATEGORY_LAUNCHER);
            final List<ResolveInfo> resolved = pm.queryIntentActivities(launcherIntent, 0);

            final Set<String> seen = new HashSet<>();
            final List<AppRow> rows = new ArrayList<>();
            for (ResolveInfo ri : resolved) {
                if (ri.activityInfo == null || ri.activityInfo.packageName == null) {
                    continue;
                }
                final String pkg = ri.activityInfo.packageName;
                if (!seen.add(pkg)) {
                    continue;
                }
                final CharSequence labelCs = ri.loadLabel(pm);
                final String label = labelCs != null ? labelCs.toString() : pkg;
                Drawable icon = null;
                try {
                    icon = pm.getApplicationIcon(pkg);
                } catch (PackageManager.NameNotFoundException ignored) {
                    icon = ri.loadIcon(pm);
                }
                rows.add(new AppRow(pkg, label, icon, proportionalPackages.contains(pkg)));
            }

            final Collator collator = Collator.getInstance();
            rows.sort((a, b) -> {
                if (a.proportional != b.proportional) {
                    return a.proportional ? -1 : 1;
                }
                return collator.compare(a.label, b.label);
            });

            ThreadUtils.postOnMainThread(() -> populateScreen(rows));
        });
    }

    private void populateScreen(List<AppRow> rows) {
        if (!isAdded() || getContext() == null) {
            return;
        }
        final PreferenceScreen screen = getPreferenceScreen();
        if (screen == null) {
            return;
        }
        screen.removeAll();

        final Context prefContext = getPrefContext();
        final TopIntroPreference intro = new TopIntroPreference(prefContext);
        intro.setTitle(R.string.freeform_scaling_apps_intro);
        screen.addPreference(intro);

        for (AppRow row : rows) {
            final SwitchPreferenceCompat pref = new SwitchPreferenceCompat(prefContext);
            pref.setKey("freeform_pkg_" + row.packageName);
            pref.setTitle(row.label);
            pref.setIcon(row.icon);
            pref.setChecked(row.proportional);
            pref.setSummary(row.proportional
                    ? R.string.freeform_scaling_mode_proportional_desc
                    : R.string.freeform_scaling_mode_freeform);
            pref.setOnPreferenceChangeListener((preference, newValue) -> {
                final boolean enabled = Boolean.TRUE.equals(newValue);
                final Context ctx = getContext();
                if (ctx != null) {
                    FreeformScalingStore.setProportional(ctx, row.packageName, enabled);
                }
                preference.setSummary(enabled
                        ? R.string.freeform_scaling_mode_proportional_desc
                        : R.string.freeform_scaling_mode_freeform);
                return true;
            });
            screen.addPreference(pref);
        }
    }
}

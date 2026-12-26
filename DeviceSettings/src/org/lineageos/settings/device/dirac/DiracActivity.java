/*
 * Copyright (C) 2018 The LineageOS Project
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

package org.lineageos.settings.device.dirac;

import android.os.Bundle;
import android.widget.Toast;

import com.android.settingslib.collapsingtoolbar.CollapsingToolbarBaseActivity;

import org.lineageos.settings.device.R;

public class DiracActivity extends CollapsingToolbarBaseActivity {

    private static final String TAG_DIRAC = "dirac";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // The fragment needs the effect, and super.onCreate() may restore the fragment
        final boolean ready = DiracUtils.initialize(this);
        super.onCreate(ready ? savedInstanceState : null);

        if (!ready) {
            Toast.makeText(this, R.string.dirac_unavailable, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        getFragmentManager().beginTransaction().replace(com.android.settingslib.collapsingtoolbar.R.id.content_frame,
                new DiracSettingsFragment(), TAG_DIRAC).commit();
    }
}

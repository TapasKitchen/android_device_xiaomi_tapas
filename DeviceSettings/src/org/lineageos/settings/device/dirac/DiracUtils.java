/*
 * Copyright (C) 2018,2020 The LineageOS Project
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

import android.content.Context;
import android.media.AudioManager;
import android.os.Handler;
import android.util.Log;

public final class DiracUtils {

    private static final String TAG = "DiracUtils";

    private static final int BOOT_ATTEMPTS = 10;
    private static final long BOOT_RETRY_DELAY_MS = 3000;

    protected static DiracSound mDiracSound;
    private static Context mContext;

    /**
     * Creates the effect. It keeps its own settings, so this also brings them back.
     *
     * @return false if the audio server could not create it, for example early in boot.
     */
    public static boolean initialize(Context context) {
        if (mDiracSound != null) {
            return true;
        }
        mContext = context.getApplicationContext();
        try {
            mDiracSound = new DiracSound(0, 0);
        } catch (RuntimeException e) {
            // The only way AudioEffect reports a failed creation
            Log.w(TAG, "Cannot create the Dirac effect", e);
            return false;
        }
        return true;
    }

    /** The audio server may not be ready at LOCKED_BOOT_COMPLETED, so try again later. */
    public static void initializeOnBoot(Context context) {
        initializeOnBoot(context.getApplicationContext(), BOOT_ATTEMPTS);
    }

    private static void initializeOnBoot(Context context, int attempts) {
        if (!initialize(context) && attempts > 1) {
            Handler.getMain().postDelayed(() -> initializeOnBoot(context, attempts - 1),
                    BOOT_RETRY_DELAY_MS);
        }
    }

    protected static void setMusic(boolean enable) {
        mDiracSound.setMusic(enable ? 1 : 0);
    }

    protected static boolean isDiracEnabled() {
        return mDiracSound != null && mDiracSound.getMusic() == 1;
    }

    protected static void setLevel(String preset) {
        String[] level = preset.split("\\s*,\\s*");

        for (int band = 0; band <= level.length - 1; band++) {
            mDiracSound.setLevel(band, Float.valueOf(level[band]));
        }
    }

    protected static void setHeadsetType(int paramInt) {
        mDiracSound.setHeadsetType(paramInt);
    }

    protected static boolean getHifiMode() {
        AudioManager audioManager = mContext.getSystemService(AudioManager.class);
        return audioManager.getParameters("hifi_mode").contains("true");
    }

    protected static void setHifiMode(int paramInt) {
        AudioManager audioManager = mContext.getSystemService(AudioManager.class);
        audioManager.setParameters("hifi_mode=" + (paramInt == 1 ? true : false));
        mDiracSound.setHifiMode(paramInt);
    }
}

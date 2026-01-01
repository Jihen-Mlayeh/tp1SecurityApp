package com.example.securitydetectors.detectors;

import android.content.Context;
import android.provider.Settings;
import android.os.Build;

public class DeveloperModeDetector {

    /**
     * Détecte si le mode développeur est activé
     * @param context Le contexte de l'application
     * @return true si le mode développeur est activé, false sinon
     */
    public static boolean isDeveloperModeEnabled(Context context) {
        // Vérification du paramètre système ADB_ENABLED
        int adbEnabled = Settings.Global.getInt(
                context.getContentResolver(),
                Settings.Global.ADB_ENABLED,
                0
        );

        if (adbEnabled == 1) {
            return true;
        }

        // Vérification alternative du mode développeur
        int devOptions = Settings.Global.getInt(
                context.getContentResolver(),
                Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
                0
        );

        return devOptions == 1;
    }

    /**
     * Détecte si le débogage USB est activé
     * @param context Le contexte de l'application
     * @return true si le débogage USB est activé
     */
    public static boolean isUsbDebuggingEnabled(Context context) {
        int adbEnabled = Settings.Global.getInt(
                context.getContentResolver(),
                Settings.Global.ADB_ENABLED,
                0
        );
        return adbEnabled == 1;
    }
}
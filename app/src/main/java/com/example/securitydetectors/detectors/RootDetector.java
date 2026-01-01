package com.example.securitydetectors.detectors;

import android.content.Context;
import android.content.pm.PackageManager;
import java.io.File;

public class RootDetector {

    /**
     * Détecte si l'appareil est rooté
     * @param context Le contexte de l'application
     * @return true si l'appareil est rooté, false sinon
     */
    public static boolean isDeviceRooted(Context context) {
        // Méthode 1 : Vérification de l'existence du binaire 'su'
        if (checkForSuBinary()) {
            return true;
        }

        // Méthode 2 : Vérification des applications de root courantes
        if (checkForRootApps(context)) {
            return true;
        }

        // Méthode 3 : Vérification des répertoires système modifiables
        if (checkForRWPaths()) {
            return true;
        }

        // Méthode 4 : Test d'exécution de commandes su
        if (canExecuteSuCommands()) {
            return true;
        }

        return false;
    }

    /**
     * Vérifie la présence du binaire 'su' dans les chemins courants
     */
    private static boolean checkForSuBinary() {
        String[] paths = {
                "/system/app/Superuser.apk",
                "/sbin/su",
                "/system/bin/su",
                "/system/xbin/su",
                "/data/local/xbin/su",
                "/data/local/bin/su",
                "/system/sd/xbin/su",
                "/system/bin/failsafe/su",
                "/data/local/su",
                "/su/bin/su"
        };

        for (String path : paths) {
            if (new File(path).exists()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Vérifie la présence d'applications de root connues
     */
    private static boolean checkForRootApps(Context context) {
        String[] rootApps = {
                "com.noshufou.android.su",
                "com.noshufou.android.su.elite",
                "eu.chainfire.supersu",
                "com.koushikdutta.superuser",
                "com.thirdparty.superuser",
                "com.yellowes.su",
                "com.topjohnwu.magisk"
        };

        PackageManager pm = context.getPackageManager();
        for (String packageName : rootApps) {
            try {
                pm.getPackageInfo(packageName, 0);
                return true; // Application trouvée
            } catch (PackageManager.NameNotFoundException e) {
                // Application non trouvée, continuer
            }
        }
        return false;
    }

    /**
     * Vérifie si les répertoires système sont accessibles en écriture
     */
    private static boolean checkForRWPaths() {
        String[] paths = {
                "/system",
                "/system/bin",
                "/system/sbin",
                "/system/xbin",
                "/vendor/bin",
                "/sbin",
                "/etc"
        };

        for (String path : paths) {
            File file = new File(path);
            if (file.exists() && file.canWrite()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Tente d'exécuter des commandes su
     */
    private static boolean canExecuteSuCommands() {
        Process process = null;
        try {
            process = Runtime.getRuntime().exec(new String[]{"/system/xbin/which", "su"});
            java.io.BufferedReader in = new java.io.BufferedReader(
                    new java.io.InputStreamReader(process.getInputStream())
            );
            String line = in.readLine();
            in.close();
            return line != null;
        } catch (Exception e) {
            return false;
        } finally {
            if (process != null) {
                process.destroy();
            }
        }
    }
}
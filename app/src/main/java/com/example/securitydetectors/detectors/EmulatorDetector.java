package com.example.securitydetectors.detectors;

import android.content.Context;
import android.os.Build;
import android.text.TextUtils;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

public class EmulatorDetector {

    /**
     * Détecte si l'application tourne sur un émulateur
     * @param context Le contexte de l'application
     * @return true si c'est un émulateur, false sinon
     */
    public static boolean isEmulator(Context context) {
        // Méthode 1 : Vérification des propriétés Build
        if (checkBuildProperties()) {
            return true;
        }

        // Méthode 2 : Vérification des fichiers spécifiques aux émulateurs
        if (checkEmulatorFiles()) {
            return true;
        }

        // Méthode 3 : Vérification de l'opérateur réseau
        if (checkOperatorName(context)) {
            return true;
        }

        // Méthode 4 : Vérification des propriétés système
        if (checkSystemProperties()) {
            return true;
        }

        return false;
    }

    /**
     * Vérifie les propriétés Build suspectes
     */
    private static boolean checkBuildProperties() {
        // Vérification du FINGERPRINT
        String fingerprint = Build.FINGERPRINT;
        if (fingerprint.startsWith("generic") ||
                fingerprint.startsWith("unknown") ||
                fingerprint.contains("test-keys") ||
                fingerprint.contains("emulator")) {
            return true;
        }

        // Vérification du MODEL
        String model = Build.MODEL;
        if (model.contains("google_sdk") ||
                model.contains("Emulator") ||
                model.contains("Android SDK built for x86")) {
            return true;
        }

        // Vérification du MANUFACTURER
        String manufacturer = Build.MANUFACTURER;
        if (manufacturer.contains("Genymotion") ||
                manufacturer.contains("unknown") ||
                manufacturer.contains("Google")) {
            return true;
        }

        // Vérification du BRAND
        String brand = Build.BRAND;
        if (brand.startsWith("generic") ||
                brand.startsWith("generic_")) {
            return true;
        }

        // Vérification du DEVICE
        String device = Build.DEVICE;
        if (device.startsWith("generic") ||
                device.startsWith("emulator")) {
            return true;
        }

        // Vérification du PRODUCT
        String product = Build.PRODUCT;
        if (product.contains("sdk") ||
                product.contains("google_sdk") ||
                product.contains("sdk_google") ||
                product.contains("sdk_x86") ||
                product.contains("vbox86p") ||
                product.contains("emulator") ||
                product.contains("simulator")) {
            return true;
        }

        // Vérification du HARDWARE
        String hardware = Build.HARDWARE;
        if (hardware.contains("goldfish") ||
                hardware.contains("ranchu") ||
                hardware.contains("vbox86")) {
            return true;
        }

        return false;
    }

    /**
     * Vérifie la présence de fichiers spécifiques aux émulateurs
     */
    private static boolean checkEmulatorFiles() {
        String[] emulatorFiles = {
                "/dev/socket/qemud",
                "/dev/qemu_pipe",
                "/system/lib/libc_malloc_debug_qemu.so",
                "/sys/qemu_trace",
                "/system/bin/qemu-props",
                "/dev/socket/genyd",
                "/dev/socket/baseband_genyd"
        };

        for (String file : emulatorFiles) {
            if (new File(file).exists()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Vérifie l'opérateur réseau (les émulateurs utilisent "Android" ou vide)
     */
    private static boolean checkOperatorName(Context context) {
        try {
            android.telephony.TelephonyManager tm =
                    (android.telephony.TelephonyManager) context.getSystemService(
                            Context.TELEPHONY_SERVICE
                    );

            if (tm != null) {
                String operatorName = tm.getNetworkOperatorName();
                return operatorName.toLowerCase().equals("android") ||
                        TextUtils.isEmpty(operatorName);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Vérifie les propriétés système via /proc/cpuinfo
     */
    private static boolean checkSystemProperties() {
        try {
            File cpuInfo = new File("/proc/cpuinfo");
            if (cpuInfo.exists()) {
                InputStream is = new FileInputStream(cpuInfo);
                byte[] buffer = new byte[1024];
                int length = is.read(buffer);
                is.close();

                String content = new String(buffer, 0, length);

                // Recherche de signatures d'émulateurs
                if (content.contains("goldfish") ||
                        content.contains("intel") && content.contains("x86")) {
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
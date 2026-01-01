package com.example.securitydetectors.detectors;

import android.content.Context;
import android.os.Debug;

public class DebuggerDetector {

    /**
     * Détecte si un débogueur est attaché à l'application
     * @param context Le contexte de l'application
     * @return true si un débogueur est détecté, false sinon
     */
    public static boolean isDebuggerAttached(Context context) {
        // Méthode 1 : Vérification directe
        if (Debug.isDebuggerConnected()) {
            return true;
        }

        // Méthode 2 : Vérification via le temps d'exécution
        // Un débogueur ralentit significativement l'exécution
        long startTime = System.currentTimeMillis();
        for (int i = 0; i < 1000000; i++) {
            // Boucle intensive
        }
        long endTime = System.currentTimeMillis();

        // Si l'exécution prend plus de 100ms, suspect
        if (endTime - startTime > 100) {
            return true;
        }

        // Méthode 3 : Vérification du TracerPid
        try {
            String statusPath = "/proc/self/status";
            java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.FileReader(statusPath)
            );

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("TracerPid:")) {
                    String[] parts = line.split(":");
                    int tracerPid = Integer.parseInt(parts[1].trim());
                    reader.close();
                    // TracerPid différent de 0 = débogueur présent
                    return tracerPid != 0;
                }
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}
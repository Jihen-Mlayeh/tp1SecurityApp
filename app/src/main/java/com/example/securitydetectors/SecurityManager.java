package com.example.securitydetectors;

import android.content.Context;
import com.example.securitydetectors.detectors.*;

public class SecurityManager {

    private Context context;

    public SecurityManager(Context context) {
        this.context = context;
    }

    /**
     * Effectue toutes les vérifications de sécurité
     * @return Objet contenant les résultats de toutes les détections
     */
    public SecurityCheckResult performSecurityChecks() {
        SecurityCheckResult result = new SecurityCheckResult();

        result.isDebuggerAttached = DebuggerDetector.isDebuggerAttached(context);
        result.isDeveloperModeEnabled = DeveloperModeDetector.isDeveloperModeEnabled(context);
        result.isDeviceRooted = RootDetector.isDeviceRooted(context);
        result.isEmulator = EmulatorDetector.isEmulator(context);

        return result;
    }

    /**
     * Classe interne pour stocker les résultats
     */
    public static class SecurityCheckResult {
        public boolean isDebuggerAttached;
        public boolean isDeveloperModeEnabled;
        public boolean isDeviceRooted;
        public boolean isEmulator;

        public boolean hasThreats() {
            return isDebuggerAttached || isDeveloperModeEnabled ||
                    isDeviceRooted || isEmulator;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("=== Résultats de Sécurité ===\n");
            sb.append("Débogueur détecté: ").append(isDebuggerAttached ? "OUI ⚠️" : "NON ✓").append("\n");
            sb.append("Mode développeur: ").append(isDeveloperModeEnabled ? "OUI ⚠️" : "NON ✓").append("\n");
            sb.append("Appareil rooté: ").append(isDeviceRooted ? "OUI ⚠️" : "NON ✓").append("\n");
            sb.append("Émulateur: ").append(isEmulator ? "OUI ⚠️" : "NON ✓").append("\n");
            sb.append("===========================\n");
            sb.append("Menaces détectées: ").append(hasThreats() ? "OUI" : "AUCUNE");
            return sb.toString();
        }
    }
}
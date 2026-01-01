package com.example.securitydetectors;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private TextView tvResults;
    private SecurityManager securityManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialisation
        tvResults = findViewById(R.id.tvResults);
        Button btnCheckSecurity = findViewById(R.id.btnCheckSecurity);
        securityManager = new SecurityManager(this);

        // Listener sur le bouton
        btnCheckSecurity.setOnClickListener(v -> performSecurityCheck());

        // Vérification automatique au démarrage
        performSecurityCheck();
    }

    private void performSecurityCheck() {
        try {
            SecurityManager.SecurityCheckResult result =
                    securityManager.performSecurityChecks();

            tvResults.setText(result.toString());

            if (result.hasThreats()) {
                Toast.makeText(this,
                        "⚠️ Menaces de sécurité détectées!",
                        Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this,
                        "✓ Aucune menace détectée",
                        Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            tvResults.setText("Erreur lors de la vérification:\n" + e.getMessage());
            e.printStackTrace();
        }
    }
}
package com.example.apuntesapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import com.example.apuntesapp.databinding.ActivityBiometriaBinding;

import java.util.concurrent.Executor;

public class BiometriaActivity extends AppCompatActivity {

    private ActivityBiometriaBinding binding;
    private Executor executor;
    private BiometricPrompt biometricPrompt;
    private BiometricPrompt.PromptInfo promptInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBiometriaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        configurarBiometria();
        configurarEventos();
    }

    private void configurarBiometria() {

        executor = ContextCompat.getMainExecutor(this);

        biometricPrompt = new BiometricPrompt(
                this,
                executor,
                new BiometricPrompt.AuthenticationCallback() {

                    @Override
                    public void onAuthenticationError(int errorCode,
                                                      @NonNull CharSequence errString) {
                        Toast.makeText(BiometriaActivity.this,
                                "Error: " + errString,
                                Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onAuthenticationSucceeded(
                            @NonNull BiometricPrompt.AuthenticationResult result) {

                        Toast.makeText(BiometriaActivity.this,
                                "Autenticación Exitosa ✔",
                                Toast.LENGTH_SHORT).show();

                        startActivity(new Intent(
                                BiometriaActivity.this,
                                PrincipalActivity.class));

                        finish();
                    }

                    @Override
                    public void onAuthenticationFailed() {
                        Toast.makeText(BiometriaActivity.this,
                                "No coincide la huella o rostro",
                                Toast.LENGTH_SHORT).show();
                    }
                });

        // Configuración del cuadro biométrico
        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Autenticación Biométrica")
                .setSubtitle("Use su huella o rostro para ingresar")
                .setNegativeButtonText("Usar contraseña")
                .build();
    }

    private void configurarEventos() {

        binding.btnActivarBiometria.setOnClickListener(v ->
                Toast.makeText(this,
                        "Biometría activada (simulado)",
                        Toast.LENGTH_SHORT).show()
        );

        binding.btnAutenticarBiometria.setOnClickListener(v -> autenticar());
    }

    private void autenticar() {

        BiometricManager biometricManager = BiometricManager.from(this);

        int estado = biometricManager.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG
                        | BiometricManager.Authenticators.DEVICE_CREDENTIAL);

        switch (estado) {

            case BiometricManager.BIOMETRIC_SUCCESS:
                biometricPrompt.authenticate(promptInfo);
                break;

            case BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE:
                Toast.makeText(this,
                        "Este dispositivo no tiene huella/rostro",
                        Toast.LENGTH_SHORT).show();
                break;

            case BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE:
                Toast.makeText(this,
                        "El sensor biométrico está ocupado",
                        Toast.LENGTH_SHORT).show();
                break;

            case BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED:
                Toast.makeText(this,
                        "Debe registrar una huella o rostro en Ajustes",
                        Toast.LENGTH_LONG).show();
                break;
        }
    }
}

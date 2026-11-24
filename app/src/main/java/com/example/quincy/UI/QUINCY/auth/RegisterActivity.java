package com.example.quincy.UI.QUINCY.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quincy.R;
import com.example.quincy.data.supabase.SupabaseAuth;
import com.example.quincy.data.supabase.SupabaseSession;
import com.example.quincy.UI.QUINCY.Main.MainActivity;

import org.json.JSONObject;

public class RegisterActivity extends AppCompatActivity {

    private EditText etEmail, etPassword, etConfirmPassword;
    private TextView btnRegister, tvLogin;

    private boolean isLoading = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);

        btnRegister.setOnClickListener(v -> register());

        tvLogin.setOnClickListener(v -> finish());
    }

    private void register() {

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();

        // Validasi email
        if (TextUtils.isEmpty(email) ||
                !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

            etEmail.setError("Masukkan email yang valid");
            etEmail.requestFocus();
            return;
        }

        // Validasi password
        if (TextUtils.isEmpty(password) || password.length() < 6) {

            etPassword.setError("Password minimal 6 karakter");
            etPassword.requestFocus();
            return;
        }

        // Validasi konfirmasi password
        if (!password.equals(confirmPassword)) {

            etConfirmPassword.setError("Password tidak sama");
            etConfirmPassword.requestFocus();
            return;
        }

        if (isLoading) return;

        isLoading = true;
        btnRegister.setEnabled(false);
        btnRegister.setText("CREATING ACCOUNT...");

        SupabaseAuth.register(email, password,
                new SupabaseAuth.AuthCallback() {

                    @Override
                    public void onSuccess(JSONObject result) {

                        runOnUiThread(() -> {

                            isLoading = false;
                            btnRegister.setEnabled(true);
                            btnRegister.setText("CREATE ACCOUNT");

                            if (result != null &&
                                    result.has("access_token")) {

                                SupabaseSession.saveSession(
                                        RegisterActivity.this,
                                        result
                                );

                                Toast.makeText(
                                        RegisterActivity.this,
                                        "Registrasi berhasil!",
                                        Toast.LENGTH_SHORT
                                ).show();

                                Intent intent = new Intent(
                                        RegisterActivity.this,
                                        MainActivity.class
                                );

                                intent.setFlags(
                                        Intent.FLAG_ACTIVITY_NEW_TASK |
                                                Intent.FLAG_ACTIVITY_CLEAR_TASK
                                );

                                startActivity(intent);
                                finish();

                            } else {

                                Toast.makeText(
                                        RegisterActivity.this,
                                        "Registrasi berhasil. Silakan verifikasi email, lalu login.",
                                        Toast.LENGTH_LONG
                                ).show();

                                finish();
                            }
                        });
                    }

                    @Override
                    public void onError(String message) {

                        runOnUiThread(() -> {

                            isLoading = false;
                            btnRegister.setEnabled(true);
                            btnRegister.setText("CREATE ACCOUNT");

                            Toast.makeText(
                                    RegisterActivity.this,
                                    "Registrasi gagal: " + message,
                                    Toast.LENGTH_LONG
                            ).show();
                        });
                    }
                });
    }
}
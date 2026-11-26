package com.example.quincy.UI.QUINCY.LoginRegister;

import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.TextView;
import android.content.Intent;

import com.example.quincy.data.supabase.SupabaseSession;
import com.example.quincy.UI.QUINCY.Main.MainActivity;
import androidx.appcompat.app.AppCompatActivity;

import com.example.quincy.R;
import com.example.quincy.data.supabase.SupabaseAuth;

public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        EditText etUsername = findViewById(R.id.etUsername);
        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        EditText etConfirmPassword = findViewById(R.id.etConfirmPassword);

        ImageView ivTogglePassword = findViewById(R.id.ivTogglePassword);
        ImageView ivToggleConfirm = findViewById(R.id.ivToggleConfirm);

        TextView btnCreateAccount = findViewById(R.id.btnCreateAccount);

        ivTogglePassword.setOnClickListener(v ->
                togglePassword(etPassword, ivTogglePassword));

        ivToggleConfirm.setOnClickListener(v ->
                togglePassword(etConfirmPassword, ivToggleConfirm));

        btnCreateAccount.setOnClickListener(v -> {

            String username = etUsername.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();
            String confirmPassword = etConfirmPassword.getText().toString();

            if (username.isEmpty() || email.isEmpty()
                    || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this,
                        "Semua kolom harus diisi",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this,
                        "Format email tidak valid",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirmPassword)) {
                Toast.makeText(this,
                        "Konfirmasi password tidak cocok",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            btnCreateAccount.setEnabled(false);

            SupabaseAuth.register(email, password, username,
                    new SupabaseAuth.AuthCallback() {

                        @Override
                        public void onSuccess(org.json.JSONObject result) {

                            btnCreateAccount.setEnabled(true);

                            String accessToken = result.optString("access_token", "");
                            String refreshToken = result.optString("refresh_token", "");

                            // Jika Supabase memberikan token, langsung masuk Home
                            if (!accessToken.isEmpty() && !refreshToken.isEmpty()) {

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

                                // Jika token tidak diberikan, pengguna perlu Login
                                Toast.makeText(
                                        RegisterActivity.this,
                                        "Registrasi berhasil. Silakan konfirmasi email dan Login.",
                                        Toast.LENGTH_LONG
                                ).show();

                                Intent intent = new Intent(
                                        RegisterActivity.this,
                                        LoginActivity.class
                                );

                                intent.setFlags(
                                        Intent.FLAG_ACTIVITY_NEW_TASK |
                                                Intent.FLAG_ACTIVITY_CLEAR_TASK
                                );

                                startActivity(intent);
                                finish();
                            }
                        }


                        @Override
                        public void onError(String message) {
                            btnCreateAccount.setEnabled(true);

                            Toast.makeText(RegisterActivity.this,
                                    message,
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }

    private void togglePassword(EditText editText, ImageView icon) {

        boolean sedangTersembunyi =
                editText.getTransformationMethod()
                        instanceof PasswordTransformationMethod;

        if (sedangTersembunyi) {
            editText.setTransformationMethod(
                    HideReturnsTransformationMethod.getInstance());
            icon.setImageResource(R.drawable.ic_eye_off);
        } else {
            editText.setTransformationMethod(
                    PasswordTransformationMethod.getInstance());
            icon.setImageResource(R.drawable.ic_eye);
        }

        editText.setSelection(editText.getText().length());
    }
}
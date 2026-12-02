
package com.example.quincy.UI.QUINCY.LoginRegister;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quincy.R;
import com.example.quincy.data.supabase.SupabaseAuth;

public class ResetPasswordActivity extends AppCompatActivity {

    private EditText etNewPassword, etConfirmPassword;
    private Button btnResetPassword;

    private String accessToken;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnResetPassword = findViewById(R.id.btnResetPassword);

        // Ambil token dari link recovery
        accessToken = getAccessToken(getIntent().getData());

        if (accessToken == null || accessToken.isEmpty()) {
            Toast.makeText(this,
                    "Token reset password tidak ditemukan",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        btnResetPassword.setOnClickListener(v -> resetPassword());
    }

    private String getAccessToken(Uri uri) {
        if (uri == null) return null;

        // Coba ambil dari query parameter
        String token = uri.getQueryParameter("access_token");

        if (token != null && !token.isEmpty()) {
            return token;
        }

        // Coba ambil dari URL fragment (#access_token=...)
        String fragment = uri.getFragment();

        if (fragment != null) {
            Uri fragmentUri = Uri.parse(
                    "https://temporary.local/?" + fragment
            );

            token = fragmentUri.getQueryParameter("access_token");
        }

        return token;
    }

    private void resetPassword() {
        String newPassword = etNewPassword.getText().toString();
        String confirmPassword =
                etConfirmPassword.getText().toString();

        if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this,
                    "Semua kolom harus diisi",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (newPassword.length() < 6) {
            Toast.makeText(this,
                    "Password minimal 6 karakter",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            etConfirmPassword.setError("Password tidak sama");
            return;
        }

        btnResetPassword.setEnabled(false);

        SupabaseAuth.updatePassword(
                accessToken,
                newPassword,
                new SupabaseAuth.AuthCallback() {

                    @Override
                    public void onSuccess(org.json.JSONObject result) {
                        Toast.makeText(
                                ResetPasswordActivity.this,
                                "Password berhasil diperbarui. Silakan login.",
                                Toast.LENGTH_LONG
                        ).show();

                        Intent intent = new Intent(
                                ResetPasswordActivity.this,
                                LoginActivity.class
                        );

                        intent.setFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK |
                                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                        );

                        startActivity(intent);
                        finish();
                    }


                    @Override
                    public void onError(String message) {
                        btnResetPassword.setEnabled(true);

                        Toast.makeText(
                                ResetPasswordActivity.this,
                                message,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }
}

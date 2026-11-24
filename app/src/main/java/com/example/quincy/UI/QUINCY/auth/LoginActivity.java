
package com.example.quincy.UI.QUINCY.auth;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quincy.R;
import com.example.quincy.UI.QUINCY.Main.MainActivity;
import com.example.quincy.data.supabase.SupabaseAuth;
import com.example.quincy.data.supabase.SupabaseSession;

import org.json.JSONObject;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private TextView btnSignIn, btnGuest, tvCreateAccount;

    private boolean isLoading = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initViews();
        setupListeners();

        handleDeepLink(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleDeepLink(intent);
    }

    private void handleDeepLink(Intent intent) {

        if (intent == null || intent.getData() == null) {
            return;
        }

        Uri uri = intent.getData();

        if (!"quincy".equals(uri.getScheme())
                || !"auth".equals(uri.getHost())
                || !"/callback".equals(uri.getPath())) {
            return;
        }

        String accessToken = uri.getQueryParameter("access_token");
        String refreshToken = uri.getQueryParameter("refresh_token");

        // Supabase bisa mengirim token melalui URL fragment
        if (TextUtils.isEmpty(accessToken) && uri.getFragment() != null) {

            Uri fragmentUri = Uri.parse(
                    "https://quincy.local/?" + uri.getFragment()
            );

            accessToken = fragmentUri.getQueryParameter("access_token");
            refreshToken = fragmentUri.getQueryParameter("refresh_token");
        }

        if (!TextUtils.isEmpty(accessToken)
                && !TextUtils.isEmpty(refreshToken)) {

            try {
                JSONObject session = new JSONObject();
                session.put("access_token", accessToken);
                session.put("refresh_token", refreshToken);

                SupabaseSession.saveSession(this, session);

                Toast.makeText(
                        this,
                        "Email berhasil diverifikasi!",
                        Toast.LENGTH_LONG
                ).show();

                openMainActivity();

            } catch (Exception e) {
                Toast.makeText(
                        this,
                        "Gagal menyimpan sesi verifikasi.",
                        Toast.LENGTH_LONG
                ).show();
            }

        } else {
            Toast.makeText(
                    this,
                    "Verifikasi email diterima. Silakan login menggunakan akun Anda.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void initViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnSignIn = findViewById(R.id.btnSignIn);
        btnGuest = findViewById(R.id.btnGuest);
        tvCreateAccount = findViewById(R.id.tvCreateAccount);
    }

    private void setupListeners() {

        btnSignIn.setOnClickListener(v -> login());

        tvCreateAccount.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    RegisterActivity.class
            );
            startActivity(intent);
        });

        btnGuest.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    MainActivity.class
            );

            intent.putExtra("is_guest", true);

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });
    }

    private void login() {

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Masukkan email");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Format email tidak valid");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Masukkan password");
            etPassword.requestFocus();
            return;
        }

        if (isLoading) return;

        isLoading = true;
        btnSignIn.setEnabled(false);
        btnSignIn.setText("SIGNING IN...");

        SupabaseAuth.login(email, password,
                new SupabaseAuth.AuthCallback() {

                    @Override
                    public void onSuccess(JSONObject result) {

                        SupabaseSession.saveSession(
                                LoginActivity.this,
                                result
                        );

                        runOnUiThread(() -> {
                            isLoading = false;

                            Toast.makeText(
                                    LoginActivity.this,
                                    "Login berhasil!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            openMainActivity();
                        });
                    }

                    @Override
                    public void onError(String message) {

                        runOnUiThread(() -> {
                            isLoading = false;

                            btnSignIn.setEnabled(true);
                            btnSignIn.setText("SIGN IN");

                            Toast.makeText(
                                    LoginActivity.this,
                                    "Login gagal: " + message,
                                    Toast.LENGTH_LONG
                            ).show();
                        });
                    }
                });
    }

    private void openMainActivity() {

        Intent intent = new Intent(
                LoginActivity.this,
                MainActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}

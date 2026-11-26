package com.example.quincy.UI.QUINCY.Main;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quincy.R;
import com.example.quincy.data.supabase.SupabaseAuth;
import com.example.quincy.data.supabase.SupabaseSession;
import com.example.quincy.UI.QUINCY.LoginRegister.LoginActivity;

public class splash extends AppCompatActivity {

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        handler.postDelayed(this::checkSession, 3000);
    }

    private void checkSession() {

        if (isFinishing() || isDestroyed()) {
            return;
        }

        // Periksa apakah pengguna menggunakan Guest
        if (SupabaseSession.isGuestMode(this)) {
            openMain();
            return;
        }

        String refreshToken =
                SupabaseSession.getRefreshToken(this);

        if (refreshToken == null || refreshToken.trim().isEmpty()) {

            SupabaseSession.clearSession(this);
            openLogin();
            return;
        }

        // Perbarui session menggunakan refresh token
        SupabaseAuth.refreshSession(
                refreshToken,
                new SupabaseAuth.AuthCallback() {

                    @Override
                    public void onSuccess(
                            org.json.JSONObject result) {

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        SupabaseSession.saveSession(
                                splash.this,
                                result
                        );

                        openMain();
                    }

                    @Override
                    public void onError(String message) {

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        SupabaseSession.clearSession(
                                splash.this
                        );

                        Toast.makeText(
                                splash.this,
                                "Session berakhir. Silakan login kembali.",
                                Toast.LENGTH_LONG
                        ).show();

                        openLogin();
                    }
                }
        );
    }

    private void openMain() {

        Intent intent = new Intent(
                splash.this,
                MainActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private void openLogin() {

        Intent intent = new Intent(
                splash.this,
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
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
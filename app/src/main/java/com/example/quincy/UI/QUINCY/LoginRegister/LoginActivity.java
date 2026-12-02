package com.example.quincy.UI.QUINCY.LoginRegister;

import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quincy.R;
import com.example.quincy.data.supabase.SupabaseAuth;
import com.example.quincy.data.supabase.SupabaseSession;
import com.example.quincy.UI.QUINCY.Main.MainActivity;

import android.content.Intent;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);

        ImageView ivTogglePassword = findViewById(R.id.ivTogglePassword);

        TextView btnSignIn = findViewById(R.id.btnSignIn);
        TextView btnGuest = findViewById(R.id.btnGuest);
        TextView tvCreateAccount = findViewById(R.id.tvCreateAccount);

        // Toggle password
        ivTogglePassword.setOnClickListener(v ->
                togglePassword(etPassword, ivTogglePassword));

        // Navigasi ke Register
        tvCreateAccount.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    RegisterActivity.class
            );
            startActivity(intent);
        });

        // LOGIN
        btnSignIn.setOnClickListener(v -> {

            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this,
                        "Email dan password harus diisi",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this,
                        "Format email tidak valid",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            btnSignIn.setEnabled(false);

            SupabaseAuth.login(email, password,
                    new SupabaseAuth.AuthCallback() {

                        @Override
                        public void onSuccess(org.json.JSONObject result) {

                            btnSignIn.setEnabled(true);

                            SupabaseSession.saveSession(
                                    LoginActivity.this,
                                    result
                            );

                            Toast.makeText(LoginActivity.this,
                                    "Login berhasil",
                                    Toast.LENGTH_SHORT).show();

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

                        @Override
                        public void onError(String message) {

                            btnSignIn.setEnabled(true);

                            Toast.makeText(LoginActivity.this,
                                    message,
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });

// GUEST MODE
        btnGuest.setOnClickListener(v -> {

            SupabaseSession.clearSession(LoginActivity.this);

            SupabaseSession.setGuestMode(
                    LoginActivity.this,
                    true
            );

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
        });
    }

    // Toggle password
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
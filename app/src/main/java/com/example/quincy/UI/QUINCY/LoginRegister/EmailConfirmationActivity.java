package com.example.quincy.UI.QUINCY.LoginRegister;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EmailConfirmationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Uri data = getIntent().getData();

        if (data == null ||
                !"quincy".equals(data.getScheme()) ||
                !"auth".equals(data.getHost()) ||
                !"/confirm".equals(data.getPath())) {

            Toast.makeText(this,
                    "Link konfirmasi tidak valid",
                    Toast.LENGTH_LONG).show();

            finish();
            return;
        }

        Toast.makeText(this,
                "Email berhasil dikonfirmasi. Silakan login.",
                Toast.LENGTH_LONG).show();

        Intent intent = new Intent(
                this,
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

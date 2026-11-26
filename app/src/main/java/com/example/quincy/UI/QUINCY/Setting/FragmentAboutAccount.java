
package com.example.quincy.UI.QUINCY.Setting;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.quincy.R;
import com.example.quincy.UI.QUINCY.LoginRegister.LoginActivity;
import com.example.quincy.data.supabase.SupabaseSession;

public class FragmentAboutAccount extends Fragment {

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_about_account,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        // Tombol kembali
        view.findViewById(R.id.btnBack).setOnClickListener(v ->
                requireActivity()
                        .getSupportFragmentManager()
                        .popBackStack()
        );

        // Tombol Logout
        View btnLogout = view.findViewById(R.id.btnLogout);

        btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void showLogoutDialog() {

        new AlertDialog.Builder(requireContext())
                .setTitle("Yakin ingin Logout dari akun?")
                .setMessage(
                        "History dan Favorite kamu tidak akan terlihat " +
                                "setelah Logout. Namun, seluruh data tetap tersimpan " +
                                "di akun dan akan muncul kembali ketika kamu Login " +
                                "menggunakan akun yang sama."
                )
                .setNegativeButton("Batal", (dialog, which) -> {
                    dialog.dismiss();
                })
                .setPositiveButton("Logout", (dialog, which) -> {

                    // Hapus sesi lokal
                    SupabaseSession.clearSession(requireContext());

                    // Kembali ke LoginActivity dan hapus halaman sebelumnya
                    Intent intent = new Intent(
                            requireActivity(),
                            LoginActivity.class
                    );

                    intent.setFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK |
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                    );

                    startActivity(intent);
                })
                .show();
    }
}

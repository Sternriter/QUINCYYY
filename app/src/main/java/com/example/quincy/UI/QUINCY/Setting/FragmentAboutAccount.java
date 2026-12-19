
package com.example.quincy.UI.QUINCY.Setting;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.Gravity;
import android.widget.TextView;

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

        // Tampilkan informasi akun
        String username = SupabaseSession.getUsername(requireContext());
        String email = SupabaseSession.getUserEmail(requireContext());

        android.widget.TextView tvUsername =
                view.findViewById(R.id.tvUsernameValue);

        android.widget.TextView tvEmail =
                view.findViewById(R.id.tvEmailValue);

        tvUsername.setText(
                username.isEmpty() ? "-" : username
        );

        tvEmail.setText(
                email == null || email.isEmpty() ? "-" : email
        );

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

        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_logout, null);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create();

        TextView btnCancel =
                dialogView.findViewById(R.id.btnCancelLogout);

        TextView btnConfirm =
                dialogView.findViewById(R.id.btnConfirmLogout);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {

            SupabaseSession.clearSession(requireContext());

            Intent intent = new Intent(
                    requireActivity(),
                    LoginActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            dialog.dismiss();
        });

        dialog.show();

        Window window = dialog.getWindow();

        if (window != null) {
            window.setBackgroundDrawableResource(
                    android.R.color.transparent
            );

            window.setLayout(
                    (int) (320 * getResources()
                            .getDisplayMetrics().density),
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );

            window.setGravity(Gravity.CENTER);
        }
    }

}

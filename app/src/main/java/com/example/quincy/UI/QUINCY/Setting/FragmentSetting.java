package com.example.quincy.UI.QUINCY.Setting;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.quincy.R;
import com.example.quincy.UI.QUINCY.LoginRegister.LoginActivity;
import com.example.quincy.data.supabase.SupabaseSession;

public class FragmentSetting extends Fragment {

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_setting,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        View menuTentangQuincy =
                view.findViewById(R.id.menuTentangQuincy);

        View menuTentangAkun =
                view.findViewById(R.id.menuTentangAkun);

        View menuLoginRegister =
                view.findViewById(R.id.menuLoginRegister);

        // Periksa status login
        boolean isLoggedIn =
                SupabaseSession.isLoggedIn(requireContext());

        // Tampilkan menu sesuai status pengguna
        if (isLoggedIn) {
            menuTentangAkun.setVisibility(View.VISIBLE);
            menuLoginRegister.setVisibility(View.GONE);
        } else {
            menuTentangAkun.setVisibility(View.GONE);
            menuLoginRegister.setVisibility(View.VISIBLE);
        }

        // Tentang Quincy
        menuTentangQuincy.setOnClickListener(v ->
                openFragment(new FragmentAboutQuincy()));

        // Tentang Akun
        menuTentangAkun.setOnClickListener(v ->
                openFragment(new FragmentAboutAccount()));

        // Login / Register
        menuLoginRegister.setOnClickListener(v -> {

            Intent intent = new Intent(
                    requireActivity(),
                    LoginActivity.class
            );

            startActivity(intent);
        });
    }

    private void openFragment(Fragment fragment) {

        requireActivity()
                .getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }
}
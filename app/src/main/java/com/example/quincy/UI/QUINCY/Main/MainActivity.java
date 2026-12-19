
package com.example.quincy.UI.QUINCY.Main;

import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.example.quincy.R;
import com.example.quincy.UI.QUINCY.Favorite.FragmentFavorite;
import com.example.quincy.UI.QUINCY.History.FragmentHistory;
import com.example.quincy.UI.QUINCY.Home.FragmentHome;
import com.example.quincy.UI.QUINCY.Search.FragmentSearch;
import com.example.quincy.UI.QUINCY.Setting.FragmentSetting;
import com.example.quincy.viewmodel.MangaViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {

    private MangaViewModel mangaViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // System Bar hitam
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);
        getWindow().getDecorView().setSystemUiVisibility(0);

        setContentView(R.layout.activity_main);

        mangaViewModel = new ViewModelProvider(this)
                .get(MangaViewModel.class);

        BottomNavigationView bottomNavigationView =
                findViewById(R.id.bottomNavigation);

        // Home saat pertama kali membuka Quincy
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new FragmentHome())
                    .commit();
        }

        // Listener navigation bar
        bottomNavigationView.setOnItemSelectedListener(
                new NavigationBarView.OnItemSelectedListener() {

                    @Override
                    public boolean onNavigationItemSelected(
                            @NonNull MenuItem item) {

                        Fragment selectedFragment = null;
                        int itemId = item.getItemId();

                        if (itemId == R.id.nav_home) {

                            // Reset filter ketika kembali ke Home
                            mangaViewModel.clearFilters();

                            selectedFragment = new FragmentHome();

                        } else if (itemId == R.id.nav_search) {

                            selectedFragment = new FragmentSearch();

                        } else if (itemId == R.id.nav_favorite) {

                            selectedFragment = new FragmentFavorite();

                        } else if (itemId == R.id.nav_history) {

                            selectedFragment = new FragmentHistory();

                        } else if (itemId == R.id.nav_settings) {

                            selectedFragment = new FragmentSetting();
                        }

                        if (selectedFragment != null) {

                            // Bersihkan back stack fragment sebelumnya
                            getSupportFragmentManager()
                                    .popBackStackImmediate(
                                            null,
                                            FragmentManager.POP_BACK_STACK_INCLUSIVE
                                    );

                            // Tampilkan fragment tujuan
                            getSupportFragmentManager()
                                    .beginTransaction()
                                    .replace(
                                            R.id.fragment_container,
                                            selectedFragment
                                    )
                                    .commit();

                            return true;
                        }

                        return false;
                    }
                });
    }
}

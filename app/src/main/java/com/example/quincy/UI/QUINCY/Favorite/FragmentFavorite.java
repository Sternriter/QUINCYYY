
package com.example.quincy.UI.QUINCY.Favorite;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quincy.R;
import com.example.quincy.UI.QUINCY.Adapter.MangaAdapter;
import com.example.quincy.UI.QUINCY.Main.MangaDetailActivity;
import com.example.quincy.data.model.MangaModel;
import com.example.quincy.data.supabase.SupabaseSession;
import com.example.quincy.viewmodel.MangaViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class FragmentFavorite extends Fragment {

    private RecyclerView rvFavorite;
    private View layoutEmpty;

    private Button btnManageFavorite;
    private Button btnCancelSelection;

    private MangaAdapter adapter;
    private MangaViewModel mangaViewModel;

    private FavoriteDataManager favoriteDataManager;
    private FavoriteDeleteManager favoriteDeleteManager;

    private boolean isDeleting = false;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(
                R.layout.fragment_favorite,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        rvFavorite = view.findViewById(R.id.rvFavorite);
        layoutEmpty = view.findViewById(R.id.layoutEmpty);

        btnManageFavorite = view.findViewById(R.id.btnManageFavorite);
        btnCancelSelection = view.findViewById(R.id.btnCancelSelection);

        mangaViewModel = new ViewModelProvider(this)
                .get(MangaViewModel.class);

        favoriteDataManager = new FavoriteDataManager();
        favoriteDeleteManager = new FavoriteDeleteManager();

        // Card horizontal, daftar tersusun ke bawah.
        rvFavorite.setLayoutManager(
                new LinearLayoutManager(
                        requireContext(),
                        LinearLayoutManager.VERTICAL,
                        false
                )
        );

        adapter = new MangaAdapter(
                new ArrayList<>(),
                this::openMangaDetail,
                "search"
        );

        rvFavorite.setAdapter(adapter);

        setupFavoriteButtons();
    }

    private void setupFavoriteButtons() {

        btnManageFavorite.setOnClickListener(v -> {

            if (isDeleting) return;

            if (!adapter.isSelectionMode()) {

                adapter.setSelectionMode(true);
                updateSelectionUI(true);

            } else {

                Set<String> selectedIds =
                        adapter.getSelectedMangaIds();

                if (selectedIds.isEmpty()) {

                    Toast.makeText(
                            requireContext(),
                            "Pilih minimal satu manga terlebih dahulu",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                showMultipleDeleteConfirmation(selectedIds);
            }
        });

        btnCancelSelection.setOnClickListener(v -> {

            if (isDeleting) return;

            adapter.setSelectionMode(false);
            updateSelectionUI(false);
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadFavorites();
    }

    private void updateSelectionUI(boolean selectionMode) {

        if (!isAdded()) return;

        if (selectionMode) {

            btnManageFavorite.setText("Hapus");
            btnCancelSelection.setVisibility(View.VISIBLE);

        } else {

            btnManageFavorite.setText("Pilih");
            btnCancelSelection.setVisibility(View.GONE);
        }
    }

    private void showMultipleDeleteConfirmation(
            Set<String> selectedIds
    ) {
        if (!isAdded()) return;

        int total = selectedIds.size();

        new AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Hapus")
                .setMessage(
                        "Apakah anda yakin ingin menghapus " +
                                total +
                                " manga ini dari favorit?"
                )
                .setPositiveButton("Iya", (dialog, which) -> {

                    List<String> ids =
                            new ArrayList<>(selectedIds);

                    isDeleting = true;

                    btnManageFavorite.setEnabled(false);
                    btnCancelSelection.setEnabled(false);

                    favoriteDeleteManager.deleteSelectedFavorites(
                            requireContext(),
                            ids,
                            (successCount, errors) -> {

                                if (!isAdded()) return;

                                isDeleting = false;

                                btnManageFavorite.setEnabled(true);
                                btnCancelSelection.setEnabled(true);

                                adapter.setSelectionMode(false);
                                updateSelectionUI(false);

                                loadFavorites();

                                if (errors.isEmpty()) {

                                    Toast.makeText(
                                            requireContext(),
                                            successCount +
                                                    " favorit berhasil dihapus",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                } else {

                                    Toast.makeText(
                                            requireContext(),
                                            successCount +
                                                    " favorit berhasil dihapus, " +
                                                    errors.size() +
                                                    " gagal",
                                            Toast.LENGTH_LONG
                                    ).show();
                                }
                            }
                    );
                })
                .setNegativeButton("Tidak", (dialog, which) -> {
                    // Checkbox tetap terpilih.
                })
                .show();
    }

    private void loadFavorites() {

        if (!isAdded() || isDeleting) return;

        showLoading();

        favoriteDataManager.loadFavorites(
                requireContext(),
                getViewLifecycleOwner(),
                mangaViewModel,
                new FavoriteDataManager.FavoriteDataCallback() {

                    @Override
                    public void onSuccess(List<MangaModel> favorites) {

                        if (!isAdded()) return;

                        showFavorites(favorites);
                    }

                    @Override
                    public void onError(String message) {

                        if (!isAdded()) return;

                        showEmpty();

                        Toast.makeText(
                                requireContext(),
                                "Gagal mengambil favorit: " + message,
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    private void showFavorites(List<MangaModel> favorites) {

        if (!isAdded()) return;

        if (favorites == null || favorites.isEmpty()) {
            showEmpty();
            return;
        }

        adapter.setMangaList(favorites);

        rvFavorite.setVisibility(View.VISIBLE);
        layoutEmpty.setVisibility(View.GONE);
    }

    private void showEmpty() {

        if (!isAdded()) return;

        if (adapter != null) {
            adapter.setMangaList(new ArrayList<>());
        }

        rvFavorite.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.VISIBLE);
    }

    private void showLoading() {

        rvFavorite.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.GONE);
    }

    private void openMangaDetail(MangaModel manga) {

        if (manga == null || manga.getMangaId() == null) {
            return;
        }

        // Jangan membuka detail ketika sedang memilih manga.
        if (adapter != null && adapter.isSelectionMode()) {
            return;
        }

        Intent intent = new Intent(
                requireContext(),
                MangaDetailActivity.class
        );

        intent.putExtra("MANGA_ID", manga.getMangaId());

        startActivity(intent);
    }
}


package com.example.quincy.UI.QUINCY.History;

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
import com.example.quincy.Reader.ReaderActivity;
import com.example.quincy.UI.QUINCY.Adapter.MangaAdapter;
import com.example.quincy.data.model.MangaModel;
import com.example.quincy.data.supabase.HistoryRepository;
import com.example.quincy.data.supabase.SupabaseSession;
import com.example.quincy.viewmodel.MangaViewModel;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class FragmentHistory extends Fragment {

    private RecyclerView rvHistory;
    private LinearLayout layoutEmpty;

    private Button btnManageHistory;
    private Button btnCancelSelection;

    private MangaAdapter mangaAdapter;
    private MangaViewModel mangaViewModel;

    private HistoryDataManager historyDataManager;
    private HistoryDeleteManager historyDeleteManager;

    private boolean isDeleting = false;

    private final List<MangaModel> mangaList = new ArrayList<>();

    private final Map<String, HistoryRepository.HistoryItem>
            historyByMangaId = new LinkedHashMap<>();

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(
                R.layout.fragment_history,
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

        rvHistory = view.findViewById(R.id.rvHistory);
        layoutEmpty = view.findViewById(R.id.layoutEmpty);

        btnManageHistory = view.findViewById(R.id.btnManageHistory);
        btnCancelSelection = view.findViewById(R.id.btnCancelSelection);

        mangaViewModel = new ViewModelProvider(this)
                .get(MangaViewModel.class);

        historyDataManager = new HistoryDataManager();
        historyDeleteManager = new HistoryDeleteManager();

        // Card horizontal, tetapi daftar tersusun ke bawah.
        rvHistory.setLayoutManager(
                new LinearLayoutManager(
                        requireContext(),
                        LinearLayoutManager.VERTICAL,
                        false
                )
        );

        mangaAdapter = new MangaAdapter(
                mangaList,
                manga -> {

                    if (mangaAdapter.isSelectionMode()) {
                        return;
                    }

                    HistoryRepository.HistoryItem historyItem =
                            historyByMangaId.get(manga.getMangaId());

                    if (historyItem == null ||
                            historyItem.chapterId == null ||
                            historyItem.chapterId.trim().isEmpty()) {

                        Toast.makeText(
                                requireContext(),
                                "Riwayat chapter tidak ditemukan",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    Intent intent = new Intent(
                            requireContext(),
                            ReaderActivity.class
                    );

                    intent.putExtra(
                            "CHAPTER_ID",
                            historyItem.chapterId
                    );

                    startActivity(intent);
                },
                "search"
        );

        rvHistory.setAdapter(mangaAdapter);

        setupHistoryButtons();
    }

    private void setupHistoryButtons() {

        // Tombol Pilih / Hapus.
        btnManageHistory.setOnClickListener(v -> {

            if (isDeleting) return;

            if (!mangaAdapter.isSelectionMode()) {

                mangaAdapter.setSelectionMode(true);
                updateSelectionUI(true);

            } else {

                Set<String> selectedIds =
                        mangaAdapter.getSelectedMangaIds();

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

        // Tombol Batal.
        btnCancelSelection.setOnClickListener(v -> {

            if (isDeleting) return;

            mangaAdapter.setSelectionMode(false);
            updateSelectionUI(false);
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadHistory();
    }

    private void updateSelectionUI(boolean selectionMode) {

        if (!isAdded()) return;

        if (selectionMode) {

            btnManageHistory.setText("Hapus");
            btnCancelSelection.setVisibility(View.VISIBLE);

        } else {

            btnManageHistory.setText("Pilih");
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
                                " manga ini dari history?"
                )
                .setPositiveButton("Iya", (dialog, which) -> {

                    List<String> ids =
                            new ArrayList<>(selectedIds);

                    isDeleting = true;

                    btnManageHistory.setEnabled(false);
                    btnCancelSelection.setEnabled(false);

                    historyDeleteManager.deleteSelectedHistory(
                            requireContext(),
                            ids,
                            (successCount, errors) -> {

                                if (!isAdded()) return;

                                isDeleting = false;

                                btnManageHistory.setEnabled(true);
                                btnCancelSelection.setEnabled(true);

                                mangaAdapter.setSelectionMode(false);
                                updateSelectionUI(false);

                                loadHistory();

                                if (errors.isEmpty()) {

                                    Toast.makeText(
                                            requireContext(),
                                            successCount +
                                                    " riwayat berhasil dihapus",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                } else {

                                    Toast.makeText(
                                            requireContext(),
                                            successCount +
                                                    " riwayat berhasil dihapus, " +
                                                    errors.size() +
                                                    " gagal",
                                            Toast.LENGTH_LONG
                                    ).show();
                                }
                            }
                    );
                })
                .setNegativeButton("Tidak", (dialog, which) -> {
                    // Pilihan checkbox tetap dipertahankan.
                })
                .show();
    }

    private void loadHistory() {

        if (!isAdded() || isDeleting) return;

        rvHistory.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.GONE);

        historyDataManager.loadHistory(
                requireContext(),
                getViewLifecycleOwner(),
                mangaViewModel,
                new HistoryDataManager.HistoryDataCallback() {

                    @Override
                    public void onSuccess(
                            List<MangaModel> result,
                            Map<String, HistoryRepository.HistoryItem> historyMap
                    ) {
                        if (!isAdded()) return;

                        historyByMangaId.clear();
                        historyByMangaId.putAll(historyMap);

                        updateHistoryList(result);
                    }

                    @Override
                    public void onError(String message) {

                        if (!isAdded()) return;

                        historyByMangaId.clear();
                        mangaList.clear();
                        mangaAdapter.setMangaList(mangaList);

                        showEmpty();

                        Toast.makeText(
                                requireContext(),
                                "Gagal mengambil history: " + message,
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    private void updateHistoryList(List<MangaModel> result) {

        if (!isAdded()) return;

        mangaList.clear();
        mangaList.addAll(result);

        mangaAdapter.setMangaList(mangaList);

        if (mangaList.isEmpty()) {

            showEmpty();

        } else {

            layoutEmpty.setVisibility(View.GONE);
            rvHistory.setVisibility(View.VISIBLE);
        }
    }

    private void showEmpty() {

        if (!isAdded()) return;

        rvHistory.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.VISIBLE);
    }
}

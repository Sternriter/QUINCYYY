package com.example.quincy.UI.QUINCY.Search;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.*;
import android.view.*;
import android.widget.*;

import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.*;

import com.example.quincy.R;
import com.example.quincy.UI.QUINCY.Adapter.MangaAdapter;
import com.example.quincy.UI.QUINCY.Main.MangaDetailActivity;
import com.example.quincy.data.model.MangaModel;
import com.example.quincy.viewmodel.MangaViewModel;

import java.util.ArrayList;

public class FragmentSearch extends Fragment {

    private static final int LIMIT = 20;
    private static final int FILTER_LIMIT = 100;

    private EditText etSearch;
    private TextView tvJumlahHasil;
    private MangaAdapter adapter;
    private MangaViewModel viewModel;
    private LinearLayoutManager manager;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    private int offset = 0;
    private int requestId = 0;
    private boolean loading = false;
    private boolean lastPage = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(MangaViewModel.class);

        etSearch = view.findViewById(R.id.etSearch);
        tvJumlahHasil = view.findViewById(R.id.tvJumlahHasil);

        ImageView clear = view.findViewById(R.id.btnClear);
        ImageView genre = view.findViewById(R.id.ivGenreLogo);
        RecyclerView recycler = view.findViewById(R.id.rvSearch);

        // adapter search
        adapter = new MangaAdapter(
                new ArrayList<>(),
                this::openDetail,
                "search"
        );

        manager = new LinearLayoutManager(requireContext());
        recycler.setLayoutManager(manager);
        recycler.setAdapter(adapter);

        // buka filter genre
        genre.setOnClickListener(v ->
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new SearchGenreFragment())
                        .addToBackStack(null)
                        .commit()
        );

        // clear
        clear.setOnClickListener(v -> etSearch.setText(""));

        // search
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {}

            @Override
            public void onTextChanged(CharSequence s, int st, int b, int c) {}

            @Override
            public void afterTextChanged(Editable e) {
                if (searchRunnable != null)
                    handler.removeCallbacks(searchRunnable);

                String q = e.toString().trim();

                if (q.isEmpty() && !viewModel.hasActiveFilter()) {
                    requestId++;
                    offset = 0;
                    loading = false;
                    lastPage = false;
                    adapter.setMangaList(new ArrayList<>());
                    tvJumlahHasil.setText("Total: 0");
                    return;
                }

                searchRunnable = () -> startSearch(q);
                handler.postDelayed(searchRunnable, 400);
            }
        });

        // infinite scroll
        recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                if (dy <= 0 || loading || lastPage) return;

                int last = manager.findLastVisibleItemPosition();

                if (last >= adapter.getItemCount() - 5)
                    loadNext(etSearch.getText().toString().trim());
            }
        });

        // kalau filter aktif
        if (viewModel.hasActiveFilter())
            startSearch(etSearch.getText().toString().trim());
    }

    // buka detail
    private void openDetail(MangaModel manga) {
        if (manga == null || manga.getMangaId() == null) return;

        Intent intent = new Intent(requireContext(), MangaDetailActivity.class);
        intent.putExtra("MANGA_ID", manga.getMangaId());
        startActivity(intent);
    }

    // mulai search
    private void startSearch(String query) {
        requestId++;
        offset = 0;
        loading = false;
        lastPage = false;
        adapter.setMangaList(new ArrayList<>());
        loadNext(query);
    }

    // ambil data berikutnya
    private void loadNext(String query) {
        if (loading || lastPage) return;

        loading = true;

        int current = requestId;
        String q = query.isEmpty() ? null : query;

        viewModel.searchManga(q, LIMIT, offset)
                .observe(getViewLifecycleOwner(), page -> {

                    if (current != requestId) return;

                    loading = false;

                    if (page == null || page.getData() == null ||
                            page.getData().isEmpty()) {

                        lastPage = page == null || !page.hasNext();
                        updateTotal();

                        // kalau filter masih punya halaman
                        if (page != null && page.hasNext()) {
                            offset += viewModel.hasActiveFilter()
                                    ? FILTER_LIMIT : LIMIT;
                            loadNext(query);
                        } else {
                            lastPage = true;
                        }
                        return;
                    }

                    adapter.addMangaList(page.getData());

                    // status aktif = request 100
                    offset += viewModel.hasActiveFilter()
                            ? FILTER_LIMIT : LIMIT;

                    lastPage = !page.hasNext();
                    updateTotal();
                });
    }

    private void updateTotal() {
        tvJumlahHasil.setText("Total: " + adapter.getItemCount());
    }

    @Override
    public void onDestroyView() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroyView();
    }
}
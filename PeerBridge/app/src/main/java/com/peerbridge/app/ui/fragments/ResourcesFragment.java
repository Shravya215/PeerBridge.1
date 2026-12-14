package com.peerbridge.app.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.peerbridge.app.R;
import com.peerbridge.app.data.DatabaseHelper;
import com.peerbridge.app.data.SessionManager;
import com.peerbridge.app.model.Resource;
import com.peerbridge.app.ui.AddResourceActivity;
import com.peerbridge.app.ui.ResourceActions;
import com.peerbridge.app.ui.adapters.ResourceAdapter;

import java.util.List;

/** Peer-to-peer resource library: browse, search, filter, request and share study material. */
public class ResourcesFragment extends Fragment {

    private static final String ARG_QUERY = "query";

    private ResourceAdapter adapter;
    private EditText etSearch;
    private TextView tvEmpty, tvCount;
    private String selectedType;

    public static ResourcesFragment newInstance(@Nullable String query) {
        ResourcesFragment f = new ResourcesFragment();
        Bundle args = new Bundle();
        args.putString(ARG_QUERY, query);
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_resources, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        etSearch = view.findViewById(R.id.etSearch);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        tvCount = view.findViewById(R.id.tvCount);

        String user = new SessionManager(requireContext()).getUser();
        adapter = new ResourceAdapter(user, new ResourceActions(requireContext(), this::load));
        RecyclerView rv = view.findViewById(R.id.rvResources);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        ChipGroup chips = view.findViewById(R.id.chipTypes);
        addChip(chips, "All", null, true);
        for (String type : Resource.TYPES) {
            addChip(chips, type, type, false);
        }

        String query = getArguments() != null ? getArguments().getString(ARG_QUERY) : null;
        if (query != null) etSearch.setText(query);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                load();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        view.findViewById(R.id.fabAdd).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddResourceActivity.class)));
    }

    private void addChip(ChipGroup group, String label, @Nullable String type, boolean checked) {
        Chip chip = new Chip(requireContext());
        chip.setText(label);
        chip.setCheckable(true);
        chip.setCheckedIconVisible(false);
        chip.setChecked(checked);
        chip.setOnClickListener(v -> {
            selectedType = type;
            load();
        });
        group.addView(chip);
    }

    @Override
    public void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        List<Resource> list = DatabaseHelper.getInstance(requireContext())
                .getResources(etSearch.getText().toString(), selectedType);
        adapter.submit(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        tvCount.setText(list.size() + (list.size() == 1 ? " resource" : " resources") + " shared by peers");
    }
}

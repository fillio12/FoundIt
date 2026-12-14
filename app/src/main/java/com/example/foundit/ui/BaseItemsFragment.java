package com.example.foundit.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.foundit.adapter.ItemAdapter;
import com.example.foundit.database.DatabaseHelper;
import com.example.foundit.databinding.FragmentItemsBinding;
import com.example.foundit.model.FilterState;

import java.util.ArrayList;

public abstract class BaseItemsFragment extends Fragment {
    protected abstract String getStatusFilter();

    private FragmentItemsBinding binding;
    private DatabaseHelper db;
    private ItemAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentItemsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = new DatabaseHelper(requireContext());
        adapter = new ItemAdapter(new ArrayList<>(), item -> {
            Intent intent = new Intent(requireContext(), DetailsActivity.class);
            intent.putExtra("item_id", item.getId());
            startActivity(intent);
        });
        binding.recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recycler.setAdapter(adapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }


    public void refresh() {
        if (adapter == null || db == null) return;
        adapter.setItems(db.searchItems(getStatusFilter(),
                FilterState.query, FilterState.category,
                FilterState.location, FilterState.dateFrom, FilterState.dateTo));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
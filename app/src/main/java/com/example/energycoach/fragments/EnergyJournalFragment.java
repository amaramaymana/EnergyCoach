package com.example.energycoach.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.energycoach.R;
import com.example.energycoach.adapters.EnergyLogAdapter;
import com.example.energycoach.databinding.FragmentEnergyJournalBinding;
import com.example.energycoach.entities.EnergyLog;
import com.example.energycoach.viewmodels.EnergyLogViewModel;

public class EnergyJournalFragment extends Fragment {

    private FragmentEnergyJournalBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEnergyJournalBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        EnergyLogViewModel viewModel = new ViewModelProvider(this).get(EnergyLogViewModel.class);

        EnergyLogAdapter adapter = new EnergyLogAdapter(new EnergyLogAdapter.Listener() {
            @Override
            public void onLogClick(EnergyLog log) {
                Bundle args = new Bundle();
                args.putLong("logId", log.getId());
                NavHostFragment.findNavController(EnergyJournalFragment.this)
                        .navigate(R.id.action_journal_to_logForm, args);
            }
        });
        binding.recyclerLogs.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerLogs.setAdapter(adapter);

        viewModel.getLogs().observe(getViewLifecycleOwner(), logs -> {
            adapter.submitList(logs);
            boolean empty = logs == null || logs.isEmpty();
            binding.layoutLogsEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        });

        binding.fabAddLog.setOnClickListener(v ->
                NavHostFragment.findNavController(EnergyJournalFragment.this)
                        .navigate(R.id.action_journal_to_logForm));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding.recyclerLogs.setAdapter(null);
        binding = null;
    }
}
package com.example.energycoach.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.energycoach.R;
import com.example.energycoach.adapters.RecommendationAdapter;
import com.example.energycoach.databinding.FragmentRecommendationsBinding;
import com.example.energycoach.models.RecommendationWithTask;
import com.example.energycoach.viewmodels.RecommendationViewModel;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.util.Calendar;

public class RecommendationsFragment extends Fragment {

    private FragmentRecommendationsBinding binding;
    private RecommendationViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRecommendationsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(RecommendationViewModel.class);

        RecommendationAdapter adapter = new RecommendationAdapter(
                new RecommendationAdapter.Listener() {
                    @Override
                    public void onAccept(RecommendationWithTask item) {
                        viewModel.accept(item.recommendation.getId());
                    }

                    @Override
                    public void onModify(RecommendationWithTask item) {
                        showTimePicker(item);
                    }

                    @Override
                    public void onRefuse(RecommendationWithTask item) {
                        viewModel.refuse(item.recommendation.getId());
                    }
                });
        binding.recyclerReco.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerReco.setAdapter(adapter);

        viewModel.getProposals().observe(getViewLifecycleOwner(), proposals -> {
            adapter.submitList(proposals);
            boolean empty = proposals == null || proposals.isEmpty();
            binding.layoutRecoEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        });

        viewModel.getMessage().observe(getViewLifecycleOwner(), messageRes -> {
            if (messageRes != null) {
                Toast.makeText(requireContext(), messageRes, Toast.LENGTH_SHORT).show();
                viewModel.clearMessage();
            }
        });
    }

    private void showTimePicker(RecommendationWithTask item) {
        final long recommendationId = item.recommendation.getId();
        Calendar current = Calendar.getInstance();
        current.setTimeInMillis(item.recommendation.getSuggestedStart());

        final MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(current.get(Calendar.HOUR_OF_DAY))
                .setMinute(current.get(Calendar.MINUTE))
                .setTitleText(R.string.reco_modify_title)
                .build();
        picker.addOnPositiveButtonClickListener(v ->
                viewModel.reschedule(recommendationId, picker.getHour() * 60 + picker.getMinute()));
        picker.show(getChildFragmentManager(), "reco_time_picker");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding.recyclerReco.setAdapter(null);
        binding = null;
    }
}
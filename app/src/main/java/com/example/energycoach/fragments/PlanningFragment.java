package com.example.energycoach.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.energycoach.R;
import com.example.energycoach.adapters.ProposalAdapter;
import com.example.energycoach.databinding.FragmentPlanningBinding;
import com.example.energycoach.ml.MlResult;
import com.example.energycoach.planning.EnergyState;
import com.example.energycoach.planning.PlanningResult;
import com.example.energycoach.planning.UnplacedTask;
import com.example.energycoach.utils.DateHelper;
import com.example.energycoach.viewmodels.MlViewModel;
import com.example.energycoach.viewmodels.PlanningViewModel;

import java.util.Locale;

public class PlanningFragment extends Fragment {

    private FragmentPlanningBinding binding;
    private PlanningViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPlanningBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(PlanningViewModel.class);

        // ----- Propositions en attente -----
        ProposalAdapter adapter = new ProposalAdapter();
        binding.recyclerProposals.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerProposals.setAdapter(adapter);

        viewModel.getProposals().observe(getViewLifecycleOwner(), proposals -> {
            adapter.submitList(proposals);
            boolean empty = proposals == null || proposals.isEmpty();
            binding.textProposalsEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        });

        // ----- Génération du planning -----
        viewModel.getLastResult().observe(getViewLifecycleOwner(), this::showResult);

        viewModel.getLoading().observe(getViewLifecycleOwner(), loading ->
                binding.buttonGenerate.setEnabled(!Boolean.TRUE.equals(loading)));

        viewModel.getError().observe(getViewLifecycleOwner(), message -> {
            if (message != null) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                viewModel.clearError();
            }
        });

        binding.buttonGenerate.setOnClickListener(v -> viewModel.generate());

        binding.buttonReviewProposals.setOnClickListener(v ->
                NavHostFragment.findNavController(PlanningFragment.this)
                        .navigate(R.id.action_planning_to_recommendations));

        // ----- Estimation d'énergie (machine learning) -----
        MlViewModel mlViewModel = new ViewModelProvider(this).get(MlViewModel.class);
        mlViewModel.getResult().observe(getViewLifecycleOwner(), this::showMlResult);
        mlViewModel.getLoading().observe(getViewLifecycleOwner(), loading -> {
            boolean busy = Boolean.TRUE.equals(loading);
            binding.buttonMlEstimate.setEnabled(!busy);
            if (busy) {
                binding.textMlResult.setText(R.string.ml_loading);
            }
        });
        binding.buttonMlEstimate.setOnClickListener(v -> mlViewModel.estimate());
    }

    private void showResult(PlanningResult result) {
        if (binding == null) {
            return;
        }
        if (result == null) {
            binding.textPlanningSummary.setText(R.string.planning_intro);
            return;
        }

        StringBuilder text = new StringBuilder();
        text.append(getString(R.string.planning_day, DateHelper.formatDate(result.getDayStart())));
        text.append('\n');

        if (result.getPlaced().isEmpty() && result.getUnplaced().isEmpty()) {
            text.append(getString(R.string.planning_no_tasks));
        } else {
            text.append(getString(R.string.planning_placed_count, result.getPlaced().size()));
        }

        EnergyState state = result.getState();
        text.append("\n\n");
        switch (state.getStatus()) {
            case OK:
                text.append(getString(R.string.planning_energy_used,
                        state.getEnergy(), state.getFatigue()));
                break;
            case STALE:
                text.append(getString(R.string.planning_stale_journal));
                break;
            default:
                text.append(getString(R.string.planning_no_journal));
                break;
        }

        if (!result.getUnplaced().isEmpty()) {
            text.append("\n\n").append(getString(R.string.planning_unplaced_title));
            for (UnplacedTask unplaced : result.getUnplaced()) {
                text.append('\n').append(getString(R.string.planning_unplaced_item,
                        unplaced.getTask().getTitle(),
                        getString(reasonText(unplaced.getReason()))));
            }
        }
        binding.textPlanningSummary.setText(text.toString());
    }

    private void showMlResult(MlResult result) {
        if (binding == null || result == null) {
            return;
        }
        String text;
        switch (result.getStatus()) {
            case AVAILABLE: {
                String estimate = String.format(Locale.FRENCH, "%.1f", result.getEstimate());
                String mae = Double.isNaN(result.getMae())
                        ? "?" : String.format(Locale.FRENCH, "%.1f", result.getMae());
                text = getString(R.string.ml_result, estimate, mae, result.getSamples());
                if (!result.isBetterThanAverage()) {
                    text += "\n" + getString(R.string.ml_unreliable);
                }
                break;
            }
            case INSUFFICIENT_DATA:
                text = getString(R.string.ml_insufficient,
                        result.getCurrent(), result.getRequired());
                break;
            case UNREACHABLE:
                text = getString(R.string.ml_unreachable);
                break;
            default:
                text = getString(R.string.ml_error);
                break;
        }
        binding.textMlResult.setText(text);
    }

    @StringRes
    private int reasonText(UnplacedTask.Reason reason) {
        switch (reason) {
            case LOW_ENERGY:
                return R.string.planning_reason_low_energy;
            case TOO_LONG:
                return R.string.planning_reason_too_long;
            case NO_ROOM_BEFORE_DEADLINE:
                return R.string.planning_reason_no_room_deadline;
            default:
                return R.string.planning_reason_no_room;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding.recyclerProposals.setAdapter(null);
        binding = null;
    }
}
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

import com.example.energycoach.R;
import com.example.energycoach.databinding.FragmentDashboardBinding;
import com.example.energycoach.entities.EnergyLog;
import com.example.energycoach.entities.Task;
import com.example.energycoach.models.RecommendationWithTask;
import com.example.energycoach.models.ScheduleWithTask;
import com.example.energycoach.utils.DateHelper;
import com.example.energycoach.utils.EnergyFormat;
import com.example.energycoach.utils.TaskLabels;
import com.example.energycoach.viewmodels.AuthViewModel;
import com.example.energycoach.viewmodels.EnergyLogViewModel;
import com.example.energycoach.viewmodels.RecommendationViewModel;
import com.example.energycoach.viewmodels.TaskViewModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.textDate.setText(DateHelper.formatToday());

        AuthViewModel authViewModel =
                new ViewModelProvider(requireActivity()).get(AuthViewModel.class);
        authViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user == null) {
                return;
            }
            String firstName = user.getName().trim().split("\\s+")[0];
            binding.textWelcome.setText(getString(R.string.dashboard_welcome_name, firstName));
        });
        authViewModel.loadCurrentUser();

        TaskViewModel taskViewModel = new ViewModelProvider(this).get(TaskViewModel.class);
        taskViewModel.getAllTasks().observe(getViewLifecycleOwner(), this::showTaskStats);

        EnergyLogViewModel logViewModel =
                new ViewModelProvider(this).get(EnergyLogViewModel.class);
        logViewModel.getLatest().observe(getViewLifecycleOwner(), this::showLatestLog);

        RecommendationViewModel recoViewModel =
                new ViewModelProvider(this).get(RecommendationViewModel.class);
        recoViewModel.getProposals().observe(getViewLifecycleOwner(), this::showNextTask);
        recoViewModel.getTodaySchedule().observe(getViewLifecycleOwner(), this::showSchedule);

        binding.buttonStatistics.setOnClickListener(v ->
                NavHostFragment.findNavController(DashboardFragment.this)
                        .navigate(R.id.action_dashboard_to_statistics));

        binding.buttonRecommendations.setOnClickListener(v ->
                NavHostFragment.findNavController(DashboardFragment.this)
                        .navigate(R.id.action_dashboard_to_recommendations));
    }

    /** Prochaine proposition en attente qui n'est pas déjà terminée dans le temps. */
    private void showNextTask(List<RecommendationWithTask> proposals) {
        if (binding == null) {
            return;
        }
        long now = System.currentTimeMillis();
        RecommendationWithTask next = null;
        if (proposals != null) {
            // La liste est triée par heure de début croissante
            for (RecommendationWithTask item : proposals) {
                if (item.task != null && item.recommendation.getSuggestedEnd() >= now) {
                    next = item;
                    break;
                }
            }
        }
        if (next == null) {
            binding.textNextTask.setText(R.string.dashboard_next_task_empty);
            return;
        }
        binding.textNextTask.setText(getString(R.string.dashboard_next_task_format,
                next.task.getTitle(),
                EnergyFormat.timeRange(next.recommendation.getSuggestedStart(),
                        next.recommendation.getSuggestedEnd()),
                next.recommendation.getExplanation()));
    }

    /** Créneaux acceptés pour aujourd'hui. */
    private void showSchedule(List<ScheduleWithTask> items) {
        if (binding == null) {
            return;
        }
        if (items == null || items.isEmpty()) {
            binding.textPlanningSummary.setText(R.string.dashboard_summary_empty);
            return;
        }
        StringBuilder text = new StringBuilder();
        for (ScheduleWithTask item : items) {
            if (text.length() > 0) {
                text.append('\n');
            }
            String title = item.task == null ? "" : item.task.getTitle();
            text.append(getString(R.string.dashboard_summary_line,
                    clock(item.schedule.getStartTime()),
                    clock(item.schedule.getEndTime()),
                    title));
        }
        binding.textPlanningSummary.setText(text.toString());
    }

    private String clock(long millis) {
        return new SimpleDateFormat("HH'h'mm", Locale.FRENCH).format(new Date(millis));
    }

    /** Affiche la dernière saisie du journal, ou « -- » s'il n'y en a aucune. */
    private void showLatestLog(EnergyLog log) {
        if (binding == null) {
            return;
        }
        if (log == null) {
            binding.valueEnergy.setText(R.string.value_placeholder);
            binding.valueFatigue.setText(R.string.value_placeholder);
        } else {
            binding.valueEnergy.setText(
                    getString(R.string.level_format, log.getEnergyLevel()));
            binding.valueFatigue.setText(
                    getString(R.string.level_format, log.getFatigueLevel()));
        }
    }

    private void showTaskStats(List<Task> tasks) {
        if (tasks == null || binding == null) {
            return;
        }
        long now = System.currentTimeMillis();
        long dayStart = DateHelper.startOfDay(now);
        long dayEnd = DateHelper.startOfNextDay(now);

        int pending = 0;
        int doneToday = 0;
        for (Task task : tasks) {
            if (TaskLabels.isPending(task)) {
                pending++;
            } else if (task.getStatus() == Task.STATUS_DONE
                    && task.getCompletedAt() >= dayStart
                    && task.getCompletedAt() < dayEnd) {
                doneToday++;
            }
        }

        int total = pending + doneToday;
        int percent = total == 0 ? 0 : (doneToday * 100) / total;

        binding.valueTodo.setText(String.valueOf(pending));
        binding.valueDone.setText(String.valueOf(doneToday));
        binding.progressDaily.setProgressCompat(percent, true);
        binding.textProgress.setText(getString(R.string.progress_format, percent));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
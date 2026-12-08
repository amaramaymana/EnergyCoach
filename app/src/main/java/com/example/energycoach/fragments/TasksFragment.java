package com.example.energycoach.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.example.energycoach.adapters.TaskAdapter;
import com.example.energycoach.databinding.FragmentTasksBinding;
import com.example.energycoach.entities.Task;
import com.example.energycoach.models.TaskFilter;
import com.example.energycoach.viewmodels.TaskViewModel;

public class TasksFragment extends Fragment {

    private FragmentTasksBinding binding;
    private TaskViewModel viewModel;
    private TaskAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTasksBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        adapter = new TaskAdapter(new TaskAdapter.Listener() {
            @Override
            public void onTaskClick(Task task) {
                Bundle args = new Bundle();
                args.putLong("taskId", task.getId());
                NavHostFragment.findNavController(TasksFragment.this)
                        .navigate(R.id.action_tasks_to_taskDetail, args);
            }

            @Override
            public void onTaskDoneToggled(Task task, boolean done) {
                viewModel.setStatus(task.getId(),
                        done ? Task.STATUS_DONE : Task.STATUS_TODO, null);
            }
        });
        binding.recyclerTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerTasks.setAdapter(adapter);

        // Restaure l'état des filtres (retour depuis un autre écran, rotation)
        applyFilterToViews(viewModel.getFilter());

        viewModel.getTasks().observe(getViewLifecycleOwner(), tasks -> {
            adapter.submitList(tasks);
            boolean empty = tasks == null || tasks.isEmpty();
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        });

        binding.editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                viewModel.setQuery(s.toString().trim());
            }
        });

        binding.chipGroupStatus.setOnCheckedStateChangeListener((group, checkedIds) ->
                viewModel.setStatusFilter(statusFromChip(group.getCheckedChipId())));

        binding.chipGroupPriority.setOnCheckedStateChangeListener((group, checkedIds) ->
                viewModel.setPriorityFilter(priorityFromChip(group.getCheckedChipId())));

        binding.fabAddTask.setOnClickListener(v ->
                NavHostFragment.findNavController(TasksFragment.this)
                        .navigate(R.id.action_tasks_to_addEditTask));
    }

    private void applyFilterToViews(TaskFilter filter) {
        String current = binding.editSearch.getText() == null
                ? "" : binding.editSearch.getText().toString().trim();
        if (!current.equals(filter.getQuery())) {
            binding.editSearch.setText(filter.getQuery());
        }
        binding.chipGroupStatus.check(chipFromStatus(filter.getStatus()));
        binding.chipGroupPriority.check(chipFromPriority(filter.getPriority()));
    }

    // R.id.* n'est plus constant : on utilise des if, pas des switch.
    private int statusFromChip(int chipId) {
        if (chipId == R.id.chipStatusTodo) {
            return Task.STATUS_TODO;
        } else if (chipId == R.id.chipStatusProgress) {
            return Task.STATUS_IN_PROGRESS;
        } else if (chipId == R.id.chipStatusDone) {
            return Task.STATUS_DONE;
        } else if (chipId == R.id.chipStatusCancelled) {
            return Task.STATUS_CANCELLED;
        }
        return TaskFilter.ALL_STATUSES;
    }

    private int chipFromStatus(int status) {
        switch (status) {
            case Task.STATUS_TODO:
                return R.id.chipStatusTodo;
            case Task.STATUS_IN_PROGRESS:
                return R.id.chipStatusProgress;
            case Task.STATUS_DONE:
                return R.id.chipStatusDone;
            case Task.STATUS_CANCELLED:
                return R.id.chipStatusCancelled;
            default:
                return R.id.chipStatusAll;
        }
    }

    private int priorityFromChip(int chipId) {
        if (chipId == R.id.chipPrioLow) {
            return Task.PRIORITY_LOW;
        } else if (chipId == R.id.chipPrioMedium) {
            return Task.PRIORITY_MEDIUM;
        } else if (chipId == R.id.chipPrioHigh) {
            return Task.PRIORITY_HIGH;
        } else if (chipId == R.id.chipPrioUrgent) {
            return Task.PRIORITY_URGENT;
        }
        return TaskFilter.ALL_PRIORITIES;
    }

    private int chipFromPriority(int priority) {
        switch (priority) {
            case Task.PRIORITY_LOW:
                return R.id.chipPrioLow;
            case Task.PRIORITY_MEDIUM:
                return R.id.chipPrioMedium;
            case Task.PRIORITY_HIGH:
                return R.id.chipPrioHigh;
            case Task.PRIORITY_URGENT:
                return R.id.chipPrioUrgent;
            default:
                return R.id.chipPrioAll;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding.recyclerTasks.setAdapter(null);
        binding = null;
    }
}
package com.example.energycoach.fragments;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.energycoach.R;
import com.example.energycoach.databinding.FragmentTaskDetailBinding;
import com.example.energycoach.entities.Task;
import com.example.energycoach.interfaces.RepositoryCallback;
import com.example.energycoach.utils.DateHelper;
import com.example.energycoach.utils.TaskLabels;
import com.example.energycoach.viewmodels.TaskViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class TaskDetailFragment extends Fragment {

    private FragmentTaskDetailBinding binding;
    private TaskViewModel viewModel;
    private Task currentTask;
    private long taskId = -1L;
    private boolean closing = false;
    private boolean deleting = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTaskDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        taskId = getArguments() == null ? -1L : getArguments().getLong("taskId", -1L);
        viewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        viewModel.getTask(taskId).observe(getViewLifecycleOwner(), this::showTask);

        binding.buttonToggleDone.setOnClickListener(v -> {
            if (currentTask == null) {
                return;
            }
            int newStatus = currentTask.getStatus() == Task.STATUS_DONE
                    ? Task.STATUS_TODO : Task.STATUS_DONE;
            viewModel.setStatus(taskId, newStatus, null);
        });

        binding.buttonChangeStatus.setOnClickListener(v -> showStatusDialog());

        binding.buttonEdit.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putLong("taskId", taskId);
            NavHostFragment.findNavController(TaskDetailFragment.this)
                    .navigate(R.id.action_taskDetail_to_addEditTask, args);
        });

        binding.buttonDelete.setOnClickListener(v -> confirmDelete());
    }

    private void showTask(Task task) {
        if (task == null) {
            // Tâche supprimée (ici ou ailleurs) ou introuvable : on quitte l'écran
            if (!deleting && !closing) {
                Toast.makeText(requireContext(), R.string.msg_task_not_found,
                        Toast.LENGTH_SHORT).show();
            }
            close();
            return;
        }
        currentTask = task;
        Context context = requireContext();

        binding.textDetailTitle.setText(task.getTitle());
        binding.textDetailStatus.setText(TaskLabels.status(context, task.getStatus()));

        if (task.getDescription().trim().isEmpty()) {
            binding.textDetailDescription.setText(R.string.description_none);
        } else {
            binding.textDetailDescription.setText(task.getDescription());
        }
        binding.textDetailDuration.setText(DateHelper.formatDuration(task.getDuration()));
        binding.textDetailDifficulty.setText(TaskLabels.difficulty(context, task.getDifficulty()));
        binding.textDetailPriority.setText(TaskLabels.priority(context, task.getPriority()));

        if (task.getDeadline() == 0) {
            binding.textDetailDeadline.setText(R.string.value_none);
        } else {
            binding.textDetailDeadline.setText(DateHelper.formatDate(task.getDeadline()));
        }
        if (task.getPreferredStartMinutes() == Task.NO_PREFERRED_TIME) {
            binding.textDetailPreferred.setText(R.string.value_none);
        } else {
            binding.textDetailPreferred.setText(
                    DateHelper.formatMinutes(task.getPreferredStartMinutes()));
        }

        binding.buttonToggleDone.setText(task.getStatus() == Task.STATUS_DONE
                ? R.string.btn_reopen : R.string.btn_mark_done);
    }

    private void showStatusDialog() {
        if (currentTask == null) {
            return;
        }
        Context context = requireContext();
        // L'ordre correspond aux valeurs 0 à 3 de Task.STATUS_*
        String[] labels = {
                TaskLabels.status(context, Task.STATUS_TODO),
                TaskLabels.status(context, Task.STATUS_IN_PROGRESS),
                TaskLabels.status(context, Task.STATUS_DONE),
                TaskLabels.status(context, Task.STATUS_CANCELLED)
        };
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.dialog_status_title)
                .setSingleChoiceItems(labels, currentTask.getStatus(), (dialog, which) -> {
                    viewModel.setStatus(taskId, which, null);
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void confirmDelete() {
        if (currentTask == null) {
            return;
        }
        final Context appContext = requireContext().getApplicationContext();
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_message)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    deleting = true;
                    viewModel.deleteTask(currentTask, new RepositoryCallback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean result) {
                            Toast.makeText(appContext, R.string.msg_task_deleted,
                                    Toast.LENGTH_SHORT).show();
                            close();
                        }

                        @Override
                        public void onError(String message) {
                            deleting = false;
                            Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .show();
    }

    private void close() {
        if (closing || !isAdded()) {
            return;
        }
        closing = true;
        NavHostFragment.findNavController(this).popBackStack();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
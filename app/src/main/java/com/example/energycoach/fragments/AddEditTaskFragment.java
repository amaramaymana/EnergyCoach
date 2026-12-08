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
import androidx.navigation.fragment.NavHostFragment;

import com.example.energycoach.R;
import com.example.energycoach.databinding.FragmentAddEditTaskBinding;
import com.example.energycoach.entities.Task;
import com.example.energycoach.interfaces.RepositoryCallback;
import com.example.energycoach.utils.DateHelper;
import com.example.energycoach.viewmodels.TaskViewModel;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

public class AddEditTaskFragment extends Fragment {

    private static final String STATE_DEADLINE = "state_deadline";
    private static final String STATE_PREFERRED = "state_preferred";

    private FragmentAddEditTaskBinding binding;
    private TaskViewModel viewModel;

    private long taskId = -1L;
    private Task editingTask;
    private boolean populated = false;
    private boolean closing = false;

    private long deadline = 0L;
    private int preferredMinutes = Task.NO_PREFERRED_TIME;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAddEditTaskBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(TaskViewModel.class);
        taskId = getArguments() == null ? -1L : getArguments().getLong("taskId", -1L);
        final boolean editMode = taskId != -1L;

        if (savedInstanceState != null) {
            // Rotation : les champs texte et les puces se restaurent seuls
            deadline = savedInstanceState.getLong(STATE_DEADLINE, 0L);
            preferredMinutes = savedInstanceState.getInt(STATE_PREFERRED, Task.NO_PREFERRED_TIME);
            populated = true;
        }

        binding.textFormTitle.setText(editMode ? R.string.form_title_edit : R.string.form_title_new);
        updateDeadlineText();
        updatePreferredText();

        if (editMode) {
            viewModel.getTask(taskId).observe(getViewLifecycleOwner(), task -> {
                if (task == null) {
                    if (!closing) {
                        Toast.makeText(requireContext(), R.string.msg_task_not_found,
                                Toast.LENGTH_SHORT).show();
                        close();
                    }
                    return;
                }
                editingTask = task;
                if (!populated) {
                    populated = true;
                    populateForm(task);
                }
            });
        }

        binding.buttonPickDeadline.setOnClickListener(v -> pickDeadline());
        binding.buttonClearDeadline.setOnClickListener(v -> {
            deadline = 0L;
            updateDeadlineText();
        });
        binding.buttonPickTime.setOnClickListener(v -> pickTime());
        binding.buttonClearTime.setOnClickListener(v -> {
            preferredMinutes = Task.NO_PREFERRED_TIME;
            updatePreferredText();
        });
        binding.buttonSaveTask.setOnClickListener(v -> saveTask());
        binding.buttonCancelTask.setOnClickListener(v -> close());
    }

    private void populateForm(Task task) {
        binding.editTaskTitle.setText(task.getTitle());
        binding.editTaskDescription.setText(task.getDescription());
        binding.editTaskDuration.setText(String.valueOf(task.getDuration()));
        deadline = task.getDeadline();
        preferredMinutes = task.getPreferredStartMinutes();
        updateDeadlineText();
        updatePreferredText();

        binding.chipGroupDifficulty.check(chipFromDifficulty(task.getDifficulty()));
        binding.chipGroupFormPriority.check(chipFromPriority(task.getPriority()));
        binding.chipGroupFormStatus.check(chipFromStatus(task.getStatus()));
    }

    private void pickDeadline() {
        MaterialDatePicker.Builder<Long> builder = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.label_deadline);
        if (deadline > 0) {
            builder.setSelection(DateHelper.toPickerUtc(deadline));
        }
        MaterialDatePicker<Long> picker = builder.build();
        picker.addOnPositiveButtonClickListener(selection -> {
            if (selection != null && binding != null) {
                deadline = DateHelper.endOfDayFromPicker(selection);
                updateDeadlineText();
            }
        });
        picker.show(getChildFragmentManager(), "deadline_picker");
    }

    private void pickTime() {
        int hour = preferredMinutes == Task.NO_PREFERRED_TIME ? 9 : preferredMinutes / 60;
        int minute = preferredMinutes == Task.NO_PREFERRED_TIME ? 0 : preferredMinutes % 60;
        final MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(hour)
                .setMinute(minute)
                .setTitleText(R.string.label_preferred_time)
                .build();
        picker.addOnPositiveButtonClickListener(v -> {
            if (binding != null) {
                preferredMinutes = picker.getHour() * 60 + picker.getMinute();
                updatePreferredText();
            }
        });
        picker.show(getChildFragmentManager(), "time_picker");
    }

    private void updateDeadlineText() {
        binding.textDeadlineValue.setText(deadline == 0L
                ? getString(R.string.value_none) : DateHelper.formatDate(deadline));
    }

    private void updatePreferredText() {
        binding.textPreferredValue.setText(preferredMinutes == Task.NO_PREFERRED_TIME
                ? getString(R.string.value_none) : DateHelper.formatMinutes(preferredMinutes));
    }

    private void saveTask() {
        binding.inputLayoutTaskTitle.setError(null);
        binding.inputLayoutTaskDuration.setError(null);

        String title = binding.editTaskTitle.getText() == null
                ? "" : binding.editTaskTitle.getText().toString().trim();
        String description = binding.editTaskDescription.getText() == null
                ? "" : binding.editTaskDescription.getText().toString().trim();
        String durationText = binding.editTaskDuration.getText() == null
                ? "" : binding.editTaskDuration.getText().toString().trim();

        int duration;
        try {
            duration = Integer.parseInt(durationText);
        } catch (NumberFormatException e) {
            duration = -1;
        }

        boolean valid = true;
        if (title.isEmpty()) {
            binding.inputLayoutTaskTitle.setError(getString(R.string.error_title_required));
            valid = false;
        }
        if (duration < 5 || duration > 1440) {
            binding.inputLayoutTaskDuration.setError(getString(R.string.error_duration_invalid));
            valid = false;
        }
        if (!valid) {
            return;
        }

        final boolean editMode = taskId != -1L;
        if (editMode && editingTask == null) {
            Toast.makeText(requireContext(), R.string.error_generic, Toast.LENGTH_SHORT).show();
            return;
        }

        Task task = editMode ? editingTask : new Task();
        int oldStatus = task.getStatus();
        int newStatus = selectedStatus();

        task.setTitle(title);
        task.setDescription(description);
        task.setDuration(duration);
        task.setDifficulty(selectedDifficulty());
        task.setPriority(selectedPriority());
        task.setDeadline(deadline);
        task.setPreferredStartMinutes(preferredMinutes);
        task.setStatus(newStatus);
        if (newStatus == Task.STATUS_DONE) {
            if (oldStatus != Task.STATUS_DONE || task.getCompletedAt() == 0L) {
                task.setCompletedAt(System.currentTimeMillis());
            }
        } else {
            task.setCompletedAt(0L);
        }

        binding.buttonSaveTask.setEnabled(false);
        final android.content.Context appContext = requireContext().getApplicationContext();

        if (editMode) {
            viewModel.updateTask(task, new RepositoryCallback<Boolean>() {
                @Override
                public void onSuccess(Boolean result) {
                    onSaved(appContext);
                }

                @Override
                public void onError(String message) {
                    onSaveFailed(appContext, message);
                }
            });
        } else {
            viewModel.createTask(task, new RepositoryCallback<Long>() {
                @Override
                public void onSuccess(Long result) {
                    onSaved(appContext);
                }

                @Override
                public void onError(String message) {
                    onSaveFailed(appContext, message);
                }
            });
        }
    }

    private void onSaved(android.content.Context appContext) {
        Toast.makeText(appContext, R.string.msg_task_saved, Toast.LENGTH_SHORT).show();
        close();
    }

    private void onSaveFailed(android.content.Context appContext, String message) {
        Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show();
        if (binding != null) {
            binding.buttonSaveTask.setEnabled(true);
        }
    }

    private void close() {
        if (closing || !isAdded()) {
            return;
        }
        closing = true;
        NavHostFragment.findNavController(this).popBackStack();
    }

    // ----- Correspondance puces / valeurs (if, car R.id.* n'est pas constant) -----

    private int selectedDifficulty() {
        int id = binding.chipGroupDifficulty.getCheckedChipId();
        if (id == R.id.chipDiffEasy) {
            return Task.DIFFICULTY_EASY;
        } else if (id == R.id.chipDiffHard) {
            return Task.DIFFICULTY_HARD;
        }
        return Task.DIFFICULTY_MEDIUM;
    }

    private int chipFromDifficulty(int difficulty) {
        switch (difficulty) {
            case Task.DIFFICULTY_EASY:
                return R.id.chipDiffEasy;
            case Task.DIFFICULTY_HARD:
                return R.id.chipDiffHard;
            default:
                return R.id.chipDiffMedium;
        }
    }

    private int selectedPriority() {
        int id = binding.chipGroupFormPriority.getCheckedChipId();
        if (id == R.id.chipFormPrioLow) {
            return Task.PRIORITY_LOW;
        } else if (id == R.id.chipFormPrioHigh) {
            return Task.PRIORITY_HIGH;
        } else if (id == R.id.chipFormPrioUrgent) {
            return Task.PRIORITY_URGENT;
        }
        return Task.PRIORITY_MEDIUM;
    }

    private int chipFromPriority(int priority) {
        switch (priority) {
            case Task.PRIORITY_LOW:
                return R.id.chipFormPrioLow;
            case Task.PRIORITY_HIGH:
                return R.id.chipFormPrioHigh;
            case Task.PRIORITY_URGENT:
                return R.id.chipFormPrioUrgent;
            default:
                return R.id.chipFormPrioMedium;
        }
    }

    private int selectedStatus() {
        int id = binding.chipGroupFormStatus.getCheckedChipId();
        if (id == R.id.chipFormStatusProgress) {
            return Task.STATUS_IN_PROGRESS;
        } else if (id == R.id.chipFormStatusDone) {
            return Task.STATUS_DONE;
        } else if (id == R.id.chipFormStatusCancelled) {
            return Task.STATUS_CANCELLED;
        }
        return Task.STATUS_TODO;
    }

    private int chipFromStatus(int status) {
        switch (status) {
            case Task.STATUS_IN_PROGRESS:
                return R.id.chipFormStatusProgress;
            case Task.STATUS_DONE:
                return R.id.chipFormStatusDone;
            case Task.STATUS_CANCELLED:
                return R.id.chipFormStatusCancelled;
            default:
                return R.id.chipFormStatusTodo;
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_DEADLINE, deadline);
        outState.putInt(STATE_PREFERRED, preferredMinutes);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
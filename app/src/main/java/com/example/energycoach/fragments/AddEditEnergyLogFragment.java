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
import com.example.energycoach.databinding.FragmentAddEditEnergyLogBinding;
import com.example.energycoach.entities.EnergyLog;
import com.example.energycoach.interfaces.RepositoryCallback;
import com.example.energycoach.utils.DateHelper;
import com.example.energycoach.utils.EnergyFormat;
import com.example.energycoach.viewmodels.EnergyLogViewModel;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointBackward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.util.Calendar;
import java.util.TimeZone;

public class AddEditEnergyLogFragment extends Fragment {

    private static final String STATE_DATETIME = "state_datetime";

    private FragmentAddEditEnergyLogBinding binding;
    private EnergyLogViewModel viewModel;

    private long logId = -1L;
    private EnergyLog editingLog;
    private boolean closing = false;
    private long dateTime;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAddEditEnergyLogBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(EnergyLogViewModel.class);
        logId = getArguments() == null ? -1L : getArguments().getLong("logId", -1L);
        final boolean editMode = logId != -1L;
        final boolean restored = savedInstanceState != null;

        dateTime = restored
                ? savedInstanceState.getLong(STATE_DATETIME, System.currentTimeMillis())
                : System.currentTimeMillis();

        binding.textLogFormTitle.setText(
                editMode ? R.string.log_form_title_edit : R.string.log_form_title_new);
        binding.buttonDeleteLog.setVisibility(editMode ? View.VISIBLE : View.GONE);

        binding.sliderEnergy.addOnChangeListener((slider, value, fromUser) -> updateLabels());
        binding.sliderFatigue.addOnChangeListener((slider, value, fromUser) -> updateLabels());
        binding.sliderSleep.addOnChangeListener((slider, value, fromUser) -> updateLabels());
        binding.sliderQuality.addOnChangeListener((slider, value, fromUser) -> updateLabels());

        updateDateTimeText();
        updateLabels();

        if (editMode) {
            viewModel.loadLog(logId, new RepositoryCallback<EnergyLog>() {
                @Override
                public void onSuccess(EnergyLog log) {
                    if (binding == null) {
                        return;
                    }
                    if (log == null) {
                        Toast.makeText(requireContext(), R.string.msg_log_not_found,
                                Toast.LENGTH_SHORT).show();
                        close();
                        return;
                    }
                    editingLog = log;
                    // Après une rotation, les curseurs se restaurent seuls
                    if (!restored) {
                        populateForm(log);
                    }
                }

                @Override
                public void onError(String message) {
                    if (binding == null) {
                        return;
                    }
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                    close();
                }
            });
        }

        binding.buttonPickLogDate.setOnClickListener(v -> pickDate());
        binding.buttonPickLogTime.setOnClickListener(v -> pickTime());
        binding.buttonSaveLog.setOnClickListener(v -> saveLog());
        binding.buttonDeleteLog.setOnClickListener(v -> confirmDelete());
        binding.buttonCancelLog.setOnClickListener(v -> close());
    }

    @Override
    public void onViewStateRestored(@Nullable Bundle savedInstanceState) {
        super.onViewStateRestored(savedInstanceState);
        if (binding != null) {
            updateLabels();
        }
    }

    private void populateForm(EnergyLog log) {
        dateTime = log.getDateTime();
        binding.sliderEnergy.setValue(clamp(log.getEnergyLevel(), 1f, 5f));
        binding.sliderFatigue.setValue(clamp(log.getFatigueLevel(), 1f, 5f));
        binding.sliderQuality.setValue(clamp(log.getSleepQuality(), 1f, 5f));
        // Arrondi au demi-heure : le curseur n'accepte que des multiples de 0,5
        float sleep = Math.round(log.getSleepDuration() * 2) / 2f;
        binding.sliderSleep.setValue(clamp(sleep, 0f, 14f));
        updateDateTimeText();
        updateLabels();
    }

    private float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private void updateLabels() {
        if (binding == null) {
            return;
        }
        binding.textEnergyValue.setText(getString(R.string.level_format,
                Math.round(binding.sliderEnergy.getValue())));
        binding.textFatigueValue.setText(getString(R.string.level_format,
                Math.round(binding.sliderFatigue.getValue())));
        binding.textQualityValue.setText(getString(R.string.level_format,
                Math.round(binding.sliderQuality.getValue())));
        binding.textSleepValue.setText(EnergyFormat.sleep(binding.sliderSleep.getValue()));
    }

    private void updateDateTimeText() {
        binding.textLogDateTime.setText(EnergyFormat.formatDateTime(dateTime));
    }

    private void pickDate() {
        CalendarConstraints constraints = new CalendarConstraints.Builder()
                .setValidator(DateValidatorPointBackward.now())
                .build();
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.label_log_datetime)
                .setSelection(DateHelper.toPickerUtc(dateTime))
                .setCalendarConstraints(constraints)
                .build();
        picker.addOnPositiveButtonClickListener(selection -> {
            if (selection == null || binding == null) {
                return;
            }
            // Le sélecteur renvoie minuit UTC : on récupère jour, mois, année
            Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            utc.setTimeInMillis(selection);
            Calendar local = Calendar.getInstance();
            local.setTimeInMillis(dateTime);
            local.set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH),
                    utc.get(Calendar.DAY_OF_MONTH));
            dateTime = local.getTimeInMillis();
            updateDateTimeText();
        });
        picker.show(getChildFragmentManager(), "log_date_picker");
    }

    private void pickTime() {
        Calendar current = Calendar.getInstance();
        current.setTimeInMillis(dateTime);
        final MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(current.get(Calendar.HOUR_OF_DAY))
                .setMinute(current.get(Calendar.MINUTE))
                .setTitleText(R.string.label_log_datetime)
                .build();
        picker.addOnPositiveButtonClickListener(v -> {
            if (binding == null) {
                return;
            }
            Calendar updated = Calendar.getInstance();
            updated.setTimeInMillis(dateTime);
            updated.set(Calendar.HOUR_OF_DAY, picker.getHour());
            updated.set(Calendar.MINUTE, picker.getMinute());
            updated.set(Calendar.SECOND, 0);
            updated.set(Calendar.MILLISECOND, 0);
            dateTime = updated.getTimeInMillis();
            updateDateTimeText();
        });
        picker.show(getChildFragmentManager(), "log_time_picker");
    }

    private void saveLog() {
        if (dateTime > System.currentTimeMillis() + 60_000L) {
            Toast.makeText(requireContext(), R.string.error_log_future,
                    Toast.LENGTH_SHORT).show();
            return;
        }

        final boolean editMode = logId != -1L;
        if (editMode && editingLog == null) {
            Toast.makeText(requireContext(), R.string.error_generic, Toast.LENGTH_SHORT).show();
            return;
        }

        EnergyLog log = editMode ? editingLog : new EnergyLog();
        log.setDateTime(dateTime);
        log.setEnergyLevel(Math.round(binding.sliderEnergy.getValue()));
        log.setFatigueLevel(Math.round(binding.sliderFatigue.getValue()));
        log.setSleepDuration(binding.sliderSleep.getValue());
        log.setSleepQuality(Math.round(binding.sliderQuality.getValue()));

        binding.buttonSaveLog.setEnabled(false);
        final Context appContext = requireContext().getApplicationContext();

        if (editMode) {
            viewModel.updateLog(log, new RepositoryCallback<Boolean>() {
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
            viewModel.createLog(log, new RepositoryCallback<Long>() {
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

    private void onSaved(Context appContext) {
        Toast.makeText(appContext, R.string.msg_log_saved, Toast.LENGTH_SHORT).show();
        close();
    }

    private void onSaveFailed(Context appContext, String message) {
        Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show();
        if (binding != null) {
            binding.buttonSaveLog.setEnabled(true);
        }
    }

    private void confirmDelete() {
        if (editingLog == null) {
            return;
        }
        final Context appContext = requireContext().getApplicationContext();
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_delete_log_title)
                .setMessage(R.string.dialog_delete_log_message)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_delete, (dialog, which) ->
                        viewModel.deleteLog(editingLog, new RepositoryCallback<Boolean>() {
                            @Override
                            public void onSuccess(Boolean result) {
                                Toast.makeText(appContext, R.string.msg_log_deleted,
                                        Toast.LENGTH_SHORT).show();
                                close();
                            }

                            @Override
                            public void onError(String message) {
                                Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show();
                            }
                        }))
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
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_DATETIME, dateTime);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
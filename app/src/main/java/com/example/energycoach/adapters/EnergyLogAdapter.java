package com.example.energycoach.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.energycoach.R;
import com.example.energycoach.databinding.ItemEnergyLogBinding;
import com.example.energycoach.entities.EnergyLog;
import com.example.energycoach.utils.EnergyFormat;

public class EnergyLogAdapter extends ListAdapter<EnergyLog, EnergyLogAdapter.LogViewHolder> {

    public interface Listener {
        void onLogClick(EnergyLog log);
    }

    private static final DiffUtil.ItemCallback<EnergyLog> DIFF =
            new DiffUtil.ItemCallback<EnergyLog>() {
                @Override
                public boolean areItemsTheSame(@NonNull EnergyLog oldItem, @NonNull EnergyLog newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull EnergyLog oldItem, @NonNull EnergyLog newItem) {
                    return oldItem.getDateTime() == newItem.getDateTime()
                            && oldItem.getEnergyLevel() == newItem.getEnergyLevel()
                            && oldItem.getFatigueLevel() == newItem.getFatigueLevel()
                            && oldItem.getSleepDuration() == newItem.getSleepDuration()
                            && oldItem.getSleepQuality() == newItem.getSleepQuality();
                }
            };

    private final Listener listener;

    public EnergyLogAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEnergyLogBinding binding = ItemEnergyLogBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new LogViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class LogViewHolder extends RecyclerView.ViewHolder {

        private final ItemEnergyLogBinding binding;

        LogViewHolder(ItemEnergyLogBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(EnergyLog log, Listener listener) {
            Context context = binding.getRoot().getContext();
            binding.textLogDate.setText(EnergyFormat.formatDateTime(log.getDateTime()));
            binding.textLogEnergy.setText(
                    context.getString(R.string.log_energy, log.getEnergyLevel()));
            binding.textLogFatigue.setText(
                    context.getString(R.string.log_fatigue, log.getFatigueLevel()));
            binding.textLogSleep.setText(context.getString(R.string.log_sleep,
                    EnergyFormat.sleep(log.getSleepDuration()), log.getSleepQuality()));
            binding.getRoot().setOnClickListener(v -> listener.onLogClick(log));
        }
    }
}
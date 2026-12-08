package com.example.energycoach.adapters;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.energycoach.R;
import com.example.energycoach.databinding.ItemTaskBinding;
import com.example.energycoach.entities.Task;
import com.example.energycoach.utils.DateHelper;
import com.example.energycoach.utils.TaskLabels;

public class TaskAdapter extends ListAdapter<Task, TaskAdapter.TaskViewHolder> {

    public interface Listener {
        void onTaskClick(Task task);

        void onTaskDoneToggled(Task task, boolean done);
    }

    private static final DiffUtil.ItemCallback<Task> DIFF = new DiffUtil.ItemCallback<Task>() {
        @Override
        public boolean areItemsTheSame(@NonNull Task oldItem, @NonNull Task newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Task oldItem, @NonNull Task newItem) {
            return oldItem.getTitle().equals(newItem.getTitle())
                    && oldItem.getDescription().equals(newItem.getDescription())
                    && oldItem.getDuration() == newItem.getDuration()
                    && oldItem.getDifficulty() == newItem.getDifficulty()
                    && oldItem.getPriority() == newItem.getPriority()
                    && oldItem.getDeadline() == newItem.getDeadline()
                    && oldItem.getStatus() == newItem.getStatus()
                    && oldItem.getPreferredStartMinutes() == newItem.getPreferredStartMinutes();
        }
    };

    private final Listener listener;

    public TaskAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTaskBinding binding = ItemTaskBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TaskViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {

        private final ItemTaskBinding binding;

        TaskViewHolder(ItemTaskBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Task task, Listener listener) {
            Context context = binding.getRoot().getContext();
            boolean done = task.getStatus() == Task.STATUS_DONE;
            boolean cancelled = task.getStatus() == Task.STATUS_CANCELLED;

            binding.textTitle.setText(task.getTitle());
            if (done || cancelled) {
                binding.textTitle.setPaintFlags(
                        binding.textTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                binding.textTitle.setPaintFlags(
                        binding.textTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            }

            binding.priorityBar.setBackgroundColor(
                    TaskLabels.priorityColor(context, task.getPriority()));

            binding.textMeta.setText(context.getString(R.string.task_meta,
                    TaskLabels.priority(context, task.getPriority()),
                    TaskLabels.difficulty(context, task.getDifficulty()),
                    DateHelper.formatDuration(task.getDuration())));

            boolean overdue = task.getDeadline() > 0
                    && task.getDeadline() < System.currentTimeMillis()
                    && TaskLabels.isPending(task);
            if (task.getDeadline() == 0) {
                binding.textDeadline.setText(R.string.task_no_deadline);
            } else {
                String text = context.getString(R.string.task_deadline,
                        DateHelper.formatDate(task.getDeadline()));
                if (overdue) {
                    text += context.getString(R.string.task_overdue);
                }
                binding.textDeadline.setText(text);
            }
            binding.textDeadline.setTextColor(ContextCompat.getColor(context,
                    overdue ? R.color.error_red : R.color.text_secondary));

            binding.textStatus.setText(TaskLabels.status(context, task.getStatus()));

            // Listener de clic (et non de changement) : le recyclage ne déclenche rien
            binding.checkDone.setOnClickListener(null);
            binding.checkDone.setChecked(done);
            binding.checkDone.setOnClickListener(v ->
                    listener.onTaskDoneToggled(task, binding.checkDone.isChecked()));

            binding.getRoot().setOnClickListener(v -> listener.onTaskClick(task));
        }
    }
}
package com.example.energycoach.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.energycoach.databinding.ItemProposalBinding;
import com.example.energycoach.models.RecommendationWithTask;
import com.example.energycoach.utils.EnergyFormat;

public class ProposalAdapter
        extends ListAdapter<RecommendationWithTask, ProposalAdapter.ProposalViewHolder> {

    private static final DiffUtil.ItemCallback<RecommendationWithTask> DIFF =
            new DiffUtil.ItemCallback<RecommendationWithTask>() {
                @Override
                public boolean areItemsTheSame(@NonNull RecommendationWithTask oldItem,
                                               @NonNull RecommendationWithTask newItem) {
                    return oldItem.recommendation.getId() == newItem.recommendation.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull RecommendationWithTask oldItem,
                                                  @NonNull RecommendationWithTask newItem) {
                    return oldItem.recommendation.getSuggestedStart()
                            == newItem.recommendation.getSuggestedStart()
                            && oldItem.recommendation.getSuggestedEnd()
                            == newItem.recommendation.getSuggestedEnd()
                            && oldItem.recommendation.getExplanation()
                            .equals(newItem.recommendation.getExplanation())
                            && titleOf(oldItem).equals(titleOf(newItem));
                }
            };

    public ProposalAdapter() {
        super(DIFF);
    }

    private static String titleOf(RecommendationWithTask item) {
        return item.task == null ? "" : item.task.getTitle();
    }

    @NonNull
    @Override
    public ProposalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProposalBinding binding = ItemProposalBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ProposalViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProposalViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class ProposalViewHolder extends RecyclerView.ViewHolder {

        private final ItemProposalBinding binding;

        ProposalViewHolder(ItemProposalBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(RecommendationWithTask item) {
            binding.textProposalTime.setText(EnergyFormat.timeRange(
                    item.recommendation.getSuggestedStart(),
                    item.recommendation.getSuggestedEnd()));
            binding.textProposalTask.setText(titleOf(item));
            binding.textProposalExplanation.setText(item.recommendation.getExplanation());
        }
    }
}
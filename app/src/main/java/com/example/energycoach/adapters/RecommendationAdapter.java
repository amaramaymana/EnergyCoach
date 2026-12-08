package com.example.energycoach.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.energycoach.R;
import com.example.energycoach.databinding.ItemRecommendationBinding;
import com.example.energycoach.models.RecommendationWithTask;
import com.example.energycoach.utils.EnergyFormat;

public class RecommendationAdapter
        extends ListAdapter<RecommendationWithTask, RecommendationAdapter.RecoViewHolder> {

    public interface Listener {
        void onAccept(RecommendationWithTask item);

        void onModify(RecommendationWithTask item);

        void onRefuse(RecommendationWithTask item);
    }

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
                            && oldItem.recommendation.getEnergyLevelUsed()
                            == newItem.recommendation.getEnergyLevelUsed()
                            && oldItem.recommendation.getExplanation()
                            .equals(newItem.recommendation.getExplanation())
                            && titleOf(oldItem).equals(titleOf(newItem));
                }
            };

    private final Listener listener;

    public RecommendationAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    private static String titleOf(RecommendationWithTask item) {
        return item.task == null ? "" : item.task.getTitle();
    }

    @NonNull
    @Override
    public RecoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRecommendationBinding binding = ItemRecommendationBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new RecoViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RecoViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class RecoViewHolder extends RecyclerView.ViewHolder {

        private final ItemRecommendationBinding binding;

        RecoViewHolder(ItemRecommendationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(RecommendationWithTask item, Listener listener) {
            Context context = binding.getRoot().getContext();
            int energy = item.recommendation.getEnergyLevelUsed();

            binding.textRecoTime.setText(EnergyFormat.timeRange(
                    item.recommendation.getSuggestedStart(),
                    item.recommendation.getSuggestedEnd()));
            binding.textRecoTask.setText(titleOf(item));
            binding.textRecoEnergy.setText(energy > 0
                    ? context.getString(R.string.reco_energy_used, energy)
                    : context.getString(R.string.reco_energy_none));
            binding.textRecoExplanation.setText(item.recommendation.getExplanation());

            binding.buttonAccept.setOnClickListener(v -> listener.onAccept(item));
            binding.buttonModify.setOnClickListener(v -> listener.onModify(item));
            binding.buttonRefuse.setOnClickListener(v -> listener.onRefuse(item));
        }
    }
}
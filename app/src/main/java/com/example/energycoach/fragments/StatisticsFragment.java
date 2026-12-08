package com.example.energycoach.fragments;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.energycoach.R;
import com.example.energycoach.databinding.FragmentStatisticsBinding;
import com.example.energycoach.models.StatsResult;
import com.example.energycoach.utils.EnergyFormat;
import com.example.energycoach.utils.StatisticsCalculator.Period;
import com.example.energycoach.utils.TaskLabels;
import com.example.energycoach.viewmodels.StatisticsViewModel;
import com.github.mikephil.charting.charts.BarLineChartBase;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.util.ArrayList;
import java.util.List;

public class StatisticsFragment extends Fragment {

    /** Entier simple : 3.0 devient « 3 ». */
    private static final ValueFormatter INT_FORMATTER = new ValueFormatter() {
        @Override
        public String getFormattedValue(float value) {
            return String.valueOf(Math.round(value));
        }
    };

    /** Comme INT_FORMATTER, mais n'affiche rien pour 0 (au-dessus des barres vides). */
    private static final ValueFormatter COUNT_ABOVE_BAR = new ValueFormatter() {
        @Override
        public String getFormattedValue(float value) {
            return value > 0 ? String.valueOf(Math.round(value)) : "";
        }
    };

    private static final ValueFormatter PERCENT_FORMATTER = new ValueFormatter() {
        @Override
        public String getFormattedValue(float value) {
            return Math.round(value) + " %";
        }
    };

    private FragmentStatisticsBinding binding;
    private StatisticsViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentStatisticsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(StatisticsViewModel.class);
        styleCharts();

        binding.chipGroupPeriod.check(viewModel.getPeriod() == Period.WEEKS
                ? R.id.chipPeriodWeeks : R.id.chipPeriodDays);
        binding.chipGroupPeriod.setOnCheckedStateChangeListener((group, checkedIds) ->
                viewModel.setPeriod(group.getCheckedChipId() == R.id.chipPeriodWeeks
                        ? Period.WEEKS : Period.DAYS));

        viewModel.getResult().observe(getViewLifecycleOwner(), this::showResult);
    }

    // ----- Style commun des graphiques -----

    private void styleCharts() {
        Context context = requireContext();
        int textColor = ContextCompat.getColor(context, R.color.text_secondary);

        styleBarLine(binding.chartEnergy, textColor);
        styleBarLine(binding.chartCompleted, textColor);
        styleBarLine(binding.chartRate, textColor);

        YAxis energyAxis = binding.chartEnergy.getAxisLeft();
        energyAxis.setAxisMaximum(5f);
        energyAxis.setLabelCount(6, true);
        energyAxis.setGranularity(1f);

        binding.chartCompleted.getLegend().setEnabled(false);
        binding.chartCompleted.setFitBars(true);
        YAxis completedAxis = binding.chartCompleted.getAxisLeft();
        completedAxis.setGranularity(1f);
        completedAxis.setValueFormatter(INT_FORMATTER);

        binding.chartRate.getLegend().setEnabled(false);
        binding.chartRate.setFitBars(true);
        YAxis rateAxis = binding.chartRate.getAxisLeft();
        rateAxis.setAxisMaximum(100f);
        rateAxis.setLabelCount(6, true);
        rateAxis.setValueFormatter(PERCENT_FORMATTER);

        binding.chartPriority.getDescription().setEnabled(false);
        binding.chartPriority.setTouchEnabled(false);
        binding.chartPriority.setNoDataText(getString(R.string.stats_no_data));
        binding.chartPriority.setNoDataTextColor(textColor);
        binding.chartPriority.setDrawEntryLabels(false);
        binding.chartPriority.setHoleRadius(50f);
        binding.chartPriority.setCenterTextSize(16f);
        binding.chartPriority.setCenterTextColor(
                ContextCompat.getColor(context, R.color.text_primary));
        binding.chartPriority.getLegend().setTextColor(textColor);
    }

    private void styleBarLine(BarLineChartBase<?> chart, int textColor) {
        chart.getDescription().setEnabled(false);
        chart.setTouchEnabled(false);
        chart.setNoDataText(getString(R.string.stats_no_data));
        chart.setNoDataTextColor(textColor);
        chart.getAxisRight().setEnabled(false);
        chart.getLegend().setTextColor(textColor);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setTextColor(textColor);

        YAxis yAxis = chart.getAxisLeft();
        yAxis.setAxisMinimum(0f);
        yAxis.setTextColor(textColor);
        yAxis.setGridColor(ContextCompat.getColor(requireContext(), R.color.surface_gray));
    }

    // ----- Affichage des données -----

    private void showResult(StatsResult result) {
        if (binding == null || result == null) {
            return;
        }
        showSummary(result);
        drawEnergy(result);
        drawCompleted(result);
        drawRate(result);
        drawPriority(result);
    }

    private void showSummary(StatsResult result) {
        binding.textStatsSummary.setText(getString(R.string.stats_summary,
                result.logCount, result.totalCompleted));
        if (result.sleepSamples == 0 || Double.isNaN(result.averageSleep)) {
            binding.textStatsSleep.setText(R.string.stats_sleep_none);
        } else {
            binding.textStatsSleep.setText(getString(R.string.stats_sleep_value,
                    EnergyFormat.sleep(result.averageSleep), result.sleepSamples));
        }
    }

    private void drawEnergy(StatsResult result) {
        List<Entry> energy = new ArrayList<>();
        List<Entry> fatigue = new ArrayList<>();
        for (int i = 0; i < result.labels.length; i++) {
            if (!Double.isNaN(result.energy[i])) {
                energy.add(new Entry(i, (float) result.energy[i]));
            }
            if (!Double.isNaN(result.fatigue[i])) {
                fatigue.add(new Entry(i, (float) result.fatigue[i]));
            }
        }
        if (energy.isEmpty() && fatigue.isEmpty()) {
            binding.chartEnergy.clear();
            binding.chartEnergy.invalidate();
            return;
        }

        LineData data = new LineData();
        if (!energy.isEmpty()) {
            data.addDataSet(lineSet(energy, getString(R.string.stats_legend_energy),
                    ContextCompat.getColor(requireContext(), R.color.turquoise)));
        }
        if (!fatigue.isEmpty()) {
            data.addDataSet(lineSet(fatigue, getString(R.string.stats_legend_fatigue),
                    ContextCompat.getColor(requireContext(), R.color.soft_purple)));
        }

        XAxis xAxis = binding.chartEnergy.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(result.labels));
        xAxis.setLabelCount(result.labels.length);
        xAxis.setAxisMinimum(-0.3f);
        xAxis.setAxisMaximum(result.labels.length - 1 + 0.3f);

        binding.chartEnergy.setData(data);
        binding.chartEnergy.invalidate();
    }

    private LineDataSet lineSet(List<Entry> entries, String label, int color) {
        LineDataSet set = new LineDataSet(entries, label);
        set.setColor(color);
        set.setCircleColor(color);
        set.setLineWidth(2.5f);
        set.setCircleRadius(4f);
        set.setDrawCircleHole(false);
        set.setDrawValues(false);
        return set;
    }

    private void drawCompleted(StatsResult result) {
        if (result.totalCompleted == 0) {
            binding.chartCompleted.clear();
            binding.chartCompleted.invalidate();
            return;
        }
        List<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < result.labels.length; i++) {
            entries.add(new BarEntry(i, result.completed[i]));
        }
        BarDataSet set = new BarDataSet(entries, getString(R.string.stats_legend_tasks));
        set.setColor(ContextCompat.getColor(requireContext(), R.color.turquoise));
        set.setValueTextSize(11f);
        set.setValueTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
        set.setValueFormatter(COUNT_ABOVE_BAR);

        BarData data = new BarData(set);
        data.setBarWidth(0.6f);

        XAxis xAxis = binding.chartCompleted.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(result.labels));
        xAxis.setLabelCount(result.labels.length);

        binding.chartCompleted.setData(data);
        binding.chartCompleted.invalidate();
    }

    private void drawRate(StatsResult result) {
        List<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < result.labels.length; i++) {
            if (!Double.isNaN(result.completionRate[i])) {
                entries.add(new BarEntry(i, (float) result.completionRate[i]));
            }
        }
        if (entries.isEmpty()) {
            binding.chartRate.clear();
            binding.chartRate.invalidate();
            return;
        }
        BarDataSet set = new BarDataSet(entries, getString(R.string.stats_legend_rate));
        set.setColor(ContextCompat.getColor(requireContext(), R.color.sky_blue));
        set.setValueTextSize(11f);
        set.setValueTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
        set.setValueFormatter(PERCENT_FORMATTER);

        BarData data = new BarData(set);
        data.setBarWidth(0.6f);

        XAxis xAxis = binding.chartRate.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(result.labels));
        xAxis.setLabelCount(result.labels.length);

        binding.chartRate.setData(data);
        binding.chartRate.invalidate();
    }

    private void drawPriority(StatsResult result) {
        Context context = requireContext();
        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        int total = 0;
        for (int i = 0; i < result.priorityCounts.length; i++) {
            int count = result.priorityCounts[i];
            if (count > 0) {
                int priority = i + 1; // 1 = basse ... 4 = urgente
                entries.add(new PieEntry(count, TaskLabels.priority(context, priority)));
                colors.add(TaskLabels.priorityColor(context, priority));
                total += count;
            }
        }
        if (entries.isEmpty()) {
            binding.chartPriority.clear();
            binding.chartPriority.invalidate();
            return;
        }
        PieDataSet set = new PieDataSet(entries, "");
        set.setColors(colors);
        set.setSliceSpace(2f);
        set.setValueTextSize(13f);
        set.setValueTextColor(ContextCompat.getColor(context, R.color.white));
        set.setValueFormatter(INT_FORMATTER);

        binding.chartPriority.setData(new PieData(set));
        binding.chartPriority.setCenterText(getString(R.string.stats_priority_center, total));
        binding.chartPriority.invalidate();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
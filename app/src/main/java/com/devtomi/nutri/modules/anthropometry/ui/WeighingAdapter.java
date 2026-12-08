package com.devtomi.nutri.modules.anthropometry.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.devtomi.nutri.databinding.ItemWeighingBinding;
import com.devtomi.nutri.modules.anthropometry.dto.response.WeighingResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class WeighingAdapter extends RecyclerView.Adapter<WeighingAdapter.ViewHolder> {

    public interface OnWeighingActionListener {
        void onDeleteWeighing(WeighingResponse weighing);
    }
    private List<WeighingResponse> weighingResponseList = new ArrayList<>();
    private final OnWeighingActionListener listener;

    public WeighingAdapter(OnWeighingActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public WeighingAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemWeighingBinding binding = ItemWeighingBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );

        return new WeighingAdapter.ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull WeighingAdapter.ViewHolder holder, int position) {
        WeighingResponse weighingResponse = weighingResponseList.get(position);

        holder.binding.tvDateWeighing.setText(formatDateOnly(weighingResponse.getWeighedAt()));

        String weightText = String.format(Locale.getDefault(), "%.2f", weighingResponse.getWeightKg());
        holder.binding.tvWeighingNow.setText(weightText);
        holder.binding.btnDelete.setOnClickListener(v -> listener.onDeleteWeighing(weighingResponse));
    }

    public void setWeighing(List<WeighingResponse> weighing) {
        this.weighingResponseList = weighing;
        notifyDataSetChanged();
    }

    public void addWeighing(List<WeighingResponse> weighing) {
        int startPosition = weighingResponseList.size();
        weighingResponseList.addAll(weighing);
        notifyItemRangeInserted(startPosition, weighing.size());
    }

    private String formatDateOnly(String date) {
        if (date == null) {
            return "";
        }

        return date.split("T")[0];
    }

    @Override
    public int getItemCount() {
        return weighingResponseList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemWeighingBinding binding;

        public ViewHolder(@NonNull ItemWeighingBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

}

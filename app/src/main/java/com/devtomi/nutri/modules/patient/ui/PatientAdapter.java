package com.devtomi.nutri.modules.patient.ui;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.devtomi.nutri.R;
import com.devtomi.nutri.databinding.ItemPatientsBinding;
import com.devtomi.nutri.modules.patient.Enum.EInvitationStatus;
import com.devtomi.nutri.modules.patient.dto.response.PatientResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PatientAdapter extends RecyclerView.Adapter<PatientAdapter.ViewHolder> {

    public interface OnPatientActionListener {
        void onEditPatient(PatientResponse patient);
        void onOpenWeighing(PatientResponse patient);
        void onOpenDiet(PatientResponse patient);
    }


    private List<PatientResponse> patients = new ArrayList<>();
    private final OnPatientActionListener listener;

    public PatientAdapter(OnPatientActionListener listener) {
        this.listener = listener;
    }


    @NonNull
    @Override
    public PatientAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPatientsBinding binding = ItemPatientsBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );

        return new ViewHolder(binding);
    }

    public void setPatients(List<PatientResponse> patients) {
        this.patients = patients;
        notifyDataSetChanged();
    }

    public void addPatients(List<PatientResponse> newPatients) {
        int startPosition = patients.size();
        patients.addAll(newPatients);
        notifyItemRangeInserted(startPosition, newPatients.size());
    }

    @Override
    public void onBindViewHolder(@NonNull PatientAdapter.ViewHolder holder, int position) {
        PatientResponse patient = patients.get(position);

        if (patient.getInvitationStatus() == EInvitationStatus.ACCEPTED) {
            holder.binding.btnInvite.setVisibility(View.GONE);
        } else {
            holder.binding.btnInvite.setVisibility(View.VISIBLE);
        }

        String fullName = patient.getFirstName() + " " + patient.getLastName();
        String initialsName = ("" + patient.getFirstName().charAt(0) + patient.getLastName().charAt(0)).toUpperCase();

        holder.binding.tvName.setText(initialsName);
        holder.binding.tvGender.setText(translateGender(patient.getGender()));
        holder.binding.tvFullName.setText(fullName);
        holder.binding.tvLastWeight.setText(formatDateOnly(patient.getLastWeighingDate()));

        bindPatientStatus(holder.binding, patient.isActive());
        bindBmiStatus(holder.binding, patient.getBmi());

        holder.binding.imgBtnMore.setOnClickListener(view -> showPopupMenu(view, patient));
        holder.binding.btnWeighing.setOnClickListener(view -> listener.onOpenWeighing(patient));
    }

    private void showPopupMenu(View anchorView, PatientResponse patient) {
        PopupMenu popup = new PopupMenu(anchorView.getContext(), anchorView);
        popup.getMenuInflater().inflate(R.menu.submenu_patient, popup.getMenu());

        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() != R.id.action_edit_patient){
                return false;
            }

            listener.onEditPatient(patient);
            return true;
        });

        popup.show();
    }

    private String formatDateOnly(String date) {
        if (date == null) {
            return "";
        }

        return date.split("T")[0];
    }

    private String translateGender(String gender) {

        if ("MALE".equalsIgnoreCase(gender) || "MASCULINO".equalsIgnoreCase(gender)) {
            return "Masculino";
        }

        if ("FEMALE".equalsIgnoreCase(gender) || "FEMENINO".equalsIgnoreCase(gender)) {
            return "Femenino";
        }

        return gender;
    }

    private void bindPatientStatus(ItemPatientsBinding binding, boolean active) {
        if (active) {
            binding.tvStatusPatient.setText("En vigencia");
            binding.tvStatusPatient.setBackgroundColor(Color.parseColor("#A5EFBE"));
            binding.tvStatusPatient.setTextColor(Color.parseColor("#006A38"));
            return;
        }

        binding.tvStatusPatient.setText("Inactivo");
        binding.tvStatusPatient.setBackgroundColor(Color.parseColor("#F29191"));
        binding.tvStatusPatient.setTextColor(Color.parseColor("#991B1B"));
    }

    private void bindBmiStatus(ItemPatientsBinding binding, Double bmi) {
        if (bmi == null) {
            binding.tvIMC.setText("-");
            binding.tvIMC.setTextColor(Color.parseColor("#64748B"));
            binding.tvStatusIMC.setText("Sin datos");
            binding.tvStatusIMC.setBackgroundColor(Color.parseColor("#E5E7EB"));
            binding.tvStatusIMC.setTextColor(Color.parseColor("#4B5563"));
            return;
        }

        binding.tvIMC.setText(String.format(Locale.getDefault(), "%.1f", bmi));

        if (bmi < 18.5) {
            applyBmiStatus(binding, "Bajo peso", "#FDE68A", "#92400E");
            return;
        }

        if (bmi < 25.0) {
            applyBmiStatus(binding, "Saludable", "#A5EFBE", "#006A38");
            return;
        }

        if (bmi < 30.0) {
            applyBmiStatus(binding, "Sobrepeso", "#FED7AA", "#9A3412");
            return;
        }

        applyBmiStatus(binding, "Obesidad", "#F29191", "#991B1B");
    }

    private void applyBmiStatus(
            ItemPatientsBinding binding,
            String status,
            String backgroundColor,
            String textColor
    ) {
        binding.tvIMC.setTextColor(Color.parseColor(textColor));
        binding.tvStatusIMC.setText(status);
        binding.tvStatusIMC.setBackgroundColor(Color.parseColor(backgroundColor));
        binding.tvStatusIMC.setTextColor(Color.parseColor(textColor));
    }

    @Override
    public int getItemCount() {
        return patients.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemPatientsBinding binding;

        public ViewHolder(@NonNull ItemPatientsBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

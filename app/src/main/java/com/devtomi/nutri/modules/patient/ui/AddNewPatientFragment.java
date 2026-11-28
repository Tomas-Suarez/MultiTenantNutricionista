package com.devtomi.nutri.modules.patient.ui;

import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import com.devtomi.nutri.databinding.FragmentAddNewPatientBinding;
import com.devtomi.nutri.modules.patient.dto.request.CreatePatientDTO;
import com.devtomi.nutri.modules.patient.dto.request.UpdatePatientDTO;
import com.devtomi.nutri.modules.patient.dto.response.GoalResponse;
import com.devtomi.nutri.modules.patient.dto.response.PathologyResponse;
import com.devtomi.nutri.modules.patient.dto.response.PatientResponse;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class AddNewPatientFragment extends Fragment {

    private AddNewPatientViewModel viewModel;
    private FragmentAddNewPatientBinding binding;

    private UUID editingPatientId = null;
    private static final int PAGE_SIZE = 5;

    private final List<PathologyResponse> allPathologies = new ArrayList<>();
    private final List<PathologyResponse> filteredPathologies = new ArrayList<>();
    private final Set<UUID> selectedPathologyIds = new HashSet<>();
    private int visiblePathologiesCount = PAGE_SIZE;

    private final List<GoalResponse> allGoals = new ArrayList<>();
    private final List<GoalResponse> filteredGoals = new ArrayList<>();
    private UUID selectedGoalId = null;
    private int visibleGoalsCount = PAGE_SIZE;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAddNewPatientBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(AddNewPatientViewModel.class);

        checkEditMode();
        setupGenderDropdown();
        setupPathologies();
        setupGoals();

        setupListeners();
        setupObservers();

        viewModel.loadPathologies();
        viewModel.loadGoals();
    }

    private void checkEditMode() {
        if (getArguments() == null) {
            return;
        }

        String idStr = getArguments().getString("patientId");
        if (idStr == null || idStr.isEmpty()) {
            return;
        }

        try {
            editingPatientId = UUID.fromString(idStr);
            binding.btnConfirm.setText("Guardar cambios");
            viewModel.loadPatientById(editingPatientId);
        } catch (IllegalArgumentException ignored) {
            editingPatientId = null;
        }
    }

    private void editPatientForm(PatientResponse patient) {
        if (patient == null) {
            return;
        }

        binding.etName.setText(patient.getFirstName());
        binding.etLastname.setText(patient.getLastName());
        binding.etPhone.setText(patient.getPhoneNumber());

        if (patient.getInitialWeight() != null) {
            binding.etInitialWeight.setText(String.valueOf(patient.getInitialWeight()));
        }
        if (patient.getHeightCm() != null) {
            binding.etHeight.setText(String.valueOf(patient.getHeightCm()));
        }

        if ("MALE".equals(patient.getGender()) || "Masculino".equals(patient.getGender())) {
            binding.actvGender.setText("Masculino", false);
        } else if ("FEMALE".equals(patient.getGender()) || "Femenino".equals(patient.getGender())) {
            binding.actvGender.setText("Femenino", false);
        }

        if (patient.getGoal() != null && patient.getGoal().getId() != null) {
            selectedGoalId = UUID.fromString(patient.getGoal().getId());
            renderGoalChips();
        }

        if (patient.getPathologyList() != null) {
            selectedPathologyIds.clear();
            patient.getPathologyList().stream()
                    .map(PathologyResponse::getId)
                    .map(UUID::fromString)
                    .forEach(selectedPathologyIds::add);
            renderPathologyChips();
        }
    }

    private void setupGenderDropdown() {
        String[] genders = {"Masculino", "Femenino"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                genders
        );
        binding.actvGender.setAdapter(adapter);
    }

    private void setupPathologies() {
        binding.btnLoadMorePathologies.setOnClickListener(v -> {
            visiblePathologiesCount += PAGE_SIZE;
            renderPathologyChips();
        });

        binding.etPathologies.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterPathologies(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterPathologies(String query) {
        filteredPathologies.clear();

        allPathologies.stream()
                .filter(item -> query.isEmpty() || item.getName().contains(query))
                .forEach(filteredPathologies::add);

        visiblePathologiesCount = PAGE_SIZE;
        renderPathologyChips();
    }

    private void renderPathologyChips() {
        binding.chipGroupPathologies.removeAllViews();

        filteredPathologies.stream()
                .limit(visiblePathologiesCount)
                .map(this::createPathologyChip)
                .forEach(binding.chipGroupPathologies::addView);

        binding.btnLoadMorePathologies.setVisibility(
                visiblePathologiesCount >= filteredPathologies.size() ? View.GONE : View.VISIBLE
        );
    }

    private Chip createPathologyChip(PathologyResponse pathology) {
        UUID pathologyId = UUID.fromString(pathology.getId());

        Chip chip = new Chip(requireContext());
        chip.setText(pathology.getName());
        chip.setCheckable(true);
        chip.setCheckedIconVisible(false);
        chip.setChecked(selectedPathologyIds.contains(pathologyId));

        chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedPathologyIds.add(pathologyId);
            } else {
                selectedPathologyIds.remove(pathologyId);
            }
        });

        return chip;
    }

    private void setupGoals() {
        binding.btnLoadMoreGoals.setOnClickListener(v -> {
            visibleGoalsCount += PAGE_SIZE;
            renderGoalChips();
        });

        binding.etGoal.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterGoals(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterGoals(String query) {
        filteredGoals.clear();

        allGoals.stream()
                .filter(item -> query.isEmpty() || item.getName().contains(query))
                .forEach(filteredGoals::add);

        visibleGoalsCount = PAGE_SIZE;
        renderGoalChips();
    }

    private void renderGoalChips() {
        binding.chipGroupGoals.removeAllViews();

        filteredGoals.stream()
                .limit(visibleGoalsCount)
                .map(this::createGoalChip)
                .forEach(binding.chipGroupGoals::addView);

        binding.btnLoadMoreGoals.setVisibility(
                visibleGoalsCount >= filteredGoals.size() ? View.GONE : View.VISIBLE
        );
    }

    private Chip createGoalChip(GoalResponse goal) {
        UUID goalId = UUID.fromString(goal.getId());

        Chip chip = new Chip(requireContext());
        chip.setText(goal.getName());
        chip.setCheckable(true);
        chip.setCheckedIconVisible(false);
        chip.setChecked(goalId.equals(selectedGoalId));

        chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedGoalId = goalId;
            } else if (goalId.equals(selectedGoalId)) {
                selectedGoalId = null;
            }
        });

        return chip;
    }

    private void submitForm() {
        String firstName = binding.etName.getText().toString();
        String lastName = binding.etLastname.getText().toString();
        String phone = binding.etPhone.getText().toString();

        String selectedGender = binding.actvGender.getText().toString();
        String gender = "";
        if ("Masculino".equals(selectedGender)) {
            gender = "MALE";
        } else if ("Femenino".equals(selectedGender)) {
            gender = "FEMALE";
        }

        String weightStr = binding.etInitialWeight.getText().toString();
        String heightStr = binding.etHeight.getText().toString();
        Double weight = weightStr.isEmpty() ? null : Double.valueOf(weightStr);
        Double height = heightStr.isEmpty() ? null : Double.valueOf(heightStr);

        if (editingPatientId == null) {
            CreatePatientDTO dto = new CreatePatientDTO(
                    firstName, lastName, phone, gender, weight, height, selectedGoalId, new HashSet<>(selectedPathologyIds)
            );
            viewModel.addNewPatient(dto);
        } else {
            UpdatePatientDTO dto = new UpdatePatientDTO(
                    firstName, lastName, phone, gender, weight, height, selectedGoalId, new HashSet<>(selectedPathologyIds)
            );
            viewModel.updatePatient(editingPatientId, dto);
        }
    }

    private void setupListeners() {
        binding.btnConfirm.setOnClickListener(v -> submitForm());
    }

    private void setupObservers() {
        viewModel.getPathologiesList().observe(getViewLifecycleOwner(), pathologies -> {
            allPathologies.clear();
            allPathologies.addAll(pathologies);
            filterPathologies(binding.etPathologies.getText().toString());
        });

        viewModel.getGoalsList().observe(getViewLifecycleOwner(), goals -> {
            allGoals.clear();
            allGoals.addAll(goals);
            filterGoals(binding.etGoal.getText().toString());
        });

        viewModel.getPatientToEdit().observe(getViewLifecycleOwner(), this::editPatientForm);

        viewModel.getSavedPatient().observe(getViewLifecycleOwner(), patient -> {
            Toast.makeText(requireContext(), "Paciente " + patient.getFirstName() + " " + patient.getLastName() + " guardado!", Toast.LENGTH_SHORT).show();
            Navigation.findNavController(requireView()).popBackStack();
        });

        viewModel.getErrorResult().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
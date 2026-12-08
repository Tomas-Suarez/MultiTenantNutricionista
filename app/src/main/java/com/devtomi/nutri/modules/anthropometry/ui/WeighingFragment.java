package com.devtomi.nutri.modules.anthropometry.ui;

import static com.devtomi.nutri.shared.constants.PaginationConstants.DEFAULT_PAGE;
import static com.devtomi.nutri.shared.constants.PaginationConstants.SCROLL_THRESHOLD;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.devtomi.nutri.databinding.FragmentWeighingBinding;
import com.devtomi.nutri.modules.anthropometry.dto.request.CreateWeighingDTO;
import com.devtomi.nutri.modules.anthropometry.dto.response.WeighingResponse;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class WeighingFragment extends Fragment {
    private WeighingViewModel weighingViewModel;
    private WeighingAdapter weighingAdapter;
    private FragmentWeighingBinding binding;

    private UUID patientId;
    private double initialWeight;
    private double heightCm;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentWeighingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        weighingViewModel = new ViewModelProvider(this).get(WeighingViewModel.class);

        loadPatientData();
        setupRecyclerView();
        configObservers();
        setupListeners();

        weighingViewModel.getWeighingsByPatient(patientId, DEFAULT_PAGE);
    }

    private void loadPatientData() {
        Bundle args = requireArguments();
        patientId = UUID.fromString(args.getString("patientId"));

        String fullName = args.getString("fullName");
        String goalName = args.getString("goalName");
        this.heightCm = args.getDouble("heightCm");
        this.initialWeight = args.getDouble("initialWeight");

        binding.tvName.setText(fullName);
        binding.tvGoal.setText(goalName);
        binding.tvWeighingPrevious.setText(String.format(Locale.getDefault(), "%.1f", initialWeight));
        binding.tvIMC.setText(calculateBmi(initialWeight));
    }

    private String calculateBmi(double weightKg) {
        double heightMeters = heightCm / 100.0;
        double bmi = weightKg / (heightMeters * heightMeters);

        return String.format(Locale.getDefault(), "%.1f", bmi);
    }

    private void setupRecyclerView() {
        weighingAdapter = new WeighingAdapter(weighing -> {
            Toast.makeText(requireContext(), "Eliminar pesaje", Toast.LENGTH_SHORT).show();
        });

        binding.rvHistoryWeighing.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvHistoryWeighing.setAdapter(weighingAdapter);

        binding.rvHistoryWeighing.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                if (dy <= 0) {
                    return;
                }

                LinearLayoutManager layoutManager =
                        (LinearLayoutManager) recyclerView.getLayoutManager();

                int lastVisibleItem = layoutManager.findLastVisibleItemPosition();
                int totalItems = layoutManager.getItemCount();

                if (lastVisibleItem >= totalItems - SCROLL_THRESHOLD) {
                    weighingViewModel.loadNextPage();
                }
            }
        });
    }

    private void setupListeners() {
        binding.btnSubmit.setOnClickListener(v -> {
            double weightKg = Double.parseDouble(binding.etWeighing.getText().toString().trim());
            String nowIso = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
                    .format(new Date());

            CreateWeighingDTO dto = new CreateWeighingDTO();
            dto.setPatientId(patientId);
            dto.setWeightKg(weightKg);
            dto.setWeighedAt(nowIso);

            weighingViewModel.createWeighing(dto);
        });
    }

    private void configObservers() {
        weighingViewModel.getWeighings().observe(getViewLifecycleOwner(), weighings -> {
            if (weighings == null) {
                return;
            }

            int currentSize = weighingAdapter.getItemCount();

            if (currentSize == 0) {
                weighingAdapter.setWeighing(weighings);
                return;
            }

            if (weighings.size() > currentSize) {
                List<WeighingResponse> newWeighings = new ArrayList<>(
                        weighings.subList(currentSize, weighings.size())
                );
                weighingAdapter.addWeighing(newWeighings);
                return;
            }

            weighingAdapter.setWeighing(weighings);
        });

        weighingViewModel.getCreatedWeighing().observe(getViewLifecycleOwner(), weighing -> {
            if (weighing == null) {
                return;
            }

            Toast.makeText(requireContext(), "Pesaje registrado!", Toast.LENGTH_SHORT).show();

            binding.etWeighing.setText("");
            binding.tvWeighingPrevious.setText(String.format(Locale.getDefault(), "%.1f", weighing.getWeightKg()));
            String[] dateParts = weighing.getWeighedAt().split("T")[0].split("-");
            binding.tvDateWeighingPrevious.setText(dateParts[2] + "/" + dateParts[1] + "/" + dateParts[0]);
            binding.tvIMC.setText(calculateBmi(weighing.getWeightKg()));

            weighingAdapter.setWeighing(new ArrayList<>());

            weighingViewModel.getWeighingsByPatient(patientId, DEFAULT_PAGE);
        });

        weighingViewModel.getErrorResult().observe(getViewLifecycleOwner(), message -> {
            if (message != null && !message.isEmpty()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
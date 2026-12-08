package com.devtomi.nutri.modules.patient.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.devtomi.nutri.R;
import com.devtomi.nutri.databinding.FragmentPatientListBinding;
import com.devtomi.nutri.modules.patient.dto.response.PatientResponse;

import java.util.ArrayList;
import java.util.List;

import static com.devtomi.nutri.shared.constants.PaginationConstants.DEFAULT_PAGE;
import static com.devtomi.nutri.shared.constants.PaginationConstants.SCROLL_THRESHOLD;

public class PatientListFragment extends Fragment {
    private PatientListViewModel patientListViewModel;
    private PatientAdapter patientAdapter;
    private FragmentPatientListBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPatientListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        patientListViewModel = new ViewModelProvider(this).get(PatientListViewModel.class);

        setupRecyclerView();
        configObservers();
        setupListeners();

        patientListViewModel.getListPatients(DEFAULT_PAGE);
    }

    private void setupListeners(){
        binding.btnNewPatient.setOnClickListener(v-> {
            Navigation.findNavController(v).navigate(R.id.action_patientListFragment_to_addNewPatientFragment);
        });
    }

    private void setupRecyclerView() {
        patientAdapter = new PatientAdapter(new PatientAdapter.OnPatientActionListener() {
            @Override
            public void onEditPatient(PatientResponse patient) {
                Bundle args = new Bundle();
                args.putString("patientId", patient.getId());

                Navigation.findNavController(requireView())
                        .navigate(R.id.action_patientListFragment_to_addNewPatientFragment, args);
            }

            @Override
            public void onOpenWeighing(PatientResponse patient) {
                Bundle args = new Bundle();
                args.putString("patientId", patient.getId());
                args.putString("fullName", patient.getFirstName() + " " + patient.getLastName());
                args.putDouble("heightCm", patient.getHeightCm());
                args.putDouble("initialWeight", patient.getInitialWeight());
                args.putString("goalName", patient.getGoal().getName());

                Navigation.findNavController(requireView())
                        .navigate(R.id.action_patientListFragment_to_weighingFragment, args);
            }

            @Override
            public void onOpenDiet(PatientResponse patient) {
                Bundle args = new Bundle();
                args.putString("patientId", patient.getId());
                //TODO: Luego lo hago
            }
        });

        binding.rvListPatients.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvListPatients.setAdapter(patientAdapter);

        binding.rvListPatients.addOnScrollListener(new RecyclerView.OnScrollListener() {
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
                    patientListViewModel.loadNextPage();
                }
            }
        });
    }

    private void configObservers() {
        patientListViewModel.getPatients().observe(getViewLifecycleOwner(), patients -> {
            if (patients == null) {
                return;
            }

            int currentSize = patientAdapter.getItemCount();

            if (currentSize == 0) {
                patientAdapter.setPatients(patients);
                return;
            }

            if (patients.size() > currentSize) {
                List<PatientResponse> newPatients = new ArrayList<>(
                        patients.subList(currentSize, patients.size())
                );
                patientAdapter.addPatients(newPatients);
                return;
            }

            patientAdapter.setPatients(patients);
        });

        patientListViewModel.getErrorResult().observe(getViewLifecycleOwner(), message -> {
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

package com.devtomi.nutri.modules.patient.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.devtomi.nutri.core.network.ApiClient;
import com.devtomi.nutri.modules.patient.dto.request.CreatePatientDTO;
import com.devtomi.nutri.modules.patient.dto.request.UpdatePatientDTO;
import com.devtomi.nutri.modules.patient.dto.response.GoalResponse;
import com.devtomi.nutri.modules.patient.dto.response.PathologyResponse;
import com.devtomi.nutri.modules.patient.dto.response.PatientResponse;
import com.devtomi.nutri.modules.patient.network.PatientApiService;

import java.util.List;
import java.util.UUID;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddNewPatientViewModel extends AndroidViewModel {

    private final PatientApiService patientApiService;

    private final MutableLiveData<PatientResponse> savedPatient = new MutableLiveData<>();
    private final MutableLiveData<PatientResponse> patientToEdit = new MutableLiveData<>();
    private final MutableLiveData<List<GoalResponse>> goalsList = new MutableLiveData<>();
    private final MutableLiveData<List<PathologyResponse>> pathologiesList = new MutableLiveData<>();
    private final MutableLiveData<String> errorResult = new MutableLiveData<>();

    public AddNewPatientViewModel(@NonNull Application application) {
        super(application);
        this.patientApiService = ApiClient.getClient(application).create(PatientApiService.class);
    }

    public LiveData<PatientResponse> getSavedPatient() {
        return savedPatient;
    }

    public LiveData<PatientResponse> getPatientToEdit() {
        return patientToEdit;
    }

    public LiveData<List<GoalResponse>> getGoalsList() {
        return goalsList;
    }

    public LiveData<List<PathologyResponse>> getPathologiesList() {
        return pathologiesList;
    }

    public LiveData<String> getErrorResult() {
        return errorResult;
    }

    public void loadGoals() {
        patientApiService.getGoals().enqueue(new Callback<List<GoalResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<GoalResponse>> call, @NonNull Response<List<GoalResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    goalsList.setValue(response.body());
                } else {
                    errorResult.setValue("Error al cargar objetivos");
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<GoalResponse>> call, @NonNull Throwable throwable) {
                errorResult.setValue(throwable.getMessage());
            }
        });
    }

    public void loadPathologies() {
        patientApiService.getPathologies().enqueue(new Callback<List<PathologyResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<PathologyResponse>> call, @NonNull Response<List<PathologyResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    pathologiesList.setValue(response.body());
                } else {
                    errorResult.setValue("Error al cargar patologías");
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<PathologyResponse>> call, @NonNull Throwable throwable) {
                errorResult.setValue(throwable.getMessage());
            }
        });
    }

    public void loadPatientById(UUID patientId) {
        if (patientId == null) return;

        patientApiService.getPatientById(patientId).enqueue(new Callback<PatientResponse>() {
            @Override
            public void onResponse(@NonNull Call<PatientResponse> call, @NonNull Response<PatientResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    patientToEdit.setValue(response.body());
                } else {
                    errorResult.setValue("Error al obtener el paciente");
                }
            }

            @Override
            public void onFailure(@NonNull Call<PatientResponse> call, @NonNull Throwable throwable) {
                errorResult.setValue(throwable.getMessage());
            }
        });
    }

    public void addNewPatient(CreatePatientDTO dto) {
        if (dto == null) {
            errorResult.setValue("Datos del paciente no válidos");
            return;
        }

        if (!validateFields(dto.getFirstName(), dto.getLastName(), dto.getPhoneNumber(),
                dto.getGender(), dto.getInitialWeight(), dto.getHeightCm(), dto.getGoalId())) {
            return;
        }

        patientApiService.createPatient(dto).enqueue(new Callback<PatientResponse>() {
            @Override
            public void onResponse(@NonNull Call<PatientResponse> call, @NonNull Response<PatientResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    savedPatient.setValue(response.body());
                } else {
                    errorResult.setValue("Error al registrar el paciente");
                }
            }

            @Override
            public void onFailure(@NonNull Call<PatientResponse> call, @NonNull Throwable throwable) {
                errorResult.setValue(throwable.getMessage());
            }
        });
    }

    public void updatePatient(UUID patientId, UpdatePatientDTO dto) {
        if (patientId == null || dto == null) {
            errorResult.setValue("Datos de actualización no válidos");
            return;
        }

        if (!validateFields(dto.getFirstName(), dto.getLastName(), dto.getPhoneNumber(),
                dto.getGender(), dto.getInitialWeight(), dto.getHeightCm(), dto.getGoalId())) {
            return;
        }

        patientApiService.updatePatient(patientId, dto).enqueue(new Callback<PatientResponse>() {
            @Override
            public void onResponse(@NonNull Call<PatientResponse> call, @NonNull Response<PatientResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    savedPatient.setValue(response.body());
                } else {
                    errorResult.setValue("Error al actualizar el paciente");
                }
            }

            @Override
            public void onFailure(@NonNull Call<PatientResponse> call, @NonNull Throwable throwable) {
                errorResult.setValue(throwable.getMessage());
            }
        });
    }

    private boolean validateFields(String firstName, String lastName, String phoneNumber,
                                   String gender, Double initialWeight, Double heightCm, UUID goalId) {

        if (firstName == null || firstName.isEmpty()) {
            errorResult.setValue("El nombre es obligatorio");
            return false;
        }
        if (firstName.length() < 2 || firstName.length() > 100) {
            errorResult.setValue("El nombre debe tener entre 2 y 100 caracteres");
            return false;
        }

        if (lastName == null || lastName.isEmpty()) {
            errorResult.setValue("El apellido es obligatorio");
            return false;
        }

        if (lastName.length() < 2 || lastName.length() > 100) {
            errorResult.setValue("El apellido debe tener entre 2 y 100 caracteres");
            return false;
        }

        if (phoneNumber != null && phoneNumber.length() > 20) {
            errorResult.setValue("El teléfono no puede superar los 20 caracteres");
            return false;
        }

        if (gender == null || gender.isEmpty()) {
            errorResult.setValue("El género es obligatorio");
            return false;
        }

        if (initialWeight == null || initialWeight <= 0) {
            errorResult.setValue("Ingresa un peso inicial válido mayor a 0");
            return false;
        }

        if (heightCm == null || heightCm <= 0) {
            errorResult.setValue("Ingresa una altura válida mayor a 0");
            return false;
        }

        if (goalId == null) {
            errorResult.setValue("El objetivo es obligatorio");
            return false;
        }

        return true;
    }
}
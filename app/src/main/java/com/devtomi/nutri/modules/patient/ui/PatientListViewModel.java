package com.devtomi.nutri.modules.patient.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.devtomi.nutri.core.network.ApiClient;
import com.devtomi.nutri.modules.patient.dto.response.PatientResponse;
import com.devtomi.nutri.modules.patient.network.PatientApiService;
import com.devtomi.nutri.shared.constants.PaginationConstants;
import com.devtomi.nutri.shared.dto.response.PageResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PatientListViewModel extends AndroidViewModel {

    private final PatientApiService patientApiService;
    private final MutableLiveData<List<PatientResponse>> patients = new MutableLiveData<>();
    private final MutableLiveData<String> errorResult = new MutableLiveData<>();

    private int currentPage = PaginationConstants.DEFAULT_PAGE;
    private final int pageSize = PaginationConstants.DEFAULT_SIZE;
    private boolean isLoading = false;
    private boolean isLastPage = false;
    private boolean hasLoadedInitialPage = false;

    public PatientListViewModel(@NonNull Application application) {
        super(application);
        this.patientApiService = ApiClient.getClient(application).create(PatientApiService.class);
    }

    public LiveData<List<PatientResponse>> getPatients() {
        return patients;
    }

    public LiveData<String> getErrorResult() {
        return errorResult;
    }


    public void getListPatients(int page) {
        currentPage = page;
        isLastPage = false;
        hasLoadedInitialPage = false;
        loadPatients(page, false);
    }

    public void loadNextPage() {
        if (isLoading || isLastPage || !hasLoadedInitialPage) {
            return;
        }

        loadPatients(currentPage + 1, true);
    }

    private void loadPatients(int page, boolean append) {
        isLoading = true;

        patientApiService.getPatients(
                null,
                null,
                null,
                null,
                page,
                pageSize
        ).enqueue(new Callback<PageResponse<PatientResponse>>() {
            @Override
            public void onResponse(@NonNull Call<PageResponse<PatientResponse>> call,
                                   @NonNull Response<PageResponse<PatientResponse>> response) {
                isLoading = false;

                if (!response.isSuccessful() || response.body() == null) {
                    errorResult.setValue("Error al obtener pacientes");
                    return;
                }

                PageResponse<PatientResponse> pageResponse = response.body();
                List<PatientResponse> newPatients = pageResponse.getContent();
                hasLoadedInitialPage = true;

                if (append) {
                    List<PatientResponse> allPatients = new ArrayList<>();

                    if (patients.getValue() != null) {
                        allPatients.addAll(patients.getValue());
                    }

                    allPatients.addAll(newPatients);
                    patients.setValue(allPatients);
                } else {
                    patients.setValue(newPatients);
                }

                currentPage = pageResponse.getPage();
                isLastPage = pageResponse.getTotalPages() == 0
                        || pageResponse.getPage() >= pageResponse.getTotalPages() - 1
                        || newPatients.size() < pageSize;
            }

            @Override
            public void onFailure(@NonNull Call<PageResponse<PatientResponse>> call,
                                  @NonNull Throwable throwable) {
                isLoading = false;
                errorResult.setValue("Error de conexión: " + throwable.getMessage());
            }
        });
    }
}

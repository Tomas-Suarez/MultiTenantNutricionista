package com.devtomi.nutri.modules.anthropometry.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.devtomi.nutri.core.network.ApiClient;
import com.devtomi.nutri.modules.anthropometry.dto.request.CreateWeighingDTO;
import com.devtomi.nutri.modules.anthropometry.dto.response.WeighingResponse;
import com.devtomi.nutri.modules.anthropometry.network.WeighingApiService;
import com.devtomi.nutri.shared.constants.PaginationConstants;
import com.devtomi.nutri.shared.dto.response.PageResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WeighingViewModel extends AndroidViewModel {

    private final WeighingApiService apiService;
    private final MutableLiveData<List<WeighingResponse>> weighings = new MutableLiveData<>();
    private final MutableLiveData<WeighingResponse> createdWeighing = new MutableLiveData<>();
    private final MutableLiveData<String> errorResult = new MutableLiveData<>();

    private UUID currentPatientId;
    private int currentPage = PaginationConstants.DEFAULT_PAGE;
    private final int pageSize = PaginationConstants.DEFAULT_SIZE;
    private boolean isLoading = false;
    private boolean isLastPage = false;
    private boolean hasLoadedInitialPage = false;

    public WeighingViewModel(@NonNull Application application) {
        super(application);
        this.apiService = ApiClient.getClient(application).create(WeighingApiService.class);
    }

    public LiveData<List<WeighingResponse>> getWeighings() {
        return weighings;
    }

    public LiveData<WeighingResponse> getCreatedWeighing() {
        return createdWeighing;
    }

    public LiveData<String> getErrorResult() {
        return errorResult;
    }

    public void getWeighingsByPatient(UUID patientId, int page) {
        this.currentPatientId = patientId;
        this.currentPage = page;
        this.isLastPage = false;
        this.hasLoadedInitialPage = false;
        loadWeighings(page, false);
    }

    public void loadNextPage() {
        if (isLoading || isLastPage || !hasLoadedInitialPage || currentPatientId == null) {
            return;
        }
        loadWeighings(currentPage + 1, true);
    }

    private void loadWeighings(int page, boolean append) {
        isLoading = true;

        apiService.getPatientWeighings(
                currentPatientId.toString(),
                page,
                pageSize,
                null,
                null
        ).enqueue(new Callback<PageResponse<WeighingResponse>>() {
            @Override
            public void onResponse(@NonNull Call<PageResponse<WeighingResponse>> call,
                                   @NonNull Response<PageResponse<WeighingResponse>> response) {
                isLoading = false;

                if (!response.isSuccessful() || response.body() == null) {
                    errorResult.setValue("Error al obtener historial de pesajes");
                    return;
                }

                PageResponse<WeighingResponse> pageResponse = response.body();
                List<WeighingResponse> newWeighings = pageResponse.getContent();
                hasLoadedInitialPage = true;

                if (append) {
                    List<WeighingResponse> allWeighings = new ArrayList<>();
                    if (weighings.getValue() != null) {
                        allWeighings.addAll(weighings.getValue());
                    }
                    allWeighings.addAll(newWeighings);
                    weighings.setValue(allWeighings);
                } else {
                    weighings.setValue(newWeighings);
                }

                currentPage = pageResponse.getPage();
                isLastPage = pageResponse.getTotalPages() == 0
                        || pageResponse.getPage() >= pageResponse.getTotalPages() - 1
                        || newWeighings.size() < pageSize;
            }

            @Override
            public void onFailure(@NonNull Call<PageResponse<WeighingResponse>> call,
                                  @NonNull Throwable throwable) {
                isLoading = false;
                errorResult.setValue("Error de conexión: " + throwable.getMessage());
            }
        });
    }

    public void createWeighing(CreateWeighingDTO dto) {
        if (dto == null) {
            errorResult.setValue("Datos del pesaje no válidos");
            return;
        }

        if (!validateFields(dto.getWeightKg())) {
            return;
        }

        apiService.createWeighing(dto).enqueue(new Callback<WeighingResponse>() {
            @Override
            public void onResponse(@NonNull Call<WeighingResponse> call,
                                   @NonNull Response<WeighingResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    createdWeighing.setValue(response.body());
                } else {
                    errorResult.setValue("Error al registrar el pesaje");
                }
            }

            @Override
            public void onFailure(@NonNull Call<WeighingResponse> call,
                                  @NonNull Throwable throwable) {
                errorResult.setValue("Error de conexión: " + throwable.getMessage());
            }
        });
    }

    private boolean validateFields(Double weightKg) {

        if (weightKg == null || weightKg <= 0) {
            errorResult.setValue("Ingresa un peso válido mayor a 0");
            return false;
        }

        return true;
    }
}
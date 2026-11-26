package com.devtomi.nutri.modules.patient.network;

import com.devtomi.nutri.modules.patient.dto.request.CreatePatientDTO;
import com.devtomi.nutri.modules.patient.dto.request.UpdatePatientDTO;
import com.devtomi.nutri.modules.patient.dto.response.GoalResponse;
import com.devtomi.nutri.modules.patient.dto.response.PathologyResponse;
import com.devtomi.nutri.modules.patient.dto.response.PatientResponse;
import com.devtomi.nutri.shared.dto.response.PageResponse;

import java.util.List;
import java.util.UUID;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface PatientApiService {

    @GET("api/v1/patients")
    Call<PageResponse<PatientResponse>> getPatients(
            @Query("search") String search,
            @Query("gender") String gender,
            @Query("goalId") String goalId,
            @Query("invitationStatus") String invitationStatus,
            @Query("page") int page,
            @Query("size") int size
    );

    @POST("api/v1/patients")
    Call<PatientResponse> createPatient(@Body CreatePatientDTO createPatientDTO);

    @GET("api/v1/patients/{id}")
    Call<PatientResponse> getPatientById(@Path("id") UUID id);

    @PUT("api/v1/patients/{id}")
    Call<PatientResponse> updatePatient(@Path("id") UUID id, @Body UpdatePatientDTO updatePatientDTO);

    @GET("api/v1/goals")
    Call<List<GoalResponse>> getGoals();

    @GET("api/v1/pathologies")
    Call<List<PathologyResponse>> getPathologies();
}
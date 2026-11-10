package com.devtomi.nutri.modules.patient.network;

import com.devtomi.nutri.modules.patient.dto.response.PatientResponse;
import com.devtomi.nutri.shared.dto.response.PageResponse;

import retrofit2.Call;
import retrofit2.http.GET;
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
}

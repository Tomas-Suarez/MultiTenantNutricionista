package com.devtomi.nutri.modules.anthropometry.network;

import com.devtomi.nutri.modules.anthropometry.dto.request.CreateWeighingDTO;
import com.devtomi.nutri.modules.anthropometry.dto.response.WeighingResponse;
import com.devtomi.nutri.shared.dto.response.PageResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface WeighingApiService {

    @GET("api/v1/weighings/patient/{patientId}")
    Call<PageResponse<WeighingResponse>> getPatientWeighings(
            @Path("patientId") String patientId,
            @Query("page") int page,
            @Query("size") int size,
            @Query("startDate") String startDate,
            @Query("endDate") String endDate
    );

    @POST("api/v1/weighings")
    Call<WeighingResponse> createWeighing(@Body CreateWeighingDTO dto);
}
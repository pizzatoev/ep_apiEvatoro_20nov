package com.example.ep_apisql_20nov.utils;

import com.example.ep_apisql_20nov.models.Empresa;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {
    
    String BASE_URL = "http://apijobs.somee.com/";
    
    // ==================== ENDPOINTS EMPRESA ====================
    
    @GET("api/Empresas")
    Call<List<Empresa>> obtenerTodasEmpresas();
    
    @GET("api/Empresas/{id}")
    Call<Empresa> obtenerEmpresa(@Path("id") int id);
    
    @POST("api/Empresas")
    Call<Empresa> crearEmpresa(@Body Empresa empresa);
    
    @PUT("api/Empresas/{id}")
    Call<Empresa> actualizarEmpresa(@Path("id") int id, @Body Empresa empresa);
    
    @DELETE("api/Empresas/{id}")
    Call<Void> eliminarEmpresa(@Path("id") int id);
}


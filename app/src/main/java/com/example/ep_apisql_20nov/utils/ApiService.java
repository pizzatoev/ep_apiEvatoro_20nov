package com.example.ep_apisql_20nov.utils;

import com.example.ac_actividadsigniapi_20nov.models.CostoGasto;
import com.example.ac_actividadsigniapi_20nov.models.Insumo;
import com.example.ac_actividadsigniapi_20nov.models.ProductoInsumo;
import com.example.ac_actividadsigniapi_20nov.models.ProductoVenta;
import com.example.ac_actividadsigniapi_20nov.models.Venta;
import com.example.ac_actividadsigniapi_20nov.models.VentaDetalle;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    
    String BASE_URL = "http://demomovileva.somee.com/api/";
    
    // ==================== ENDPOINTS INSUMO ====================
    
    @GET("Insumo")
    Call<List<Insumo>> obtenerTodosInsumos();
    
    @GET("Insumo/{id}")
    Call<Insumo> obtenerInsumo(@Path("id") int id);
    
    @GET("Insumo/buscar")
    Call<List<Insumo>> buscarInsumos(@Query("nombre") String nombre);
    
    @POST("Insumo")
    Call<Insumo> crearInsumo(@Body Insumo insumo);
    
    @PUT("Insumo/{id}")
    Call<Insumo> actualizarInsumo(@Path("id") int id, @Body Insumo insumo);
    
    @PATCH("Insumo/{id}/cantidad")
    Call<Insumo> actualizarCantidadInsumo(@Path("id") int id, @Body Map<String, Double> cantidad);
    
    @DELETE("Insumo/{id}")
    Call<Void> eliminarInsumo(@Path("id") int id);
    
    // ==================== ENDPOINTS PRODUCTO_VENTA ====================
    
    @GET("ProductoVenta")
    Call<List<ProductoVenta>> obtenerTodosProductosVenta();
    
    @GET("ProductoVenta/{id}")
    Call<ProductoVenta> obtenerProductoVenta(@Path("id") int id);
    
    @GET("ProductoVenta/disponibles")
    Call<List<ProductoVenta>> obtenerProductosDisponibles();
    
    @GET("ProductoVenta/{id}/stock")
    Call<Boolean> verificarStockProducto(@Path("id") int id);
    
    @POST("ProductoVenta")
    Call<ProductoVenta> crearProductoVenta(@Body ProductoVenta producto);
    
    @PUT("ProductoVenta/{id}")
    Call<ProductoVenta> actualizarProductoVenta(@Path("id") int id, @Body ProductoVenta producto);
    
    @DELETE("ProductoVenta/{id}")
    Call<Void> eliminarProductoVenta(@Path("id") int id);
    
    // ==================== ENDPOINTS PRODUCTO_INSUMO ====================
    
    @GET("ProductoInsumo/producto/{productoId}")
    Call<List<ProductoInsumo>> obtenerInsumosPorProducto(@Path("productoId") int productoId);
    
    @POST("ProductoInsumo")
    Call<ProductoInsumo> crearProductoInsumo(@Body ProductoInsumo productoInsumo);
    
    @POST("ProductoInsumo/validar")
    Call<Boolean> validarProductoInsumo(@Body ProductoInsumo productoInsumo);
    
    @PUT("ProductoInsumo/{id}")
    Call<ProductoInsumo> actualizarProductoInsumo(@Path("id") int id, @Body ProductoInsumo productoInsumo);
    
    @DELETE("ProductoInsumo/{id}")
    Call<Void> eliminarProductoInsumo(@Path("id") int id);
    
    // ==================== ENDPOINTS VENTA ====================
    
    @GET("Venta")
    Call<List<Venta>> obtenerTodasVentas();
    
    @GET("Venta/{id}")
    Call<Venta> obtenerVenta(@Path("id") int id);
    
    @GET("Venta/fechas")
    Call<List<Venta>> obtenerVentasPorFechas(
        @Query("inicio") String fechaInicio,
        @Query("fin") String fechaFin
    );
    
    @POST("Venta")
    Call<Venta> crearVenta(@Body Venta venta);
    
    @POST("Venta/validar")
    Call<Boolean> validarVenta(@Body Venta venta);
    
    @PUT("Venta/{id}")
    Call<Venta> actualizarVenta(@Path("id") int id, @Body Venta venta);
    
    @DELETE("Venta/{id}")
    Call<Void> eliminarVenta(@Path("id") int id);
    
    // ==================== ENDPOINTS VENTA_DETALLE ====================
    
    @GET("VentaDetalle/venta/{ventaId}")
    Call<List<VentaDetalle>> obtenerDetallesPorVenta(@Path("ventaId") int ventaId);
    
    @GET("VentaDetalle/{id}")
    Call<VentaDetalle> obtenerVentaDetalle(@Path("id") int id);
    
    @POST("VentaDetalle")
    Call<VentaDetalle> crearVentaDetalle(@Body VentaDetalle detalle);
    
    @PUT("VentaDetalle/{id}")
    Call<VentaDetalle> actualizarVentaDetalle(@Path("id") int id, @Body VentaDetalle detalle);
    
    @DELETE("VentaDetalle/{id}")
    Call<Void> eliminarVentaDetalle(@Path("id") int id);
    
    // ==================== ENDPOINTS COSTO_GASTO ====================
    
    @GET("CostoGasto")
    Call<List<CostoGasto>> obtenerTodosCostosGastos();
    
    @GET("CostoGasto/{id}")
    Call<CostoGasto> obtenerCostoGasto(@Path("id") int id);
    
    @GET("CostoGasto/tipo/{tipo}")
    Call<List<CostoGasto>> obtenerCostosGastosPorTipo(@Path("tipo") String tipo);
    
    @GET("CostoGasto/clasificacion/{clasificacion}")
    Call<List<CostoGasto>> obtenerCostosGastosPorClasificacion(@Path("clasificacion") String clasificacion);
    
    @GET("CostoGasto/fechas")
    Call<List<CostoGasto>> obtenerCostosGastosPorFechas(
        @Query("inicio") String fechaInicio,
        @Query("fin") String fechaFin
    );
    
    @POST("CostoGasto")
    Call<CostoGasto> crearCostoGasto(@Body CostoGasto costoGasto);
    
    @PUT("CostoGasto/{id}")
    Call<CostoGasto> actualizarCostoGasto(@Path("id") int id, @Body CostoGasto costoGasto);
    
    @DELETE("CostoGasto/{id}")
    Call<Void> eliminarCostoGasto(@Path("id") int id);
}


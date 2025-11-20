package com.example.ep_apisql_20nov.utils;

import android.content.Context;
import android.util.Log;

import com.example.ac_actividadsigniapi_20nov.database.DBHelper;
import com.example.ac_actividadsigniapi_20nov.models.CostoGasto;
import com.example.ac_actividadsigniapi_20nov.models.Insumo;
import com.example.ac_actividadsigniapi_20nov.models.ProductoInsumo;
import com.example.ac_actividadsigniapi_20nov.models.ProductoVenta;
import com.example.ac_actividadsigniapi_20nov.models.Venta;
import com.example.ac_actividadsigniapi_20nov.models.VentaDetalle;
import com.google.gson.Gson;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SyncManager {
    private static final String TAG = "SyncManager";
    private Context context;
    private DBHelper dbHelper;
    private ApiService apiService;
    private Gson gson;
    
    public SyncManager(Context context) {
        this.context = context;
        this.dbHelper = new DBHelper(context);
        this.apiService = ApiClient.getApiService();
        this.gson = new Gson();
    }
    
    /**
     * Sincroniza todos los datos desde la API cuando hay conexión
     */
    public void sincronizarTodo() {
        if (!NetworkUtils.isNetworkAvailable(context)) {
            Log.d(TAG, "No hay conexión a internet");
            return;
        }
        
        Log.d(TAG, "Iniciando sincronización completa...");
        
        // Sincronizar en orden: Insumos -> Productos -> ProductoInsumo -> Ventas -> CostosGastos
        sincronizarInsumos();
    }
    
    private void sincronizarInsumos() {
        apiService.obtenerTodosInsumos().enqueue(new Callback<List<Insumo>>() {
            @Override
            public void onResponse(Call<List<Insumo>> call, Response<List<Insumo>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (Insumo insumo : response.body()) {
                        // Verificar si existe localmente
                        Insumo local = dbHelper.obtenerInsumo(insumo.getId());
                        if (local == null) {
                            dbHelper.insertarInsumo(insumo);
                        } else {
                            dbHelper.actualizarInsumo(insumo);
                        }
                    }
                    Log.d(TAG, "Insumos sincronizados");
                    sincronizarProductos();
                } else {
                    Log.e(TAG, "Error al sincronizar insumos: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<List<Insumo>> call, Throwable t) {
                Log.e(TAG, "Error de red al sincronizar insumos", t);
            }
        });
    }
    
    private void sincronizarProductos() {
        apiService.obtenerTodosProductosVenta().enqueue(new Callback<List<ProductoVenta>>() {
            @Override
            public void onResponse(Call<List<ProductoVenta>> call, Response<List<ProductoVenta>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (ProductoVenta producto : response.body()) {
                        ProductoVenta local = dbHelper.obtenerProductoVenta(producto.getId());
                        if (local == null) {
                            dbHelper.insertarProductoVenta(producto);
                        } else {
                            dbHelper.actualizarProductoVenta(producto);
                        }
                    }
                    Log.d(TAG, "Productos sincronizados");
                    sincronizarProductoInsumos();
                } else {
                    Log.e(TAG, "Error al sincronizar productos: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<List<ProductoVenta>> call, Throwable t) {
                Log.e(TAG, "Error de red al sincronizar productos", t);
            }
        });
    }
    
    private void sincronizarProductoInsumos() {
        // Obtener todos los productos y luego sus insumos
        List<ProductoVenta> productos = dbHelper.obtenerTodosProductosVenta();
        for (ProductoVenta producto : productos) {
            apiService.obtenerInsumosPorProducto(producto.getId()).enqueue(new Callback<List<ProductoInsumo>>() {
                @Override
                public void onResponse(Call<List<ProductoInsumo>> call, Response<List<ProductoInsumo>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        // Eliminar relaciones locales y agregar las nuevas
                        dbHelper.eliminarProductoInsumosPorProducto(producto.getId());
                        for (ProductoInsumo pi : response.body()) {
                            dbHelper.insertarProductoInsumo(pi);
                        }
                    }
                }
                
                @Override
                public void onFailure(Call<List<ProductoInsumo>> call, Throwable t) {
                    Log.e(TAG, "Error al sincronizar ProductoInsumo", t);
                }
            });
        }
        sincronizarVentas();
    }
    
    private void sincronizarVentas() {
        apiService.obtenerTodasVentas().enqueue(new Callback<List<Venta>>() {
            @Override
            public void onResponse(Call<List<Venta>> call, Response<List<Venta>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (Venta venta : response.body()) {
                        Venta local = dbHelper.obtenerVenta(venta.getId());
                        if (local == null) {
                            dbHelper.insertarVenta(venta);
                            // Sincronizar detalles
                            if (venta.getDetalles() != null) {
                                for (VentaDetalle detalle : venta.getDetalles()) {
                                    dbHelper.insertarVentaDetalle(detalle);
                                }
                            }
                        } else {
                            dbHelper.actualizarVenta(venta);
                        }
                    }
                    Log.d(TAG, "Ventas sincronizadas");
                    sincronizarCostosGastos();
                } else {
                    Log.e(TAG, "Error al sincronizar ventas: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<List<Venta>> call, Throwable t) {
                Log.e(TAG, "Error de red al sincronizar ventas", t);
            }
        });
    }
    
    private void sincronizarCostosGastos() {
        apiService.obtenerTodosCostosGastos().enqueue(new Callback<List<CostoGasto>>() {
            @Override
            public void onResponse(Call<List<CostoGasto>> call, Response<List<CostoGasto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (CostoGasto cg : response.body()) {
                        CostoGasto local = dbHelper.obtenerCostoGasto(cg.getId());
                        if (local == null) {
                            dbHelper.insertarCostoGasto(cg);
                        } else {
                            dbHelper.actualizarCostoGasto(cg);
                        }
                    }
                    Log.d(TAG, "Costos/Gastos sincronizados");
                    // Después de sincronizar todo, procesar la cola pendiente
                    sincronizarPendientes();
                } else {
                    Log.e(TAG, "Error al sincronizar costos/gastos: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<List<CostoGasto>> call, Throwable t) {
                Log.e(TAG, "Error de red al sincronizar costos/gastos", t);
            }
        });
    }
    
    /**
     * Procesa la cola de sincronización pendiente
     */
    public void sincronizarPendientes() {
        if (!NetworkUtils.isNetworkAvailable(context)) {
            Log.d(TAG, "No hay conexión para sincronizar pendientes");
            return;
        }
        
        List<DBHelper.SyncQueueItem> pendientes = dbHelper.obtenerTodosSyncQueue();
        Log.d(TAG, "Procesando " + pendientes.size() + " elementos pendientes");
        
        for (DBHelper.SyncQueueItem item : pendientes) {
            procesarItemSyncQueue(item);
        }
    }
    
    private void procesarItemSyncQueue(DBHelper.SyncQueueItem item) {
        try {
            switch (item.getTableName()) {
                case "Insumo":
                    procesarInsumoSync(item);
                    break;
                case "ProductoVenta":
                    procesarProductoSync(item);
                    break;
                case "ProductoInsumo":
                    procesarProductoInsumoSync(item);
                    break;
                case "Venta":
                    procesarVentaSync(item);
                    break;
                case "VentaDetalle":
                    procesarVentaDetalleSync(item);
                    break;
                case "CostoGasto":
                    procesarCostoGastoSync(item);
                    break;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al procesar item de sync queue", e);
        }
    }
    
    private void procesarInsumoSync(DBHelper.SyncQueueItem item) {
        Insumo insumo = gson.fromJson(item.getJsonData(), Insumo.class);
        
        if ("DELETE".equals(item.getOperation())) {
            // DELETE retorna Call<Void>
            Call<Void> call = apiService.eliminarInsumo(insumo.getId());
            call.enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        dbHelper.eliminarSyncQueue(item.getId());
                        Log.d(TAG, "Insumo sincronizado: " + item.getOperation());
                    }
                }
                
                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Log.e(TAG, "Error al sincronizar insumo", t);
                }
            });
        } else {
            // INSERT y UPDATE retornan Call<Insumo>
            Call<Insumo> call = null;
            switch (item.getOperation()) {
                case "INSERT":
                    call = apiService.crearInsumo(insumo);
                    break;
                case "UPDATE":
                    call = apiService.actualizarInsumo(insumo.getId(), insumo);
                    break;
            }
            
            if (call != null) {
                call.enqueue(new Callback<Insumo>() {
                    @Override
                    public void onResponse(Call<Insumo> call, Response<Insumo> response) {
                        if (response.isSuccessful()) {
                            dbHelper.eliminarSyncQueue(item.getId());
                            Log.d(TAG, "Insumo sincronizado: " + item.getOperation());
                        }
                    }
                    
                    @Override
                    public void onFailure(Call<Insumo> call, Throwable t) {
                        Log.e(TAG, "Error al sincronizar insumo", t);
                    }
                });
            }
        }
    }
    
    private void procesarProductoSync(DBHelper.SyncQueueItem item) {
        ProductoVenta producto = gson.fromJson(item.getJsonData(), ProductoVenta.class);
        
        if ("DELETE".equals(item.getOperation())) {
            // DELETE retorna Call<Void>
            Call<Void> call = apiService.eliminarProductoVenta(producto.getId());
            call.enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        dbHelper.eliminarSyncQueue(item.getId());
                        Log.d(TAG, "Producto sincronizado: " + item.getOperation());
                    }
                }
                
                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Log.e(TAG, "Error al sincronizar producto", t);
                }
            });
        } else {
            // INSERT y UPDATE retornan Call<ProductoVenta>
            Call<ProductoVenta> call = null;
            switch (item.getOperation()) {
                case "INSERT":
                    call = apiService.crearProductoVenta(producto);
                    break;
                case "UPDATE":
                    call = apiService.actualizarProductoVenta(producto.getId(), producto);
                    break;
            }
            
            if (call != null) {
                call.enqueue(new Callback<ProductoVenta>() {
                    @Override
                    public void onResponse(Call<ProductoVenta> call, Response<ProductoVenta> response) {
                        if (response.isSuccessful()) {
                            dbHelper.eliminarSyncQueue(item.getId());
                            Log.d(TAG, "Producto sincronizado: " + item.getOperation());
                        }
                    }
                    
                    @Override
                    public void onFailure(Call<ProductoVenta> call, Throwable t) {
                        Log.e(TAG, "Error al sincronizar producto", t);
                    }
                });
            }
        }
    }
    
    private void procesarProductoInsumoSync(DBHelper.SyncQueueItem item) {
        ProductoInsumo pi = gson.fromJson(item.getJsonData(), ProductoInsumo.class);
        
        if ("DELETE".equals(item.getOperation())) {
            // DELETE retorna Call<Void>
            Call<Void> call = apiService.eliminarProductoInsumo(pi.getId());
            call.enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        dbHelper.eliminarSyncQueue(item.getId());
                        Log.d(TAG, "ProductoInsumo sincronizado: " + item.getOperation());
                    }
                }
                
                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Log.e(TAG, "Error al sincronizar ProductoInsumo", t);
                }
            });
        } else {
            // INSERT y UPDATE retornan Call<ProductoInsumo>
            Call<ProductoInsumo> call = null;
            switch (item.getOperation()) {
                case "INSERT":
                    call = apiService.crearProductoInsumo(pi);
                    break;
                case "UPDATE":
                    call = apiService.actualizarProductoInsumo(pi.getId(), pi);
                    break;
            }
            
            if (call != null) {
                call.enqueue(new Callback<ProductoInsumo>() {
                    @Override
                    public void onResponse(Call<ProductoInsumo> call, Response<ProductoInsumo> response) {
                        if (response.isSuccessful()) {
                            dbHelper.eliminarSyncQueue(item.getId());
                            Log.d(TAG, "ProductoInsumo sincronizado: " + item.getOperation());
                        }
                    }
                    
                    @Override
                    public void onFailure(Call<ProductoInsumo> call, Throwable t) {
                        Log.e(TAG, "Error al sincronizar ProductoInsumo", t);
                    }
                });
            }
        }
    }
    
    private void procesarVentaSync(DBHelper.SyncQueueItem item) {
        Venta venta = gson.fromJson(item.getJsonData(), Venta.class);
        
        if ("DELETE".equals(item.getOperation())) {
            // DELETE retorna Call<Void>
            Call<Void> call = apiService.eliminarVenta(venta.getId());
            call.enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        dbHelper.eliminarSyncQueue(item.getId());
                        Log.d(TAG, "Venta sincronizada: " + item.getOperation());
                    }
                }
                
                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Log.e(TAG, "Error al sincronizar venta", t);
                }
            });
        } else {
            // INSERT y UPDATE retornan Call<Venta>
            Call<Venta> call = null;
            switch (item.getOperation()) {
                case "INSERT":
                    call = apiService.crearVenta(venta);
                    break;
                case "UPDATE":
                    call = apiService.actualizarVenta(venta.getId(), venta);
                    break;
            }
            
            if (call != null) {
                call.enqueue(new Callback<Venta>() {
                    @Override
                    public void onResponse(Call<Venta> call, Response<Venta> response) {
                        if (response.isSuccessful()) {
                            dbHelper.eliminarSyncQueue(item.getId());
                            Log.d(TAG, "Venta sincronizada: " + item.getOperation());
                        }
                    }
                    
                    @Override
                    public void onFailure(Call<Venta> call, Throwable t) {
                        Log.e(TAG, "Error al sincronizar venta", t);
                    }
                });
            }
        }
    }
    
    private void procesarVentaDetalleSync(DBHelper.SyncQueueItem item) {
        VentaDetalle detalle = gson.fromJson(item.getJsonData(), VentaDetalle.class);
        
        if ("DELETE".equals(item.getOperation())) {
            // DELETE retorna Call<Void>
            Call<Void> call = apiService.eliminarVentaDetalle(detalle.getId());
            call.enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        dbHelper.eliminarSyncQueue(item.getId());
                        Log.d(TAG, "VentaDetalle sincronizado: " + item.getOperation());
                    }
                }
                
                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Log.e(TAG, "Error al sincronizar VentaDetalle", t);
                }
            });
        } else {
            // INSERT y UPDATE retornan Call<VentaDetalle>
            Call<VentaDetalle> call = null;
            switch (item.getOperation()) {
                case "INSERT":
                    call = apiService.crearVentaDetalle(detalle);
                    break;
                case "UPDATE":
                    call = apiService.actualizarVentaDetalle(detalle.getId(), detalle);
                    break;
            }
            
            if (call != null) {
                call.enqueue(new Callback<VentaDetalle>() {
                    @Override
                    public void onResponse(Call<VentaDetalle> call, Response<VentaDetalle> response) {
                        if (response.isSuccessful()) {
                            dbHelper.eliminarSyncQueue(item.getId());
                            Log.d(TAG, "VentaDetalle sincronizado: " + item.getOperation());
                        }
                    }
                    
                    @Override
                    public void onFailure(Call<VentaDetalle> call, Throwable t) {
                        Log.e(TAG, "Error al sincronizar VentaDetalle", t);
                    }
                });
            }
        }
    }
    
    private void procesarCostoGastoSync(DBHelper.SyncQueueItem item) {
        CostoGasto cg = gson.fromJson(item.getJsonData(), CostoGasto.class);
        
        if ("DELETE".equals(item.getOperation())) {
            // DELETE retorna Call<Void>
            Call<Void> call = apiService.eliminarCostoGasto(cg.getId());
            call.enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        dbHelper.eliminarSyncQueue(item.getId());
                        Log.d(TAG, "CostoGasto sincronizado: " + item.getOperation());
                    }
                }
                
                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Log.e(TAG, "Error al sincronizar CostoGasto", t);
                }
            });
        } else {
            // INSERT y UPDATE retornan Call<CostoGasto>
            Call<CostoGasto> call = null;
            switch (item.getOperation()) {
                case "INSERT":
                    call = apiService.crearCostoGasto(cg);
                    break;
                case "UPDATE":
                    call = apiService.actualizarCostoGasto(cg.getId(), cg);
                    break;
            }
            
            if (call != null) {
                call.enqueue(new Callback<CostoGasto>() {
                    @Override
                    public void onResponse(Call<CostoGasto> call, Response<CostoGasto> response) {
                        if (response.isSuccessful()) {
                            dbHelper.eliminarSyncQueue(item.getId());
                            Log.d(TAG, "CostoGasto sincronizado: " + item.getOperation());
                        }
                    }
                    
                    @Override
                    public void onFailure(Call<CostoGasto> call, Throwable t) {
                        Log.e(TAG, "Error al sincronizar CostoGasto", t);
                    }
                });
            }
        }
    }
    
    /**
     * Agrega una operación a la cola de sincronización
     */
    public void agregarASyncQueue(String tableName, String operation, Integer recordId, Object object) {
        String jsonData = gson.toJson(object);
        dbHelper.agregarASyncQueue(tableName, operation, recordId, jsonData);
        Log.d(TAG, "Agregado a sync queue: " + tableName + " - " + operation);
    }
    
    /**
     * Guarda un insumo (online o offline)
     */
    public void guardarInsumo(Insumo insumo, boolean esNuevo) {
        if (NetworkUtils.isNetworkAvailable(context)) {
            // Online: guardar en API primero
            Call<Insumo> call = esNuevo ? 
                apiService.crearInsumo(insumo) : 
                apiService.actualizarInsumo(insumo.getId(), insumo);
            
            call.enqueue(new Callback<Insumo>() {
                @Override
                public void onResponse(Call<Insumo> call, Response<Insumo> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        // Guardar en BD local con el ID del servidor
                        Insumo insumoServer = response.body();
                        if (esNuevo) {
                            dbHelper.insertarInsumo(insumoServer);
                        } else {
                            dbHelper.actualizarInsumo(insumoServer);
                        }
                    }
                }
                
                @Override
                public void onFailure(Call<Insumo> call, Throwable t) {
                    // Si falla, guardar localmente y agregar a cola
                    if (esNuevo) {
                        long id = dbHelper.insertarInsumo(insumo);
                        agregarASyncQueue("Insumo", "INSERT", (int)id, insumo);
                    } else {
                        dbHelper.actualizarInsumo(insumo);
                        agregarASyncQueue("Insumo", "UPDATE", insumo.getId(), insumo);
                    }
                }
            });
        } else {
            // Offline: guardar localmente y agregar a cola
            if (esNuevo) {
                long id = dbHelper.insertarInsumo(insumo);
                agregarASyncQueue("Insumo", "INSERT", (int)id, insumo);
            } else {
                dbHelper.actualizarInsumo(insumo);
                agregarASyncQueue("Insumo", "UPDATE", insumo.getId(), insumo);
            }
        }
    }
}


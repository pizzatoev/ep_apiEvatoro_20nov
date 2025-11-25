package com.example.ep_apisql_20nov.utils;

import android.content.Context;
import android.util.Log;

import com.example.ep_apisql_20nov.database.DBHelper;
import com.example.ep_apisql_20nov.models.Empresa;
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
        sincronizarEmpresas();
    }
    
    private void sincronizarEmpresas() {
        apiService.obtenerTodasEmpresas().enqueue(new Callback<List<Empresa>>() {
            @Override
            public void onResponse(Call<List<Empresa>> call, Response<List<Empresa>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (Empresa empresa : response.body()) {
                        // Verificar si existe localmente
                        Empresa local = dbHelper.obtenerEmpresa(empresa.getId());
                        if (local == null) {
                            dbHelper.insertarEmpresa(empresa);
                        } else {
                            dbHelper.actualizarEmpresa(empresa);
                        }
                    }
                    Log.d(TAG, "Empresas sincronizadas");
                    // Después de sincronizar todo, procesar la cola pendiente
                    sincronizarPendientes();
                } else {
                    Log.e(TAG, "Error al sincronizar empresas: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<List<Empresa>> call, Throwable t) {
                Log.e(TAG, "Error de red al sincronizar empresas", t);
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
            if ("Empresa".equals(item.getTableName())) {
                procesarEmpresaSync(item);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al procesar item de sync queue", e);
        }
    }
    
    private void procesarEmpresaSync(DBHelper.SyncQueueItem item) {
        Empresa empresa = gson.fromJson(item.getJsonData(), Empresa.class);
        
        if ("DELETE".equals(item.getOperation())) {
            // DELETE retorna Call<Void>
            Call<Void> call = apiService.eliminarEmpresa(empresa.getId());
            call.enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        dbHelper.eliminarSyncQueue(item.getId());
                        Log.d(TAG, "Empresa sincronizada: " + item.getOperation());
                    }
                }
                
                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Log.e(TAG, "Error al sincronizar empresa", t);
                }
            });
        } else {
            // INSERT y UPDATE retornan Call<Empresa>
            Call<Empresa> call = null;
            switch (item.getOperation()) {
                case "INSERT":
                    call = apiService.crearEmpresa(empresa);
                    break;
                case "UPDATE":
                    call = apiService.actualizarEmpresa(empresa.getId(), empresa);
                    break;
            }
            
            if (call != null) {
                call.enqueue(new Callback<Empresa>() {
                    @Override
                    public void onResponse(Call<Empresa> call, Response<Empresa> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            // Actualizar con datos del servidor
                            Empresa empresaServer = response.body();
                            dbHelper.actualizarEmpresa(empresaServer);
                            dbHelper.eliminarSyncQueue(item.getId());
                            Log.d(TAG, "Empresa sincronizada: " + item.getOperation());
                        }
                    }
                    
                    @Override
                    public void onFailure(Call<Empresa> call, Throwable t) {
                        Log.e(TAG, "Error al sincronizar empresa", t);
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
}

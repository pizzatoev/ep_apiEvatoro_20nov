package com.example.ep_apisql_20nov;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ep_apisql_20nov.adapter.EmpresaAdapter;
import com.example.ep_apisql_20nov.database.DBHelper;
import com.example.ep_apisql_20nov.models.Empresa;
import com.example.ep_apisql_20nov.utils.SyncManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerViewEmpresas;
    private EmpresaAdapter adapter;
    private DBHelper dbHelper;
    private SyncManager syncManager;
    private FloatingActionButton fabAgregar;

    private List<Empresa> insumosCompletos;
    private String categoriaFiltro = "Todas";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventario);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Inventario de Insumos");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DBHelper(this);
        syncManager = new SyncManager(this);

        inicializarVistas();
        cargarInsumos();
        configurarFiltros();

        // Verificar conexión y sincronizar si hay internet
        if (NetworkUtils.isNetworkAvailable(this)) {
            syncManager.sincronizarTodo();
        } else {
            mostrarMensajeSinConexion();
        }
    }

    private void inicializarVistas() {
        recyclerViewInsumos = findViewById(R.id.recyclerViewInsumos);
        etBuscarNombre = findViewById(R.id.etBuscarNombre);
        spinnerCategoria = findViewById(R.id.spinnerCategoria);
        fabAgregar = findViewById(R.id.fabAgregar);

        recyclerViewInsumos.setLayoutManager(new LinearLayoutManager(this));

        adapter = new InsumoAdapter(new ArrayList<>(), new InsumoAdapter.OnInsumoClickListener() {
            @Override
            public void onInsumoClick(Insumo insumo) {
                // Mostrar detalles o editar
                mostrarDialogoInsumo(insumo, false);
            }

            @Override
            public void onEditClick(Insumo insumo) {
                mostrarDialogoInsumo(insumo, true);
            }

            @Override
            public void onDeleteClick(Insumo insumo) {
                confirmarEliminar(insumo);
            }

            @Override
            public void onRestockClick(Insumo insumo) {
                mostrarDialogoRestock(insumo);
            }
        });

        recyclerViewInsumos.setAdapter(adapter);

        fabAgregar.setOnClickListener(v -> mostrarDialogoInsumo(null, true));
    }

    private void configurarFiltros() {
        // Filtro por nombre
        etBuscarNombre.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarInsumos();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Filtro por categoría
        cargarCategorias();
        spinnerCategoria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                categoriaFiltro = parent.getItemAtPosition(position).toString();
                filtrarInsumos();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void cargarCategorias() {
        List<String> categorias = new ArrayList<>();
        categorias.add("Todas");

        Set<String> categoriasSet = new HashSet<>();
        for (Insumo insumo : insumosCompletos) {
            if (insumo.getCategoria() != null && !insumo.getCategoria().isEmpty()) {
                categoriasSet.add(insumo.getCategoria());
            }
        }
        categorias.addAll(categoriasSet);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categorias);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoria.setAdapter(adapter);
    }

    private void cargarInsumos() {
        insumosCompletos = dbHelper.obtenerTodosInsumos();
        filtrarInsumos();
    }

    private void filtrarInsumos() {
        List<Insumo> insumosFiltrados = new ArrayList<>();
        String textoBusqueda = etBuscarNombre.getText().toString().toLowerCase();

        for (Insumo insumo : insumosCompletos) {
            boolean coincideNombre = insumo.getNombre().toLowerCase().contains(textoBusqueda);
            boolean coincideCategoria = categoriaFiltro.equals("Todas") ||
                    (insumo.getCategoria() != null && insumo.getCategoria().equals(categoriaFiltro));

            if (coincideNombre && coincideCategoria) {
                insumosFiltrados.add(insumo);
            }
        }

        adapter.updateList(insumosFiltrados);
    }

    private void mostrarDialogoInsumo(Insumo insumo, boolean esEdicion) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_form_insumo, null);
        builder.setView(view);

        TextInputEditText etNombre = view.findViewById(R.id.etNombre);
        TextInputEditText etDescripcion = view.findViewById(R.id.etDescripcion);
        TextInputEditText etCantidad = view.findViewById(R.id.etCantidad);
        TextInputEditText etUnidadMedida = view.findViewById(R.id.etUnidadMedida);
        TextInputEditText etPrecioUnitario = view.findViewById(R.id.etPrecioUnitario);
        TextInputEditText etCategoria = view.findViewById(R.id.etCategoria);
        Button btnGuardar = view.findViewById(R.id.btnGuardar);
        Button btnCancelar = view.findViewById(R.id.btnCancelar);

        if (insumo != null) {
            etNombre.setText(insumo.getNombre());
            etDescripcion.setText(insumo.getDescripcion());
            if (insumo.getCantidad() != null) {
                etCantidad.setText(String.valueOf(insumo.getCantidad()));
            }
            etUnidadMedida.setText(insumo.getUnidadMedida());
            if (insumo.getPrecioUnitario() != null) {
                etPrecioUnitario.setText(String.valueOf(insumo.getPrecioUnitario()));
            }
            etCategoria.setText(insumo.getCategoria());
        }

        AlertDialog dialog = builder.create();
        dialog.setTitle(esEdicion && insumo != null ? "Editar Insumo" : "Nuevo Insumo");

        btnGuardar.setOnClickListener(v -> {
            if (validarFormulario(etNombre, etCantidad, etPrecioUnitario)) {
                Insumo nuevoInsumo = new Insumo();
                if (insumo != null) {
                    nuevoInsumo.setId(insumo.getId());
                }

                nuevoInsumo.setNombre(etNombre.getText().toString().trim());
                nuevoInsumo.setDescripcion(etDescripcion.getText().toString().trim());

                try {
                    nuevoInsumo.setCantidad(Double.parseDouble(etCantidad.getText().toString()));
                } catch (NumberFormatException e) {
                    nuevoInsumo.setCantidad(0.0);
                }

                nuevoInsumo.setUnidadMedida(etUnidadMedida.getText().toString().trim());

                try {
                    nuevoInsumo.setPrecioUnitario(Double.parseDouble(etPrecioUnitario.getText().toString()));
                } catch (NumberFormatException e) {
                    nuevoInsumo.setPrecioUnitario(0.0);
                }

                nuevoInsumo.setCategoria(etCategoria.getText().toString().trim());

                if (insumo == null) {
                    // Nuevo insumo
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                    nuevoInsumo.setFechaCreacion(sdf.format(new Date()));
                    guardarInsumo(nuevoInsumo, true);
                } else {
                    // Actualizar insumo
                    nuevoInsumo.setFechaCreacion(insumo.getFechaCreacion());
                    guardarInsumo(nuevoInsumo, false);
                }

                dialog.dismiss();
            }
        });

        btnCancelar.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private boolean validarFormulario(TextInputEditText etNombre,
                                      TextInputEditText etCantidad,
                                      TextInputEditText etPrecioUnitario) {
        boolean valido = true;

        if (etNombre.getText().toString().trim().isEmpty()) {
            etNombre.setError("El nombre es obligatorio");
            valido = false;
        }

        try {
            double cantidad = Double.parseDouble(etCantidad.getText().toString());
            if (cantidad <= 0) {
                etCantidad.setError("La cantidad debe ser mayor a 0");
                valido = false;
            }
        } catch (NumberFormatException e) {
            etCantidad.setError("La cantidad debe ser un número válido");
            valido = false;
        }

        try {
            double precio = Double.parseDouble(etPrecioUnitario.getText().toString());
            if (precio <= 0) {
                etPrecioUnitario.setError("El precio debe ser mayor a 0");
                valido = false;
            }
        } catch (NumberFormatException e) {
            etPrecioUnitario.setError("El precio debe ser un número válido");
            valido = false;
        }

        return valido;
    }

    private void mostrarDialogoRestock(Insumo insumo) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_restock, null);
        builder.setView(view);

        TextView tvInsumoNombre = view.findViewById(R.id.tvInsumoNombre);
        TextView tvCantidadActual = view.findViewById(R.id.tvCantidadActual);
        TextInputEditText etNuevaCantidad = view.findViewById(R.id.etNuevaCantidad);
        Button btnGuardarRestock = view.findViewById(R.id.btnGuardarRestock);
        Button btnCancelarRestock = view.findViewById(R.id.btnCancelarRestock);

        tvInsumoNombre.setText("Insumo: " + insumo.getNombre());
        if (insumo.getCantidad() != null) {
            tvCantidadActual.setText(String.format("%.2f %s",
                    insumo.getCantidad(),
                    insumo.getUnidadMedida() != null ? insumo.getUnidadMedida() : ""));
        }

        AlertDialog dialog = builder.create();
        dialog.setTitle("Re-stock de Insumo");

        btnGuardarRestock.setOnClickListener(v -> {
            try {
                double nuevaCantidad = Double.parseDouble(etNuevaCantidad.getText().toString());
                if (nuevaCantidad < 0) {
                    etNuevaCantidad.setError("La cantidad no puede ser negativa");
                    return;
                }

                actualizarCantidadInsumo(insumo, nuevaCantidad);
                dialog.dismiss();
            } catch (NumberFormatException e) {
                etNuevaCantidad.setError("Debe ingresar un número válido");
            }
        });

        btnCancelarRestock.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void guardarInsumo(Insumo insumo, boolean esNuevo) {
        // Siempre guardar localmente primero para actualizar la lista inmediatamente
        if (esNuevo) {
            long id = dbHelper.insertarInsumo(insumo);
            insumo.setId((int)id);
        } else {
            dbHelper.actualizarInsumo(insumo);
        }

        // Actualizar lista inmediatamente
        cargarInsumos();

        // Si hay conexión, sincronizar con la API
        if (NetworkUtils.isNetworkAvailable(this)) {
            com.example.ac_actividadsigniapi_20nov.utils.ApiService apiService =
                    com.example.ac_actividadsigniapi_20nov.utils.ApiClient.getApiService();

            retrofit2.Call<Insumo> call = esNuevo ?
                    apiService.crearInsumo(insumo) :
                    apiService.actualizarInsumo(insumo.getId(), insumo);

            call.enqueue(new retrofit2.Callback<Insumo>() {
                @Override
                public void onResponse(retrofit2.Call<Insumo> call, retrofit2.Response<Insumo> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        // Actualizar con datos del servidor
                        Insumo insumoServer = response.body();
                        if (esNuevo) {
                            dbHelper.actualizarInsumo(insumoServer);
                        } else {
                            dbHelper.actualizarInsumo(insumoServer);
                        }
                        cargarInsumos(); // Recargar para mostrar datos actualizados del servidor
                    }
                }

                @Override
                public void onFailure(retrofit2.Call<Insumo> call, Throwable t) {
                    // Si falla, agregar a cola de sincronización
                    syncManager.agregarASyncQueue("Insumo", esNuevo ? "INSERT" : "UPDATE",
                            insumo.getId(), insumo);
                }
            });
            Toast.makeText(this, "Insumo guardado", Toast.LENGTH_SHORT).show();
        } else {
            // Offline: agregar a cola de sincronización
            syncManager.agregarASyncQueue("Insumo", esNuevo ? "INSERT" : "UPDATE",
                    insumo.getId(), insumo);
            Toast.makeText(this, "Insumo guardado localmente. Se sincronizará cuando haya conexión.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void actualizarCantidadInsumo(Insumo insumo, double nuevaCantidad) {
        // Actualizar localmente primero para actualizar la lista inmediatamente
        dbHelper.actualizarCantidadInsumo(insumo.getId(), nuevaCantidad);
        cargarInsumos(); // Actualizar lista inmediatamente

        if (NetworkUtils.isNetworkAvailable(this)) {
            // Online: usar API PATCH
            java.util.Map<String, Double> cantidadMap = new java.util.HashMap<>();
            cantidadMap.put("cantidad", nuevaCantidad);

            com.example.ac_actividadsigniapi_20nov.utils.ApiService apiService =
                    com.example.ac_actividadsigniapi_20nov.utils.ApiClient.getApiService();

            apiService.actualizarCantidadInsumo(insumo.getId(), cantidadMap)
                    .enqueue(new retrofit2.Callback<Insumo>() {
                        @Override
                        public void onResponse(retrofit2.Call<Insumo> call,
                                               retrofit2.Response<Insumo> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                dbHelper.actualizarInsumo(response.body());
                                cargarInsumos();
                                Toast.makeText(InventarioActivity.this,
                                        "Cantidad actualizada", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(retrofit2.Call<Insumo> call, Throwable t) {
                            // Si falla, agregar a cola de sincronización
                            Insumo insumoActualizado = dbHelper.obtenerInsumo(insumo.getId());
                            syncManager.agregarASyncQueue("Insumo", "UPDATE",
                                    insumo.getId(), insumoActualizado);
                            Toast.makeText(InventarioActivity.this,
                                    "Cantidad actualizada localmente", Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            // Offline: agregar a cola de sincronización
            Insumo insumoActualizado = dbHelper.obtenerInsumo(insumo.getId());
            syncManager.agregarASyncQueue("Insumo", "UPDATE", insumo.getId(), insumoActualizado);
            Toast.makeText(this, "Cantidad actualizada localmente. Se sincronizará cuando haya conexión.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void confirmarEliminar(Insumo insumo) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Insumo")
                .setMessage("¿Está seguro de que desea eliminar " + insumo.getNombre() + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> eliminarInsumo(insumo))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarInsumo(Insumo insumo) {
        // Eliminar localmente primero para actualizar la lista inmediatamente
        dbHelper.eliminarInsumo(insumo.getId());
        cargarInsumos(); // Actualizar lista inmediatamente

        if (NetworkUtils.isNetworkAvailable(this)) {
            com.example.ac_actividadsigniapi_20nov.utils.ApiService apiService =
                    com.example.ac_actividadsigniapi_20nov.utils.ApiClient.getApiService();

            apiService.eliminarInsumo(insumo.getId())
                    .enqueue(new retrofit2.Callback<Void>() {
                        @Override
                        public void onResponse(retrofit2.Call<Void> call,
                                               retrofit2.Response<Void> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(InventarioActivity.this,
                                        "Insumo eliminado", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(retrofit2.Call<Void> call, Throwable t) {
                            // Si falla, agregar a cola de sincronización
                            syncManager.agregarASyncQueue("Insumo", "DELETE", insumo.getId(), insumo);
                            Toast.makeText(InventarioActivity.this,
                                    "Insumo eliminado localmente", Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            // Offline: agregar a cola de sincronización
            syncManager.agregarASyncQueue("Insumo", "DELETE", insumo.getId(), insumo);
            Toast.makeText(this, "Insumo eliminado localmente. Se sincronizará cuando haya conexión.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void mostrarMensajeSinConexion() {
        Toast.makeText(this,
                "No estás conectado a internet. Tus datos se guardarán de forma local y se subirán cuando te conectes a internet!",
                Toast.LENGTH_LONG).show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarInsumos();
        // Si hay conexión, intentar sincronizar pendientes
        if (NetworkUtils.isNetworkAvailable(this)) {
            syncManager.sincronizarPendientes();
        }
    }
}
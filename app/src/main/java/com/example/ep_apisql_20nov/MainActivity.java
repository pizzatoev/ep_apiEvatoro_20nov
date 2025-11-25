package com.example.ep_apisql_20nov;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import com.example.ep_apisql_20nov.adapter.EmpresaAdapter;
import com.example.ep_apisql_20nov.database.DBHelper;
import com.example.ep_apisql_20nov.models.Empresa;
import com.example.ep_apisql_20nov.utils.ApiClient;
import com.example.ep_apisql_20nov.utils.ApiService;
import com.example.ep_apisql_20nov.utils.NetworkUtils;
import com.example.ep_apisql_20nov.utils.SyncManager;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerViewEmpresas;
    private EmpresaAdapter adapter;
    private DBHelper dbHelper;
    private SyncManager syncManager;
    private ApiService apiService;
    
    private List<Empresa> listaEmpresas = new ArrayList<>();
    private List<Empresa> listaEmpresasCompleta = new ArrayList<>(); // Lista completa para filtrar
    
    private TextInputEditText etNombreEmpresa;
    private TextInputEditText etTelefono;
    private TextInputEditText etDomicilio;
    private TextInputEditText etObservaciones;
    private TextInputEditText etContacto;
    private TextInputEditText etAbreviatura;
    private TextInputEditText etBuscar;
    private Button btnGuardar;
    private Button btnCancelar;
    private CardView cardFormulario;
    private FloatingActionButton fabAgregar;
    private Toolbar toolbar;
    
    private Integer idEmpresaActual = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);
        syncManager = new SyncManager(this);
        apiService = ApiClient.getApiService();

        inicializarVistas();
        configurarToolbar();
        configurarListeners();
        cargarEmpresas();

        // Verificar conexión y sincronizar si hay internet
        if (NetworkUtils.isNetworkAvailable(this)) {
            sincronizarDesdeAPI();
            syncManager.sincronizarPendientes();
        } else {
            mostrarMensajeSinConexion();
        }
    }

    private void inicializarVistas() {
        toolbar = findViewById(R.id.toolbar);
        recyclerViewEmpresas = findViewById(R.id.recyclerViewEmpresas);
        etNombreEmpresa = findViewById(R.id.etNombreEmpresa);
        etTelefono = findViewById(R.id.etTelefono);
        etDomicilio = findViewById(R.id.etDomicilio);
        etObservaciones = findViewById(R.id.etObservaciones);
        etContacto = findViewById(R.id.etContacto);
        etAbreviatura = findViewById(R.id.etAbreviatura);
        etBuscar = findViewById(R.id.etBuscar);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnCancelar = findViewById(R.id.btnCancelar);
        cardFormulario = findViewById(R.id.cardFormulario);
        fabAgregar = findViewById(R.id.fabAgregar);

        recyclerViewEmpresas.setLayoutManager(new LinearLayoutManager(this));
        
        adapter = new EmpresaAdapter(listaEmpresas, new EmpresaAdapter.OnEmpresaClickListener() {
            @Override
            public void onEmpresaClick(Empresa empresa) {
                // Mostrar detalles
            }

            @Override
            public void onEditClick(Empresa empresa) {
                editarEmpresa(empresa);
            }

            @Override
            public void onDeleteClick(Empresa empresa) {
                confirmarEliminar(empresa);
            }
        });
        
        recyclerViewEmpresas.setAdapter(adapter);
    }

    private void configurarToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(true);
        }
    }

    private void configurarListeners() {
        fabAgregar.setOnClickListener(v -> {
            mostrarFormulario();
        });

        btnGuardar.setOnClickListener(v -> {
            if (idEmpresaActual == null) {
                agregarEmpresa();
            } else {
                actualizarEmpresa();
            }
        });

        btnCancelar.setOnClickListener(v -> {
            limpiarFormulario();
        });
        
        // Listener para el buscador
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarEmpresas(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void mostrarFormulario() {
        cardFormulario.setVisibility(View.VISIBLE);
        fabAgregar.setVisibility(View.GONE);
    }

    private void ocultarFormulario() {
        cardFormulario.setVisibility(View.GONE);
        fabAgregar.setVisibility(View.VISIBLE);
    }

    private void limpiarFormulario() {
        idEmpresaActual = null;
        etNombreEmpresa.setText("");
        etTelefono.setText("");
        etDomicilio.setText("");
        etObservaciones.setText("");
        etContacto.setText("");
        etAbreviatura.setText("");
        btnGuardar.setText("Guardar");
        ocultarFormulario();
    }

    private void editarEmpresa(Empresa empresa) {
        idEmpresaActual = empresa.getId();
        etNombreEmpresa.setText(reemplazarDolarPorBs(empresa.getNombre()));
        etTelefono.setText(reemplazarDolarPorBs(empresa.getTelefonos()));
        etDomicilio.setText(reemplazarDolarPorBs(empresa.getDomicilio()));
        etObservaciones.setText(reemplazarDolarPorBs(empresa.getObservaciones()));
        etContacto.setText(reemplazarDolarPorBs(empresa.getContacto()));
        etAbreviatura.setText(reemplazarDolarPorBs(empresa.getAbreviatura()));
        btnGuardar.setText("Actualizar");
        mostrarFormulario();
    }

    // Método helper para reemplazar $ por Bs.
    private String reemplazarDolarPorBs(String texto) {
        if (texto == null) {
            return null;
        }
        return texto.replace("$", "Bs.");
    }

    private void confirmarEliminar(Empresa empresa) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmar eliminación")
                .setMessage("¿Está seguro de que desea eliminar la empresa: " + empresa.getNombre() + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> eliminarEmpresa(empresa))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void cargarEmpresas() {
        // Cargar desde SQLite
        listaEmpresasCompleta = dbHelper.obtenerTodasEmpresas();
        // Aplicar filtro actual si existe
        String textoBusqueda = etBuscar != null ? etBuscar.getText().toString() : "";
        filtrarEmpresas(textoBusqueda);
    }
    
    private void filtrarEmpresas(String textoBusqueda) {
        listaEmpresas.clear();
        
        if (textoBusqueda == null || textoBusqueda.trim().isEmpty()) {
            // Si no hay texto, mostrar todas
            listaEmpresas.addAll(listaEmpresasCompleta);
        } else {
            // Filtrar por nombre, teléfono, domicilio, contacto o abreviatura
            String textoLower = textoBusqueda.toLowerCase().trim();
            for (Empresa empresa : listaEmpresasCompleta) {
                boolean coincide = false;
                
                // Buscar en nombre
                if (empresa.getNombre() != null && empresa.getNombre().toLowerCase().contains(textoLower)) {
                    coincide = true;
                }
                // Buscar en teléfono
                else if (empresa.getTelefonos() != null && empresa.getTelefonos().toLowerCase().contains(textoLower)) {
                    coincide = true;
                }
                // Buscar en domicilio
                else if (empresa.getDomicilio() != null && empresa.getDomicilio().toLowerCase().contains(textoLower)) {
                    coincide = true;
                }
                // Buscar en contacto
                else if (empresa.getContacto() != null && empresa.getContacto().toLowerCase().contains(textoLower)) {
                    coincide = true;
                }
                // Buscar en abreviatura
                else if (empresa.getAbreviatura() != null && empresa.getAbreviatura().toLowerCase().contains(textoLower)) {
                    coincide = true;
                }
                
                if (coincide) {
                    listaEmpresas.add(empresa);
                }
            }
        }
        
        adapter.updateList(listaEmpresas);
    }

    private void sincronizarDesdeAPI() {
        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, "No hay conexión a internet", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Cargando empresas desde API...", Toast.LENGTH_SHORT).show();

        apiService.obtenerTodasEmpresas().enqueue(new Callback<List<Empresa>>() {
            @Override
            public void onResponse(Call<List<Empresa>> call, Response<List<Empresa>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    int contador = 0;
                    // Guardar todas las empresas en SQLite
                    for (Empresa empresa : response.body()) {
                        Empresa local = dbHelper.obtenerEmpresa(empresa.getId());
                        if (local == null) {
                            dbHelper.insertarEmpresa(empresa);
                        } else {
                            dbHelper.actualizarEmpresa(empresa);
                        }
                        contador++;
                    }
                    cargarEmpresas();
                    Toast.makeText(MainActivity.this, "Se cargaron " + contador + " empresas desde la API", Toast.LENGTH_SHORT).show();
                } else {
                    String errorMsg = "Error en respuesta: " + response.code();
                    if (response.errorBody() != null) {
                        try {
                            errorMsg += " - " + response.errorBody().string();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    Toast.makeText(MainActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<List<Empresa>> call, Throwable t) {
                String errorMsg = "Error al conectar con la API: " + t.getMessage();
                if (t.getCause() != null) {
                    errorMsg += "\nCausa: " + t.getCause().getMessage();
                }
                Toast.makeText(MainActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                t.printStackTrace();
            }
        });
    }

    private void agregarEmpresa() {
        String nombre = etNombreEmpresa.getText().toString().trim();
        if (nombre.isEmpty()) {
            etNombreEmpresa.setError("El nombre es obligatorio");
            return;
        }

        Empresa nuevaEmpresa = new Empresa();
        nuevaEmpresa.setNombre(nombre);
        nuevaEmpresa.setTelefonos(etTelefono.getText().toString().trim());
        nuevaEmpresa.setDomicilio(etDomicilio.getText().toString().trim());
        nuevaEmpresa.setObservaciones(etObservaciones.getText().toString().trim());
        nuevaEmpresa.setContacto(etContacto.getText().toString().trim());
        nuevaEmpresa.setAbreviatura(etAbreviatura.getText().toString().trim());

        // Guardar localmente primero
        long id = dbHelper.insertarEmpresa(nuevaEmpresa);
        nuevaEmpresa.setId((int) id);
        cargarEmpresas();
        limpiarFormulario();

        // Intentar sincronizar con API
        if (NetworkUtils.isNetworkAvailable(this)) {
            apiService.crearEmpresa(nuevaEmpresa).enqueue(new Callback<Empresa>() {
                @Override
                public void onResponse(Call<Empresa> call, Response<Empresa> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        // Actualizar con datos del servidor
                        Empresa empresaServer = response.body();
                        dbHelper.actualizarEmpresa(empresaServer);
                        cargarEmpresas();
                        Toast.makeText(MainActivity.this, "Empresa agregada y sincronizada", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Empresa> call, Throwable t) {
                    // Agregar a cola de sincronización
                    syncManager.agregarASyncQueue("Empresa", "INSERT", nuevaEmpresa.getId(), nuevaEmpresa);
                    Toast.makeText(MainActivity.this, "Empresa guardada localmente. Se sincronizará cuando haya conexión.", Toast.LENGTH_LONG).show();
                }
            });
        } else {
            // Offline: agregar a cola de sincronización
            syncManager.agregarASyncQueue("Empresa", "INSERT", nuevaEmpresa.getId(), nuevaEmpresa);
            Toast.makeText(this, "Empresa guardada localmente. Se sincronizará cuando haya conexión.", Toast.LENGTH_LONG).show();
        }
    }

    private void actualizarEmpresa() {
        String nombre = etNombreEmpresa.getText().toString().trim();
        if (nombre.isEmpty()) {
            etNombreEmpresa.setError("El nombre es obligatorio");
            return;
        }

        Empresa empresa = dbHelper.obtenerEmpresa(idEmpresaActual);
        if (empresa == null) {
            Toast.makeText(this, "Error: Empresa no encontrada", Toast.LENGTH_SHORT).show();
            return;
        }

        empresa.setNombre(nombre);
        empresa.setTelefonos(etTelefono.getText().toString().trim());
        empresa.setDomicilio(etDomicilio.getText().toString().trim());
        empresa.setObservaciones(etObservaciones.getText().toString().trim());
        empresa.setContacto(etContacto.getText().toString().trim());
        empresa.setAbreviatura(etAbreviatura.getText().toString().trim());

        // Actualizar localmente primero
        dbHelper.actualizarEmpresa(empresa);
        cargarEmpresas();
        limpiarFormulario();

        // Intentar sincronizar con API
        if (NetworkUtils.isNetworkAvailable(this)) {
            apiService.actualizarEmpresa(empresa.getId(), empresa).enqueue(new Callback<Empresa>() {
                @Override
                public void onResponse(Call<Empresa> call, Response<Empresa> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        // Actualizar con datos del servidor
                        Empresa empresaServer = response.body();
                        dbHelper.actualizarEmpresa(empresaServer);
                        cargarEmpresas();
                        Toast.makeText(MainActivity.this, "Empresa actualizada y sincronizada", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Empresa> call, Throwable t) {
                    // Agregar a cola de sincronización
                    syncManager.agregarASyncQueue("Empresa", "UPDATE", empresa.getId(), empresa);
                    Toast.makeText(MainActivity.this, "Empresa actualizada localmente. Se sincronizará cuando haya conexión.", Toast.LENGTH_LONG).show();
                }
            });
        } else {
            // Offline: agregar a cola de sincronización
            syncManager.agregarASyncQueue("Empresa", "UPDATE", empresa.getId(), empresa);
            Toast.makeText(this, "Empresa actualizada localmente. Se sincronizará cuando haya conexión.", Toast.LENGTH_LONG).show();
        }
    }

    private void eliminarEmpresa(Empresa empresa) {
        // Eliminar localmente primero
        dbHelper.eliminarEmpresa(empresa.getId());
        cargarEmpresas();

        // Intentar sincronizar con API
        if (NetworkUtils.isNetworkAvailable(this)) {
            apiService.eliminarEmpresa(empresa.getId()).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(MainActivity.this, "Empresa eliminada", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    // Agregar a cola de sincronización
                    syncManager.agregarASyncQueue("Empresa", "DELETE", empresa.getId(), empresa);
                    Toast.makeText(MainActivity.this, "Empresa eliminada localmente. Se sincronizará cuando haya conexión.", Toast.LENGTH_LONG).show();
                }
            });
        } else {
            // Offline: agregar a cola de sincronización
            syncManager.agregarASyncQueue("Empresa", "DELETE", empresa.getId(), empresa);
            Toast.makeText(this, "Empresa eliminada localmente. Se sincronizará cuando haya conexión.", Toast.LENGTH_LONG).show();
        }
    }

    private void mostrarMensajeSinConexion() {
        Toast.makeText(this,
                "No estás conectado a internet. Tus datos se guardarán de forma local y se subirán cuando te conectes a internet!",
                Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarEmpresas();
        // Si hay conexión, intentar sincronizar pendientes
        if (NetworkUtils.isNetworkAvailable(this)) {
            syncManager.sincronizarPendientes();
        }
    }
}

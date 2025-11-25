package com.example.ep_apisql_20nov.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ep_apisql_20nov.R;
import com.example.ep_apisql_20nov.models.Empresa;

import java.util.List;

public class EmpresaAdapter extends RecyclerView.Adapter<EmpresaAdapter.EmpresaViewHolder> {
    private List<Empresa> empresas;
    private OnEmpresaClickListener listener;

    public interface OnEmpresaClickListener {
        void onEmpresaClick(Empresa empresa);
        void onEditClick(Empresa empresa);
        void onDeleteClick(Empresa empresa);
    }

    public EmpresaAdapter(List<Empresa> empresas, OnEmpresaClickListener listener) {
        this.empresas = empresas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public EmpresaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_empresa, parent, false);
        return new EmpresaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EmpresaViewHolder holder, int position) {
        Empresa empresa = empresas.get(position);
        holder.bind(empresa);
    }

    @Override
    public int getItemCount() {
        return empresas != null ? empresas.size() : 0;
    }

    public void updateList(List<Empresa> nuevasEmpresas) {
        this.empresas = nuevasEmpresas;
        notifyDataSetChanged();
    }

    // Método helper para reemplazar $ por Bs.
    private String reemplazarDolarPorBs(String texto) {
        if (texto == null) {
            return null;
        }
        return texto.replace("$", "Bs.");
    }

    class EmpresaViewHolder extends RecyclerView.ViewHolder {
        private TextView tvNombreEmpresa;
        private TextView tvTelefono;
        private TextView tvDomicilio;
        private TextView tvObservaciones;
        private TextView tvContacto;
        private TextView tvAbreviatura;
        private Button btnEdit;
        private Button btnDelete;

        public EmpresaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombreEmpresa = itemView.findViewById(R.id.tvNombreEmpresa);
            tvTelefono = itemView.findViewById(R.id.tvTelefono);
            tvDomicilio = itemView.findViewById(R.id.tvDomicilio);
            tvObservaciones = itemView.findViewById(R.id.tvObservaciones);
            tvContacto = itemView.findViewById(R.id.tvContacto);
            tvAbreviatura = itemView.findViewById(R.id.tvAbreviatura);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        public void bind(Empresa empresa) {
            tvNombreEmpresa.setText(reemplazarDolarPorBs(empresa.getNombre() != null ? empresa.getNombre() : "Sin nombre"));
            
            if (empresa.getTelefonos() != null && !empresa.getTelefonos().isEmpty()) {
                tvTelefono.setText(reemplazarDolarPorBs(empresa.getTelefonos()));
            } else {
                tvTelefono.setText("Sin teléfono");
            }

            if (empresa.getDomicilio() != null && !empresa.getDomicilio().isEmpty()) {
                tvDomicilio.setText("Domicilio: " + reemplazarDolarPorBs(empresa.getDomicilio()));
            } else {
                tvDomicilio.setText("Domicilio: No especificado");
            }

            if (empresa.getObservaciones() != null && !empresa.getObservaciones().isEmpty()) {
                tvObservaciones.setText("Observaciones: " + reemplazarDolarPorBs(empresa.getObservaciones()));
            } else {
                tvObservaciones.setText("Observaciones: Ninguna");
            }

            if (empresa.getContacto() != null && !empresa.getContacto().isEmpty()) {
                tvContacto.setText("Contacto: " + reemplazarDolarPorBs(empresa.getContacto()));
            } else {
                tvContacto.setText("Contacto: No especificado");
            }

            if (empresa.getAbreviatura() != null && !empresa.getAbreviatura().isEmpty()) {
                tvAbreviatura.setText(reemplazarDolarPorBs(empresa.getAbreviatura()));
            } else {
                tvAbreviatura.setText("N/A");
            }

            // Click en el item
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEmpresaClick(empresa);
                }
            });

            // Botones de acción
            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditClick(empresa);
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(empresa);
                }
            });
        }
    }
}

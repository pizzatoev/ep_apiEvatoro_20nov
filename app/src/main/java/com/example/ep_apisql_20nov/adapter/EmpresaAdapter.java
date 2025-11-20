package com.example.ep_apisql_20nov.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ep_apisql_20nov.R;
import com.example.ep_apisql_20nov.models.Empresa;

import java.util.List;

public class EmpresaAdapter {
    private List<Empresa> empresa;
    private OnEmpresaClickListener listener;

    public interface OnInsumoClickListener {
        void onInsumoClick(Empresa empresa);
        void onEditClick(Empresa empresa);
        void onDeleteClick(Empresa empresa);
    }

    public EmpresaAdapter(List<Empresa> empresa, OnEmpresaClickListener listener) {
        this.empresa = empresa;
        this.listener = listener;
    }

    @NonNull
    @Override
    public InsumoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_insumo, parent, false);
        return new InsumoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InsumoViewHolder holder, int position) {
        Empresa empresa = empresa.get(position);
        holder.bind(empresa);
    }

    @Override
    public int getItemCount() {
        return empresa != null ? empresa.size() : 0;
    }

    public void updateList(List<Empresa> newInsumos) {
        this.empresa = newEmpresa;
        notifyDataSetChanged();
    }

    class InsumoViewHolder extends RecyclerView.ViewHolder {
        private TextView tvNombreEmpresa;
        private TextView tvTelefono;
        private TextView tvDomicilio;
        private TextView tvObservaciones;
        private TextView tvContacto;
        private TextView tvAbreviatura;

        public EmpresaViewHolder(@NonNull View itemView) {
            super(itemView);
            this.itemView = itemView;
            tvNombreEmpresa = itemView.findViewById(R.id.tvNombreEmpresa);
            tvTelefono = itemView.findViewById(R.id.tvTelefono);
            tvDomicilio = itemView.findViewById(R.id.tvDomicilio);
            tvObservaciones = itemView.findViewById(R.id.tvObservaciones);
            tvContacto = itemView.findViewById(R.id.tvContacto);
            tvAbreviatura = itemView.findViewById(R.id.tvAbreviatura);
        }

        public void bind(Empresa empresa) {
            tvNombreEmpresa.setText(empresa.getNombre());

            if (insumo.getCantidad() != null) {
                tvCantidad.setText(String.format("%.2f", insumo.getCantidad()));
            } else {
                tvCantidad.setText("0.00");
            }

            tvUnidadMedida.setText(insumo.getUnidadMedida() != null ? insumo.getUnidadMedida() : "");

            if (insumo.getPrecioUnitario() != null) {
                tvPrecioUnitario.setText(String.format("$%.2f", insumo.getPrecioUnitario()));
            } else {
                tvPrecioUnitario.setText("$0.00");
            }

            if (insumo.getPrecioTotal() != null) {
                tvPrecioTotal.setText(String.format("Total: $%.2f", insumo.getPrecioTotal()));
            } else {
                tvPrecioTotal.setText("Total: $0.00");
            }

            // Indicador de stock bajo
            if (insumo.isStockBajo()) {
                tvStockBajo.setVisibility(View.VISIBLE);
                tvStockBajo.setText("⚠ Stock Bajo");
                tvStockBajo.setBackgroundColor(itemView.getContext().getResources().getColor(android.R.color.holo_red_light));
            } else {
                tvStockBajo.setVisibility(View.GONE);
            }

            // Click en el item
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onInsumoClick(insumo);
                }
            });

            // Botones de acción (se pueden agregar en el layout)
            itemView.findViewById(R.id.btnEdit).setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditClick(insumo);
                }
            });

            itemView.findViewById(R.id.btnDelete).setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(insumo);
                }
            });

            itemView.findViewById(R.id.btnRestock).setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRestockClick(insumo);
                }
            });
        }
    }
}

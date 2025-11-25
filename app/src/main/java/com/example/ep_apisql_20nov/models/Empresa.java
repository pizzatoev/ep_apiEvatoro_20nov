package com.example.ep_apisql_20nov.models;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class Empresa implements Serializable {
    @SerializedName("IdEmpresa")
    private Integer idEmpresa;
    
    @SerializedName("Nombre")
    private String nombre;
    
    @SerializedName("Telefonos")
    private String telefonos;
    
    @SerializedName("Domicilio")
    private String domicilio;
    
    @SerializedName("Observaciones")
    private String observaciones;
    
    @SerializedName("Contacto")
    private String contacto;
    
    @SerializedName("Abreviatura")
    private String abreviatura;

    // Constructores
    public Empresa() {
    }

    public Empresa(String nombre, String telefonos, String domicilio, String observaciones, String contacto, String abreviatura) {
        this.nombre = nombre;
        this.telefonos = telefonos;
        this.domicilio = domicilio;
        this.observaciones = observaciones;
        this.contacto = contacto;
        this.abreviatura = abreviatura;
    }

    // Getters y Setters
    public Integer getIdEmpresa() {
        return idEmpresa;
    }

    public void setIdEmpresa(Integer idEmpresa) {
        this.idEmpresa = idEmpresa;
    }

    // Método de compatibilidad con código existente
    public Integer getId() {
        return idEmpresa;
    }

    public void setId(Integer id) {
        this.idEmpresa = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefonos() {
        return telefonos;
    }

    public void setTelefonos(String telefonos) {
        this.telefonos = telefonos;
    }

    public String getDomicilio() {
        return domicilio;
    }

    public void setDomicilio(String domicilio) {
        this.domicilio = domicilio;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getContacto() {
        return contacto;
    }

    public void setContacto(String contacto) {
        this.contacto = contacto;
    }

    public String getAbreviatura() {
        return abreviatura;
    }

    public void setAbreviatura(String abreviatura) {
        this.abreviatura = abreviatura;
    }
}


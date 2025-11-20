package com.example.ep_apisql_20nov.models;

import java.io.Serializable;

public class Empresa implements Serializable {
    private Integer id;
    private String nombre;
    private String telefonos;
    private Double domicilio;
    private String observaciones;
    private String contacto;
    private String abreviatura;

    // Constructores
    public Empresa() {
    }

    public Empresa(String tipo, String descripcion, Double monto, String fecha, String clasificacion) {
        this.nombre = nombre;
        this.telefonos = telefonos;
        this.domicilio = domicilio;
        this.observaciones = observaciones;
        this.contacto = contacto;
        this.abreviatura = abreviatura;
    }

    // Getters y Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombre () {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    public String getTelefonos () {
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

    public void setObservaciones(String monto) {
        this.observaciones = monto;
    }

    public String getContacto() {
        return contacto;
    }

    public void setContacto(String fecha) {
        this.contacto = contacto;
    }

    public String getAbreviatura() {
        return abreviatura;
    }

    public void setAbreviatura(String abreviatura) {
        this.abreviatura = abreviatura;
    }


}


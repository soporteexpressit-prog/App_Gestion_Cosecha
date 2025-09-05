package com.example.appcosecha.Modelos;

import java.util.ArrayList;

public class Variedades {

    private String _descripcion;

    public String getdescripcion() {
        return _descripcion;
    }

    public void setdescripcion(String _descripcion) {
        _descripcion = _descripcion;
    }

    public static ArrayList<Variedades> listado = new ArrayList<Variedades>();

    public static ArrayList<Variedades> getListado() {
        return listado;
    }

    public static void setListado(ArrayList<Variedades> alistado) {
        listado = alistado;
    }


    public Variedades(String _descripcion) {
        this._descripcion = _descripcion;
    }

    public String toString() {
        return _descripcion;
    }


}


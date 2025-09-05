package com.example.appcosecha.Modelos;

import java.util.ArrayList;

public class Lotes {

    private String _descripcion;


    public String getdescripcion() {
        return _descripcion;
    }

    public void setdescripcion(String _descripcion) {
        _descripcion = _descripcion;
    }

    public static ArrayList<Lotes> listado = new ArrayList<Lotes>();

    public static ArrayList<Lotes> getListado() {
        return listado;
    }

    public static void setListado(ArrayList<Lotes> alistado) {
        listado = alistado;
    }


    public Lotes(String _descripcion) {
        this._descripcion = _descripcion;
    }

    public String toString() {
        return _descripcion;
    }


}


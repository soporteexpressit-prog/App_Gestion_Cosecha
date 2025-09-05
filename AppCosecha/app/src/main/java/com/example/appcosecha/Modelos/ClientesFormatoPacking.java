package com.example.appcosecha.Modelos;

import java.util.ArrayList;

public class ClientesFormatoPacking {

    private String _descripcion;


    public String getdescripcion() {
        return _descripcion;
    }

    public void setdescripcion(String _descripcion) {
        _descripcion = _descripcion;
    }

    public static ArrayList<ClientesFormatoPacking> listado = new ArrayList<ClientesFormatoPacking>();

    public static ArrayList<ClientesFormatoPacking> getListado() {
        return listado;
    }

    public static void setListado(ArrayList<ClientesFormatoPacking> alistado) {
        listado = alistado;
    }


    public ClientesFormatoPacking(String _descripcion) {
        this._descripcion = _descripcion;
    }

    public String toString() {
        return _descripcion;
    }


}


package com.example.appcosecha.Modelos;

import java.util.ArrayList;

public class Unidades {

    private String _codigo;

    public String get_fecha() {
        return _fecha;
    }

    public void set_fecha(String _fecha) {
        this._fecha = _fecha;
    }

    private String _fecha;


    public static ArrayList<Unidades> listado = new ArrayList<Unidades>();

    public static ArrayList<Unidades> getListado() {
        return listado;
    }

    public static void setListado(ArrayList<Unidades> alistado) {
        listado = alistado;
    }


    public Unidades(String _codigo, String _fecha) {
        this._codigo = _codigo;
        this._fecha = _fecha;
    }

    public String toString() {
        return _codigo;
    }


}


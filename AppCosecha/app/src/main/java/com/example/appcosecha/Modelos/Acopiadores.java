package com.example.appcosecha.Modelos;

import java.util.ArrayList;

public class Acopiadores {

    private String _descripcion;
    private String _dni;


    public String getdescripcion() {
        return _descripcion;
    }

    public void setdescripcion(String _descripcion) {
        _descripcion = _descripcion;
    }


    public String get_dni() {
        return _dni;
    }

    public void set_dni(String _dni) {
        _dni = _dni;
    }

    public static ArrayList<Acopiadores> listado = new ArrayList<Acopiadores>();

    public static ArrayList<Acopiadores> getListado() {
        return listado;
    }

    public static void setListado(ArrayList<Acopiadores> alistado) {
        listado = alistado;
    }


    public Acopiadores(String _dni,String _descripcion) {
        this._dni=_dni;
        this._descripcion = _descripcion;
    }

    public String toString() {
        return _descripcion;
    }


}


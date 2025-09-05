package com.example.appcosecha.Modelos;

import java.util.ArrayList;

public class FormatoPacking {

    private String _codigo;

    public String getcodigo() {
        return _codigo;
    }

    public void setcodigo(String _codigo) {
        _codigo = _codigo;
    }
    private String _cliente;

    public String getcliente() {
        return _cliente;
    }

    public void setcliente(String _cliente) {
        _cliente = _cliente;
    }
    private String _descripcion;

    public String getdescripcion() {
        return _descripcion;
    }

    public void setdescripcion(String _descripcion) {
        _descripcion = _descripcion;
    }

    private String _peso;

    public String getpeso() {
        return _peso;
    }

    public void set_peso(String _peso) {
        _peso = _peso;
    }

    public static ArrayList<FormatoPacking> listado = new ArrayList<FormatoPacking>();

    public static ArrayList<FormatoPacking> getListado() {
        return listado;
    }

    public static void setListado(ArrayList<FormatoPacking> alistado) {
        listado = alistado;
    }


    public FormatoPacking(String _codigo,String _descripcion,String _peso) {
        this._codigo = _codigo;
        this._descripcion = _descripcion;
        this._peso = _peso;
    }

    public String toString() {
        return _descripcion;
    }


}


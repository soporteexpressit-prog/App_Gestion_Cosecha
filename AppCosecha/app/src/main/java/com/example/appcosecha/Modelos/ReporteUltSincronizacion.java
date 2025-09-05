package com.example.appcosecha.Modelos;


import java.util.ArrayList;

public class ReporteUltSincronizacion {

    private String _datos;

    public String get_datos() {
        return _datos;
    }

    public void set_datos(String _datos) {
        this._datos = _datos;
    }

    public String get_fechahora() {
        return _fechahora;
    }

    public void set_fechahora(String _fechahora) {
        this._fechahora = _fechahora;
    }

    public String get_transicion() {
        return _transicion;
    }

    public void set_transicion(String _transicion) {
        this._transicion = _transicion;
    }

    public int get_total() {
        return _total;
    }

    public void set_total(int _total) {
        this._total = _total;
    }

    private  String _fechahora;
    private  String _transicion;
    private int _total;


    public static ArrayList<ReporteUltSincronizacion> listado = new ArrayList<ReporteUltSincronizacion>();

    public static ArrayList<ReporteUltSincronizacion> getListado() {
        return listado;
    }

    public static void setListado(ArrayList<ReporteUltSincronizacion> alistado) {
        listado = alistado;
    }



}

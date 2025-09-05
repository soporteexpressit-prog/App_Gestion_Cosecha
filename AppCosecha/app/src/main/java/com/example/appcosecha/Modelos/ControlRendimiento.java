package com.example.appcosecha.Modelos;


import java.util.ArrayList;

public class ControlRendimiento {
    public String get_datos() {
        return _datos;
    }

    public void set_datos(String _datos) {
        this._datos = _datos;
    }

    public int get_total() {
        return _total;
    }

    public void set_total(int _total) {
        this._total = _total;
    }

    private String _datos;

    public String get_dni() {
        return _dni;
    }

    public void set_dni(String _dni) {
        this._dni = _dni;
    }

    private  String _dni;
    private int _total;

    public String get_estado() {
        return _estado;
    }

    public void set_estado(String _estado) {
        this._estado = _estado;
    }

    private  String _estado;

    public String get_tiempo() {
        return _tiempo;
    }

    public void set_tiempo(String _tiempo) {
        this._tiempo = _tiempo;
    }

    private  String _tiempo;

    public String get_lote() {
        return _lote;
    }

    public void set_lote(String _lote) {
        this._lote = _lote;
    }

    public String get_caporal() {
        return _caporal;
    }

    public void set_caporal(String _caporal) {
        this._caporal = _caporal;
    }

    private  String _lote;
    private String _caporal;

    public static ArrayList<ControlRendimiento> listado = new ArrayList<ControlRendimiento>();

    public static ArrayList<ControlRendimiento> getListado() {
        return listado;
    }

    public static void setListado(ArrayList<ControlRendimiento> alistado) {
        listado = alistado;
    }



}

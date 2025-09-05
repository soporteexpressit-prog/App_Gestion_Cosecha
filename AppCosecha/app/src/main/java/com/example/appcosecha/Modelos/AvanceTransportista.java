package com.example.appcosecha.Modelos;


import java.util.ArrayList;

public class AvanceTransportista {

    public String get_estado() {
        return _estado;
    }

    public void set_estado(String _estado) {
        this._estado = _estado;
    }

    private  String _estado;
    private  String _fundo;
    private String _categoria;

    public String get_fundo() {
        return _fundo;
    }

    public void set_fundo(String _fundo) {
        this._fundo = _fundo;
    }

    public String get_categoria() {
        return _categoria;
    }

    public void set_categoria(String _categoria) {
        this._categoria = _categoria;
    }

    public String get_variedad() {
        return _variedad;
    }

    public void set_variedad(String _variedad) {
        this._variedad = _variedad;
    }

    public Double get_pesobruto() {
        return _pesobruto;
    }

    public void set_pesobruto(Double _pesobruto) {
        this._pesobruto = _pesobruto;
    }

    public Double get_totaljabas() {
        return _totaljabas;
    }

    public void set_totaljabas(Double _totaljabas) {
        this._totaljabas = _totaljabas;
    }

    private String _variedad;
    private Double _pesobruto;
    private Double _totaljabas;

    public static ArrayList<AvanceTransportista> listado = new ArrayList<AvanceTransportista>();

    public static ArrayList<AvanceTransportista> getListado() {
        return listado;
    }

    public static void setListado(ArrayList<AvanceTransportista> alistado) {
        listado = alistado;
    }



}

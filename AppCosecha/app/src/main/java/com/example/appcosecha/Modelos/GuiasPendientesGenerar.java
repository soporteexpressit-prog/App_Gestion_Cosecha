package com.example.appcosecha.Modelos;


import java.util.ArrayList;

public class GuiasPendientesGenerar {


    private  String _fundo;
    private String _categoria;
    private String _variedad;
    private String _cultivo;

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

    public String get_cultivo() {
        return _cultivo;
    }

    public void set_cultivo(String _cultivo) {
        this._cultivo = _cultivo;
    }

    public Integer get_totaljarras() {
        return _totaljarras;
    }

    public void set_totaljarras(Integer _totaljarras) {
        this._totaljarras = _totaljarras;
    }

    public Integer get_totaljabas() {
        return _totaljabas;
    }

    public void set_totaljabas(Integer _totaljabas) {
        this._totaljabas = _totaljabas;
    }

    private Integer _totaljarras;
    private Integer _totaljabas;

    public static ArrayList<GuiasPendientesGenerar> listado = new ArrayList<GuiasPendientesGenerar>();

    public static ArrayList<GuiasPendientesGenerar> getListado() {
        return listado;
    }

    public static void setListado(ArrayList<GuiasPendientesGenerar> alistado) {
        listado = alistado;
    }



}

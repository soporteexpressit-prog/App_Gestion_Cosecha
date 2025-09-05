package com.example.appcosecha.Modelos;


import java.util.ArrayList;

public class ReportePaletconFormato {

    public String get_codpalet() {
        return _codpalet;
    }

    public void set_codpalet(String _codpalet) {
        this._codpalet = _codpalet;
    }

    public String get_cliente() {
        return _cliente;
    }

    public void set_cliente(String _cliente) {
        this._cliente = _cliente;
    }

    public String get_formato() {
        return _formato;
    }

    public void set_formato(String _formato) {
        this._formato = _formato;
    }

    public String get_pesonetocaja() {
        return _pesonetocaja;
    }

    public void set_pesonetocaja(String _pesonetocaja) {
        this._pesonetocaja = _pesonetocaja;
    }

    public String get_numcajas() {
        return _numcajas;
    }

    public void set_numcajas(String _numcajas) {
        this._numcajas = _numcajas;
    }

    public String get_totalpesoneto() {
        return _totalpesoneto;
    }

    public void set_totalpesoneto(String _totalpesoneto) {
        this._totalpesoneto = _totalpesoneto;
    }

    private String _codpalet;
    private String _cliente;
    private String _formato;
    private String _pesonetocaja;
    private String _numcajas;
    private String _totalpesoneto;




    public static ArrayList<ReportePaletconFormato> listado = new ArrayList<ReportePaletconFormato>();

    public static ArrayList<ReportePaletconFormato> getListado() {
        return listado;
    }

    public static void setListado(ArrayList<ReportePaletconFormato> alistado) {
        listado = alistado;
    }



}

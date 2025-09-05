package com.example.appcosecha.Modelos;


import java.util.ArrayList;

public class DetalleUnidadesAvance {
    private String _codunidad;
    private String _fechahora;

    public String get_categoria() {
        return _categoria;
    }

    public void set_categoria(String _categoria) {
        this._categoria = _categoria;
    }

    private  String _categoria;

    public int get_indice() {
        return _indice;
    }

    public void set_indice(int _indice) {
        this._indice = _indice;
    }

    private  int _indice;

    public int get_id() {
        return _id;
    }

    public void set_id(int _id) {
        this._id = _id;
    }

    public int get_idavance() {
        return _idavance;
    }

    public void set_idavance(int _idavance) {
        this._idavance = _idavance;
    }

    private  int _id;
private int _idavance;

    public String get_codunidad() {
        return _codunidad;
    }

    public void set_codunidad(String _codunidad) {
        this._codunidad = _codunidad;
    }

    public String get_fechahora() {
        return _fechahora;
    }

    public void set_fechahora(String _fechahora) {
        this._fechahora = _fechahora;
    }

    public static ArrayList<DetalleUnidadesAvance> listado = new ArrayList<DetalleUnidadesAvance>();

    public static ArrayList<DetalleUnidadesAvance> getListado() {
        return listado;
    }

    public static void setListado(ArrayList<DetalleUnidadesAvance> alistado) {
        listado = alistado;
    }


}

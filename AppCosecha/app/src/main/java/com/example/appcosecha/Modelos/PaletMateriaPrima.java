package com.example.appcosecha.Modelos;


import java.util.ArrayList;

public class PaletMateriaPrima {


    public String get_codigo() {
        return _codigo;
    }

    public void set_codigo(String _codigo) {
        this._codigo = _codigo;
    }

    public String get_variedad() {
        return _variedad;
    }

    public void set_variedad(String _variedad) {
        this._variedad = _variedad;
    }

    public String get_cliente() {
        return _cliente;
    }

    public void set_cliente(String _cliente) {
        this._cliente = _cliente;
    }

    public String get_estado() {
        return _estado;
    }

    public void set_estado(String _estado) {
        this._estado = _estado;
    }

    private  String _codigo;
    private  String _variedad;
    private  String _cliente;
    private  String _estado;



    public static ArrayList<PaletMateriaPrima> listado = new ArrayList<PaletMateriaPrima>();

    public static ArrayList<PaletMateriaPrima> getListado() {
        return listado;
    }

    public static void setListado(ArrayList<PaletMateriaPrima> alistado) {
        listado = alistado;
    }


    public String toString() {
        return _codigo;
    }


}

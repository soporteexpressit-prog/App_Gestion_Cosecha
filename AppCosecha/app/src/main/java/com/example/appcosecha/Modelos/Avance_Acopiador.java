package com.example.appcosecha.Modelos;


import java.util.ArrayList;

public class Avance_Acopiador {
    private int _codigo;
    private  String _dni;

    public Double get_peso_nacional() {
        return _peso_nacional;
    }

    public void set_peso_nacional(Double _peso_nacional) {
        this._peso_nacional = _peso_nacional;
    }

    private  Double _peso_nacional;
    public String get_datos_jabero() {
        return _datos_jabero;
    }

    public void set_datos_jabero(String _datos_jabero) {
        this._datos_jabero = _datos_jabero;
    }

    private  String _datos_jabero;
    private  String _fechahora;
    private String _estado;
    private  int _cantnacional;
    private  int _cantexport;

    public int get_migrado() {
        return _migrado;
    }

    public void set_migrado(int _migrado) {
        this._migrado = _migrado;
    }
    private  int _migrado;

    public int get_cantnacional() {
        return _cantnacional;
    }

    public void set_cantnacional(int _cantnacional) {
        this._cantnacional = _cantnacional;
    }

    public int get_cantexport() {
        return _cantexport;
    }

    public void set_cantexport(int _cantexport) {
        this._cantexport = _cantexport;
    }


    private  int _indice;

    public int get_codigo() {
        return _codigo;
    }

    public void set_codigo(int _codigo) {
        this._codigo = _codigo;
    }

    public String get_dni() {
        return _dni;
    }

    public void set_dni(String _dni) {
        this._dni = _dni;
    }

    public String get_fechahora() {
        return _fechahora;
    }

    public void set_fechahora(String _fechahora) {
        this._fechahora = _fechahora;
    }

    public String get_estado() {
        return _estado;
    }

    public void set_estado(String _estado) {
        this._estado = _estado;
    }

    public int get_indice() {
        return _indice;
    }

    public void set_indice(int _indice) {
        this._indice = _indice;
    }




    public static ArrayList<Avance_Acopiador> listado = new ArrayList<Avance_Acopiador>();

    public static ArrayList<Avance_Acopiador> getListado() {
        return listado;
    }

    public static void setListado(ArrayList<Avance_Acopiador> alistado) {
        listado = alistado;
    }



    public static class DetalleGrupos{

        public int get_codigo() {
            return _codigo;
        }

        public void set_codigo(int _codigo) {
            this._codigo = _codigo;
        }

        public int get_codavance() {
            return _codavance;
        }

        public void set_codavance(int _codavance) {
            this._codavance = _codavance;
        }

        public int get_codjarra() {
            return _codjarra;
        }

        public void set_codjarra(int _codjarra) {
            this._codjarra = _codjarra;
        }

        private int _codigo;
        private  int _codavance;
        private  int _codjarra;

        public static ArrayList<DetalleGrupos> listado_detalle = new ArrayList<DetalleGrupos>();

        public static ArrayList<DetalleGrupos> getListadoDetalle() {
            return listado_detalle;
        }

        public static void setListadoDetalle(ArrayList<DetalleGrupos> alistado_detalle) {
            listado_detalle = alistado_detalle;
        }



    }

}

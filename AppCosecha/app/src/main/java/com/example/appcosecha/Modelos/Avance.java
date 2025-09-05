package com.example.appcosecha.Modelos;


import java.util.ArrayList;

public class Avance {
    private int _codigo;
    private int _codgrupo ;
    private String _codlote;
    private String _codcaporal;
    private  String _dni;
    private  String _datos;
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

    public double get_cantjabas_nacional() {
        return _cantjabas_nacional;
    }

    public void set_cantjabas_nacional(double _cantjabas_nacional) {
        this._cantjabas_nacional = _cantjabas_nacional;
    }

    public double get_cantjabas_export() {
        return _cantjabas_export;
    }

    public void set_cantjabas_export(double _cantjabas_export) {
        this._cantjabas_export = _cantjabas_export;
    }

    private  double _cantjabas_nacional;
    private  double _cantjabas_export;

    private  int _indice;

    public int get_codigo() {
        return _codigo;
    }

    public void set_codigo(int _codigo) {
        this._codigo = _codigo;
    }

    public int get_codgrupo() {
        return _codgrupo;
    }

    public void set_codgrupo(int _codgrupo) {
        this._codgrupo = _codgrupo;
    }

    public String get_codlote() {
        return _codlote;
    }

    public void set_codlote(String _codlote) {
        this._codlote = _codlote;
    }

    public String get_codcaporal() {
        return _codcaporal;
    }

    public void set_codcaporal(String _codcaporal) {
        this._codcaporal = _codcaporal;
    }

    public String get_dni() {
        return _dni;
    }

    public void set_dni(String _dni) {
        this._dni = _dni;
    }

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




    public static ArrayList<Avance> listado = new ArrayList<Avance>();

    public static ArrayList<Avance> getListado() {
        return listado;
    }

    public static void setListado(ArrayList<Avance> alistado) {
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

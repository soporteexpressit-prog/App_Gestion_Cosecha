package com.example.appcosecha.Modelos;


import java.util.ArrayList;

public class Grupos {
    private int _codigo;
    private String _fechahora;
    private String _codlote;
    private boolean showMenu = false;
    public String get_codvariedad() {
        return _codvariedad;
    }
    public boolean isShowMenu() {
        return showMenu;
    }

    public void setShowMenu(boolean showMenu) {
        this.showMenu = showMenu;
    }

    public void set_codvariedad(String _codvariedad) {
        this._codvariedad = _codvariedad;
    }

    private String _codvariedad;
    private String _codcaporal;
    private String _estado;

    public String get_numpersonas() {
        return _numpersonas;
    }

    public void set_numpersonas(String _numpersonas) {
        this._numpersonas = _numpersonas;
    }

    private String _numpersonas;
    private  int _indice;


    public static ArrayList<Grupos> listado = new ArrayList<Grupos>();

    public static ArrayList<Grupos> getListado() {
        return listado;
    }

    public static void setListado(ArrayList<Grupos> alistado) {
        listado = alistado;
    }

    public int get_codigo() {
        return _codigo;
    }

    public void set_codigo(int _codigo) {
        this._codigo = _codigo;
    }

    public String get_fechahora() {
        return _fechahora;
    }

    public void set_fechahora(String _fechahora) {
        this._fechahora = _fechahora;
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




    public static class DetalleGrupos{

        private String _dni;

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

        private String _datos;


        public static ArrayList<DetalleGrupos> listado_detalle = new ArrayList<DetalleGrupos>();

        public static ArrayList<DetalleGrupos> getListadoDetalle() {
            return listado_detalle;
        }

        public static void setListadoDetalle(ArrayList<DetalleGrupos> alistado_detalle) {
            listado_detalle = alistado_detalle;
        }



    }

}

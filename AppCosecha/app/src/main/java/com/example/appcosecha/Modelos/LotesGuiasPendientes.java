package com.example.appcosecha.Modelos;


import java.util.ArrayList;

public class LotesGuiasPendientes {


    private  String _lote;
    private  String _variedad;

    public String get_lote() {
        return _lote;
    }

    public void set_lote(String _lote) {
        this._lote = _lote;
    }

    public String get_variedad() {
        return _variedad;
    }

    public void set_variedad(String _variedad) {
        this._variedad = _variedad;
    }

    public String get_categoria() {
        return _categoria;
    }

    public void set_categoria(String _categoria) {
        this._categoria = _categoria;
    }

    private  String _categoria;



    public static ArrayList<LotesGuiasPendientes> listado = new ArrayList<LotesGuiasPendientes>();

    public static ArrayList<LotesGuiasPendientes> getListado() {
        return listado;
    }

    public static void setListado(ArrayList<LotesGuiasPendientes> alistado) {
        listado = alistado;
    }


    public String toString() {
        return _lote;
    }


    public static class Detalle_CholocalesGuias_obj{

        private String _cholocal;

        public String get_cholocal() {
            return _cholocal;
        }

        public void set_cholocal(String _cholocal) {
            this._cholocal = _cholocal;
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

        public int get_indice() {
            return _indice;
        }

        public void set_indice(int _indice) {
            this._indice = _indice;
        }

        private String _categoria;
        private String _variedad;

        private  int _indice;

        public static ArrayList<LotesGuiasPendientes.Detalle_CholocalesGuias_obj> listado_detalle = new ArrayList<LotesGuiasPendientes.Detalle_CholocalesGuias_obj>();

        public static ArrayList<LotesGuiasPendientes.Detalle_CholocalesGuias_obj> getListadoDetalle() {
            return listado_detalle;
        }

        public static void setListadoDetalle(ArrayList<LotesGuiasPendientes.Detalle_CholocalesGuias_obj> alistado_detalle) {
            listado_detalle = alistado_detalle;
        }
        public String toString() {
            return _cholocal;
        }
    }

    public static class Detalle_LotesGuias_obj{

        private String _codlote;
        private int _cantidad;

        public String get_codlote() {
            return _codlote;
        }

        public void set_codlote(String _codlote) {
            this._codlote = _codlote;
        }

        public int get_cantidad() {
            return _cantidad;
        }

        public void set_cantidad(int _cantidad) {
            this._cantidad = _cantidad;
        }

        public int get_indice() {
            return _indice;
        }

        public void set_indice(int _indice) {
            this._indice = _indice;
        }

        private  int _indice;

        public static ArrayList<LotesGuiasPendientes.Detalle_LotesGuias_obj> listado_detalle = new ArrayList<LotesGuiasPendientes.Detalle_LotesGuias_obj>();

        public static ArrayList<LotesGuiasPendientes.Detalle_LotesGuias_obj> getListadoDetalle() {
            return listado_detalle;
        }

        public static void setListadoDetalle(ArrayList<LotesGuiasPendientes.Detalle_LotesGuias_obj> alistado_detalle) {
            listado_detalle = alistado_detalle;
        }

    }


}

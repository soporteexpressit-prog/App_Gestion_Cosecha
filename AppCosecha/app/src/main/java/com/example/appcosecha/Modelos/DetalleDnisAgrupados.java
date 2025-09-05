package com.example.appcosecha.Modelos;


import java.util.ArrayList;

public class DetalleDnisAgrupados {
    private String _dni;
    private String _datos;
    private  int _indice;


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

    public static ArrayList<DetalleDnisAgrupados> listado = new ArrayList<DetalleDnisAgrupados>();

    public static ArrayList<DetalleDnisAgrupados> getListado() {
        return listado;
    }

    public static void setListado(ArrayList<DetalleDnisAgrupados> alistado) {
        listado = alistado;
    }



    public static class Detalle_Dni_obj{

        private String _dni;
        private String _datos;
        private  int _indice;

        public int get_coddetalle() {
            return _coddetalle;
        }

        public void set_coddetalle(int _coddetalle) {
            this._coddetalle = _coddetalle;
        }

        private  int _coddetalle;

        public int getIndice() {
            return _indice;
        }

        public void setIndice(int _indice) {
            this._indice = _indice;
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

        public static ArrayList<Detalle_Dni_obj> listado_detalle = new ArrayList<Detalle_Dni_obj>();

        public static ArrayList<Detalle_Dni_obj> getListadoDetalle() {
            return listado_detalle;
        }

        public static void setListadoDetalle(ArrayList<Detalle_Dni_obj> alistado_detalle) {
            listado_detalle = alistado_detalle;
        }

    }


}

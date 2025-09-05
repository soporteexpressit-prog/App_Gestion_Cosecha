package com.example.appcosecha.Bd.utilidades;


public class Utilidades {
    //Identificador Global
    public static final String V_IMEI="imei";
    public static final String V_IMEI_RECEPTOR="imeireceptor";
    public static final String V_FECHAHORA_RECEPTOR="fechahorareceptor";
    public static final String V_MIGRACION="migracion";

    //Constantes campos tabla usuarios
    public static final String TABLA_USUARIOS="tbusuarios";
    public static final String V_USUARIO="usuario";
    public static final String V_CLAVE="clave";
    public static final String V_DATOS="datos";
    public static final String V_MODULO="modulo";

    public static final String CREAR_TABLA_USUARIOS="CREATE TABLE " +
            ""+TABLA_USUARIOS+" ("+V_USUARIO+" " +
            "TEXT, "+V_CLAVE+" TEXT, "+V_MODULO+" TEXT, "+V_DATOS+" TEXT)";

    //Constantes campos tabla personas
    public static final String TABLA_PERSONAS_NISIRA="tbperonas";
    public static final String V_ID="dni";
    public static final String V_NOMBRE="datos";
    public static final String V_ROL="rol";

    public static final String CREAR_TABLA_PERSONAS_NISIRA="CREATE TABLE " +
            ""+TABLA_PERSONAS_NISIRA+" ("+V_ID+" " +
            "TEXT, "+V_NOMBRE+" TEXT)";

    //Constantes campos tabla programacion
    public static final String TABLA_PROGRAMACION="tbprogramacion";
    public static final String V_CODLOTE2="codlote";
    public  static final String V_DNI2="dni";
    public  static final String V_FECHA2="fecha";


        public static final String CREAR_TABLA_PROGRAMACION="CREATE TABLE " +
                ""+TABLA_PROGRAMACION+" ("+V_CODLOTE2+" TEXT,"+V_DNI2+" TEXT,"+V_FECHA2+" TEXT)";

    //Constantes campos tabla variedad
    public static final String TABLA_VARIEDAD="tbvariedad";
    public  static final String V_VARIEDAD="variedad";


    public static final String CREAR_TABLA_VARIEDAD="CREATE TABLE " +
            ""+TABLA_VARIEDAD+" ("+V_CODLOTE2+" TEXT,"+V_VARIEDAD+" TEXT)";


    //Constantes campos tabla grupos
    public static final String TABLA_GRUPOS="tbgrupo";
    public static final String V_CODIGO_3="codigo";
    public static final String V_FECHAHORA_3="fechahora";
    public static final String V_CODLOTE_3="codlote";
    public static final String V_CODVARIEDAD_3="codvariedad";
    public static final String V_CODCAPORAL_3="codcaporal";
    public static final String V_CODJABERO_3="codjabero";
    public static final String V_NUMPERSONAS_3="numpersonas";
    public static final String V_ESTADO_3="estado"; //BLOQUEADO O ACTIVO

    public static final String CREAR_TABLA_GRUPOS="CREATE TABLE " +
            ""+TABLA_GRUPOS+" ("+V_CODIGO_3+" INTEGER PRIMARY KEY AUTOINCREMENT, "
            +V_FECHAHORA_3+" TEXT, "+V_CODLOTE_3+" TEXT,"+V_CODVARIEDAD_3+" TEXT,"+V_CODCAPORAL_3+" TEXT,"+V_CODJABERO_3+" TEXT,"+V_NUMPERSONAS_3+" TEXT,"+V_ESTADO_3+" TEXT,"+V_IMEI+" TEXT,"+V_IMEI_RECEPTOR+" TEXT,"+V_MIGRACION+" INTEGER)";


    //Constantes campos tabla detallegrupos
    public static final String TABLA_DETALLE_GRUPOS="tbdetgrupo";
    public static final String V_CODIGO_4="codigo";
    public static final String V_CODGRUPO4="codgrupo";
    public static final String V_DNI4="dni";
    public static final String V_DATOS4="datos";
    public static final String V_FECHA4="fechahora";

    public static final String CREAR_TABLA_DETALLE_GRUPOS="CREATE TABLE " +
            ""+TABLA_DETALLE_GRUPOS+" ("+V_CODIGO_4+" INTEGER PRIMARY KEY AUTOINCREMENT, "
            +V_CODGRUPO4+" INTEGER, "+V_DNI4+" TEXT,"+V_DATOS4+" TEXT,"+V_FECHA4+" TEXT)";



    //Constantes campos tabla avance de cosecha
    public static final String TABLA_AVANCE="tbavance";
    public static final String V_CODIGO5="codigo";
    public static final String V_FECHAHORA5="fechahora";
    public static final String V_CODCOSECHADOR5="codcosechador";
    public static final String V_DATOS_COSECHADOR5="datos_cosechador";
    public  static  final String V_CODJABERO5="codjabero";
    public static final String V_CODCAPORAL5="codcaporal";
    public static final String V_CODLOTE5="codlote";
    public static final String V_VARIEDAD5="variedad";

    public static final String V_CANTJABAS_NACIONAL5="cantjabas_nacional";
    public static final String V_CANTJARRAS_NACIONAL5="cantjarras_nacional";
    public static final String V_CANTJABAS_EXPORT5="cantjabas_export";
    public static final String V_CANTJARRAS_EXPORT5="cantjarras_export";

    public static final String V_CODGRUPO5="codgrupo";
    public static final String V_ESTADO5="estado";



    public static final String CREAR_TABLA_AVANCE="CREATE TABLE " +
            ""+TABLA_AVANCE+" ("+V_CODIGO5+" INTEGER PRIMARY KEY AUTOINCREMENT, "
            +V_FECHAHORA5+" TEXT, "
            +V_CODCOSECHADOR5+" TEXT, "
            + V_DATOS_COSECHADOR5+" TEXT, "
            +V_CODJABERO5+" TEXT,"
            +V_CODCAPORAL5+" TEXT,"
            +V_CODLOTE5+" TEXT,"
            +V_VARIEDAD5+" TEXT,"
            +V_CANTJARRAS_NACIONAL5 +" INT,"
            +V_CANTJABAS_NACIONAL5+" DOUBLE,"
            +V_CANTJARRAS_EXPORT5+" INT,"
            +V_CANTJABAS_EXPORT5+" DOUBLE,"
            +V_CODGRUPO5+" INTEGER,"
            +V_ESTADO5+" TEXT,"
            +V_IMEI+" TEXT,"
            +V_MIGRACION+" INTEGER)";



    //Constantes campos tabla detalle avance de cosecha
    public static final String TABLA_DETALLE_AVANCE="tbdetavance";
    public static final String V_CODIGO6="codigo";
    public static final String V_CODAVANCE6="codavance";
    public static final String V_CODJARRA6="codjarra";
    public static final String V_FECHAHORA6="fechahora";
    public static final String V_CATEGORIA6="categoria";

    public static final String CREAR_TABLA_DETALLE_AVANCE="CREATE TABLE " +
            ""+TABLA_DETALLE_AVANCE+" ("+V_CODIGO6+" INTEGER PRIMARY KEY AUTOINCREMENT, "
            +V_CODAVANCE6+" INTEGER, "
            +V_CODJARRA6+" INTEGER,"
            +V_FECHAHORA6+" TEXT,"
            +V_CATEGORIA6+" TEXT,"
            +V_MIGRACION+" INTEGER)";







    //Constantes campos tabla avance de jabero
    public static final String TABLA_AVANCE_JABERO="tbavance_jabero";
    public static final String V_CODIGO7="codigo";
    public static final String V_DATOSJABERO7="datosjabero";
    public static final String V_FECHAHORA7="fechahora";
    public static final String V_CODIGOACOPIADOR7="codacopiador";

    public static final String V_CODIGOJABERO7="codjabero";
    public static final String V_CANTJARRAS_NACIONAL7="cantjarras_nacional";
    public static final String V_CANTJARRAS_EXPORT7="cantjarras_export";
    public static final String V_ESTADO7="estado";


    public static final String CREAR_TABLA_AVANCE_JABERO="CREATE TABLE " +
            ""+TABLA_AVANCE_JABERO+" ("+V_CODIGO7+" INTEGER PRIMARY KEY AUTOINCREMENT, "
            +V_DATOSJABERO7+" TEXT, "
            +V_FECHAHORA7+" TEXT, "
            +V_CODIGOACOPIADOR7+" TEXT, "
            +V_CODIGOJABERO7+" TEXT, "
            +V_CANTJARRAS_NACIONAL7+" TEXT, "
            +V_CANTJARRAS_EXPORT7+" TEXT, "
            +V_ESTADO7+" TEXT, "
            +V_IMEI+" TEXT,"
            +V_IMEI_RECEPTOR+" TEXT,"
            +V_MIGRACION+" INTEGER)";


    //Constantes campos tabla detalle avance de cosecha
    public static final String TABLA_DETALLE_AVANCE_JABERO="tbdetavance_jabero";
    public static final String V_CODIGO8="codigo";
    public static final String V_CODAVANCEJABERO8="codavance";
    public static final String V_FECHAHORAAVANCE8="fechahoraavance";
    public static final String V_CANTJARRAS_NACIONAL8="cantjarras_nacional";
    public static final String V_CANTJARRAS_EXPORT8="cantjarras_export";

    public static final String CREAR_TABLA_DETALLE_AVANCE_JABERO="CREATE TABLE " +
            ""+TABLA_DETALLE_AVANCE_JABERO+" ("+V_CODIGO8+" INTEGER PRIMARY KEY AUTOINCREMENT, "
            +V_CODAVANCEJABERO8+" TEXT,"
            +V_FECHAHORAAVANCE8+" TEXT,"
            +V_CANTJARRAS_NACIONAL8+" TEXT,"
            +V_CANTJARRAS_EXPORT8+" TEXT,"
            +V_IMEI_RECEPTOR+" TEXT)";








    //Constantes campos tabla avance de acopiador
    public static final String TABLA_AVANCE_ACOPIADOR="tbavance_acopiador";
    public static final String V_CODIGO9="codigo";
    public static final String V_DATOSACOPIADOR9="datosacopiador";
    public static final String V_FECHAHORA9="fechahora";
    public static final String V_CODIGOTRANSPORTISTA9="codtrasnportista";
    public static final String V_CODIGOACOPIADOR9="codacopiador";
    public static final String V_CANTJARRAS_NACIONAL9="cantjarras_nacional";
    public static final String V_CANTJARRAS_EXPORT9="cantjarras_export";
    public static final String V_PESONACIONAL9="pesonacional";
    public static final String V_ESTADO9="estado";


    public static final String CREAR_TABLA_AVANCE_ACOPIADOR="CREATE TABLE " +
            ""+TABLA_AVANCE_ACOPIADOR+" ("+V_CODIGO9+" INTEGER PRIMARY KEY AUTOINCREMENT, "
            +V_DATOSACOPIADOR9+" TEXT, "
            +V_FECHAHORA9+" TEXT, "
            +V_CODIGOTRANSPORTISTA9+" TEXT, "
            +V_CODIGOACOPIADOR9+" TEXT, "
            +V_CANTJARRAS_NACIONAL9+" TEXT, "
            +V_CANTJARRAS_EXPORT9+" TEXT, "
            +V_PESONACIONAL9+" TEXT, "
            +V_ESTADO9+" TEXT, "
            +V_IMEI+" TEXT,"
            +V_IMEI_RECEPTOR+" TEXT,"
            +V_MIGRACION+" INTEGER)";


    //Constantes campos tabla detalle avance de cosecha
    public static final String TABLA_DETALLE_AVANCE_ACOPIADOR="tbdetavance_acopiador";
    public static final String V_CODIGO10="codigo";
    public static final String V_CODAVANCECAOPIADOR10="codavance";
    public static final String V_FECHAHORAAVANCE10="fechahoraavance";
    public static final String V_CANTJARRAS_NACIONAL10="cantjarras_nacional";
    public static final String V_CANTJARRAS_EXPORT10="cantjarras_export";

    public static final String CREAR_TABLA_DETALLE_AVANCE_ACOPIADOR="CREATE TABLE " +
            ""+TABLA_DETALLE_AVANCE_ACOPIADOR+" ("+V_CODIGO10+" INTEGER PRIMARY KEY AUTOINCREMENT, "
            +V_CODAVANCECAOPIADOR10+" TEXT,"
            +V_FECHAHORAAVANCE10+" TEXT,"
            +V_CANTJARRAS_NACIONAL10+" TEXT,"
            +V_CANTJARRAS_EXPORT10+" TEXT,"
            +V_IMEI_RECEPTOR+" TEXT)";



    public static final String TABLA_BLOQUEOS="tbbloqueos";
    public static final String V_DNI11="dni";
    public static final String V_ESTADO11="estado";

    public static final String CREAR_TABLA_BLOQUEOS="CREATE TABLE " +
            ""+TABLA_BLOQUEOS+" ("+V_DNI11+" TEXT PRIMARY KEY, "
            +V_ESTADO11+" TEXT)";


    public static final String TABLA_PLACAS="tbplacas";
    public static final String V_PLACA12="placa";

    public static final String CREAR_TABLA_PLACAS="CREATE TABLE " +
            ""+TABLA_PLACAS+" ("+V_PLACA12+" TEXT)";


    public static final String TABLA_FORMATOPACKING="tbformatopacking";
    public  static final String V_COD13="cod";
    public  static final String V_CLIENTE13="cliente";
    public  static final String V_FORMATO13="formato";
    public  static final String V_PESO13="peso";


    public static final String CREAR_TABLA_FORMATOPACKING="CREATE TABLE " +
            ""+TABLA_FORMATOPACKING+" ("+V_COD13+" TEXT,"+V_CLIENTE13+" TEXT,"+V_FORMATO13+" TEXT,"+V_PESO13+" TEXT)";
}

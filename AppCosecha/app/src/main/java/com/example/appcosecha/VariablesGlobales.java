package com.example.appcosecha;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.widget.Toast;

import com.google.android.gms.common.moduleinstall.ModuleInstall;
import com.google.android.gms.common.moduleinstall.ModuleInstallClient;
import com.google.android.gms.common.moduleinstall.ModuleInstallRequest;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class VariablesGlobales {


    // Variable para mantener la única instancia de la clase
    private static VariablesGlobales instance;

    // Constructor privado para evitar la instanciación directa
    private VariablesGlobales() {
        // Inicializa las variables necesarias aquí
    }

    // Método para obtener la única instancia de la clase
    public static synchronized VariablesGlobales getInstance() {
        if (instance == null) {
            instance = new VariablesGlobales();
        }
        return instance;
    }
    private Integer _numdias_consultar = 0; // Añadido para el número de días a consultar
    private static String _msm = "";
    private static String _datos = "";
    private static String _dni = "";
    private static String _modulo = "";
    private static String _imei = "";
    private static String _api = "";
    private static String _clave = "";
    private static String _titulo_scanner = "";
    private static String _version_app = "V 11.1";
    private static long _tiempo_validacion_jarras = 1200000;
    private static Integer _time_respuesta = 300000;
    private static String _api_publica = "http://38.242.143.97:80/";
    private static String _api_local = "http://38.242.143.97:80/";
    private static boolean _mostrar_msm = false;
    private static Double _equivalencia = 7.0;
    private static String _bd = "bdcosecha_arandano";  // Base de datos por defecto

    private static int _sincronizar = 1;  // Nueva variable para sincronización
    private static int _sincronizar_maestros = 0; // Otra variable similar

    // --- GETTERS AND SETTERS ---

    // Getter para _numdias_consultar
    public Integer get_numdias_consultar() {
        return _numdias_consultar;
    }

    // Setter para _numdias_consultar
    public void set_numdias_consultar(Integer _numdias_consultar) {
        this._numdias_consultar = _numdias_consultar;
    }

    public int get_sincronizar() {
        return _sincronizar;
    }

    public void set_sincronizar(int sincronizar) {
        _sincronizar = sincronizar;
    }

    public int get_sincronizar_maestros() {
        return _sincronizar_maestros;
    }

    public void set_sincronizar_maestros(int sincronizar_maestros) {
        _sincronizar_maestros = sincronizar_maestros;
    }

    public String get_msm() { return _msm; }
    public void set_msm(String msm) { _msm = msm; }

    public String get_dni() { return _dni; }
    public void set_dni(String dni) { _dni = dni; }

    public String get_datos() { return _datos; }
    public void set_datos(String datos) { _datos = datos; }

    public String get_modulo() { return _modulo; }
    public void set_modulo(String modulo) { _modulo = modulo; }

    public String get_imei() { return _imei; }
    public void set_imei(String imei) { _imei = imei; }

    public String get_api() { return _api; }
    public void set_api(String api) { _api = api; }

    public String get_clave() { return _clave; }
    public void set_clave(String clave) { _clave = clave; }

    public String get_titulo_scanner() { return _titulo_scanner; }
    public void set_titulo_scanner(String titulo_scanner) { _titulo_scanner = titulo_scanner; }

    public String get_version_app() { return _version_app; }

    public long get_Tiempo_validacion_jarras() { return _tiempo_validacion_jarras; }

    public Integer get_time_respuesta() { return _time_respuesta; }
    public void set_time_respuesta(Integer time_respuesta) { _time_respuesta = time_respuesta; }

    public boolean get_mostrar_msm() { return _mostrar_msm; }
    public void set_mostrar_msm(boolean mostrar_msm) { _mostrar_msm = mostrar_msm; }

    public Double get_equivalencia() { return _equivalencia; }
    public void set_equivalencia(Double equivalencia) { _equivalencia = equivalencia; }

    public String get_Bd() { return _bd; }
    public void set_Bd(String bd) { _bd = bd; }

    // --- MÉTODOS PARA PERSISTENCIA ---

    // Guardar todas las variables en SharedPreferences
    public void guardarPreferencias(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("VariablesGlobales", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("numdias_consultar", _numdias_consultar);
        editor.putString("dni", _dni);
        editor.putString("datos", _datos);
        editor.putString("modulo", _modulo);
        editor.putString("imei", _imei);
        editor.putString("api", _api);
        editor.putString("clave", _clave);
        editor.putString("bd", _bd);  // Guardar la base de datos en preferencias
        editor.putLong("tiempo_validacion_jarras", _tiempo_validacion_jarras);
        editor.putInt("time_respuesta", _time_respuesta);
        editor.putInt("sincronizar", _sincronizar);  // Guardar sincronizar
        editor.putInt("sincronizar_maestros", _sincronizar_maestros);  // Guardar sincronización maestros
        editor.putString("version_app", _version_app);
        editor.putBoolean("mostrar_msm", _mostrar_msm);
        editor.putFloat("equivalencia", _equivalencia.floatValue());
        editor.apply();  // Guarda cambios de manera asíncrona
    }

    // Cargar todas las variables desde SharedPreferences
    public void cargarPreferencias(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("VariablesGlobales", Context.MODE_PRIVATE);
        _numdias_consultar = prefs.getInt("numdias_consultar", 0);
        _dni = prefs.getString("dni", "");
        _datos = prefs.getString("datos", "");
        _modulo = prefs.getString("modulo", "");
        _imei = prefs.getString("imei", "");
        _api = prefs.getString("api", _api_local); // Asume por defecto la API local
        _clave = prefs.getString("clave", "");
        _bd = prefs.getString("bd", "bdcosecha_arandano");  // Recuperar la base de datos
        _tiempo_validacion_jarras = prefs.getLong("tiempo_validacion_jarras", 1200000);
        _time_respuesta = prefs.getInt("time_respuesta", 300000);
        _sincronizar = prefs.getInt("sincronizar", 1);  // Cargar sincronizar
        _sincronizar_maestros = prefs.getInt("sincronizar_maestros", 0);  // Cargar sincronización maestros
        _version_app = prefs.getString("version_app", _version_app);
        _mostrar_msm = prefs.getBoolean("mostrar_msm", false);
        _equivalencia = (double) prefs.getFloat("equivalencia", 7.0f);
    }

    // --- MÉTODOS ÚTILES ---

    public static String obtenerFechaActual() {
        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
        return formato.format(Calendar.getInstance().getTime());
    }

    public static String obtenerFechaHoraActual() {
        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return formato.format(Calendar.getInstance().getTime());
    }

    // Método ValidarDni para verificar si el DNI tiene 8 dígitos y es numérico
    public static Boolean ValidarDni(String codigo) {
        return codigo.length() == 8 && codigo.matches("\\d+");
    }

    public void VerificarIp(Context context) {
        WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        WifiInfo wifiInfo = wifiManager.getConnectionInfo();
        String ipString = String.format("%d.%d.%d.%d",
                (wifiInfo.getIpAddress() & 0xff),
                (wifiInfo.getIpAddress() >> 8 & 0xff),
                (wifiInfo.getIpAddress() >> 16 & 0xff),
                (wifiInfo.getIpAddress() >> 24 & 0xff));

        if (ipString.contains("172.16")) {
            set_api(_api_local);
        } else {
            set_api(_api_publica);
        }
    }

    public void InstalarIA(Context context) {
        GmsBarcodeScanner scanner = GmsBarcodeScanning.getClient(context);
        ModuleInstallRequest moduleInstallRequest = ModuleInstallRequest.newBuilder()
                .addApi(scanner)
                .build();

        ModuleInstallClient moduleInstallClient = ModuleInstall.getClient(context);

        moduleInstallClient.installModules(moduleInstallRequest)
                .addOnSuccessListener(moduleInstallResult -> {
                    if (moduleInstallResult.areModulesAlreadyInstalled()) {
                        Toast.makeText(context, "Los módulos de la Camara Inteligente ya estaban instalados", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(context, "Módulos de la Camara Inteligente instalados correctamente", Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(context, "Error al instalar IA: " + e.toString(), Toast.LENGTH_LONG).show());
    }
}

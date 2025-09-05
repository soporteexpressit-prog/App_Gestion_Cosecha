package com.example.appcosecha;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.cardview.widget.CardView;

import com.android.volley.Request;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.appcosecha.Bd.ConexionSQLiteHelper;
import com.example.appcosecha.Bd.utilidades.Utilidades;
import com.example.appcosecha.Modelos.Grupos;
import com.example.appcosecha.Servicios.QueueUtils;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner;
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

import cn.pedant.SweetAlert.SweetAlertDialog;

public class ActivityMenu extends AppCompatActivity {
    // Definición de los elementos de UI
    private CardView btngrupos, btnavance, btnavance_escaneador, btnavancetransportista, btnnuevo_palet, btnresumenavance, btnreportesincronizacion, btncard_scanear, btnconfiguracion;
    private TextView lbldatos;
    private ProgressBar progressBar;
    private ConexionSQLiteHelper conn;
    private ProgressDialog dialogo;
    private MiTareaAsincronaDialog tarea;
    private VariablesGlobales vg = VariablesGlobales.getInstance();
    private Integer indice_activity = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        conn = new ConexionSQLiteHelper(getApplicationContext(), vg.get_Bd(), null, 1);
        vg.cargarPreferencias(this);  // Cargar las preferencias guardadas
        // Inicialización de los elementos de la interfaz de usuario
        initializeUI();

        // Cargar menú y configurar botones
        CargarMenu();
        setupButtonListeners();

        // Mostrar el mensaje de bienvenida
        lbldatos.setText("Bienvenido: " + vg.get_datos().toString());
    }

    /**
     * Inicializa los componentes de UI y otros elementos de la actividad.
     */
    private void initializeUI() {
        // Elementos de UI
        btngrupos = findViewById(R.id.card_grupos);
        btnavance = findViewById(R.id.card_regavance);
        btnavance_escaneador = findViewById(R.id.card_avance_escaneador);
        btnavancetransportista = findViewById(R.id.card_avance_transportista);
        btnresumenavance = findViewById(R.id.card_resumen_avance);
        btnnuevo_palet = findViewById(R.id.card_nuevo_palet);
        btnreportesincronizacion = findViewById(R.id.card_reporte_sincronizacion);
        btnconfiguracion = findViewById(R.id.card_configuracion);
        btncard_scanear = findViewById(R.id.card_scanear);
        lbldatos = findViewById(R.id.lbldatos);
        progressBar = findViewById(R.id.progresbar);
    }

    /**
     * Configura los listeners para los botones de la UI.
     */
    private void setupButtonListeners() {
        // Uso de métodos comunes para evitar duplicación
        btngrupos.setOnClickListener(v -> onCardClicked(1));
        btnavance.setOnClickListener(v -> onCardClicked(2));
        btnavance_escaneador.setOnClickListener(v -> onCardClicked(3));
        btnavancetransportista.setOnClickListener(v -> onCardClicked(4));
        btnresumenavance.setOnClickListener(v -> onCardClicked(5));
        btnreportesincronizacion.setOnClickListener(v -> onCardClicked(6));
        btnnuevo_palet.setOnClickListener(v -> onCardClicked(7));
        btnconfiguracion.setOnClickListener(v -> onCardClicked(8));
        btncard_scanear.setOnClickListener(v -> ScanearPacking());
    }

    /**
     * Lógica común cuando se hace clic en un CardView.
     *
     * @param activityIndex índice de la actividad a iniciar.
     */
    private void onCardClicked(int activityIndex) {
        indice_activity = activityIndex;
        Cargar_Asyncrono();
    }

    /**
     * Método para cargar el menú según el módulo.
     */
    private void CargarMenu() {
        SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
        String modulo = prefs.getString("v_modulo", "");

        // Ocultar todos los botones primero
        hideAllMenuItems();

        switch (modulo) {
            case "MODULO COSECHA":
                mostrarItemsModuloCosecha();
                break;
            case "MODULO ACOPIADOR":
                mostrarItemsModuloAcopiador();
                break;
            case "MODULO TRANSPORTISTA":
                mostrarItemsModuloTransportista();
                break;
            case "MODULO SUPERVISOR":
                mostrarItemsModuloSupervisor();
                break;
            case "MODULO PACKING":
                mostrarItemsModuloPacking();
                break;
        }
        ConsultarGrupos();

        if (vg.get_dni().equals("99999999")) {
            btnnuevo_palet.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Oculta todos los items del menú.
     */
    private void hideAllMenuItems() {
        btnconfiguracion.setVisibility(View.GONE);
        btngrupos.setVisibility(View.GONE);
        btnavance.setVisibility(View.GONE);
        btnavance_escaneador.setVisibility(View.GONE);
        btnavancetransportista.setVisibility(View.GONE);
        btnresumenavance.setVisibility(View.GONE);
        btnreportesincronizacion.setVisibility(View.GONE);
        btncard_scanear.setVisibility(View.GONE);
        btnnuevo_palet.setVisibility(View.GONE);
    }

    private void mostrarItemsModuloCosecha() {
        btnavance.setVisibility(View.VISIBLE);
        btngrupos.setVisibility(View.VISIBLE);
    }

    private void mostrarItemsModuloAcopiador() {
        btnavance.setVisibility(View.VISIBLE);
        btnavance_escaneador.setVisibility(View.VISIBLE);
    }

    private void mostrarItemsModuloTransportista() {
        btnavancetransportista.setVisibility(View.VISIBLE);
    }

    private void mostrarItemsModuloSupervisor() {
        btnresumenavance.setVisibility(View.VISIBLE);
        btnreportesincronizacion.setVisibility(View.VISIBLE);
    }

    private void mostrarItemsModuloPacking() {
        btncard_scanear.setVisibility(View.VISIBLE);
        if (vg.get_dni().equals("99999999")) {
            btnnuevo_palet.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Método para iniciar el escaneo de códigos con GMS Barcode Scanner.
     */
    private void ScanearPacking() {
        AtomicReference<String> barcodeResult = new AtomicReference<>("");
        GmsBarcodeScannerOptions.Builder optionsBuilder = new GmsBarcodeScannerOptions.Builder();

        GmsBarcodeScanner gmsBarcodeScanner = GmsBarcodeScanning.getClient(ActivityMenu.this, optionsBuilder.build());
        gmsBarcodeScanner.startScan().addOnSuccessListener(barcode -> {
            barcodeResult.set(barcode.getDisplayValue());
            if (barcodeResult.get() != null) {
                MarcacionPacking(barcodeResult.get());
            }
        }).addOnFailureListener(e -> {
            vg.set_titulo_scanner("Escanear");
            Intent i = new Intent(this, ActivityEscanear.class);
            startActivityForResult(i, 1);
        }).addOnCanceledListener(() -> barcodeResult.set(""));
    }

    /**
     * Método para marcar el packing con el código escaneado.
     */
    public void MarcacionPacking(String codigo_guia) {
        if (!isInternetAvailable()) {
            Mensaje("Sin Conexión a Internet", 1);
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        setProgressValue(0);

        QueueUtils.QueueObject o = QueueUtils.getInstance(this);
        JSONObject params = new JSONObject();

        try {
            params.put("imei", vg.get_imei());
            params.put("codagente", vg.get_dni());
            params.put("codigo", codigo_guia);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        String url = vg.get_api() + "AppCultivo/MarcacionPacking";
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, params, response -> {
            try {
                JSONArray list = response.getJSONArray("Result");
                JSONObject objcabecera = list.getJSONObject(0);

                if ("OK".equals(objcabecera.getString("msj"))) {
                    Mensaje("SE REGISTRO CORRECTAMENTE", 0);
                } else {
                    Mensaje(objcabecera.getString("msj"), 2);
                }
                progressBar.setProgress(100);
                progressBar.setVisibility(View.GONE);
            } catch (JSONException e) {
                Mensaje(e.toString(), 1);
                progressBar.setVisibility(View.GONE);
            }
        }, e -> {
            Mensaje("Advertencia: " + e.toString(), 2);
            progressBar.setVisibility(View.GONE);
        });

        jsonObjectRequest.setRetryPolicy(new RetryPolicy() {
            @Override
            public int getCurrentTimeout() {
                return vg.get_time_respuesta();
            }

            @Override
            public int getCurrentRetryCount() {
                return vg.get_time_respuesta();
            }

            @Override
            public void retry(VolleyError error) throws VolleyError {
                Mensaje("Advertencia: " + error.toString(), 2);
                progressBar.setVisibility(View.GONE);
            }
        });

        o.addToRequestQueue(jsonObjectRequest);
    }
    private void setProgressValue(final int progress) {
        progressBar.setProgress(progress);
        new Handler().postDelayed(() -> {
            if (progress < 100) {
                setProgressValue(progress + 10);  // Incrementa el progreso
            }
        }, 1000);  // Actualiza cada segundo
    }

    /**
     * Comprueba si hay conexión a Internet.
     */
    private boolean isInternetAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    /**
     * Método para cargar una tarea asíncrona con un diálogo.
     */
    void Cargar_Asyncrono() {
        dialogo = new ProgressDialog(ActivityMenu.this);
        dialogo.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        dialogo.setIndeterminate(true);
        dialogo.setMessage("Espere por favor...");
        dialogo.setCancelable(true);
        tarea = new MiTareaAsincronaDialog();
        tarea.execute();
    }

    /**
     * Método para consultar los grupos en la base de datos.
     */
    @SuppressLint("Range")
    public void ConsultarGrupos() {
        SQLiteDatabase db = conn.getReadableDatabase();
        Cursor cursor = null;

        try {
            Grupos.listado.clear();
            String[] projection = {Utilidades.V_CODIGO_3, Utilidades.V_CODCAPORAL_3, Utilidades.V_FECHAHORA_3, Utilidades.V_CODLOTE_3, Utilidades.V_CODVARIEDAD_3, Utilidades.V_ESTADO_3, Utilidades.V_NUMPERSONAS_3};
            String selection = "SUBSTR(" + Utilidades.V_FECHAHORA_3 + ", 1, 10) = ? AND " + Utilidades.V_CODJABERO_3 + " = ?";
            String[] selectionArgs = {vg.obtenerFechaActual(), vg.get_dni()};
            cursor = db.query(Utilidades.TABLA_GRUPOS, projection, selection, selectionArgs, null, null, null);

            if (cursor.getCount() == 0) {
                btnavance.setVisibility(View.GONE);
            } else {
                btnavance.setVisibility(View.VISIBLE);
            }
        } catch (SQLException e) {
            Mensaje("Error: " + e.toString(), 2);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
    }

    /**
     * Clase para ejecutar una tarea asíncrona con diálogo.
     */
    private class MiTareaAsincronaDialog extends AsyncTask<Void, Integer, Boolean> {

        @Override
        protected Boolean doInBackground(Void... params) {
            if (indice_activity != 0) {
                runActivityForIndice(indice_activity);
            }
            publishProgress(100);
            return true;
        }

        @Override
        protected void onPreExecute() {
            dialogo.setProgress(0);
            dialogo.show();
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            dialogo.setProgress(values[0]);
        }

        @Override
        protected void onPostExecute(Boolean result) {
            if (result) {
                dialogo.dismiss();
            }
        }

        private void runActivityForIndice(int indice) {
            Intent frm = null;
            switch (indice) {
                case 1:
                    frm = new Intent(ActivityMenu.this, ActivityGrupos.class);
                    break;
                case 2:
                    frm = new Intent(ActivityMenu.this, ActivityAvance.class);
                    break;
                case 3:
                    frm = new Intent(ActivityMenu.this, ActivityAvanceJabero.class);
                    break;
                case 4:
                    frm = new Intent(ActivityMenu.this, ActivityTransportista.class);
                    break;
                case 5:
                    frm = new Intent(ActivityMenu.this, ControlRendimientoActivity.class);
                    break;
                case 6:
                    frm = new Intent(ActivityMenu.this, ReporteSincronizacionActivity.class);
                    break;
                case 7:
                    frm = new Intent(ActivityMenu.this, ActivityPalets.class);
                    break;
                case 8:
                    // Lógica para el caso 8
                    break;
            }
            if (frm != null) {
                frm.addFlags(Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
                startActivity(frm);
            }
        }
    }

    /**
     * Método para mostrar mensajes al usuario.
     */
    private void Mensaje(String message, int type) {
        message = message.toUpperCase();
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            Toast toast = Toast.makeText(this, message, Toast.LENGTH_SHORT);
            View view = toast.getView();
            TextView text = Objects.requireNonNull(view).findViewById(android.R.id.message);
            text.setTextSize(24);
            text.setTextColor(Color.WHITE);
            view.setBackgroundColor(Color.RED);
            toast.setGravity(Gravity.CENTER, 0, 0);
            toast.show();
        } else {
            showAlertDialog(message, type);
        }
    }

    private void showAlertDialog(String message, int type) {
        String title;
        int alertType;
        switch (type) {
            case 0:
                title = "AVISO";
                alertType = SweetAlertDialog.SUCCESS_TYPE;
                break;
            case 1:
                title = "ADVERTENCIA";
                alertType = SweetAlertDialog.WARNING_TYPE;
                break;
            case 2:
            default:
                title = "ERROR";
                alertType = SweetAlertDialog.ERROR_TYPE;
                message = "Notifique al Área de Sistemas este error: " + message;
                break;
        }
        SweetAlertDialog sweetAlert = new SweetAlertDialog(this, alertType)
                .setTitleText(title)
                .setContentText(message)
                .setContentTextSize(20);
        sweetAlert.show();
    }

    @Override
    protected void onStart() {
        super.onStart();
        vg.cargarPreferencias(this);
        CargarMenu();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Ejecutar funciones al retomar la actividad desde un estado pausado.
        vg.cargarPreferencias(this);
        CargarMenu();
    }

    @Override
    protected void onPause() {
        super.onPause();
        vg.guardarPreferencias(this);  // Guardar preferencias antes de pausar la actividad
    }
}

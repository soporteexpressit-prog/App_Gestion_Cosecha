package com.example.appcosecha;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;

import com.android.volley.Request;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.appcosecha.Bd.ConexionSQLiteHelper;
import com.example.appcosecha.Bd.utilidades.Utilidades;
import com.example.appcosecha.Servicios.QueueUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import cn.pedant.SweetAlert.SweetAlertDialog;

public class ActivityLogin extends AppCompatActivity {
   VariablesGlobales vg = VariablesGlobales.getInstance();
    private static final int MY_CAMERA_REQUEST_CODE = 100;
    private ExecutorService executorService;
    private EditText txtusuario, txtclave;
    private TextView lblversion;
    //private Switch sw_guardar;
    private ProgressDialog dialogo;
    private ProgressBar progressBar;

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        vg.cargarPreferencias(this);  // Cargar preferencias al iniciar la actividad

        // Inicializa la barra de progreso y otros elementos
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        Button btningresar = findViewById(R.id.btningresar);
        Button btnsincronizar = findViewById(R.id.btnsincronizar);
        txtusuario = findViewById(R.id.txtdni);
        txtclave = findViewById(R.id.txtclave);
        lblversion = findViewById(R.id.lblversion);
        //sw_guardar = findViewById(R.id.sw_guardar_clave);
        progressBar = findViewById(R.id.progresbar);

        ConexionSQLiteHelper conn = new ConexionSQLiteHelper(this, vg.get_Bd(), null, 1);

        // Manejo del permiso de cámara
        if (checkSelfPermission(android.Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.CAMERA}, MY_CAMERA_REQUEST_CODE);
        }

        // Manejar el evento de clic en el botón "Ingresar"
        btningresar.setOnClickListener(v -> handleLogin());

        // Manejar la sincronización de datos
        btnsincronizar.setOnClickListener(v -> {
            ConsultarDataMaestra();
        });

        lblversion.setText(vg.get_version_app());
        vg.InstalarIA(this);
    }
    private void Operacion_Variables(Integer tipo, String usuario, String clave, String datos, String dni, String sede, String impr_sticker_motupe, String impr_sticker_olmos, Integer numdiascons, String token, String modulo, String sincronizar) {
        try {
            SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();

            if (tipo == 0) { // GUARDAR VARIABLES EN EL DISPOSITIVO
                editor.putString("v_usuario", usuario);
                editor.putString("v_clave", clave);
                editor.putString("v_datos", datos);
                editor.putString("v_dni", dni);
                editor.putString("v_sede", sede);
                editor.putString("v_impresoramotupe", impr_sticker_motupe);
                editor.putString("v_impresoraolmos", impr_sticker_olmos);
                editor.putString("v_numdiasconsultar", String.valueOf(numdiascons));
                editor.putString("v_modulo", modulo);
                editor.putString("v_sincronizar", sincronizar);
                editor.apply();
            } else { // CARGAR VARIABLES DESDE EL DISPOSITIVO
                vg.set_datos(prefs.getString("v_datos", ""));
                vg.set_dni(prefs.getString("v_dni", ""));
                vg.set_clave(prefs.getString("v_clave", ""));
                vg.set_numdias_consultar(Integer.parseInt(prefs.getString("v_numdiasconsultar", "0")));
            }
        } catch (Exception e) {
            Mensaje("No se logró almacenar en la memoria" + e.getMessage(), 2);
        }
    }


    // Método para verificar si el usuario existe en la base de datos
    private Boolean VerificarUsuario(String dni, String clave) {
        ConexionSQLiteHelper conn = new ConexionSQLiteHelper(this, vg.get_Bd(), null, 1);
        SQLiteDatabase db = conn.getReadableDatabase();

        // Selecciona los campos que necesitas comprobar
        String[] projection = { Utilidades.V_DATOS, Utilidades.V_MODULO };
        String selection = Utilidades.V_USUARIO + " = ? AND " + Utilidades.V_CLAVE + " = ?";
        String[] selectionArgs = { dni, clave };

        // Consulta la base de datos para ver si el usuario y la clave coinciden
        Cursor cursor = db.query(Utilidades.TABLA_USUARIOS, projection, selection, selectionArgs, null, null, null);
        int i = 0;

        while (cursor.moveToNext()) {
            i = 1;
            vg.set_dni(dni);
            vg.set_datos(cursor.getString(cursor.getColumnIndexOrThrow(Utilidades.V_DATOS)));
            vg.set_modulo(cursor.getString(cursor.getColumnIndexOrThrow(Utilidades.V_MODULO)));

            // Guarda las variables necesarias en el contexto global de la app
            Operacion_Variables(0, dni, clave, vg.get_datos(), vg.get_dni(), "", "", "", 0, "", vg.get_modulo(), vg.get_sincronizar()+"");
        }

        cursor.close();
        db.close();

        // Si encontró un registro, devuelve verdadero, de lo contrario, falso
        return i == 1;
    }

    // Método para manejar el login
    private void handleLogin() {
        String usuario = txtusuario.getText().toString();
        String clave = txtclave.getText().toString();

        if (usuario.isEmpty()) {
            Mensaje("Por favor, ingrese su DNI", 1);
            return;
        }
        if (clave.isEmpty()) {
            Mensaje("Por favor, ingrese su clave", 1);
            return;
        }

        String imei = ImeiHelper.getIMEI(getApplicationContext());
        if (imei == null) {
            Mensaje("No se pudo obtener el IMEI", 1);
            return;
        } else {
            vg.set_imei(imei);
        }

        if (VerificarUsuario(usuario, clave)) {
            vg.VerificarIp(getApplicationContext());
            // Ejecuta la tarea de login en segundo plano usando ExecutorService
            executeInBackground(() -> {
                runOnUiThread(() -> {
                    //Mensaje("Login exitoso", 0); // Muestra el mensaje en el hilo principal
                    Intent intent = new Intent(ActivityLogin.this, ActivityMenu.class);
                    startActivity(intent);
                });
            });
        } else {
            Mensaje("Acceso denegado. Verifica tus credenciales o registra tu usuario", 1);
        }
    }

    // Método para consultar los datos maestros y sincronizarlos
    public void ConsultarDataMaestra() {
        vg.VerificarIp(getApplicationContext());
        progressBar.setVisibility(View.VISIBLE);
        setProgressValue(0); // Reinicia el progreso

        // Ejecuta la sincronización en segundo plano usando ExecutorService
        executeInBackground(() -> {
            QueueUtils.QueueObject o = QueueUtils.getInstance(this);
            JSONObject params = new JSONObject();
            Calendar ahora = Calendar.getInstance();
            SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");

            try {
                params.put("dni", vg.get_dni());
                params.put("fecha", formato.format(ahora.getTime()));
            } catch (JSONException e) {
                e.printStackTrace();
            }

            String url = vg.get_api() + "AppCultivo/ListarMaestroMasivoCosecha";
            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, params,
                    response -> {
                        // Procesa la respuesta en el hilo principal
                        handleDataResponse(response);

                        // Asegúrate de detener el progreso y mostrar el mensaje en el hilo principal
                        runOnUiThread(() -> {
                            setProgressValue(100); // Completa el progreso
                            progressBar.setVisibility(View.GONE); // Oculta la barra de progreso
                            Mensaje("Sincronización completada", 0); // Muestra mensaje de éxito
                        });
                    },
                    error -> {
                        // Manejo del error
                        runOnUiThread(() -> {
                            Mensaje("Error: Sin Conexión a Internet", 1);
                            setProgressValue(100); // Completa el progreso
                            progressBar.setVisibility(View.GONE); // Oculta la barra de progreso
                        });
                    });

            o.addToRequestQueue(jsonObjectRequest);
        });
    }


    // Método para manejar la respuesta de los datos
    @SuppressLint("Range")
    private void handleDataResponse(JSONObject response) {
        // Aquí se procesa la respuesta JSON del servidor
        // Por ejemplo, guardar los datos en SQLite

        ConexionSQLiteHelper conn = new ConexionSQLiteHelper(this, vg.get_Bd(), null, 1);
        SQLiteDatabase db = conn.getWritableDatabase();

        try {
            db.beginTransaction();

            String tabla = "tbdetavance";
            String columna = "migracion";

            // Verificar si la columna ya existe
            Cursor cursor = db.rawQuery(
                    "PRAGMA table_info(" + tabla + ")",
                    null
            );
            boolean columnaExiste = false;
            while (cursor.moveToNext()) {
                String nombreColumna = cursor.getString(cursor.getColumnIndex("name"));
                if (columna.equalsIgnoreCase(nombreColumna)) {
                    columnaExiste = true;
                    break;
                }
            }
            cursor.close();

            // Si no existe, añadir la columna y asignar valores predeterminados
            if (!columnaExiste) {
                db.execSQL("ALTER TABLE " + tabla + " ADD COLUMN " + columna + " INTEGER DEFAULT 0");
                // Omitimos el UPDATE porque el valor DEFAULT 0 ya aplica automáticamente
            }

            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.DATE, -1);
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            String fechaAyer = dateFormat.format(calendar.getTime());


            db.execSQL("DELETE FROM " + Utilidades.TABLA_PERSONAS_NISIRA);
            db.execSQL("DELETE FROM " + Utilidades.TABLA_PROGRAMACION);
            db.execSQL("DELETE FROM " + Utilidades.TABLA_VARIEDAD);
            db.execSQL("DELETE FROM " + Utilidades.TABLA_USUARIOS);
            db.execSQL("DELETE FROM " + Utilidades.TABLA_BLOQUEOS);
            db.execSQL("DELETE FROM " + Utilidades.TABLA_PLACAS);
            db.execSQL("DELETE FROM " + Utilidades.TABLA_FORMATOPACKING);

            db.execSQL("DELETE FROM tbgrupo WHERE DATE(fechahora) = DATE(?)", new Object[]{fechaAyer});

            db.execSQL("DELETE FROM tbdetgrupo WHERE DATE(fechahora) = DATE(?)", new Object[]{fechaAyer});

            // Eliminar registros de tbdetavance con la fecha de ayer
            db.execSQL("DELETE FROM tbdetavance WHERE DATE(fechahora) = DATE(?)", new Object[]{fechaAyer});

            // Eliminar registros de tbavance con la fecha de ayer
            db.execSQL("DELETE FROM tbavance WHERE DATE(fechahora) = DATE(?)", new Object[]{fechaAyer});


            JSONArray objPersonal = response.getJSONObject("Result").getJSONArray("objPersonal");
            String sql1 = "INSERT INTO " + Utilidades.TABLA_PERSONAS_NISIRA + "(" + Utilidades.V_ID + "," + Utilidades.V_NOMBRE + ") VALUES (?,?)";
            SQLiteStatement statement1 = db.compileStatement(sql1);
            for (int i = 0; i < objPersonal.length(); i++) {
                JSONObject obj = objPersonal.getJSONObject(i);
                statement1.bindString(1, obj.getString("dni"));
                statement1.bindString(2, obj.getString("datos"));
                statement1.executeInsert();
            }

            JSONArray objVariedades = response.getJSONObject("Result").getJSONArray("objVariedad");
            String sql3 = "INSERT INTO " + Utilidades.TABLA_VARIEDAD + "(" + Utilidades.V_CODLOTE2 + "," + Utilidades.V_VARIEDAD + ") VALUES (?,?)";
            SQLiteStatement statement3 = db.compileStatement(sql3);
            for (int x = 0; x < objVariedades.length(); x++) {
                JSONObject obj = objVariedades.getJSONObject(x);
                statement3.bindString(1, obj.getString("codlote"));
                statement3.bindString(2, obj.getString("variedad"));
                statement3.executeInsert();
            }

            JSONArray objProgramacionPersonalLotes = response.getJSONObject("Result").getJSONArray("objProgramacionPersonalLotes");
            String sql2 = "INSERT INTO " + Utilidades.TABLA_PROGRAMACION + "(" + Utilidades.V_CODLOTE2 + "," + Utilidades.V_DNI2 + "," + Utilidades.V_FECHA2 + ") VALUES (?,?,?)";
            SQLiteStatement statement2 = db.compileStatement(sql2);
            for (int x = 0; x < objProgramacionPersonalLotes.length(); x++) {
                JSONObject obj = objProgramacionPersonalLotes.getJSONObject(x);
                statement2.bindString(1, obj.getString("codlote"));
                statement2.bindString(2, obj.getString("dni"));
                statement2.bindString(3, obj.getString("fecha"));
                statement2.executeInsert();
            }

            JSONArray objUsuariosCosecha = response.getJSONObject("Result").getJSONArray("objUsuariosCosecha");
            String sql4 = "INSERT INTO " + Utilidades.TABLA_USUARIOS + "(" + Utilidades.V_USUARIO + "," + Utilidades.V_CLAVE + "," + Utilidades.V_DATOS + "," + Utilidades.V_MODULO + ") VALUES (?,?,?,?)";
            SQLiteStatement statement4 = db.compileStatement(sql4);

            for (int i = 0; i < objUsuariosCosecha.length(); i++) {
                JSONObject obj = objUsuariosCosecha.getJSONObject(i);
                statement4.bindString(1, obj.getString("dni"));
                statement4.bindString(2, obj.getString("clave"));
                statement4.bindString(3, obj.getString("datos"));
                statement4.bindString(4, obj.getString("modulo"));
                statement4.executeInsert();
            }

            JSONArray objCosechadorBloqueo = response.getJSONObject("Result").getJSONArray("objCosechadorBloqueo");
            String sql5 = "INSERT INTO " + Utilidades.TABLA_BLOQUEOS + "(" + Utilidades.V_DNI11 + "," + Utilidades.V_ESTADO11+ ") VALUES (?,?)";
            SQLiteStatement statement5 = db.compileStatement(sql5);

            for (int i = 0; i < objCosechadorBloqueo.length(); i++) {
                JSONObject obj = objCosechadorBloqueo.getJSONObject(i);
                statement5.bindString(1, obj.getString("dni"));
                statement5.bindString(2, obj.getString("estado"));
                statement5.executeInsert();
            }

            JSONArray objPlacas = response.getJSONObject("Result").getJSONArray("objPlacas");
            String sql6 = "INSERT INTO " + Utilidades.TABLA_PLACAS + "(" + Utilidades.V_PLACA12 + ") VALUES (?)";
            SQLiteStatement statement6 = db.compileStatement(sql6);

            for (int i = 0; i < objPlacas.length(); i++) {
                JSONObject obj = objPlacas.getJSONObject(i);
                statement6.bindString(1, obj.getString("placa"));
                statement6.executeInsert();
            }

            JSONArray objFormatosPacking = response.getJSONObject("Result").getJSONArray("objFormatosPacking");
            String sql7 = "INSERT INTO " + Utilidades.TABLA_FORMATOPACKING + "(" + Utilidades.V_COD13 + ","+Utilidades.V_CLIENTE13 +","+Utilidades.V_FORMATO13+","+Utilidades.V_PESO13+") VALUES (?,?,?,?)";
            SQLiteStatement statement7 = db.compileStatement(sql7);

            for (int i = 0; i < objFormatosPacking.length(); i++) {
                JSONObject obj = objFormatosPacking.getJSONObject(i);
                statement7.bindString(1, obj.getString("cod"));
                statement7.bindString(2, obj.getString("cliente"));
                statement7.bindString(3, obj.getString("formato"));
                statement7.bindString(4, obj.getString("pesonetocaja"));
                statement7.executeInsert();
            }


            db.setTransactionSuccessful();
            //Mensaje("Sincronización Completada : " + objPersonal.length() + " Registros", 0);
        } catch (JSONException e) {
            e.printStackTrace();
            //Mensaje("Error al Sincronizar", 1);
            Mensaje("Sin Conexión a Internet", 1);
        } finally {
            db.endTransaction();
            db.close();
        }

    }

    // Método para ejecutar tareas en segundo plano usando ExecutorService
    private void executeInBackground(Runnable task) {
        if (executorService == null || executorService.isShutdown()) {
            executorService = Executors.newSingleThreadExecutor(); // Crea el executor
        }
        executorService.submit(task); // Ejecuta la tarea
    }

    // Método para actualizar la barra de progreso con animación
    private void setProgressValue(final int targetProgress) {
        ValueAnimator animator = ValueAnimator.ofInt(progressBar.getProgress(), targetProgress);
        animator.setDuration(1000); // Duración de 1 segundo
        animator.addUpdateListener(animation -> {
            int progress = (int) animation.getAnimatedValue();
            progressBar.setProgress(progress);
        });
        animator.start();
    }

    // Método para mostrar mensajes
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
    protected void onPause() {
        super.onPause();
        vg.guardarPreferencias(this);  // Guardar preferencias antes de pausar la actividad
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown(); // Apaga el servicio de ejecución
        }
    }
}

package com.example.appcosecha;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.appcosecha.Adaptador.Avance.Consultar_Avance_A;
import com.example.appcosecha.Bd.ConexionSQLiteHelper;
import com.example.appcosecha.Bd.utilidades.Utilidades;
import com.example.appcosecha.Modelos.Avance;
import com.example.appcosecha.Servicios.QueueUtils;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import android.content.pm.ActivityInfo;

import cn.pedant.SweetAlert.SweetAlertDialog;

public class ActivityAvance extends AppCompatActivity {
    VariablesGlobales vg = VariablesGlobales.getInstance();
    private static final int CODIGO_INTENT = 2;
    RecyclerView recyclerview;
    private boolean allowManualInput;
    ActionBar actionBar;
    Consultar_Avance_A adapter;
    LinearLayout layout_progressbar;
    private ProgressBar progressBar;
    TextView lblregistro, lbljabas, txtfecha;
    ImageView imgfecha, imgbuscar;
    ConexionSQLiteHelper conn;
    int inicio = 0;

    private static final String CERO = "0";
    private static final String BARRA = "/";
    private static String selecfecha = "";
    public final Calendar c = Calendar.getInstance();
    final int mes = c.get(Calendar.MONTH);
    final int dia = c.get(Calendar.DAY_OF_MONTH);
    final int anio = c.get(Calendar.YEAR);
    DatePickerDialog recogerFecha;
    LinearLayout fabbtnnuevo, fabbtnqr,fabbtnverificarl;
    int progress = 0;
    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_avance);
        // Bloquear orientación en modo vertical
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        inicio = 0;
        conn = new ConexionSQLiteHelper(getApplicationContext(), vg.get_Bd(), null, 1);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        fabbtnnuevo = findViewById(R.id.fabbtnnuevo);
        fabbtnqr = findViewById(R.id.fabbtnqr);
        fabbtnverificarl = findViewById(R.id.fabbtnverificarl);
        FloatingActionButton fabbtnnuevo1 = findViewById(R.id.fabbtnnuevo1);
        FloatingActionButton fabbtnqr1 = findViewById(R.id.fabbtnqr1);
        FloatingActionButton fabbtnverificar = findViewById(R.id.fabbtnverificar);
        layout_progressbar = findViewById(R.id.layout_progressbar);
        progressBar = findViewById(R.id.progresbar);
        lblregistro = findViewById(R.id.lblregistro);
        lbljabas = findViewById(R.id.lbljabas);
        txtfecha = findViewById(R.id.lblfecha);
        imgfecha = findViewById(R.id.imgfecha);
        imgbuscar = findViewById(R.id.imglupa);

        LinearLayoutManager layout = new LinearLayoutManager(this);
        layout.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerview = findViewById(R.id.contenedor_consultas);
        recyclerview.setHasFixedSize(true);
        recyclerview.setLayoutManager(layout);
        adapter = new Consultar_Avance_A(Avance.listado);
        recyclerview.setAdapter(adapter);

        imgbuscar.setOnClickListener(view -> ConsultarAvance());

        if (vg.get_mostrar_msm()) {
            Mensaje(vg.get_msm(), 0);
        }

        actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle("Avance de Cosechadores");
            actionBar.setIcon(R.drawable.file);
            actionBar.setDisplayUseLogoEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
        }

        // Set current date
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Date d = new Date();
        selecfecha = sdf2.format(d);
        txtfecha.setText(sdf.format(d));

        txtfecha.setOnClickListener(view -> ObtenerFecha());
        imgfecha.setOnClickListener(view -> ObtenerFecha());


        // Click listeners reutilizando métodos
        fabbtnnuevo.setOnClickListener(view -> lanzarRegAvanceActivity());
        fabbtnnuevo1.setOnClickListener(view -> lanzarRegAvanceActivity());
        fabbtnqr.setOnClickListener(view -> compartirAvance());
        fabbtnqr1.setOnClickListener(view -> compartirAvance());
        fabbtnverificar.setOnClickListener(view -> ValidarAvance());
        fabbtnverificarl.setOnClickListener(view -> ValidarAvance());
    }

    private void ObtenerFecha() {
        recogerFecha = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    final int mesActual = month + 1;
                    String diaFormateado = (dayOfMonth < 10) ? CERO + dayOfMonth : String.valueOf(dayOfMonth);
                    String mesFormateado = (mesActual < 10) ? CERO + mesActual : String.valueOf(mesActual);
                    txtfecha.setText(diaFormateado + BARRA + mesFormateado + BARRA + year);
                    selecfecha = year + "-" + mesFormateado + "-" + diaFormateado;
                }, anio, mes, dia);
        recogerFecha.show();
    }

    private void setProgressValue(final int progress) {
        progressBar.setProgress(progress);
        new Handler().postDelayed(() -> {
            if (progress < 100) {
                setProgressValue(progress + 10);
            }
        }, 1000);  // Actualiza cada 1 segundo
    }

    void RecyclerCargado() {
        adapter.notifyDataSetChanged();
        progressBar.setProgress(100);
        layout_progressbar.setVisibility(View.INVISIBLE);
    }

    @SuppressLint("Range")
    public void ConsultarAvance() {
        SQLiteDatabase db = conn.getReadableDatabase();
        Cursor cursor = null;

        try {
            recyclerview.setVisibility(View.GONE);
            layout_progressbar.setVisibility(View.VISIBLE);
            setProgressValue(0);
            Avance.listado.clear();

            // Proyección con los campos necesarios y sumatorias
            String[] projection = {
                    "a." + Utilidades.V_CODGRUPO5,
                    "a." + Utilidades.V_CODLOTE5,
                    "a." + Utilidades.V_CODCAPORAL5,
                    "a." + Utilidades.V_CODCOSECHADOR5,
                    "a." + Utilidades.V_DATOS_COSECHADOR5,
                    "COUNT(d." + Utilidades.V_CODJARRA6 + ")AS total_jarras_exportacion",
                    "COUNT(d." + Utilidades.V_CODJARRA6 + ") AS total_jabas_exportacion"
            };

// Filtro de selección
            String selection = "DATE(a." + Utilidades.V_FECHAHORA5 + ") = ? AND a." + Utilidades.V_CODJABERO5 + " = ?";
            String[] selectionArgs = {selecfecha, vg.get_dni()};

// Cláusula GROUP BY
            String groupBy = "a." + Utilidades.V_CODGRUPO5 + ", " +
                    "a." + Utilidades.V_CODLOTE5 + ", " +
                    "a." + Utilidades.V_CODCAPORAL5 + ", " +
                    "a." + Utilidades.V_CODCOSECHADOR5 + ", " +
                    "a." + Utilidades.V_DATOS_COSECHADOR5;

// Consulta SQL con JOIN
            String query = "SELECT " +
                    String.join(", ", projection) + " " +
                    "FROM " + Utilidades.TABLA_AVANCE + " AS a " +
                    "LEFT JOIN " + Utilidades.TABLA_DETALLE_AVANCE + " AS d " +
                    "ON a." + Utilidades.V_CODIGO5 + " = d." + Utilidades.V_CODAVANCE6 + " " +
                    "WHERE " + selection + " " +
                    "GROUP BY " + groupBy;

// Ejecutar la consulta
            cursor = db.rawQuery(query, selectionArgs);


            int cantjarras_export = 0;

            if (cursor.getCount() == 0) {
                if (inicio != 0) {
                    Mensaje("NO EXISTEN REGISTROS", 1);
                }
                fabbtnqr.setVisibility(View.GONE);
                lblregistro.setText("N° Registros : 0");
                lbljabas.setText("0");
                recyclerview.setVisibility(View.GONE);
            } else {
                fabbtnqr.setVisibility(View.VISIBLE);
                Integer i = 0;
                while (cursor.moveToNext()) {
                    Avance obj = new Avance();
                    obj.set_codigo(0);
                    obj.set_codgrupo(cursor.getInt(cursor.getColumnIndex(Utilidades.V_CODGRUPO5)));
                    obj.set_codlote(cursor.getString(cursor.getColumnIndex(Utilidades.V_CODLOTE5)));
                    obj.set_codcaporal(cursor.getString(cursor.getColumnIndex(Utilidades.V_CODCAPORAL5)));
                    obj.set_dni(cursor.getString(cursor.getColumnIndex(Utilidades.V_CODCOSECHADOR5)));
                    obj.set_datos(cursor.getString(cursor.getColumnIndex(Utilidades.V_DATOS_COSECHADOR5)));
                    obj.set_fechahora("");
                    obj.set_estado("");
                    obj.set_cantexport(cursor.getInt(cursor.getColumnIndex("total_jarras_exportacion")));
                    obj.set_cantjabas_export(cursor.getDouble(cursor.getColumnIndex("total_jabas_exportacion")));
                    obj.set_migrado(0);
                    cantjarras_export += obj.get_cantexport();
                    obj.set_indice(i++);
                    Avance.listado.add(obj);
                }
                recyclerview.setVisibility(View.VISIBLE);
                lblregistro.setText("N° Registros : " + Avance.listado.size());
                lbljabas.setText(String.valueOf(cantjarras_export));
            }
            inicio = 1;
            RecyclerCargado();
        } catch (SQLException e) {
            Mensaje("Error: " + e.toString(), 2);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
    }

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
    }

    String ObtenerAvanceCompartirPendiente() {
        String jsonString = "";
        SQLiteDatabase db = conn.getReadableDatabase();

        JSONArray jsonArrayCabecera = new JSONArray();
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String fecha = dateFormat.format(calendar.getTime());
        try (Cursor cursor = db.query(Utilidades.TABLA_DETALLE_AVANCE, new String[]{
                        Utilidades.V_FECHAHORA6},
                "DATE(fechahora) = DATE(?) AND " + Utilidades.V_MIGRACION + " = ?",
                new String[]{fecha, "0"}, null, null, null)) {
            while (cursor.moveToNext()) {
                JSONObject jsonObjectDetalle = new JSONObject();
                jsonObjectDetalle.put(Utilidades.V_FECHAHORA6, cursor.getString(0));
                jsonArrayCabecera.put(jsonObjectDetalle);
            }
        } catch (SQLException | JSONException e) {
            Mensaje("Error: " + e.toString(), 2);
        }

        try {
            JSONObject jsonFinal = new JSONObject();
            jsonFinal.put("avance_jabero", jsonArrayCabecera);
            jsonString = jsonFinal.toString();
        } catch (JSONException e) {
            Mensaje("Error: " + e.toString(), 2);
        }
        return jsonString;
    }

    void ValidarAvanceCompartirPendiente() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String fecha = dateFormat.format(calendar.getTime());

        SQLiteDatabase db = conn.getReadableDatabase();
        try (Cursor cursor = db.query(Utilidades.TABLA_DETALLE_AVANCE, new String[]{
                        Utilidades.V_FECHAHORA6},
                "DATE(fechahora) = DATE(?) AND " + Utilidades.V_MIGRACION + " = ?",
                new String[]{fecha, "0"}, null, null, null)) {
            fabbtnqr.setVisibility(cursor.getCount() == 0 ? View.GONE : View.VISIBLE);
        } catch (SQLException e) {
            Mensaje("Error: " + e.toString(), 2);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 0 && resultCode == Activity.RESULT_OK) {
            String result = data.getStringExtra("codigo");
            if (result != null && !result.equals("cancelado")) {
                Mensaje(result, 0);
            }
            ConsultarAvance();
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
        // Ejecutar funciones al retomar la actividad desde un estado pausado.
        ConsultarAvance();
        ValidarAvanceCompartirPendiente();
    }
    @Override
    protected void onStart() {
        super.onStart();
        ConsultarAvance();
        ValidarAvanceCompartirPendiente();
    }

    private void lanzarRegAvanceActivity() {
        Intent i = new Intent(ActivityAvance.this, RegAvanceActivity.class);
        startActivityForResult(i, 0);
    }

    private void compartirAvance() {
        String data = ObtenerAvanceCompartirPendiente();
        if (data.length() == 20) {
            Mensaje("No existe Avance para Compartir", 1);
        } else {
            CompartirAvanceCosechadorActivity.titulo = "Compartir Avance";
            CompartirAvanceCosechadorActivity.indice = 1;
            Intent i = new Intent(ActivityAvance.this, CompartirAvanceCosechadorActivity.class);
            startActivityForResult(i, 0);
        }
    }


    @SuppressLint("Range")
    private String Obtenertodoelavance() {
        ConexionSQLiteHelper conn = new ConexionSQLiteHelper(this, vg.get_Bd(), null, 1);
        SQLiteDatabase db = null;
        StringBuilder concatenado = new StringBuilder();

        try {
            db = conn.getReadableDatabase();
            Calendar calendar = Calendar.getInstance();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            String fecha = dateFormat.format(calendar.getTime());


            // Proyección y selección para la consulta principal con JOIN
            String query = "SELECT codigo " +
                    "FROM tbdetavance  " +
                    "WHERE DATE(fechahora) = DATE(?)";

            String[] selectionArgs = {fecha};

            try (Cursor cursor = db.rawQuery(query, selectionArgs)) {
                while (cursor.moveToNext()) {
                    String coddetavance = cursor.getString(cursor.getColumnIndex("codigo"));

                    // Concatenar datos
                    concatenado.append(",").append(coddetavance);
                }
            }
        } catch (SQLException e) {
            Mensaje("Error: " + e.toString(), 2);
        } finally {
            if (db != null) {
                db.close();
            }
        }
        // Eliminar la coma inicial si hay concatenación
        return concatenado.length() > 0 ? concatenado.substring(1) : "";
    }

    private boolean isInternetAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    public  void ValidarAvance(){
        // Código para mostrar el diálogo de opción "Sí" o "No"
        SweetAlertDialog dialog = new SweetAlertDialog(ActivityAvance.this, SweetAlertDialog.WARNING_TYPE);
        dialog.setTitleText("Confirmación");
        dialog.setContentText("¿Estás seguro de Validar el Avance?");
        dialog.setCancelText("No");
        dialog.setConfirmText("Sí");
        dialog.setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
            @Override
            public void onClick(SweetAlertDialog sweetAlertDialog) {
                // Acciones a realizar si se selecciona "No"
                sweetAlertDialog.dismiss();
            }
        });
        dialog.setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
            @Override
            public void onClick(SweetAlertDialog sweetAlertDialog) {
                sweetAlertDialog.dismiss();
                VerificarAvance();
            }
        });
        dialog.show();
    }
    public void VerificarAvance() {
        vg.VerificarIp(getApplicationContext());

        // Verificar conexión a Internet
        if (!isInternetAvailable()) {
            Mensaje("Sin Conexión a Internet", 1);
            return;
        }

        // Obtener los datos para sincronizar
        String cadena_avance = Obtenertodoelavance()+",";
        if (cadena_avance == null || cadena_avance.trim().isEmpty()) {
            Mensaje("NO EXISTE INFORMACIÓN PARA VALIDAR", 1);
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        setProgressValue(progress);

        // Preparar solicitud JSON
        QueueUtils.QueueObject o = QueueUtils.getInstance(this);
        JSONObject params = new JSONObject();
        try {

            params.put("lista_avance", cadena_avance);
            params.put("codcaporal", vg.get_dni());
        } catch (JSONException e) {
            Mensaje("Error al construir los parámetros: " + e.toString(), 2);
            progressBar.setVisibility(View.GONE);
            return;
        }

        // URL del endpoint
        String url = vg.get_api() + "AppCultivo/ValidarAvance";

        // Crear la solicitud POST
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, params,
                response -> {
                    try {
                        // Validar que el objeto Result está presente
                        if (!response.has("Result")) {
                            Mensaje("Respuesta inesperada del servidor", 2);
                            return;
                        }

                        // Extraer el objeto Result
                        JSONObject result = response.getJSONObject("Result");

                        // Procesar objAvanceInsertBD
                        if (result.has("objAvanceNoInsertBD")) {
                            JSONArray list = result.getJSONArray("objAvanceNoInsertBD");

                            if (list.length() == 0) {
                                Mensaje("No hay pendientes de avance por compartir.", 0);
                            } else {
                                // Extraer los códigos de los registros sincronizados
                                List<String> codigos = new ArrayList<>();
                                for (int i = 0; i < list.length(); i++) {
                                    JSONObject rr = list.getJSONObject(i);
                                    String codigo = rr.getString("id").trim(); // Asegúrate de limpiar espacios
                                    if (!codigo.isEmpty()) {
                                        codigos.add(codigo);
                                    }
                                }

                                // Actualizar los registros en SQLite
                                ActualizarValidacion(codigos);
                                ValidarAvanceCompartirPendiente();
                                // Mensaje de éxito
                                Mensaje("EXISTEN "+codigos.size()+" REGISTROS PENDIENTES POR COMPARTIR", 1);
                                //vg.set_sincronizar(1);
                            }
                        } else {
                            Mensaje("No se encontraron datos para validar", 2);
                        }
                    } catch (JSONException e) {
                        Mensaje("Error al procesar la respuesta: " + e.toString(), 2);
                    } finally {
                        // Ocultar barra de progreso
                        progressBar.setProgress(100);
                        progressBar.setVisibility(View.GONE);
                    }
                },
                error -> {
                    // Manejo de errores de red
                    Mensaje("Error de red: " + error.toString(), 2);
                    progressBar.setProgress(100);
                    progressBar.setVisibility(View.GONE);
                });

        // Configurar el RetryPolicy
        jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                vg.get_time_respuesta(),
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        // Agregar la solicitud a la cola
        o.addToRequestQueue(jsonObjectRequest);
    }



    private void ActualizarValidacion(List<String> codigos) {
        if (codigos == null || codigos.isEmpty()) {
            Log.d("SQLite", "No hay códigos para actualizar.");
            return;
        }

        ConexionSQLiteHelper conn = new ConexionSQLiteHelper(this, vg.get_Bd(), null, 1);
        SQLiteDatabase db = conn.getWritableDatabase();

        try {
            db.beginTransaction();

            // Crear una condición WHERE usando IN
            StringBuilder whereClause = new StringBuilder("codigo IN (");
            for (int i = 0; i < codigos.size(); i++) {
                whereClause.append("?");
                if (i < codigos.size() - 1) {
                    whereClause.append(", ");
                }
            }
            whereClause.append(")");

            // Convertir la lista de códigos a un array de String
            String[] whereArgs = codigos.toArray(new String[0]);

            // Valores a actualizar
            ContentValues values = new ContentValues();
            values.put("migracion", 0);

            // Ejecutar la actualización masiva
            int filasActualizadas = db.update("tbdetavance", values, whereClause.toString(), whereArgs);

            if (filasActualizadas > 0) {
                Log.d("SQLite", "Registros actualizados correctamente. Filas afectadas: " + filasActualizadas);
            } else {
                Log.d("SQLite", "No se encontraron registros para actualizar.");
            }

            db.setTransactionSuccessful();
        } catch (SQLException e) {
            Log.e("SQLite", "Error al actualizar los avances", e);
        } finally {
            if (db.inTransaction()) db.endTransaction();
            db.close();
        }
    }

}

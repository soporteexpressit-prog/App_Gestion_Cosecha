package com.example.appcosecha;

import static android.R.layout.simple_spinner_dropdown_item;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.appcosecha.Bd.ConexionSQLiteHelper;
import com.example.appcosecha.Bd.utilidades.Utilidades;
import com.example.appcosecha.Modelos.Acopiadores;
import com.example.appcosecha.Modelos.Lotes;
import com.example.appcosecha.Modelos.LotesGuiasPendientes;
import com.example.appcosecha.Servicios.QueueUtils;
import com.example.appcosecha.Servicios.ServReproductor;
import com.example.appcosecha.Servicios.ServReproductorError;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner;
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

import cn.pedant.SweetAlert.SweetAlertDialog;

public class CompartirAvanceCosechadorActivity extends AppCompatActivity {
    private boolean allowManualInput;
    private static final int CODIGO_INTENT = 2;
    VariablesGlobales vg = VariablesGlobales.getInstance();
    public static String titulo = "";
    public static int indice = 0;
    Button btnguardar, btncancelar;

    ConexionSQLiteHelper conn;
    private ProgressBar progressBar;
    int progress = 0;
    String vimei = "";

    String selectacopiador;
    String selectdniacopiador;
    Spinner cbxacopiador;
    public static ArrayList<Acopiadores> objlistacopiadores;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compartir_avance_cosechador);
        vg.cargarPreferencias(this);  // Cargar las preferencias guardadas
        conn = new ConexionSQLiteHelper(getApplicationContext(), vg.get_Bd(), null, 1);
        progressBar = findViewById(R.id.progresbar);
        btnguardar = findViewById(R.id.btnguardar);
        btncancelar = findViewById(R.id.btncancelar);
        cbxacopiador = findViewById(R.id.cbxacopiador);
        ConsultarAcopiadores();
        Cargar_Acopiadores(cbxacopiador);
        this.setTitle(titulo);


        btnguardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Código para mostrar el diálogo de opción "Sí" o "No"
                SweetAlertDialog dialog = new SweetAlertDialog(CompartirAvanceCosechadorActivity.this, SweetAlertDialog.WARNING_TYPE);
                dialog.setTitleText("Confirmación");
                dialog.setContentText("¿Estás seguro de Compartir el Avance?");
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
                        //ActualizarAvance();
                        SincronizarAvancev2();
                    }
                });
                dialog.show();

            }
        });
        btncancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent();
                intent.putExtra("codigo", "cancelado");
                setResult(RESULT_OK, intent);
                finish();
            }
        });
        cbxacopiador.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                SeleccionarAcopiador(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

    }

    void SeleccionarAcopiador(int posicion) {
        selectdniacopiador = Acopiadores.listado.get(posicion).get_dni();
        selectacopiador = Acopiadores.listado.get(posicion).getdescripcion();
    }

    void Cargar_Acopiadores(Spinner combo) {
        try {
            ArrayAdapter<Acopiadores> arrayAdapter;
            arrayAdapter = new ArrayAdapter<Acopiadores>(this, simple_spinner_dropdown_item, Acopiadores.getListado());
            combo.setAdapter(arrayAdapter);
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void ConsultarAcopiadores() {
        SQLiteDatabase db = conn.getReadableDatabase();
        try {
            Acopiadores.listado.clear();
            String[] projection = {Utilidades.V_USUARIO, Utilidades.V_DATOS};
            String selection = Utilidades.V_MODULO + " = ?";
            String[] selectionArgs = {"MODULO ACOPIADOR"};
            Cursor cursor = db.query(Utilidades.TABLA_USUARIOS, projection, selection, selectionArgs, null, null, null);
            while (cursor.moveToNext()) {
                Acopiadores obj = new Acopiadores(
                        cursor.getString(cursor.getColumnIndexOrThrow(Utilidades.V_USUARIO)),
                        cursor.getString(cursor.getColumnIndexOrThrow(Utilidades.V_DATOS))
                );
                Acopiadores.listado.add(obj);
            }
            if (db.inTransaction()) {
                db.setTransactionSuccessful();
            }
            cursor.close();
        } catch (SQLException e) {
            e.printStackTrace();
            Mensaje("Error: " + e.toString(), 2);
        } finally {
            if (db.inTransaction()) {
                db.endTransaction();
            }
            db.close();
        }
    }

    @SuppressLint("Range")
    private String obtenerDatosConcatenadosAvancev2() {
        ConexionSQLiteHelper conn = new ConexionSQLiteHelper(this, vg.get_Bd(), null, 1);
        SQLiteDatabase db = null;
        StringBuilder concatenado = new StringBuilder();

        try {
            db = conn.getReadableDatabase();
            Calendar calendar = Calendar.getInstance();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            String fecha = dateFormat.format(calendar.getTime());


            // Proyección y selección para la consulta principal con JOIN
            String query = "SELECT d.codigo, a.codcosechador, a.codcaporal,a.codlote, a.variedad, a.cantjarras_export, a.estado, a.imei, d.codjarra, d.fechahora " +
                    "FROM tbavance a " +
                    "INNER JOIN tbdetavance d ON a.codigo = d.codavance " +
                    "WHERE DATE(a.fechahora) = DATE(?) AND d.migracion = ? ";

            String[] selectionArgs = {fecha, "0"};

            try (Cursor cursor = db.rawQuery(query, selectionArgs)) {
                while (cursor.moveToNext()) {
                    String codavance = cursor.getString(cursor.getColumnIndex(Utilidades.V_CODIGO5));
                    String codcosechador = cursor.getString(cursor.getColumnIndex(Utilidades.V_CODCOSECHADOR5));
                    String vcaporal = cursor.getString(cursor.getColumnIndex(Utilidades.V_CODCAPORAL5));
                    String codlote = cursor.getString(cursor.getColumnIndex(Utilidades.V_CODLOTE5));
                    String variedad = cursor.getString(cursor.getColumnIndex(Utilidades.V_VARIEDAD5));
                    int cantunidadesExport = cursor.getInt(cursor.getColumnIndex(Utilidades.V_CANTJARRAS_EXPORT5));

                    vimei = cursor.getString(cursor.getColumnIndex(Utilidades.V_IMEI)) + "-" + vg.get_version_app();

                    // Datos del detalle (jarra)
                    String codjarra = cursor.getString(cursor.getColumnIndex(Utilidades.V_CODJARRA6));
                    String fechajarra = cursor.getString(cursor.getColumnIndex(Utilidades.V_FECHAHORA6));

                    // Concatenar datos
                    concatenado.append(",").append(fechajarra).append(" + ").append(vcaporal).append(" + ")
                            .append(codcosechador).append(" + ").append(codlote).append(" + ").append(variedad)
                            .append(" + ").append(cantunidadesExport).append(" + ").append(codjarra)
                            .append(" + ").append(codavance);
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


    private void setProgressValue(final int progress) {
        progressBar.setProgress(progress);
        Thread thread = new Thread(() -> {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            setProgressValue(progress + 10);
        });
        thread.start();
    }

    private boolean isInternetAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    public void SincronizarAvancev2() {
        vg.VerificarIp(getApplicationContext());

        // Verificar conexión a Internet
        if (!isInternetAvailable()) {
            Mensaje("Sin Conexión a Internet", 1);
            return;
        }

        // Obtener los datos para sincronizar
        String cadena_avance = obtenerDatosConcatenadosAvancev2()+",";
        if (cadena_avance == null || cadena_avance.trim().isEmpty()) {
            Mensaje("NO EXISTE INFORMACIÓN PENDIENTE POR SINCRONIZAR", 1);
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        setProgressValue(progress);

        // Preparar solicitud JSON
        QueueUtils.QueueObject o = QueueUtils.getInstance(this);
        JSONObject params = new JSONObject();
        try {
            params.put("codjabero", selectdniacopiador != null ? selectdniacopiador : "");
            params.put("codcaporal", "");
            params.put("imei", vimei != null ? vimei : "");
            params.put("lista_avance", cadena_avance);
            params.put("lista_avance_jabero", selectdniacopiador);
        } catch (JSONException e) {
            Mensaje("Error al construir los parámetros: " + e.toString(), 2);
            progressBar.setVisibility(View.GONE);
            return;
        }

        // URL del endpoint
        String url = vg.get_api() + "AppCultivo/SincronizarAvancev3";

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
                        if (result.has("objAvanceInsertBD")) {
                            JSONArray list = result.getJSONArray("objAvanceInsertBD");

                            if (list.length() == 0) {
                                Mensaje("No se pudo Sincronizar la Información", 2);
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
                                ActualizarSincronizado(codigos);

                                // Mensaje de éxito
                                Mensaje("Sincronización exitosa", 1);
                                vg.set_sincronizar(1);
                                CerrarActivity();
                            }
                        } else {
                            Mensaje("No se encontraron datos para sincronizar", 2);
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

    private void ActualizarSincronizado(List<String> codigos) {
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
            values.put("migracion", 1);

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

    private void Mensaje(String message, int type) {
        message = message.toUpperCase();
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {

            Toast toast = Toast.makeText(this, message, Toast.LENGTH_SHORT);
            View view = toast.getView();
            TextView text = Objects.requireNonNull(view).findViewById(android.R.id.message);
            text.setTextSize(24); // Tamaño de texto más grande
            text.setTextColor(Color.WHITE); // Color de texto rojo
            view.setBackgroundColor(Color.RED); // Fondo rojo
            toast.setGravity(Gravity.CENTER, 0, 0); // Centrar en la pantalla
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
            SweetAlertDialog sweetAlert = new SweetAlertDialog(this, alertType).setTitleText(title).setContentText(message).setContentTextSize(20);
            sweetAlert.show();
            sweetAlert.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface dialog) {
                    if (!isFinishing()) {
                        dialog.dismiss();
                    }
                }
            });
        }
    }

    private void CerrarActivity() {
        Intent intent = new Intent();
        intent.putExtra("codigo", "cancelado");
        setResult(RESULT_OK, intent);
        finish();
    }

    @Override
    protected void onPause() {
        super.onPause();
        vg.guardarPreferencias(this);  // Guardar preferencias antes de pausar la actividad
    }
}
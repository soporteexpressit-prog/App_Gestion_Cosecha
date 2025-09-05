package com.example.appcosecha;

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
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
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
import com.example.appcosecha.Servicios.QueueUtils;
import com.example.appcosecha.Servicios.ServReproductor;
import com.example.appcosecha.Servicios.ServReproductorError;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner;
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

import cn.pedant.SweetAlert.SweetAlertDialog;

public class CompartirAvanceCosechadorActivity_v2 extends AppCompatActivity {
    private boolean allowManualInput;
    private static final int CODIGO_INTENT = 2;
    VariablesGlobales vg = VariablesGlobales.getInstance();
    public static String cadena = "";
    public static String titulo = "";
    public static int indice = 0;
    Button btnguardar, btncancelar;
    ConexionSQLiteHelper conn;
    private ProgressBar progressBar;
    public static Integer validar_producto_nacional = 0;
    int progress = 0;
    String vcaporal="",vjavero="",vimei="";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compartir_avance_cosechador_v2);
        conn = new ConexionSQLiteHelper(getApplicationContext(), vg.get_Bd(), null, 1);
        progressBar = findViewById(R.id.progresbar);
        btnguardar = findViewById(R.id.btnguardar);
        btncancelar = findViewById(R.id.btncancelar);

        this.setTitle(titulo);



        btnguardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                        ActualizarAvance();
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

    }

    @SuppressLint("Range")
    private String obtenerDatosConcatenadosAvancev2() {
        ConexionSQLiteHelper conn = new ConexionSQLiteHelper(this, vg.get_Bd(), null, 1);
        SQLiteDatabase db = null;
        StringBuilder concatenado = new StringBuilder();

        try {
            db = conn.getReadableDatabase();

            // Proyección y selección para la consulta principal
            String[] projection = {
                    Utilidades.V_CODIGO5, Utilidades.V_CODCOSECHADOR5, Utilidades.V_CODCAPORAL5,
                    Utilidades.V_CODLOTE5, Utilidades.V_VARIEDAD5, Utilidades.V_CANTJARRAS_EXPORT5,
                    Utilidades.V_ESTADO5, Utilidades.V_IMEI
            };

            String selection = "SUBSTR(" + Utilidades.V_FECHAHORA5 + ", 1, 10) = ? AND "
                    + Utilidades.V_MIGRACION + " = ? AND " + Utilidades.V_ESTADO5 + " = ?";
            String[] selectionArgs = {vg.obtenerFechaActual(), "0", "C"};

            try (Cursor cursor = db.query(Utilidades.TABLA_AVANCE, projection, selection, selectionArgs, null, null, null)) {
                while (cursor.moveToNext()) {
                    int codigo = cursor.getInt(cursor.getColumnIndex(Utilidades.V_CODIGO5));
                    String codcosechador = cursor.getString(cursor.getColumnIndex(Utilidades.V_CODCOSECHADOR5));
                    String vcaporal = cursor.getString(cursor.getColumnIndex(Utilidades.V_CODCAPORAL5));
                    String codlote = cursor.getString(cursor.getColumnIndex(Utilidades.V_CODLOTE5));
                    String variedad = cursor.getString(cursor.getColumnIndex(Utilidades.V_VARIEDAD5));
                    int cantunidadesExport = cursor.getInt(cursor.getColumnIndex(Utilidades.V_CANTJARRAS_EXPORT5));
                    String estado = cursor.getString(cursor.getColumnIndex(Utilidades.V_ESTADO5));
                     vimei = cursor.getString(cursor.getColumnIndex(Utilidades.V_IMEI)) + "-" + vg.get_version_app();

                    // Consultar detalle relacionado
                    String[] detalleProjection = {Utilidades.V_CODJARRA6, Utilidades.V_FECHAHORA6};
                    String detalleSelection = Utilidades.V_CODAVANCE6 + " = ?";
                    String[] detalleSelectionArgs = {String.valueOf(codigo)};

                    String codjarra = "", fechajarra = "";
                    try (Cursor detalleCursor = db.query(Utilidades.TABLA_DETALLE_AVANCE, detalleProjection, detalleSelection, detalleSelectionArgs, null, null, null)) {
                        if (detalleCursor.moveToFirst()) {
                            codjarra = detalleCursor.getString(detalleCursor.getColumnIndex(Utilidades.V_CODJARRA6));
                            fechajarra = detalleCursor.getString(detalleCursor.getColumnIndex(Utilidades.V_FECHAHORA6));
                        }
                    }

                    concatenado.append(",").append(fechajarra).append(" + ").append(vcaporal).append(" + ")
                            .append(codcosechador).append(" + ").append(codlote).append(" + ").append(variedad)
                            .append(" + ").append(cantunidadesExport).append(" + ").append(codjarra)
                            .append(" + ").append(estado);
                }
            }

        } catch (SQLException e) {
            Mensaje("Error: " + e.toString(), 2);
        } finally {
            if (db != null) {
                db.close();
            }
        }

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

        // Verificar la conexión a Internet
        if (!isInternetAvailable()) {
            Mensaje("Sin Conexión a Internet", 1);
            return;
        }

        String cadena_avance = obtenerDatosConcatenadosAvancev2()+",";
        String cadena_avance_jabero = "";
        if ((cadena_avance + cadena_avance_jabero).length() == 0) {
            Mensaje("NO EXISTE INFORMACIÓN PENDIENTE POR SINCRONIZAR", 1);
        } else {

            progressBar.setVisibility(View.VISIBLE);
            setProgressValue(progress);
            QueueUtils.QueueObject o;
            o = QueueUtils.getInstance(this);
            JSONObject params = new JSONObject();

            try {
                params.put("codjabero", vg.get_dni().toString());
                params.put("codcaporal", "");
                params.put("imei", vimei.toString());
                params.put("lista_avance", cadena_avance.toString());
                params.put("lista_avance_jabero", vg.get_dni().toString());
            } catch (JSONException e) {
                e.printStackTrace();
            }

            String url = vg.get_api() + "AppCultivo/SincronizarAvancev2";
            @SuppressLint("ResourceAsColor") JsonObjectRequest jsonObjectRequest = new JsonObjectRequest
                    (Request.Method.POST, url, params, response -> {
                        if (response.has("Result")) {

                            JSONArray list = null;
                            try {
                                list = response.getJSONArray("Result");

                                JSONObject objcabecera = new JSONObject(list.get(0).toString());

                                if (objcabecera.getString("msj").equals("OK")) {
                                    vg.set_sincronizar(1);
                                    ActualizarSincronizado();
                                } else {
                                    Mensaje("No se pudo Sincronizar la Información", 2);
                                    vg.set_sincronizar(0);
                                    progressBar.setProgress(100);
                                    progressBar.setVisibility(View.GONE);
                                    //CerrarActivity();
                                }
                            } catch (JSONException e) {
                                Mensaje(e.toString(), 1);
                                vg.set_sincronizar(0);
                                throw new RuntimeException(e);
                            }
                            progressBar.setProgress(100);
                            progressBar.setVisibility(View.GONE);

                        }
                    }, e -> {
                        Mensaje("Advertencia : " + e.toString(), 2);
                        vg.set_sincronizar(0);
                        progressBar.setProgress(100);
                        progressBar.setVisibility(View.GONE);
                        //CerrarActivity();
                    }) {
            /*
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<String, String>();
                headers.put("Authorization", "Bearer " +vg.get_token());
                return headers;
            }
             */
            };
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
                    Mensaje("Advertencia : " + error.toString(), 2);
                    //Mensaje("Sin Conexión a Internet", 1);
                    vg.set_sincronizar(0);
                    progressBar.setProgress(100);
                    progressBar.setVisibility(View.GONE);
                    //CerrarActivity();
                }
            });

            o.addToRequestQueue(jsonObjectRequest);
        }
    }


    private void ActualizarSincronizado() {
        ConexionSQLiteHelper conn = new ConexionSQLiteHelper(this, vg.get_Bd(), null, 1);
        SQLiteDatabase db = conn.getWritableDatabase();
        try {
            ContentValues V_TBAVANCE = new ContentValues();
            //V_TBAVANCE.put(Utilidades.V_ESTADO5, "C");
            V_TBAVANCE.put(Utilidades.V_MIGRACION, "1");
            db.update(Utilidades.TABLA_AVANCE, V_TBAVANCE, null, null);


            if (db.inTransaction()) {
                db.setTransactionSuccessful();
            }
            Mensaje("AVANCE CERRADO Y SINCRONIZADO CORRECTAMENTE", 0);
            vg.set_sincronizar(1);
            CerrarActivity();
        } catch (SQLException e) {
            // Si algo sale mal, se revierten todas las operaciones de la transacción
            e.printStackTrace();
            Mensaje("Error : " + e.toString(), 2);
        } finally {
            // Cierra la conexión a la base de datos
            if (db.inTransaction()) {
                db.endTransaction();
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
            text.setTextSize(24); // Tamaño de texto más grande
            text.setTextColor(Color.WHITE); // Color de texto rojo
            view.setBackgroundColor(Color.RED); // Fondo rojo
            toast.setGravity(Gravity.CENTER, 0, 0); // Centrar en la pantalla
            toast.show();
        }else{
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

    private void ActualizarAvance() {
        vg.VerificarIp(getApplicationContext());

        // Verificar la conexión a Internet
        if (!isInternetAvailable()) {
            Mensaje("Sin Conexión a Internet", 1);
            return;
        }

        ConexionSQLiteHelper conn = new ConexionSQLiteHelper(this, vg.get_Bd(), null, 1);
        SQLiteDatabase db = conn.getWritableDatabase();
        try {
            ContentValues V_TBAVANCE = new ContentValues();
            V_TBAVANCE.put(Utilidades.V_ESTADO5, "C");
            db.update(Utilidades.TABLA_AVANCE, V_TBAVANCE, null, null);

            if (db.inTransaction()) {
                db.setTransactionSuccessful();
            }
            //Mensaje("AVANCE CERRADO CORRECTAMENTE", 0);
            //SincronizarAvance();
            SincronizarAvancev2();
        } catch (SQLException e) {
            // Si algo sale mal, se revierten todas las operaciones de la transacción
            e.printStackTrace();
            Mensaje("Error : " + e.toString(), 2);
        } finally {
            // Cierra la conexión a la base de datos
            if (db.inTransaction()) {
                db.endTransaction();
            }
            db.close();
        }
    }


}
package com.example.appcosecha;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.appcosecha.Bd.ConexionSQLiteHelper;
import com.example.appcosecha.Bd.utilidades.Utilidades;
import com.example.appcosecha.Modelos.DetalleUnidadesAvance;
import com.example.appcosecha.R;
import com.example.appcosecha.Servicios.QueueUtils;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import cn.pedant.SweetAlert.SweetAlertDialog;

public class VisorQRActivity extends AppCompatActivity {
    VariablesGlobales vg = VariablesGlobales.getInstance();
    public static String cadena = "";
    public static String titulo = "";
    public static int indice = 0;
    ImageView ivCodigoQR;
    Button btnguardar;
    TextView lblpeso;
    RelativeLayout relapeso;
    ConexionSQLiteHelper conn;
    EditText txtpeso;
    private ProgressBar progressBar;
    public static Integer validar_producto_nacional=0;
    int progress = 0;
    String peso="";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_visor_qractivity);
        conn = new ConexionSQLiteHelper(getApplicationContext(), vg.get_Bd(), null, 1);
        progressBar=findViewById(R.id.progresbar);
        ivCodigoQR = findViewById(R.id.ivCodigoQR);
        btnguardar = findViewById(R.id.btnguardar);
        lblpeso=findViewById(R.id.lblpeso);
        relapeso=findViewById(R.id.relat_peso);
        txtpeso=findViewById(R.id.txtpeso);

        this.setTitle(titulo);
/*
        try {
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.encodeBitmap(cadena, BarcodeFormat.QR_CODE, 1250, 1250);

            ivCodigoQR.setImageBitmap(bitmap);
        } catch (Exception e) {
            e.printStackTrace();
            Mensaje("Error QR  : "+e.toString(),1);
        }
*/
        QRCodeWriter writer = new QRCodeWriter();
        try {
            BitMatrix bitMatrix = writer.encode(cadena, BarcodeFormat.QR_CODE, 512, 512);
            int width = bitMatrix.getWidth();
            int height = bitMatrix.getHeight();
            Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    bmp.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }
            ((ImageView) findViewById(R.id.ivCodigoQR)).setImageBitmap(bmp);

        } catch (WriterException e) {
            e.printStackTrace();
            Mensaje("Error QR  : "+e.toString(),1);
        }

        btnguardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                // Código para mostrar el diálogo de opción "Sí" o "No"
                SweetAlertDialog dialog = new SweetAlertDialog(VisorQRActivity.this, SweetAlertDialog.WARNING_TYPE);
                dialog.setTitleText("Confirmación");
                dialog.setContentText("¿Estás seguro de confirmar el QR?");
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
                        ActualizarAvance();
                    }
                });
                dialog.show();
            }
        });
        if (indice == 0) {
            //Comparte Grupo
            btnguardar.setVisibility(View.GONE);
            lblpeso.setVisibility(View.GONE);
            relapeso.setVisibility(View.GONE);
            txtpeso.setVisibility(View.GONE);
        } else if (indice == 1) {
            //Comparte Avance Jabero
            btnguardar.setVisibility(View.VISIBLE);
            lblpeso.setVisibility(View.GONE);
            relapeso.setVisibility(View.GONE);
            txtpeso.setVisibility(View.GONE);
        } else if (indice == 2) {
            //Comparte Avance Acopiador


            btnguardar.setVisibility(View.GONE);

            if(validar_producto_nacional!=0){
                lblpeso.setVisibility(View.VISIBLE);
                relapeso.setVisibility(View.VISIBLE);
                txtpeso.setVisibility(View.VISIBLE);
                ivCodigoQR.setVisibility(View.GONE);
            }else{
                ivCodigoQR.setVisibility(View.VISIBLE);
                lblpeso.setVisibility(View.GONE);
                relapeso.setVisibility(View.GONE);
                txtpeso.setVisibility(View.GONE);
            }
        }

        txtpeso.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                //System.out.println(s.toString() + " " + start + " " + count + " " + after);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                peso=(txtpeso.getText().toString());
                if(peso.length()==0){
                    ivCodigoQR.setVisibility(View.GONE);
                    btnguardar.setVisibility(View.GONE);
                }else{
                    if(Double.parseDouble(peso)!=0){
                        String datos=ObtenerAvanceCompartirPendienteAcopiador();
                        try {
                            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
                            Bitmap bitmap = barcodeEncoder.encodeBitmap(datos, BarcodeFormat.QR_CODE, 1250, 1250);

                            ivCodigoQR.setImageBitmap(bitmap);

                            ivCodigoQR.setVisibility(View.VISIBLE);
                            btnguardar.setVisibility(View.VISIBLE);
                        } catch (Exception e) {
                            e.printStackTrace();
                            Mensaje(e.toString(),1);
                            ivCodigoQR.setVisibility(View.GONE);
                        }
                    }else{
                        ivCodigoQR.setVisibility(View.GONE);
                        btnguardar.setVisibility(View.GONE);
                    }
                }
            }
        });

    }
    String ObtenerAvanceCompartirPendienteAcopiador() {
        String jsonString = "";
        SQLiteDatabase db = conn.getReadableDatabase();

        JSONArray jsonArrayCabecera = new JSONArray();
        try {
            String[] projection = {Utilidades.V_FECHAHORA7, Utilidades.V_CODIGOACOPIADOR7,Utilidades.V_IMEI,Utilidades.V_CANTJARRAS_EXPORT7,Utilidades.V_CANTJARRAS_NACIONAL7};
            String selection =   "SUBSTR(" + Utilidades.V_FECHAHORA7 + ", 1, 10) = ? AND " + Utilidades.V_ESTADO7 + " = ?";
            String[] selectionArgs = {vg.obtenerFechaActual(),"P"};
            Cursor cursor = db.query(Utilidades.TABLA_AVANCE_JABERO, projection, selection, selectionArgs, null, null, null);
            while (cursor.moveToNext()) {
                JSONObject jsonObjectDetalle = new JSONObject();
                jsonObjectDetalle.put(Utilidades.V_FECHAHORA7, cursor.getString(0));
                jsonObjectDetalle.put(Utilidades.V_CODIGOACOPIADOR7, cursor.getString(1));
                jsonObjectDetalle.put(Utilidades.V_IMEI, cursor.getString(2));
                jsonObjectDetalle.put(Utilidades.V_CANTJARRAS_EXPORT7, cursor.getString(3));
                jsonObjectDetalle.put(Utilidades.V_CANTJARRAS_NACIONAL7, cursor.getString(4));
                jsonObjectDetalle.put("peso_nacional", txtpeso.getText());
                jsonArrayCabecera.put(jsonObjectDetalle);
            }
            cursor.close();
            if (db.inTransaction()) {
                db.setTransactionSuccessful();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            Mensaje("Error: " + e.toString(), 2);
        } catch (JSONException e) {
            Mensaje("Error: " + e.toString(), 2);
            throw new RuntimeException(e);
        } finally {
            if (db.inTransaction()) {
                db.endTransaction();
            }
            db.close();
        }

        try {
            JSONObject jsonFinal = new JSONObject();
            jsonFinal.put("avance_acopiador", jsonArrayCabecera);
            jsonString = jsonFinal.toString();
        } catch (JSONException e) {
            Mensaje("Error: " + e.toString(), 2);
            throw new RuntimeException(e);
        }
        return jsonString;
    }
    @SuppressLint("Range")
    private String obtenerDatosConcatenadosAvance() {
        ConexionSQLiteHelper conn = new ConexionSQLiteHelper(this, vg.get_Bd(), null, 1);
        SQLiteDatabase db = conn.getReadableDatabase();
        StringBuilder concatenado = new StringBuilder("");
        try {
            // Consulta para obtener los avances no migrados
            String[] projection = {Utilidades.V_CODIGO5, Utilidades.V_FECHAHORA5,
                    Utilidades.V_CODCOSECHADOR5, Utilidades.V_CODCAPORAL5,Utilidades.V_CODJABERO5,Utilidades.V_IMEI,
                    Utilidades.V_CODLOTE5, Utilidades.V_VARIEDAD5, Utilidades.V_CANTJARRAS_NACIONAL5, Utilidades.V_CANTJARRAS_EXPORT5, Utilidades.V_ESTADO5};
            String selection = Utilidades.V_MIGRACION + " = ? AND "+Utilidades.V_ESTADO5 + " = ? ";
            String[] selectionArgs = {"0","C"};
            Cursor cursor = db.query(Utilidades.TABLA_AVANCE, projection, selection, selectionArgs, null, null, null);
            while (cursor.moveToNext()) {
                int codigo = cursor.getInt(cursor.getColumnIndex(Utilidades.V_CODIGO5));
                String fechahora = cursor.getString(cursor.getColumnIndex(Utilidades.V_FECHAHORA5));
                String codcosechador = cursor.getString(cursor.getColumnIndex(Utilidades.V_CODCOSECHADOR5));
                String codcaporal = cursor.getString(cursor.getColumnIndex(Utilidades.V_CODCAPORAL5));
                String codjabero = cursor.getString(cursor.getColumnIndex(Utilidades.V_CODJABERO5));
                String codlote = cursor.getString(cursor.getColumnIndex(Utilidades.V_CODLOTE5));
                String variedad = cursor.getString(cursor.getColumnIndex(Utilidades.V_VARIEDAD5));
                String imei = cursor.getString(cursor.getColumnIndex(Utilidades.V_IMEI));
                int cantunidades_export = cursor.getInt(cursor.getColumnIndex(Utilidades.V_CANTJARRAS_EXPORT5));
                int cantunidades_nacional = cursor.getInt(cursor.getColumnIndex(Utilidades.V_CANTJARRAS_NACIONAL5));
                String estado = cursor.getString(cursor.getColumnIndex(Utilidades.V_ESTADO5));

                // Consulta para obtener los códigos de jarra asociados al avance
                String[] detalleProjection = {Utilidades.V_CODJARRA6, Utilidades.V_FECHAHORA6, Utilidades.V_CATEGORIA6};
                String detalleSelection = Utilidades.V_CODAVANCE6 + " = ?";
                String[] detalleSelectionArgs = {String.valueOf(codigo)};
                Cursor detalleCursor = db.query(Utilidades.TABLA_DETALLE_AVANCE, detalleProjection,
                        detalleSelection, detalleSelectionArgs, null, null, null);

                StringBuilder codJarras = new StringBuilder();
                while (detalleCursor.moveToNext()) {
                    String codjarra = detalleCursor.getString(detalleCursor.getColumnIndex(Utilidades.V_CODJARRA6));
                    String fechajarra = detalleCursor.getString(detalleCursor.getColumnIndex(Utilidades.V_FECHAHORA6));
                    String categoria = detalleCursor.getString(detalleCursor.getColumnIndex(Utilidades.V_CATEGORIA6));
                    if (categoria.equals("NACIONAL")) {
                        categoria = "N";
                    } else {
                        categoria = "E";
                    }
                    String registro_unidades = codjarra + " * " + fechajarra + " * " + categoria;
                    codJarras.append(registro_unidades).append(",");
                }
                detalleCursor.close();

                // Eliminar la última coma en caso de haber jarras
                if (codJarras.length() > 0) {
                    codJarras.deleteCharAt(codJarras.length() - 1);
                }

                // Construir el registro concatenado

                String registro_1 = "," + fechahora + " + " + codjabero + " + " + imei+" + " + codcosechador + " + " + codcaporal + " + " + codlote + " + " + variedad + " + " + cantunidades_export + " + " + cantunidades_nacional + " + " + estado + "," + codJarras.toString();

                concatenado.append(registro_1).append("\n");
            }

            cursor.close();
        } catch (SQLException e) {
            e.printStackTrace();
            Mensaje("Error: " + e.toString(), 2);
        } finally {
            db.close();
        }

        return (concatenado.length() > 0) ? concatenado.substring(1) : "";
    }

    @SuppressLint("Range")
    private String obtenerDatosConcatenadosAvanceJabero() {
        ConexionSQLiteHelper conn = new ConexionSQLiteHelper(this, vg.get_Bd(), null, 1);
        SQLiteDatabase db = conn.getReadableDatabase();
        StringBuilder concatenado = new StringBuilder("");

        try {
            // Consulta para obtener los avances no migrados
            String[] projection = {
                    Utilidades.TABLA_AVANCE_JABERO + "." + Utilidades.V_CODIGO7,
                    Utilidades.TABLA_AVANCE_JABERO + "." + Utilidades.V_FECHAHORA7,
                    Utilidades.TABLA_AVANCE_JABERO + "." + Utilidades.V_CODIGOACOPIADOR7,
                    Utilidades.TABLA_AVANCE_JABERO + "." + Utilidades.V_CODIGOJABERO7,
                    Utilidades.TABLA_AVANCE_JABERO + "." + Utilidades.V_ESTADO7,
                    Utilidades.TABLA_AVANCE_JABERO + "." + Utilidades.V_IMEI_RECEPTOR,
                    Utilidades.TABLA_DETALLE_AVANCE_JABERO + "." + Utilidades.V_CODAVANCEJABERO8,
                    Utilidades.TABLA_DETALLE_AVANCE_JABERO + "." + Utilidades.V_FECHAHORAAVANCE8,
                    Utilidades.TABLA_DETALLE_AVANCE_JABERO + "." + Utilidades.V_CANTJARRAS_NACIONAL8,
                    Utilidades.TABLA_DETALLE_AVANCE_JABERO + "." + Utilidades.V_CANTJARRAS_EXPORT8,
            };
            String selection = Utilidades.TABLA_AVANCE_JABERO + "." + Utilidades.V_MIGRACION + " = ? AND " +
                    Utilidades.TABLA_AVANCE_JABERO + "." + Utilidades.V_ESTADO7 +" = ?";
            String[] selectionArgs = {"0","P"};
            String table = Utilidades.TABLA_AVANCE_JABERO + " INNER JOIN " + Utilidades.TABLA_DETALLE_AVANCE_JABERO +
                    " ON " + Utilidades.TABLA_AVANCE_JABERO + "." + Utilidades.V_CODIGO7 +
                    " = " + Utilidades.TABLA_DETALLE_AVANCE_JABERO + "." + Utilidades.V_CODAVANCEJABERO8;
            Cursor cursor = db.query(table, projection, selection, selectionArgs, null, null, null);

            while (cursor.moveToNext()) {
                String codigoacopiador = cursor.getString(cursor.getColumnIndex(Utilidades.TABLA_AVANCE_JABERO + "." + Utilidades.V_CODIGOACOPIADOR7));
                String fechahora_acopo = cursor.getString(cursor.getColumnIndex(Utilidades.TABLA_AVANCE_JABERO + "." + Utilidades.V_FECHAHORA7));
                String codjabero = cursor.getString(cursor.getColumnIndex(Utilidades.TABLA_AVANCE_JABERO + "." + Utilidades.V_CODIGOJABERO7));
                int cantunidades_export = cursor.getInt(cursor.getColumnIndex(Utilidades.TABLA_DETALLE_AVANCE_JABERO + "." + Utilidades.V_CANTJARRAS_EXPORT8));
                int cantunidades_nacional = cursor.getInt(cursor.getColumnIndex(Utilidades.TABLA_DETALLE_AVANCE_JABERO + "." + Utilidades.V_CANTJARRAS_NACIONAL8));
                String fechahora_avance = cursor.getString(cursor.getColumnIndex(Utilidades.TABLA_DETALLE_AVANCE_JABERO + "." + Utilidades.V_FECHAHORAAVANCE8));
                String imei = cursor.getString(cursor.getColumnIndex(Utilidades.TABLA_AVANCE_JABERO + "." + Utilidades.V_IMEI_RECEPTOR));

                concatenado.append(",").append(codigoacopiador)
                        .append(" + ").append(vg.get_imei())
                        .append(" + ").append(fechahora_acopo)
                        .append(" + ").append(codjabero)
                        .append(" + ").append(cantunidades_export)
                        .append(" + ").append(cantunidades_nacional)
                        .append(" + ").append(fechahora_avance)
                        .append(" + ").append(imei);
            }

            cursor.close();
        } catch (SQLException e) {
            e.printStackTrace();
            Mensaje("Error: " + e.toString(), 2);
        } finally {
            db.close();
        }

        return (concatenado.length() > 0) ? concatenado.substring(1) : "";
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
    public void SincronizarAvance() {
        vg.VerificarIp(getApplicationContext());

        // Verificar la conexión a Internet
        if (!isInternetAvailable()) {
            Mensaje("Sin Conexión a Internet", 1);
            return;
        }

        String cadena_avance = obtenerDatosConcatenadosAvance();
        String cadena_avance_jabero = obtenerDatosConcatenadosAvanceJabero();
        if ((cadena_avance+cadena_avance_jabero).length() == 0) {
            Mensaje("NO EXISTE INFORMACIÓN PENDIENTE POR SINCRONIZAR", 1);
        } else {

            progressBar.setVisibility(View.VISIBLE);
            setProgressValue(progress);
            QueueUtils.QueueObject o;
            o = QueueUtils.getInstance(this);
            JSONObject params = new JSONObject();

            try {
                params.put("lista_avance", cadena_avance);
                params.put("lista_avance_jabero", cadena_avance_jabero);
            } catch (JSONException e) {
                e.printStackTrace();
            }

            String url = vg.get_api() + "AppCultivo/SincronizarAvance";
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
                        //Mensaje("Sin Conexión a Internet", 1);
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


            ContentValues V_TBAVANCE_JABERO = new ContentValues();
            //V_TBAVANCE_JABERO.put(Utilidades.V_ESTADO5, "C");
            V_TBAVANCE_JABERO.put(Utilidades.V_MIGRACION, "1");
            db.update(Utilidades.TABLA_AVANCE_JABERO, V_TBAVANCE_JABERO, null, null);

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
    private void Mensaje(String msj, int tipo) {
        if (tipo == 0) {
            new SweetAlertDialog(this, SweetAlertDialog.SUCCESS_TYPE)
                    .setTitleText("Aviso")
                    .setContentText(msj)
                    .show();
        } else {
            new SweetAlertDialog(this, SweetAlertDialog.WARNING_TYPE)
                    .setTitleText("Advertencaia")
                    .setContentText(msj)
                    .show();
        }
    }
private void CerrarActivity(){
    Intent intent = new Intent();
    intent.putExtra("codigo", "cancelado");
    setResult(RESULT_OK, intent);
    finish();
}
    private void ActualizarAvance() {
        ConexionSQLiteHelper conn = new ConexionSQLiteHelper(this, vg.get_Bd(), null, 1);
        SQLiteDatabase db = conn.getWritableDatabase();
        try {
            if (indice == 1) {
                ContentValues V_TBAVANCE = new ContentValues();
                V_TBAVANCE.put(Utilidades.V_ESTADO5, "C");
                db.update(Utilidades.TABLA_AVANCE, V_TBAVANCE, null, null);
            } else if (indice == 2) {
                ContentValues V_TBAVANCE_JABERO = new ContentValues();
                V_TBAVANCE_JABERO.put(Utilidades.V_ESTADO7, "C");
                db.update(Utilidades.TABLA_AVANCE_JABERO, V_TBAVANCE_JABERO, null, null);
            }
            if (db.inTransaction()) {
                db.setTransactionSuccessful();
            }
            //Mensaje("AVANCE CERRADO CORRECTAMENTE", 0);
            SincronizarAvance();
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
package com.example.appcosecha;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appcosecha.Adaptador.AvanceJabero.Consultar_AvanceJabero_A;
import com.example.appcosecha.Bd.ConexionSQLiteHelper;
import com.example.appcosecha.Bd.utilidades.Utilidades;
import com.example.appcosecha.Modelos.Avance_Jabero;
import com.example.appcosecha.Servicios.ServReproductorError;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner;
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.Date;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

import cn.pedant.SweetAlert.SweetAlertDialog;


public class ActivityAvanceAcopiador extends AppCompatActivity {
    private boolean allowManualInput;
    private static final int CODIGO_INTENT = 2;
    VariablesGlobales vg = VariablesGlobales.getInstance();
    RecyclerView recyclerview;
    ActionBar actionBar;
    Consultar_AvanceJabero_A adapter;
    LinearLayout layout_progressbar;
    private ProgressBar progressBar;
    TextView lblregistro, lbljabas, lbljarras, txtfecha;
    ImageView imgfecha, imgbuscar;
    int progress = 0;
    ConexionSQLiteHelper conn;
    int inicio = 0;
    Integer scan_avance = 0;
    private static final String CERO = "0";
    private static final String BARRA = "/";
    private static String selecfecha = "";
    public final Calendar c = Calendar.getInstance();
    final int mes = c.get(Calendar.MONTH);
    final int dia = c.get(Calendar.DAY_OF_MONTH);
    final int anio = c.get(Calendar.YEAR);
    DatePickerDialog recogerFecha;

    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_avance_acopiador);
        vg.cargarPreferencias(this);  // Cargar preferencias al iniciar la actividad
        inicio = 0;
        conn = new ConexionSQLiteHelper(getApplicationContext(), vg.get_Bd(), null, 1);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

        // Views initialization
        layout_progressbar = findViewById(R.id.layout_progressbar);
        progressBar = findViewById(R.id.progresbar);
        lblregistro = findViewById(R.id.lblregistro);
        lbljabas = findViewById(R.id.lbljabas);
        lbljarras = findViewById(R.id.lbljarras);
        txtfecha = findViewById(R.id.lblfecha);
        imgfecha = findViewById(R.id.imgfecha);
        recyclerview = findViewById(R.id.contenedor_consultas);
        imgbuscar = findViewById(R.id.imglupa);

        // Set up RecyclerView
        LinearLayoutManager layout = new LinearLayoutManager(this);
        layout.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerview.setHasFixedSize(true);
        recyclerview.setLayoutManager(layout);
        adapter = new Consultar_AvanceJabero_A(Avance_Jabero.listado);
        recyclerview.setAdapter(adapter);

        // Set click listener for buscar ImageView
        imgbuscar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ConsultarAvanceJabero();
            }
        });

        // Show message if available
        if (vg.get_mostrar_msm()) {
            Mensaje(vg.get_msm(), 0);
        }

        // Set up ActionBar
        actionBar = getSupportActionBar();
        actionBar.setTitle(" Avance de Jaberos ");
        actionBar.setIcon(R.drawable.file);
        actionBar.setDisplayUseLogoEnabled(true);
        actionBar.setDisplayShowHomeEnabled(true);

        // Set click listener for txtfecha TextView and imgfecha ImageView
        View.OnClickListener fechaClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ObtenerFecha();
            }
        };
        txtfecha.setOnClickListener(fechaClickListener);
        imgfecha.setOnClickListener(fechaClickListener);


        Date d = new Date();
        CharSequence s = DateFormat.format("dd/MM/yyyy", d.getTime());
        CharSequence s2 = DateFormat.format("yyyy-MM-dd", d.getTime());
        selecfecha=s2.toString();
        txtfecha.setText(s);

        // Perform initial consultation of AvanceJabero
        ConsultarAvanceJabero();
    }
    private void ObtenerFecha() {
        recogerFecha = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    final int mesActual = month + 1;
                    String diaFormateado = (dayOfMonth < 10) ? CERO + dayOfMonth : String
                            .valueOf(dayOfMonth);
                    String mesFormateado = (mesActual < 10) ? CERO + mesActual : String.valueOf(mesActual);
                    txtfecha.setText(diaFormateado + BARRA + mesFormateado + BARRA + year);
                    selecfecha = year + "-" + mesFormateado + "-" + diaFormateado;
                }, anio, mes, dia);
        recogerFecha.show();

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

    void RecyclerCargado() {
        adapter.notifyDataSetChanged();
        progressBar.setProgress(100);
        layout_progressbar.setVisibility(View.INVISIBLE);
    }

    @SuppressLint("Range")
    public void ConsultarAvanceJabero() {
        SQLiteDatabase db = conn.getReadableDatabase();
        Cursor cursor = null;

        try {
            recyclerview.setVisibility(View.GONE);
            layout_progressbar.setVisibility(View.VISIBLE);
            setProgressValue(progress);
            Avance_Jabero.listado.clear();

            String[] projection = {
                    Utilidades.V_CODIGO7,Utilidades.V_DATOSJABERO7,
                    Utilidades.V_FECHAHORA7,Utilidades.V_CODIGOJABERO7,
                    Utilidades.V_CANTJARRAS_NACIONAL7,Utilidades.V_CANTJARRAS_EXPORT7,
                    Utilidades.V_ESTADO7,Utilidades.V_MIGRACION};

            String selection = "SUBSTR(" + Utilidades.V_FECHAHORA7 + ", 1, 10) = ? AND " + Utilidades.V_CODIGOACOPIADOR7 + " = ?";
            String[] selectionArgs = {selecfecha, vg.get_dni()}; // Reemplaza getCurrentDate() por el método que obtiene la fecha actual

            cursor = db.query(Utilidades.TABLA_AVANCE_JABERO, projection, selection, selectionArgs, null, null, null);

            int cantjarras_nacional = 0;
            int cantjarras_export = 0;

            if (cursor.getCount() == 0) {
                if (inicio == 0) {

                } else {
                    Mensaje("NO EXISTEN REGISTROS", 1);
                }
                lblregistro.setText("N° Registros : 0");
                recyclerview.setVisibility(View.GONE);
            } else {
                Integer i = 0;
                while (cursor.moveToNext()) {
                    Avance_Jabero obj = new Avance_Jabero();
                    obj.set_codigo(cursor.getInt(cursor.getColumnIndex(Utilidades.V_CODIGO7)));
                    obj.set_datos_jabero(cursor.getString(cursor.getColumnIndex(Utilidades.V_DATOSJABERO7)));
                    obj.set_dni(cursor.getString(cursor.getColumnIndex(Utilidades.V_CODIGOJABERO7)));
                    obj.set_fechahora(cursor.getString(cursor.getColumnIndex(Utilidades.V_FECHAHORA7)));
                    obj.set_estado(cursor.getString(cursor.getColumnIndex(Utilidades.V_ESTADO7)));
                    obj.set_cantnacional(cursor.getInt(cursor.getColumnIndex(Utilidades.V_CANTJARRAS_NACIONAL7)));
                    obj.set_cantexport(cursor.getInt(cursor.getColumnIndex(Utilidades.V_CANTJARRAS_EXPORT7)));
                    obj.set_migrado(cursor.getInt(cursor.getColumnIndex(Utilidades.V_MIGRACION)));
                    cantjarras_nacional += cursor.getInt(cursor.getColumnIndex(Utilidades.V_CANTJARRAS_NACIONAL5));
                    cantjarras_export += cursor.getInt(cursor.getColumnIndex(Utilidades.V_CANTJARRAS_EXPORT5));
                    obj.set_indice(i);
                    i++;
                    Avance_Jabero.listado.add(obj);
                }
                recyclerview.setVisibility(View.VISIBLE);
                lblregistro.setText("N° Registros : " + Avance_Jabero.listado.size());
                lbljabas.setText(String.valueOf(cantjarras_export));
                lbljarras.setText(String.valueOf(cantjarras_nacional));
            }

            inicio = 1;
            RecyclerCargado();
        } catch (SQLException e) {
            e.printStackTrace();
            Mensaje("Error : " + e.toString(), 2);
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
    void Scan() {
        AtomicReference<String> barcodeResult = new AtomicReference<>(""); // Variable para almacenar el resultado del escaneo
        GmsBarcodeScannerOptions.Builder optionsBuilder = new GmsBarcodeScannerOptions.Builder();
        if (allowManualInput) {
            optionsBuilder.allowManualInput();
        }
        GmsBarcodeScanner gmsBarcodeScanner = GmsBarcodeScanning.getClient(this, optionsBuilder.build());
        gmsBarcodeScanner.startScan().addOnSuccessListener(barcode -> {
            barcodeResult.set(barcode.getDisplayValue());
            if (barcodeResult != null) {
                String codigo = barcodeResult.toString();
                if (scan_avance == 1) {
                    if (codigo.contains("avance_jabero")) {
                        try {
                            LeerQrGrupo(codigo);
                        } catch (JSONException e) {
                            Mensaje("Error al Scanear "+e.toString(), 1);
                        }
                        scan_avance = 0;
                    } else {
                        Mensaje("Por favor, escanea un código QR de avance válido", 1);
                    }
                }
            }
        }).addOnFailureListener(e -> {
            //Mensaje(getErrorMessage(e), 1);
            vg.set_titulo_scanner("Escanear");
            Intent i = new Intent(this, ActivityEscanear.class);
            startActivityForResult(i, CODIGO_INTENT);
        }).addOnCanceledListener(() -> {
            barcodeResult.set(""); // Asignar mensaje de cancelación a la variable
            // Manejar la cancelación del escaneo si es necesario
        });
    }
    String ObtenerDatos(String dni) {
        SQLiteDatabase db = conn.getReadableDatabase();
        String datos = "";
        try {
            String[] projection = {Utilidades.V_NOMBRE};
            String selection = Utilidades.V_ID + " = ?";
            String[] selectionArgs = {dni};
            Cursor cursor = db.query(Utilidades.TABLA_PERSONAS_NISIRA, projection, selection, selectionArgs, null, null, null);
            while (cursor.moveToNext()) {
                datos = cursor.getString(0);
            }
            if (datos == "") {
                datos = "Jabero Pendiente Sincronización";
                startService(new Intent(getApplicationContext(), ServReproductorError.class));
            }
            cursor.close();
            if (db.inTransaction()) {
                db.setTransactionSuccessful();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            Mensaje("Error : " + e.toString(), 2);
        } finally {
            if (db.inTransaction()) {
                db.endTransaction();
            }
            db.close();
        }
        return datos;
    }
    void LeerQrGrupo(String qr) throws JSONException {
        int cantnac = 0;
        int cantexpor = 0;
        String codjabero = "";
        String imeirecptor = "";
        String datos="";
        JSONArray jsonArrayGrupos = null;

        JSONObject jsonFinal = new JSONObject(qr);
        if (jsonFinal.has("avance_jabero")) {
            jsonArrayGrupos = jsonFinal.getJSONArray("avance_jabero");
            for (int i = 0; i < jsonArrayGrupos.length(); i++) {
                JSONObject jsonObjectGrupo = jsonArrayGrupos.getJSONObject(i);
                codjabero = jsonObjectGrupo.getString("codjabero");
                imeirecptor = jsonObjectGrupo.getString("imei");
                cantnac += jsonObjectGrupo.getInt("cantjarras_nacional");
                cantexpor += jsonObjectGrupo.getInt("cantjarras_export");
            }
        } else {
            Mensaje("El campo Cabecera no está presente en el código QR", 1);
            return;
        }
        datos=ObtenerDatos(codjabero);
        ConexionSQLiteHelper conn = new ConexionSQLiteHelper(this, vg.get_Bd(), null, 1);
        SQLiteDatabase db = conn.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(Utilidades.V_FECHAHORA7, vg.obtenerFechaHoraActual());
            values.put(Utilidades.V_CODIGOACOPIADOR7, vg.get_dni());
            values.put(Utilidades.V_DATOSJABERO7, datos);
            values.put(Utilidades.V_CODIGOJABERO7, codjabero);
            values.put(Utilidades.V_CANTJARRAS_NACIONAL7, cantnac);
            values.put(Utilidades.V_CANTJARRAS_EXPORT7, cantexpor);
            values.put(Utilidades.V_ESTADO7, "P");
            values.put(Utilidades.V_IMEI, vg.get_imei());
            values.put(Utilidades.V_IMEI_RECEPTOR, imeirecptor);
            values.put(Utilidades.V_MIGRACION, 0);

            long idavancejabero = db.insert(Utilidades.TABLA_AVANCE_JABERO, null, values);

            for (int i = 0; i < jsonArrayGrupos.length(); i++) {
                JSONObject jsonObjectGrupo = jsonArrayGrupos.getJSONObject(i);
                int cantna = jsonObjectGrupo.getInt("cantjarras_nacional");
                int cantex = jsonObjectGrupo.getInt("cantjarras_export");
                String fechahora = jsonObjectGrupo.optString("fechahora");

                ContentValues values2 = new ContentValues();
                values2.put(Utilidades.V_CODAVANCEJABERO8, String.valueOf(idavancejabero));
                values2.put(Utilidades.V_FECHAHORAAVANCE8, fechahora);
                values2.put(Utilidades.V_CANTJARRAS_NACIONAL8, cantna);
                values2.put(Utilidades.V_CANTJARRAS_EXPORT8, cantex);
                values2.put(Utilidades.V_IMEI_RECEPTOR, imeirecptor);
                db.insert(Utilidades.TABLA_DETALLE_AVANCE_JABERO, null, values2);
            }

            db.setTransactionSuccessful();
            Mensaje("AVANCE DE JABERO REGISTRADO CORRECTAMENTE", 0);
        } catch (JSONException e) {
            Mensaje(e.toString(), 1);
            e.printStackTrace();
        } finally {
            if (db.inTransaction()) {
                db.endTransaction();
            }
            db.close();
            ConsultarAvanceJabero();
        }
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_avance_acopiador, menu);
        return super.onCreateOptionsMenu(menu);
    }
private  int validar_producto_nacional=0;
    String ObtenerAvanceCompartirPendienteAcopiador() {
        String jsonString = "";
        SQLiteDatabase db = conn.getReadableDatabase();

        JSONArray jsonArrayCabecera = new JSONArray();
        try {
            String[] projection = {Utilidades.V_FECHAHORA7, Utilidades.V_CODIGOACOPIADOR7,Utilidades.V_IMEI,Utilidades.V_CANTJARRAS_EXPORT7,Utilidades.V_CANTJARRAS_NACIONAL7};
            String selection =   "SUBSTR(" + Utilidades.V_FECHAHORA7 + ", 1, 10) = ? AND " + Utilidades.V_ESTADO7 + " = ?";
            String[] selectionArgs = {vg.obtenerFechaActual(),"C"};
            Cursor cursor = db.query(Utilidades.TABLA_AVANCE_JABERO, projection, selection, selectionArgs, null, null, null);
            while (cursor.moveToNext()) {
                JSONObject jsonObjectDetalle = new JSONObject();
                jsonObjectDetalle.put(Utilidades.V_FECHAHORA7, cursor.getString(0));
                jsonObjectDetalle.put(Utilidades.V_CODIGOACOPIADOR7, cursor.getString(1));
                jsonObjectDetalle.put(Utilidades.V_IMEI, cursor.getString(2));
                jsonObjectDetalle.put(Utilidades.V_CANTJARRAS_EXPORT7, cursor.getString(3));
                jsonObjectDetalle.put(Utilidades.V_CANTJARRAS_NACIONAL7, cursor.getString(4));
                jsonObjectDetalle.put("peso_nacional", "0");
                validar_producto_nacional +=  Integer.parseInt(cursor.getString(4));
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

    // methods to control the operations that will
    // happen when user clicks on the action buttons
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        if (item.getItemId() == R.id.addqr) {
            scan_avance = 1;
            Scan();
        } else if (item.getItemId() == R.id.compartir) {
            String data=ObtenerAvanceCompartirPendienteAcopiador();

            if(data.length()==20){
                Mensaje("No existe Avance para Compartir",1);
            }else{
                VisorQRActivity.cadena =data ;
                VisorQRActivity.validar_producto_nacional=validar_producto_nacional;
                VisorQRActivity.titulo="Compartir Avance Acopiador";
                VisorQRActivity.indice=2;
                Intent i = new Intent(this, VisorQRActivity.class);
                startActivityForResult(i, 0);
            }
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            String result = data.getStringExtra("codigo");
            if (result.contains("GUARDADO CORRECTAMENTE")) {
                Mensaje("Avance Creado Correctamente", 0);
                ConsultarAvanceJabero();
                return;
            }
            if (result.contains("cancelado")) {
                return;
            }
            if (result.contains("avance_jabero")) {
                try {
                    LeerQrGrupo(result);
                } catch (JSONException e) {
                    Mensaje("Error al Scanear "+e.toString(), 1);
                }
                scan_avance = 0;
            } else {
                Mensaje("Por favor, escanea un código QR de un avance válido", 1);
            }
        }
    }
    @Override
    protected void onPause() {
        super.onPause();
        vg.guardarPreferencias(this);  // Guardar preferencias antes de pausar la actividad
    }
}
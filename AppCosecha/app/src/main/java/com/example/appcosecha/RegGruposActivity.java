package com.example.appcosecha;

import static android.R.layout.simple_spinner_dropdown_item;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.appcosecha.Adaptador.Consultar_DetalleDnis;
import com.example.appcosecha.Bd.ConexionSQLiteHelper;
import com.example.appcosecha.Bd.utilidades.Utilidades;
import com.example.appcosecha.Modelos.DetalleDnisAgrupados;
import com.example.appcosecha.Modelos.Lotes;
import com.example.appcosecha.Modelos.Variedades;
import com.example.appcosecha.Servicios.QueueUtils;
import com.example.appcosecha.Servicios.ServReproductor;
import com.example.appcosecha.Servicios.ServReproductorError;
import com.google.mlkit.common.MlKitException;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner;
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

import cn.pedant.SweetAlert.SweetAlertDialog;
import android.content.pm.ActivityInfo;

public class RegGruposActivity extends AppCompatActivity {
    private boolean allowManualInput;
    ConexionSQLiteHelper conn;
    private static final int CODIGO_INTENT = 2;
    com.example.appcosecha.VariablesGlobales vg = com.example.appcosecha.VariablesGlobales.getInstance();

    public static Integer codgrupo = 0;
    public static String codlote = "";
    public static String codvariedad = "";
    public static String codcaporal = "";
    public static String fecha = "";
    public static ArrayList<Lotes> objlistlotes;
    public static ArrayList<Variedades> objVariedad;
    private ArrayList<DetalleDnisAgrupados.Detalle_Dni_obj> objdet;
    TextView txtdni, txtcaporal;
    TextView txtcantdnis;
    Spinner cbxlote, cbxvariedad;
    Consultar_DetalleDnis adapter_dnis;
    String selectcodlote = "";
    String selectvariedad = "";

    Button btnguardar, btncancelar;

    String dni = "";
    Integer scan_caporal = 0;
    RecyclerView recyclerview;
    private ProgressBar progressBar;
    LinearLayout layout_progressbar;
    int progress = 0;

    @SuppressLint("Range")
    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reg_grupos);
        // Bloquear orientación en modo vertical
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        conn = new ConexionSQLiteHelper(getApplicationContext(), vg.get_Bd(), null, 1);
        this.setTitle("Registrar Grupo");
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle.clear();
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        ImageView btnscanner_caporal =  findViewById(R.id.btnscannear_caporal);
        ImageView btnscanner = findViewById(R.id.btnscannear);
        layout_progressbar = (LinearLayout) findViewById(R.id.layout_progressbar);
        progressBar = (ProgressBar) findViewById(R.id.progresbar);
        cbxlote =  findViewById(R.id.cbxlotes);
        cbxvariedad =  findViewById(R.id.cbxvariedad);
        txtdni =  findViewById(R.id.txtdni);
        txtcaporal =  findViewById(R.id.txtcaporal);
        Cargar_Lotes(cbxlote);
        txtcantdnis =  findViewById(R.id.lblcant_dni);
        btnguardar =  findViewById(R.id.btnagregar);
        btncancelar =  findViewById(R.id.btncancelar);
        LinearLayoutManager layout = new LinearLayoutManager(this);
        layout.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerview = findViewById(R.id.contenedor_dnis);
        recyclerview.setHasFixedSize(true);
        recyclerview.setLayoutManager(layout);
        adapter_dnis = new Consultar_DetalleDnis(DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle);
        recyclerview.setAdapter(adapter_dnis);
        vg.InstalarIA(getApplicationContext());
        btnscanner_caporal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                scan_caporal = 1;
                Scan();
            }
        });
        btnscanner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                scan_caporal = 0;
                if (txtdni.getText().length() == 8) {

                    String datos = ObtenerDatos(txtdni.getText().toString());
                    String estado= VerificarBloqueado(txtdni.getText().toString());
                    if(estado.equals("BLOQUEADO")){
                        Mensaje("COSECHADOR SE ENCUENTRA BLOQUEADO POR EL SUPERVISOR", 2);
                        startService(new Intent(getApplicationContext(), ServReproductorError.class));
                    }else{
                        if (datos.equals("La Persona no esta Registrada")) {
                            Mensaje(datos, 1);
                            //startService(new Intent(getApplicationContext(), ServReproductorError.class));
                        } else {
                            Agregar(txtdni.getText().toString(), datos);
                        }
                    }


                } else {
                    Scan();
                }
            }
        });

        cbxlote.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                SeleccionarLote(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        cbxvariedad.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                SeleccionarVariedad(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btncancelar.setOnClickListener(view -> {
            Intent intent = new Intent();
            intent.putExtra("codigo", "cancelado");
            setResult(RESULT_OK, intent);
            finish();
        });
        btnguardar.setOnClickListener(view -> {
            if (DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle.size() == 0) {
                Mensaje("No se encontraron DNIs en la lista", 1);
                return;
            }
            if (txtcaporal.getText().toString().length() == 0) {
                Mensaje("Por favor, selecciona un Caporal", 1);
                return;
            }
            ConexionSQLiteHelper conn = new ConexionSQLiteHelper(this, vg.get_Bd(), null, 1);
            SQLiteDatabase db = conn.getWritableDatabase();
            try {
                db.beginTransaction();
                if (codgrupo == 0) {
                    ContentValues values = new ContentValues();
                    values.put(Utilidades.V_FECHAHORA_3, vg.obtenerFechaHoraActual());
                    values.put(Utilidades.V_CODLOTE_3, selectcodlote);
                    values.put(Utilidades.V_CODVARIEDAD_3, selectvariedad);
                    values.put(Utilidades.V_CODCAPORAL_3, txtcaporal.getContentDescription().toString());
                    values.put(Utilidades.V_CODJABERO_3, vg.get_dni());
                    values.put(Utilidades.V_NUMPERSONAS_3, DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle.size());
                    values.put(Utilidades.V_ESTADO_3, "A");
                    values.put(Utilidades.V_IMEI, vg.get_imei());
                    values.put(Utilidades.V_IMEI_RECEPTOR, "");
                    values.put(Utilidades.V_MIGRACION, 0);
                    db.insert(Utilidades.TABLA_GRUPOS, null, values);

                    long idGrupo = 0;
                    SQLiteDatabase db2 = conn.getReadableDatabase();
                    Cursor cursor2 = null;
                    String[] projection = {Utilidades.V_CODIGO_3};
                    String orderBy = Utilidades.V_CODIGO_3 + " DESC"; // Ordenar por código en orden descendente
                    String limit = "1"; // Obtener solo el primer registro
                    cursor2 = db2.query(Utilidades.TABLA_GRUPOS, projection, null, null, null, null, orderBy, limit);
                    if (cursor2.moveToFirst()) {
                        // Obtener los valores del último registro
                        idGrupo = cursor2.getInt(cursor2.getColumnIndex(Utilidades.V_CODIGO_3));
                        // Hacer algo con los valores obtenidos
                        // ...
                    } else {
                        // No hay registros en la tabla
                    }

                    if (idGrupo == 0) {
                        Mensaje("No se pudo Registrar el Detalle de los Grupos", 1);
                    } else {
                        for (DetalleDnisAgrupados.Detalle_Dni_obj obj : DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle) {
                            ContentValues values2 = new ContentValues();
                            values2.put(Utilidades.V_CODGRUPO4, String.valueOf(idGrupo));
                            values2.put(Utilidades.V_DNI4, obj.get_dni());
                            values2.put(Utilidades.V_DATOS4, obj.get_datos());
                            values2.put(Utilidades.V_FECHA4,  vg.obtenerFechaHoraActual());
                            db.insert(Utilidades.TABLA_DETALLE_GRUPOS, null, values2);
                        }
                    }

                } else {
                    ContentValues valores = new ContentValues();
                    valores.put(Utilidades.V_FECHAHORA_3, vg.obtenerFechaHoraActual());
                    valores.put(Utilidades.V_CODLOTE_3, selectcodlote);
                    valores.put(Utilidades.V_CODVARIEDAD_3, selectvariedad);
                    valores.put(Utilidades.V_CODCAPORAL_3, txtcaporal.getContentDescription().toString());
                    valores.put(Utilidades.V_NUMPERSONAS_3, DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle.size());
                    String[] parametros = {String.valueOf(codgrupo)};
                    db.update(Utilidades.TABLA_GRUPOS, valores, Utilidades.V_CODIGO_3 + "=?", parametros);
                    String[] parametros2 = {String.valueOf(codgrupo)};
                    db.delete(Utilidades.TABLA_DETALLE_GRUPOS, Utilidades.V_CODGRUPO4 + "=?", parametros2);
                    for (DetalleDnisAgrupados.Detalle_Dni_obj obj : DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle) {
                        ContentValues values2 = new ContentValues();
                        values2.put(Utilidades.V_CODGRUPO4, String.valueOf(codgrupo));
                        values2.put(Utilidades.V_DNI4, obj.get_dni());
                        values2.put(Utilidades.V_DATOS4, obj.get_datos());
                        values2.put(Utilidades.V_FECHA4,  vg.obtenerFechaHoraActual());
                        db.insert(Utilidades.TABLA_DETALLE_GRUPOS, null, values2);
                    }
                }
                if (db.inTransaction()) {
                    db.setTransactionSuccessful();
                }
                DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle.clear();
                Intent intent = new Intent();
                intent.putExtra("codigo", "GUARDADO CORRECTAMENTE");
                setResult(RESULT_OK, intent);
                finish();
            } catch (SQLException e) {
                e.printStackTrace();
                Mensaje("Error : " + e.toString(), 2);
            } finally {
                if (db.inTransaction()) {
                    db.endTransaction();
                }
                db.close();
            }
        });
        adapter_dnis.setOnItemClickListener(data -> {

            if (codgrupo != 0) {
                EliminarDni(data.get_coddetalle());
                ActualizarNumPersona(codgrupo, DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle.size());
                Mensaje("DNI eliminado correctamente", 0);
            }
            txtcantdnis.setText("N° Registros : " + DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle.size());

            adapter_dnis.notifyDataSetChanged();
        });


        if (codgrupo == 0) {

            DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle.clear();
            //txtcaporal.setText("");
            //txtcaporal.setContentDescription("");

        } else {
            cbxlote.setSelection(getIndexSpinner(cbxlote, codlote));

            //txtcaporal.setText(ObtenerDatos(codcaporal));
            //txtcaporal.setContentDescription(codcaporal);
            CargarDetalleDni();
        }
        txtcaporal.setText(vg.get_datos().toString());
        txtcaporal.setContentDescription(vg.get_dni().toString());
    }



    public static boolean esNumero(String texto) {
        try {
            Integer.parseInt(texto);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }


    private void ConsultarVariedades(String codlot) {
        SQLiteDatabase db = conn.getReadableDatabase();
        try {
            Variedades.listado.clear();
            String[] projection = {Utilidades.V_VARIEDAD};
            String selection = Utilidades.V_CODLOTE2 + " = ?";
            String[] selectionArgs = {codlot};
            Cursor cursor = db.query(Utilidades.TABLA_VARIEDAD, projection, selection, selectionArgs, null, null, null);
            while (cursor.moveToNext()) {
                Variedades obj = new Variedades(cursor.getString(cursor.getColumnIndexOrThrow(Utilidades.V_VARIEDAD)));
                Variedades.listado.add(obj);
            }
            if (db.inTransaction()) {
                db.setTransactionSuccessful();
            }
            cursor.close();
            Cargar_Variedad(cbxvariedad);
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

    void LeerQrGrupo(String qr) {
        try {
            JSONObject jsonFinal = new JSONObject(qr);
            if (jsonFinal.has("grupos")) {
                JSONArray jsonArrayGrupos = jsonFinal.getJSONArray("grupos");

                for (int i = 0; i < jsonArrayGrupos.length(); i++) {
                    JSONObject jsonObjectGrupo = jsonArrayGrupos.getJSONObject(i);
                    String codLote = jsonObjectGrupo.optString("codlote");
                    String codVariedad = jsonObjectGrupo.optString("codvariedad");
                    String codCaporal = jsonObjectGrupo.optString("codcaporal");
                    String numPersonas = jsonObjectGrupo.optString("numpersonas");
                    String estado = jsonObjectGrupo.optString("estado");

                    ConexionSQLiteHelper conn = new ConexionSQLiteHelper(this, vg.get_Bd(), null, 1);
                    SQLiteDatabase db = conn.getWritableDatabase();

                    try {
                        db.beginTransaction();
                        ContentValues values = new ContentValues();
                        values.put(Utilidades.V_FECHAHORA_3, vg.obtenerFechaHoraActual());
                        values.put(Utilidades.V_CODLOTE_3, codLote);
                        values.put(Utilidades.V_CODVARIEDAD_3, codVariedad);
                        values.put(Utilidades.V_CODCAPORAL_3, codCaporal);
                        values.put(Utilidades.V_CODJABERO_3, vg.get_dni());
                        values.put(Utilidades.V_NUMPERSONAS_3, numPersonas);
                        values.put(Utilidades.V_ESTADO_3, estado);
                        values.put(Utilidades.V_IMEI, vg.get_imei());
                        values.put(Utilidades.V_IMEI_RECEPTOR, vg.get_imei());
                        values.put(Utilidades.V_MIGRACION, 0);

                        long idGrupo = db.insert(Utilidades.TABLA_GRUPOS, null, values);

                        if (jsonObjectGrupo.has("detalleGrupos")) {
                            JSONArray jsonArrayDetalleGrupos = jsonObjectGrupo.getJSONArray("detalleGrupos");

                            for (int j = 0; j < jsonArrayDetalleGrupos.length(); j++) {
                                JSONObject jsonObjectDetalleGrupo = jsonArrayDetalleGrupos.getJSONObject(j);
                                ContentValues values2 = new ContentValues();
                                values2.put(Utilidades.V_CODGRUPO4, String.valueOf(idGrupo));
                                values2.put(Utilidades.V_DNI4, jsonObjectDetalleGrupo.optString("dni"));
                                values2.put(Utilidades.V_DATOS4, jsonObjectDetalleGrupo.optString("datos"));
                                values2.put(Utilidades.V_FECHA4,  vg.obtenerFechaHoraActual());
                                db.insert(Utilidades.TABLA_DETALLE_GRUPOS, null, values2);
                            }
                        } else {
                            Mensaje("El campo Detalle no está presente en el código QR", 1);
                        }
                        if (db.inTransaction()) {
                            db.setTransactionSuccessful();
                        }
                        DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle.clear();
                        Intent intent = new Intent();
                        intent.putExtra("codigo", "GUARDADO CORRECTAMENTE");
                        setResult(RESULT_OK, intent);
                        finish();
                    } catch (SQLException e) {
                        e.printStackTrace();
                        Mensaje("Error : " + e.toString(), 2);
                    } finally {
                        if (db.inTransaction()) {
                            db.endTransaction();
                        }
                        db.close();
                    }
                }
            } else {
                Mensaje("El campo Grupos no está presente en el código QR", 1);
            }
        } catch (JSONException e) {
            Mensaje(e.toString(), 1);
            e.printStackTrace();
        }

    }

    void Scan() {
        AtomicReference<String> barcodeResult = new AtomicReference<>(""); // Variable para almacenar el resultado del escaneo
        GmsBarcodeScannerOptions.Builder optionsBuilder = new GmsBarcodeScannerOptions.Builder();
        if (allowManualInput) {
            optionsBuilder.allowManualInput();
        }
        GmsBarcodeScanner gmsBarcodeScanner = GmsBarcodeScanning.getClient(RegGruposActivity.this, optionsBuilder.build());
        gmsBarcodeScanner.startScan().addOnSuccessListener(barcode -> {
            barcodeResult.set(barcode.getDisplayValue());
            if (barcodeResult != null) {
                String codigo = barcodeResult.toString();
                if (vg.ValidarDni(codigo)) {
                    if (scan_caporal == 1) {
                        if (vg.get_dni().equals(codigo)) {
                            Mensaje("No puede agregarse así mismo como Caporal", 1);
                            startService(new Intent(getApplicationContext(), ServReproductorError.class));
                        } else {
                            if (ValidarDni(codigo)) {
                                Mensaje("La Persona ya fue asignada a otro Grupo", 1);
                                startService(new Intent(getApplicationContext(), ServReproductorError.class));
                                return;
                            }
                            for (DetalleDnisAgrupados.Detalle_Dni_obj detalleDniObj : DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle) {
                                if (detalleDniObj.get_dni().equals(codigo)) {
                                    Mensaje("DNI ya fue agregado a la Lista", 1);
                                    startService(new Intent(this, ServReproductorError.class));
                                    return;
                                }
                            }
                            String datos = ObtenerDatos(codigo);
                            if (datos.equals("La Persona no esta Registrada")) {
                                txtcaporal.setText("");
                                txtcaporal.setContentDescription("");
                                Mensaje(datos, 1);
                                //startService(new Intent(getApplicationContext(), ServReproductorError.class));
                            } else {
                                txtcaporal.setText(datos);
                                txtcaporal.setContentDescription(codigo);
                                startService(new Intent(getApplicationContext(), ServReproductor.class));
                            }
                        }
                    } else {
                        dni = codigo;

                        String estado= VerificarBloqueado(dni);
                        if(estado.equals("BLOQUEADO")){
                            Mensaje("COSECHADOR SE ENCUENTRA BLOQUEADO POR EL SUPERVISOR", 2);
                            startService(new Intent(getApplicationContext(), ServReproductorError.class));
                        }else{
                            if (dni.equals(txtcaporal.getContentDescription().toString())) {
                                Mensaje("No puede agregar el Caporal Asignado", 1);
                                startService(new Intent(getApplicationContext(), ServReproductorError.class));
                            } else {
                                if (dni.equals(vg.get_dni())) {
                                    Mensaje("No puede agregarse así mismo como Cosechador", 1);
                                    startService(new Intent(getApplicationContext(), ServReproductorError.class));
                                } else {
                                    String datos = ObtenerDatos(codigo);
                                    if (datos.equals("La Persona no esta Registrada")) {
                                        Mensaje(datos, 1);
                                        //startService(new Intent(getApplicationContext(), ServReproductorError.class));
                                    } else {
                                        Agregar(dni, datos);
                                    }
                                }
                            }
                        }

                    }
                } else {
                    Mensaje("Por favor, escanea un DNI válido", 1);
                }

            }
        }).addOnFailureListener(e -> {
            vg.set_titulo_scanner("Escanear");
            Intent i = new Intent(this, ActivityEscanear.class);
            startActivityForResult(i, CODIGO_INTENT);
        }).addOnCanceledListener(() -> {
            barcodeResult.set("");
        });
    }

    private void ActualizarNumPersona(Integer codgrupo, Integer nuevoNumPersona) {
        SQLiteDatabase db = conn.getWritableDatabase();
        try {
            ContentValues valores = new ContentValues();
            valores.put(Utilidades.V_NUMPERSONAS_3, nuevoNumPersona);
            String[] parametros = {String.valueOf(codgrupo)};
            db.update(Utilidades.TABLA_GRUPOS, valores, Utilidades.V_CODIGO_3 + "=?", parametros);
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
    }

    private void EliminarDni(Integer codigo) {
        SQLiteDatabase db = conn.getWritableDatabase();
        try {
            String[] parametros = {String.valueOf(codigo)};
            db.delete(Utilidades.TABLA_DETALLE_GRUPOS, Utilidades.V_CODIGO_4 + "=?", parametros);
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
    }

    public static int getIndexSpinner(Spinner spinner, String myString) {
        int index = 0;
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equalsIgnoreCase(myString)) {
                index = i;
            }
        }
        return index;
    }

    void SeleccionarLote(int posicion) {
        selectcodlote = Lotes.listado.get(posicion).getdescripcion();
        ConsultarVariedades(selectcodlote);
    }

    void Cargar_Lotes(Spinner combo) {
        try {
            ArrayAdapter<Lotes> arrayAdapter;
            arrayAdapter = new ArrayAdapter<Lotes>(this, simple_spinner_dropdown_item, Lotes.getListado());
            combo.setAdapter(arrayAdapter);
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    void SeleccionarVariedad(int posicion) {
        selectvariedad = Variedades.listado.get(posicion).getdescripcion();
    }

    void Cargar_Variedad(Spinner combo) {
        try {
            ArrayAdapter<Variedades> arrayAdapter;
            arrayAdapter = new ArrayAdapter<Variedades>(this, simple_spinner_dropdown_item, Variedades.getListado());
            combo.setAdapter(arrayAdapter);
            if (codgrupo != 0) {
                cbxvariedad.setSelection(getIndexSpinner(cbxvariedad, codvariedad));
            }
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void Agregar(String dni, String datos) {
        try {

            if (DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle.size() == 15) {
                Mensaje("Solo se puede Registrar como Máximo 15 Personas por Grupo", 1);
                startService(new Intent(getApplicationContext(), ServReproductorError.class));
                return;
            }

            if (ValidarDni(dni)) {
                Mensaje("La Persona ya fue asignada a otro Grupo", 1);
                startService(new Intent(getApplicationContext(), ServReproductorError.class));
                return;
            }
            for (DetalleDnisAgrupados.Detalle_Dni_obj detalleDniObj : DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle) {
                if (detalleDniObj.get_dni().equals(dni)) {
                    Mensaje("DNI ya fue agregado a la Lista", 1);
                    startService(new Intent(this, ServReproductorError.class));
                    return;
                }
            }
            DetalleDnisAgrupados.Detalle_Dni_obj objdet = new DetalleDnisAgrupados.Detalle_Dni_obj();
            objdet.setIndice(DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle.size());
            objdet.set_dni(dni);
            objdet.set_datos(datos);
            objdet.set_coddetalle(0);
            DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle.add(objdet);
            txtcantdnis.setText("N° Registros : " + DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle.size());
            adapter_dnis.notifyDataSetChanged();
            txtdni.setText("");
            startService(new Intent(this, ServReproductor.class));
            scan_caporal = 0;
            Scan();
        } catch (Exception e) {
            Mensaje("Error al Agregar el DNI : " + e.toString(), 1);
        }
    }


    @SuppressLint("SwitchIntDef")
    private String getErrorMessage(Exception e) {
        if (e instanceof MlKitException) {
            switch (((MlKitException) e).getErrorCode()) {
                case MlKitException.CODE_SCANNER_CAMERA_PERMISSION_NOT_GRANTED:
                    return getString(R.string.error_camera_permission_not_granted);
                case MlKitException.CODE_SCANNER_APP_NAME_UNAVAILABLE:
                    return getString(R.string.error_app_name_unavailable);
                default:
                    return getString(R.string.error_default_message, e);
            }
        } else {
            return e.getMessage();
        }
    }

    private void CargarDetalleDni() {
        SQLiteDatabase db = conn.getReadableDatabase();
        try {
            String[] projection = {Utilidades.V_CODIGO_4, Utilidades.V_DNI4, Utilidades.V_DATOS4};
            String selection = Utilidades.V_CODGRUPO4 + " = ?";
            String[] selectionArgs = {String.valueOf(codgrupo)};
            Cursor cursor = db.query(Utilidades.TABLA_DETALLE_GRUPOS, projection, selection, selectionArgs, null, null, null);
            Integer index = 0;
            while (cursor.moveToNext()) {
                DetalleDnisAgrupados.Detalle_Dni_obj objdet = new DetalleDnisAgrupados.Detalle_Dni_obj();
                objdet.setIndice(index);
                objdet.set_coddetalle(cursor.getInt(0));
                objdet.set_dni(cursor.getString(1));
                objdet.set_datos(cursor.getString(2));
                DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle.add(objdet);
                index++;
            }
            cursor.close();
            if (db.inTransaction()) {
                db.setTransactionSuccessful();
            }
            txtcantdnis.setText("N° Registros : " + DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle.size());
            adapter_dnis.notifyDataSetChanged();
        } catch (SQLException e) {
            e.printStackTrace();
            Mensaje("Error : " + e.toString(), 2);
        } finally {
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
                datos = "La Persona no esta Registrada";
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

    String VerificarBloqueado(String dni) {
        SQLiteDatabase db = conn.getReadableDatabase();
        String estado = "";
        try {
            String[] projection = {Utilidades.V_ESTADO11};
            String selection = Utilidades.V_DNI11 + " = ?";
            String[] selectionArgs = {dni};
            Cursor cursor = db.query(Utilidades.TABLA_BLOQUEOS, projection, selection, selectionArgs, null, null, null);
            while (cursor.moveToNext()) {
                estado = cursor.getString(0);
            }
            if (estado == "") {
                estado = "ACTIVO";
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
        return estado;
    }

    public Boolean ValidarDni(String dni) {
        SQLiteDatabase db = conn.getReadableDatabase();
        boolean estado = false;
        try {
            String[] projection = {Utilidades.V_NOMBRE};
            String selection = "SUBSTR(tbgrupo.fechahora, 1, 10) = ? AND " + Utilidades.V_ID + " = ? AND estado = 'A' AND " + Utilidades.V_CODLOTE_3 + " = ?";
            String[] selectionArgs = {vg.obtenerFechaActual(), dni, selectcodlote};
            Cursor cursor = db.query(Utilidades.TABLA_GRUPOS + " INNER JOIN " + Utilidades.TABLA_DETALLE_GRUPOS + " ON tbgrupo.codigo = tbdetgrupo.codgrupo", projection, selection, selectionArgs, null, null, null);
            while (cursor.moveToNext()) {
                estado = true;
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
        return estado;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_grupo_sincronizar, menu);
        return super.onCreateOptionsMenu(menu);
    }

  @Override
  public boolean onOptionsItemSelected(@NonNull MenuItem item) {

      if (item.getItemId() == R.id.btnsincronizar) {
          ConsultarDataMaestra();
      }
      return super.onOptionsItemSelected(item);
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
    public void ConsultarDataMaestra() {
        vg.VerificarIp(getApplicationContext());
        progressBar.setVisibility(View.VISIBLE);
        setProgressValue(progress);

        long startTime = System.currentTimeMillis();

        QueueUtils.QueueObject o;
        o = QueueUtils.getInstance(this);
        JSONObject params = new JSONObject();

        Calendar ahora = Calendar.getInstance();
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
        String fechaHora = formato.format(ahora.getTime());
        try {
            params.put("dni", vg.get_dni());
            params.put("fecha", fechaHora);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        String url = vg.get_api() + "AppCultivo/ListarMaestroMasivoCosecha";
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, params,
                response -> {
                    if (response.has("Result")) {
                        ConexionSQLiteHelper conn = new ConexionSQLiteHelper(this, vg.get_Bd(), null, 1);
                        SQLiteDatabase db = conn.getWritableDatabase();

                        try {
                            db.beginTransaction();

                            db.execSQL("DELETE FROM " + Utilidades.TABLA_PERSONAS_NISIRA);
                            db.execSQL("DELETE FROM " + Utilidades.TABLA_PROGRAMACION);
                            db.execSQL("DELETE FROM " + Utilidades.TABLA_VARIEDAD);
                            db.execSQL("DELETE FROM " + Utilidades.TABLA_USUARIOS);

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

                            db.setTransactionSuccessful();
                            Mensaje("Sincronización Completada : " + objPersonal.length() + " Registros", 0);
                        } catch (JSONException e) {
                            e.printStackTrace();
                            //Mensaje("Error al Sincronizar", 1);
                            Mensaje("Sin Conexión a Internet", 1);
                        } finally {
                            db.endTransaction();
                            db.close();
                        }

                        progressBar.setProgress(100);
                        progressBar.setVisibility(View.GONE);

                        //Mensaje("Tiempo de Solicitud transcurrido: " + totalTime + " ms",1);
                    }
                },
                error -> {
                    //Mensaje("Advertencia : " + error.toString(), 2);
                    Mensaje("Sin Conexión a Internet", 1);
                    progressBar.setProgress(100);
                    progressBar.setVisibility(View.GONE);


                    //Mensaje("Tiempo de Solicitud transcurrido: " + totalTime + " ms", 1);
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
                //Mensaje("Advertencia : " + error.toString(), 2);
                Mensaje("Sin Conexión a Internet", 1);
                //progressBar.setProgress(100);
                //progressBar.setVisibility(View.GONE);
            }
        });

        o.addToRequestQueue(jsonObjectRequest);
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CODIGO_INTENT) {
            if (resultCode == Activity.RESULT_OK) {
                if (data != null) {
                    String codigo = data.getStringExtra("codigo");
                    if (vg.ValidarDni(codigo)) {
                        if (scan_caporal == 1) {
                            if (vg.get_dni().equals(codigo)) {
                                Mensaje("No puede agregarse así mismo como Caporal", 1);
                                startService(new Intent(getApplicationContext(), ServReproductorError.class));
                            } else {

                                String datos = ObtenerDatos(codigo);
                                if (datos.equals("La Persona no esta Registrada")) {
                                    Mensaje(datos, 1);
                                    txtcaporal.setText("");
                                    txtcaporal.setContentDescription("");
                                    //startService(new Intent(getApplicationContext(), ServReproductorError.class));
                                } else {
                                    txtcaporal.setText(datos);
                                    txtcaporal.setContentDescription(codigo);
                                    startService(new Intent(getApplicationContext(), ServReproductor.class));
                                }
                            }
                        } else {
                            dni = codigo;


                            String estado= VerificarBloqueado(dni);
                            if(estado.equals("BLOQUEADO")){
                                Mensaje("COSECHADOR SE ENCUENTRA BLOQUEADO POR EL SUPERVISOR", 2);
                                startService(new Intent(getApplicationContext(), ServReproductorError.class));
                            }else{
                                if (dni.equals(txtcaporal.getContentDescription().toString())) {
                                    Mensaje("No puede agregar el Caporal Asignado", 1);
                                    startService(new Intent(getApplicationContext(), ServReproductorError.class));
                                } else {
                                    if (dni.equals(vg.get_dni())) {
                                        Mensaje("No puede agregarse así mismo como Cosechador", 1);
                                        startService(new Intent(getApplicationContext(), ServReproductorError.class));
                                    } else {
                                        String datos = ObtenerDatos(dni);
                                        if (datos.equals("La Persona no esta Registrada")) {
                                            Mensaje(datos, 1);
                                            //startService(new Intent(getApplicationContext(), ServReproductorError.class));
                                        } else {
                                            Agregar(dni, datos);
                                        }
                                    }
                                }
                            }

                        }
                    } else {
                        Mensaje("Por favor, escanea un DNI válido", 1);
                    }
                }
            }
        }
    }
}
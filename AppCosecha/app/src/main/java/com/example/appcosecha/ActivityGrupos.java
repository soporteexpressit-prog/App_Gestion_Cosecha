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
import android.database.sqlite.SQLiteException;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.format.DateFormat;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appcosecha.Adaptador.Consultar_DetalleDnis;
import com.example.appcosecha.Adaptador.Grupos.Consultar_Grupos_A;
import com.example.appcosecha.Bd.ConexionSQLiteHelper;
import com.example.appcosecha.Bd.utilidades.Utilidades;
import com.example.appcosecha.Modelos.DetalleDnisAgrupados;
import com.example.appcosecha.Modelos.Grupos;
import com.example.appcosecha.Modelos.Lotes;
import com.example.appcosecha.Modelos.Variedades;
import com.example.appcosecha.Servicios.ServReproductor;
import com.example.appcosecha.Servicios.ServReproductorError;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner;
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

import cn.pedant.SweetAlert.SweetAlertDialog;
import kotlin.contracts.Returns;

public class ActivityGrupos extends AppCompatActivity {
    private boolean allowManualInput;
    private static final int CODIGO_INTENT = 2;
    com.example.appcosecha.VariablesGlobales vg = com.example.appcosecha.VariablesGlobales.getInstance();
    RecyclerView recyclerview;
    ActionBar actionBar;
    Consultar_Grupos_A adapter;
    LinearLayout layout_progressbar;
    private ProgressBar progressBar;
    TextView lblregistro;
    int progress = 0;
    ConexionSQLiteHelper conn;
    int inicio = 0;
    Integer scan_grupo = 0;
    String selectcodlote = "";
    String selectvariedad = "";


    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grupos);
        conn = new ConexionSQLiteHelper(getApplicationContext(), vg.get_Bd(), null, 1);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        layout_progressbar = (LinearLayout) findViewById(R.id.layout_progressbar);
        progressBar = (ProgressBar) findViewById(R.id.progresbar);
        lblregistro = (TextView) findViewById(R.id.lblregistro);
        LinearLayoutManager layout = new LinearLayoutManager(this);
        layout.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerview = findViewById(R.id.contenedor_consultas);
        recyclerview.setHasFixedSize(true);
        recyclerview.setLayoutManager(layout);
        adapter = new Consultar_Grupos_A(this, Grupos.listado);
        recyclerview.setAdapter(adapter);
        inicio = 0;
        if (vg.get_mostrar_msm()) {
            Mensaje(vg.get_msm(), 0);
        }
        actionBar = getSupportActionBar();
        actionBar.setTitle(" Grupos ");
        actionBar.setIcon(R.drawable.file);
        actionBar.setDisplayUseLogoEnabled(true);
        actionBar.setDisplayShowHomeEnabled(true);
        ConsultarGrupos();
        adapter.setOnItemClickListener(data -> {
            if (VerificarAvance(data.get_codigo()) == 0) {
                ConsultarLotes();
                if (Lotes.listado.size() == 0) {
                    Mensaje("No se encontraron lotes asignados para este usuario", 1);
                } else {
                    RegGruposActivity.objlistlotes = Lotes.listado;
                    RegGruposActivity.fecha = data.get_fechahora();
                    RegGruposActivity.codlote = data.get_codlote();
                    RegGruposActivity.codgrupo = data.get_codigo();
                    RegGruposActivity.codcaporal = data.get_codcaporal();
                    RegGruposActivity.codvariedad = data.get_codvariedad();
                    Intent i = new Intent(this, RegGruposActivity.class);
                    startActivityForResult(i, 0);
                }
            } else {
                Mensaje("El grupo no puede ser editado debido a que ya tiene avance registrado.", 1);
            }
        });
        adapter.setOnItemClickListener2(data -> {
            VisorQRActivity.indice = 0;
            VisorQRActivity.titulo = "Compartir Grupo";
            VisorQRActivity.cadena = cargarDetalleGrupo(data.get_codigo(), data.get_codlote(), data.get_codvariedad(), data.get_codcaporal(), data.get_numpersonas(), data.get_estado());
            //VisorQRActivity.cadena=obtenerDatosConcatenados();
            Intent i = new Intent(this, VisorQRActivity.class);
            startActivityForResult(i, 0);
        });
        adapter.setOnItemClickListener3(data -> {
            if (VerificarAvance(data.get_codigo()) == 0) {
                eliminarGrupoPorCodigo(data.get_codigo());
                ConsultarGrupos();
            } else {
                Mensaje("El grupo no puede ser eliminado porque ya tiene avance registrado.", 1);
            }
        });
        adapter.setOnItemClickListener5(data -> {


            ConsultarLotes();
            if (Lotes.listado.size() == 0) {
                Mensaje("NO EXISTEN LOTES ASIGNADOS PARA ESTE USUARIO", 1);
            } else {
                Snackbar_Dubplicar_Lote(data);
            }
        });

        LinearLayout fabbtnnuevo = findViewById(R.id.fabbtnnuevo);
        LinearLayout fabbtnqr = findViewById(R.id.fabbtnqr);

        FloatingActionButton fabbtnnuevo1 = findViewById(R.id.fabbtnnuevo1);
        FloatingActionButton fabbtnqr1 = findViewById(R.id.fabbtnqr1);

        fabbtnnuevo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ConsultarLotes();
                if (Lotes.listado.size() == 0) {
                    Mensaje("NO EXISTEN LOTES ASIGNADOS PARA ESTE USUARIO", 1);
                } else {
                    RegGruposActivity.objlistlotes = Lotes.listado;
                    RegGruposActivity.codgrupo = 0;
                    Intent i = new Intent(ActivityGrupos.this, RegGruposActivity.class);
                    startActivityForResult(i, 0);
                }
            }
        });
        fabbtnqr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                scan_grupo = 1;
                Scan();
            }
        });
        fabbtnnuevo1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ConsultarLotes();
                if (Lotes.listado.size() == 0) {
                    Mensaje("NO EXISTEN LOTES ASIGNADOS PARA ESTE USUARIO", 1);
                } else {
                    RegGruposActivity.objlistlotes = Lotes.listado;
                    RegGruposActivity.codgrupo = 0;
                    Intent i = new Intent(ActivityGrupos.this, RegGruposActivity.class);
                    startActivityForResult(i, 0);
                }
            }
        });
        fabbtnqr1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                scan_grupo = 1;
                Scan();
            }
        });

    }

    private void Snackbar_Dubplicar_Lote(Grupos data) {

        final Snackbar snackbar = Snackbar.make(findViewById(android.R.id.content), "", Snackbar.LENGTH_LONG);
        View customSnackView = getLayoutInflater().inflate(R.layout.snackbar_duplicado, null);
        snackbar.getView().setBackgroundColor(Color.TRANSPARENT);
        Snackbar.SnackbarLayout snackbarLayout = (Snackbar.SnackbarLayout) snackbar.getView();
        snackbarLayout.setPadding(0, 0, 0, 0);
        Spinner cbxlote = customSnackView.findViewById(R.id.cbxlotes);
        Spinner cbxvariedad = customSnackView.findViewById(R.id.cbxvariedad);
        Button btnguardar = customSnackView.findViewById(R.id.btnagregar);
        Button btncancelar = customSnackView.findViewById(R.id.btncancelar);

        Cargar_Lotes(cbxlote);
        cbxlote.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                SeleccionarLote(position, cbxvariedad);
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
            snackbar.dismiss();
        });
        btnguardar.setOnClickListener(view -> {
            String registros = cargarDetalleGrupo(data.get_codigo(), selectcodlote, selectvariedad, data.get_codcaporal(), data.get_numpersonas(), data.get_estado());
            LeerQrGrupoRegistro(registros);
            snackbar.dismiss();
        });
        // add the custom snack bar layout to snackbar layout
        snackbarLayout.addView(customSnackView, 0);
        snackbar.setDuration(Snackbar.LENGTH_INDEFINITE);
        snackbar.show();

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

    private void ConsultarVariedades(String codlot, Spinner cbxvarie) {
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
            Cargar_Variedad(cbxvarie);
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

    void SeleccionarLote(int posicion, Spinner cbxvarie) {
        selectcodlote = Lotes.listado.get(posicion).getdescripcion();
        ConsultarVariedades(selectcodlote, cbxvarie);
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
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    String cargarDetalleGrupo(Integer idcodgrupo, String vcodlote, String vcodvariedad, String vcodcaporal, String vnumpersona, String vestado) {
        String jsonString = "";
        SQLiteDatabase db = conn.getReadableDatabase();

        JSONObject jsonObjectGrupo = new JSONObject();
        JSONArray jsonArrayDetalleGrupos = new JSONArray();
        JSONArray jsonArrayGrupos = new JSONArray();

        try {
            jsonObjectGrupo.put(Utilidades.V_CODLOTE_3, vcodlote);
            jsonObjectGrupo.put(Utilidades.V_CODVARIEDAD_3, vcodvariedad);
            jsonObjectGrupo.put(Utilidades.V_CODCAPORAL_3, vcodcaporal);
            jsonObjectGrupo.put(Utilidades.V_NUMPERSONAS_3, vnumpersona);
            jsonObjectGrupo.put(Utilidades.V_ESTADO_3, vestado);
            jsonObjectGrupo.put(Utilidades.V_IMEI, vg.get_imei());
        } catch (JSONException e) {
            Mensaje("Error: " + e.toString(), 2);
            throw new RuntimeException(e);
        }
        try {
            String[] projection = {Utilidades.V_DNI4, Utilidades.V_DATOS4};
            String selection = Utilidades.V_CODGRUPO4 + " = ?";
            String[] selectionArgs = {String.valueOf(idcodgrupo)};
            Cursor cursor = db.query(Utilidades.TABLA_DETALLE_GRUPOS, projection, selection, selectionArgs, null, null, null);
            while (cursor.moveToNext()) {
                JSONObject jsonObjectDetalleGrupo = new JSONObject();
                jsonObjectDetalleGrupo.put(Utilidades.V_DNI4, cursor.getString(0));
                jsonObjectDetalleGrupo.put(Utilidades.V_DATOS4, cursor.getString(1));
                jsonArrayDetalleGrupos.put(jsonObjectDetalleGrupo);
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
            jsonObjectGrupo.put("detalleGrupos", jsonArrayDetalleGrupos);
            jsonArrayGrupos.put(jsonObjectGrupo);
            JSONObject jsonFinal = new JSONObject();
            jsonFinal.put("grupos", jsonArrayGrupos);
            jsonString = jsonFinal.toString();
        } catch (JSONException e) {
            Mensaje("Error: " + e.toString(), 2);
            throw new RuntimeException(e);
        }
        return jsonString;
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
    public void ConsultarGrupos() {
        SQLiteDatabase db = conn.getReadableDatabase();
        try {
            recyclerview.setVisibility(View.GONE);
            layout_progressbar.setVisibility(View.VISIBLE);
            setProgressValue(progress);
            Grupos.listado.clear();

            String[] projection = {Utilidades.V_CODIGO_3, Utilidades.V_CODCAPORAL_3, Utilidades.V_FECHAHORA_3, Utilidades.V_CODLOTE_3, Utilidades.V_CODVARIEDAD_3, Utilidades.V_ESTADO_3, Utilidades.V_NUMPERSONAS_3};
            String selection = "SUBSTR(" + Utilidades.V_FECHAHORA_3 + ", 1, 10) = ? AND " + Utilidades.V_CODJABERO_3 + " = ?";
            String[] selectionArgs = {vg.obtenerFechaActual(), vg.get_dni()};
            Cursor cursor = db.query(Utilidades.TABLA_GRUPOS, projection, selection, selectionArgs, null, null, null);
            if (cursor.getCount() == 0) {
                if (inicio != 0) {
                    Mensaje("No existen Registros", 1);
                }
                lblregistro.setText("N° Registros : 0");
                RecyclerCargado();
                recyclerview.setVisibility(View.GONE);
                cursor.close();
            } else {
                Integer i = 0;
                while (cursor.moveToNext()) {
                    i++;
                    Grupos obj = new Grupos();
                    obj.set_codigo(cursor.getInt(cursor.getColumnIndex(Utilidades.V_CODIGO_3)));
                    obj.set_codcaporal(cursor.getString(cursor.getColumnIndex(Utilidades.V_CODCAPORAL_3)));
                    obj.set_fechahora(cursor.getString(cursor.getColumnIndex(Utilidades.V_FECHAHORA_3)));
                    obj.set_codlote(cursor.getString(cursor.getColumnIndex(Utilidades.V_CODLOTE_3)));
                    obj.set_codvariedad(cursor.getString(cursor.getColumnIndex(Utilidades.V_CODVARIEDAD_3)));
                    obj.set_numpersonas(cursor.getString(cursor.getColumnIndex(Utilidades.V_NUMPERSONAS_3)));
                    obj.set_estado(cursor.getString(cursor.getColumnIndex(Utilidades.V_ESTADO_3)));
                    Grupos.listado.add(obj);
                }
                cursor.close();
                RecyclerCargado();
                recyclerview.setVisibility(View.VISIBLE);
                lblregistro.setText("N° Registros : " + Grupos.listado.size());
            }
            inicio = 1;
            if (db.inTransaction()) {
                db.setTransactionSuccessful();
            }
        } catch (
                SQLException e) {
            e.printStackTrace();
            Mensaje("Error : " + e.toString(), 2);
        } finally {
            if (db.inTransaction()) {
                db.endTransaction();
            }
            db.close();
        }
    }

    private void ConsultarLotes() {
        SQLiteDatabase db = conn.getReadableDatabase();
        try {
            Lotes.listado.clear();
            String[] projection = {Utilidades.V_CODLOTE2};
            String selection = Utilidades.V_FECHA2 + " = ? AND " + Utilidades.V_DNI2 + " = ?";
            String[] selectionArgs = {vg.obtenerFechaActual(), vg.get_dni()};
            Cursor cursor = db.query(Utilidades.TABLA_PROGRAMACION, projection, selection, selectionArgs, null, null, null);
            while (cursor.moveToNext()) {
                Lotes obj = new Lotes(cursor.getString(cursor.getColumnIndexOrThrow(Utilidades.V_CODLOTE2)));
                Lotes.listado.add(obj);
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

    Integer VerificarAvance(Integer idgrupo) {
        Integer validar = 0;
        SQLiteDatabase db = conn.getReadableDatabase();
        try {
            String[] projection = {Utilidades.V_CODGRUPO5};
            String selection = Utilidades.V_CODGRUPO5 + " = ?";
            String[] selectionArgs = {String.valueOf(idgrupo)};
            Cursor cursor = db.query(Utilidades.TABLA_AVANCE, projection, selection, selectionArgs, null, null, null);

            while (cursor.moveToNext()) {
                validar = 1;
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
        return validar;
    }

    void eliminarGrupoPorCodigo(Integer codigoGrupo) {
        ConexionSQLiteHelper conn = new ConexionSQLiteHelper(this, vg.get_Bd(), null, 1);
        SQLiteDatabase db = null;
        try {
            db = conn.getWritableDatabase();
            db.beginTransaction();
            String selection = Utilidades.V_CODIGO_3 + " = ?";
            String[] selectionArgs = {String.valueOf(codigoGrupo)};
            db.delete(Utilidades.TABLA_GRUPOS, selection, selectionArgs);
            db.setTransactionSuccessful();
            Mensaje("Eliminado Correctamente", 0);
        } catch (SQLiteException e) {
            e.printStackTrace();
            Mensaje("Error al eliminar grupo: " + e.getMessage(), 2);
        } finally {
            if (db != null) {
                db.endTransaction();
                db.close();
            }
        }
    }

    Boolean ValidarDobleRegistrodeScaneoGrupo(String qr) throws JSONException {
        JSONObject jsonFinal = new JSONObject(qr);
        JSONArray jsonArrayGrupos = jsonFinal.getJSONArray("grupos");

        String codlote = "";
        String codvariedad = "";
        String codcaporal = "";
        String imei = "";
        for (int i = 0; i < jsonArrayGrupos.length(); i++) {
            JSONObject jsonObjectGrupo = jsonArrayGrupos.getJSONObject(i);
            codlote = jsonObjectGrupo.optString("codlote");
            codvariedad = jsonObjectGrupo.optString("codvariedad");
            codcaporal = jsonObjectGrupo.optString("codcaporal");
            imei = jsonObjectGrupo.optString("imei");
        }

        Boolean validar = false;
        SQLiteDatabase db = conn.getReadableDatabase();
        try {
            String[] projection = {Utilidades.V_CODIGO6};
            String selection = "SUBSTR(" + Utilidades.V_FECHAHORA_3 + ", 1, 10) = ? AND " + Utilidades.V_CODLOTE_3 + " = ? AND " + Utilidades.V_CODVARIEDAD_3 + " = ?  AND " + Utilidades.V_CODCAPORAL_3 + " = ? AND " + Utilidades.V_IMEI_RECEPTOR + " = ? ";
            String[] selectionArgs = {vg.obtenerFechaActual(), codlote, codvariedad, codcaporal, imei};
            Cursor cursor = db.query(Utilidades.TABLA_GRUPOS, projection, selection, selectionArgs, null, null, null);

            if (cursor.moveToFirst()) {
                validar = true;
            }

            cursor.close();
        } catch (SQLException e) {
            e.printStackTrace();
            Mensaje("Error: " + e.toString(), 2);
        } finally {
            db.close();
        }
        return validar;
    }

    void LeerQrGrupo(String qr) {
        try {
            JSONObject jsonFinal = new JSONObject(qr);

            if (jsonFinal.has("grupos")) {
                //  if (ValidarDobleRegistrodeScaneoGrupo(qr)) {
                //    Mensaje("El código del grupo compartido ya ha sido registrado previamente.", 1);
               // } else {

                    JSONArray jsonArrayGrupos = jsonFinal.getJSONArray("grupos");

                    for (int i = 0; i < jsonArrayGrupos.length(); i++) {
                        JSONObject jsonObjectGrupo = jsonArrayGrupos.getJSONObject(i);

                        String codLote = jsonObjectGrupo.optString("codlote");
                        String codVariedad = jsonObjectGrupo.optString("codvariedad");
                        String codCaporal = jsonObjectGrupo.optString("codcaporal");
                        String numPersonas = jsonObjectGrupo.optString("numpersonas");
                        String estado = jsonObjectGrupo.optString("estado");
                        String imei = jsonObjectGrupo.optString("imei");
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
                            values.put(Utilidades.V_IMEI_RECEPTOR, imei);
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
                                    db.insert(Utilidades.TABLA_DETALLE_GRUPOS, null, values2);
                                }
                            } else {
                                Mensaje("El campo Detalle no está presente en el código QR", 1);
                            }
                            if (db.inTransaction()) {
                                db.setTransactionSuccessful();
                            }
                            DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle.clear();
                            Mensaje("NUEVO GRUPO REGISTRADO CORRECTAMENTE", 0);
                        } catch (SQLException e) {
                            e.printStackTrace();
                            Mensaje("Error : " + e.toString(), 2);
                        } finally {
                            if (db.inTransaction()) {
                                db.endTransaction();
                            }
                            db.close();
                        }
                        ConsultarGrupos();
                    //}
                }
            } else {
                Mensaje("El campo Grupos no está presente en el código QR", 1);
            }
        } catch (JSONException e) {
            Mensaje(e.toString(), 1);
            e.printStackTrace();
        }

    }

    void LeerQrGrupoRegistro(String qr) {
        try {
            JSONObject jsonFinal = new JSONObject(qr);

            if (jsonFinal.has("grupos")) {
               // if (ValidarDobleRegistrodeScaneoGrupo(qr)) {
               //     Mensaje("El código del grupo compartido ya ha sido registrado previamente.", 1);
               // } else {

                    JSONArray jsonArrayGrupos = jsonFinal.getJSONArray("grupos");

                    for (int i = 0; i < jsonArrayGrupos.length(); i++) {
                        JSONObject jsonObjectGrupo = jsonArrayGrupos.getJSONObject(i);

                        String codLote = jsonObjectGrupo.optString("codlote");
                        String codVariedad = jsonObjectGrupo.optString("codvariedad");
                        String codCaporal = jsonObjectGrupo.optString("codcaporal");
                        String numPersonas = jsonObjectGrupo.optString("numpersonas");
                        String estado = jsonObjectGrupo.optString("estado");
                        String imei = jsonObjectGrupo.optString("imei");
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
                            values.put(Utilidades.V_IMEI_RECEPTOR, imei);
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
                                    db.insert(Utilidades.TABLA_DETALLE_GRUPOS, null, values2);
                                }
                            } else {
                                Mensaje("El campo Detalle no está presente en el código QR", 1);
                            }
                            if (db.inTransaction()) {
                                db.setTransactionSuccessful();
                            }
                            DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle.clear();
                            Mensaje("NUEVO GRUPO REGISTRADO CORRECTAMENTE", 0);
                        } catch (SQLException e) {
                            e.printStackTrace();
                            Mensaje("Error : " + e.toString(), 2);
                        } finally {
                            if (db.inTransaction()) {
                                db.endTransaction();
                            }
                            db.close();
                        }
                        ConsultarGrupos();
                    //}
                }
            } else {
                Mensaje("El campo Grupos no está presente en el código QR", 1);
            }
        } catch (JSONException e) {
            Mensaje(e.toString(), 1);
            e.printStackTrace();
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
                if (scan_grupo == 1) {
                    if (codigo.contains("grupo")) {
                        LeerQrGrupo(codigo);
                        scan_grupo = 0;
                    } else {
                        Mensaje("Por favor, escanea un código QR de grupo válido", 1);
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


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            String result = data.getStringExtra("codigo");
            if (result.contains("GUARDADO CORRECTAMENTE")) {
                Mensaje("Grupo Creado Correctamente", 0);
                ConsultarGrupos();
                return;
            }
            if (result.contains("cancelado")) {
                return;
            }
            if (result.contains("grupos")) {
                LeerQrGrupo(result);
                scan_grupo = 0;
            } else {
                Mensaje("Por favor, escanea un código QR de Grupo válido", 1);
            }
        /*
        new Handler().postDelayed(new Runnable() {
            public void run() {
                ConsultarGrupos();
            }
        }, 2000); //4000 millisegundos = 4 segundos, para ejecutar myMetodo().
         */
        }
    }

}
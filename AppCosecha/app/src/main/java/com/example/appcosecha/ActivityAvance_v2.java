package com.example.appcosecha;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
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

import com.example.appcosecha.Adaptador.Avance.Consultar_Avance_A;
import com.example.appcosecha.Bd.ConexionSQLiteHelper;
import com.example.appcosecha.Bd.utilidades.Utilidades;
import com.example.appcosecha.Modelos.Avance;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.Date;
import java.util.Objects;

import cn.pedant.SweetAlert.SweetAlertDialog;

public class ActivityAvance_v2 extends AppCompatActivity {
    VariablesGlobales vg = VariablesGlobales.getInstance();
    RecyclerView recyclerview;
    ActionBar actionBar;
    Consultar_Avance_A adapter;
    LinearLayout layout_progressbar;
    private ProgressBar progressBar;
    TextView lblregistro, lbljabas, lbljarras,txtfecha;
    ImageView imgfecha,imgbuscar;
    int progress = 0;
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
    LinearLayout fabbtnnuevo,fabbtnqr;
    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_avance_v2);
        vg.cargarPreferencias(this);  // Cargar preferencias al iniciar la actividad
        inicio = 0;
        conn = new ConexionSQLiteHelper(getApplicationContext(), vg.get_Bd(), null, 1);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        fabbtnnuevo = findViewById(R.id.fabbtnnuevo);
        fabbtnqr = findViewById(R.id.fabbtnqr);
        FloatingActionButton fabbtnnuevo1 = findViewById(R.id.fabbtnnuevo1);
        FloatingActionButton fabbtnqr1 = findViewById(R.id.fabbtnqr1);
        layout_progressbar = (LinearLayout) findViewById(R.id.layout_progressbar);
        progressBar = (ProgressBar) findViewById(R.id.progresbar);
        lblregistro = (TextView) findViewById(R.id.lblregistro);
        lbljabas = (TextView) findViewById(R.id.lbljabas);
        lbljarras = (TextView) findViewById(R.id.lbljarras);
        txtfecha = (TextView) findViewById(R.id.lblfecha);
        imgfecha= (ImageView) findViewById(R.id.imgfecha);
        imgbuscar=(ImageView) findViewById(R.id.imglupa);
        LinearLayoutManager layout = new LinearLayoutManager(this);
        layout.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerview = findViewById(R.id.contenedor_consultas);
        recyclerview.setHasFixedSize(true);
        recyclerview.setLayoutManager(layout);
        adapter = new Consultar_Avance_A(Avance.listado);
        recyclerview.setAdapter(adapter);
        imgbuscar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ConsultarAvance();
            }
        });

        if (vg.get_mostrar_msm()) {
            Mensaje(vg.get_msm(), 0);
        }

        actionBar = getSupportActionBar();
        actionBar.setTitle(" Avance de Cosechadores");
        actionBar.setIcon(R.drawable.file);
        actionBar.setDisplayUseLogoEnabled(true);
        actionBar.setDisplayShowHomeEnabled(true);

        Date d = new Date();
        CharSequence s = DateFormat.format("dd/MM/yyyy", d.getTime());
        CharSequence s2 = DateFormat.format("yyyy-MM-dd", d.getTime());
        selecfecha=s2.toString();
        txtfecha.setText(s);
        txtfecha.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ObtenerFecha();
            }
        });
        imgfecha.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ObtenerFecha();
            }
        });

        ConsultarAvance();


        fabbtnnuevo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(ActivityAvance_v2.this, RegAvanceActivity_v2.class);
                startActivityForResult(i, 0);
            }
        });

        fabbtnqr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String data=ObtenerAvanceCompartirPendiente();

                if(data.length()==20){
                    Mensaje("No existe Avance para Compartir",1);
                }else{
                    CompartirAvanceCosechadorActivity_v2.cadena =data ;
                    CompartirAvanceCosechadorActivity_v2.titulo="Compartir Avance";
                    CompartirAvanceCosechadorActivity_v2.indice=1;
                    Intent i = new Intent(ActivityAvance_v2.this, CompartirAvanceCosechadorActivity_v2.class);
                    startActivityForResult(i, 0);
                }
            }
        });

        fabbtnnuevo1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(ActivityAvance_v2.this, RegAvanceActivity_v2.class);
                startActivityForResult(i, 0);
            }
        });

        fabbtnqr1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String data=ObtenerAvanceCompartirPendiente();

                if(data.length()==20){
                    Mensaje("No existe Avance para Compartir",1);
                }else{
                    CompartirAvanceCosechadorActivity_v2.cadena =data ;
                    CompartirAvanceCosechadorActivity_v2.titulo="Compartir Avance";
                    CompartirAvanceCosechadorActivity_v2.indice=1;
                    Intent i = new Intent(ActivityAvance_v2.this, CompartirAvanceCosechadorActivity_v2.class);
                    startActivityForResult(i, 0);
                }
            }
        });
    }
    private void ObtenerFecha() {
        recogerFecha = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    final int mesActual = month + 1;
                    String diaFormateado = (dayOfMonth < 10) ? CERO + dayOfMonth : String
                            .valueOf(dayOfMonth);
                    String mesFormateado = (mesActual < 10) ? CERO + mesActual : String.valueOf(mesActual);
                    txtfecha.setText(diaFormateado + BARRA + mesFormateado + BARRA + year);
                    selecfecha=year+"-"+mesFormateado+"-"+diaFormateado;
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
    public void ConsultarAvance() {
        SQLiteDatabase db = conn.getReadableDatabase();
        Cursor cursor = null;

        try {
            recyclerview.setVisibility(View.GONE);
            layout_progressbar.setVisibility(View.VISIBLE);
            setProgressValue(progress);
            Avance.listado.clear();

            String[] projection = {
                    Utilidades.V_CODGRUPO5,
                    Utilidades.V_CODLOTE5,
                    Utilidades.V_CODCAPORAL5,
                    Utilidades.V_CODCOSECHADOR5,
                    Utilidades.V_DATOS_COSECHADOR5,
                    "SUM(" + Utilidades.V_CANTJARRAS_NACIONAL5 + ") AS total_jarras_nacionales",
                    "SUM(" + Utilidades.V_CANTJARRAS_EXPORT5 + ") AS total_jarras_exportacion",
                    "SUM(" + Utilidades.V_CANTJABAS_NACIONAL5 + ") AS total_jabas_nacionales",
                    "SUM(" + Utilidades.V_CANTJABAS_EXPORT5 + ") AS total_jabas_exportacion",
            };

            String selection = "SUBSTR(" + Utilidades.V_FECHAHORA5 + ", 1, 10) = ? AND " + Utilidades.V_CODJABERO5 + " = ?";
            String[] selectionArgs = {selecfecha, vg.get_dni()}; // Reemplaza getCurrentDate() por el método que obtiene la fecha actual

            String groupBy =
                    Utilidades.V_CODGRUPO5 + ", " +
                    Utilidades.V_CODLOTE5 + ", " +
                    Utilidades.V_CODCAPORAL5 + ", " +
                    Utilidades.V_CODCOSECHADOR5 + ", " +
                    Utilidades.V_DATOS_COSECHADOR5;

            cursor = db.query(Utilidades.TABLA_AVANCE, projection, selection, selectionArgs, groupBy, null, null);

            int cantjarras_nacional = 0;
            int cantjarras_export = 0;

            if (cursor.getCount() == 0) {
                if (inicio == 0) {

                } else {
                    Mensaje("NO EXISTEN REGISTROS", 1);
                }
                fabbtnqr.setVisibility(View.GONE);
                lblregistro.setText("N° Registros : 0");
                lbljabas.setText("0");
                lbljarras.setText("0");
                recyclerview.setVisibility(View.GONE);
            } else {
                fabbtnqr.setVisibility(View.VISIBLE);
                Integer i = 0;
                while (cursor.moveToNext()) {
                    Avance obj = new Avance();
                    //obj.set_codigo(cursor.getInt(cursor.getColumnIndex(Utilidades.V_CODIGO5)));
                    obj.set_codigo(0);
                    obj.set_codgrupo(cursor.getInt(cursor.getColumnIndex(Utilidades.V_CODGRUPO5)));
                    obj.set_codlote(cursor.getString(cursor.getColumnIndex(Utilidades.V_CODLOTE5)));
                    obj.set_codcaporal(cursor.getString(cursor.getColumnIndex(Utilidades.V_CODCAPORAL5)));
                    obj.set_dni(cursor.getString(cursor.getColumnIndex(Utilidades.V_CODCOSECHADOR5)));
                    obj.set_datos(cursor.getString(cursor.getColumnIndex(Utilidades.V_DATOS_COSECHADOR5)));
                    //obj.set_fechahora(cursor.getString(cursor.getColumnIndex(Utilidades.V_FECHAHORA5)));
                    obj.set_fechahora("");
                    //obj.set_estado(cursor.getString(cursor.getColumnIndex(Utilidades.V_ESTADO5)));
                    obj.set_estado("");
                    obj.set_cantnacional(cursor.getInt(cursor.getColumnIndex("total_jarras_nacionales")));
                    obj.set_cantexport(cursor.getInt(cursor.getColumnIndex("total_jarras_exportacion")));
                    obj.set_cantjabas_nacional(Double.parseDouble(cursor.getString(cursor.getColumnIndex("total_jabas_nacionales"))));
                    obj.set_cantjabas_export(Double.parseDouble(cursor.getString(cursor.getColumnIndex("total_jabas_exportacion"))));
                    //obj.set_migrado(cursor.getInt(cursor.getColumnIndex(Utilidades.V_MIGRACION)));
                    obj.set_migrado(0);

                    cantjarras_nacional += cursor.getInt(cursor.getColumnIndex("total_jarras_nacionales"));
                    cantjarras_export += cursor.getInt(cursor.getColumnIndex("total_jarras_exportacion"));
                    obj.set_indice(i);
                    i++;
                    Avance.listado.add(obj);
                }
                recyclerview.setVisibility(View.VISIBLE);
                lblregistro.setText("N° Registros : " + Avance.listado.size());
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
    String ObtenerAvanceCompartirPendiente() {
        String jsonString = "";
        SQLiteDatabase db = conn.getReadableDatabase();

        JSONArray jsonArrayCabecera = new JSONArray();
        try {
            String[] projection = {Utilidades.V_FECHAHORA5, Utilidades.V_CODJABERO5,Utilidades.V_IMEI,Utilidades.V_CANTJARRAS_EXPORT5,Utilidades.V_CANTJARRAS_NACIONAL5};
            String selection =   "SUBSTR(" + Utilidades.V_FECHAHORA5 + ", 1, 10) = ? AND " + Utilidades.V_ESTADO5 + " = ?";
            String[] selectionArgs = {vg.obtenerFechaActual(),"P"};
            Cursor cursor = db.query(Utilidades.TABLA_AVANCE, projection, selection, selectionArgs, null, null, null);
            while (cursor.moveToNext()) {
                JSONObject jsonObjectDetalle = new JSONObject();
                jsonObjectDetalle.put(Utilidades.V_FECHAHORA5, cursor.getString(0));
                jsonObjectDetalle.put(Utilidades.V_CODJABERO5, cursor.getString(1));
                jsonObjectDetalle.put(Utilidades.V_IMEI, cursor.getString(2));
                jsonObjectDetalle.put(Utilidades.V_CANTJARRAS_EXPORT5, cursor.getString(3));
                jsonObjectDetalle.put(Utilidades.V_CANTJARRAS_NACIONAL5, cursor.getString(4));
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
            jsonFinal.put("avance_jabero", jsonArrayCabecera);
            jsonString = jsonFinal.toString();
        } catch (JSONException e) {
            Mensaje("Error: " + e.toString(), 2);
            throw new RuntimeException(e);
        }
        return jsonString;
    }

    void ValidarAvanceCompartirPendiente() {
        SQLiteDatabase db = conn.getReadableDatabase();
        try {
            String[] projection = {Utilidades.V_FECHAHORA5, Utilidades.V_CODJABERO5,Utilidades.V_IMEI,Utilidades.V_CANTJARRAS_EXPORT5,Utilidades.V_CANTJARRAS_NACIONAL5};
            String selection =   "SUBSTR(" + Utilidades.V_FECHAHORA5 + ", 1, 10) = ? AND " + Utilidades.V_ESTADO5 + " = ?";
            String[] selectionArgs = {vg.obtenerFechaActual(),"P"};
            Cursor cursor = db.query(Utilidades.TABLA_AVANCE, projection, selection, selectionArgs, null, null, null);
            if(cursor.getCount()==0){
                fabbtnqr.setVisibility(View.GONE);
            }else{
                fabbtnqr.setVisibility(View.VISIBLE);
            }
            cursor.close();
            if (db.inTransaction()) {
                db.setTransactionSuccessful();
            }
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


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 0 && resultCode == Activity.RESULT_OK) {
            String result = data.getStringExtra("codigo");
            if (!result.equals("cancelado")) {
                Mensaje(result, 0);
            }
            ConsultarAvance();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        ValidarAvanceCompartirPendiente();

    }

    @Override
    protected void onPause() {
        super.onPause();
        vg.guardarPreferencias(this);  // Guardar preferencias antes de pausar la actividad
    }
}
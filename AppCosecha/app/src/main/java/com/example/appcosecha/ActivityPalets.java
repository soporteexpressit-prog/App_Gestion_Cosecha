package com.example.appcosecha;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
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

import com.android.volley.Request;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.appcosecha.Adaptador.Avance.Consultar_PaletconFormato_A;
import com.example.appcosecha.Bd.ConexionSQLiteHelper;
import com.example.appcosecha.Modelos.ReportePaletconFormato;
import com.example.appcosecha.Modelos.ReporteUltSincronizacion;
import com.example.appcosecha.Servicios.QueueUtils;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.Date;
import java.util.Objects;

import cn.pedant.SweetAlert.SweetAlertDialog;

public class ActivityPalets extends AppCompatActivity {
    VariablesGlobales vg = VariablesGlobales.getInstance();
    RecyclerView recyclerview;
    ActionBar actionBar;
    Consultar_PaletconFormato_A adapter;
    LinearLayout layout_progressbar;
    private ProgressBar progressBar;
    TextView lblregistro, txtfecha;
    ImageView imgfecha, imgbuscar;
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
    LinearLayout fabbtnnuevo;

    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_palets);
        vg.cargarPreferencias(this);  // Cargar preferencias al iniciar la actividad

        inicio = 0;
        conn = new ConexionSQLiteHelper(getApplicationContext(), vg.get_Bd(), null, 1);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        fabbtnnuevo = findViewById(R.id.fabbtnnuevo);
        FloatingActionButton fabbtnnuevo1 = findViewById(R.id.fabbtnnuevo1);
        layout_progressbar = (LinearLayout) findViewById(R.id.layout_progressbar);
        progressBar = (ProgressBar) findViewById(R.id.progresbar);
        lblregistro = (TextView) findViewById(R.id.lblregistros);
        txtfecha = (TextView) findViewById(R.id.lblfecha);
        imgfecha = (ImageView) findViewById(R.id.imgfecha);
        imgbuscar = (ImageView) findViewById(R.id.imglupa);
        LinearLayoutManager layout = new LinearLayoutManager(this);
        layout.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerview = findViewById(R.id.contenedor_consultas);
        recyclerview.setHasFixedSize(true);
        recyclerview.setLayoutManager(layout);
        adapter = new Consultar_PaletconFormato_A(ReportePaletconFormato.listado);
        recyclerview.setAdapter(adapter);
        imgbuscar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ConsultarPalet();
            }
        });

        if (vg.get_mostrar_msm()) {
            Mensaje(vg.get_msm(), 0);
        }

        actionBar = getSupportActionBar();
        actionBar.setTitle(" Lista de Palets");
        actionBar.setIcon(R.drawable.file);
        actionBar.setDisplayUseLogoEnabled(true);
        actionBar.setDisplayShowHomeEnabled(true);

        Date d = new Date();
        CharSequence s = DateFormat.format("dd/MM/yyyy", d.getTime());
        CharSequence s2 = DateFormat.format("yyyy-MM-dd", d.getTime());
        selecfecha = s2.toString();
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

        ConsultarPalet();


        fabbtnnuevo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(ActivityPalets.this, Reg_Palet_Activity.class);
                startActivityForResult(i, 0);
            }
        });


        fabbtnnuevo1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(ActivityPalets.this, Reg_Palet_Activity.class);
                startActivityForResult(i, 0);
            }
        });

    }

    public void ConsultarPalet() {
        vg.VerificarIp(getApplicationContext());
        ReportePaletconFormato.listado.clear();
        progressBar.setVisibility(View.VISIBLE);
        recyclerview.setVisibility(View.GONE);
        layout_progressbar.setVisibility(View.VISIBLE);
        setProgressValue(progress);

        QueueUtils.QueueObject o;
        o = QueueUtils.getInstance(this);
        JSONObject params = new JSONObject();
        ReporteUltSincronizacion.listado.clear();

        try {
            params.put("fecha", selecfecha);
            params.put("datos", vg.get_dni());

        } catch (JSONException e) {
            e.printStackTrace();
        }

        String url = vg.get_api() + "AppCultivo/ConsultarPaletconFormato";
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, params,
                response -> {
                    if (response.has("Result")) {
                        try {
                            JSONArray objPersonal = response.getJSONObject("Result").getJSONArray("objControlPaletconFormato_co_aa");
                            for (int i = 0; i < objPersonal.length(); i++) {
                                JSONObject objj = objPersonal.getJSONObject(i);

                                ReportePaletconFormato obj = new ReportePaletconFormato();
                                obj.set_codpalet(objj.getString("codpalet"));
                                obj.set_cliente(objj.getString("cliente"));
                                obj.set_formato(objj.getString("formato"));
                                obj.set_pesonetocaja(objj.getString("pesonetocaja"));
                                obj.set_numcajas(objj.getString("numcajas"));
                                obj.set_totalpesoneto(objj.getString("totalpesoneto"));
                                ReportePaletconFormato.listado.add(obj);

                            }

                            lblregistro.setText( ReporteUltSincronizacion.listado.size()+"");


                            if (ReporteUltSincronizacion.listado.size() == 0) {
                                Mensaje("No existen Registros", 1);
                            }
                            recyclerview.setVisibility(View.VISIBLE);
                            RecyclerCargado();
                        } catch (JSONException e) {
                            e.printStackTrace();
                            //Mensaje("Error al Sincronizar", 1);
                            Mensaje("Sin Conexión a Internet", 1);
                        }

                        progressBar.setProgress(100);
                        progressBar.setVisibility(View.GONE);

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
                progressBar.setProgress(100);
                progressBar.setVisibility(View.GONE);
            }
        });

        o.addToRequestQueue(jsonObjectRequest);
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

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 0 && resultCode == Activity.RESULT_OK) {
            String result = data.getStringExtra("codigo");
            if (!result.equals("cancelado")) {
                Mensaje(result, 0);
            }
            ConsultarPalet();
        /*
        new Handler().postDelayed(new Runnable() {
            public void run() {
                ConsultarAvance();
            }
        }, 2000); //4000 millisegundos = 4 segundos, para ejecutar myMetodo().
         */
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
    }

    @Override
    protected void onPause() {
        super.onPause();
        vg.guardarPreferencias(this);  // Guardar preferencias antes de pausar la actividad
    }

}
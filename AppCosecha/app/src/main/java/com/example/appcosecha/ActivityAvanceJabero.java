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
import com.example.appcosecha.Adaptador.Consultar_GuiasPendientesGenerar_A;
import com.example.appcosecha.Bd.ConexionSQLiteHelper;
import com.example.appcosecha.Modelos.GuiasPendientesGenerar;
import com.example.appcosecha.Modelos.LotesGuiasPendientes;
import com.example.appcosecha.Servicios.QueueUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.Date;
import java.util.Objects;

import cn.pedant.SweetAlert.SweetAlertDialog;

public class ActivityAvanceJabero extends AppCompatActivity {
    VariablesGlobales vg = VariablesGlobales.getInstance();
    RecyclerView recyclerview;
    ActionBar actionBar;
    Consultar_GuiasPendientesGenerar_A adapter;
    LinearLayout layout_progressbar;
    private ProgressBar progressBar;
    TextView lbljarras, lbljabas, txtfecha;
    ImageView imgfecha, imgbuscar;
    int progress = 0;
    ConexionSQLiteHelper conn;
    int total_p = 0;
    private static final String CERO = "0";
    private static final String BARRA = "/";
    private static String selecfecha = "";
    public final Calendar c = Calendar.getInstance();
    final int mes = c.get(Calendar.MONTH);
    final int dia = c.get(Calendar.DAY_OF_MONTH);
    final int anio = c.get(Calendar.YEAR);
    DatePickerDialog recogerFecha;
    private boolean isFirstLoad = true; // Bandera para controlar la primera carga de datos


    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_avance_jabero);
        conn = new ConexionSQLiteHelper(getApplicationContext(), vg.get_Bd(), null, 1);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        layout_progressbar = findViewById(R.id.layout_progressbar);
        progressBar = findViewById(R.id.progresbar);

        lbljarras = findViewById(R.id.lbljarras);
        lbljabas = findViewById(R.id.lbljabas);
        txtfecha = findViewById(R.id.lblfecha);
        imgfecha = findViewById(R.id.imgfecha);
        imgbuscar = findViewById(R.id.imglupa);
        LinearLayoutManager layout = new LinearLayoutManager(this);
        layout.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerview = findViewById(R.id.contenedor_consultas);
        recyclerview.setHasFixedSize(true);
        recyclerview.setLayoutManager(layout);
        adapter = new Consultar_GuiasPendientesGenerar_A(GuiasPendientesGenerar.listado);
        recyclerview.setAdapter(adapter);

        imgbuscar.setOnClickListener(view -> ConsultarGuiasPendientes(true));

        if (vg.get_mostrar_msm()) {
            Mensaje(vg.get_msm(), 0);
        }

        actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle("Guias Pendientes");
            actionBar.setIcon(R.drawable.file);
            actionBar.setDisplayUseLogoEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
        }

        Date d = new Date();
        CharSequence s = DateFormat.format("dd/MM/yyyy", d.getTime());
        CharSequence s2 = DateFormat.format("yyyy-MM-dd", d.getTime());
        selecfecha = s2.toString();
        txtfecha.setText(s);

        txtfecha.setOnClickListener(view -> ObtenerFecha());
        imgfecha.setOnClickListener(view -> ObtenerFecha());

        adapter.setOnItemClickListener(data -> {
            CompartirAvanceAcopiadorActivity.jarras = data.get_totaljarras();
            CompartirAvanceAcopiadorActivity.jabas = data.get_totaljabas();
            CompartirAvanceAcopiadorActivity.fundo = data.get_fundo();
            CompartirAvanceAcopiadorActivity.categoria = data.get_categoria();
            CompartirAvanceAcopiadorActivity.variedad = data.get_variedad();
            Intent i = new Intent(this, CompartirAvanceAcopiadorActivity.class);
            startActivityForResult(i, 0);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();

        // Si es la primera vez que se carga la actividad, consulta los datos.
        if (isFirstLoad) {
            ConsultarGuiasPendientes(false);
            isFirstLoad = false; // Marcar como cargado
        }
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

    public void ConsultarGuiasPendientes(boolean forceRefresh) {
        if (!forceRefresh && !isFirstLoad) {
            // Si no es una actualización forzada y ya se ha cargado una vez, no hacer nada
            return;
        }

        vg.VerificarIp(getApplicationContext());
        progressBar.setVisibility(View.VISIBLE);
        recyclerview.setVisibility(View.GONE);
        layout_progressbar.setVisibility(View.VISIBLE);
        setProgressValue(progress);
        total_p = 0;

        QueueUtils.QueueObject o = QueueUtils.getInstance(this);
        JSONObject params = new JSONObject();

        // Limpiar las listas antes de agregar nuevos registros
        GuiasPendientesGenerar.listado.clear();
        LotesGuiasPendientes.listado.clear();
        LotesGuiasPendientes.Detalle_CholocalesGuias_obj.listado_detalle.clear();

        try {
            params.put("fecha", selecfecha);
            params.put("datos", vg.get_dni());
        } catch (JSONException e) {
            e.printStackTrace();
        }

        String url = vg.get_api() + "AppCultivo/ListarGuiasPendientesGenerar";
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, params,
                response -> {
                    if (response.has("Result")) {
                        try {
                            int total_c = 0;

                            // Procesar los objetos GuiasPendientes
                            JSONArray objListaGuiasPendientes_co_aa = response.getJSONObject("Result").getJSONArray("objListaGuiasPendientes_co_aa");
                            for (int i = 0; i < objListaGuiasPendientes_co_aa.length(); i++) {
                                JSONObject objj = objListaGuiasPendientes_co_aa.getJSONObject(i);

                                GuiasPendientesGenerar obj = new GuiasPendientesGenerar();
                                obj.set_fundo(objj.getString("fundo"));
                                obj.set_categoria(objj.getString("categoria"));
                                obj.set_variedad(objj.getString("variedad"));
                                obj.set_cultivo(objj.getString("cultivo"));
                                obj.set_totaljarras(objj.getInt("total_jarras"));
                                obj.set_totaljabas(objj.getInt("total_jabas"));

                                total_p += objj.getInt("total_jarras");
                                total_c += objj.getInt("total_jabas");

                                GuiasPendientesGenerar.listado.add(obj);
                            }

                            // Procesar los objetos LotesGuiasPendientes
                            JSONArray objListaLotesGuiasPendientes_co_aa = response.getJSONObject("Result").getJSONArray("objListaLotesGuiasPendientes_co_aa");
                            for (int i = 0; i < objListaLotesGuiasPendientes_co_aa.length(); i++) {
                                JSONObject objj = objListaLotesGuiasPendientes_co_aa.getJSONObject(i);
                                LotesGuiasPendientes obj = new LotesGuiasPendientes();
                                obj.set_lote(objj.getString("codlote"));
                                obj.set_variedad(objj.getString("variedad"));
                                obj.set_categoria(objj.getString("categoria"));

                                LotesGuiasPendientes.listado.add(obj);
                            }

                            // Procesar los objetos Detalle_CholocalesGuias_obj
                            JSONArray objListaCholocalesGuiasPendientes_co_aa = response.getJSONObject("Result").getJSONArray("objListaCholocalesGuiasPendientes_co_aa");
                            for (int i = 0; i < objListaCholocalesGuiasPendientes_co_aa.length(); i++) {
                                JSONObject objj = objListaCholocalesGuiasPendientes_co_aa.getJSONObject(i);
                                LotesGuiasPendientes.Detalle_CholocalesGuias_obj obj = new LotesGuiasPendientes.Detalle_CholocalesGuias_obj();
                                obj.set_cholocal(objj.getString("cholocal"));
                                obj.set_variedad(objj.getString("variedad"));
                                obj.set_categoria(objj.getString("categoria"));

                                LotesGuiasPendientes.Detalle_CholocalesGuias_obj.listado_detalle.add(obj);
                            }

                            // Actualizar las etiquetas con los totales
                            lbljarras.setText("Total Jarras : " + total_p);
                            lbljabas.setText("Total Jabas : " + total_c);

                            if (GuiasPendientesGenerar.listado.size() == 0) {
                                Mensaje("No existen Registros", 1);
                            }

                            recyclerview.setVisibility(View.VISIBLE);
                            RecyclerCargado();
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Mensaje("Sin Conexión a Internet", 1);
                        }

                        progressBar.setProgress(100);
                        progressBar.setVisibility(View.GONE);
                    }
                },
                error -> {
                    Mensaje("Sin Conexión a Internet", 1);
                    progressBar.setProgress(100);
                    progressBar.setVisibility(View.GONE);
                }
        );

        // Configurar la política de reintento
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
                Mensaje("Sin Conexión a Internet", 1);
                progressBar.setProgress(100);
                progressBar.setVisibility(View.GONE);
            }
        });

        // Agregar la solicitud a la cola de solicitudes
        o.addToRequestQueue(jsonObjectRequest);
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
            ConsultarGuiasPendientes(true);
        }
    }
}

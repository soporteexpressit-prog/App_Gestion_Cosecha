package com.example.appcosecha;

import static android.R.layout.simple_spinner_dropdown_item;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.appcosecha.Adaptador.Consultar_DetalleLotesGuias;
import com.example.appcosecha.Adaptador.Consultar_ListaPaletMateriaPrima;
import com.example.appcosecha.Bd.ConexionSQLiteHelper;
import com.example.appcosecha.Bd.utilidades.Utilidades;
import com.example.appcosecha.Modelos.ClientesFormatoPacking;
import com.example.appcosecha.Modelos.DetalleUnidadesAvance;
import com.example.appcosecha.Modelos.FormatoPacking;
import com.example.appcosecha.Modelos.Lotes;
import com.example.appcosecha.Modelos.LotesGuiasPendientes;
import com.example.appcosecha.Modelos.PaletMateriaPrima;
import com.example.appcosecha.Modelos.Variedades;
import com.example.appcosecha.Servicios.QueueUtils;
import com.example.appcosecha.Servicios.ServReproductor;
import com.example.appcosecha.Servicios.ServReproductorError;
import com.google.android.gms.common.api.Api;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner;
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import cn.pedant.SweetAlert.SweetAlertDialog;
import android.content.pm.ActivityInfo;

public class Reg_Palet_Activity extends AppCompatActivity {
    VariablesGlobales vg = VariablesGlobales.getInstance();
    public static String titulo = "";
    Button btnguardar, btncancelar;
    ConexionSQLiteHelper conn;
    EditText txtcantcajas;
    TextView txtpesocajaformato,lblpeso_palet;
    private ProgressBar progressBar;
    String selectcliente, selectformato, selectpeso, selectcodformato;
    Spinner cbxcliente, cbxformato;
    int progress = 0;
    Consultar_ListaPaletMateriaPrima adapter;
    RecyclerView recyclerview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reg_palet);
        // Bloquear orientación en modo vertical
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        vg.cargarPreferencias(this);  // Cargar las preferencias guardadas
        conn = new ConexionSQLiteHelper(getApplicationContext(), vg.get_Bd(), null, 1);
        ConsultarClientesPacking();
        progressBar = findViewById(R.id.progresbar);
        btnguardar = findViewById(R.id.btnguardar);
        btncancelar = findViewById(R.id.btncancelar);
        txtcantcajas = findViewById(R.id.txtcantcajas);
        txtpesocajaformato = findViewById(R.id.txtpesocajaformato);
        cbxcliente = findViewById(R.id.cbxcliente);
        cbxformato = findViewById(R.id.cbxformato);
        lblpeso_palet= findViewById(R.id.lblpeso_palet);
        this.setTitle(titulo);
        this.setTitle("Nuevo Palet");
        Cargar_Clientes(cbxcliente);


        LinearLayoutManager layout = new LinearLayoutManager(this);
        layout.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerview = findViewById(R.id.contenedor_dnis);
        recyclerview.setHasFixedSize(true);
        recyclerview.setLayoutManager(layout);
        ListarPaletMateriaPrima();
        adapter = new Consultar_ListaPaletMateriaPrima(PaletMateriaPrima.listado);
        recyclerview.setAdapter(adapter);


        cbxcliente.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                SeleccionarCliente(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        cbxformato.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                SeleccionarFormato(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btnguardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Código para mostrar el diálogo de opción "Sí" o "No"
                SweetAlertDialog dialog = new SweetAlertDialog(Reg_Palet_Activity.this, SweetAlertDialog.WARNING_TYPE);
                dialog.setTitleText("Confirmación");
                dialog.setContentText("¿Estás seguro de Registrar el Nuevo Palet?");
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
                        GuardarPalet();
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

        adapter.setOnItemClickListener(data -> {

                //Mensaje("Eliminada Correctamente", 0);

            adapter.notifyDataSetChanged();
        });
        adapter.setOnItemClickListener2(data -> {
            adapter.notifyDataSetChanged();
        });




        txtcantcajas.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                // No necesitas hacer nada aquí
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                // No necesitas hacer nada aquí
            }

            @Override
            public void afterTextChanged(Editable editable) {
                // Validar si el texto ingresado es un número mayor a 0
                String inputText = editable.toString();
                if (!inputText.isEmpty()) {
                    try {
                        int number = Integer.parseInt(inputText);
                        if (number <= 0) {
                            // Muestra un mensaje de error o proporciona retroalimentación al usuario
                            // Por ejemplo: txtcantcajas.setError("Debe ser mayor a 0");
                        } else {
                            // El número es válido, realiza el cálculo
                            double t = number * Double.parseDouble(selectpeso);
                            // Formatea el resultado si es necesario y establece el texto en lblpeso_palet
                            lblpeso_palet.setText("Total Peso Palet : "+String.format("%.2f", t));
                        }
                    } catch (NumberFormatException e) {
                        // El texto ingresado no es un número válido
                        // Puedes mostrar un mensaje de error o manejarlo de otra manera
                    }
                } else {
                    // El campo está vacío, puedes manejarlo según tus necesidades
                    lblpeso_palet.setText("Total Peso Palet : 0.00");
                }
            }
        });

    }

    private void ConsultarClientesPacking() {
        SQLiteDatabase db = conn.getReadableDatabase();
        try {
            ClientesFormatoPacking.listado.clear();
            Set<String> clientesSet = new HashSet<>(); // Usamos un conjunto para evitar duplicados

            String[] projection = {Utilidades.V_CLIENTE13};
            Cursor cursor = db.query(Utilidades.TABLA_FORMATOPACKING, projection, null, null, null, null, null);

            while (cursor.moveToNext()) {
                String cliente = cursor.getString(cursor.getColumnIndexOrThrow(Utilidades.V_CLIENTE13));

                // Verificamos si el cliente ya existe en el conjunto antes de agregarlo
                if (!clientesSet.contains(cliente)) {
                    ClientesFormatoPacking obj = new ClientesFormatoPacking(cliente);
                    ClientesFormatoPacking.listado.add(obj);

                    // Agregamos el cliente al conjunto para evitar duplicados
                    clientesSet.add(cliente);
                }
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

    void SeleccionarCliente(int posicion) {
        selectcliente = ClientesFormatoPacking.listado.get(posicion).getdescripcion();
        ConsultarFormatoPacking(selectcliente, cbxformato);
    }

    private void ConsultarFormatoPacking(String cliente, Spinner cbxformato) {
        SQLiteDatabase db = conn.getReadableDatabase();
        try {
            FormatoPacking.listado.clear();
            String[] projection = {Utilidades.V_COD13, Utilidades.V_FORMATO13, Utilidades.V_PESO13};
            String selection = Utilidades.V_CLIENTE13 + " = ?";
            String[] selectionArgs = {cliente};
            Cursor cursor = db.query(Utilidades.TABLA_FORMATOPACKING, projection, selection, selectionArgs, null, null, null);
            while (cursor.moveToNext()) {
                FormatoPacking obj = new FormatoPacking(
                        cursor.getString(cursor.getColumnIndexOrThrow(Utilidades.V_COD13)),
                        cursor.getString(cursor.getColumnIndexOrThrow(Utilidades.V_FORMATO13)),
                        cursor.getString(cursor.getColumnIndexOrThrow(Utilidades.V_PESO13))
                );
                FormatoPacking.listado.add(obj);
            }
            if (db.inTransaction()) {
                db.setTransactionSuccessful();
            }
            cursor.close();
            Cargar_Formatos(cbxformato);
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

    void Cargar_Clientes(Spinner combo) {
        try {
            ArrayAdapter<ClientesFormatoPacking> arrayAdapter;
            arrayAdapter = new ArrayAdapter<ClientesFormatoPacking>(this, simple_spinner_dropdown_item, ClientesFormatoPacking.getListado());
            combo.setAdapter(arrayAdapter);
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    void Cargar_Formatos(Spinner combo) {
        try {
            ArrayAdapter<FormatoPacking> arrayAdapter;
            arrayAdapter = new ArrayAdapter<FormatoPacking>(this, simple_spinner_dropdown_item, FormatoPacking.getListado());
            combo.setAdapter(arrayAdapter);
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    void SeleccionarFormato(int posicion) {
        selectformato = FormatoPacking.listado.get(posicion).getcliente();
        selectpeso = FormatoPacking.listado.get(posicion).getpeso();
        selectcodformato = FormatoPacking.listado.get(posicion).getcodigo();
        txtpesocajaformato.setText(selectpeso);

        String inputText = txtcantcajas.getText().toString();
        if (!inputText.isEmpty()) {
            try {
                int number = Integer.parseInt(inputText);
                if (number <= 0) {
                    // Muestra un mensaje de error o proporciona retroalimentación al usuario
                    // Por ejemplo: txtcantcajas.setError("Debe ser mayor a 0");
                } else {
                    // El número es válido, realiza el cálculo
                    double t = number * Double.parseDouble(selectpeso);
                    // Formatea el resultado si es necesario y establece el texto en lblpeso_palet
                    lblpeso_palet.setText("Total Peso Palet : "+String.format("%.2f", t));
                }
            } catch (NumberFormatException e) {
                // El texto ingresado no es un número válido
                // Puedes mostrar un mensaje de error o manejarlo de otra manera
            }
        } else {
            // El campo está vacío, puedes manejarlo según tus necesidades
            lblpeso_palet.setText("Total Peso Palet : 0.00");
        }
    }

    public void ListarPaletMateriaPrima() {
        vg.VerificarIp(getApplicationContext());
        QueueUtils.QueueObject o;
        o = QueueUtils.getInstance(this);
        JSONObject params = new JSONObject();
        PaletMateriaPrima.listado.clear();
        String url = vg.get_api() + "AppCultivo/ListarPaletsLanzadoMateria";

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, params, response -> {
            if (response.has("Result")) {
                JSONArray objlresult = null;
                try {
                    objlresult = response.getJSONObject("Result").getJSONArray("objListaPalet_Materia_Prima_co_aa");

                    for (int i = 0; i < objlresult.length(); i++) {
                        JSONObject obj = objlresult.getJSONObject(i);
                        PaletMateriaPrima objdet = new PaletMateriaPrima();
                        objdet.set_codigo(obj.getString("codpalet"));
                        objdet.set_variedad(obj.getString("variedad"));
                        objdet.set_cliente(obj.getString("cliente"));
                        objdet.set_estado("ABIERTO");
                        PaletMateriaPrima.listado.add(objdet);
                    }
                    adapter.notifyDataSetChanged();
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }

            }
        }, e -> {
            Mensaje("Sin Conexión a Internet", 1);
        }) {

        };

        o.addToRequestQueue(jsonObjectRequest);

    }


    @SuppressLint("Range")
    private String obtenerDatosConcatenados() {
        StringBuilder concatenado = new StringBuilder("");

        ArrayList<PaletMateriaPrima> listaDetalles = PaletMateriaPrima.getListado();

        for (int i = 0; i < listaDetalles.size(); i++) {
            PaletMateriaPrima detalle = listaDetalles.get(i);
            String codigo = detalle.get_codigo();
            String estado = detalle.get_estado() + "";

            // Construir el registro concatenado
            String registro_1 = codigo + " + " + estado;

            // Agregar coma solo si no es el último registro
            if (i < listaDetalles.size() - 1) {
                registro_1 += ",";
            }

            concatenado.append(registro_1).append("\n");
        }

        return concatenado.toString();
    }


    public void GuardarPalet() {
        vg.VerificarIp(getApplicationContext());
        String palet = obtenerDatosConcatenados();
        if (palet.length() == 0) {
            Mensaje("No ha ingresado ningún Palet", 1);
            return;
        }
        // Verificar la conexión a Internet
        if (!isInternetAvailable()) {
            Mensaje("Sin Conexión a Internet", 1);
            return;
        }
        progressBar.setVisibility(View.VISIBLE);
        setProgressValue(progress);
        QueueUtils.QueueObject o;
        o = QueueUtils.getInstance(this);
        JSONObject params = new JSONObject();

        try {
            params.put("dniuser", vg.get_dni());
            params.put("codformato",selectcodformato);
            params.put("cantcajas", txtcantcajas.getText().toString());
            params.put("palets", palet.replace(" ", ""));

        } catch (JSONException e) {
            e.printStackTrace();
        }

        String url = vg.get_api() + "AppCultivo/RegistrarNuevoPalet";
        @SuppressLint("ResourceAsColor") JsonObjectRequest jsonObjectRequest = new JsonObjectRequest
                (Request.Method.POST, url, params, response -> {
                    if (response.has("Result")) {

                        JSONArray list = null;
                        try {
                            list = response.getJSONArray("Result");

                            JSONObject objcabecera = new JSONObject(list.get(0).toString());

                            if (objcabecera.getString("msj").equals("GUARDADO CORRECTAMENTE")) {
                                PaletMateriaPrima.listado.clear();
                                Intent intent = new Intent();
                                intent.putExtra("codigo", "GUARDADO CORRECTAMENTE");
                                setResult(RESULT_OK, intent);
                                finish();
                            } else {
                                Mensaje(objcabecera.getString("msj"), 2);

                                progressBar.setProgress(100);
                                progressBar.setVisibility(View.GONE);

                            }
                        } catch (JSONException e) {
                            Mensaje(e.toString(), 1);

                            throw new RuntimeException(e);
                        }
                        progressBar.setProgress(100);
                        progressBar.setVisibility(View.GONE);

                    }
                }, e -> {
                    Mensaje("Advertencia : " + e.toString(), 2);

                    progressBar.setProgress(100);
                    progressBar.setVisibility(View.GONE);
                }) {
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
                vg.set_sincronizar(0);
                progressBar.setProgress(100);
                progressBar.setVisibility(View.GONE);
            }
        });

        o.addToRequestQueue(jsonObjectRequest);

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
    protected void onPause() {
        super.onPause();
        vg.guardarPreferencias(this);  // Guardar preferencias antes de pausar la actividad
    }

}
package com.example.appcosecha;

import static android.R.layout.simple_spinner_dropdown_item;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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

import com.android.volley.Request;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.appcosecha.Adaptador.Consultar_DetalleDnis;
import com.example.appcosecha.Adaptador.Consultar_DetalleLotesGuias;
import com.example.appcosecha.Bd.ConexionSQLiteHelper;
import com.example.appcosecha.Bd.utilidades.Utilidades;
import com.example.appcosecha.Modelos.DetalleDnisAgrupados;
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
import org.w3c.dom.Text;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

import cn.pedant.SweetAlert.SweetAlertDialog;

public class CompartirAvanceAcopiadorActivity extends AppCompatActivity {
    private boolean allowManualInput;
    private static final int CODIGO_INTENT = 2;
    VariablesGlobales vg = VariablesGlobales.getInstance();
    public static String titulo = "";
    public static int jarras = 0;
    public static int jabas = 0;
    public static String categoria = "";
    public static String variedad = "";
    public static String fundo = "";
    Button btnguardar, btncancelar;
    ConexionSQLiteHelper conn;
    TextView txtconductor, txtplaca, lbljarras, lbljabas,lblcant_jarras;
    ImageView btnagregar;

    EditText txtnumviaje,txtcliente,txtcantjarras,txtobservacion;
    private ProgressBar progressBar;
    String selectcodlote,selecholocal;
    Spinner cbxlotes,cbxcholocal;

    int progress = 0;
    Integer scanner_conductor = 0;
    Consultar_DetalleLotesGuias adapter_lotes;
    RecyclerView recyclerview;
    List<LotesGuiasPendientes> lotesFiltrados;
    List<LotesGuiasPendientes.Detalle_CholocalesGuias_obj> cholocalFiltrados;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compartir_avance_acopiador);
        vg.cargarPreferencias(this);  // Cargar preferencias al iniciar la actividad

        conn = new ConexionSQLiteHelper(getApplicationContext(), vg.get_Bd(), null, 1);
        progressBar = findViewById(R.id.progresbar);
        btnguardar = findViewById(R.id.btnguardar);
        btncancelar = findViewById(R.id.btncancelar);
        txtconductor = findViewById(R.id.txtconductor);
        txtcantjarras = findViewById(R.id.txtcantjarras);
        txtplaca = findViewById(R.id.txtplaca);
        cbxlotes =  findViewById(R.id.cbxlotes);
        cbxcholocal =  findViewById(R.id.cbxcholocal);
        txtobservacion=findViewById(R.id.txtobservacion);
        lbljarras = findViewById(R.id.lbljarras);
        lbljabas = findViewById(R.id.lbljabas);
        txtnumviaje = findViewById(R.id.txtnumviaje);
        txtcliente = findViewById(R.id.txtcliente);
        lblcant_jarras=findViewById(R.id.lblcant_jarras);
        btnagregar=findViewById(R.id.btnagregar);
        ImageView btnscannear_conductor = (ImageView) findViewById(R.id.btnscannear_conductor);
        ImageView btnscannear_placa = (ImageView) findViewById(R.id.btnscannear_placa);
        this.setTitle(titulo);
        lbljarras.setText("Total Jarras : "+jarras);
        lbljabas.setText("Total Jabas : "+(jabas));
        this.setTitle("Nueva Guía - "+fundo+" - "+variedad+" - "+categoria);
        lotesFiltrados= filtrarPorVariedadCategoria(LotesGuiasPendientes.getListado());
        cholocalFiltrados= filtrarCholocalPorVariedadCategoria(LotesGuiasPendientes.Detalle_CholocalesGuias_obj.getListadoDetalle());
        Cargar_Lotes(cbxlotes);
        Cargar_Cholocal(cbxcholocal);

        LinearLayoutManager layout = new LinearLayoutManager(this);
        layout.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerview = findViewById(R.id.contenedor_dnis);
        recyclerview.setHasFixedSize(true);
        recyclerview.setLayoutManager(layout);
        adapter_lotes = new Consultar_DetalleLotesGuias(LotesGuiasPendientes.Detalle_LotesGuias_obj.listado_detalle);
        recyclerview.setAdapter(adapter_lotes);

        btnagregar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(txtcantjarras.getText().length()==0){
                    Mensaje("Ingrese Cantidad de Jarras",1);
                }else if(Double.parseDouble(txtcantjarras.getText().toString())==0){
                    Mensaje("Ingrese Cantidad de Jarras",1);
                }else{
                    Agregar(selectcodlote);
                }
            }
        });
        btnscannear_conductor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                scanner_conductor = 0;
                Scan();
            }
        });
        btnscannear_placa.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                scanner_conductor = 1;
                Scan();
            }
        });

        cbxlotes.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                SeleccionarLote(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        cbxcholocal.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                SeleccionarCholocal(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        btnguardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (txtconductor.getContentDescription().length() == 0) {
                    Mensaje("Debe escanear el Dni del Conductor", 1);
                    return;
                }
                if (txtplaca.getContentDescription().length() == 0) {
                    Mensaje("Debe escanear la Placa de la Unidad de Transporte", 1);
                    return;
                }
                if (txtnumviaje.getText().length() == 0) {
                    Mensaje("Debe ingresar el N° del Viaje", 1);
                    return;
                }
                if (txtcliente.getText().length() == 0) {
                    Mensaje("Debe ingresar el Cliente", 1);
                    return;
                }

                // Código para mostrar el diálogo de opción "Sí" o "No"
                SweetAlertDialog dialog = new SweetAlertDialog(CompartirAvanceAcopiadorActivity.this, SweetAlertDialog.WARNING_TYPE);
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
                        ComartirAvance();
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

        adapter_lotes.setOnItemClickListener(data -> {
            Mensaje("Lote Eliminado correctamente", 0);
            Integer cantidad=0;
            for (LotesGuiasPendientes.Detalle_LotesGuias_obj detalleObj : LotesGuiasPendientes.Detalle_LotesGuias_obj.listado_detalle) {
                cantidad+=detalleObj.get_cantidad();
            }
            double cantJabas = cantidad / vg.get_equivalencia();
            DecimalFormat decimalFormat = new DecimalFormat("#.##");
            double roundedCantJabas = Double.parseDouble(decimalFormat.format(cantJabas));
            lblcant_jarras.setText("N° Registros : " + cantidad.toString()+"        N° Jabas : " + roundedCantJabas);
            adapter_lotes.notifyDataSetChanged();
        });

    }
    void Cargar_Lotes(Spinner combo) {
        try {


            ArrayAdapter<LotesGuiasPendientes> arrayAdapter;
            arrayAdapter = new ArrayAdapter<LotesGuiasPendientes>(this, simple_spinner_dropdown_item, lotesFiltrados);
            combo.setAdapter(arrayAdapter);
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    void Cargar_Cholocal(Spinner combo) {
        try {


            ArrayAdapter<LotesGuiasPendientes.Detalle_CholocalesGuias_obj> arrayAdapter;
            arrayAdapter = new ArrayAdapter<LotesGuiasPendientes.Detalle_CholocalesGuias_obj>(this, simple_spinner_dropdown_item, cholocalFiltrados);
            combo.setAdapter(arrayAdapter);
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    void SeleccionarLote(int posicion) {
        selectcodlote = lotesFiltrados.get(posicion).get_lote();
         }
    void SeleccionarCholocal(int posicion) {
        selecholocal = cholocalFiltrados.get(posicion).get_cholocal();
    }

    private void Agregar(String codlote) {
        try {

            for (LotesGuiasPendientes.Detalle_LotesGuias_obj detalleObj : LotesGuiasPendientes.Detalle_LotesGuias_obj.listado_detalle) {
                if (detalleObj.get_codlote().equals(codlote)) {
                    Mensaje("Lote ya fue agregado a la Lista", 1);
                    startService(new Intent(this, ServReproductorError.class));
                    return;
                }
            }
            LotesGuiasPendientes.Detalle_LotesGuias_obj objdet = new LotesGuiasPendientes.Detalle_LotesGuias_obj();
            objdet.set_indice(LotesGuiasPendientes.Detalle_LotesGuias_obj.listado_detalle.size());
            objdet.set_codlote(codlote);
            objdet.set_cantidad(Integer.parseInt(txtcantjarras.getText().toString()));
            LotesGuiasPendientes.Detalle_LotesGuias_obj.listado_detalle.add(objdet);

            Integer cantidad=0;
            for (LotesGuiasPendientes.Detalle_LotesGuias_obj detalleObj : LotesGuiasPendientes.Detalle_LotesGuias_obj.listado_detalle) {
                cantidad+=detalleObj.get_cantidad();
            }

            double cantJabas = cantidad / vg.get_equivalencia();
            DecimalFormat decimalFormat = new DecimalFormat("#.##");
            double roundedCantJabas = Double.parseDouble(decimalFormat.format(cantJabas));
            lblcant_jarras.setText("N° Registros : " + cantidad.toString()+"        N° Jabas : " + roundedCantJabas);
            adapter_lotes.notifyDataSetChanged();
            txtcantjarras.setText("");
            startService(new Intent(this, ServReproductor.class));
        } catch (Exception e) {
            Mensaje("Error al Agregar el Lote : " + e.toString(), 1);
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
                if (scanner_conductor == 0) {
                    if (vg.ValidarDni(codigo)) {
                        if (vg.get_dni().equals(codigo)) {
                            Mensaje("No puede agregarse así mismo como Conductor", 1);
                            startService(new Intent(getApplicationContext(), ServReproductorError.class));
                        } else {
                            String datos = ObtenerDatosConductor(codigo);
                            if (datos.equals("")) {
                                txtconductor.setText("");
                                txtconductor.setContentDescription("");
                                Mensaje("Porfavor debe Escanear a un Conductor Activo", 1);
                                //startService(new Intent(getApplicationContext(), ServReproductorError.class));
                            } else {
                                txtconductor.setText(datos);
                                txtconductor.setContentDescription(codigo);
                                startService(new Intent(getApplicationContext(), ServReproductor.class));
                            }
                        }
                    } else {
                        Mensaje("Por favor, escanea un DNI válido", 1);
                    }
                } else {
                    String datos = ObtenerDatosPlacas(codigo.replace("transporte",""));
                    if (datos.equals("")) {
                        txtplaca.setText("");
                        txtplaca.setContentDescription("");
                        Mensaje("Porfavor debe Escanear a una Placa Activa", 1);
                        //startService(new Intent(getApplicationContext(), ServReproductorError.class));
                    } else {
                        txtplaca.setText(datos);
                        txtplaca.setContentDescription(codigo);
                        startService(new Intent(getApplicationContext(), ServReproductor.class));
                    }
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

    public static List<LotesGuiasPendientes> filtrarPorVariedadCategoria(List<LotesGuiasPendientes> listaOriginal) {
        List<LotesGuiasPendientes> lotesFiltrados = new ArrayList<>();

        for (LotesGuiasPendientes lote : listaOriginal) {
            if (lote.get_variedad().equals(variedad) && lote.get_categoria().equals(categoria)) {
                lotesFiltrados.add(lote);
            }
        }

        return lotesFiltrados;
    }
    public static List<LotesGuiasPendientes.Detalle_CholocalesGuias_obj> filtrarCholocalPorVariedadCategoria(List<LotesGuiasPendientes.Detalle_CholocalesGuias_obj> listaOriginal) {
        List<LotesGuiasPendientes.Detalle_CholocalesGuias_obj> cholocalFiltrados = new ArrayList<>();

        for (LotesGuiasPendientes.Detalle_CholocalesGuias_obj cholocal : listaOriginal) {
            if (cholocal.get_variedad().equals(variedad) && cholocal.get_categoria().equals(categoria)) {
                cholocalFiltrados.add(cholocal);
            }
        }

        return cholocalFiltrados;
    }


    @SuppressLint("Range")
    private String obtenerDatosConcatenadosLotes() {
        StringBuilder concatenado = new StringBuilder("");

        ArrayList<LotesGuiasPendientes.Detalle_LotesGuias_obj> listaDetalles = LotesGuiasPendientes.Detalle_LotesGuias_obj.getListadoDetalle();

        for (int i = 0; i < listaDetalles.size(); i++) {
            LotesGuiasPendientes.Detalle_LotesGuias_obj detalle = listaDetalles.get(i);
            String lote = detalle.get_codlote();
            String cantidad = detalle.get_cantidad() + "";

            // Construir el registro concatenado
            String registro_1 = lote + " + " + cantidad;

            // Agregar coma solo si no es el último registro
            if (i < listaDetalles.size() - 1) {
                registro_1 += ",";
            }

            concatenado.append(registro_1).append("\n");
        }

        return concatenado.toString();
    }

    public void ComartirAvance() {
        vg.VerificarIp(getApplicationContext());
    String lotes=obtenerDatosConcatenadosLotes();
    if(lotes.length()==0){
        Mensaje("No ha ingresado ningún Lote", 1);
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
                params.put("codacopiador", vg.get_dni());
                params.put("codtransportista", txtconductor.getContentDescription().toString());
                params.put("placa", txtplaca.getContentDescription().toString());
                params.put("observacion", txtobservacion.getText().toString());
                params.put("numviaje", txtnumviaje.getText().toString());
                params.put("cliente", txtcliente.getText().toString());
                params.put("fundo", fundo);
                params.put("categoria", categoria);
                params.put("variedad", variedad);
                params.put("cholocal",selecholocal );
                params.put("lotes",lotes.replace(" ","") );

            } catch (JSONException e) {
                e.printStackTrace();
            }

            String url = vg.get_api() + "AppCultivo/CompartirAvanceAcopiador";
            @SuppressLint("ResourceAsColor") JsonObjectRequest jsonObjectRequest = new JsonObjectRequest
                    (Request.Method.POST, url, params, response -> {
                        if (response.has("Result")) {

                            JSONArray list = null;
                            try {
                                list = response.getJSONArray("Result");

                                JSONObject objcabecera = new JSONObject(list.get(0).toString());

                                if (objcabecera.getString("msj").equals("GUARDADO CORRECTAMENTE")) {
                                    vg.set_sincronizar(1);
                                    LotesGuiasPendientes.Detalle_LotesGuias_obj.listado_detalle.clear();
                                    CerrarActivity();
                                } else {
                                    Mensaje(objcabecera.getString("msj"), 2);
                                    vg.set_sincronizar(0);
                                    progressBar.setProgress(100);
                                    progressBar.setVisibility(View.GONE);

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

    String ObtenerDatosConductor(String dni) {
        SQLiteDatabase db = conn.getReadableDatabase();
        String datos = "";
        try {
            String[] projection = {Utilidades.V_DATOS};
            String selection = Utilidades.V_USUARIO + " = ? AND " + Utilidades.V_MODULO + " = ?";
            String[] selectionArgs = {dni, "MODULO TRANSPORTISTA"};
            Cursor cursor = db.query(Utilidades.TABLA_USUARIOS, projection, selection, selectionArgs, null, null, null);
            while (cursor.moveToNext()) {
                datos = cursor.getString(0);
            }
            if (datos == "") {
                datos = "";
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

    String ObtenerDatosPlacas(String placa) {
        SQLiteDatabase db = conn.getReadableDatabase();
        String datos = "";
        try {
            String[] projection = {Utilidades.V_PLACA12};
            String selection = Utilidades.V_PLACA12 + " = ?";
            String[] selectionArgs = {placa};
            Cursor cursor = db.query(Utilidades.TABLA_PLACAS, projection, selection, selectionArgs, null, null, null);
            while (cursor.moveToNext()) {
                datos = cursor.getString(0);
            }
            if (datos == "") {
                datos = "";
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
    private void CerrarActivity() {
        Intent intent = new Intent();
        intent.putExtra("codigo", "cancelado");
        setResult(RESULT_OK, intent);
        finish();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CODIGO_INTENT) {
            if (resultCode == Activity.RESULT_OK) {
                if (data != null) {
                    String codigo = data.getStringExtra("codigo");
                    if (scanner_conductor == 0) {
                        if (vg.ValidarDni(codigo)) {
                            if (vg.get_dni().equals(codigo)) {
                                Mensaje("No puede agregarse así mismo como Conductor", 1);
                                startService(new Intent(getApplicationContext(), ServReproductorError.class));
                            } else {
                                String datos = ObtenerDatosConductor(codigo);
                                if (datos.equals("")) {
                                    txtconductor.setText("");
                                    txtconductor.setContentDescription("");
                                    Mensaje("Porfavor debe Escanear a un Conductor Activo", 1);
                                    //startService(new Intent(getApplicationContext(), ServReproductorError.class));
                                } else {
                                    txtconductor.setText(datos);
                                    txtconductor.setContentDescription(codigo);
                                    startService(new Intent(getApplicationContext(), ServReproductor.class));
                                }
                            }
                        } else {
                            Mensaje("Por favor, escanea un DNI válido", 1);
                        }
                    } else {
                        String datos = ObtenerDatosPlacas(codigo.replace("transporte",""));
                        if (datos.equals("")) {
                            txtplaca.setText("");
                            txtplaca.setContentDescription("");
                            Mensaje("Porfavor debe Escanear a una Placa Activa", 1);
                            //startService(new Intent(getApplicationContext(), ServReproductorError.class));
                        } else {
                            txtplaca.setText(datos);
                            txtplaca.setContentDescription(codigo);
                            startService(new Intent(getApplicationContext(), ServReproductor.class));
                        }
                    }
                }
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        vg.guardarPreferencias(this);  // Guardar preferencias antes de pausar la actividad
    }
}
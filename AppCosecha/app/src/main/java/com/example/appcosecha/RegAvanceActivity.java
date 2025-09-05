package com.example.appcosecha;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appcosecha.Adaptador.Avance.Consultar_DetalleUnidades;
import com.example.appcosecha.Bd.ConexionSQLiteHelper;
import com.example.appcosecha.Bd.utilidades.Utilidades;
import com.example.appcosecha.Modelos.DetalleUnidadesAvance;
import com.example.appcosecha.Servicios.ServReproductor;
import com.example.appcosecha.Servicios.ServReproductorError;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.mlkit.common.MlKitException;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner;
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;

import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

import cn.pedant.SweetAlert.SweetAlertDialog;
import android.content.pm.ActivityInfo;


public class RegAvanceActivity extends AppCompatActivity {
    private boolean allowManualInput;
    private static final int CODIGO_INTENT = 2;
    VariablesGlobales vg = VariablesGlobales.getInstance();

    public static Integer codavance = 0;
    TextView txtdatos, txtcantunidades;

    Consultar_DetalleUnidades adapter_unidades;
    Button btnguardar, btncancelar;
    ConexionSQLiteHelper conn;
    RecyclerView recyclerview;
    Integer _filtro_dni = 0;
    Integer id_avance = 0;
    Integer canjarras_avance_n = 0;
    Integer canjarras_avance_ex = 0;

    @SuppressLint("Range")
    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reg_avance);
        // Bloquear orientación en modo vertical
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        vg.cargarPreferencias(this);  // Cargar las preferencias guardadas
        conn = new ConexionSQLiteHelper(getApplicationContext(), vg.get_Bd(), null, 1);

        this.setTitle("Registrar Avance");
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        DetalleUnidadesAvance.listado.clear();
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);

        ImageView btnscanne1 = (ImageView) findViewById(R.id.btnscannear1);
        ImageView btnscanne2 = (ImageView) findViewById(R.id.btnscannear2);

        txtdatos = (TextView) findViewById(R.id.txtdatos);
        txtcantunidades = (TextView) findViewById(R.id.lblcant);
        btnguardar = (Button) findViewById(R.id.btnagregar);
        btncancelar = (Button) findViewById(R.id.btncancelar);
        LinearLayoutManager layout = new LinearLayoutManager(this);
        layout.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerview = findViewById(R.id.contenedor_dnis);
        recyclerview.setHasFixedSize(true);
        recyclerview.setLayoutManager(layout);
        adapter_unidades = new Consultar_DetalleUnidades(DetalleUnidadesAvance.listado);
        recyclerview.setAdapter(adapter_unidades);

        btnscanne1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                _filtro_dni = 1;
                Scan();
            }
        });

        btnscanne2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                EscanearJarra();
            }
        });

        btncancelar.setOnClickListener(view -> {

            Intent intent = new Intent();
            DetalleUnidadesAvance.listado.clear();
            intent.putExtra("codigo", "cancelado");
            setResult(RESULT_OK, intent);
            finish();

        });
        btnguardar.setOnClickListener(view -> {
            if (txtdatos.getText().length() == 0) {
                Mensaje("Por favor, escanea el código del cosechador para continuar", 1);
                return;
            }
            if (DetalleUnidadesAvance.listado.size() == 0) {
                Mensaje("Por favor, escanee las jarras para continuar", 1);
                return;
            }
            ConexionSQLiteHelper conn = new ConexionSQLiteHelper(this, vg.get_Bd(), null, 1);
            SQLiteDatabase db = conn.getWritableDatabase();
            try {
                db.beginTransaction();
                if (id_avance == 0) {
                    // Sentencia SQL para la inserción de datos en la tabla tbavance
                    ContentValues values = new ContentValues();
                    values.put(Utilidades.V_FECHAHORA5, vg.obtenerFechaHoraActual());
                    values.put(Utilidades.V_CODCOSECHADOR5, txtdatos.getContentDescription().toString());
                    values.put(Utilidades.V_DATOS_COSECHADOR5, txtdatos.getText().toString());
                    values.put(Utilidades.V_CODJABERO5, vg.get_dni());
                    values.put(Utilidades.V_CODCAPORAL5, vcodcaporal);
                    values.put(Utilidades.V_CODLOTE5, vcodlote);
                    values.put(Utilidades.V_VARIEDAD5, vvariedad);

                    Integer n = 0;
                    Integer ex = 0;
                    for (DetalleUnidadesAvance detalle : DetalleUnidadesAvance.listado) {
                        // Acceder a las propiedades de cada objeto
                        String categoria = detalle.get_categoria();
                        if (categoria.equals("NACIONAL")) {
                            n = n + 1;
                        } else {
                            ex = ex + 1;
                        }
                    }
                    double cantJabas = n / vg.get_equivalencia();
                    DecimalFormat decimalFormat = new DecimalFormat("#.##");
                    double roundedCantJabas = Double.parseDouble(decimalFormat.format(cantJabas));
                    values.put(Utilidades.V_CANTJABAS_NACIONAL5, roundedCantJabas);
                    values.put(Utilidades.V_CANTJARRAS_NACIONAL5, n);


                    cantJabas = ex / vg.get_equivalencia();
                    decimalFormat = new DecimalFormat("#.##");
                    roundedCantJabas = Double.parseDouble(decimalFormat.format(cantJabas));
                    values.put(Utilidades.V_CANTJABAS_EXPORT5, roundedCantJabas);
                    values.put(Utilidades.V_CANTJARRAS_EXPORT5, ex);

                    values.put(Utilidades.V_CODGRUPO5, vcodgrupo);
                    values.put(Utilidades.V_ESTADO5, "P");
                    values.put(Utilidades.V_IMEI, vg.get_imei());
                    values.put(Utilidades.V_MIGRACION, 0);
                    db.insert(Utilidades.TABLA_AVANCE, null, values);

                    long idavance = 0;
                    SQLiteDatabase db2 = conn.getReadableDatabase();
                    Cursor cursor2 = null;
                    String[] projection = {Utilidades.V_CODIGO5};
                    String selection = Utilidades.V_MIGRACION + " = ?";
                    String[] selectionArgs = {"0"};
                    String orderBy = Utilidades.V_CODIGO5 + " DESC"; // Ordenar por código en orden descendente
                    String limit = "1"; // Obtener solo el primer registro
                    cursor2 = db.query(Utilidades.TABLA_AVANCE, projection, selection, selectionArgs, null, null, orderBy, limit);
                    if (cursor2.moveToFirst()) {
                        // Obtener los valores del último registro
                        idavance = cursor2.getInt(cursor2.getColumnIndex(Utilidades.V_CODIGO5));

                    } else {
                        // No hay registros en la tabla
                    }

                    if (idavance == 0) {
                        Mensaje("No se pudo Registrar el Detalle del Avance", 1);
                    } else {
                        for (DetalleUnidadesAvance obj : DetalleUnidadesAvance.listado) {
                            ContentValues values2 = new ContentValues();
                            values2.put(Utilidades.V_CODAVANCE6, String.valueOf(idavance));
                            values2.put(Utilidades.V_CODJARRA6, obj.get_codunidad());
                            values2.put(Utilidades.V_FECHAHORA6, obj.get_fechahora());
                            values2.put(Utilidades.V_CATEGORIA6, obj.get_categoria());
                            values2.put(Utilidades.V_MIGRACION, 0);
                            db.insert(Utilidades.TABLA_DETALLE_AVANCE, null, values2);
                        }
                    }

                } else {
                    ContentValues valores = new ContentValues();

                    Integer n = 0;
                    Integer ex = 0;
                    for (DetalleUnidadesAvance detalle : DetalleUnidadesAvance.listado) {
                        // Acceder a las propiedades de cada objeto
                        String categoria = detalle.get_categoria();
                        if (categoria.equals("NACIONAL")) {
                            n = n + 1;
                        } else {
                            ex = ex + 1;
                        }
                    }
                    n = n + canjarras_avance_n;
                    ex = ex + canjarras_avance_ex;

                    double cantJabas = n / vg.get_equivalencia();
                    DecimalFormat decimalFormat = new DecimalFormat("#.##");
                    double roundedCantJabas = Double.parseDouble(decimalFormat.format(cantJabas));
                    valores.put(Utilidades.V_CANTJABAS_NACIONAL5, roundedCantJabas);
                    valores.put(Utilidades.V_CANTJARRAS_NACIONAL5, n);

                    cantJabas = ex / vg.get_equivalencia();
                    decimalFormat = new DecimalFormat("#.##");
                    roundedCantJabas = Double.parseDouble(decimalFormat.format(cantJabas));
                    valores.put(Utilidades.V_CANTJABAS_EXPORT5, roundedCantJabas);
                    valores.put(Utilidades.V_CANTJARRAS_EXPORT5, ex);


                    String[] parametros = {String.valueOf(id_avance)};
                    db.update(Utilidades.TABLA_AVANCE, valores, Utilidades.V_CODIGO5 + "=?", parametros);

                    for (DetalleUnidadesAvance obj : DetalleUnidadesAvance.listado) {
                        ContentValues values2 = new ContentValues();
                        values2.put(Utilidades.V_CODAVANCE6, String.valueOf(id_avance));
                        values2.put(Utilidades.V_CODJARRA6, obj.get_codunidad());
                        values2.put(Utilidades.V_FECHAHORA6, obj.get_fechahora());
                        values2.put(Utilidades.V_CATEGORIA6, obj.get_categoria());
                        values2.put(Utilidades.V_MIGRACION, 0);
                        db.insert(Utilidades.TABLA_DETALLE_AVANCE, null, values2);
                    }
                }
                // Confirma la transacción

                if (db.inTransaction()) {
                    db.setTransactionSuccessful();
                }
                DetalleUnidadesAvance.listado.clear();
                Intent intent = new Intent();
                intent.putExtra("codigo", "GUARDADO CORRECTAMENTE");
                setResult(RESULT_OK, intent);
                finish();
            } catch (SQLException e) {
                e.printStackTrace();
                Mensaje("Error : " + e.toString(), 2);
            } finally {
                // Cierra la conexión a la base de datos
                if (db.inTransaction()) {
                    db.endTransaction();
                }
                db.close();
            }
        });
        adapter_unidades.setOnItemClickListener(data -> {
            if (codavance == 0) {

            } else {
                EliminarUnidad(data.get_id());
                Integer n = 0;
                Integer ex = 0;
                for (DetalleUnidadesAvance detalle : DetalleUnidadesAvance.listado) {
                    // Acceder a las propiedades de cada objeto
                    String categoria = detalle.get_categoria();
                    if (categoria.equals("NACIONAL")) {
                        n = n + 1;
                    } else {
                        ex = ex + 1;
                    }
                }

                ActualizarNumUnidades(codavance, n, ex);
                Mensaje("Unidad Eliminada Correctamente", 0);
            }
            txtcantunidades.setText("N° Registros : " + DetalleUnidadesAvance.listado.size());
            adapter_unidades.notifyDataSetChanged();
        });
        adapter_unidades.setOnItemClickListener2(data -> {
            adapter_unidades.notifyDataSetChanged();
        });

        if (codavance == 0) {

        } else {
            CargarDetalleAvance();
        }
    }

    void EscanearJarra() {
        _filtro_dni = 0;
        Scan();
    }

    String VerificarCodigoJarra(String codigoJarra) {
        SQLiteDatabase db = conn.getReadableDatabase();
        try {
            // Consultar la última hora registrada para esta jarra
            String ultimaHora = obtenerUltimaHoraRegistrada(codigoJarra, db);

            // Verificar si el registro es válido en el rango actual
            String mensajeError = verificarRangoYObtenerMensaje(ultimaHora);
            if (mensajeError.equals("OK")) {
                return "OK";
            }else{
                return mensajeError;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            Mensaje("Error: " + e.toString(), 2);
            startService(new Intent(getApplicationContext(), ServReproductorError.class));
            return "NO";
        } finally {
            db.close();
        }
    }


    private String verificarRangoYObtenerMensaje(String ultimaHora) {
        // Si no hay registros previos, permitir el registro
        if (ultimaHora == null) {
            return "OK";
        }

        // Obtener hora y minuto actuales
        Calendar ahora = Calendar.getInstance();
        int horaActual = ahora.get(Calendar.HOUR_OF_DAY);
        int minutoActual = ahora.get(Calendar.MINUTE);
        int horaMinutoActual = horaActual * 100 + minutoActual;

        // Definir rangos horarios (usamos Object para mezclar tipos)
        final Object[][] rangos = {
                {600, 2000, "6:00 AM - 8:00 PM", "8:01 PM - 11:59 PM"},
                {2001, 2359, "8:01 PM - 11:59 PM", "6:00 AM - 2:00 PM del siguiente día"}
        };

        String rangoActual = null, siguienteRango = null;

        // Determinar rango actual
        for (Object[] rango : rangos) {
            int inicio = (int) rango[0];
            int fin = (int) rango[1];
            if (horaMinutoActual >= inicio && horaMinutoActual <= fin) {
                rangoActual = (String) rango[2];
                siguienteRango = (String) rango[3];
                break;
            }
        }

        // Si no se encuentra un rango válido, el escaneo no está permitido
        if (rangoActual == null) {
            return "El escaneo está fuera del horario permitido.";
        }

        // Convertir última hora registrada
        SimpleDateFormat formatoFechaHora = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        Calendar ultimaHoraCalendario = Calendar.getInstance();
        try {
            ultimaHoraCalendario.setTime(formatoFechaHora.parse(ultimaHora));
        } catch (ParseException e) {
            return "Error al procesar la última hora registrada.";
        }

        // Obtener hora y minuto de la última hora registrada
        int ultimaHoraRegistro = ultimaHoraCalendario.get(Calendar.HOUR_OF_DAY);
        int ultimoMinutoRegistro = ultimaHoraCalendario.get(Calendar.MINUTE);
        int horaMinutoUltimaHora = ultimaHoraRegistro * 100 + ultimoMinutoRegistro;

        // Determinar rango de la última hora registrada
        String rangoUltimaHora = null;
        for (Object[] rango : rangos) {
            int inicio = (int) rango[0];
            int fin = (int) rango[1];
            if (horaMinutoUltimaHora >= inicio && horaMinutoUltimaHora <= fin) {
                rangoUltimaHora = (String) rango[2];
                break;
            }
        }

        // Si los rangos son iguales, no permitir el registro
        if (rangoActual.equals(rangoUltimaHora)) {
            return "Su ultimo registro fue a las "+ultimaHoraRegistro+":"+ultimoMinutoRegistro+", No se puede registrar en el mismo rango: " + rangoActual +
                    ". Podrá escanearse nuevamente a partir del siguiente rango: " + siguienteRango + ".";
        }

        // Si los rangos son diferentes, permitir el registro
        return "OK";
    }


    // Método para consultar la última hora registrada para una jarra en la base de datos
    private String obtenerUltimaHoraRegistrada(String codigoJarra, SQLiteDatabase db) {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String fecha= dateFormat.format(calendar.getTime());

        String ultimaHora = null;
        Cursor cursor = null;
        try {

            cursor = db.rawQuery("SELECT MAX(fechahora) AS ultima_hora FROM tbdetavance WHERE DATE(fechahora) = DATE(?) and codjarra = ?", new String[]{fecha,codigoJarra});
            if (cursor.moveToFirst()) {
                ultimaHora = cursor.getString(cursor.getColumnIndexOrThrow("ultima_hora"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return ultimaHora;
    }

    void Scan() {
        AtomicReference<String> barcodeResult = new AtomicReference<>(""); // Variable para almacenar el resultado del escaneo

        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();
        int resultCode = googleApiAvailability.isGooglePlayServicesAvailable(RegAvanceActivity.this);

        if (resultCode != ConnectionResult.SUCCESS) {
            Mensaje("Error: Los servicios de Google Play no están disponibles", 1);
            return;
        }
        GmsBarcodeScannerOptions.Builder optionsBuilder = new GmsBarcodeScannerOptions.Builder();
        if (allowManualInput) {
            optionsBuilder.allowManualInput();
        }
        GmsBarcodeScanner gmsBarcodeScanner = GmsBarcodeScanning.getClient(RegAvanceActivity.this, optionsBuilder.build());
        gmsBarcodeScanner.startScan()
                .addOnSuccessListener(barcode -> {
                    barcodeResult.set(barcode.getDisplayValue());
                    if (barcodeResult != null) {
                        String codigo = barcodeResult.toString();
                        if (_filtro_dni == 1) {
                            if (vg.ValidarDni(codigo)) {

                                if (ObtenerGrupoActivo(codigo)) {
                                    ObtenerDatos(codigo);
                                    ObtenerAvancePendienteProcesar(codigo);
                                }
                            } else {
                                Mensaje("Por favor, escanea un DNI válido", 1);
                            }
                        } else {
                            if (codigo.contains("unidad")) {
                                String codjarra=codigo.replace("unidad", "");

                                if (codjarra.contains("ARÁNDANO-2024")) {
                                    String val = VerificarCodigoJarra(codjarra);
                                    if (val.equals("OK")) {
                                        AgregarUnidad(codjarra);
                                    }else{
                                        Mensaje(val, 1);
                                        startService(new Intent(getApplicationContext(), ServReproductorError.class));
                                    }
                                } else {
                                    Mensaje("El código QR escaneado no pertenece al Ultimo Formato de Impresión de Codigo de Jarra Válida", 1);
                                    startService(new Intent(getApplicationContext(), ServReproductorError.class));
                                }
                            } else {
                                Mensaje("El código QR escaneado es incorrecto. Por favor, escanea el código QR de una jarra válida.", 1);
                                startService(new Intent(getApplicationContext(), ServReproductorError.class));
                            }
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    //Mensaje(getErrorMessage(e), 1);
                    vg.set_titulo_scanner("Escanear");
                    Intent i = new Intent(this, ActivityEscanear.class);
                    startActivityForResult(i, CODIGO_INTENT);
                })
                .addOnCanceledListener(() -> {
                    barcodeResult.set(""); // Asignar mensaje de cancelación a la variable
                    // Manejar la cancelación del escaneo si es necesario
                });
    }

    private void ActualizarNumUnidades(Integer codavance, Integer cantjarras_n, Integer cantjarras_ex) {
        SQLiteDatabase db = conn.getWritableDatabase();
        try {
            ContentValues valores = new ContentValues();
            valores.put(Utilidades.V_CANTJARRAS_NACIONAL5, cantjarras_n);
            valores.put(Utilidades.V_CANTJARRAS_EXPORT5, cantjarras_ex);

            double cantJabas = cantjarras_n / vg.get_equivalencia();
            DecimalFormat decimalFormat = new DecimalFormat("#.##");
            double roundedCantJabas = Double.parseDouble(decimalFormat.format(cantJabas));

            valores.put(Utilidades.V_CANTJABAS_NACIONAL5, roundedCantJabas);

            cantJabas = cantjarras_ex / vg.get_equivalencia();
            decimalFormat = new DecimalFormat("#.##");
            roundedCantJabas = Double.parseDouble(decimalFormat.format(cantJabas));


            valores.put(Utilidades.V_CANTJABAS_EXPORT5, cantjarras_ex);

            String[] parametros = {String.valueOf(codavance)};
            db.update(Utilidades.TABLA_AVANCE, valores, Utilidades.V_CODIGO5 + "=?", parametros);

            if (db.inTransaction()) {
                db.setTransactionSuccessful();
            }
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

    private void EliminarUnidad(Integer codigo) {
        SQLiteDatabase db = conn.getWritableDatabase();
        try {

            String[] parametros = {String.valueOf(codigo)};

            db.delete(Utilidades.TABLA_DETALLE_AVANCE, Utilidades.V_CODIGO6 + "=?", parametros);
            if (db.inTransaction()) {
                db.setTransactionSuccessful();
            }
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

    private void AgregarUnidad(String codunidad) {
        try {
            boolean val = false;
            for (int x = 0; x < DetalleUnidadesAvance.listado.size(); x++) {
                if (DetalleUnidadesAvance.listado.get(x).get_codunidad().equals(codunidad)) {
                    val = true;
                }
            }
            if (val) {
                Mensaje("Ya fue agregado a la Lista", 1);
                startService(new Intent(this, ServReproductorError.class));
                return;
            }

            DetalleUnidadesAvance objdet = new DetalleUnidadesAvance();
            objdet.set_fechahora(vg.obtenerFechaHoraActual());
            objdet.set_codunidad(codunidad);
            objdet.set_categoria("EXPORTACIÓN");
            DetalleUnidadesAvance.listado.add(objdet);

            txtcantunidades.setText("N° Registros : " + DetalleUnidadesAvance.listado.size());
            adapter_unidades.notifyDataSetChanged();
            startService(new Intent(getApplicationContext(), ServReproductor.class));
            EscanearJarra();
        } catch (Exception e) {
            Mensaje("Error al Agregar la Unidad : " + e.toString(), 1);
        }
    }

    private void CargarDetalleAvance() {
        SQLiteDatabase db = conn.getReadableDatabase();
        try {
            String[] projection = {Utilidades.V_CODIGO6, Utilidades.V_CODAVANCE6, Utilidades.V_CODJARRA6};
            String selection = Utilidades.V_CODAVANCE6 + " = ?";
            String[] selectionArgs = {String.valueOf(codavance)};
            Cursor cursor = db.query(Utilidades.TABLA_DETALLE_AVANCE, projection, selection, selectionArgs, null, null, null);
            Integer index = 0;
            while (cursor.moveToNext()) {
                DetalleUnidadesAvance objdet = new DetalleUnidadesAvance();
                objdet.set_indice(index);
                objdet.set_id(cursor.getInt(0));
                objdet.set_idavance(cursor.getInt(1));
                //objdet.set_codunidad(cursor.getString(2));
                DetalleUnidadesAvance.listado.add(objdet);
                index++;
            }
            cursor.close();
            if (db.inTransaction()) {
                db.setTransactionSuccessful();
            }
            txtcantunidades.setText("N° Registros : " + DetalleUnidadesAvance.listado.size());
            adapter_unidades.notifyDataSetChanged();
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

    String vcodgrupo = "";
    String vcodlote = "";
    String vcodcaporal = "";
    String vvariedad = "";

    Boolean ObtenerGrupoActivo(String dni) {
        Boolean existe = false;
        SQLiteDatabase db = conn.getReadableDatabase();
        try {
            // Columnas que deseas obtener
            String[] projection = {
                    Utilidades.TABLA_GRUPOS + "." + Utilidades.V_CODIGO_3,
                    Utilidades.V_CODLOTE_3,
                    Utilidades.V_CODVARIEDAD_3,
                    Utilidades.V_CODCAPORAL_3
            };

            // Condiciones de búsqueda
            String selection = Utilidades.TABLA_DETALLE_GRUPOS + "." + Utilidades.V_DNI4 + " = ?" + " AND " +
                    Utilidades.TABLA_GRUPOS + "." + Utilidades.V_ESTADO_3 + " = ?";

            // Tablas a unirse (join entre tbgrupo y tbdetgrupo)
            String joinTable = Utilidades.TABLA_GRUPOS + " INNER JOIN " + Utilidades.TABLA_DETALLE_GRUPOS + " ON " +
                    Utilidades.TABLA_GRUPOS + "." + Utilidades.V_CODIGO_3 + " = " + Utilidades.TABLA_DETALLE_GRUPOS + "." + Utilidades.V_CODGRUPO4;

            // Argumentos de búsqueda (DNI y estado del grupo)
            String[] selectionArgs = {dni, "A"};  // 'A' para grupos activos

            // Ordenar por el código de grupo en orden descendente para obtener el más reciente
            String orderBy = Utilidades.TABLA_DETALLE_GRUPOS + "." + Utilidades.V_CODGRUPO4 + " DESC";

            // Realizar la consulta con join, selección, y ordenamiento
            Cursor cursor = db.query(joinTable, projection, selection, selectionArgs, null, null, orderBy, "1"); // Limitar a 1 resultado

            // Verificar si hay resultados y obtener el grupo más reciente
            if (cursor.moveToFirst()) {
                vcodgrupo = cursor.getString(0);  // Código del grupo
                vcodlote = cursor.getString(1);   // Código del lote
                vvariedad = cursor.getString(2);  // Variedad del grupo
                vcodcaporal = cursor.getString(3);  // Código del caporal

                existe = true;

                // Iniciar servicio de éxito
                startService(new Intent(getApplicationContext(), ServReproductor.class));
            } else {
                // No se encontró un grupo
                Mensaje("No tiene un Grupo Asignado", 1);
                txtdatos.setText("");
                startService(new Intent(getApplicationContext(), ServReproductorError.class));
            }
            //Mensaje(vcodgrupo+"-"+vcodlote, 0);
            // Cerrar el cursor
            cursor.close();

        } catch (SQLException e) {
            e.printStackTrace();
            Mensaje("Error: " + e.toString(), 2);
        } finally {
            // Cerrar la conexión a la base de datos
            db.close();
        }

        return existe;
    }

    Integer ObtenerAvancePendienteProcesar(String dni) {
        id_avance = 0;
        canjarras_avance_n = 0;
        canjarras_avance_ex = 0;
        SQLiteDatabase db = conn.getReadableDatabase();
        try {
            String[] projection = {Utilidades.V_CODIGO5, Utilidades.V_CANTJARRAS_NACIONAL5, Utilidades.V_CANTJARRAS_EXPORT5};
            String selection = Utilidades.V_CODCOSECHADOR5 + " = ? AND " + Utilidades.V_ESTADO5 + " = ? AND " + Utilidades.V_MIGRACION + " = ? AND " + Utilidades.V_CODLOTE5 + " = ?";
            String[] selectionArgs = {dni, "P", "0",vcodlote};
            Cursor cursor = db.query(Utilidades.TABLA_AVANCE, projection, selection, selectionArgs, null, null, null);
            while (cursor.moveToNext()) {
                id_avance = cursor.getInt(0);
                canjarras_avance_n = cursor.getInt(1);
                canjarras_avance_ex = cursor.getInt(2);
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
        return id_avance;
    }


    void ObtenerDatos(String dni) {
        SQLiteDatabase db = conn.getReadableDatabase();
        String datos = "";
        try {
            String[] projection = {Utilidades.V_NOMBRE};
            String selection = Utilidades.V_ID + " = ?";
            String[] selectionArgs = {dni};
            Cursor cursor = db.query(Utilidades.TABLA_PERSONAS_NISIRA, projection, selection, selectionArgs, null, null, null);
            while (cursor.moveToNext()) {
                datos = cursor.getString(0);
                txtdatos.setText(cursor.getString(0));
                txtdatos.setContentDescription(dni);
            }
            if (datos.equals("")) {
                Mensaje("Pendiente de Sincronización", 1);
            }
            cursor.close();
            if (db.inTransaction()) {
                db.setTransactionSuccessful();
            }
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


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CODIGO_INTENT) {
            if (resultCode == Activity.RESULT_OK) {
                if (data != null) {
                    String codigo = data.getStringExtra("codigo");
                    if (_filtro_dni == 1) {
                        if (ObtenerGrupoActivo(codigo)) {
                            ObtenerDatos(codigo);
                            ObtenerAvancePendienteProcesar(codigo);
                        }
                    } else {
                        if (codigo.contains("unidad")) {
                            String codjarra=codigo.replace("unidad", "");

                            if (codjarra.contains("ARÁNDANO-2024")) {
                                String val = VerificarCodigoJarra(codjarra);
                                if (val.equals("OK")) {
                                    AgregarUnidad(codjarra);
                                }else{
                                    Mensaje(val, 1);
                                    startService(new Intent(getApplicationContext(), ServReproductorError.class));
                                }
                            } else {
                                Mensaje("El código QR escaneado no pertenece al Ultimo Formato de Impresión de Codigo de Jarra Válida", 1);
                                startService(new Intent(getApplicationContext(), ServReproductorError.class));
                            }
                        } else {
                            Mensaje("El código QR escaneado es incorrecto. Por favor, escanea el código QR de una jarra válida.", 1);
                            startService(new Intent(getApplicationContext(), ServReproductorError.class));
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
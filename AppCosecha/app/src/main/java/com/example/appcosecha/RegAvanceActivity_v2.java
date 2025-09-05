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
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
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
import com.example.appcosecha.Modelos.Lotes;
import com.example.appcosecha.Modelos.Variedades;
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
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import cn.pedant.SweetAlert.SweetAlertDialog;
import android.content.pm.ActivityInfo;


public class RegAvanceActivity_v2 extends AppCompatActivity {
    private boolean allowManualInput;
    private static final int CODIGO_INTENT = 2;
    VariablesGlobales vg = VariablesGlobales.getInstance();

    public static Integer codavance = 0;

    Button  btncancelar,btnmasivo;
    ConexionSQLiteHelper conn;

    Integer _filtro_dni = 0;
    Integer id_avance = 0;
    long milisegundos = 0;


    public static String codvariedad = "";
    Spinner cbxlote, cbxvariedad;
    String selectcodlote = "";
    String selectvariedad = "";

    @SuppressLint("Range")
    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reg_avance_v2);
        // Bloquear orientación en modo vertical
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        conn = new ConexionSQLiteHelper(getApplicationContext(), vg.get_Bd(), null, 1);
        ConsultarLotes();
        this.setTitle("Registrar Avance");
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        DetalleUnidadesAvance.listado.clear();
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);

        ImageView btnscanne2 = (ImageView) findViewById(R.id.btnscannear2);
        cbxlote = findViewById(R.id.cbxlotes);
        cbxvariedad = findViewById(R.id.cbxvariedad);
        Cargar_Lotes(cbxlote);
        btncancelar = (Button) findViewById(R.id.btncancelar);
        btnmasivo = (Button) findViewById(R.id.btnmasivo);
        LinearLayoutManager layout = new LinearLayoutManager(this);
        layout.setOrientation(LinearLayoutManager.VERTICAL);



        btnscanne2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                EscanearJarra();
            }
        });
        btnmasivo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                procesarPersonasYRegistrarUnidades();
            }
        });
        vg.InstalarIA(getApplicationContext());
        btncancelar.setOnClickListener(view -> {

            Intent intent = new Intent();
            DetalleUnidadesAvance.listado.clear();
            intent.putExtra("codigo", "cancelado");
            setResult(RESULT_OK, intent);
            finish();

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

        if (codavance == 0) {

        } else {

            CargarDetalleAvance();
        }
    }


    void EscanearJarra() {
        _filtro_dni = 0;
        Scan();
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

    void Cargar_Variedad(Spinner combo) {
        try {
            ArrayAdapter<Variedades> arrayAdapter;
            arrayAdapter = new ArrayAdapter<Variedades>(this, simple_spinner_dropdown_item, Variedades.getListado());
            combo.setAdapter(arrayAdapter);
            cbxvariedad.setSelection(getIndexSpinner(cbxvariedad, codvariedad));

        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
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

    void SeleccionarLote(int posicion) {
        selectcodlote = Lotes.listado.get(posicion).getdescripcion();
        ConsultarVariedades(selectcodlote);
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


    String VerificarCodigoJarra(String codigoJarra) {
        String validar = "";
        SQLiteDatabase db = conn.getReadableDatabase();

        try {
            String query = "SELECT " + Utilidades.TABLA_DETALLE_AVANCE + "." + Utilidades.V_CATEGORIA6 + "," + Utilidades.TABLA_DETALLE_AVANCE + "." + Utilidades.V_FECHAHORA5 +
                    " FROM " + Utilidades.TABLA_DETALLE_AVANCE +
                    " INNER JOIN " + Utilidades.TABLA_AVANCE +
                    " ON " + Utilidades.TABLA_DETALLE_AVANCE + "." + Utilidades.V_CODAVANCE6 +
                    " = " + Utilidades.TABLA_AVANCE + "." + Utilidades.V_CODIGO5 +
                    " WHERE " + Utilidades.TABLA_DETALLE_AVANCE + "." + Utilidades.V_CODJARRA6 + " = ?" +
                    " AND SUBSTR(" + Utilidades.TABLA_AVANCE + "." + Utilidades.V_FECHAHORA6 + ", 1, 10) = ? " +
                    //" AND strftime('%s', 'now') - strftime('%s', " + Utilidades.TABLA_AVANCE + "." + Utilidades.V_FECHAHORA6 + ") > 60" +
                    " ORDER BY " + Utilidades.TABLA_DETALLE_AVANCE + "." + Utilidades.V_FECHAHORA6 + " DESC" +
                    " LIMIT 1";

            String[] selectionArgs = {String.valueOf(codigoJarra), vg.obtenerFechaActual()};
            Cursor cursor = db.rawQuery(query, selectionArgs);

            if (cursor.getCount() == 0) {
                validar = "";
            } else {
                if (cursor.moveToFirst()) {
                    String categoria = cursor.getString(cursor.getColumnIndexOrThrow(Utilidades.V_CATEGORIA6));
                    // Obtener la fecha y hora del registro
                    String fechaHoraRegistro = cursor.getString(cursor.getColumnIndexOrThrow(Utilidades.V_FECHAHORA6));
                    // Calcular la diferencia de tiempo en milisegundos
                    long tiempoEnMilisegundos = System.currentTimeMillis() - obtenerTiempoEnMilisegundos(fechaHoraRegistro);
                    milisegundos = tiempoEnMilisegundos;
                    //Mensaje("Tiempo Minutos : " + (tiempoEnMilisegundos / 60000) + " Tiempo a Validar Minutos : " + (vg.get_Tiempo_validacion_jarras() / 60000), 1);
                    if (tiempoEnMilisegundos > vg.get_Tiempo_validacion_jarras()) {
                        validar = "";
                    } else {
                        validar = categoria;
                    }
                }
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

    @RequiresApi(api = Build.VERSION_CODES.O)
    public static boolean contieneFechaActual(String input) {
        // Definir el patrón de la fecha: yyyy-MM-dd
        String regexFecha = "\\b(\\d{4})-(\\d{2})-(\\d{2})\\b";
        Pattern pattern = Pattern.compile(regexFecha);
        Matcher matcher = pattern.matcher(input);

        // Obtener la fecha actual
        LocalDate fechaActual = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        while (matcher.find()) {
            String fechaString = matcher.group();

            try {
                // Parsear la fecha extraída
                LocalDate fechaExtraida = LocalDate.parse(fechaString, formatter);

                // Comparar con la fecha actual
                if (fechaExtraida.equals(fechaActual)) {
                    return true;
                }
            } catch (DateTimeParseException e) {
                // Fecha inválida encontrada, continuar buscando
                System.out.println("=> Fecha inválida encontrada: " + fechaString);
            }
        }

        // Si no se encontró ninguna fecha que coincida con la actual
        return false;
    }

    long obtenerTiempoEnMilisegundos(String fechaHora) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        try {
            Date date = sdf.parse(fechaHora);
            return date.getTime();
        } catch (ParseException e) {
            e.printStackTrace();
            return 0;
        }
    }

    void Scan() {
        AtomicReference<String> barcodeResult = new AtomicReference<>(""); // Variable para almacenar el resultado del escaneo
        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();
        int resultCode = googleApiAvailability.isGooglePlayServicesAvailable(RegAvanceActivity_v2.this);
        if (resultCode != ConnectionResult.SUCCESS) {
            Mensaje("Error: Los servicios de Google Play no están disponibles", 1);
            return;
        }
        GmsBarcodeScannerOptions.Builder optionsBuilder = new GmsBarcodeScannerOptions.Builder();
        if (allowManualInput) {
            optionsBuilder.allowManualInput();
        }
        GmsBarcodeScanner gmsBarcodeScanner = GmsBarcodeScanning.getClient(RegAvanceActivity_v2.this, optionsBuilder.build());
        gmsBarcodeScanner.startScan()
                .addOnSuccessListener(barcode -> {
                    barcodeResult.set(barcode.getDisplayValue());
                    if (barcodeResult != null) {
                        String codigo = barcodeResult.toString();

                        String validarcategoria = VerificarCodigoJarra(codigo);

                        if (validarcategoria.length() == 0) {
                            String[] parameters = codigo.split("\\-"); // Split the string into an array based on "+" delimiter

                            boolean isEqualToToday = isDateEqualToToday(parameters[2].toString());

                            if(isEqualToToday){

                                Mensaje("Debe escanear una jarra con la fecha actual", 1);
                            }else{
                                if(ValidarLunes() || ValidarFechaEspecifica()){
                                    if(parameters[3].length()==8){
                                        Mensaje("QR no válido para el Día", 1);
                                        startService(new Intent(getApplicationContext(), ServReproductorError.class));
                                    }else{
                                        AgregarUnidad(codigo,  parameters[3], "IMPORTAR", parameters[1]);
                                    }

                                }else{
                                    if(parameters[0].length()==8){
                                        AgregarUnidad(codigo, parameters[0], ObtenerDatos(parameters[0]), parameters[1]);
                                    }else{
                                        Mensaje("QR no válido para el Día", 1);
                                        startService(new Intent(getApplicationContext(), ServReproductorError.class));
                                    }
                                }

                            }
                        } else {
                            Mensaje("La jarra ya tiene un avance registrado el día de hoy", 1);
                            startService(new Intent(getApplicationContext(), ServReproductorError.class));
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

    Boolean ValidarLunes() {
        // Obtener una instancia de Calendar con la fecha y hora actuales
        Calendar calendar = Calendar.getInstance();
        // Obtener el día de la semana actual (1 = domingo, 2 = lunes, etc.)
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);

        // Comprobar si el día de la semana es lunes
        return dayOfWeek == Calendar.MONDAY;
        //return  true;
    }
    public static boolean isDateEqualToToday(String dateStr) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        try {
            Date providedDate = dateFormat.parse(dateStr);
            Date currentDate = new Date();

            // Formatear ambas fechas para eliminar la diferencia de tiempo y solo comparar las fechas
            String providedDateStr = dateFormat.format(providedDate);
            String currentDateStr = dateFormat.format(currentDate);

            return providedDateStr.equals(currentDateStr);
        } catch (ParseException e) {
            // Si el formato de la fecha es incorrecto, considera que no es igual a la fecha actual
            return false;
        }
    }

    public void procesarPersonasYRegistrarUnidades() {
        // Conexión a la base de datos SQLite
        ConexionSQLiteHelper conn = new ConexionSQLiteHelper(this, vg.get_Bd(), null, 1);
        SQLiteDatabase db = null;
        try {
            db = conn.getReadableDatabase();

            // Consulta de los primeros 1000 registros de la tabla tbperonas
            String[] projection = {Utilidades.V_ID, Utilidades.V_NOMBRE};
            Cursor cursor = db.query(
                    Utilidades.TABLA_PERSONAS_NISIRA,  // Tabla
                    projection,                        // Columnas a obtener
                    null,                              // No hay condición WHERE
                    null,                              // No hay parámetros para la condición
                    null,                              // No hay agrupamiento
                    null,                              // No hay filtro de agrupamiento
                    null,                              // No hay orden
                    "3"                             // Limitar a los primeros 1000 registros
            );

            // Validar que las columnas existan antes de obtener los índices
            int dniIndex = cursor.getColumnIndex(Utilidades.V_ID);
            int nombreIndex = cursor.getColumnIndex(Utilidades.V_NOMBRE);

            // Verificar que los índices de las columnas son válidos (>= 0)
            if (dniIndex == -1 || nombreIndex == -1 ) {
                throw new SQLException("Error: Una o más columnas no existen en el cursor.");
            }

            // Iterar a través de los registros del cursor
            while (cursor.moveToNext()) {
                String dni = cursor.getString(dniIndex);
                String nombre = cursor.getString(nombreIndex);

                // Ejemplo del código QR a modificar
                String codqr = "75025940-43943733-2024-09-20-12";  // Este es el formato que mencionaste

                // Reemplazar los primeros 8 dígitos por el valor del `dni`
                if (codqr.length() >= 8 && dni != null && dni.length() == 8) {
                    codqr = dni + codqr.substring(8);
                }

                // Llamar a la función AgregarUnidad con los datos modificados
                AgregarUnidadMasiva(codqr, dni, nombre,vg.get_dni());  // Suponiendo que los parámetros son: codqr, dnicosechador, cosechador, codcaporal
            }

            // Cerrar el cursor al final
            cursor.close();
        } catch (SQLException e) {
            e.printStackTrace();
            Mensaje("Error al procesar registros: " + e.toString(), 2);
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }


    @SuppressLint("Range")
    void AgregarUnidad(String codqr, String dnicosechador, String cosechador, String codcaporal) {
        ConexionSQLiteHelper conn = new ConexionSQLiteHelper(this, vg.get_Bd(), null, 1);
        SQLiteDatabase db = conn.getWritableDatabase();
        try {
            db.beginTransaction();
            if (id_avance == 0) {
                // Sentencia SQL para la inserción de datos en la tabla tbavance
                ContentValues values = new ContentValues();
                values.put(Utilidades.V_FECHAHORA5, vg.obtenerFechaHoraActual());
                values.put(Utilidades.V_CODCOSECHADOR5, dnicosechador);
                values.put(Utilidades.V_DATOS_COSECHADOR5, cosechador);
                values.put(Utilidades.V_CODJABERO5, vg.get_dni());
                values.put(Utilidades.V_CODCAPORAL5, codcaporal);
                values.put(Utilidades.V_CODLOTE5, selectcodlote);
                values.put(Utilidades.V_VARIEDAD5, selectvariedad);
                values.put(Utilidades.V_CANTJABAS_NACIONAL5, 0.00);
                values.put(Utilidades.V_CANTJARRAS_NACIONAL5, 0);
                values.put(Utilidades.V_CANTJABAS_EXPORT5, 1.00);
                values.put(Utilidades.V_CANTJARRAS_EXPORT5, 1);
                values.put(Utilidades.V_CODGRUPO5, 0);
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
                    // Hacer algo con los valores obtenidos
                } else {
                    // No hay registros en la tabla
                }
                if (idavance == 0) {
                    Mensaje("No se pudo Registrar el Detalle del Avance", 1);
                } else {
                    ContentValues values2 = new ContentValues();
                    values2.put(Utilidades.V_CODAVANCE6, String.valueOf(idavance));
                    values2.put(Utilidades.V_CODJARRA6, codqr);
                    values2.put(Utilidades.V_FECHAHORA6, vg.obtenerFechaHoraActual());
                    values2.put(Utilidades.V_CATEGORIA6, "EXPORTACIÓN");
                    db.insert(Utilidades.TABLA_DETALLE_AVANCE, null, values2);
                }
            }
            // Confirma la transacción
            if (db.inTransaction()) {
                db.setTransactionSuccessful();
            }
            startService(new Intent(getApplicationContext(), ServReproductor.class));
            EscanearJarra();
            //DetalleUnidadesAvance.listado.clear();
            //Intent intent = new Intent();
            //intent.putExtra("codigo", "GUARDADO CORRECTAMENTE");
            //setResult(RESULT_OK, intent);
            //finish();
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

        //GuardarDespacho();
    }


    @SuppressLint("Range")
    void AgregarUnidadMasiva(String codqr, String dnicosechador, String cosechador, String codcaporal) {
        ConexionSQLiteHelper conn = new ConexionSQLiteHelper(this, vg.get_Bd(), null, 1);
        SQLiteDatabase db = conn.getWritableDatabase();
        try {
            db.beginTransaction();
            if (id_avance == 0) {
                // Sentencia SQL para la inserción de datos en la tabla tbavance
                ContentValues values = new ContentValues();
                values.put(Utilidades.V_FECHAHORA5, vg.obtenerFechaHoraActual());
                values.put(Utilidades.V_CODCOSECHADOR5, dnicosechador);
                values.put(Utilidades.V_DATOS_COSECHADOR5, cosechador);
                values.put(Utilidades.V_CODJABERO5, vg.get_dni());
                values.put(Utilidades.V_CODCAPORAL5, codcaporal);
                values.put(Utilidades.V_CODLOTE5, selectcodlote);
                values.put(Utilidades.V_VARIEDAD5, selectvariedad);
                values.put(Utilidades.V_CANTJABAS_NACIONAL5, 0.00);
                values.put(Utilidades.V_CANTJARRAS_NACIONAL5, 0);
                values.put(Utilidades.V_CANTJABAS_EXPORT5, 1.00);
                values.put(Utilidades.V_CANTJARRAS_EXPORT5, 1);
                values.put(Utilidades.V_CODGRUPO5, 0);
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
                    // Hacer algo con los valores obtenidos
                } else {
                    // No hay registros en la tabla
                }
                if (idavance == 0) {
                    Mensaje("No se pudo Registrar el Detalle del Avance", 1);
                } else {
                    ContentValues values2 = new ContentValues();
                    values2.put(Utilidades.V_CODAVANCE6, String.valueOf(idavance));
                    values2.put(Utilidades.V_CODJARRA6, codqr);
                    values2.put(Utilidades.V_FECHAHORA6, vg.obtenerFechaHoraActual());
                    values2.put(Utilidades.V_CATEGORIA6, "EXPORTACIÓN");
                    db.insert(Utilidades.TABLA_DETALLE_AVANCE, null, values2);
                }
            }
            // Confirma la transacción
            if (db.inTransaction()) {
                db.setTransactionSuccessful();
            }
            //startService(new Intent(getApplicationContext(), ServReproductor.class));
            //EscanearJarra();
            //DetalleUnidadesAvance.listado.clear();
            //Intent intent = new Intent();
            //intent.putExtra("codigo", "GUARDADO CORRECTAMENTE");
            //setResult(RESULT_OK, intent);
            //finish();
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

        //GuardarDespacho();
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
        return datos;
    }

    static Boolean ValidarFechaEspecifica() {
        // Obtener una instancia de Calendar con la fecha y hora actuales
        Calendar calendar = Calendar.getInstance();

        // Crear una instancia de Calendar para la fecha específica
        Calendar fechaEspecifica = Calendar.getInstance();
        fechaEspecifica.set(2024, Calendar.SEPTEMBER, 21); // Año, mes (0 basado), día

        // Comparar si la fecha actual es igual a la fecha específica
        return (calendar.get(Calendar.YEAR) == fechaEspecifica.get(Calendar.YEAR) &&
                calendar.get(Calendar.MONTH) == fechaEspecifica.get(Calendar.MONTH) &&
                calendar.get(Calendar.DAY_OF_MONTH) == fechaEspecifica.get(Calendar.DAY_OF_MONTH));
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CODIGO_INTENT) {
            if (resultCode == Activity.RESULT_OK) {
                if (data != null) {
                    String codigo = data.getStringExtra("codigo");
                    String validarcategoria = VerificarCodigoJarra(codigo);
                    String[] parameters = validarcategoria.split("\\-");
                    if (validarcategoria.length() == 0) {
                        if(ValidarLunes() || ValidarFechaEspecifica()){
                            if(parameters[3].length()==8){
                                Mensaje("QR no válido para el Día", 1);
                                startService(new Intent(getApplicationContext(), ServReproductorError.class));
                            }else{
                                AgregarUnidad(codigo,  parameters[3], "IMPORTAR", parameters[1]);
                            }

                        }else{
                            if(parameters[0].length()==8){
                                AgregarUnidad(codigo, parameters[0], ObtenerDatos(parameters[0]), parameters[1]);

                            }else{
                                Mensaje("QR no válido para el Día", 1);
                                startService(new Intent(getApplicationContext(), ServReproductorError.class));
                            }
                        }

                    } else {
                        Mensaje("La jarra ya tiene un avance registrado hace " + (milisegundos / 60000) + " minutos", 1);
                        startService(new Intent(getApplicationContext(), ServReproductorError.class));
                    }
                }
            }
        }
    }
}
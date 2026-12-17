package com.atalayafin.app.ui.seguimiento;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.atalayafin.app.R;
import com.atalayafin.app.model.Activo;
import com.atalayafin.app.model.PuntoPrecio;
import com.atalayafin.app.repository.CotizacionesRepository;
import com.atalayafin.app.ui.Formato;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.color.MaterialColors;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DetalleActivoFragment extends Fragment {

    // Vistas del layout
    private TextView tvSimbolo;
    private TextView tvNombre;
    private TextView tvPrecio;
    private TextView tvVariacion;
    private TextView tvMaximo;
    private TextView tvMinimo;
    private MaterialToolbar toolbar;

    private LineChart grafico;
    private TextView tvFuente;
    private TextView tvSinGrafico;
    private View tarjetaExtremos;

    // Datos del activo recibidos como argumentos
    private String idExterno;
    private String simbolo;
    private String nombre;
    private float precioActual;
    private float variacion24h;
    private float cambio24h;
    private float maximo24h;
    private float minimo24h;
    private String tipo;
    private String moneda;
    private boolean deEjemplo;

    // Empaqueta los datos de un activo para abrir esta pantalla
    public static Bundle crearArgumentos(Activo activo) {
        Bundle args = new Bundle();
        args.putString("idExterno",    activo.getId());
        args.putString("simbolo",      activo.getSimbolo());
        args.putString("nombre",       activo.getNombre());
        args.putFloat("precioActual",  (float) activo.getPrecioActual());
        args.putFloat("variacion24h",  (float) activo.getVariacion24h());
        args.putFloat("cambio24h",     (float) activo.getCambio24h());
        args.putFloat("maximo24h",     (float) activo.getMaximo24h());
        args.putFloat("minimo24h",     (float) activo.getMinimo24h());
        args.putString("tipo",         activo.getTipo());
        args.putString("moneda",       activo.getMoneda());
        args.putBoolean("deEjemplo",   activo.isDeEjemplo());
        return args;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(
                R.layout.fragment_detalle_activo, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Recoger los argumentos que llegan desde Seguimiento
        leerArgumentos();

        // 2. Obtener referencias a las vistas del layout
        obtenerReferencias(view);

        // 3. Pintar los datos en las vistas
        mostrarDatos();

        // 4. Configurar el botón de volver
        toolbar.setNavigationOnClickListener(v ->
                Navigation.findNavController(v).popBackStack());
    }

    private void leerArgumentos() {
        Bundle args = getArguments();
        if (args != null) {
            idExterno    = args.getString("idExterno", "");
            simbolo      = args.getString("simbolo", "");
            nombre       = args.getString("nombre", "");
            precioActual = args.getFloat("precioActual", 0f);
            variacion24h = args.getFloat("variacion24h", 0f);
            cambio24h    = args.getFloat("cambio24h", 0f);
            maximo24h    = args.getFloat("maximo24h", 0f);
            minimo24h    = args.getFloat("minimo24h", 0f);
            tipo         = args.getString("tipo", "cripto");
            moneda       = args.getString("moneda", "EUR");
            deEjemplo    = args.getBoolean("deEjemplo", false);
        }
    }

    private void obtenerReferencias(View view) {
        tvSimbolo     = view.findViewById(R.id.tvSimbolo);
        tvNombre      = view.findViewById(R.id.tvNombre);
        tvPrecio      = view.findViewById(R.id.tvPrecio);
        tvVariacion   = view.findViewById(R.id.tvVariacion);
        tvMaximo      = view.findViewById(R.id.tvMaximo);
        tvMinimo      = view.findViewById(R.id.tvMinimo);
        toolbar       = view.findViewById(R.id.toolbar);
        grafico       = view.findViewById(R.id.grafico);
        tvFuente      = view.findViewById(R.id.tvFuente);
        tvSinGrafico  = view.findViewById(R.id.tvSinGrafico);
        tarjetaExtremos = view.findViewById(R.id.tarjetaExtremos);
    }

    private void mostrarDatos() {
        tvSimbolo.setText(simbolo.toUpperCase(Locale.ROOT));
        tvNombre.setText(nombre);
        tvPrecio.setText(Formato.precio(precioActual, moneda));
        tvMaximo.setText(Formato.precio(maximo24h, moneda));
        tvMinimo.setText(Formato.precio(minimo24h, moneda));

        // Las divisas solo tienen un cambio al dia, sin maximo ni minimo
        tarjetaExtremos.setVisibility(maximo24h > 0 ? View.VISIBLE : View.GONE);

        tvVariacion.setText(Formato.variacion(variacion24h)
                + " (" + Formato.cambio(cambio24h, moneda) + ")");
        Formato.colorearVariacion(tvVariacion, variacion24h);

        // De donde sale el precio
        if (deEjemplo) {
            tvFuente.setText(R.string.detalle_fuente_ejemplo);
        } else if ("divisa".equals(tipo)) {
            tvFuente.setText(R.string.detalle_fuente_bce);
        } else {
            tvFuente.setText(R.string.detalle_fuente_coingecko);
        }

        cargarGrafico();
    }

    private void cargarGrafico() {
        // Mientras carga, el hueco del grafico queda vacio (por defecto avisa en ingles)
        grafico.setNoDataText("");

        new CotizacionesRepository().pedirHistorial(idExterno, tipo, simbolo, puntos -> {
            if (getView() == null) return; // se ha salido de la pantalla mientras cargaba

            if (puntos.size() < 2) {
                grafico.setVisibility(View.GONE);
                tvSinGrafico.setVisibility(View.VISIBLE);
            } else {
                configurarGrafico(puntos);
            }
        });
    }

    private void configurarGrafico(List<PuntoPrecio> historial) {
        // Colores del tema, para que el gráfico se lea también en modo oscuro
        int colorLinea = MaterialColors.getColor(
                grafico, androidx.appcompat.R.attr.colorPrimary);
        int colorTexto = MaterialColors.getColor(
                grafico, com.google.android.material.R.attr.colorOnSurfaceVariant);
        int colorRejilla = MaterialColors.getColor(
                grafico, com.google.android.material.R.attr.colorOutlineVariant);

        List<Entry> puntos = new ArrayList<>();
        for (int i = 0; i < historial.size(); i++) {
            puntos.add(new Entry(i, (float) historial.get(i).getPrecio()));
        }

        // Crear el conjunto de datos con estilo
        LineDataSet dataSet = new LineDataSet(puntos, getString(R.string.detalle_grafico_titulo));
        dataSet.setColor(colorLinea);
        dataSet.setLineWidth(2.5f);
        dataSet.setCircleColor(colorLinea);
        dataSet.setCircleRadius(4f);
        dataSet.setDrawCircleHole(false);
        dataSet.setValueTextSize(0f);          // ocultar valores sobre los puntos
        dataSet.setDrawFilled(true);           // relleno bajo la línea
        dataSet.setFillColor(colorLinea);
        dataSet.setFillAlpha(40);              // transparencia del relleno
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);  // curva suave

        // Aplicar al gráfico
        LineData data = new LineData(dataSet);
        grafico.setData(data);

        // Configuración general del gráfico
        Description desc = new Description();
        desc.setText("");                      // ocultar descripción
        grafico.setDescription(desc);
        grafico.getLegend().setEnabled(false); // ocultar leyenda
        grafico.setTouchEnabled(true);
        grafico.setDragEnabled(true);
        grafico.setScaleEnabled(true);
        grafico.setPinchZoom(true);

        // Eje X (días)
        XAxis ejeX = grafico.getXAxis();
        ejeX.setPosition(XAxis.XAxisPosition.BOTTOM);
        ejeX.setDrawGridLines(false);
        ejeX.setTextColor(colorTexto);
        ejeX.setAxisLineColor(colorRejilla);
        ejeX.setGranularity(1f);
        ejeX.setLabelCount(historial.size());
        ejeX.setValueFormatter(new ValueFormatter() {
            private final SimpleDateFormat formato =
                    new SimpleDateFormat("d/M", Locale.ROOT);

            @Override
            public String getFormattedValue(float value) {
                int indice = Math.round(value);
                if (indice < 0 || indice >= historial.size()) return "";
                // En las criptos, el ultimo punto es el precio de este momento
                if (indice == historial.size() - 1 && "cripto".equals(tipo)) {
                    return getString(R.string.detalle_ahora);
                }
                return formato.format(new Date(historial.get(indice).getFecha()));
            }
        });

        // Eje Y derecho (oculto)
        grafico.getAxisRight().setEnabled(false);

        // Eje Y izquierdo
        YAxis ejeY = grafico.getAxisLeft();
        ejeY.setDrawGridLines(true);
        ejeY.setTextColor(colorTexto);
        ejeY.setAxisLineColor(colorRejilla);
        ejeY.setGridColor(colorRejilla);

        ejeY.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return Formato.eje(value, dataSet.getYMax() - dataSet.getYMin());
            }
        });

        // Animación al cargar
        grafico.animateX(800);

        // Refrescar
        grafico.invalidate();
    }
}

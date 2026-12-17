package com.atalayafin.app.repository;

// Cotizaciones reales: criptomonedas de CoinGecko y divisas del BCE (Frankfurter). Las acciones
// y los ETF no tienen una fuente gratuita sin clave: conservan el precio de ejemplo de la BBDD.

import androidx.annotation.NonNull;

import com.atalayafin.app.model.Activo;
import com.atalayafin.app.model.HistorialCripto;
import com.atalayafin.app.model.HistorialDivisa;
import com.atalayafin.app.model.PuntoPrecio;
import com.atalayafin.app.network.ApiClient;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SortedMap;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CotizacionesRepository {

    private static final int DIAS = 7;

    // CoinGecko limita las llamadas por minuto: se reutiliza lo pedido hace poco. Es estatico
    // para que lo compartan las pantallas; solo se usa desde el hilo principal
    private static final long VIGENCIA_MS = TimeUnit.MINUTES.toMillis(2);
    private static final Map<String, Activo> cachePrecios = new HashMap<>();
    private static final Map<String, List<PuntoPrecio>> cacheHistorial = new HashMap<>();
    private static final Map<String, Long> caducidad = new HashMap<>();

    public interface OnHistorialListener {
        // Lista ordenada por fecha; vacia si no se ha podido obtener
        void onResultado(List<PuntoPrecio> puntos);
    }

    // Sustituye los precios de ejemplo por los reales y avisa al terminar. Si una fuente falla,
    // sus activos siguen marcados como de ejemplo
    public void actualizarPrecios(List<Activo> activos, Runnable alTerminar) {
        List<Activo> pendientes = new ArrayList<>();
        List<Activo> divisas = new ArrayList<>();

        for (Activo activo : activos) {
            if ("cripto".equals(activo.getTipo())) {
                if (vigente("precio:" + activo.getId())) {
                    copiarPrecio(cachePrecios.get(activo.getId()), activo);
                } else {
                    pendientes.add(activo);
                }
            } else if (esDivisa(activo.getTipo(), activo.getSimbolo())) {
                divisas.add(activo);
            }
        }

        // Cuenta las llamadas que faltan; con la ultima, avisa
        int[] faltan = {divisas.size() + (pendientes.isEmpty() ? 0 : 1)};
        if (faltan[0] == 0) {
            alTerminar.run();
            return;
        }
        Runnable unaMenos = () -> {
            if (--faltan[0] == 0) alTerminar.run();
        };

        if (!pendientes.isEmpty()) pedirCriptos(pendientes, unaMenos);
        for (Activo divisa : divisas) {
            pedirHistorial(divisa.getId(), divisa.getTipo(), divisa.getSimbolo(), puntos -> {
                aplicarCambioDivisa(divisa, puntos);
                unaMenos.run();
            });
        }
    }

    // Evolucion de los ultimos dias
    public void pedirHistorial(String id, String tipo, String simbolo,
                               OnHistorialListener listener) {
        if (vigente("historial:" + id)) {
            listener.onResultado(cacheHistorial.get(id));
        } else if ("cripto".equals(tipo)) {
            ApiClient.getCoinGeckoApi().getHistorial(id, "eur", DIAS)
                    .enqueue(new Respuesta<HistorialCripto>() {
                        @Override
                        void alRecibir(HistorialCripto cuerpo) {
                            entregarHistorial(id, convertir(cuerpo), listener);
                        }
                    });
        } else if (esDivisa(tipo, simbolo)) {
            // Solo hay cambio los dias laborables: se piden dias de mas para cubrir festivos
            Date desde = new Date(System.currentTimeMillis() - TimeUnit.DAYS.toMillis(2 * DIAS));
            ApiClient.getFrankfurterApi().getHistorial(formatoFecha().format(desde),
                            simbolo.substring(0, 3), simbolo.substring(3))
                    .enqueue(new Respuesta<HistorialDivisa>() {
                        @Override
                        void alRecibir(HistorialDivisa cuerpo) {
                            entregarHistorial(id,
                                    convertir(cuerpo, simbolo.substring(3)), listener);
                        }
                    });
        } else {
            listener.onResultado(new ArrayList<>());
        }
    }

    private void pedirCriptos(List<Activo> criptos, Runnable alTerminar) {
        StringBuilder ids = new StringBuilder();
        for (Activo cripto : criptos) {
            if (ids.length() > 0) ids.append(",");
            ids.append(cripto.getId());
        }

        ApiClient.getCoinGeckoApi()
                .getActivos("eur", ids.toString(), "market_cap_desc", criptos.size())
                .enqueue(new Respuesta<List<Activo>>() {
                    @Override
                    void alRecibir(List<Activo> reales) {
                        if (reales != null) {
                            for (Activo real : reales) {
                                cachePrecios.put(real.getId(), real);
                                guardarVigencia("precio:" + real.getId());
                            }
                            for (Activo cripto : criptos) {
                                if (vigente("precio:" + cripto.getId())) {
                                    copiarPrecio(cachePrecios.get(cripto.getId()), cripto);
                                }
                            }
                        }
                        alTerminar.run();
                    }
                });
    }

    private static void copiarPrecio(Activo origen, Activo destino) {
        destino.setPrecioActual(origen.getPrecioActual());
        destino.setVariacion24h(origen.getVariacion24h());
        destino.setCambio24h(origen.getCambio24h());
        destino.setMaximo24h(origen.getMaximo24h());
        destino.setMinimo24h(origen.getMinimo24h());
        destino.setDeEjemplo(false);
    }

    // El BCE publica un unico cambio diario: la variacion es respecto al dia laborable anterior
    // y no hay maximo ni minimo
    private static void aplicarCambioDivisa(Activo divisa, List<PuntoPrecio> puntos) {
        if (puntos.size() < 2) return;
        double ultimo = puntos.get(puntos.size() - 1).getPrecio();
        double anterior = puntos.get(puntos.size() - 2).getPrecio();

        divisa.setPrecioActual(ultimo);
        divisa.setCambio24h(ultimo - anterior);
        divisa.setVariacion24h((ultimo - anterior) / anterior * 100);
        divisa.setMaximo24h(0);
        divisa.setMinimo24h(0);
        divisa.setDeEjemplo(false);
    }

    private static List<PuntoPrecio> convertir(HistorialCripto historial) {
        List<PuntoPrecio> puntos = new ArrayList<>();
        if (historial == null || historial.getPrecios() == null) return puntos;
        for (List<Double> par : historial.getPrecios()) {
            puntos.add(new PuntoPrecio(par.get(0).longValue(), par.get(1)));
        }
        return puntos;
    }

    private static List<PuntoPrecio> convertir(HistorialDivisa historial, String destino) {
        List<PuntoPrecio> puntos = new ArrayList<>();
        if (historial == null || historial.getCambios() == null) return puntos;
        for (Map.Entry<String, SortedMap<String, Double>> dia
                : historial.getCambios().entrySet()) {
            Double cambio = dia.getValue().get(destino);
            try {
                Date fecha = formatoFecha().parse(dia.getKey());
                if (cambio != null && fecha != null) {
                    puntos.add(new PuntoPrecio(fecha.getTime(), cambio));
                }
            } catch (ParseException e) {
                // Fecha con formato inesperado: se omite ese dia
            }
        }
        return new ArrayList<>(puntos.subList(Math.max(0, puntos.size() - DIAS), puntos.size()));
    }

    private static void entregarHistorial(String id, List<PuntoPrecio> puntos,
                                          OnHistorialListener listener) {
        if (!puntos.isEmpty()) {
            cacheHistorial.put(id, puntos);
            guardarVigencia("historial:" + id);
        }
        listener.onResultado(puntos);
    }

    private static boolean vigente(String clave) {
        Long hasta = caducidad.get(clave);
        return hasta != null && System.currentTimeMillis() < hasta;
    }

    private static void guardarVigencia(String clave) {
        caducidad.put(clave, System.currentTimeMillis() + VIGENCIA_MS);
    }

    // Las divisas se identifican por los dos codigos seguidos: EURUSD
    private static boolean esDivisa(String tipo, String simbolo) {
        return "divisa".equals(tipo) && simbolo != null && simbolo.length() == 6;
    }

    private static SimpleDateFormat formatoFecha() {
        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        formato.setTimeZone(TimeZone.getTimeZone("UTC"));
        return formato;
    }

    // Une los tres finales posibles de una llamada: datos, o null si hay error o no hay red
    private abstract static class Respuesta<T> implements Callback<T> {

        abstract void alRecibir(T cuerpo);

        @Override
        public void onResponse(@NonNull Call<T> call, @NonNull Response<T> response) {
            alRecibir(response.isSuccessful() ? response.body() : null);
        }

        @Override
        public void onFailure(@NonNull Call<T> call, @NonNull Throwable t) {
            alRecibir(null);
        }
    }
}

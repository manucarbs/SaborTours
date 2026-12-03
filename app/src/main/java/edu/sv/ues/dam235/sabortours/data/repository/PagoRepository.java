package edu.sv.ues.dam235.sabortours.data.repository;

import android.os.Handler;
import android.os.Looper;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import edu.sv.ues.dam235.sabortours.BuildConfig;

/**
 * Cobros en modo de pruebas de Stripe.
 * Solo para demostración: la clave secreta de PRUEBAS vive en local.properties y viaja dentro
 * de la app. En producción este paso lo haría un servidor propio; una clave real nunca debe
 * estar en la aplicación.
 */
public class PagoRepository {

    public interface Respuesta {
        void ok(String clientSecret);
        void error(String mensaje);
    }

    private static final ExecutorService RED = Executors.newSingleThreadExecutor();
    private static final Handler PRINCIPAL = new Handler(Looper.getMainLooper());

    /** Solo funciona con claves de pruebas; si alguien pone una clave real, el pago se bloquea. */
    public static boolean configurado() {
        return BuildConfig.STRIPE_PUBLISHABLE_KEY.startsWith("pk_test_")
                && BuildConfig.STRIPE_SECRET_KEY.startsWith("sk_test_");
    }

    /** Crea el cobro en Stripe y devuelve el "client secret" que necesita la hoja de pago. */
    public static void crearIntento(int centavos, String descripcion, String restauranteId, Respuesta cb) {
        RED.execute(() -> {
            HttpURLConnection con = null;
            try {
                String cuerpo = "amount=" + centavos
                        + "&currency=usd"
                        + "&payment_method_types[]=card"
                        + "&description=" + URLEncoder.encode(descripcion, "UTF-8")
                        + "&metadata[restauranteId]=" + URLEncoder.encode(restauranteId, "UTF-8");

                con = (HttpURLConnection) new URL("https://api.stripe.com/v1/payment_intents").openConnection();
                con.setRequestMethod("POST");
                con.setConnectTimeout(15000);
                con.setReadTimeout(15000);
                con.setDoOutput(true);
                con.setRequestProperty("Authorization", "Bearer " + BuildConfig.STRIPE_SECRET_KEY);
                con.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                try (OutputStream os = con.getOutputStream()) {
                    os.write(cuerpo.getBytes(StandardCharsets.UTF_8));
                }

                int codigo = con.getResponseCode();
                InputStream is = codigo < 400 ? con.getInputStream() : con.getErrorStream();
                JSONObject json = new JSONObject(leer(is));

                if (codigo >= 400) {
                    JSONObject e = json.optJSONObject("error");
                    String msg = e != null ? e.optString("message", "Error de la pasarela") : "Error de la pasarela";
                    PRINCIPAL.post(() -> cb.error(msg));
                    return;
                }
                String secreto = json.getString("client_secret");
                PRINCIPAL.post(() -> cb.ok(secreto));
            } catch (Exception e) {
                PRINCIPAL.post(() -> cb.error("No se pudo conectar con la pasarela de pago. Revisa tu conexión."));
            } finally {
                if (con != null) con.disconnect();
            }
        });
    }

    private static String leer(InputStream is) throws Exception {
        if (is == null) return "{}";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = br.readLine()) != null) sb.append(linea);
        }
        return sb.toString();
    }

    /** "pi_123_secret_abc" -> "pi_123" */
    public static String idDeIntento(String clientSecret) {
        return clientSecret.split("_secret_")[0];
    }
}
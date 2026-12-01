package edu.sv.ues.dam235.sabortours.util;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import org.junit.Before;
import edu.sv.ues.dam235.sabortours.data.local.Restaurante;

public class FiltroRestaurantesTest {

    private static Restaurante rest(String id, String nombre, String categoria, String categorias, String menu) {
        Restaurante r = new Restaurante();
        r.id = id;
        r.nombre = nombre;
        r.categoria = categoria;
        r.categorias = categorias;
        r.menuClaves = menu;
        return r;
    }

    private final Restaurante ana = rest("ana", "La Pupusería de Ana", "Otros", "otros", "");
    private final Restaurante cafe = rest("cafe", "Café Santa Tecla", "Cafés", "cafes", "pastel|capuchino");
    private final Restaurante taqueria = rest("taco", "El Rincón", "Otros", "mexicana|otros", "tacos|horchata");
    private final Restaurante viejo = rest("viejo", "Doña Lupe", "Típica", "", "");   // sin lista nueva
    private final List<Restaurante> todos = Arrays.asList(ana, cafe, taqueria, viejo);

    private static void assertIds(List<Restaurante> res, String... ids) {
        assertEquals(ids.length, res.size());
        for (String id : ids) {
            boolean esta = false;
            for (Restaurante r : res) if (r.id.equals(id)) esta = true;
            assertEquals("Falta " + id, true, esta);
        }
    }

    @Test public void pupusasEncuentraLaPupuseria() {
        assertIds(FiltroRestaurantes.aplicar(todos, "Todos", "Pupusas", false), "ana", "viejo");
    }

    @Test public void ignoraTildesYMayusculas() {
        assertIds(FiltroRestaurantes.aplicar(todos, "Todos", "PUPUSERÍA", false), "ana", "viejo");
    }

    @Test public void funcionaMientrasSeEscribe() {
        assertIds(FiltroRestaurantes.aplicar(todos, "Todos", "pupu", false), "ana", "viejo");
    }

    @Test public void buscaEnElMenu() {
        assertIds(FiltroRestaurantes.aplicar(todos, "Todos", "taco", false), "taco");
    }

    @Test public void todasLasPalabrasDebenCoincidir() {
        assertIds(FiltroRestaurantes.aplicar(todos, "Todos", "pupusas ana", false), "ana");
        assertIds(FiltroRestaurantes.aplicar(todos, "Todos", "pupusas sushi", false));
    }

    @Test public void filtraPorCategoriaConVariasCategorias() {
        assertIds(FiltroRestaurantes.aplicar(todos, "Cafés", "", false), "cafe");
        assertIds(FiltroRestaurantes.aplicar(todos, "Mexicana", "", false), "taco");
    }

    @Test public void registroViejoUsaSuCategoriaUnica() {
        assertIds(FiltroRestaurantes.aplicar(todos, "Típica", "", false), "viejo");
    }

    @Test public void sinTextoNiCategoriaDevuelveTodos() {
        assertEquals(4, FiltroRestaurantes.aplicar(todos, "Todos", "", false).size());
    }

    @Before
    public void ubicacionPorDefecto() {
        Ubicacion.lat = 13.6769;
        Ubicacion.lng = -89.2797;
    }

    private static Restaurante conPlan(String id, String plan, double lat, double lng, double rating) {
        Restaurante r = rest(id, id, "Otros", "otros", "");
        r.plan = plan;
        r.latitud = lat;
        r.longitud = lng;
        r.rating = rating;
        return r;
    }

    private static String ordenIds(List<Restaurante> res) {
        StringBuilder sb = new StringBuilder();
        for (Restaurante r : res) sb.append(r.id).append(' ');
        return sb.toString().trim();
    }

    @Test public void inicioPrimeroLaZonaCercanaYElPlanMasAlto() {
        Restaurante basicoCerca = conPlan("basico", "basico", 13.6775, -89.2797, 4.9);      // ~0,1 km
        Restaurante premiumCerca = conPlan("premium", "premium", 13.6859, -89.2797, 3.0);   // ~1,0 km
        Restaurante standardCerca = conPlan("standard", "standard", 13.6769, -89.2617, 3.0); // ~1,9 km
        Restaurante premiumLejos = conPlan("lejos", "premium", 13.8000, -89.2797, 5.0);     // ~13 km
        List<Restaurante> lista = Arrays.asList(premiumLejos, basicoCerca, standardCerca, premiumCerca);

        assertEquals("premium standard basico lejos",
                ordenIds(FiltroRestaurantes.aplicarInicio(lista, "Todos", "")));
    }

    @Test public void exploraOrdenaPorRatingSinImportarElPlan() {
        Restaurante basicoCerca = conPlan("basico", "basico", 13.6775, -89.2797, 4.9);
        Restaurante premiumCerca = conPlan("premium", "premium", 13.6859, -89.2797, 3.0);
        Restaurante standardCerca = conPlan("standard", "standard", 13.6769, -89.2617, 3.0);
        List<Restaurante> lista = Arrays.asList(premiumCerca, standardCerca, basicoCerca);

        assertEquals("basico premium standard",
                ordenIds(FiltroRestaurantes.aplicar(lista, "Todos", "", true)));
    }
}
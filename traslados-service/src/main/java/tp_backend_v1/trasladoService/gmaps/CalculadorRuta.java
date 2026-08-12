package tp_backend_v1.trasladoService.gmaps;

import com.google.maps.GeoApiContext;
import com.google.maps.DistanceMatrixApi;
import com.google.maps.model.DistanceMatrix;
import com.google.maps.model.LatLng;
import com.google.maps.model.TravelMode;
import com.google.maps.model.DistanceMatrixElementStatus;

public class CalculadorRuta {

    public static void main(String[] args) {

        String apiKey = System.getenv("GOOGLE_MAPS_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            System.err.println("Falta configurar la API Key de Google Maps. Defina la variable de entorno GOOGLE_MAPS_API_KEY.");
            return;
        }

        LatLng origen = new LatLng(-31.41669, -64.18385);
        LatLng destino = new LatLng(-34.60374, -58.38153);

        GeoApiContext contexto = null;

        try {
            contexto = new GeoApiContext.Builder()
                .apiKey(apiKey)
                .build();

            System.out.println("Calculando distancia entre Córdoba y Buenos Aires...");

            DistanceMatrix matrix = DistanceMatrixApi.newRequest(contexto)
                    .origins(origen)
                    .destinations(destino)
                    .mode(TravelMode.DRIVING)
                    .await();

            if (matrix.rows.length > 0 && matrix.rows[0].elements.length > 0) {

                if (matrix.rows[0].elements[0].status == DistanceMatrixElementStatus.OK) {

                    String distancia = matrix.rows[0].elements[0].distance.humanReadable;
                    String duracion = matrix.rows[0].elements[0].duration.humanReadable;

                    System.out.println("--- ¡Resultado Obtenido! ---");
                    System.out.println("Distancia: " + distancia);
                    System.out.println("Duración estimada: " + duracion);
                    System.out.println("Dirección Origen: " + matrix.originAddresses[0]);
                    System.out.println("Dirección Destino: " + matrix.destinationAddresses[0]);

                } else {
                    System.out.println("No se pudo calcular la ruta. Estado: " + matrix.rows[0].elements[0].status);
                }

            } else {
                System.out.println("No se recibieron resultados de la API.");
            }

        } catch (Exception e) {
            System.err.println("Error al conectar con la API de Google Maps:");
            e.printStackTrace();

        } finally {
            if (contexto != null) {
                contexto.shutdown();
            }
        }
    }
}

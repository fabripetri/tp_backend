package tp_backend_v1.trasladoService.gmaps;

import com.google.maps.DistanceMatrixApi;
import com.google.maps.GeoApiContext;
import com.google.maps.model.DistanceMatrix;
import com.google.maps.model.LatLng;
import com.google.maps.model.TravelMode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.IOException;

@Service
public class GmapsService {

    @Value("${google.maps.apiKey}")
    private String apiKey;

    private GeoApiContext context;

    @PostConstruct
    private void init() {
        if (apiKey == null || apiKey.isBlank() || apiKey.equals("TU_API_KEY_AQUI")) {
            throw new IllegalStateException("La API Key de Google Maps no está configurada. " +
                    "Por favor, defina 'google.maps.apiKey' en su application.properties o " +
                    "como una variable de entorno GOOGLE_MAPS_API_KEY.");
        }
        this.context = new GeoApiContext.Builder()
                .apiKey(apiKey)
                .build();
    }

    public DistanceMatrix calcularDistancia(LatLng origen, LatLng destino) throws Exception {
        return DistanceMatrixApi.newRequest(context)
                .origins(origen)
                .destinations(destino)
                .mode(TravelMode.DRIVING)
                .await();
    }

    @PreDestroy
    private void shutdown() {
        if (this.context != null) {
            try {
                this.context.close();
            } catch (IOException e) {
                // Ignorado o logueado según corresponda
            }
        }
    }
}

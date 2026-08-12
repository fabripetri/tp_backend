package tp_backend_v1.trasladoService.gmaps;

import com.google.maps.DirectionsApi;
import com.google.maps.GeoApiContext;
import com.google.maps.model.DirectionsResult;
import com.google.maps.model.LatLng;
import com.google.maps.model.TravelMode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tp_backend_v1.trasladoService.gmaps.dtos.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GmapsRoutingService { // Renombrado de GmapsDistanceService

    private final String apiKey;

    public GmapsRoutingService(@Value("${google.maps.apiKey:}") String apiKey) {
        this.apiKey = apiKey;
    }

    public RutaDetalladaDto calcularRutaOptimizada(RutaRequestDto req) throws Exception {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("Google Maps API key no configurada.");
        }

        GeoApiContext context = new GeoApiContext.Builder().apiKey(apiKey).build();

        try {
            LatLng origen = new LatLng(req.getOrigenLat(), req.getOrigenLng());
            LatLng destino = new LatLng(req.getDestinoLat(), req.getDestinoLng());

            LatLng[] waypoints = req.getWaypoints().stream()
                    .map(wp -> new LatLng(wp.getLat(), wp.getLng()))
                    .toArray(LatLng[]::new);

            DirectionsResult result = DirectionsApi.newRequest(context)
                    .origin(origen)
                    .destination(destino)
                    .mode(parseMode(req.getModo()))
                    .waypoints(waypoints)
                    .optimizeWaypoints(true)
                    .await();

            if (result.routes == null || result.routes.length == 0) {
                throw new IllegalStateException("No se encontraron rutas de Google Maps.");
            }

            var route = result.routes[0];
            long totalDistance = 0;
            long totalDuration = 0;

            List<TramoGmapsDto> tramosList = new ArrayList<>();
            for (var leg : route.legs) {
                totalDistance += leg.distance.inMeters;
                totalDuration += leg.duration.inSeconds;
                tramosList.add(TramoGmapsDto.builder()
                        .distanciaMetros(leg.distance.inMeters)
                        .duracionSegundos(leg.duration.inSeconds)
                        .direccionInicio(leg.startAddress)
                        .direccionFin(leg.endAddress)
                        .latLngInicio(new LocationDto(leg.startLocation.lat, leg.startLocation.lng))
                        .latLngFin(new LocationDto(leg.endLocation.lat, leg.endLocation.lng))
                        .build());
            }

            return RutaDetalladaDto.builder()
                    .distanciaTotalMetros(totalDistance)
                    .duracionTotalSegundos(totalDuration)
                    .polylineGeneral(route.overviewPolyline.getEncodedPath())
                    .waypointOrder(Arrays.stream(route.waypointOrder).boxed().collect(Collectors.toList()))
                    .tramos(tramosList)
                    .build();
        } finally {
            context.shutdown();
        }
    }

    private TravelMode parseMode(String modo) {
        if (modo == null || modo.isBlank()) return TravelMode.DRIVING;
        try {
            return TravelMode.valueOf(modo.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return TravelMode.DRIVING;
        }
    }
}

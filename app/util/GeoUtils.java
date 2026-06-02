package com.mindway.app.util;

import java.util.List;

// Matemáticas complexas da ESFERA do Planeta Terra. Como a terra bate curva, Pitagoras normal não funciona bem p/ longas distâncias!
public final class GeoUtils {

    private static final double RAIO_TERRA_KM = 6371.0;

    private GeoUtils() {}

    // Formula mágica de Haversine: Calcula a linha reta exata num globo entre você e a Bike do Itaú (Em km)
    public static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1); // Converte eixo em radianos curvos
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return RAIO_TERRA_KM * c; // Curvatura x Raio Terrestre
    }

    // Calcula o "Rumo" (Azimute) da bússola. Ex: O destino tá no ângulo 80º Nordeste em relação a você 
    public static double calcularBearing(double lat1, double lon1, double lat2, double lon2) {
        double lat1Rad = Math.toRadians(lat1);
        double lat2Rad = Math.toRadians(lat2);
        double dLonRad = Math.toRadians(lon2 - lon1);

        double y = Math.sin(dLonRad) * Math.cos(lat2Rad);
        double x = Math.cos(lat1Rad) * Math.sin(lat2Rad)
                - Math.sin(lat1Rad) * Math.cos(lat2Rad) * Math.cos(dLonRad);

        double bearingRad = Math.atan2(y, x);
        // Normaliza para 0-360º de bussola
        return (Math.toDegrees(bearingRad) + 360) % 360;
    }

    // Compara dois angulos de bussola pra ver se eles tão olhando pra um canto parecido (Pra pessoa não ir buscar uma bike no contra-fluxo)
    public static boolean bearingDentroTolerancia(double bearing1, double bearing2, double toleranciaGraus) {
        double diferenca = Math.abs(bearing1 - bearing2);
        if (diferenca > 180) { // Se deu uma volta maior q 180, inverte a conta
            diferenca = 360 - diferenca;
        }
        return diferenca <= toleranciaGraus;
    }

    // BoudingBox em Rota: Acha o Retângulo invisível que engloba toda a Viagem desenhada no mapa (O Ponto mais a norte, sul, leste oeste de todos)
    public static double[] calcularBbox(List<double[]> coordenadas, double bufferKm) {
        if (coordenadas == null || coordenadas.isEmpty()) {
            return new double[]{
                    ConstantesApp.LAT_SAO_PAULO - 0.01,
                    ConstantesApp.LON_SAO_PAULO - 0.01,
                    ConstantesApp.LAT_SAO_PAULO + 0.01,
                    ConstantesApp.LON_SAO_PAULO + 0.01
            };
        }

        double minLat = Double.MAX_VALUE;
        double minLon = Double.MAX_VALUE;
        double maxLat = -Double.MAX_VALUE;
        double maxLon = -Double.MAX_VALUE;

        for (double[] ponto : coordenadas) {
            minLat = Math.min(minLat, ponto[0]);
            minLon = Math.min(minLon, ponto[1]);
            maxLat = Math.max(maxLat, ponto[0]);
            maxLon = Math.max(maxLon, ponto[1]);
        }

        // Converte o buffer de km para graus (aproximação válida para latitudes brasileiras)
        double bufferGraus = bufferKm / 111.0;
        return new double[]{
                minLat - bufferGraus,
                minLon - bufferGraus,
                maxLat + bufferGraus,
                maxLon + bufferGraus
        };
    }

    
    public static boolean pontoDentroDoRaio(
            double latPonto, double lonPonto,
            double latCentro, double lonCentro,
            double raioMetros) {
        double distanciaKm = haversineKm(latPonto, lonPonto, latCentro, lonCentro);
        return distanciaKm * 1000 <= raioMetros;
    }

    
    public static double[] interpolarPonto(double lat1, double lon1, double lat2, double lon2, double fracao) {
        return new double[]{
                lat1 + (lat2 - lat1) * fracao,
                lon1 + (lon2 - lon1) * fracao
        };
    }
}

package com.mindway.app.util;

import com.mindway.app.modelo.TipoRota;


// Nosso motor Gamificado que converte os KMs percorridos daquele dia em Cal/CO2 Evitado
public final class CalculadorSustentabilidade {

    private CalculadorSustentabilidade() {}

    // A Mágica do TCC: Compara com o pior (Carro).
    public static double calcularCO2Evitado(double distanciaKm, TipoRota tipo) {
        switch (tipo) {
            case VERDE:
                // Bike/patinete: zero emissões → todo CO₂ do carro é evitado! Lucro de 100%
                return distanciaKm * ConstantesApp.CO2_CARRO_G_POR_KM;
            case ECONOMICA:
                // Transporte público (Ônibus): Você economizou a diferença entre poluir sozinho vs poluir coletivamente
                return distanciaKm * (ConstantesApp.CO2_CARRO_G_POR_KM - ConstantesApp.CO2_ONIBUS_G_POR_KM);
            case RAPIDA:
                // Carro não evita nada (Desponta 0g evitado, você é o vilão KKK)
                return 0.0;
            default:
                return 0.0;
        }
    }

    // Usado na tela de Resultados da aba de saúde
    public static double calcularCalorias(double distanciaKm, TipoRota tipo) {
        switch (tipo) {
            case VERDE:
                // Rota verde: mistura de caminhada até a bicicleta e bike — a matemática oficial puxa uma média das duas fisicas
                return distanciaKm * ((ConstantesApp.CALORIAS_CAMINHADA_POR_KM + ConstantesApp.CALORIAS_BIKE_POR_KM) / 2);
            case ECONOMICA:
                // Ônibus: Considera-se que você andou do ponto de Onibus até sua casa (uns 20% do trajeto é caminhando)
                return distanciaKm * 0.2 * ConstantesApp.CALORIAS_CAMINHADA_POR_KM;
            case RAPIDA:
                return 0.0; // Sedentário total de carro
            default:
                return 0.0;
        }
    }

    // Gera a MOEDA Verde do App
    public static int calcularPontos(double distanciaKm, TipoRota tipo) {
        switch (tipo) {
            case VERDE:
                return (int) (distanciaKm * ConstantesApp.PONTOS_BIKE_COMPARTILHADA_POR_KM); // Super Recompensa
            case ECONOMICA:
                return (int) (distanciaKm * ConstantesApp.PONTOS_ONIBUS_POR_KM); // Recompensa normal
            case RAPIDA:
                return 0;
            default:
                return 0;
        }
    }

    
    public static String formatarCO2(double gramas) {
        if (gramas < 1000) {
            return String.format("%.0f g", gramas);
        } else {
            return String.format("%.1f kg", gramas / 1000);
        }
    }
}

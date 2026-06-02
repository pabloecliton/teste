package com.mindway.app.modelo;

import com.mindway.app.util.ConstantesApp;


// Modais são "Meios de Transporte". Essa classe é vital para fazer todo o cálculo calórico e de Pegada Ecológica (Carbono)
public enum TipoModal {

    // (String Bonita, Código RGB Hex da Cor, Tabela de Pontos, Poluentes que ele emite) 
    CAMINHADA("Caminhada", "#64748B",
            ConstantesApp.PONTOS_CAMINHADA_POR_KM, 0.0), // Zero Poluição emitída pela caminhada.

    BICICLETA("Bicicleta", "#FF9800",
            ConstantesApp.PONTOS_BIKE_POR_KM, 0.0),

    BIKE_COMPARTILHADA("Bike Compartilhada", "#4CAF50",
            ConstantesApp.PONTOS_BIKE_COMPARTILHADA_POR_KM, 0.0),

    CARRO("Carro", "#F44336",
            ConstantesApp.PONTOS_CARRO_POR_KM, ConstantesApp.CO2_CARRO_G_POR_KM), // Pior poluente e 0 Pontos de progresso.

    ONIBUS("Ônibus", "#2196F3",
            ConstantesApp.PONTOS_ONIBUS_POR_KM, ConstantesApp.CO2_ONIBUS_G_POR_KM),

    METRO("Metrô", "#9C27B0",
            ConstantesApp.PONTOS_ONIBUS_POR_KM, 30.0), // Trem emite alguma coisa, baseado em energia elétrica da rede urbana

    PATINS("Patins", "#00BCD4",
            ConstantesApp.PONTOS_BIKE_POR_KM, 0.0);

    private final String rotulo;
    private final String corHex;
    private final int pontosPerKm;
    private final double co2PerKm;

    TipoModal(String rotulo, String corHex, int pontosPerKm, double co2PerKm) {
        this.rotulo = rotulo;
        this.corHex = corHex;
        this.pontosPerKm = pontosPerKm;
        this.co2PerKm = co2PerKm;
    }

    public String getRotulo() { return rotulo; }
    public String getCorHex() { return corHex; }
    // As Telas pegam esses valores puxados da Classe global `ConstantesApp` para evitar espalhar números soltos pelo projeto
    public int getPontosPerKm() { return pontosPerKm; }
    public double getCo2PerKm() { return co2PerKm; }
}

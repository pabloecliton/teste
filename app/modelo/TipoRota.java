package com.mindway.app.modelo;


// Enum: Uma classe de constantes fixas que representam os pilares principais de locomoção do App.
public enum TipoRota {

    // A PÉ / BIKE: O foco do app. É desenhada em verde, e o perfil da API (OSRM) é "foot" (pedestre)
    VERDE("Rota Verde", "#4CAF50", "foot"),

    // CARRO: Opção menos sustentável mas mantida por conveniência (Vermelha), perfil "driving" (motorizado)
    RAPIDA("Rota Rápida", "#F44336", "driving"),

    // TRANSPORTE PÚBLICO: Mista (Azul). Caminha até a estação, pega o ônibus etc.
    ECONOMICA("Rota Econômica", "#2196F3", "foot");

    // Atributos de cada Enum
    private final String rotulo; // Nome bonitinho que aparece na tela
    private final String corHex; // Código Hexadecimal pra pintar a linha no mapa
    private final String perfilOsrm; // Chave literal exigida pelo servidor OSRM p/ calcular

    // Construtor interno do Enum
    TipoRota(String rotulo, String corHex, String perfilOsrm) {
        this.rotulo = rotulo;
        this.corHex = corHex;
        this.perfilOsrm = perfilOsrm;
    }

    // Retorna string bonitinha (Ex: "Rota Verde")
    public String getRotulo() {
        return rotulo;
    }

    // Retorna a cor (#4CAF50)
    public String getCorHex() {
        return corHex;
    }

    // Retorna chave 'driving' ou 'foot'.
    public String getPerfilOsrm() {
        return perfilOsrm;
    }
}

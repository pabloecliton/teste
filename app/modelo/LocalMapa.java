package com.mindway.app.modelo;


// Representa um "Alvo" textual no mapa (Ex: A rua que a pessoa pesquisou "Av Paulista")
public class LocalMapa {

    private String id;
    private String nome; // "Rua Quinze de Novembro"
    private String enderecoCompleto; // "Rua Quinze de Novembro, Centro, Curitiba, Paraná..."
    // Coordenadas Vitais
    private double latitude;
    private double longitude;

    // Construtor vazio essencial para Firebase/JSON parsers deserializarem essa classe corretamente.
    public LocalMapa() {}

    // Construtor humano padrão quando NÓS montamos esse objeto através de algum clique.
    public LocalMapa(String id, String nome, String enderecoCompleto, double latitude, double longitude) {
        this.id = id;
        this.nome = nome;
        this.enderecoCompleto = enderecoCompleto;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // ─── Getters e Setters (Padrão de encapsulamento para classes Pojo/Modelo) ──────────

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEnderecoCompleto() { return enderecoCompleto; }
    public void setEnderecoCompleto(String enderecoCompleto) { this.enderecoCompleto = enderecoCompleto; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    @Override
    // Sobrescrita útil para quando jogamos essa classe num Print ou Log de debug no terminal.
    public String toString() {
        return nome != null ? nome : enderecoCompleto;
    }
}

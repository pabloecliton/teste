package com.mindway.app.modelo;


// Objeto com cara exata da API CityBikes externa, informando como as bicicletas publicas estão agorainha
public class EstacaoBike {

    private String id;
    private String nome;
    private double latitude;
    private double longitude;
    // Útil no futuro pra saber se a estação no mapa ta vazia ou lotada
    private int bikesDisponiveis;
    private int vagasDisponiveis;

    public EstacaoBike() {}

    public EstacaoBike(String id, String nome, double latitude, double longitude,
                       int bikesDisponiveis, int vagasDisponiveis) {
        this.id = id;
        this.nome = nome;
        this.latitude = latitude;
        this.longitude = longitude;
        this.bikesDisponiveis = bikesDisponiveis;
        this.vagasDisponiveis = vagasDisponiveis;
    }

    
    public boolean temBikesDisponiveis() {
        return bikesDisponiveis > 0;
    }

    
    public boolean temVagasDisponiveis() {
        return vagasDisponiveis > 0;
    }

    
    public int getCapacidadeTotal() {
        return bikesDisponiveis + vagasDisponiveis;
    }

    // ─── Getters e Setters ───────────────────────────────────────────────────

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public int getBikesDisponiveis() { return bikesDisponiveis; }
    public void setBikesDisponiveis(int bikesDisponiveis) { this.bikesDisponiveis = bikesDisponiveis; }

    public int getVagasDisponiveis() { return vagasDisponiveis; }
    public void setVagasDisponiveis(int vagasDisponiveis) { this.vagasDisponiveis = vagasDisponiveis; }
}

package com.mindway.app.modelo;

import java.util.List;


// Uma rota inteira é feita de fatias chamadas de Segmentos, cada segmento tem um tipo (Ex: ande 20% pé aqui, dps 80% bike)
public class SegmentoRota {

    private TipoModal tipoModal;
    
    // Lista gigante de pontinhos com [Lat, Lon] para desenhar aquela cobrinha azul (Polilyne) que curva nas ruas
    private List<double[]> coordenadas;
    private double distancia; // metros exatos desse mini trecho
    private double duracao;   // segundos que leva pra fazer esse trequinho

    public SegmentoRota() {}

    public SegmentoRota(TipoModal tipoModal, List<double[]> coordenadas, double distancia, double duracao) {
        this.tipoModal = tipoModal;
        this.coordenadas = coordenadas;
        this.distancia = distancia;
        this.duracao = duracao;
    }

    public TipoModal getTipoModal() { return tipoModal; }
    public void setTipoModal(TipoModal tipoModal) { this.tipoModal = tipoModal; }

    public List<double[]> getCoordenadas() { return coordenadas; }
    public void setCoordenadas(List<double[]> coordenadas) { this.coordenadas = coordenadas; }

    public double getDistancia() { return distancia; }
    public void setDistancia(double distancia) { this.distancia = distancia; }

    public double getDuracao() { return duracao; }
    public void setDuracao(double duracao) { this.duracao = duracao; }
}

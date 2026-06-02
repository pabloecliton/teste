package com.mindway.app.modelo;

import java.util.ArrayList;
import java.util.List;


// Classe super densa gerada pela união de todos os cálculos do Aplicativo na hora de montar um Roteiro!
public class RotaCalculada {

    private TipoRota tipo; // Ex: TipoRota.ECONOMICA
    // Muitas vezes uma Rota Verde tem 20% pé e 80% Bike. Os "segmentos" são essas fatias intermediárias de trajeto.
    private List<SegmentoRota> segmentos;
    private double distanciaTotal; // Distância 100% bruta de metros puxada da OSRM
    private double duracaoTotal;   // A OSRM estima em segundos também e nós traduzimos pra "30 min" pra tela.
    private double co2Evitado;     // Calculado localmente baseado na constante do Modal X Distância
    private double caloriasQueimadas; // kcal (Usado nas progressões da Gamificação)
    private int pontosGanhos; // Pontuação bruta, Ex: "Você ganhou 400 pts e Upou!"

    // Polígono fantasma invisível que circula a rota no mapa pra calcular se tem Farmácias ou Banheiros perto
    // (Lat_Min, Lon_Min, Lat_Max, Lon_Max)
    private double[] bbox;

    public RotaCalculada() {}

    public RotaCalculada(TipoRota tipo, List<SegmentoRota> segmentos,
                         double distanciaTotal, double duracaoTotal,
                         double co2Evitado, double caloriasQueimadas,
                         int pontosGanhos, double[] bbox) {
        this.tipo = tipo;
        this.segmentos = segmentos;
        this.distanciaTotal = distanciaTotal;
        this.duracaoTotal = duracaoTotal;
        this.co2Evitado = co2Evitado;
        this.caloriasQueimadas = caloriasQueimadas;
        this.pontosGanhos = pontosGanhos;
        this.bbox = bbox;
    }

    
    public List<double[]> todasCoordenadas() {
        List<double[]> todas = new ArrayList<>();
        if (segmentos != null) {
            for (SegmentoRota segmento : segmentos) {
                if (segmento.getCoordenadas() != null) {
                    todas.addAll(segmento.getCoordenadas());
                }
            }
        }
        return todas;
    }

    // ─── Getters e Setters ───────────────────────────────────────────────────

    public TipoRota getTipo() { return tipo; }
    public void setTipo(TipoRota tipo) { this.tipo = tipo; }

    public List<SegmentoRota> getSegmentos() { return segmentos; }
    public void setSegmentos(List<SegmentoRota> segmentos) { this.segmentos = segmentos; }

    public double getDistanciaTotal() { return distanciaTotal; }
    public void setDistanciaTotal(double distanciaTotal) { this.distanciaTotal = distanciaTotal; }

    public double getDuracaoTotal() { return duracaoTotal; }
    public void setDuracaoTotal(double duracaoTotal) { this.duracaoTotal = duracaoTotal; }

    public double getCo2Evitado() { return co2Evitado; }
    public void setCo2Evitado(double co2Evitado) { this.co2Evitado = co2Evitado; }

    public double getCaloriasQueimadas() { return caloriasQueimadas; }
    public void setCaloriasQueimadas(double caloriasQueimadas) { this.caloriasQueimadas = caloriasQueimadas; }

    public int getPontosGanhos() { return pontosGanhos; }
    public void setPontosGanhos(int pontosGanhos) { this.pontosGanhos = pontosGanhos; }

    public double[] getBbox() { return bbox; }
    public void setBbox(double[] bbox) { this.bbox = bbox; }
}

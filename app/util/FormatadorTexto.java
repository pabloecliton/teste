package com.mindway.app.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// Caixinha de ferramentas (Canivete Suiço) p/ limpar os textões crús vindos das contas matemáticas
public final class FormatadorTexto {

    private FormatadorTexto() {}

    // Transforma 1500m em "1.5 km", ou deixa "650 m" do jeito amigável de ler na tela
    public static String formatarDistancia(double metros) {
        if (metros < 1000) {
            return String.format(Locale.getDefault(), "%.0f m", metros);
        } else {
            return String.format(Locale.getDefault(), "%.1f km", metros / 1000.0);
        }
    }

    // Transforma 3650 segundos em "1h 01m" bonitinho
    public static String formatarDuracao(double segundos) {
        int totalMinutos = (int) Math.ceil(segundos / 60.0);
        if (totalMinutos < 60) {
            return totalMinutos + " min";
        } else {
            int horas = totalMinutos / 60;
            int minutos = totalMinutos % 60;
            if (minutos == 0) {
                return horas + "h";
            }
            return horas + "h " + minutos + "min";
        }
    }

    
    public static String formatarTemperatura(double celsius) {
        return String.format(Locale.getDefault(), "%.0f°C", celsius);
    }

    
    public static String formatarVelocidadeVento(double metrosPorSegundo) {
        double kmPorHora = metrosPorSegundo * 3.6;
        return String.format(Locale.getDefault(), "%.1f km/h", kmPorHora);
    }

    
    public static String formatarCalorias(double calorias) {
        return String.format(Locale.getDefault(), "%.0f kcal", calorias);
    }

    
    public static String formatarPontos(int pontos) {
        return String.format(Locale.getDefault(), "%,d pts", pontos);
    }

    
    public static String formatarHora(long timestampMs) {
        return new SimpleDateFormat("HH:mm", new Locale("pt", "BR"))
                .format(new Date(timestampMs));
    }

    
    public static String formatarData(long timestampMs) {
        return new SimpleDateFormat("dd/MM/yyyy", new Locale("pt", "BR"))
                .format(new Date(timestampMs));
    }
}

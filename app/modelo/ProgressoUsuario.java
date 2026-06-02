package com.mindway.app.modelo;


// Classe burra (Pojo) usada de ponte entre o BD SQLite físico (ProgressoEntidade) e a Tela do Frontend do App.
public class ProgressoUsuario {

    private int totalPontos;
    private double kmCaminhados;
    private double kmBike;
    private double kmTransportePublico;
    private double co2TotalEvitado;    // gramas
    private double caloriasTotal;      // kcal
    private int rotasCompletas;
    private int diasConsecutivos; // A barra de foguinho, Streak atual.
    private long ultimaDataAtividade;

    public ProgressoUsuario() {}

    public ProgressoUsuario(int totalPontos, double kmCaminhados, double kmBike,
                            double kmTransportePublico, double co2TotalEvitado,
                            double caloriasTotal, int rotasCompletas,
                            int diasConsecutivos, long ultimaDataAtividade) {
        this.totalPontos = totalPontos;
        this.kmCaminhados = kmCaminhados;
        this.kmBike = kmBike;
        this.kmTransportePublico = kmTransportePublico;
        this.co2TotalEvitado = co2TotalEvitado;
        this.caloriasTotal = caloriasTotal;
        this.rotasCompletas = rotasCompletas;
        this.diasConsecutivos = diasConsecutivos;
        this.ultimaDataAtividade = ultimaDataAtividade;
    }

    
    public String getNivel() {
        if (totalPontos < 50) return "Iniciante";
        if (totalPontos < 200) return "Explorador";
        if (totalPontos < 500) return "Ciclista Urbano";
        if (totalPontos < 1000) return "Campeão Verde";
        return "Lenda da Mobilidade";
    }

    
    public double getKmSustentavelTotal() {
        return kmCaminhados + kmBike + kmTransportePublico;
    }

    // ─── Getters e Setters ───────────────────────────────────────────────────

    public int getTotalPontos() { return totalPontos; }
    public void setTotalPontos(int totalPontos) { this.totalPontos = totalPontos; }

    public double getKmCaminhados() { return kmCaminhados; }
    public void setKmCaminhados(double kmCaminhados) { this.kmCaminhados = kmCaminhados; }

    public double getKmBike() { return kmBike; }
    public void setKmBike(double kmBike) { this.kmBike = kmBike; }

    public double getKmTransportePublico() { return kmTransportePublico; }
    public void setKmTransportePublico(double kmTransportePublico) { this.kmTransportePublico = kmTransportePublico; }

    public double getCo2TotalEvitado() { return co2TotalEvitado; }
    public void setCo2TotalEvitado(double co2TotalEvitado) { this.co2TotalEvitado = co2TotalEvitado; }

    public double getCaloriasTotal() { return caloriasTotal; }
    public void setCaloriasTotal(double caloriasTotal) { this.caloriasTotal = caloriasTotal; }

    public int getRotasCompletas() { return rotasCompletas; }
    public void setRotasCompletas(int rotasCompletas) { this.rotasCompletas = rotasCompletas; }

    public int getDiasConsecutivos() { return diasConsecutivos; }
    public void setDiasConsecutivos(int diasConsecutivos) { this.diasConsecutivos = diasConsecutivos; }

    public long getUltimaDataAtividade() { return ultimaDataAtividade; }
    public void setUltimaDataAtividade(long ultimaDataAtividade) { this.ultimaDataAtividade = ultimaDataAtividade; }
}

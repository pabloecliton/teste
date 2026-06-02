package com.mindway.app.modelo;


// Objeto encapsulador contendo as informações providas pela API climática (OpenWeather)
public class DadosClima {

    // Detalhes como "Céu limpo", "Chuva leve"
    private String descricao;
    private double temperatura;        // °C
    private double sensacaoTermica;    // °C
    private int umidade;               // % (Umidade muito alta atrapalha exercícios físicos)
    // Velocidade em km/h - Atenção: A API pura do OpenWeather manda em "m/s", então o Mapeador de Rede (JSON) que preenche esse atributo já fará a conta (x3.6)
    private double velocidadeVento;
    private String icone;              // código do ícone exigido pelo OpenWeather (ex: "01d" é Sol, "09d" é Chuva)
    private String cidade;

    public DadosClima() {}

    public DadosClima(String descricao, double temperatura, double sensacaoTermica,
                      int umidade, double velocidadeVento, String icone, String cidade) {
        this.descricao = descricao;
        this.temperatura = temperatura;
        this.sensacaoTermica = sensacaoTermica;
        this.umidade = umidade;
        this.velocidadeVento = velocidadeVento;
        this.icone = icone;
        this.cidade = cidade;
    }

    // Regra de Negócio Gamificada embutida na classe Clima, baseada nas normas padrão de esporte:
    // Se está congelando <10, se está quase desmaiando de calor >35, ou se há ventaval paralisante >30km/h
    public boolean isFavoravelParaCiclismo() {
        return temperatura >= 10 && temperatura <= 35 && velocidadeVento < 30;
    }

    // Monta online a String de requisição da figurinha do Solzinha/Nuvem no servidor do OpenWeather
    public String getUrlIcone() {
        if (icone == null) return null;
        return "https://openweathermap.org/img/wn/" + icone + "@2x.png";
    }

    // ─── Getters e Setters ───────────────────────────────────────────────────

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public double getTemperatura() { return temperatura; }
    public void setTemperatura(double temperatura) { this.temperatura = temperatura; }

    public double getSensacaoTermica() { return sensacaoTermica; }
    public void setSensacaoTermica(double sensacaoTermica) { this.sensacaoTermica = sensacaoTermica; }

    public int getUmidade() { return umidade; }
    public void setUmidade(int umidade) { this.umidade = umidade; }

    public double getVelocidadeVento() { return velocidadeVento; }
    public void setVelocidadeVento(double velocidadeVento) { this.velocidadeVento = velocidadeVento; }

    public String getIcone() { return icone; }
    public void setIcone(String icone) { this.icone = icone; }

    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }
}

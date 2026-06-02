package com.mindway.app.modelo;

import java.util.ArrayList;
import java.util.List;


// O objeto de "Badge/Conquista" (Troféu) visual para colocar peso gamificado na sustentabilidade
public class Conquista {

    private String id;
    private String titulo; // Ex: Iniciante Verde
    private String descricao; // Ex: Parabéns, você fez seus 100 primeiros pontos!
    private String nomeIcone;       // nome do arquivo de imagem.png, ex: "ic_badge_iniciante"
    
    // Regra matemática: o App monitora se o usuario passou dessa pontuação para destravar e deixar Colorido
    private int pontosNecessarios;
    private boolean desbloqueada; // Passa de False pra True

    public Conquista() {}

    public Conquista(String id, String titulo, String descricao,
                     String nomeIcone, int pontosNecessarios) {
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.nomeIcone = nomeIcone;
        this.pontosNecessarios = pontosNecessarios;
        this.desbloqueada = false;
    }

    
    public static List<Conquista> criarTodasConquistas() {
        List<Conquista> lista = new ArrayList<>();

        lista.add(new Conquista(
                "primeiros_passos",
                "Primeiros Passos",
                "Complete sua primeira rota sustentável e ganhe 50 pontos.",
                "ic_badge_iniciante",
                50
        ));

        lista.add(new Conquista(
                "explorador",
                "Explorador",
                "Acumule 200 pontos explorando São Paulo de forma verde.",
                "ic_badge_explorador",
                200
        ));

        lista.add(new Conquista(
                "ciclista_urbano",
                "Ciclista Urbano",
                "500 pontos! Você é um verdadeiro ciclista urbano.",
                "ic_badge_ciclista",
                500
        ));

        lista.add(new Conquista(
                "campeao_verde",
                "Campeão Verde",
                "1.000 pontos e muito CO₂ evitado. Parabéns!",
                "ic_badge_campeao",
                1000
        ));

        lista.add(new Conquista(
                "semana_perfeita",
                "Semana Perfeita",
                "7 dias seguidos usando rotas sustentáveis!",
                "ic_badge_semana",
                300 // Pode ser baseado em pontos ou verificaremos de outra forma
        ));

        lista.add(new Conquista(
                "lenda_mobilidade",
                "Lenda da Mobilidade",
                "2.500 pontos! Você é uma referência em mobilidade sustentável.",
                "ic_badge_lenda",
                2500
        ));

        return lista;
    }

    // ─── Getters e Setters ───────────────────────────────────────────────────

    public String getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public String getNomeIcone() { return nomeIcone; }
    public int getPontosNecessarios() { return pontosNecessarios; }
    public boolean isDesbloqueada() { return desbloqueada; }
    public void setDesbloqueada(boolean desbloqueada) { this.desbloqueada = desbloqueada; }
}

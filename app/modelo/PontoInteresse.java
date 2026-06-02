package com.mindway.app.modelo;

import com.mindway.app.rede.dto.ElementoOverpass;

import java.util.Map;


// Sigla mundial de "Point-of-Interest" (Pontos Úteis, ex: Farmacia).
public class PontoInteresse {

    private long id;
    private String nome; // O nome da loja/serviço puxado do mapa
    private CategoriaPOI categoria; // Aquele Enum que checa se é banhiero ou não
    private double latitude;
    private double longitude;
    private String descricao;
    // Dados inteiros de reserva vindos do servidor Mapas caso a equipe queira evoluir o app depois
    private Map<String, String> tags;

    public PontoInteresse() {}

    public PontoInteresse(long id, String nome, CategoriaPOI categoria,
                          double latitude, double longitude, String descricao) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.latitude = latitude;
        this.longitude = longitude;
        this.descricao = descricao;
    }

    
    public static PontoInteresse fromElementoOverpass(ElementoOverpass elemento) {
        PontoInteresse poi = new PontoInteresse();
        poi.id = elemento.id;
        poi.latitude = elemento.latitude;
        poi.longitude = elemento.longitude;
        poi.tags = elemento.tags;
        poi.categoria = CategoriaPOI.fromTags(elemento.tags);

        // Extrai o nome das tags
        if (elemento.tags != null) {
            poi.nome = elemento.tags.get("name");
            if (poi.nome == null) {
                poi.nome = poi.categoria.getRotulo();
            }

            // Monta descrição com informações adicionais úteis
            StringBuilder desc = new StringBuilder();
            if (elemento.tags.containsKey("opening_hours")) {
                desc.append("Horário: ").append(elemento.tags.get("opening_hours"));
            }
            if (elemento.tags.containsKey("wheelchair")) {
                if ("yes".equals(elemento.tags.get("wheelchair"))) {
                    if (desc.length() > 0) desc.append(" | ");
                    desc.append("Acessível ♿");
                }
            }
            poi.descricao = desc.length() > 0 ? desc.toString() : null;
        } else {
            poi.nome = poi.categoria.getRotulo();
        }

        return poi;
    }

    // ─── Getters e Setters ───────────────────────────────────────────────────

    public long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public CategoriaPOI getCategoria() { return categoria; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getDescricao() { return descricao; }
    public Map<String, String> getTags() { return tags; }
}

package com.mindway.app.modelo;


// Fixa em Constantes quais tipos de estabelecimentos o App enxerga (Pontos de Interesse - POI)
public enum CategoriaPOI {

    // Todos os Enum tem: ("Nome p Tela", "Tag de Busca no OpenStreet Maps", "icone_android.xml") 
    BEBEDOURO("Bebedouro", "drinking_water", "ic_bebedouro"),
    BANHEIRO("Banheiro", "toilets", "ic_banheiro"),
    BANCO_DESCANSO("Banco/Descanso", "bench", "ic_banco"),
    FARMACIA("Farmácia", "pharmacy", "ic_farmacia"),
    BIKE_COMPARTILHADA("Bike Itaú", "bicycle_rental", "ic_bike_map"),
    METRO("Metrô", "subway_entrance", "ic_metro_map"),
    TERMINAL("Terminal de Ônibus", "bus_station", "ic_onibus_map"),
    // Referências (Parques, Monumentos Turísticos)
    REFERENCIA("Referência", "tourism", "ic_poi_map");

    private final String rotulo;
    private final String tagAmenity;
    private final String nomeIcone;

    CategoriaPOI(String rotulo, String tagAmenity, String nomeIcone) {
        this.rotulo = rotulo;
        this.tagAmenity = tagAmenity;
        this.nomeIcone = nomeIcone;
    }

    public String getRotulo() { return rotulo; }
    public String getTagAmenity() { return tagAmenity; }
    public String getNomeIcone() { return nomeIcone; }

    // Inteligência de negócio embutida que converte a "bagunça" do dicionário do OpenStreetMap (JSON deles)
    // para enquadrar na classificação do app.
    public static CategoriaPOI fromTags(java.util.Map<String, String> tags) {
        if (tags == null) return REFERENCIA;
        // As APIs usam a palavra 'amenity' (Amenidades) para coisas vitais, ou leisure (lazer).
        String amenity = tags.get("amenity");
        String tourism = tags.get("tourism");
        String leisure = tags.get("leisure");

        // Verifica exatamente qual tipo de amenidade é baseado na documentação mundial do API OSM Mapas
        if ("drinking_water".equals(amenity)) return BEBEDOURO;
        if ("toilets".equals(amenity)) return BANHEIRO;
        if ("bench".equals(amenity)) return BANCO_DESCANSO;
        if ("pharmacy".equals(amenity)) return FARMACIA;
        if ("bicycle_rental".equals(amenity)) return BIKE_COMPARTILHADA;
        if ("bus_station".equals(amenity)) return TERMINAL;
        
        // Trem subterrâneo lá (Railway) é analisado de modo diferente
        if ("subway_entrance".equals(tags.get("railway"))) return METRO;
        if (tourism != null || "park".equals(leisure)) return REFERENCIA;
        
        // Se a API mandar uma borracharia, ele marca como Referencia genérica pq n ta programado acima
        return REFERENCIA;
    }
}

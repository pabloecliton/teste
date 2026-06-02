package com.mindway.app.banco.entidade;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;


// Tabela relacional SQLite onde os históricos de rotas Favoritas/Salvas viverão
@Entity(tableName = "favoritos")
public class RotaFavorita {

    // PK auto_increment: A cada rota nova favoritada, ID assume id+1 automaticamente.
    @PrimaryKey(autoGenerate = true)
    public int id;

    // Coluna para exibição textual da Origem, de onde ele partia.
    @ColumnInfo(name = "nome_origem")
    public String nomeOrigem;

    @ColumnInfo(name = "lat_origem")
    public double latOrigem;

    @ColumnInfo(name = "lon_origem")
    public double lonOrigem;

    // Coluna textual que informa sobre "Para onde íamos"
    @ColumnInfo(name = "nome_destino")
    public String nomeDestino;

    @ColumnInfo(name = "lat_destino")
    public double latDestino;

    @ColumnInfo(name = "lon_destino")
    public double lonDestino;

    // Coluna que marca se era A pé, de Bike, num carro (Enum convertido em String para salvar via API)
    @ColumnInfo(name = "tipo_rota")
    public String tipoRota; // Nome do enum TipoRota

    // Tamanho da rota. Fundamental pro Android desenhar e para métricas
    @ColumnInfo(name = "distancia_metros")
    public double distanciaMetros;

    // Registro milissegundos para ordenamento na tela (ORDER BY DESC no Dao)
    @ColumnInfo(name = "data_favorito")
    public long dataFavorito; // Timestamp em milissegundos

    // Construtor vazio essencial: O kernel SQLite via biblioteca "Room" precisa disso na leitura sem causar falha.
    public RotaFavorita() {}

    // @Ignore avisa o Room para não usar ESTE construtor na leitura. Será usado por NÓS (Programadores) no momento da criação manual.
    @Ignore
    public RotaFavorita(String nomeOrigem, double latOrigem, double lonOrigem,
                        String nomeDestino, double latDestino, double lonDestino,
                        String tipoRota, double distanciaMetros) {
        this.nomeOrigem = nomeOrigem;
        this.latOrigem = latOrigem;
        this.lonOrigem = lonOrigem;
        this.nomeDestino = nomeDestino;
        this.latDestino = latDestino;
        this.lonDestino = lonDestino;
        this.tipoRota = tipoRota;
        this.distanciaMetros = distanciaMetros;
        this.dataFavorito = System.currentTimeMillis(); // Trava a hora e data real exata que o usuário favoritou
    }
}

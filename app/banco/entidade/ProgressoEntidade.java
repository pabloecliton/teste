package com.mindway.app.banco.entidade;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.mindway.app.modelo.ProgressoUsuario;


// Cria literalmente a tabela chamada 'progresso' física nas entranhas do dispositivo Android (SQLite)
@Entity(tableName = "progresso")
public class ProgressoEntidade {

    // PrimaryKey marca a identificação principal. Como nossa Regra de Negócio dita UM usuário logado, o id sempre foi fixado em 1.
    @PrimaryKey
    public int id = 1;

    // Converte a nomenclatura Java_Camelo "totalPontos" para SQL_Snake "total_pontos" na coluna
    @ColumnInfo(name = "total_pontos")
    public int totalPontos = 0;

    @ColumnInfo(name = "km_caminhados")
    public double kmCaminhados = 0.0;

    @ColumnInfo(name = "km_bike")
    public double kmBike = 0.0;

    @ColumnInfo(name = "km_transporte_publico")
    public double kmTransportePublico = 0.0;

    @ColumnInfo(name = "co2_total_evitado")
    public double co2TotalEvitado = 0.0; // Soma gamificada da poluição evitada

    @ColumnInfo(name = "calorias_total")
    public double caloriasTotal = 0.0; // Soma gamificada calórica da atividade

    @ColumnInfo(name = "rotas_completas")
    public int rotasCompletas = 0;

    @ColumnInfo(name = "dias_consecutivos")
    public int diasConsecutivos = 0; // Quantidade da "Ofensiva" (Streak) atual de abrir o App/Correr

    @ColumnInfo(name = "ultima_data_atividade")
    public long ultimaDataAtividade = 0; // Epoch puro da última vez que abriu ou correu

    // Transforma a classe Entidade (crua de Banco de Dados) numa classe de Regra de Negócio Inteligente do App.
    // Assim desconectamos a regra de negócios pura de banco e garantimos a Arquitetura Limpa
    public ProgressoUsuario toModelo() {
        return new ProgressoUsuario(
                totalPontos, kmCaminhados, kmBike, kmTransportePublico,
                co2TotalEvitado, caloriasTotal, rotasCompletas,
                diasConsecutivos, ultimaDataAtividade
        );
    }

    // Pega as regras Inteligentes calculadas lá fora e achata novamente em objeto burro para salvar via SQL
    public static ProgressoEntidade fromModelo(ProgressoUsuario modelo) {
        ProgressoEntidade entidade = new ProgressoEntidade();
        entidade.totalPontos = modelo.getTotalPontos();
        entidade.kmCaminhados = modelo.getKmCaminhados();
        entidade.kmBike = modelo.getKmBike();
        entidade.kmTransportePublico = modelo.getKmTransportePublico();
        entidade.co2TotalEvitado = modelo.getCo2TotalEvitado();
        entidade.caloriasTotal = modelo.getCaloriasTotal();
        entidade.rotasCompletas = modelo.getRotasCompletas();
        entidade.diasConsecutivos = modelo.getDiasConsecutivos();
        entidade.ultimaDataAtividade = modelo.getUltimaDataAtividade();
        return entidade;
    }
}

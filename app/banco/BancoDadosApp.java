package com.mindway.app.banco;

import android.content.Context;
import android.util.Log;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.mindway.app.banco.dao.ProgressoDao;
import com.mindway.app.banco.entidade.ProgressoEntidade;


// Define que esta classe é o banco de dados oficial via biblioteca Room
@Database(
        // Informa quais 'tabelas' existem. Aqui listamos a Entidade de Progresso (pontos/streaks)
        entities = {ProgressoEntidade.class},
        // Versão do banco, serve para migrações (se adicionar nova tabela, sobe a versão)
        version = 3,
        // Evita gerar arquivos de schema de histórico (melhor para performance inicial)
        exportSchema = false
)
public abstract class BancoDadosApp extends RoomDatabase {

    // Constante para facilitar a leitura dos logs de erro no Logcat
    private static final String TAG = "MindWay-Banco";
    // Nome do arquivo onde o SQLite vai gravar os dados fisicamente no celular
    private static final String NOME_BANCO = "mindway_banco.db";

    // Padrão Singleton: Garante que apenas UMA INSTÂNCIA do banco esteja aberta na memória
    private static volatile BancoDadosApp instancia;

    // Função global pra qualquer tela/controlador pedir acesso ao banco
    public static BancoDadosApp getInstance(Context contexto) {
        // Checa se o banco já foi aberto antes
        if (instancia == null) {
            // synchronized evita que duas Threads tentem abrir o banco ao mesmo exato milissegundo
            synchronized (BancoDadosApp.class) {
                if (instancia == null) {
                    Log.d(TAG, "Criando banco de dados: " + NOME_BANCO);
                    // O Room Builder constrói todo o código SQL automaticamente baseado nas nossas classes
                    instancia = Room.databaseBuilder(
                                    contexto.getApplicationContext(), // Escopo do App
                                    BancoDadosApp.class, // Classe principal do banco
                                    NOME_BANCO // O nome do arquivo
                            )
                            // Se a versão aumentar e n tivermos regra de migração, ele apaga tudo e refaz (fallbackToDestructiveMigration)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instancia; // Retorna o banco já devidamente conectado
    }

    // Abstração da regra de negócios ('Porta de entrada') para manipular Pontos/Dias no banco
    public abstract ProgressoDao progressoDao();
}

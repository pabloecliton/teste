package com.mindway.app.controlador;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.mindway.app.banco.BancoDadosApp;
import com.mindway.app.banco.dao.ProgressoDao;
import com.mindway.app.banco.entidade.ProgressoEntidade;
import com.mindway.app.modelo.Conquista;
import com.mindway.app.modelo.RotaCalculada;
import com.mindway.app.modelo.TipoRota;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;


// Como herda de "AndroidViewModel", seu ciclo de vida dura o quanto o app Android durar, protegendo dados de vazamento de memória.
public class GamificacaoControlador extends AndroidViewModel {

    private static final String TAG = "MindWay-GamCtrl";

    // Componente para acesso ao banco de dados SQLite interno
    private final ProgressoDao progressoDao;
    // Fila paralela de processamento para não prender/travar a interface do smartphone
    private final Executor executor;
    // Instância do banco Cloud Firestore (Nuvem)
    private final FirebaseFirestore db;
    // Autenticador oficial do Firebase
    private final FirebaseAuth mAuth;

    // Variavel reativa (LiveData do Room). A interface Observa isso, e quando o banco se altera, a tela atualiza as barras automaticamente.
    public final LiveData<ProgressoEntidade> progresso;

    // Conquistas são modificáveis (Mutable) apenas no Back-end internamente (_conquistas)
    private final MutableLiveData<List<Conquista>> _conquistas = new MutableLiveData<>();
    // A tela Front-end puxa apenas a leitura pública para não poder adulterar o Array list acidentalmente
    public final LiveData<List<Conquista>> conquistas = _conquistas;

    // Método Acionado quando o Main app pede esse Controlador.
    public GamificacaoControlador(@NonNull Application application) {
        super(application);
        // Garante e obtém a construção Singleton do Banco
        BancoDadosApp banco = BancoDadosApp.getInstance(application);
        progressoDao = banco.progressoDao();
        executor = Executors.newSingleThreadExecutor();
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Acopla a varíavel com o SQLite usando LiveData.
        progresso = progressoDao.observarProgresso();

        inicializar();
    }

    // Cria o usuário N.1 ou checa as Badges atuais que ele tem baseada na pontuação.
    public void inicializar() {
        executor.execute(() -> { // Encaminha a Thread livre
            ProgressoEntidade existente = progressoDao.buscarProgresso();
            if (existente == null) {
                // Se é a primeira vez q o cara abriu o app, crie o registro dele VAZIO.
                Log.d(TAG, "Criando registro inicial de progresso");
                ProgressoEntidade novo = new ProgressoEntidade();
                progressoDao.salvar(novo);
            }
            
            // Re-verifica quantos pontos a pessoa tem ao abrir o App e constrói a aba de 'Conquistas'
            ProgressoEntidade atual = progressoDao.buscarProgresso();
            if (atual != null) {
                verificarConquistas(atual.totalPontos, atual.diasConsecutivos);
            }
        });
    }

    // Engatilha sempre que o usuário atinge o Destino de fato usando onLocationChanged() do GPS.
    public void registrarRotaConcluida(RotaCalculada rota) {
        executor.execute(() -> {
            ProgressoEntidade atual = progressoDao.buscarProgresso();
            if (atual == null) {
                atual = new ProgressoEntidade();
            }

            // Metros para Quilometros
            double distanciaKm = rota.getDistanciaTotal() / 1000.0;

            // Filtros de negócio: Bike acumula de um jeito, onibus de outro
            switch (rota.getTipo()) {
                case VERDE:
                    atual.kmBike += distanciaKm;
                    break;
                case ECONOMICA:
                    atual.kmTransportePublico += distanciaKm;
                    break;
                case RAPIDA:
                    // Carro não acumula km sustentável e não ganha ponto verde
                    break;
            }

            // Adiciona a caminhada base de 20% gasta do onibus ou trajeto até as bikes alugáveis.
            if (rota.getTipo() == TipoRota.VERDE || rota.getTipo() == TipoRota.ECONOMICA) {
                atual.kmCaminhados += distanciaKm * 0.2;
            }

            // Realoca variáveis prontas da rota para o SaveGame estático do Android
            atual.totalPontos += rota.getPontosGanhos();
            atual.co2TotalEvitado += rota.getCo2Evitado();
            atual.caloriasTotal += rota.getCaloriasQueimadas();
            atual.rotasCompletas++;

            // Sistema complexo de verificação de Sequência de Entradas Reais Diárias (Streak)
            long hojeMillis = System.currentTimeMillis();
            if (atual.ultimaDataAtividade == 0) {
                atual.diasConsecutivos = 1;
                atual.ultimaDataAtividade = hojeMillis;
            } else {
                Calendar calHoje = Calendar.getInstance();
                calHoje.setTimeInMillis(hojeMillis);
                
                Calendar calUltima = Calendar.getInstance();
                calUltima.setTimeInMillis(atual.ultimaDataAtividade);
                
                // Reseta horas, minutos, segundos para comparar apenas os dias exatos e redondos
                calHoje.set(Calendar.HOUR_OF_DAY, 0);
                calHoje.set(Calendar.MINUTE, 0);
                calHoje.set(Calendar.SECOND, 0);
                calHoje.set(Calendar.MILLISECOND, 0);
                
                calUltima.set(Calendar.HOUR_OF_DAY, 0);
                calUltima.set(Calendar.MINUTE, 0);
                calUltima.set(Calendar.SECOND, 0);
                calUltima.set(Calendar.MILLISECOND, 0);
                
                long diferencaEmDias = (calHoje.getTimeInMillis() - calUltima.getTimeInMillis()) / (1000 * 60 * 60 * 24);
                
                if (diferencaEmDias == 1) {
                    atual.diasConsecutivos++; // Dia seguinte, aumenta o streak (Foginho aumenta)
                    atual.ultimaDataAtividade = hojeMillis;
                } else if (diferencaEmDias > 1) {
                    atual.diasConsecutivos = 1; // Quebrou o streak por ficar dias sem ir (Foginho volta a 1)
                    atual.ultimaDataAtividade = hojeMillis;
                }
                // Se diferencaEmDias == 0, é o mesmo dia, não faz nada
            }

            progressoDao.salvar(atual); // Salva no SQLite
            sincronizarFirestore(atual); // Tenta subir backup pro Google Firestore tb.

            Log.d(TAG, "Rota registrada — " + rota.getPontosGanhos() + " pontos ganhos. " +
                    "Total: " + atual.totalPontos + " pontos");

            // Recarregar os badges visuais baseados nos novos pontos ganhos.
            verificarConquistas(atual.totalPontos, atual.diasConsecutivos);
        });
    }

    // Botão auxiliar para formatar a conta de um usuário (Aviso Vermelho)
    public void resetarProgresso() {
        executor.execute(() -> {
            ProgressoEntidade zerado = new ProgressoEntidade();
            progressoDao.salvar(zerado); // Troca o db velho por esse zerado criado aqui no var
            sincronizarFirestore(zerado);
            _conquistas.postValue(new ArrayList<>());
            Log.d(TAG, "Progresso resetado");
        });
    }

    // Chamado após login do Google para mesclar progresso local do aparelho com o Guardado na nuvem (maior valor vence)
    public void mesclarComNuvem(String uid) {
        db.collection("usuarios").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) return;
                    executor.execute(() -> {
                        ProgressoEntidade local = progressoDao.buscarProgresso();
                        if (local == null) local = new ProgressoEntidade();

                        ProgressoEntidade nuvem = docParaEntidade(doc);

                        // Mesclagem: pega o maior valor de cada campo
                        local.totalPontos = Math.max(local.totalPontos, nuvem.totalPontos);
                        local.kmCaminhados = Math.max(local.kmCaminhados, nuvem.kmCaminhados);
                        local.kmBike = Math.max(local.kmBike, nuvem.kmBike);
                        local.kmTransportePublico = Math.max(local.kmTransportePublico, nuvem.kmTransportePublico);
                        local.co2TotalEvitado = Math.max(local.co2TotalEvitado, nuvem.co2TotalEvitado);
                        local.caloriasTotal = Math.max(local.caloriasTotal, nuvem.caloriasTotal);
                        local.rotasCompletas = Math.max(local.rotasCompletas, nuvem.rotasCompletas);
                        local.diasConsecutivos = Math.max(local.diasConsecutivos, nuvem.diasConsecutivos);
                        local.ultimaDataAtividade = Math.max(local.ultimaDataAtividade, nuvem.ultimaDataAtividade);

                        progressoDao.salvar(local);
                        sincronizarFirestore(local);
                        verificarConquistas(local.totalPontos, local.diasConsecutivos);
                        Log.d(TAG, "Progresso mesclado com a nuvem para uid=" + uid);
                    });
                })
                .addOnFailureListener(e -> Log.w(TAG, "Falha ao buscar progresso da nuvem: " + e.getMessage()));
    }

    private void sincronizarFirestore(ProgressoEntidade progresso) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        Map<String, Object> dados = new HashMap<>();
        dados.put("totalPontos", progresso.totalPontos);
        dados.put("kmCaminhados", progresso.kmCaminhados);
        dados.put("kmBike", progresso.kmBike);
        dados.put("kmTransportePublico", progresso.kmTransportePublico);
        dados.put("co2TotalEvitado", progresso.co2TotalEvitado);
        dados.put("caloriasTotal", progresso.caloriasTotal);
        dados.put("rotasCompletas", progresso.rotasCompletas);
        dados.put("diasConsecutivos", progresso.diasConsecutivos);
        dados.put("ultimaDataAtividade", progresso.ultimaDataAtividade);

        db.collection("usuarios").document(user.getUid())
                .set(dados)
                .addOnSuccessListener(v -> Log.d(TAG, "Firestore sincronizado"))
                .addOnFailureListener(e -> Log.w(TAG, "Falha ao sincronizar Firestore: " + e.getMessage()));
    }

    private ProgressoEntidade docParaEntidade(DocumentSnapshot doc) {
        ProgressoEntidade e = new ProgressoEntidade();
        e.totalPontos = toInt(doc.get("totalPontos"));
        e.kmCaminhados = toDouble(doc.get("kmCaminhados"));
        e.kmBike = toDouble(doc.get("kmBike"));
        e.kmTransportePublico = toDouble(doc.get("kmTransportePublico"));
        e.co2TotalEvitado = toDouble(doc.get("co2TotalEvitado"));
        e.caloriasTotal = toDouble(doc.get("caloriasTotal"));
        e.rotasCompletas = toInt(doc.get("rotasCompletas"));
        e.diasConsecutivos = toInt(doc.get("diasConsecutivos"));
        e.ultimaDataAtividade = toLong(doc.get("ultimaDataAtividade"));
        return e;
    }

    private int toInt(Object v) {
        if (v instanceof Number) return ((Number) v).intValue();
        return 0;
    }

    private double toDouble(Object v) {
        if (v instanceof Number) return ((Number) v).doubleValue();
        return 0.0;
    }

    private long toLong(Object v) {
        if (v instanceof Number) return ((Number) v).longValue();
        return 0L;
    }

    public void verificarConquistas(int totalPontos, int diasConsecutivos) {
        List<Conquista> lista = Conquista.criarTodasConquistas();

        for (Conquista conquista : lista) {
            boolean desbloqueada;
            if ("semana_perfeita".equals(conquista.getId())) {
                desbloqueada = diasConsecutivos >= 7;
            } else {
                desbloqueada = totalPontos >= conquista.getPontosNecessarios();
            }
            if (desbloqueada) {
                conquista.setDesbloqueada(true);
                Log.d(TAG, "Conquista desbloqueada: " + conquista.getTitulo());
            }
        }

        _conquistas.postValue(lista);
    }
}

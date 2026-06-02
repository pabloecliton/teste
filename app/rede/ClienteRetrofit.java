package com.mindway.app.rede;

import android.util.Log;

import com.mindway.app.rede.servico.ServicoCityBikes;
import com.mindway.app.rede.servico.ServicoGemini;
import com.mindway.app.rede.servico.ServicoGraphHopper;
import com.mindway.app.rede.servico.ServicoNominatim;
import com.mindway.app.rede.servico.ServicoOSRM;
import com.mindway.app.rede.servico.ServicoOpenWeather;
import com.mindway.app.rede.servico.ServicoOverpass;
import com.mindway.app.rede.servico.ServicoSPTrans;
import com.mindway.app.util.ConstantesApp;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.util.concurrent.TimeUnit;

import okhttp3.JavaNetCookieJar;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;


// O Gerente Central de todas as conexões HTTP do App. Instancia todos os 'Carteiros' de APIs externas.
public class ClienteRetrofit {

    private static final String TAG = "MindWay-Rede";

    // ─── Singletons das instâncias de serviço ───────────────────────────────
    // Fica em memória estática pra não precisarmos criar um cliente novo a cada pesquisa no mapa

    private static ServicoOSRM servicoOSRM;
    private static ServicoGraphHopper servicoGraphHopper;
    private static ServicoNominatim servicoNominatim;
    private static ServicoOverpass servicoOverpass;
    private static ServicoOverpass servicoOverpassBackup; // Se a API alemã cair, usamos o backup russo
    private static ServicoOverpass servicoOverpassBackup2;
    private static ServicoCityBikes servicioCityBikes;
    private static ServicoGemini servicoGemini;
    private static ServicoOpenWeather servicoOpenWeather;
    private static ServicoSPTrans servicoSPTrans;

    // CookieJar em memória: Vital para a SPTrans (Ônibus), que exige "fazer login" e mandar o Biscoito a cada chamada
    private static final CookieManager gerenciadorCookies;
    // Ferramenta que encapsula cabos de internet no Android, intercepta pacotes e arruma erros
    private static final OkHttpClient clienteHttp;
    // Cliente dedicado para Overpass — timeout super longo (60s) pois o servidor público de mapas comunitários pode ser super lento
    private static final OkHttpClient clienteHttpOverpass;

    // Construtor estático, roda 1ª vez que qualquer tela evocar essa classe "ClienteRetrofit" na vida útil do projeto
    static {
        gerenciadorCookies = new CookieManager();
        gerenciadorCookies.setCookiePolicy(CookiePolicy.ACCEPT_ALL);

        // Debug de APIs. Se travar, o terminal avisa "Enviado XYZ pra URL tal"
        HttpLoggingInterceptor interceptorLog = new HttpLoggingInterceptor(
                mensagem -> Log.d(TAG, mensagem)
        );
        interceptorLog.setLevel(HttpLoggingInterceptor.Level.BASIC); // Só avisa requisição Básica (Sem poluir a tela com senhas)

        clienteHttp = new OkHttpClient.Builder()
                .connectTimeout(ConstantesApp.TIMEOUT_SEGUNDOS, TimeUnit.SECONDS) // Regra de 15 segundos p/ derrubar chamada infinita c/ internet oscilante
                .readTimeout(ConstantesApp.TIMEOUT_SEGUNDOS, TimeUnit.SECONDS)
                .writeTimeout(ConstantesApp.TIMEOUT_SEGUNDOS, TimeUnit.SECONDS)
                .cookieJar(new JavaNetCookieJar(gerenciadorCookies)) // Gruda o Biscoitinho magico do SPTrans em todas chamadas!
                .addInterceptor(interceptorLog)
                .build();

        clienteHttpOverpass = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS) // Tolerância absurda de 1 minuto para os alemães devolverem onde tem árvores
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                // Injeta User-Agent obrigatoriamente. O Nominan/Overpass bloqueia se não souber o nome do seu App (MindWay/1.0)
                .addInterceptor(chain -> chain.proceed(
                        chain.request().newBuilder()
                                .header("User-Agent", ConstantesApp.USER_AGENT_NOMINATIM)
                                .build()
                ))
                .addInterceptor(interceptorLog)
                .build();
    }

    // Fábrica mágica do Retrofit 2: Converte a Interface "ServiçoX" vazia em uma classe executável injetando URL raiz e o Conversor de JSON (GSON)
    private static <T> T criar(String urlBase, Class<T> classeServico) {
        return new Retrofit.Builder()
                .baseUrl(urlBase)
                .client(clienteHttp)
                .addConverterFactory(GsonConverterFactory.create()) // Transformador automático JSON <-> POJO Java
                .build()
                .create(classeServico);
    }

    // Mesmo padrão de cima, só que usando aquele cabo de internet que demora 60 seg e tem cookies específicos
    private static <T> T criarOverpass(String urlBase, Class<T> classeServico) {
        return new Retrofit.Builder()
                .baseUrl(urlBase)
                .client(clienteHttpOverpass)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(classeServico);
    }

    // ─── Acessores dos serviços ──────────────────────────────────────────────

    public static ServicoOSRM getServicoOSRM() {
        if (servicoOSRM == null) {
            servicoOSRM = criar(ConstantesApp.URL_OSRM, ServicoOSRM.class);
        }
        return servicoOSRM;
    }

    public static ServicoGraphHopper getServicoGraphHopper() {
        if (servicoGraphHopper == null) {
            servicoGraphHopper = criar(ConstantesApp.URL_GRAPHHOPPER, ServicoGraphHopper.class);
        }
        return servicoGraphHopper;
    }

    public static ServicoNominatim getServicoNominatim() {
        if (servicoNominatim == null) {
            servicoNominatim = criar(ConstantesApp.URL_NOMINATIM, ServicoNominatim.class);
        }
        return servicoNominatim;
    }

    public static ServicoOverpass getServicoOverpass() {
        if (servicoOverpass == null) {
            servicoOverpass = criarOverpass(ConstantesApp.URL_OVERPASS, ServicoOverpass.class);
        }
        return servicoOverpass;
    }

    public static ServicoOverpass getServicoOverpassBackup() {
        if (servicoOverpassBackup == null) {
            servicoOverpassBackup = criarOverpass(ConstantesApp.URL_OVERPASS_BACKUP, ServicoOverpass.class);
        }
        return servicoOverpassBackup;
    }

    public static ServicoOverpass getServicoOverpassBackup2() {
        if (servicoOverpassBackup2 == null) {
            servicoOverpassBackup2 = criarOverpass(ConstantesApp.URL_OVERPASS_BACKUP2, ServicoOverpass.class);
        }
        return servicoOverpassBackup2;
    }

    public static ServicoCityBikes getServicoCityBikes() {
        if (servicioCityBikes == null) {
            servicioCityBikes = criar(ConstantesApp.URL_CITYBIKES, ServicoCityBikes.class);
        }
        return servicioCityBikes;
    }

    public static ServicoGemini getServicoGemini() {
        if (servicoGemini == null) {
            servicoGemini = criar(ConstantesApp.URL_GEMINI, ServicoGemini.class);
        }
        return servicoGemini;
    }

    public static ServicoOpenWeather getServicoOpenWeather() {
        if (servicoOpenWeather == null) {
            servicoOpenWeather = criar(ConstantesApp.URL_OPENWEATHER, ServicoOpenWeather.class);
        }
        return servicoOpenWeather;
    }

    public static ServicoSPTrans getServicoSPTrans() {
        if (servicoSPTrans == null) {
            servicoSPTrans = criar(ConstantesApp.URL_SPTRANS, ServicoSPTrans.class);
        }
        return servicoSPTrans;
    }

    private ClienteRetrofit() {}
}

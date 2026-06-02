package com.mindway.app;

import android.app.Application;
import android.util.Log;

import org.osmdroid.config.Configuration;
import org.osmdroid.config.IConfigurationProvider;

import java.io.File;


public class MindWayAplicacao extends Application {

    // Tag usada para identificar os logs dessa classe no painel do Logcat (Android Studio)
    private static final String TAG = "MindWay";

    @Override
    public void onCreate() {
        super.onCreate(); // Executa o comportamento padrão do Android ao criar o aplicativo
        Log.d(TAG, "Iniciando aplicação MindWay"); // Registra no console que o app iniciou
        configurarOsmdroid(); // Chama o método para configurar o servidor do mapa OpenStreetMap
    }

    // Configura o cache e as permissões do mapa (OSMDroid)
    private void configurarOsmdroid() {
        // Obtém a instância de configuração global do mapa
        IConfigurationProvider config = Configuration.getInstance();

        // Identificação (User-Agent) obrigatória pelos Termos de Serviço do OpenStreetMap
        // Serve para que os servidores do mapa não bloqueiem as requisições do nosso app
        config.setUserAgentValue("MindWayApp/1.0 Android");

        // Define a pasta interna onde ficarão salvos os quadradinhos do mapa (tiles)
        File pastaCache = new File(getCacheDir(), "osmdroid");
        config.setOsmdroidBasePath(pastaCache); // Define a pasta base de configuração
        config.setOsmdroidTileCache(new File(pastaCache, "tiles")); // Define a subpasta do cache de imagens

        // Avisa no console que o mapa foi configurado e diz o caminho do cache
        Log.d(TAG, "OSMDroid configurado — cache em: " + pastaCache.getAbsolutePath());
    }
}

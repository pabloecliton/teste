package com.mindway.app.rede.servico;

import com.mindway.app.rede.dto.RespostaOSRM;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;


// Motor de Rotas OSRM (Calculador Matemático de trajetórias Rápidas tipo o Waze)
public interface ServicoOSRM {

    // O @Path injeta a string DENTRO da URL base (substituindo o {perfil})
    // Ao contrário do Query que injeta no FIM com "? = "
    @GET("route/v1/{perfil}/{coordenadas}")
    Call<RespostaOSRM> calcularRota(
            @Path("perfil") String perfil, // 'foot' para não mandar a pessoa pela Av. 23 de Maio a pé.
            @Path(value = "coordenadas", encoded = true) String coordenadas, // "PontoA;PontoB"
            @Query("overview") String overview, // Traz a curvinha completa no mapa se 'full'
            @Query("geometries") String geometrias // "geojson" = Um Array bonito de Lats Lons. Se for polyline, vem uma tripa codificada: "{ab~|`x"
    );
}

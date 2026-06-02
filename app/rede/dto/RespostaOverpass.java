package com.mindway.app.rede.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;


public class RespostaOverpass {

    @SerializedName("elements")
    public List<ElementoOverpass> elementos;
}

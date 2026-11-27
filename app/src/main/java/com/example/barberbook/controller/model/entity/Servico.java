package com.example.barberbook.controller.model.entity;

import java.io.Serializable;

public class Servico implements Serializable {
    private String nome;
    private double preco;
    private String duracao;

    public Servico(String nome, double preco, String duracao) {
        this.nome = nome;
        this.preco = preco;
        this.duracao = duracao;
    }

    public String getNome() { return nome; }
    public double getPreco() { return preco; }
    public String getDuracao() { return duracao; }
}
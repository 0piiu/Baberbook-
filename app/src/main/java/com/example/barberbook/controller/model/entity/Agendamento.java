package com.example.barberbook.controller.model.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.io.Serializable;

@Entity(tableName = "agendamentos")
public class Agendamento implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "cliente_nome")
    private String clienteNome;

    @ColumnInfo(name = "servico_nome")
    private String servicoNome;

    @ColumnInfo(name = "valor")
    private double valor;

    @ColumnInfo(name = "data_horario")
    private String dataHorario;

    public Agendamento(String clienteNome, String servicoNome, double valor, String dataHorario) {
        this.clienteNome = clienteNome;
        this.servicoNome = servicoNome;
        this.valor = valor;
        this.dataHorario = dataHorario;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getClienteNome() { return clienteNome; }
    public void setClienteNome(String clienteNome) { this.clienteNome = clienteNome; }
    public String getServicoNome() { return servicoNome; }
    public void setServicoNome(String servicoNome) { this.servicoNome = servicoNome; }
    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }
    public String getDataHorario() { return dataHorario; }
    public void setDataHorario(String dataHorario) { this.dataHorario = dataHorario; }
}
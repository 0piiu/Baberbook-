package com.example.barberbook.controller.model.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;
import com.example.barberbook.controller.model.entity.Agendamento;

@Dao
public interface AgendamentoDao {
    @Insert
    void inserir(Agendamento agendamento);

    @Query("SELECT * FROM agendamentos ORDER BY id DESC")
    List<Agendamento> listarTodos();

    @Delete
    void deletar(Agendamento agendamento);

    // NOVA CONSULTA: Busca apenas a coluna de data/horário com base no dia escolhido
    @Query("SELECT data_horario FROM agendamentos WHERE data_horario LIKE :data || '%'")
    List<String> buscarHorariosOcupados(String data);
}
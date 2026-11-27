package com.example.barberbook.controller;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.barberbook.R;
import com.example.barberbook.controller.model.database.AppDatabase;
import com.example.barberbook.controller.model.entity.Agendamento;
import com.example.barberbook.view.AgendamentoAdapter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class HistoricoActivity extends AppCompatActivity {

    private RecyclerView recyclerHistorico;
    private AgendamentoAdapter adapter;
    private List<Agendamento> listaAgendamentos = new ArrayList<>();
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historico);

        recyclerHistorico = findViewById(R.id.recyclerHistorico);
        recyclerHistorico.setLayoutManager(new LinearLayoutManager(this));

        db = AppDatabase.getInstance(getApplicationContext());

        // Carregar os dados do banco
        carregarHistorico();
    }

    private void carregarHistorico() {
        Executors.newSingleThreadExecutor().execute(() -> {
            listaAgendamentos = db.agendamentoDao().listarTodos();

            runOnUiThread(() -> {
                adapter = new AgendamentoAdapter(listaAgendamentos, (agendamento, position) -> deletarAgendamento(agendamento, position));
                recyclerHistorico.setAdapter(adapter);

                if (listaAgendamentos.isEmpty()) {
                    Toast.makeText(this, "Nenhum agendamento encontrado.", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void deletarAgendamento(Agendamento agendamento, int position) {
        Executors.newSingleThreadExecutor().execute(() -> {
            db.agendamentoDao().deletar(agendamento);

            runOnUiThread(() -> {
                listaAgendamentos.remove(position);
                adapter.notifyItemRemoved(position);
                adapter.notifyItemRangeChanged(position, listaAgendamentos.size());
                Toast.makeText(this, "Agendamento cancelado com sucesso!", Toast.LENGTH_SHORT).show();
            });
        });
    }
}
package com.example.barberbook.controller;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.barberbook.R;
import com.example.barberbook.controller.model.entity.Servico;
import com.example.barberbook.view.ServicoAdapter;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerServicos;
    private MaterialButton btnContinuar;
    private MaterialButton btnHistorico; // Declaração do novo botão de histórico
    private Servico servicoSelecionado = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerServicos = findViewById(R.id.recyclerServicos);
        btnContinuar = findViewById(R.id.btnContinuar);
        btnHistorico = findViewById(R.id.btnHistorico); // Mapeamento do botão

        recyclerServicos.setLayoutManager(new LinearLayoutManager(this));

        // Itens de serviço baseados no design do Figma
        List<Servico> catalogo = new ArrayList<>();
        catalogo.add(new Servico("CORTE", 40.00, "30 min"));
        catalogo.add(new Servico("BARBA", 35.00, "25 min"));
        catalogo.add(new Servico("COMBO", 70.00, "50 min"));
        catalogo.add(new Servico("SOBRANCELHA", 20.00, "15 min"));

        ServicoAdapter adapter = new ServicoAdapter(catalogo, servico -> {
            servicoSelecionado = servico;
            Toast.makeText(this, servico.getNome() + " selecionado!", Toast.LENGTH_SHORT).show();
        });

        recyclerServicos.setAdapter(adapter);

        // Ação do botão Continuar original
        btnContinuar.setOnClickListener(v -> {
            if (servicoSelecionado == null) {
                Toast.makeText(this, "Por favor, selecione um serviço antes de continuar.", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(MainActivity.this, AgendamentoActivity.class);
            intent.putExtra("SERVICO_NOME", servicoSelecionado.getNome());
            intent.putExtra("SERVICO_VALOR", servicoSelecionado.getPreco());
            startActivity(intent);
        });

        // Ação do novo botão para abrir a tela de Histórico
        btnHistorico.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoricoActivity.class);
            startActivity(intent);
        });
    }
}
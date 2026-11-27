package com.example.barberbook.controller;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.example.barberbook.R;
import com.example.barberbook.controller.model.database.AppDatabase;
import com.example.barberbook.controller.model.entity.Agendamento;
import com.example.barberbook.util.NotificationHelper;
import com.google.android.material.button.MaterialButton;

import java.util.Calendar;
import java.util.List;
import java.util.concurrent.Executors;

public class AgendamentoActivity extends AppCompatActivity {

    private EditText edtNome, edtData;
    private MaterialButton btnHora09, btnHora10, btnHora11, btnHora14, btnHora15, btnHora16;
    private TextView txtServico, txtValor;
    private Button btnConfirmar;
    private String nomeServico;
    private double valorServico;
    private String horarioSelecionado = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agendamento);

        nomeServico = getIntent().getStringExtra("SERVICO_NOME");
        valorServico = getIntent().getDoubleExtra("SERVICO_VALOR", 0.0);

        edtNome = findViewById(R.id.edtNomeCliente);
        edtData = findViewById(R.id.edtData);
        txtServico = findViewById(R.id.txtServicoEscolhido);
        txtValor = findViewById(R.id.txtValorEscolhido);
        btnConfirmar = findViewById(R.id.btnConfirmar);

        btnHora09 = findViewById(R.id.btnHora09);
        btnHora10 = findViewById(R.id.btnHora10);
        btnHora11 = findViewById(R.id.btnHora11);
        btnHora14 = findViewById(R.id.btnHora14);
        btnHora15 = findViewById(R.id.btnHora15);
        btnHora16 = findViewById(R.id.btnHora16);

        if (nomeServico != null) {
            txtServico.setText("Serviço: " + nomeServico);
            txtValor.setText(String.format("Total: R$ %.2f", valorServico));
        }

        // FEATURE: Bloquear teclado e abrir DatePickerDialog ao clicar na data
        edtData.setFocusable(false);
        edtData.setClickable(true);
        edtData.setOnClickListener(v -> abrirCalendario());

        // Configurando clique nos horários
        View.OnClickListener listenerHorario = v -> selecionarHorario((MaterialButton) v);
        btnHora09.setOnClickListener(listenerHorario);
        btnHora10.setOnClickListener(listenerHorario);
        btnHora11.setOnClickListener(listenerHorario);
        btnHora14.setOnClickListener(listenerHorario);
        btnHora15.setOnClickListener(listenerHorario);
        btnHora16.setOnClickListener(listenerHorario);

        checarPermissaoNotificacao();
        btnConfirmar.setOnClickListener(v -> validarESalvar());
    }

    // FEATURE: Abertura de Calendário Nativo
    private void abrirCalendario() {
        Calendar calendario = Calendar.getInstance();
        int ano = calendario.get(Calendar.YEAR);
        int mes = calendario.get(Calendar.MONTH);
        int dia = calendario.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String dataEscolhida = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year);
            edtData.setText(dataEscolhida);

            // Ao escolher a data, verifica bloqueios no banco
            verificarHorariosDisponiveis(dataEscolhida);

        }, ano, mes, dia);

        // Bloqueia dias anteriores à data atual
        dialog.getDatePicker().setMinDate(calendario.getTimeInMillis());
        dialog.show();
    }

    // FEATURE: Bloqueio Visual de Horários
    private void verificarHorariosDisponiveis(String dataEscolhida) {
        MaterialButton[] todosBotoes = {btnHora09, btnHora10, btnHora11, btnHora14, btnHora15, btnHora16};

        // 1. Reseta todos os botões para o estado inicial
        horarioSelecionado = "";
        for (MaterialButton btn : todosBotoes) {
            btn.setEnabled(true);
            btn.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
            btn.setTextColor(ContextCompat.getColor(this, R.color.amber_primary));
        }

        // 2. Consulta o Room em background
        AppDatabase db = AppDatabase.getInstance(getApplicationContext());
        Executors.newSingleThreadExecutor().execute(() -> {
            List<String> registros = db.agendamentoDao().buscarHorariosOcupados(dataEscolhida);

            runOnUiThread(() -> {
                // Para cada agendamento retornado (ex: "15/10/2026 às 14:00"), desativa o botão correspondente
                for (String registro : registros) {
                    for (MaterialButton btn : todosBotoes) {
                        if (registro.contains(btn.getText().toString())) {
                            btn.setEnabled(false);
                            btn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#424242"))); // Fundo cinza escuro
                            btn.setTextColor(Color.GRAY);
                        }
                    }
                }
            });
        });
    }

    private void selecionarHorario(MaterialButton botaoClicado) {
        MaterialButton[] todosBotoes = {btnHora09, btnHora10, btnHora11, btnHora14, btnHora15, btnHora16};
        for (MaterialButton b : todosBotoes) {
            if (b.isEnabled()) {
                b.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
                b.setTextColor(ContextCompat.getColor(this, R.color.amber_primary));
            }
        }
        botaoClicado.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.amber_primary)));
        botaoClicado.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        horarioSelecionado = botaoClicado.getText().toString();
    }

    private void validarESalvar() {
        String nome = edtNome.getText().toString().trim();
        String data = edtData.getText().toString().trim();

        if (nome.isEmpty() || data.isEmpty() || horarioSelecionado.isEmpty()) {
            Toast.makeText(this, "Por favor, preencha nome, data e escolha um horário!", Toast.LENGTH_SHORT).show();
            return;
        }

        String dataHorario = data + " às " + horarioSelecionado;
        Agendamento novoAgendamento = new Agendamento(nome, nomeServico, valorServico, dataHorario);

        AppDatabase db = AppDatabase.getInstance(getApplicationContext());
        Executors.newSingleThreadExecutor().execute(() -> {
            db.agendamentoDao().inserir(novoAgendamento);

            runOnUiThread(() -> {
                Toast.makeText(AgendamentoActivity.this, "Agendamento reservado!", Toast.LENGTH_SHORT).show();
                NotificationHelper.enviarNotificacao(
                        AgendamentoActivity.this,
                        "BarberBook Confirmado!",
                        "Seu horário para " + nomeServico + " foi agendado para " + dataHorario
                );
                Intent intent = new Intent(AgendamentoActivity.this, ResumoActivity.class);
                intent.putExtra("AGENDAMENTO", novoAgendamento);
                startActivity(intent);
                finish();
            });
        });
    }

    private void checarPermissaoNotificacao() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }
}
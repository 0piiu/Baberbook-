package com.example.barberbook.controller;

import android.content.Intent;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import com.example.barberbook.R;
import com.example.barberbook.controller.model.entity.Agendamento;
import java.io.File;
import java.io.FileOutputStream;

public class ResumoActivity extends AppCompatActivity {

    private LinearLayout layoutComprovante; // Variável para capturar o visual do comprovante

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resum);

        Agendamento agendamento = (Agendamento) getIntent().getSerializableExtra("AGENDAMENTO");

        layoutComprovante = findViewById(R.id.layoutComprovante); // Encontra o Card na tela
        TextView txtCliente = findViewById(R.id.txtResumoCliente);
        TextView txtServico = findViewById(R.id.txtResumoServico);
        TextView txtDataHora = findViewById(R.id.txtResumoDataHora);
        TextView txtValor = findViewById(R.id.txtResumoValor);

        Button btnLigar = findViewById(R.id.btnLigarBarbearia);
        Button btnCompartilhar = findViewById(R.id.btnCompartilhar);
        Button btnVoltar = findViewById(R.id.btnVoltarInicio);

        if (agendamento != null) {
            txtCliente.setText("Cliente: " + agendamento.getClienteNome());
            txtServico.setText("Serviço: " + agendamento.getServicoNome());
            txtDataHora.setText("Data: " + agendamento.getDataHorario());
            txtValor.setText(String.format("Total: R$ %.2f", agendamento.getValor()));
        }

        btnLigar.setOnClickListener(v -> {
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:11999998888"));
            startActivity(callIntent);
        });

        // Ação para Gerar PDF e Compartilhar
        btnCompartilhar.setOnClickListener(v -> gerarECompartilharPDF());

        btnVoltar.setOnClickListener(v -> {
            Intent mainIntent = new Intent(ResumoActivity.this, MainActivity.class);
            mainIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(mainIntent);
            finish();
        });
    }

    private void gerarECompartilharPDF() {
        // 1. Cria o documento PDF nativo
        PdfDocument document = new PdfDocument();

        // 2. Define o tamanho da página igual ao tamanho do Card na tela
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(
                layoutComprovante.getWidth(), layoutComprovante.getHeight(), 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);

        // 3. Desenha o conteúdo do Card (layoutComprovante) dentro da página do PDF
        layoutComprovante.draw(page.getCanvas());
        document.finishPage(page);

        try {
            // 4. Cria a pasta e o arquivo no cache interno do aplicativo
            File pdfDir = new File(getCacheDir(), "pdfs");
            if (!pdfDir.exists()) {
                pdfDir.mkdirs();
            }
            File file = new File(pdfDir, "Comprovante_BarberBook.pdf");
            FileOutputStream fos = new FileOutputStream(file);
            document.writeTo(fos);
            document.close();
            fos.close();

            // 5. Gera a URI segura através do FileProvider
            Uri pdfUri = FileProvider.getUriForFile(this, "com.example.barberbook.fileprovider", file);

            // 6. Compartilha via Intent
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/pdf");
            shareIntent.putExtra(Intent.EXTRA_STREAM, pdfUri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION); // Permissão para o WhatsApp ler o arquivo

            startActivity(Intent.createChooser(shareIntent, "Compartilhar Comprovante:"));

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Erro ao gerar o PDF", Toast.LENGTH_SHORT).show();
        }
    }
}
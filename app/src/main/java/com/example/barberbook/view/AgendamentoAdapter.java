package com.example.barberbook.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.barberbook.R;
import com.example.barberbook.controller.model.entity.Agendamento;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class AgendamentoAdapter extends RecyclerView.Adapter<AgendamentoAdapter.ViewHolder> {

    public interface OnDeleteClickListener {
        void onDeleteClick(Agendamento agendamento, int position);
    }

    private final List<Agendamento> agendamentos;
    private final OnDeleteClickListener deleteListener;

    public AgendamentoAdapter(List<Agendamento> agendamentos, OnDeleteClickListener deleteListener) {
        this.agendamentos = agendamentos;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_agendamento, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Agendamento agendamento = agendamentos.get(position);

        holder.txtCliente.setText("Cliente: " + agendamento.getClienteNome());
        holder.txtServico.setText(agendamento.getServicoNome() + " - R$ " + agendamento.getValor());
        holder.txtData.setText(agendamento.getDataHorario());

        // Ação do botão deletar
        holder.btnDeletar.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDeleteClick(agendamento, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return agendamentos.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtCliente, txtServico, txtData;
        MaterialButton btnDeletar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtCliente = itemView.findViewById(R.id.txtHistCliente);
            txtServico = itemView.findViewById(R.id.txtHistServico);
            txtData = itemView.findViewById(R.id.txtHistData);
            btnDeletar = itemView.findViewById(R.id.btnDeletar);
        }
    }
}
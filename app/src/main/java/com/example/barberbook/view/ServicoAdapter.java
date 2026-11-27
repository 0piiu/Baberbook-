package com.example.barberbook.view;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.barberbook.R;
import com.example.barberbook.controller.model.entity.Servico;
import java.util.List;
import java.util.Locale;

public class ServicoAdapter extends RecyclerView.Adapter<ServicoAdapter.ServicoViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Servico servico);
    }

    private final List<Servico> listaServicos;
    private final OnItemClickListener listener;
    private int posicaoSelecionada = -1;

    public ServicoAdapter(List<Servico> listaServicos, OnItemClickListener listener) {
        this.listaServicos = listaServicos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ServicoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_servico, parent, false);
        return new ServicoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServicoViewHolder holder, int position) {
        Servico servico = listaServicos.get(position);
        holder.txtNome.setText(servico.getNome());
        holder.txtDuracao.setText(servico.getDuracao());
        holder.txtPreco.setText(String.format(Locale.getDefault(), "R$ %.2f", servico.getPreco()));

        boolean selecionado = (position == posicaoSelecionada);
        holder.itemView.setSelected(selecionado);

        if (selecionado) {
            holder.txtNome.setTextColor(Color.WHITE);
            holder.txtDuracao.setTextColor(Color.parseColor("#FFF3E0"));
            holder.txtPreco.setTextColor(Color.WHITE);
        } else {
            holder.txtNome.setTextColor(Color.WHITE);
            holder.txtDuracao.setTextColor(Color.parseColor("#9E9E9E"));
            holder.txtPreco.setTextColor(Color.WHITE);
        }

        holder.itemView.setOnClickListener(v -> {
            int anterior = posicaoSelecionada;
            posicaoSelecionada = holder.getAdapterPosition();
            notifyItemChanged(anterior);
            notifyItemChanged(posicaoSelecionada);
            listener.onItemClick(servico);
        });
    }

    @Override
    public int getItemCount() {
        return listaServicos.size();
    }

    static class ServicoViewHolder extends RecyclerView.ViewHolder {
        TextView txtNome, txtPreco, txtDuracao;

        public ServicoViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNome = itemView.findViewById(R.id.txtItemNome);
            txtPreco = itemView.findViewById(R.id.txtItemPreco);
            txtDuracao = itemView.findViewById(R.id.txtItemDuracao);
        }
    }
}
package com.example.appcosecha.Adaptador;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.appcosecha.Modelos.DetalleDnisAgrupados;
import com.example.appcosecha.Modelos.Grupos;
import com.example.appcosecha.Modelos.GuiasPendientesGenerar;
import com.example.appcosecha.R;

import java.util.ArrayList;


public class Consultar_GuiasPendientesGenerar_A extends RecyclerView.Adapter<Consultar_GuiasPendientesGenerar_A.ViewHolder_Recepcion> {
    private final ArrayList<GuiasPendientesGenerar> lista;
    private ClickListener<GuiasPendientesGenerar> clickListener;
    private int conteo = 0;

    public Consultar_GuiasPendientesGenerar_A(ArrayList<GuiasPendientesGenerar> lis) {
        this.lista = lis;
        conteo = 0;
    }

    @Override
    public ViewHolder_Recepcion onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.listado_guiaspendientes, parent, false);
        return new ViewHolder_Recepcion(view);
    }


    @Override
    public void onBindViewHolder(ViewHolder_Recepcion holder, final int position) {
        final GuiasPendientesGenerar lis = lista.get(position);
        conteo = position + 1;
        holder._fundo.setText(lista.get(position).get_fundo());
        holder._categoria.setText(lista.get(position).get_categoria());
        holder._variedad.setText(lista.get(position).get_variedad());
        holder._total_jarras.setText(lista.get(position).get_totaljarras()+"");
        holder._total_jabas.setText(lista.get(position).get_totaljabas()+"");
        holder._btngenerar.setOnClickListener(v -> {
            clickListener.onItemClick(lis);
        });
    }

    public void setOnItemClickListener(ClickListener<GuiasPendientesGenerar> movieClickListener) {
        this.clickListener = movieClickListener;
    }
    @Override
    public int getItemCount() {
        return lista.size();
    }

    public static class ViewHolder_Recepcion extends RecyclerView.ViewHolder {
        public TextView _fundo, _categoria,_variedad,_total_jarras,_total_jabas;
        public ImageView _btngenerar;

        public ViewHolder_Recepcion(View itemView) {
            super(itemView);
            _fundo = itemView.findViewById(R.id.txtfundo);
            _categoria = itemView.findViewById(R.id.txtcategoria);
            _variedad= itemView.findViewById(R.id.txtvariedad);
            _total_jarras= itemView.findViewById(R.id.txttotaljarras);
            _total_jabas= itemView.findViewById(R.id.txttotaljabas);
            _btngenerar= itemView.findViewById(R.id.btngenerar);
        }
    }
}



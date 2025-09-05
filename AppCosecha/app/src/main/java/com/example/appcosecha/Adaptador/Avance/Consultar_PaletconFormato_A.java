package com.example.appcosecha.Adaptador.Avance;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.appcosecha.Adaptador.ClickListener;
import com.example.appcosecha.Modelos.Avance;
import com.example.appcosecha.Modelos.ReportePaletconFormato;
import com.example.appcosecha.R;

import java.util.ArrayList;


public class Consultar_PaletconFormato_A extends RecyclerView.Adapter<Consultar_PaletconFormato_A.ViewHolder_Recepcion> {
    private final ArrayList<ReportePaletconFormato> lista;
    private ClickListener<ReportePaletconFormato> clickListener;

    public Consultar_PaletconFormato_A(ArrayList<ReportePaletconFormato> lis) {
        this.lista = lis;
    }

    @Override
    public ViewHolder_Recepcion onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.listado_palets_con_formato, parent, false);
        return new ViewHolder_Recepcion(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder_Recepcion holder, final int position) {
        final ReportePaletconFormato lis = lista.get(position);

        holder._codigo.setText(lista.get(position).get_codpalet());
        holder._cliente.setText(lista.get(position).get_cliente());
        holder._formato.setText(lista.get(position).get_formato() );
        holder._pesonetocaja.setText(lista.get(position).get_pesonetocaja());
        holder._numcajas.setText(lista.get(position).get_numcajas());
        holder._totalpesoneto.setText(lista.get(position).get_totalpesoneto());

    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public void setOnItemClickListener(ClickListener<ReportePaletconFormato> movieClickListener) {
        this.clickListener = movieClickListener;
    }

    public static class ViewHolder_Recepcion extends RecyclerView.ViewHolder {
        public TextView _codigo, _cliente,_formato,_pesonetocaja,_numcajas,_totalpesoneto;


        public ViewHolder_Recepcion(View itemView) {
            super(itemView);
            _codigo = itemView.findViewById(R.id.txtcodigo);
            _cliente = itemView.findViewById(R.id.txtcliente);
            _formato = itemView.findViewById(R.id.txtformato);
            _pesonetocaja = itemView.findViewById(R.id.txtpesonetocaja);
            _numcajas = itemView.findViewById(R.id.txtnumcajas);
            _totalpesoneto = itemView.findViewById(R.id.txttotalpesoneto);
        }
    }
}



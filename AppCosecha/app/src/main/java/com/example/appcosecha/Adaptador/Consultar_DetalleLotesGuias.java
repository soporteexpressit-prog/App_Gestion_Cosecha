package com.example.appcosecha.Adaptador;


import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.appcosecha.Modelos.DetalleDnisAgrupados;
import com.example.appcosecha.Modelos.LotesGuiasPendientes;
import com.example.appcosecha.R;
import com.example.appcosecha.VariablesGlobales;

import java.util.ArrayList;


public class Consultar_DetalleLotesGuias extends RecyclerView.Adapter<Consultar_DetalleLotesGuias.ViewHolder_DetalleOrden>{

    private final ArrayList<LotesGuiasPendientes.Detalle_LotesGuias_obj> lista;
    public VariablesGlobales va_lista = VariablesGlobales.getInstance();
    private ClickListener4<LotesGuiasPendientes.Detalle_LotesGuias_obj> clickListener;
    public Consultar_DetalleLotesGuias(ArrayList<LotesGuiasPendientes.Detalle_LotesGuias_obj> movieList){
        this.lista = movieList;
    }

    @Override
    public ViewHolder_DetalleOrden onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.listado_items_lotes_guias,parent,false);
        return new ViewHolder_DetalleOrden(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder_DetalleOrden holder, final int position) {
        final LotesGuiasPendientes.Detalle_LotesGuias_obj lis = lista.get(position);
        holder._lote.setText(lista.get(position).get_codlote());

        holder._jarras.setText(lista.get(position).get_cantidad()+"");
        holder.btndelete.setOnClickListener(v -> {
            LotesGuiasPendientes.Detalle_LotesGuias_obj.listado_detalle.remove(position);
            clickListener.onItemClick(lis);
        });

    }
    @Override
    public int getItemCount() {
        return lista.size();
    }

    public void setOnItemClickListener(ClickListener4<LotesGuiasPendientes.Detalle_LotesGuias_obj> movieClickListener) {
        this.clickListener = movieClickListener;
    }

    public static class ViewHolder_DetalleOrden extends RecyclerView.ViewHolder {
        public TextView _lote,_jarras;
        public ImageButton btndelete;

        public ViewHolder_DetalleOrden(View itemView) {
            super(itemView);
            btndelete= itemView.findViewById(R.id.btndelete);
            _lote= itemView.findViewById(R.id.txtlote);
            _jarras= itemView.findViewById(R.id.txtjarras);
        }
    }
}




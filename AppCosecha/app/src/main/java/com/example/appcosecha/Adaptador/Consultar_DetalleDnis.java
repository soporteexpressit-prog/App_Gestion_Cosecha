package com.example.appcosecha.Adaptador;


import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.appcosecha.Modelos.DetalleDnisAgrupados;
import com.example.appcosecha.R;
import com.example.appcosecha.VariablesGlobales;

import java.util.ArrayList;


public class Consultar_DetalleDnis extends RecyclerView.Adapter<Consultar_DetalleDnis.ViewHolder_DetalleOrden>{

    private final ArrayList<DetalleDnisAgrupados.Detalle_Dni_obj> lista;
    public VariablesGlobales va_lista = VariablesGlobales.getInstance();
    private ClickListener4<DetalleDnisAgrupados.Detalle_Dni_obj> clickListener;
    public Consultar_DetalleDnis(ArrayList<DetalleDnisAgrupados.Detalle_Dni_obj> movieList){
        this.lista = movieList;
    }

    @Override
    public ViewHolder_DetalleOrden onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.listado_items_dni,parent,false);
        return new ViewHolder_DetalleOrden(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder_DetalleOrden holder, final int position) {
        final DetalleDnisAgrupados.Detalle_Dni_obj lis = lista.get(position);
        holder._dni.setText(lista.get(position).get_dni());
        if(lista.get(position).get_datos().equals("Pendiente Sincronización")){
            holder._datos.setTextColor(Color.rgb(255, 0, 0));
        }else{
            holder._datos.setTextColor(Color.rgb(23, 5, 2));
        }
        holder._datos.setText(lista.get(position).get_datos());
        holder.btndelete.setOnClickListener(v -> {
            DetalleDnisAgrupados.Detalle_Dni_obj.listado_detalle.remove(position);
            clickListener.onItemClick(lis);
        });

    }
    @Override
    public int getItemCount() {
        return lista.size();
    }

    public void setOnItemClickListener(ClickListener4<DetalleDnisAgrupados.Detalle_Dni_obj> movieClickListener) {
        this.clickListener = movieClickListener;
    }

    public static class ViewHolder_DetalleOrden extends RecyclerView.ViewHolder {
        public TextView _dni,_datos;
        public ImageButton btndelete;
        public ImageButton btn_imprimir;

        public ViewHolder_DetalleOrden(View itemView) {
            super(itemView);
            btndelete= itemView.findViewById(R.id.btndelete);
            _dni= itemView.findViewById(R.id.txtdni);
            _datos= itemView.findViewById(R.id.txtdatos);
        }
    }
}




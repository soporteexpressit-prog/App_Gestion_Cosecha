package com.example.appcosecha.Adaptador.AvanceJabero;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.appcosecha.Adaptador.ClickListener;
import com.example.appcosecha.Modelos.Avance;
import com.example.appcosecha.Modelos.Avance_Jabero;
import com.example.appcosecha.R;

import java.util.ArrayList;


public class Consultar_AvanceJabero_A extends RecyclerView.Adapter<Consultar_AvanceJabero_A.ViewHolder_Recepcion> {
    private final ArrayList<Avance_Jabero> lista;
    private ClickListener<Avance_Jabero> clickListener;

    public Consultar_AvanceJabero_A(ArrayList<Avance_Jabero> lis) {
        this.lista = lis;
    }

    @Override
    public ViewHolder_Recepcion onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.listado_avance_jabero, parent, false);
        return new ViewHolder_Recepcion(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder_Recepcion holder, final int position) {
        final Avance_Jabero lis = lista.get(position);

        holder._persona.setText(lista.get(position).get_datos_jabero());
        holder._numnacional.setText(lista.get(position).get_cantnacional() + "");
        holder._numnacional.setTextColor( Color.rgb(171, 31, 1));
        holder._numexport.setText(lista.get(position).get_cantexport() + "");
        holder._numexport.setTextColor( Color.rgb(35, 108, 39));

        holder._fecha.setText(lista.get(position).get_fechahora() + "");

        if(lista.get(position).get_migrado()==1){
            holder._estado.setText("Sincronizado");
            holder._estado.setTextColor( Color.rgb(35, 108, 39));
        }else{
            holder._estado.setText("Pendiente de Sincronización");
            holder._estado.setTextColor( Color.rgb(171, 31, 1));
        }
        holder._persona.setContentDescription(lista.get(position).get_codigo() + "");

    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public void setOnItemClickListener(ClickListener<Avance_Jabero> movieClickListener) {
        this.clickListener = movieClickListener;
    }

    public static class ViewHolder_Recepcion extends RecyclerView.ViewHolder {
        public TextView _persona, _codlote,_numnacional,_numexport, _fecha, _estado;


        public ViewHolder_Recepcion(View itemView) {
            super(itemView);
            _persona = itemView.findViewById(R.id.txtpersona);
            _codlote = itemView.findViewById(R.id.txtcodlote);
            _numnacional = itemView.findViewById(R.id.lblnacional);
            _numexport = itemView.findViewById(R.id.lblexport);
            _fecha = itemView.findViewById(R.id.txtfecha);
            _estado = itemView.findViewById(R.id.txtestado);
        }
    }
}



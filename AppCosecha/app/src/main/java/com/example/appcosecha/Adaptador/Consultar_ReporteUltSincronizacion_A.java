package com.example.appcosecha.Adaptador;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.appcosecha.Modelos.ControlRendimiento;
import com.example.appcosecha.Modelos.ReporteUltSincronizacion;
import com.example.appcosecha.R;

import java.util.ArrayList;


public class Consultar_ReporteUltSincronizacion_A extends RecyclerView.Adapter<Consultar_ReporteUltSincronizacion_A.ViewHolder_Recepcion> {
    private final ArrayList<ReporteUltSincronizacion> lista;
    private ClickListener<ReporteUltSincronizacion> clickListener;

    public Consultar_ReporteUltSincronizacion_A(ArrayList<ReporteUltSincronizacion> lis) {
        this.lista = lis;
    }

    @Override
    public ViewHolder_Recepcion onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.listado_ultsincronizacion, parent, false);
        return new ViewHolder_Recepcion(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder_Recepcion holder, final int position) {
        final ReporteUltSincronizacion lis = lista.get(position);

        holder._persona.setText(lista.get(position).get_datos());
        holder._total.setText(lista.get(position).get_total()+"");
        holder._hora.setText(lista.get(position).get_fechahora()+"");
        holder._tiempo.setText(lista.get(position).get_transicion()+"");
        holder._persona.setContentDescription(lista.get(position).get_datos() + "");

    }

    @Override
    public int getItemCount() {
        return lista.size();
    }


    public static class ViewHolder_Recepcion extends RecyclerView.ViewHolder {
        public TextView _persona, _total,_hora,_tiempo;
        public ViewHolder_Recepcion(View itemView) {
            super(itemView);
            _persona = itemView.findViewById(R.id.txtpersona);
            _total = itemView.findViewById(R.id.txttotalkilos);
            _hora = itemView.findViewById(R.id.txtfechahora);
            _tiempo = itemView.findViewById(R.id.txttiempo);
        }
    }
}



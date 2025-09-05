package com.example.appcosecha.Adaptador;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.appcosecha.Modelos.AvanceTransportista;
import com.example.appcosecha.R;

import java.util.ArrayList;


public class Consultar_AvanceTransportista_A extends RecyclerView.Adapter<Consultar_AvanceTransportista_A.ViewHolder_Recepcion> {
    private final ArrayList<AvanceTransportista> lista;
    private int conteo = 0;

    public Consultar_AvanceTransportista_A(ArrayList<AvanceTransportista> lis) {
        this.lista = lis;
        conteo = 0;
    }

    @Override
    public ViewHolder_Recepcion onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.listado_avance_transportista, parent, false);
        return new ViewHolder_Recepcion(view);
    }


    @Override
    public void onBindViewHolder(ViewHolder_Recepcion holder, final int position) {
        final AvanceTransportista lis = lista.get(position);
        conteo = position + 1;
        holder._variedad.setText(lista.get(position).get_variedad());
        holder._total.setText(lista.get(position).get_totaljabas() + "");
        if(lista.get(position).get_estado().equals("PENDIENTE")){
            holder._estado.setTextColor(Color.RED);
        }else if(lista.get(position).get_estado().equals("COMPARTIDO")){
            holder._estado.setTextColor(Color.rgb(255, 140, 0));
        }
        holder._estado.setText(lista.get(position).get_estado());

    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public static class ViewHolder_Recepcion extends RecyclerView.ViewHolder {
        public TextView _variedad, _total,_estado;

        public ViewHolder_Recepcion(View itemView) {
            super(itemView);
            _variedad = itemView.findViewById(R.id.txtvariedad);
            _total = itemView.findViewById(R.id.txttotaljabas);
            _estado = itemView.findViewById(R.id.txtestado);
        }
    }
}



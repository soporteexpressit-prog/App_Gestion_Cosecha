package com.example.appcosecha.Adaptador;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.appcosecha.Modelos.ControlRendimiento;
import com.example.appcosecha.Modelos.DetalleDnisAgrupados;
import com.example.appcosecha.R;

import java.util.ArrayList;


public class Consultar_ControlRendimiento_A extends RecyclerView.Adapter<Consultar_ControlRendimiento_A.ViewHolder_Recepcion> {
    private final ArrayList<ControlRendimiento> lista;
    private ClickListener<ControlRendimiento> clickListener;
    private int conteo = 0;

    public Consultar_ControlRendimiento_A(ArrayList<ControlRendimiento> lis) {
        this.lista = lis;
        conteo = 0;
    }

    @Override
    public ViewHolder_Recepcion onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.listado_controlrendimiento, parent, false);
        return new ViewHolder_Recepcion(view);
    }


    @Override
    public void onBindViewHolder(ViewHolder_Recepcion holder, final int position) {
        final ControlRendimiento lis = lista.get(position);
        conteo = position + 1;
        holder._persona.setText(lista.get(position).get_datos());
        holder._total.setText(lista.get(position).get_total() + "");
        holder._num.setText(conteo + "");
        holder._lote.setText(lista.get(position).get_lote());
        holder._caporal.setText(lista.get(position).get_caporal());
        holder._persona.setContentDescription(lista.get(position).get_datos() + "");
        holder._tiempo.setText(lista.get(position).get_tiempo());
        if(lista.get(position).get_estado().equals("ACTIVO")){
            holder._estado.setVisibility(View.GONE);

        }else{

            holder._estado.setVisibility(View.VISIBLE);
            holder._estado.setText(lista.get(position).get_estado().toString());
            if(lista.get(position).get_estado().equals("BLOQUEADO")){
                holder._estado.setTextColor(Color.RED);
            }else if(lista.get(position).get_estado().equals("CAPACITACIÓN")){
                holder._estado.setTextColor(Color.rgb(139, 0, 139));
            }else{
                holder._estado.setTextColor(Color.rgb(255, 140, 0));
            }
        }
        holder._btnreportar.setOnClickListener(v -> {
            clickListener.onItemClick(lis);
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public void setOnItemClickListener(ClickListener<ControlRendimiento> movieClickListener) {
        this.clickListener = movieClickListener;
    }

    public static class ViewHolder_Recepcion extends RecyclerView.ViewHolder {
        public TextView _persona, _total, _num, _lote, _caporal, _tiempo,_estado;
        public ImageView _btnreportar;

        public ViewHolder_Recepcion(View itemView) {
            super(itemView);
            _persona = itemView.findViewById(R.id.txtpersona);
            _total = itemView.findViewById(R.id.txttotalkilos);
            _num = itemView.findViewById(R.id.txtnum);
            _lote = itemView.findViewById(R.id.txtlote);
            _caporal = itemView.findViewById(R.id.txtcaporal);
            _tiempo = itemView.findViewById(R.id.txttiempo);
            _btnreportar = itemView.findViewById(R.id.btnreportar);
            _estado = itemView.findViewById(R.id.txtestado);
            //_fecha = itemView.findViewById(R.id.txtfecha);
            //_estado = itemView.findViewById(R.id.txtestado);
        }
    }
}



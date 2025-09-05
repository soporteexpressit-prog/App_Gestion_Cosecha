package com.example.appcosecha.Adaptador.Avance;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.appcosecha.Adaptador.ClickListener;
import com.example.appcosecha.Adaptador.ClickListener4;
import com.example.appcosecha.Modelos.DetalleUnidadesAvance;
import com.example.appcosecha.R;
import com.example.appcosecha.VariablesGlobales;

import java.util.ArrayList;

public class Consultar_DetalleUnidades extends RecyclerView.Adapter<Consultar_DetalleUnidades.ViewHolder_DetalleOrden> {

    private final ArrayList<DetalleUnidadesAvance> lista;
    private ClickListener<DetalleUnidadesAvance> onItemEliminarListener;
    private ClickListener4<DetalleUnidadesAvance> onItemEditClickListener;

    public Consultar_DetalleUnidades(ArrayList<DetalleUnidadesAvance> movieList) {
        this.lista = movieList;
    }

    @Override
    public ViewHolder_DetalleOrden onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.listado_items_unidades, parent, false);
        return new ViewHolder_DetalleOrden(view);
    }

    @SuppressLint("ResourceAsColor")
    @Override
    public void onBindViewHolder(ViewHolder_DetalleOrden holder, final int position) {
        final DetalleUnidadesAvance lis = lista.get(position);
        holder._codunidad.setText(lista.get(position).get_codunidad());
        holder._codunidad.setContentDescription(lista.get(position).get_fechahora());


        holder.btnedit.setOnClickListener(v -> {
            if (DetalleUnidadesAvance.listado.get(position).get_categoria().equals("EXPORTACIÓN")) {
                DetalleUnidadesAvance.listado.get(position).set_categoria("NACIONAL");
            } else {
                DetalleUnidadesAvance.listado.get(position).set_categoria("EXPORTACIÓN");
            }

            onItemEditClickListener.onItemClick(lis);
        });
        holder._categoria.setText(lista.get(position).get_categoria());
        if(lista.get(position).get_categoria().equals("EXPORTACIÓN")){
            holder._categoria.setTextColor( Color.rgb(35, 108, 39));
        }else{
            holder._categoria.setTextColor( Color.rgb(171, 31, 1));
        }
        holder.btndelete.setOnClickListener(v -> {
            DetalleUnidadesAvance.listado.remove(position);
            onItemEliminarListener.onItemClick(lis);
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public void setOnItemClickListener(ClickListener<DetalleUnidadesAvance> onItemEliminarListener) {
        this.onItemEliminarListener = onItemEliminarListener;
    }

    public void setOnItemClickListener2(ClickListener4<DetalleUnidadesAvance> onItemEditClickListener) {
        this.onItemEditClickListener = onItemEditClickListener;
    }

    public static class ViewHolder_DetalleOrden extends RecyclerView.ViewHolder {
        public TextView _codunidad,_categoria;
        public ImageButton btndelete, btnedit;

        public ViewHolder_DetalleOrden(View itemView) {
            super(itemView);
            btnedit = itemView.findViewById(R.id.btnedit);
            btndelete = itemView.findViewById(R.id.btndelete);
            _codunidad = itemView.findViewById(R.id.txtunidad);
            _categoria = itemView.findViewById(R.id.txtcategoria);
        }
    }
}

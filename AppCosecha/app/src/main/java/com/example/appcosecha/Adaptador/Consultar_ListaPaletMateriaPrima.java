package com.example.appcosecha.Adaptador;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.appcosecha.Modelos.PaletMateriaPrima;
import com.example.appcosecha.R;

import java.util.ArrayList;

public class Consultar_ListaPaletMateriaPrima extends RecyclerView.Adapter<Consultar_ListaPaletMateriaPrima.ViewHolder_DetalleOrden> {

        private final ArrayList<PaletMateriaPrima> lista;
        private ClickListener<PaletMateriaPrima> onItemEliminarListener;
        private ClickListener4<PaletMateriaPrima> onItemEditClickListener;

        public Consultar_ListaPaletMateriaPrima(ArrayList<PaletMateriaPrima> movieList) {
            this.lista = movieList;
        }

        @Override
        public Consultar_ListaPaletMateriaPrima.ViewHolder_DetalleOrden onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.listado_palet_materia_prima, parent, false);
            return new Consultar_ListaPaletMateriaPrima.ViewHolder_DetalleOrden(view);
        }


        @Override
        public void onBindViewHolder(Consultar_ListaPaletMateriaPrima.ViewHolder_DetalleOrden holder, final int position) {
            final PaletMateriaPrima lis = lista.get(position);
            holder._codigo.setText(lista.get(position).get_codigo());
            holder._estado.setContentDescription(lista.get(position).get_estado());


            holder.btnedit.setOnClickListener(v -> {
                if (PaletMateriaPrima.listado.get(position).get_estado().equals("ABIERTO")) {
                    PaletMateriaPrima.listado.get(position).set_estado("CERRADO");
                } else {
                    PaletMateriaPrima.listado.get(position).set_estado("ABIERTO");
                }

                onItemEditClickListener.onItemClick(lis);
            });
            holder._estado.setText(lista.get(position).get_estado());
            if(lista.get(position).get_estado().equals("CERRADO")){
                holder._estado.setTextColor( Color.rgb(35, 108, 39));
            }else{
                holder._estado.setTextColor( Color.rgb(171, 31, 1));
            }
            holder.btndelete.setOnClickListener(v -> {
                PaletMateriaPrima.listado.remove(position);
                onItemEliminarListener.onItemClick(lis);
            });
        }

        @Override
        public int getItemCount() {
            return lista.size();
        }

        public void setOnItemClickListener(ClickListener<PaletMateriaPrima> onItemEliminarListener) {
            this.onItemEliminarListener = onItemEliminarListener;
        }

        public void setOnItemClickListener2(ClickListener4<PaletMateriaPrima> onItemEditClickListener) {
            this.onItemEditClickListener = onItemEditClickListener;
        }

        public static class ViewHolder_DetalleOrden extends RecyclerView.ViewHolder {
            public TextView _codigo,_estado;
            public ImageButton btndelete, btnedit;

            public ViewHolder_DetalleOrden(View itemView) {
                super(itemView);
                btnedit = itemView.findViewById(R.id.btnedit);
                btndelete = itemView.findViewById(R.id.btndelete);
                _codigo = itemView.findViewById(R.id.txtcodigo);
                _estado = itemView.findViewById(R.id.txtestado);
            }
        }
    }


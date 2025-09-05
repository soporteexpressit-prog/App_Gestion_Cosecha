package com.example.appcosecha.Adaptador.Grupos;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appcosecha.Adaptador.ClickListener;
import com.example.appcosecha.Adaptador.ClickListener3;
import com.example.appcosecha.Adaptador.ClickListener4;
import com.example.appcosecha.Adaptador.ClickListener5;
import com.example.appcosecha.Modelos.Grupos;
import com.example.appcosecha.R;

import java.util.ArrayList;
import java.util.List;


public class Consultar_Grupos_A extends RecyclerView.Adapter<Consultar_Grupos_A.ViewHolder_Recepcion>{
    private final ArrayList<Grupos> lista;
    private ClickListener<Grupos> clickListener;
    private ClickListener4<Grupos> clickListener4;
    private ClickListener3<Grupos> clickListener3;
    private ClickListener5<Grupos> clickListener5;
    Grupos lis = null;

    public Consultar_Grupos_A(Context context,ArrayList<Grupos> lis){
        this.lista = lis;
    }

    @NonNull
    @Override
    public ViewHolder_Recepcion onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.listado_grupos, parent, false);
        return new ViewHolder_Recepcion(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder_Recepcion holder, int position) {
        //holder.bindView(String.valueOf(lista.get(position)));
        //lis = lista.get(position);
        lis = lista.get( position);

        holder._grupo.setText("GRUPO "+lista.get(position).get_codigo());
        holder._fecha.setText(lista.get(position).get_fechahora());
        holder._codlote.setText(lista.get(position).get_codlote()+ "");
        holder._estado.setText(lista.get(position).get_estado()+ "");
        holder._numpersonas.setText(lista.get(position).get_numpersonas());
        holder._variedad.setText(lista.get(position).get_codvariedad());
        holder._grupo.setContentDescription(lista.get(position).get_codcaporal()+ "");

        // holder.btn_editar.setOnClickListener(v -> clickListener.onItemClick(lis));
        //holder.btn_qr.setOnClickListener(v -> clickListener4.onItemClick(lis));
    }
    public void setOnItemClickListener(ClickListener<Grupos> movieClickListener) {
        this.clickListener = movieClickListener;
    }
    public void setOnItemClickListener2(ClickListener4<Grupos> movieClickListener) {
        this.clickListener4 = movieClickListener;
    }
    public void setOnItemClickListener3(ClickListener3<Grupos> movieClickListener) {
        this.clickListener3 = movieClickListener;
    }
    public void setOnItemClickListener5(ClickListener5<Grupos> movieClickListener) {
        this.clickListener5 = movieClickListener;
    }
    @Override
    public int getItemCount() {
        return lista.size();
    }

    class ViewHolder_Recepcion extends RecyclerView.ViewHolder implements View.OnClickListener, PopupMenu.OnMenuItemClickListener {
        public TextView _grupo,_fecha,_personas,_estado,_codlote,_numpersonas,_variedad;
        public ImageButton btnopcion;

        private static final String TAG = "MyViewHolder";

        public ViewHolder_Recepcion(@NonNull View itemView) {
            super(itemView);
            btnopcion= itemView.findViewById(R.id.btnopcion);
            _codlote= itemView.findViewById(R.id.txtcodlote);
            _grupo= itemView.findViewById(R.id.txtgrupo);
            _fecha= itemView.findViewById(R.id.txtfecha);
            _numpersonas= itemView.findViewById(R.id.txtnumpersonas);
            _estado= itemView.findViewById(R.id.txtestado);
            _variedad= itemView.findViewById(R.id.txtcodvariedad);
            btnopcion.setOnClickListener(this);
        }

        //void bindView(String movie) {
        //    textView.setText(movie);
        //}

        @Override
        public void onClick(View v) {
            showPopupMenu(v);
        }

        private void showPopupMenu(View view) {
            PopupMenu popupMenu = new PopupMenu(view.getContext(), view);
            popupMenu.inflate(R.menu.popupmenu_grupo);
            popupMenu.setOnMenuItemClickListener(this);
            popupMenu.show();
        }

        @Override
        public boolean onMenuItemClick(MenuItem item) {
            lis = lista.get(getAdapterPosition());
            switch (item.getItemId()) {
                case R.id.actioneditar:
                    clickListener.onItemClick(lis);
                    // Acción para el elemento "EDITAR"
                    return true;
                case R.id.actioncompartir:
                    clickListener4.onItemClick(lis);
                    // Acción para el elemento "COMPARTIR"
                    return true;
                case R.id.actioneliminar:
                    clickListener3.onItemClick(lis);
                    // Acción para el elemento "ELIMINAR"
                    return true;
                case R.id.actionduplicar:
                    clickListener5.onItemClick(lis);
                    // Acción para el elemento "ELIMINAR"
                    return true;
                default:
                    return false;
            }
        }

    }

}

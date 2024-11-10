package com.example.d308vacationplanner;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.d308vacationplanner.UI.Item_Excursion;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.List;

public class Adapter_Excursion extends RecyclerView.Adapter<Adapter_Excursion.ViewHolder_Excursion>{
    //Holds reference to the views within the item layout.

    private List<Item_Excursion> itemList;
    public ExcursionItemClickListener clickListener;

    public void setClickListener(ExcursionItemClickListener eListener){
        this.clickListener = eListener;
    }
    public Adapter_Excursion (List<Item_Excursion>itemList){
        this.itemList = itemList;
    }

    public ViewHolder_Excursion onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        //Responsible for creating the view holder for the vacation view.
        View itemView = LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.item_excursion,parent, false);
        return new ViewHolder_Excursion(itemView);
    }



    @Override
    public void onBindViewHolder(@NonNull ViewHolder_Excursion holder, int position){
        //Binds the data from the dataset to the Excursion view within the view holder.
        DateFormat dateFormat = new SimpleDateFormat("mm-dd-yyyy");

        Item_Excursion item = itemList.get(position);
        holder.title.setText(item.getTitle());
        holder.date.setText(dateFormat.format(item.getDate()));
    }

    @Override
    public int getItemCount(){
        //Returns the total number of items iin the dataset
        return itemList.size();
    }

    public class ViewHolder_Excursion extends RecyclerView.ViewHolder implements View.OnClickListener {
        TextView title;
        TextView date;

        public ViewHolder_Excursion(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title_txt);
            date = itemView.findViewById(R.id.date_txt);

            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View v){
            if(clickListener != null){
                clickListener.onClick(v, getAdapterPosition());
            }
        }


    }
}

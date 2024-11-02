package com.example.d308vacationplanner;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.w3c.dom.Text;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class Adapter_Vacation extends RecyclerView.Adapter<Adapter_Vacation.ViewHolder_Vacation> {

    private List<Item_Vacation> itemList;
    public VacationItemClickListener clickListener;
    public void setClickListener(VacationItemClickListener vListener){
        this.clickListener = vListener;
    }
    public Adapter_Vacation(List<Item_Vacation>itemList){
        this.itemList = itemList;
    }

    @NonNull
    @Override
    public ViewHolder_Vacation onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        //Responsible for creating the view holder for the vacation view
        View itemView = LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.item_vacation,parent, false);
        return new ViewHolder_Vacation(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder_Vacation holder, int position) {
        //Binds the data from the dataset to the Vacation view within the view holder.
        DateFormat dateFormat = new SimpleDateFormat("mm-dd-yyyy");


        Item_Vacation item = itemList.get(position);
        holder.title.setText(item.getTitle());
        holder.hotel.setText(item.getHotel());
        holder.startDate.setText(dateFormat.format(item.getStartDate()));
        holder.endDate.setText(dateFormat.format(item.getEndDate()));
    }

    @Override
    public int getItemCount() {
        //Returns the total number of items in the dataset.
        return itemList.size();
    }

    public class ViewHolder_Vacation extends RecyclerView.ViewHolder implements View.OnClickListener{
        //Holds references to the views within the item layout.
        TextView title;
        TextView hotel;
        TextView startDate;
        TextView endDate;
        public ViewHolder_Vacation(@NonNull View itemView){
            super(itemView);
            title = itemView.findViewById(R.id.title_txt);
            hotel = itemView.findViewById(R.id.hotel_txt);
            startDate = itemView.findViewById(R.id.start_txt);
            endDate = itemView.findViewById(R.id.end_txt);

            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {
            if(clickListener != null){
                clickListener.onClick(v, getAdapterPosition());
            }
        }
    }
}

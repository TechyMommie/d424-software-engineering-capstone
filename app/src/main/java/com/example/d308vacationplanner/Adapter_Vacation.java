package com.example.d308vacationplanner;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.d308vacationplanner.UI.Detail_Vacation;
import com.example.d308vacationplanner.UI.Item_Vacation;
import com.example.d308vacationplanner.UI.Vacation_View;
import com.example.d308vacationplanner.entities.Vacation;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class Adapter_Vacation extends RecyclerView.Adapter<Adapter_Vacation.ViewHolder_Vacation> {
    private List<Vacation> itemList;
    public VacationItemClickListener clickListener;
    public void setClickListener(VacationItemClickListener vListener){
        this.clickListener = vListener;
    }
    public Adapter_Vacation(List<Vacation>itemList){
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
        Vacation item = itemList.get(position);
        holder.txtTitle.setText(item.getVacationTitle());
        holder.txtHotel.setText(item.getHotelName());
        holder.txtStartDate.setText(DateFmt.format(item.getStartDate()));//== null ? "": item.getStartDate());
        holder.txtEndDate.setText(DateFmt.format(item.getEndDate())); //== null ? "": item.getEndDate());
        holder.boundItem =item;
    }

    @Override
    public int getItemCount() {
        //Returns the total number of items in the dataset.
        //Note: Add protection in case the count is zero
        return itemList.size();
    }

    public void setData(List<Vacation> data){
        this.itemList = data;
        notifyDataSetChanged();
    }
    public Vacation getItem(int position){return itemList.get(position);}

    public class ViewHolder_Vacation extends RecyclerView.ViewHolder implements View.OnClickListener{
        //Holds references to the views within the item layout.
        TextView txtTitle,txtHotel,txtStartDate,txtEndDate;
        Vacation boundItem;
        public ViewHolder_Vacation(@NonNull View itemView){
            super(itemView);
            txtTitle = itemView.findViewById(R.id.title_txt);
            txtHotel = itemView.findViewById(R.id.hotel_txt);
            txtStartDate = itemView.findViewById(R.id.start_txt);
            txtEndDate = itemView.findViewById(R.id.end_txt);
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {
            int position = getAdapterPosition();
            if(position == RecyclerView.NO_POSITION)return;

            Vacation item = (boundItem != null) ? boundItem : itemList.get(position);

            if(clickListener != null){
                clickListener.onClick(v,position);
            }

            Intent intent = new Intent(v.getContext(), Detail_Vacation.class);
            intent.putExtra("vacationId",item.getVacationId());
            v.getContext().startActivity(intent);
        }
    }

}


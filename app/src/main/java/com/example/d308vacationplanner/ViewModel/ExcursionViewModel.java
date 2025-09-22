package com.example.d308vacationplanner.ViewModel;
import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.d308vacationplanner.database.Repository;
import com.example.d308vacationplanner.entities.Excursion;

import java.util.List;

public class ExcursionViewModel extends AndroidViewModel {
    private Repository repository;
    //LiveData
    private LiveData<List<Excursion>> allExcursion;

    public ExcursionViewModel(@NonNull Application application){
        super(application);
        this.repository = new Repository(application);
    }
    public LiveData<List<Excursion>> getAllExcursions(){

        return allExcursion;
    }

    public void getExcursion(int excursionId){

    }
    public void forVacation(int vacationId){

    }
    //Insert
    public void addNewExcursion(Excursion excursion){ repository.insertExcursion(excursion);}
    //Delete
    public void deleteExcursion(Excursion excursion){repository.deleteExcursion(excursion);}
    //Update
    public void updateExcursion(Excursion excursion){repository.updateExcursion(excursion);}
}

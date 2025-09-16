package com.example.d308vacationplanner.database;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.d308vacationplanner.dao.ExcursionDAO;
import com.example.d308vacationplanner.dao.VacationDAO;
import com.example.d308vacationplanner.entities.Excursion;
import com.example.d308vacationplanner.entities.Vacation;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Repository {

    private ExcursionDAO mExcursionDAO;
    private VacationDAO mVacationDAO;
    private LiveData<List<Excursion>> mAllExcursions;
    private LiveData<List<Vacation>> mAllVacations;
    private static int NUMBER_OF_THREADS=4;
    static final ExecutorService databaseExecutor= Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public Repository(Application application) {
        VacationDatabaseBuilder db=VacationDatabaseBuilder.getDatabase(application);
        mExcursionDAO = db.excursionDAO();
        mVacationDAO = db.vacationDAO();

    }

//Vacations
    public LiveData<List<Vacation>> getmAllVacations(){
        databaseExecutor.execute(()->{
            mAllVacations=mVacationDAO.getAllVacations();
        });
        try{
            Thread.sleep(1000);
        }catch(InterruptedException e){
            throw new RuntimeException(e);
        }

        return mAllVacations;
    }

    public LiveData<Vacation>getVacation(int vacationId) {
        return mVacationDAO.getVacationById(vacationId);
    }

    public void insert(Vacation vacation) {
        databaseExecutor.execute(()->{
            mVacationDAO.Insert(vacation);
        });
        try{
            Thread.sleep(1000);
        }catch(InterruptedException e){
            e.printStackTrace();
        }
    }
    public void update(Vacation vacation){
        databaseExecutor.execute(()->{
            mVacationDAO.Update(vacation);
        });
        try{
            Thread.sleep(1000);
        }catch(InterruptedException e){
            e.printStackTrace();
        }
    }
    public void delete(Vacation vacation){
        databaseExecutor.execute(()->{
            mVacationDAO.Delete(vacation);
        });
        try{
            Thread.sleep(1000);
        }catch(InterruptedException e){
            e.printStackTrace();
        }
    }

//Excursions
    public LiveData<List<Excursion>>getmAllExcursions(){
        databaseExecutor.execute(()->{
            mAllExcursions=mExcursionDAO.getAllExcursions();
        });
        try{
            Thread.sleep(1000);
        }catch(InterruptedException e){
            throw new RuntimeException(e);
        }

        return mAllExcursions;
    }
    public LiveData<Excursion>getExcursion(int excursionId) {
        return mExcursionDAO.getExcursionById(excursionId);
    }
    public LiveData<List<Excursion>>getAssociatedExcursions(int vacationId){
        databaseExecutor.execute(()->{
            mAllExcursions=mExcursionDAO.getAssociatedExcursions(vacationId);
        });
        try{
            Thread.sleep(1000);
        }catch(InterruptedException e){
            throw new RuntimeException(e);
        }

        return mAllExcursions;
    }
    public void insert(Excursion excursion) {
        databaseExecutor.execute(()->{
            mExcursionDAO.Insert(excursion);
        });
        try{
            Thread.sleep(1000);
        }catch(InterruptedException e){
            e.printStackTrace();
        }
    }
    public void update(Excursion excursion){
        databaseExecutor.execute(()->{
            mExcursionDAO.Update(excursion);
        });
        try{
            Thread.sleep(1000);
        }catch(InterruptedException e){
            e.printStackTrace();
        }
    }
    public void delete(Excursion excursion){
        databaseExecutor.execute(()->{
            mExcursionDAO.Delete(excursion);
        });
        try{
            Thread.sleep(1000);
        }catch(InterruptedException e){
            e.printStackTrace();
        }
    }

    public void fillVacationIfEmpty() {
        databaseExecutor.execute(()->{
                    //Test Code
                    Vacation item1 = new Vacation("Item1",1,"Hotel1", "2025/11/21" ,"2025/12/3");
                    Vacation item2 = new Vacation("Item2",2,"Hotel2","2025/11/21" ,"2025/12/3");
                    Vacation item3 = new Vacation("Item3",3,"Hotel3","2025/11/21" ,"2025/12/3");
                    mVacationDAO.Insert(item1);
                    mVacationDAO.Insert(item2);
                    mVacationDAO.Insert(item3);
        });
    }

    public void fillExcursionIfEmpty(){
        databaseExecutor.execute(()->{
            Excursion item1 = new Excursion(1,"Boat Ride","2025/11/26", 1);
            Excursion item2 = new Excursion(1,"Boat Ride","2025/11/26", 1);
            Excursion item3 = new Excursion(1,"Boat Ride","2025/11/26", 2);
            Excursion item4 = new Excursion(1,"Boat Ride","2025/11/26", 3);
            Excursion item5 = new Excursion(1,"Boat Ride","2025/11/26", 3);
            mExcursionDAO.Insert(item1);
            mExcursionDAO.Insert(item2);
            mExcursionDAO.Insert(item3);
            mExcursionDAO.Insert(item4);
            mExcursionDAO.Insert(item5);
        });
    }
}

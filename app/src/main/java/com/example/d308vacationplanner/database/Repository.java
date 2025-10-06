package com.example.d308vacationplanner.database;
import android.app.Application;
import android.util.Log;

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
    VacationDatabaseBuilder db;
    private static int NUMBER_OF_THREADS=4;
    static final ExecutorService databaseExecutor= Executors.newSingleThreadExecutor();

    public Repository(Application application) {
        db = VacationDatabaseBuilder.getDatabase(application);
        mExcursionDAO = db.excursionDAO();
        mVacationDAO = db.vacationDAO();
    }

    //Vacations
    public LiveData<List<Vacation>> getmAllVacations(){
            return mVacationDAO.getAllVacations();
    }

    public LiveData<Vacation>getVacation(int vacationId) {
        return mVacationDAO.getVacationById(vacationId);
    }

    public void insertVacation(Vacation vacation) {
        databaseExecutor.execute(()->{
            try{mVacationDAO.Insert(vacation);}
            catch (Exception ex) { Log.e("DB", "insertVacation failed", ex); }
        });
    }

    public void updateVacation(Vacation vacation){
        databaseExecutor.execute(()->{
            try{mVacationDAO.Update(vacation);}
            catch (Exception ex) { Log.e("DB", "updateVacation failed", ex); }
        });
    }

    public void deleteVacation(Vacation vacation){
        databaseExecutor.execute(()->{
            try{mVacationDAO.Delete(vacation);}
            catch (Exception ex) { Log.e("DB", "deleteVacation failed", ex);}
        });
    }

    public int excursionCount(long vacationId){
        return mExcursionDAO.countByVacation(vacationId);
    }

    public int vacationCount(long vacationId){
        return mVacationDAO.countByVacation(vacationId);
    }

    public boolean tryDeleteVacation(long vacationId){
        return mVacationDAO.deleteIfNoExcursions(vacationId) > 0;
    }

    public int insertVacationReturnId(Vacation vacation){
        databaseExecutor.execute(()->{
            try{mVacationDAO.Insert(vacation);}
            catch (Exception ex) { Log.e("DB", "insertVacation failed", ex); }
        });
        return vacation.getVacationId();
    }

//Excursions
    public LiveData<List<Excursion>>getmAllExcursions(){
        return mAllExcursions=mExcursionDAO.getAllExcursions();
    }
    public LiveData<List<Excursion>>getAssociatedExcursions(int vacationId){
        return mAllExcursions=mExcursionDAO.getAssociatedExcursions(vacationId);
    }

    public LiveData<Excursion> getExcursion(int excursionId) {
        return mExcursionDAO.getExcursionById(excursionId);
    }

    public void insertExcursion(Excursion excursion) {
        databaseExecutor.execute(()->{
            try{mExcursionDAO.Insert(excursion);}
            catch (Exception ex) { Log.e("DB", "insertExcursion failed", ex); }
        });
    }

    public int insertExcursionReturnId(Excursion excursion){
        databaseExecutor.execute(()->{
            try{mExcursionDAO.Insert(excursion);}
            catch (Exception ex) { Log.e("DB", "insertExcursion failed", ex); }
        });
        return excursion.getExcursionId();
    }

    public void updateExcursion(Excursion excursion){
        databaseExecutor.execute(()->{
            try{mExcursionDAO.Update(excursion);}
            catch (Exception ex) { Log.e("DB", "updateExcursion failed", ex); }
        });
    }

    public void deleteExcursion(Excursion excursion){
        databaseExecutor.execute(()->{
            try{mExcursionDAO.Delete(excursion);}
            catch (Exception ex) { Log.e("DB", "deleteExcursion failed", ex); }
        });
    }

    public Vacation getVacationByIdSync(int id){
        return db.vacationDAO().getVacationNow(id);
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

}

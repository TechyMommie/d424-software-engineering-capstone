package com.example.stpgvacationplanner.database;
import android.app.Application;
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.example.stpgvacationplanner.dao.ExcursionDAO;
import com.example.stpgvacationplanner.dao.UserDAO;
import com.example.stpgvacationplanner.dao.UserProfileDAO;
import com.example.stpgvacationplanner.dao.VacationDAO;
import com.example.stpgvacationplanner.entities.Excursion;
import com.example.stpgvacationplanner.entities.User;
import com.example.stpgvacationplanner.entities.UserProfile;
import com.example.stpgvacationplanner.entities.Vacation;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Repository {

    private ExcursionDAO mExcursionDAO;
    private VacationDAO mVacationDAO;
    private UserDAO mUserDAO;
    private UserProfileDAO mUserProfileDAO;
    private LiveData<List<Excursion>> mAllExcursions;
    VacationDatabaseBuilder db;
    static final ExecutorService databaseExecutor= Executors.newSingleThreadExecutor();

    public Repository(Application application) {
        db = VacationDatabaseBuilder.getDatabase(application);
        mExcursionDAO = db.excursionDAO();
        mVacationDAO = db.vacationDAO();
        mUserDAO = db.userDAO();
        mUserProfileDAO = db.userProfileDAO();
    }

    ///****** Login ******
    public User login(String username, String password) {
        return mUserDAO.login(username, password);
    }

    /// ****** User Profile ******
    public UserProfile getProfileByUserId(int userId){
        return mUserProfileDAO.getProfileByUserId(userId);
    }

    public void saveUserProfile(UserProfile profile){
        databaseExecutor.execute(() -> {
            try {
                mUserProfileDAO.insertProfile(profile);
            } catch (Exception ex) {
                Log.e("DB", "saveUserProfile failed", ex);
            }
        });
    }

    public long insertUserReturnId(User user){
        return mUserDAO.Insert(user);
    }

    /// ****** Vacations ******
    public LiveData<Vacation>getVacation(int vacationId) {
        return mVacationDAO.getVacationById(vacationId);
    }

    public void updateVacation(Vacation vacation){
        databaseExecutor.execute(()->{
            try{mVacationDAO.Update(vacation);}
            catch (Exception ex) { Log.e("DB", "updateVacation failed", ex); }
        });
    }

    public boolean tryDeleteVacation(long vacationId){
        return mVacationDAO.deleteIfNoExcursions(vacationId) > 0;
    }

    public long insertVacationReturnId(Vacation vacation) {
        try {
            return mVacationDAO.Insert(vacation);
        } catch (Exception ex) {
            Log.e("DB", "insertVacation failed", ex);
            return -1;
        }
    }

    /// ****** Excursions ******
    public LiveData<List<Excursion>>getAssociatedExcursions(int vacationId){
        return mAllExcursions=mExcursionDAO.getAssociatedExcursions(vacationId);
    }

    public LiveData<Excursion> getExcursion(int excursionId) {
        return mExcursionDAO.getExcursionById(excursionId);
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

    public LiveData<Vacation> getClosestUpcomingVacationByUserId(int userId, String today) {
        return mVacationDAO.getClosestUpcomingVacationByUserId(userId, today);
    }

    /// ****** Vacation Search ******
    public LiveData<List<Vacation>> getVacationsByUserId(int userId) {
        return mVacationDAO.getVacationsByUserId(userId);
    }
}

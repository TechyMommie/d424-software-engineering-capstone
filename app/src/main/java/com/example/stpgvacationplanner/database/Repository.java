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
    private LiveData<List<Vacation>> mAllVacations;
    VacationDatabaseBuilder db;
    private static int NUMBER_OF_THREADS=4;
    static final ExecutorService databaseExecutor= Executors.newSingleThreadExecutor();

    public Repository(Application application) {
        db = VacationDatabaseBuilder.getDatabase(application);
        mExcursionDAO = db.excursionDAO();
        mVacationDAO = db.vacationDAO();
        mUserDAO = db.userDAO();
        mUserProfileDAO = db.userProfileDAO();
    }

    /// ***** User ******
    public LiveData<List<User>> getmAllUsers(){ return mUserDAO.getAllUsers();}

    public User getUserByUsername(String username){
        return mUserDAO.getUserByUsername(username);
    }


    public boolean login(String username, String password) {
        User user = mUserDAO.login(username, password);
        return user != null;
    }

    public void insertUser(User user){
        databaseExecutor.execute(()->{
            try{mUserDAO.Insert(user);}
            catch (Exception ex) { Log.e("DB", "insertUser failed", ex); }
        });
    }

    public void updateUser(User user){
        databaseExecutor.execute(()->{
            try{mUserDAO.Update(user);}
            catch (Exception ex) { Log.e("DB", "updateUser failed", ex); }
        });
    }

    public void deleteUser(User user){
        databaseExecutor.execute(()->{
            try{mUserDAO.Delete(user);}
            catch (Exception ex) { Log.e("DB", "deleteUser failed", ex);}
        });
    }

    /// ****** User Profile ******
    public UserProfile getProfileByUserId(int userId){
        return mUserProfileDAO.getProfileByUserId(userId);
    }

    public void saveUserProfile(UserProfile profile){
        mUserProfileDAO.insertProfile(profile);
    }
    /// ****** Vacations ******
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

    /// ****** Excursions ******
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

    public LiveData<Vacation> getClosestUpcomingVacation(String today) {
        return db.vacationDAO().getClosestUpcomingVacation(today);
    }

}

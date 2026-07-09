package com.example.ftecmobile.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.example.ftecmobile.database.Dao.ConviteDao;
import com.example.ftecmobile.database.Dao.FeedbackDao;
import com.example.ftecmobile.database.Dao.JogadorDao;
import com.example.ftecmobile.database.Dao.ParticipacaoDao;
import com.example.ftecmobile.database.Dao.PartidaDao;
import com.example.ftecmobile.database.Dao.ProprietarioDao;
import com.example.ftecmobile.database.Dao.QuadraDao;
import com.example.ftecmobile.database.Dao.UsuarioDao;
import com.example.ftecmobile.database.Entity.ConviteEntity;
import com.example.ftecmobile.database.Entity.FeedbackEntity;
import com.example.ftecmobile.database.Entity.JogadorEntity;
import com.example.ftecmobile.database.Entity.ParticipacaoEntity;
import com.example.ftecmobile.database.Entity.PartidaEntity;
import com.example.ftecmobile.database.Entity.PropriedadeEntity;
import com.example.ftecmobile.database.Entity.ProprietarioEntity;
import com.example.ftecmobile.database.Entity.QuadraEntity;
import com.example.ftecmobile.database.Dao.PropriedadeDao;
import com.example.ftecmobile.database.Entity.UsuarioEntity;

@Database(
        entities = {
                UsuarioEntity.class, JogadorEntity.class, ProprietarioEntity.class
                , PartidaEntity.class, ConviteEntity.class, PropriedadeEntity.class, QuadraEntity.class
                , ParticipacaoEntity.class, FeedbackEntity.class
        },
        version = 8,
        exportSchema = false
)
@TypeConverters(Converters.class)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instancia;

    public abstract UsuarioDao usuarioDao();

    public abstract JogadorDao jogadorDao();

    public abstract ProprietarioDao proprietarioDao();

    public abstract PartidaDao partidaDao();

    public abstract ConviteDao conviteDao();

    public abstract PropriedadeDao propriedadeDao();

    public abstract QuadraDao quadraDao();

    public abstract ParticipacaoDao participacaoDao();

    public abstract FeedbackDao feedbackDao();

    public static AppDatabase getInstance(Context context) {
        if (instancia == null) {
            synchronized (AppDatabase.class) {
                if (instancia == null) {
                    instancia = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "app-db").fallbackToDestructiveMigration().build();
                }
            }
        }
        return instancia;
    }
}
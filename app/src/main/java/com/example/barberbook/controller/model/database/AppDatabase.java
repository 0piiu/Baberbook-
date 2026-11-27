package com.example.barberbook.controller.model.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.example.barberbook.controller.model.entity.Agendamento;

@Database(entities = {Agendamento.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase INSTANCIA;

    public abstract AgendamentoDao agendamentoDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (INSTANCIA == null) {
            INSTANCIA = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AppDatabase.class,
                    "barberbook_db"
            ).build();
        }
        return INSTANCIA;
    }
}
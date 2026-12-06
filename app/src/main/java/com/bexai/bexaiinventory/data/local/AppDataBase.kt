package com.bexai.bexaiinventory.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.bexai.bexaiinventory.data.local.dao.AlertaDao
import com.bexai.bexaiinventory.data.local.dao.ConteoFisicoDao
import com.bexai.bexaiinventory.data.local.dao.JornadaDao
import com.bexai.bexaiinventory.data.local.dao.MetricasJornadaDao
import com.bexai.bexaiinventory.data.local.dao.OperadorDao
import com.bexai.bexaiinventory.data.local.dao.ProductoDao
import com.bexai.bexaiinventory.data.local.dao.SolicitudRecuperacionDao
import com.bexai.bexaiinventory.data.local.dao.SolicitudReposicionDao
import com.bexai.bexaiinventory.data.local.dao.SucursalDao
import com.bexai.bexaiinventory.data.local.dao.TareaDao
import com.bexai.bexaiinventory.data.local.entity.AlertaEntity
import com.bexai.bexaiinventory.data.local.entity.ConteoFisicoEntity
import com.bexai.bexaiinventory.data.local.entity.Jornada
import com.bexai.bexaiinventory.data.local.entity.MetricasJornadaEntity
import com.bexai.bexaiinventory.data.local.entity.Operador
import com.bexai.bexaiinventory.data.local.entity.ProductoEntity
import com.bexai.bexaiinventory.data.local.entity.SolicitudRecuperacionEntity
import com.bexai.bexaiinventory.data.local.entity.SolicitudReposicionEntity
import com.bexai.bexaiinventory.data.local.entity.Sucursal
import com.bexai.bexaiinventory.data.local.entity.TareaEntity

@Database(
    entities = [
        Operador::class,
        Sucursal::class,
        Jornada::class,
        ProductoEntity::class,
        AlertaEntity::class,
        TareaEntity::class,
        MetricasJornadaEntity::class,
        ConteoFisicoEntity::class,
        SolicitudReposicionEntity::class,
        SolicitudRecuperacionEntity::class
    ],
    version = 16, exportSchema = false
)
abstract class AppDataBase : RoomDatabase() {
    abstract fun operadorDao(): OperadorDao
    abstract fun sucursalDao(): SucursalDao
    abstract fun jornadaDao(): JornadaDao
    abstract fun productoDao(): ProductoDao
    abstract fun alertaDao(): AlertaDao
    abstract fun tareaDao(): TareaDao
    abstract fun metricasJornadaDao(): MetricasJornadaDao
    abstract fun conteoFisicoDao(): ConteoFisicoDao
    abstract fun solicitudReposicionDao(): SolicitudReposicionDao
    abstract fun solicitudRecuperacionDao(): SolicitudRecuperacionDao


    companion object {
        @Volatile
        private var INSTANCIA: AppDataBase? = null

        fun getDatabase(context: Context): AppDataBase {
            return INSTANCIA ?: synchronized(this) {
                INSTANCIA ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDataBase::class.java,
                    "bexai_v2.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
//                    .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
                    .build().also { INSTANCIA = it }
            }
        }
    }
}
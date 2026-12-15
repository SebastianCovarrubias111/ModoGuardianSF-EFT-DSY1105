package cl.duoc.modoguardian.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import cl.duoc.modoguardian.data.database.dao.ClienteDao
import cl.duoc.modoguardian.data.database.dao.IndicadorDao
import cl.duoc.modoguardian.data.database.dao.PedidoDao
import cl.duoc.modoguardian.data.database.dao.SesionDao
import cl.duoc.modoguardian.data.database.entity.ClienteEntity
import cl.duoc.modoguardian.data.database.entity.IndicadorEntity
import cl.duoc.modoguardian.data.database.entity.PedidoEntity
import cl.duoc.modoguardian.data.database.entity.SesionEntity

@Database(
    entities = [SesionEntity::class, ClienteEntity::class, PedidoEntity::class, IndicadorEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sesionDao(): SesionDao
    abstract fun clienteDao(): ClienteDao
    abstract fun pedidoDao(): PedidoDao
    abstract fun indicadorDao(): IndicadorDao

    companion object {
        fun crear(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "modo_guardian.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}

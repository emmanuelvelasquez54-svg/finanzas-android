package com.finanzas.personal

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.*
import kotlinx.coroutines.Dispatchers
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.finanzas.personal.domain.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@Dao
interface FinanzasDao {
    @Query("SELECT * FROM Cuenta ORDER BY nombre") fun cuentas(): Flow<List<Cuenta>>
    @Query("SELECT * FROM Movimiento ORDER BY fecha DESC, id DESC") fun movimientos(): Flow<List<Movimiento>>
    @Upsert suspend fun guardar(c: Cuenta)
    @Upsert suspend fun guardar(m: Movimiento)
    @Delete suspend fun borrar(m: Movimiento)
    @Query("SELECT * FROM Presupuesto ORDER BY categoria") fun presupuestos(): Flow<List<Presupuesto>>
    @Query("SELECT * FROM Meta ORDER BY nombre") fun metas(): Flow<List<Meta>>
    @Upsert suspend fun guardar(p: Presupuesto)
    @Upsert suspend fun guardar(m: Meta)
    @Delete suspend fun borrar(p: Presupuesto)
    @Query("DELETE FROM Cuenta") suspend fun vaciarCuentas()
    @Query("DELETE FROM Movimiento") suspend fun vaciarMovimientos()
    @Query("DELETE FROM Presupuesto") suspend fun vaciarPresupuestos()
    @Query("DELETE FROM Meta") suspend fun vaciarMetas()
}

@Database(entities = [Cuenta::class, Movimiento::class, Presupuesto::class, Meta::class], version = 2, exportSchema = false)
abstract class Base : RoomDatabase() { abstract fun dao(): FinanzasDao }

private val migracion = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `Presupuesto` (`categoria` TEXT NOT NULL, `limite` INTEGER NOT NULL, PRIMARY KEY(`categoria`))")
        db.execSQL("CREATE TABLE IF NOT EXISTS `Meta` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nombre` TEXT NOT NULL, `objetivo` INTEGER NOT NULL, `ahorrado` INTEGER NOT NULL)")
    }
}

class FinanzasViewModel(app: Application) : AndroidViewModel(app) {
    private val db = Room.databaseBuilder(app, Base::class.java, "finanzas.db").addMigrations(migracion).build()
    private val dao = db.dao()
    var aviso by mutableStateOf("")
        private set

    fun exportar(uri: Uri) = viewModelScope.launch(Dispatchers.IO) {
        aviso = runCatching {
            val texto = crearRespaldo(dao)
            getApplication<Application>().contentResolver.openOutputStream(uri, "wt")!!.use { it.write(texto.toByteArray()) }
        }.fold({ "Copia guardada." }, { "No se pudo guardar la copia." })
    }

    fun importar(uri: Uri) = viewModelScope.launch(Dispatchers.IO) {
        aviso = runCatching {
            val texto = getApplication<Application>().contentResolver.openInputStream(uri)!!.use { it.readBytes().decodeToString() }
            restaurarRespaldo(db, texto)
        }.fold({ "Datos restaurados." }, { "Archivo no válido; no se cambió nada." })
    }
    val cuentas = dao.cuentas().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val movimientos = dao.movimientos().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val presupuestos = dao.presupuestos().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val metas = dao.metas().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    fun guardar(p: Presupuesto) = viewModelScope.launch { dao.guardar(p) }
    fun guardar(m: Meta) = viewModelScope.launch { dao.guardar(m) }
    fun borrar(p: Presupuesto) = viewModelScope.launch { dao.borrar(p) }
    fun guardar(c: Cuenta) = viewModelScope.launch { dao.guardar(c) }
    fun guardar(m: Movimiento) = viewModelScope.launch { dao.guardar(m) }
    fun borrar(m: Movimiento) = viewModelScope.launch { dao.borrar(m) }
}

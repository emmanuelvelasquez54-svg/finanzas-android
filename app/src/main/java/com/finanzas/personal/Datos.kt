package com.finanzas.personal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.*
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
}

@Database(entities = [Cuenta::class, Movimiento::class], version = 1, exportSchema = false)
abstract class Base : RoomDatabase() { abstract fun dao(): FinanzasDao }

class FinanzasViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = Room.databaseBuilder(app, Base::class.java, "finanzas.db").build().dao()
    val cuentas = dao.cuentas().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val movimientos = dao.movimientos().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    fun guardar(c: Cuenta) = viewModelScope.launch { dao.guardar(c) }
    fun guardar(m: Movimiento) = viewModelScope.launch { dao.guardar(m) }
    fun borrar(m: Movimiento) = viewModelScope.launch { dao.borrar(m) }
}

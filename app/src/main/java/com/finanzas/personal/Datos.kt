package com.finanzas.personal

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.*
import kotlinx.coroutines.Dispatchers
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.*
import androidx.room.withTransaction
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.finanzas.personal.domain.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
    @Query("SELECT * FROM Categoria ORDER BY nombre") fun categorias(): Flow<List<Categoria>>
    @Upsert suspend fun guardar(c: Categoria)
    @Delete suspend fun borrar(c: Categoria)
    @Query("DELETE FROM Categoria") suspend fun vaciarCategorias()
    @Query("SELECT * FROM Deuda ORDER BY acreedor") fun deudas(): Flow<List<Deuda>>
    @Query("SELECT * FROM Pago ORDER BY fecha") fun pagos(): Flow<List<Pago>>
    @Upsert suspend fun guardar(d: Deuda)
    @Upsert suspend fun guardar(p: Pago)
    @Delete suspend fun borrar(p: Pago)
    @Query("DELETE FROM Deuda") suspend fun vaciarDeudas()
    @Query("DELETE FROM Pago") suspend fun vaciarPagos()
    @Query("DELETE FROM Cuenta") suspend fun vaciarCuentas()
    @Query("DELETE FROM Movimiento") suspend fun vaciarMovimientos()
    @Query("DELETE FROM Presupuesto") suspend fun vaciarPresupuestos()
    @Query("DELETE FROM Meta") suspend fun vaciarMetas()
}

@Database(entities = [Cuenta::class, Movimiento::class, Presupuesto::class, Meta::class, Deuda::class, Pago::class, Categoria::class], version = 5, exportSchema = false)
abstract class Base : RoomDatabase() { abstract fun dao(): FinanzasDao }

private val migracion = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `Presupuesto` (`categoria` TEXT NOT NULL, `limite` INTEGER NOT NULL, PRIMARY KEY(`categoria`))")
        db.execSQL("CREATE TABLE IF NOT EXISTS `Meta` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nombre` TEXT NOT NULL, `objetivo` INTEGER NOT NULL, `ahorrado` INTEGER NOT NULL)")
    }
}

private val migracion3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `Deuda` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `acreedor` TEXT NOT NULL, `monto` INTEGER NOT NULL, `pendiente` INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE IF NOT EXISTS `Pago` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nombre` TEXT NOT NULL, `valor` INTEGER NOT NULL, `fecha` TEXT NOT NULL, `mensual` INTEGER NOT NULL)")
    }
}

private val migracion4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        listOf("cupo", "corte", "pago").forEach {
            db.execSQL("ALTER TABLE `Cuenta` ADD COLUMN `$it` INTEGER NOT NULL DEFAULT 0")
        }
    }
}

private val migracion5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `Movimiento` ADD COLUMN `cuotas` INTEGER NOT NULL DEFAULT 1")
        db.execSQL("CREATE TABLE IF NOT EXISTS `Categoria` (`nombre` TEXT NOT NULL, PRIMARY KEY(`nombre`))")
    }
}

@Volatile private var base: Base? = null
fun abrirBase(c: android.content.Context): Base = base ?: synchronized(Base::class) {
    base ?: Room.databaseBuilder(c.applicationContext, Base::class.java, "finanzas.db")
        .addMigrations(migracion, migracion3, migracion4, migracion5).build().also { base = it }
}

class FinanzasViewModel(app: Application) : AndroidViewModel(app) {
    private val db = abrirBase(app)
    private val dao = db.dao()
    var aviso by mutableStateOf("")
        private set

    fun exportarCsv(uri: Uri) = viewModelScope.launch(Dispatchers.IO) {
        val ok = runCatching {
            getApplication<Application>().contentResolver.openOutputStream(uri, "wt")!!.use {
                it.write(csv(dao.movimientos().first(), dao.cuentas().first()).toByteArray())
            }
        }.isSuccess
        withContext(Dispatchers.Main) {
            android.widget.Toast.makeText(getApplication(), if (ok) "CSV guardado" else "No se pudo exportar", 1).show()
        }
    }

    fun exportarPdf(uri: Uri, mes: String) = viewModelScope.launch(Dispatchers.IO) {
        val ok = runCatching {
            getApplication<Application>().contentResolver.openOutputStream(uri, "wt")!!.use {
                informePdf(it, mes, dao.movimientos().first())
            }
        }.isSuccess
        withContext(Dispatchers.Main) {
            android.widget.Toast.makeText(getApplication(), if (ok) "PDF guardado" else "No se pudo crear el PDF", 1).show()
        }
    }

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
    val deudas = dao.deudas().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val pagos = dao.pagos().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    fun guardar(d: Deuda) = viewModelScope.launch { dao.guardar(d) }
    fun guardar(p: Pago) = viewModelScope.launch { dao.guardar(p) }
    fun borrar(p: Pago) = viewModelScope.launch { dao.borrar(p) }

    private fun gasto(valor: Long, cuenta: Long, categoria: String, nota: String) =
        Movimiento(0, "Gasto", valor, cuenta, null, categoria, nota, java.time.LocalDate.now(java.time.ZoneId.of("America/Bogota")).toString())

    fun abonar(d: Deuda, valor: Long, cuenta: Long) = viewModelScope.launch {
        db.withTransaction {
            dao.guardar(d.copy(pendiente = d.pendiente - valor))
            dao.guardar(gasto(valor, cuenta, "Otros", "Abono a " + d.acreedor))
        }
    }

    fun pagar(p: Pago, cuenta: Long) = viewModelScope.launch {
        db.withTransaction {
            dao.guardar(gasto(p.valor, cuenta, "Servicios", p.nombre))
            if (p.mensual) dao.guardar(p.copy(fecha = java.time.LocalDate.parse(p.fecha).plusMonths(1).toString()))
            else dao.borrar(p)
        }
    }
    val categoriasPropias = dao.categorias().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    fun guardar(c: Categoria) = viewModelScope.launch { dao.guardar(c) }
    fun borrar(c: Categoria) = viewModelScope.launch { dao.borrar(c) }
    fun guardar(c: Cuenta) = viewModelScope.launch { dao.guardar(c) }
    fun guardar(m: Movimiento) = viewModelScope.launch { dao.guardar(m) }
    fun borrar(m: Movimiento) = viewModelScope.launch { dao.borrar(m) }
}

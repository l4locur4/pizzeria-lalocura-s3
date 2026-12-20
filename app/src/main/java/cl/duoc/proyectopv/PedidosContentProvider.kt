package cl.duoc.proyectopv

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri

class PedidosContentProvider : ContentProvider() {

    companion object {
        const val AUTHORITY = "cl.duoc.proyectopv.provider"
        const val PATH_PEDIDOS = "pedidos"
        val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/$PATH_PEDIDOS")

        private const val PEDIDOS = 100
        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, PATH_PEDIDOS, PEDIDOS)
        }
    }

    // Lista base de ejemplo; puedes enlazarla a tu fuente de datos o repositorio
    private val pedidosDemo = mutableListOf(
        Triple(1, "Pizza Napolitana Familiar", "En preparación"),
        Triple(2, "Pizza Pepperoni Mediana", "En camino")
    )

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        if (uriMatcher.match(uri) != PEDIDOS) {
            throw IllegalArgumentException("URI no soportada: $uri")
        }

        val columnas = projection ?: arrayOf("id", "detalle", "estado")
        val cursor = MatrixCursor(columnas)

        pedidosDemo.forEach { (id, detalle, estado) ->
            val fila = columnas.map { col ->
                when (col) {
                    "id" -> id
                    "detalle" -> detalle
                    "estado" -> estado
                    else -> null
                }
            }.toTypedArray()
            cursor.addRow(fila)
        }

        cursor.setNotificationUri(context?.contentResolver, uri)
        return cursor
    }

    override fun getType(uri: Uri): String? = when (uriMatcher.match(uri)) {
        PEDIDOS -> "vnd.android.cursor.dir/vnd.$AUTHORITY.$PATH_PEDIDOS"
        else -> throw IllegalArgumentException("URI no soportada: $uri")
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        if (uriMatcher.match(uri) != PEDIDOS || values == null) return null
        val nuevoId = (pedidosDemo.maxOfOrNull { it.first } ?: 0) + 1
        val detalle = values.getAsString("detalle") ?: "Pedido sin detalle"
        val estado = values.getAsString("estado") ?: "Recibido"
        pedidosDemo.add(Triple(nuevoId, detalle, estado))
        context?.contentResolver?.notifyChange(uri, null)
        return Uri.withAppendedPath(CONTENT_URI, nuevoId.toString())
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int {
        if (uriMatcher.match(uri) != PEDIDOS) return 0
        val eliminados = pedidosDemo.size
        pedidosDemo.clear()
        context?.contentResolver?.notifyChange(uri, null)
        return eliminados
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        if (uriMatcher.match(uri) != PEDIDOS || values == null) return 0
        val nuevoEstado = values.getAsString("estado") ?: return 0
        for (i in pedidosDemo.indices) {
            val actual = pedidosDemo[i]
            pedidosDemo[i] = actual.copy(third = nuevoEstado)
        }
        context?.contentResolver?.notifyChange(uri, null)
        return pedidosDemo.size
    }
}
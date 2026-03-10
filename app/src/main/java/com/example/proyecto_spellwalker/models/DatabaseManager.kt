package com.example.proyecto_spellwalker.models

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

object DatabaseManager {
    private const val TURSO_URL = "https://spellwalker-joseju-dr.aws-eu-west-1.turso.io/v2/pipeline"
    private const val TOKEN = "eyJhbGciOiJFZERTQSIsInR5cCI6IkpXVCJ9.eyJhIjoicm8iLCJpYXQiOjE3Njk1MTczNjAsImlkIjoiMmM1MzMyNDctMjFhMy00MGVjLTk5ODAtNjMxMzgxNzg0ZTUzIiwicmlkIjoiZjNlMDNjNDktMDVjOC00OGQ3LWFkMTItZTEwNTc5MGI3NDlmIn0.3GqzxoEvCQ2rkltGa1m4CCNLCsAM2pQuIkwAGkFA8S66laAftY_qV4P801oYjWBNEo4NMTccd7JkyKK-NncOBQ"

    var loggedInUser: String? = null

    private suspend fun executeRestQuery(sqlString: String): JSONArray? = withContext(Dispatchers.IO) {
        var resultadoJson: JSONArray? = null
        try {
            val con = URL(TURSO_URL).openConnection() as HttpURLConnection
            con.requestMethod = "POST"
            con.setRequestProperty("Authorization", "Bearer $TOKEN")
            con.setRequestProperty("Content-Type", "application/json")
            con.doOutput = true

            val jStmt = JSONObject()
            jStmt.put("sql", sqlString)

            val jExec = JSONObject()
            jExec.put("type", "execute")
            jExec.put("stmt", jStmt)

            val jClose = JSONObject()
            jClose.put("type", "close")

            val jRequests = JSONArray()
            jRequests.put(jExec)
            jRequests.put(jClose)

            val jBody = JSONObject()
            jBody.put("requests", jRequests)

            con.outputStream.write(jBody.toString().toByteArray())
            con.outputStream.close()

            if (con.responseCode == 200) {
                val textoRespuesta = con.inputStream.bufferedReader().readText()
                val jsonCompleto = JSONObject(textoRespuesta)
                val listaResultados = jsonCompleto.getJSONArray("results")

                if (listaResultados.length() > 0) {
                    val primerRes = listaResultados.getJSONObject(0)
                    if (primerRes.getString("type") == "ok") {
                        val resFinal = primerRes.getJSONObject("response").getJSONObject("result")
                        if (resFinal.has("rows")) {
                            resultadoJson = resFinal.getJSONArray("rows")
                        }
                    }
                }
            }
        } catch (e: Exception) { }
        return@withContext resultadoJson
    }

    private fun leerPersonaje(fila: JSONArray): Character {
        val id = fila.getJSONObject(0).optInt("value", 0)
        val nombre = fila.getJSONObject(1).optString("value", "Unknown")
        val campania = fila.getJSONObject(2).optString("value", "Unknown")
        val escuela = fila.getJSONObject(3).optString("value", "Sin Escuela")
        return Character(id, nombre, campania, escuela)
    }

    private fun leerHechizo(fila: JSONArray): Spell {
        val id = fila.getJSONObject(0).optInt("value", 0)
        val nombre = fila.getJSONObject(1).optString("value", "")
        val costeAP = fila.getJSONObject(2).optInt("value", 0)
        val costeMana = fila.getJSONObject(3).optInt("value", 0)
        val tipo = fila.getJSONObject(4).optString("value", "")
        val velocidad = fila.getJSONObject(5).optString("value", "")
        var legendario = false
        if (fila.getJSONObject(6).optInt("value", 0) == 1) {
            legendario = true
        }
        val escuela = fila.getJSONObject(7).optString("value", "Unknown")
        return Spell(id, nombre, costeAP, costeMana, tipo, velocidad, legendario, escuela)
    }

    private fun leerCampana(fila: JSONArray): Campaign {
        val id = fila.getJSONObject(0).optInt("value", 0)
        val nombre = fila.getJSONObject(1).optString("value", "Unknown")
        val descripcion = fila.getJSONObject(2).optString("value", "")
        return Campaign(id, nombre, descripcion)
    }

    private const val SQL_PERSONAJES = "SELECT P.PERSONAJE_ID, P.NOMBRE_PERSONAJE, C.NOMBRE, E.NOMBRE FROM PERSONAJE " +
            "P JOIN CAMPANA C ON P.ID_CAMPANA = C.ID_CAMPANA LEFT JOIN PERSONAJE_ESCUELAS PE ON " +
            "P.PERSONAJE_ID = PE.ID_PERSONAJE LEFT JOIN ESCUELAS E ON PE.ID_ESCUELA = E.ID_ESCUELAS"

    private const val SQL_HECHIZOS = "SELECT S.ID_SPELL, S.NOMBRE, S.COSTE_AP, S.COSTE_MANA, S.TIPO, S.VELOCIDAD, " +
            "S.LEGENDARIO, E.NOMBRE FROM SPELLS S LEFT JOIN ESCUELAS E ON S.ESCUELA_ID = E.ID_ESCUELAS"

    suspend fun fetchCharacters(): List<Character> {
        val lista = mutableListOf<Character>()
        val filas = executeRestQuery(SQL_PERSONAJES) ?: return emptyList()
        try {
            for (i in 0 until filas.length()) {
                lista.add(leerPersonaje(filas.getJSONArray(i)))
            }
        } catch (e: Exception) { }
        return lista
    }

    suspend fun fetchCharacterById(idBuscado: Int): Character? {
        val filas = executeRestQuery(SQL_PERSONAJES + " WHERE P.PERSONAJE_ID = " + idBuscado) ?: return null
        try {
            if (filas.length() > 0) {
                return leerPersonaje(filas.getJSONArray(0))
            }
        } catch (e: Exception) { }
        return null
    }

    suspend fun fetchSpells(): List<Spell> {
        val lista = mutableListOf<Spell>()
        val filas = executeRestQuery(SQL_HECHIZOS + " ORDER BY S.ESCUELA_ID") ?: return emptyList()
        try {
            for (i in 0 until filas.length()) {
                lista.add(leerHechizo(filas.getJSONArray(i)))
            }
        } catch (e: Exception) { }
        return lista
    }

    suspend fun fetchSpellById(idBuscado: Int): Spell? {
        val filas = executeRestQuery(SQL_HECHIZOS + " WHERE S.ID_SPELL = " + idBuscado) ?: return null
        try {
            if (filas.length() > 0) {
                return leerHechizo(filas.getJSONArray(0))
            }
        } catch (e: Exception) { }
        return null
    }

    suspend fun fetchSpellsByCharacterId(idPersonaje: Int): List<Spell> {
        val sqlConJoin = "SELECT S.ID_SPELL, S.NOMBRE, S.COSTE_AP, S.COSTE_MANA, S.TIPO, S.VELOCIDAD, S.LEGENDARIO, " +
                "E.NOMBRE FROM SPELLS S JOIN PERSONAJE_SPELLS PS ON S.ID_SPELL = PS.ID_SPELL LEFT JOIN ESCUELAS E ON S.ESCUELA_ID = " +
                "E.ID_ESCUELAS WHERE PS.ID_PERS = " + idPersonaje
        val lista = mutableListOf<Spell>()
        val filas = executeRestQuery(sqlConJoin) ?: return emptyList()
        try {
            for (i in 0 until filas.length()) {
                lista.add(leerHechizo(filas.getJSONArray(i)))
            }
        } catch (e: Exception) { }
        return lista
    }

    suspend fun fetchUserCharactersBySpell(spellId: Int): List<Character> {
        val user = loggedInUser ?: return emptyList()
        val sql = SQL_PERSONAJES + " JOIN PERSONAJE_SPELLS PS ON P.PERSONAJE_ID = PS.ID_PERS " +
                "WHERE PS.ID_SPELL = $spellId AND P.PERSONAJE_PERFIL = '$user'"
        val lista = mutableListOf<Character>()
        val filas = executeRestQuery(sql) ?: return emptyList()
        try {
            for (i in 0 until filas.length()) {
                lista.add(leerPersonaje(filas.getJSONArray(i)))
            }
        } catch (e: Exception) { }
        return lista
    }

    suspend fun fetchUserCampaigns(): List<Campaign> {
        val user = loggedInUser ?: return emptyList()
        val sql = "SELECT C.ID_CAMPANA, C.NOMBRE, C.DESCRIPCION FROM CAMPANA C " +
                "JOIN PERFIL_CAMPANA PC ON C.ID_CAMPANA = PC.ID_CAMPANA " +
                "WHERE PC.NOMBRE_USUARIO = '$user'"
        val lista = mutableListOf<Campaign>()
        val filas = executeRestQuery(sql) ?: return emptyList()
        try {
            for (i in 0 until filas.length()) {
                lista.add(leerCampana(filas.getJSONArray(i)))
            }
        } catch (e: Exception) { }
        return lista
    }

    suspend fun fetchUserCharactersByCampaign(campaignId: Int): List<Character> {
        val user = loggedInUser ?: return emptyList()
        val sql = SQL_PERSONAJES + " WHERE P.ID_CAMPANA = $campaignId AND P.PERSONAJE_PERFIL = '$user'"
        val lista = mutableListOf<Character>()
        val filas = executeRestQuery(sql) ?: return emptyList()
        try {
            for (i in 0 until filas.length()) {
                lista.add(leerPersonaje(filas.getJSONArray(i)))
            }
        } catch (e: Exception) { }
        return lista
    }

    suspend fun fetchCampaignById(idBuscado: Int): Campaign? {
        val sql = "SELECT ID_CAMPANA, NOMBRE, DESCRIPCION FROM CAMPANA WHERE ID_CAMPANA = $idBuscado"
        val filas = executeRestQuery(sql) ?: return null
        try {
            if (filas.length() > 0) {
                return leerCampana(filas.getJSONArray(0))
            }
        } catch (e: Exception) { }
        return null
    }

    private fun generarHash(usuario: String, password: String): String {
        val md = MessageDigest.getInstance("SHA-1")
        val entrada = usuario + password
        val hashBytes = md.digest(entrada.toByteArray())
        return Base64.encodeToString(hashBytes, Base64.NO_WRAP)
    }

    suspend fun validateLogin(usuario: String, contrasenia: String): Boolean {
        val hash = generarHash(usuario, contrasenia)
        val consultaSql = "SELECT NOMBRE_USUARIO FROM PERFIL WHERE NOMBRE_USUARIO = '$usuario' AND CONTRASENYA = '$hash'"
        val filas = executeRestQuery(consultaSql)
        if (filas != null && filas.length() > 0) {
            loggedInUser = usuario
            return true
        }
        return false
    }
}

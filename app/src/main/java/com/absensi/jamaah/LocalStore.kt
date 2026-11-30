package com.absensi.jamaah

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Penyimpanan lokal sederhana berbasis file JSON di filesDir.
 * Dipakai sebagai cache data Firestore + antrean absensi yang belum tersinkron.
 */
class LocalStore(context: Context) {
    private val jamaahFile = File(context.filesDir, "jamaah_cache.json")
    private val absensiFile = File(context.filesDir, "absensi_cache.json")
    private val pendingFile = File(context.filesDir, "absensi_pending.json")

    fun loadJamaah(): List<Jamaah> = try {
        val arr = JSONArray(jamaahFile.readText())
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Jamaah(
                id = o.optString("id"),
                idSantri = o.optString("idSantri"),
                nama = o.optString("nama"),
                kelas = o.optString("kelas"),
                alamat = o.optString("alamat"),
                kategori = o.optString("kategori", "Putra"),
                nfcUid = o.optString("nfcUid")
            )
        }
    } catch (e: Exception) {
        emptyList()
    }

    fun saveJamaah(list: List<Jamaah>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().apply {
                put("id", it.id)
                put("idSantri", it.idSantri)
                put("nama", it.nama)
                put("kelas", it.kelas)
                put("alamat", it.alamat)
                put("kategori", it.kategori)
                put("nfcUid", it.nfcUid)
            })
        }
        jamaahFile.writeText(arr.toString())
    }

    fun loadAbsensi(): List<Absensi> = try {
        val arr = JSONArray(absensiFile.readText())
        (0 until arr.length()).map { i -> absensiDariJson(arr.getJSONObject(i)) }
    } catch (e: Exception) {
        emptyList()
    }

    fun saveAbsensi(list: List<Absensi>) {
        val arr = JSONArray()
        list.forEach { arr.put(absensiKeJson(it)) }
        absensiFile.writeText(arr.toString())
    }

    fun loadPending(): List<SyncOp> = try {
        val arr = JSONArray(pendingFile.readText())
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val records = o.getJSONArray("records")
            SyncOp(
                id = o.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                jenis = o.optString("jenis", "absensi"),
                records = (0 until records.length()).map { j -> absensiDariJson(records.getJSONObject(j)) }
            )
        }
    } catch (e: Exception) {
        emptyList()
    }

    fun savePending(list: List<SyncOp>) {
        val arr = JSONArray()
        list.forEach { op ->
            val records = JSONArray()
            op.records.forEach { records.put(absensiKeJson(it)) }
            arr.put(JSONObject().apply {
                put("id", op.id)
                put("jenis", op.jenis)
                put("records", records)
            })
        }
        pendingFile.writeText(arr.toString())
    }

    private fun absensiKeJson(a: Absensi) = JSONObject().apply {
        put("id", a.id)
        put("jamaahId", a.jamaahId)
        put("tanggal", a.tanggal)
        put("waktuShalat", a.waktuShalat)
        put("status", a.status)
        put("timestamp", a.timestamp)
    }

    private fun absensiDariJson(o: JSONObject) = Absensi(
        id = o.optString("id"),
        jamaahId = o.optString("jamaahId"),
        tanggal = o.optString("tanggal"),
        waktuShalat = o.optString("waktuShalat"),
        status = o.optString("status"),
        timestamp = o.optLong("timestamp")
    )
}

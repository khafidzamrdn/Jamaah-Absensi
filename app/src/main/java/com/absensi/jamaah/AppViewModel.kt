package com.absensi.jamaah

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

// ===== MODEL DATA =====
data class Jamaah(
    val id: String = "",
    val idSantri: String = "",
    val nama: String = "",
    val kelas: String = "",
    val alamat: String = "",
    val kategori: String = "Putra", // <-- FIELD BARU PEMISAH KATEGORI
    val nfcUid: String = "" // UID kartu RFID 13,56 MHz yang terdaftar
)

data class Absensi(
    val id: String = "",
    val jamaahId: String = "",
    val tanggal: String = "",
    val waktuShalat: String = "",
    val status: String = "",
    val timestamp: Long = 0L
)

/** Satu batch perubahan absensi yang menunggu dikirim ke Firestore. */
data class SyncOp(
    val id: String = UUID.randomUUID().toString(),
    val jenis: String = "absensi",
    val records: List<Absensi> = emptyList()
)

// ===== VIEW MODEL =====
class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val db = FirebaseFirestore.getInstance()
    private val local = LocalStore(application.applicationContext)
    private val connectivity = application.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var sinkronBerjalan = false

    private val _jamaahList = MutableStateFlow<List<Jamaah>>(emptyList())
    val jamaahList: StateFlow<List<Jamaah>> = _jamaahList

    private val _absensiList = MutableStateFlow<List<Absensi>>(emptyList())
    val absensiList: StateFlow<List<Absensi>> = _absensiList

    private val _pendingOps = MutableStateFlow<List<SyncOp>>(local.loadPending())
    val pendingOps: StateFlow<List<SyncOp>> = _pendingOps

    init {
        // Tampilkan data lokal dulu supaya aplikasi tetap pakai saat offline.
        _jamaahList.value = local.loadJamaah()
        _absensiList.value = local.loadAbsensi()
        muatDataRealtime()
        daftarkanJaringan()
        sinkronkanIfNeeded()
    }

    private fun isOnline(): Boolean = try {
        connectivity.activeNetwork != null
    } catch (e: Exception) {
        false
    }

    private fun daftarkanJaringan() {
        try {
            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    sinkronkanIfNeeded()
                }
            }
            connectivity.registerDefaultNetworkCallback(callback)
            networkCallback = callback
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onCleared() {
        try {
            networkCallback?.let { connectivity.unregisterNetworkCallback(it) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        super.onCleared()
    }

    private fun kunciAbsen(a: Absensi) = Triple(a.jamaahId, a.tanggal, a.waktuShalat)

    private fun gabungkanDenganPending(remote: List<Absensi>): List<Absensi> {
        val hasil = remote.associateBy { kunciAbsen(it) }.toMutableMap()
        _pendingOps.value.flatMap { it.records }.forEach { hasil[kunciAbsen(it)] = it }
        return hasil.values.toList()
    }

    private fun simpanLokalAbsensi(list: List<Absensi>) {
        _absensiList.value = list
        try {
            local.saveAbsensi(list)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun antrikan(records: List<Absensi>) {
        if (records.isEmpty()) return
        _pendingOps.value = _pendingOps.value + SyncOp(records = records)
        try {
            local.savePending(_pendingOps.value)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun muatDataRealtime() {
        try {
            db.collection("jamaah").addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    _jamaahList.value = snapshot.documents.map { doc ->
                        Jamaah(
                            id = doc.id,
                            idSantri = doc.getString("idSantri") ?: "",
                            nama = doc.getString("nama") ?: "",
                            kelas = doc.getString("kelas") ?: "",
                            alamat = doc.getString("alamat") ?: "",
                            kategori = doc.getString("kategori") ?: "Putra",
                            nfcUid = doc.getString("nfcUid") ?: ""
                        )
                    }.sortedBy { it.nama }
                    try { local.saveJamaah(_jamaahList.value) } catch (e: Exception) { e.printStackTrace() }
                }
            }

            db.collection("absensi").addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val remote = snapshot.documents.map { doc ->
                        Absensi(
                            id = doc.id,
                            jamaahId = doc.getString("jamaahId") ?: "",
                            tanggal = doc.getString("tanggal") ?: "",
                            waktuShalat = doc.getString("waktuShalat") ?: "",
                            status = doc.getString("status") ?: "",
                            timestamp = doc.getLong("timestamp") ?: 0L
                        )
                    }
                    simpanLokalAbsensi(gabungkanDenganPending(remote))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /** Kirim semua antrean ke Firestore saat koneksi tersedia. */
    fun sinkronkanIfNeeded() {
        viewModelScope.launch {
            if (sinkronBerjalan || !isOnline()) return@launch
            val antrean = _pendingOps.value
            if (antrean.isEmpty()) return@launch
            sinkronBerjalan = true
            var terkirim = 0
            try {
                for (op in antrean) {
                    val first = op.records.firstOrNull() ?: break
                    val sukses = try {
                        val existing = db.collection("absensi")
                            .whereEqualTo("tanggal", first.tanggal)
                            .whereEqualTo("waktuShalat", first.waktuShalat)
                            .get()
                            .await()
                        val byJamaah = existing.documents.associateBy { it.getString("jamaahId") ?: "" }
                        val batch = db.batch()
                        op.records.forEach { absen ->
                            val data = mapOf(
                                "jamaahId" to absen.jamaahId,
                                "tanggal" to absen.tanggal,
                                "waktuShalat" to absen.waktuShalat,
                                "status" to absen.status,
                                "timestamp" to absen.timestamp
                            )
                            val doc = byJamaah[absen.jamaahId]
                            if (doc == null) batch.set(db.collection("absensi").document(), data)
                            else batch.update(doc.reference, mapOf("status" to absen.status, "timestamp" to absen.timestamp))
                        }
                        batch.commit().await()
                        true
                    } catch (e: Exception) {
                        e.printStackTrace()
                        false
                    }
                    if (!sukses) break
                    terkirim++
                }
                if (terkirim > 0) {
                    _pendingOps.value = _pendingOps.value.drop(terkirim)
                    try { local.savePending(_pendingOps.value) } catch (e: Exception) { e.printStackTrace() }
                }
            } finally {
                sinkronBerjalan = false
            }
        }
    }

    fun tambahJamaah(idSantri: String, nama: String, kelas: String, alamat: String, kategori: String) {
        viewModelScope.launch {
            try {
                val data = mapOf("idSantri" to idSantri, "nama" to nama, "kelas" to kelas, "alamat" to alamat, "kategori" to kategori, "nfcUid" to "")
                db.collection("jamaah").add(data).await()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun perbaruiJamaah(jamaah: Jamaah) {
        viewModelScope.launch {
            try {
                val data = mapOf("idSantri" to jamaah.idSantri, "nama" to jamaah.nama, "kelas" to jamaah.kelas, "alamat" to jamaah.alamat, "kategori" to jamaah.kategori, "nfcUid" to jamaah.nfcUid)
                db.collection("jamaah").document(jamaah.id).set(data).await()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun hapusJamaah(jamaah: Jamaah) {
        viewModelScope.launch {
            try {
                db.collection("jamaah").document(jamaah.id).delete().await()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /** Mendaftarkan UID kartu NFC ke jamaah tertentu. UID yang sudah dipakai jamaah lain ditolak. */
    suspend fun daftarkanNfc(jamaah: Jamaah, uid: String): String {
        return try {
            val cleanup = db.collection("jamaah").whereEqualTo("nfcUid", uid).get().await()
            cleanup.documents.forEach {
                if (it.id != jamaah.id) it.reference.update("nfcUid", "")
            }
            db.collection("jamaah").document(jamaah.id).update("nfcUid", uid).await()
            "✅ Kartu NFC berhasil didaftarkan untuk ${jamaah.nama}."
        } catch (e: Exception) {
            "❌ Gagal mendaftarkan kartu: ${e.message}"
        }
    }

    suspend fun hapusNfc(jamaah: Jamaah): String {
        return try {
            db.collection("jamaah").document(jamaah.id).update("nfcUid", "").await()
            "Kartu NFC ${jamaah.nama} dihapus."
        } catch (e: Exception) {
            "❌ Gagal menghapus kartu: ${e.message}"
        }
    }

    suspend fun ambilAbsensiSesi(tanggal: String, waktu: String): Map<String, String> {
        return _absensiList.value
            .filter { it.tanggal == tanggal && it.waktuShalat == waktu }
            .associate { it.jamaahId to it.status }
    }

    /** Simpan absensi manual: ditulis ke lokal dulu, lalu mengantre sinkron ke Firestore. */
    fun simpanAbsensi(absensiListInput: List<Absensi>) {
        if (absensiListInput.isEmpty()) return
        val sekarang = System.currentTimeMillis()
        val existing = _absensiList.value.associateBy { kunciAbsen(it) }.toMutableMap()
        val records = absensiListInput.map { absen ->
            val lama = existing[kunciAbsen(absen)]
            val hasil = lama?.copy(
                status = absen.status,
                timestamp = if (absen.timestamp == 0L) sekarang else absen.timestamp
            ) ?: absen.copy(
                id = absen.id.ifBlank { UUID.randomUUID().toString() },
                timestamp = if (absen.timestamp == 0L) sekarang else absen.timestamp
            )
            existing[kunciAbsen(hasil)] = hasil
            hasil
        }
        simpanLokalAbsensi(existing.values.toList())
        antrikan(records)
        sinkronkanIfNeeded()
    }

    fun perbaruiAbsensi(absensi: Absensi) {
        simpanAbsensi(listOf(absensi))
    }

    /** Siapkan sesi: buat record "Tidak Mengikuti" untuk semua jamaah bila belum ada. */
    suspend fun siapkanAbsensiScan(tanggal: String, waktu: String) {
        val sudahAda = _absensiList.value.any { it.tanggal == tanggal && it.waktuShalat == waktu }
        if (sudahAda) return
        val sekarang = System.currentTimeMillis()
        val records = jamaahList.value.map { jamaah ->
            Absensi(
                id = UUID.randomUUID().toString(),
                jamaahId = jamaah.id,
                tanggal = tanggal,
                waktuShalat = waktu,
                status = "Tidak Mengikuti",
                timestamp = sekarang
            )
        }
        if (records.isEmpty()) return
        val gabung = _absensiList.value.associateBy { kunciAbsen(it) }.toMutableMap()
        records.forEach { gabung[kunciAbsen(it)] = it }
        simpanLokalAbsensi(gabung.values.toList())
        antrikan(records)
        sinkronkanIfNeeded()
    }

    /** Tandai seorang jamaah hadir. Berjalan baik online maupun offline. */
    private fun tandaiHadir(jamaah: Jamaah, tanggal: String, waktu: String): String {
        val key = Triple(jamaah.id, tanggal, waktu)
        val lama = _absensiList.value.find { kunciAbsen(it) == key }
        if (lama?.status == "Mengikuti") {
            return "⚠️ ${jamaah.nama} SUDAH absen."
        }
        val update = (lama ?: Absensi(
            id = UUID.randomUUID().toString(),
            jamaahId = jamaah.id,
            tanggal = tanggal,
            waktuShalat = waktu,
            status = "Tidak Mengikuti"
        )).copy(status = "Mengikuti", timestamp = System.currentTimeMillis())

        val gabung = _absensiList.value.associateBy { kunciAbsen(it) }.toMutableMap()
        gabung[key] = update
        simpanLokalAbsensi(gabung.values.toList())
        antrikan(listOf(update))
        sinkronkanIfNeeded()
        return if (isOnline()) "✅ ${jamaah.nama} HADIR!"
        else "✅ ${jamaah.nama} HADIR! (offline)"
    }

    suspend fun prosesScanQr(idHasilScan: String, tanggal: String, waktu: String): String {
        val jamaah = jamaahList.value.find { it.idSantri == idHasilScan }
            ?: return "❌ QR '$idHasilScan' tidak terdaftar."
        return tandaiHadir(jamaah, tanggal, waktu)
    }

    suspend fun prosesTapNfc(uid: String, tanggal: String, waktu: String): String {
        val jamaah = jamaahList.value.find { it.nfcUid.equals(uid, ignoreCase = true) }
            ?: return "❌ Kartu '$uid' belum terdaftar. Daftarkan di menu Jamaah."
        return tandaiHadir(jamaah, tanggal, waktu)
    }

    fun resetData() {
        viewModelScope.launch {
            try {
                val jamaahDocs = db.collection("jamaah").get().await()
                for (doc in jamaahDocs) { doc.reference.delete().await() }

                val absensiDocs = db.collection("absensi").get().await()
                for (doc in absensiDocs) { doc.reference.delete().await() }

                val dummies = listOf(
                    Jamaah(idSantri = "QR001", nama = "Ahmad", kelas = "A", alamat = "Pondok 1", kategori = "Putra"),
                    Jamaah(idSantri = "QR002", nama = "M. Rizky", kelas = "A", alamat = "Pondok 2", kategori = "Putra"),
                    Jamaah(idSantri = "QR003", nama = "Siti Aisyah", kelas = "B", alamat = "Pondok Putri", kategori = "Putri"),
                    Jamaah(idSantri = "QR004", nama = "Fatimah", kelas = "C", alamat = "Pondok Putri", kategori = "Putri")
                )
                dummies.forEach {
                    db.collection("jamaah").add(
                        mapOf("idSantri" to it.idSantri, "nama" to it.nama, "kelas" to it.kelas, "alamat" to it.alamat, "kategori" to it.kategori, "nfcUid" to "")
                    ).await()
                }

                simpanLokalAbsensi(emptyList())
                _pendingOps.value = emptyList()
                local.savePending(emptyList())
                local.saveJamaah(emptyList())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

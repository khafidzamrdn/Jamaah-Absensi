@file:OptIn(ExperimentalMaterial3Api::class)
package com.absensi.jamaah

import android.Manifest
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.komoui.components.AlertDialog
import com.komoui.components.AlertDialogAction
import com.komoui.components.AlertDialogCancel
import com.komoui.components.AlertDialogDescription
import com.komoui.components.AlertDialogTitle
import com.komoui.components.Avatar
import com.komoui.components.Badge
import com.komoui.components.BadgeVariant
import com.komoui.components.Dialog
import com.komoui.components.DialogDescription
import com.komoui.components.DialogTitle
import com.komoui.components.Empty
import com.komoui.components.EmptyDescription
import com.komoui.components.EmptyHeader
import com.komoui.components.EmptyTitle
import com.komoui.components.Input
import com.komoui.components.LayoutOrientation
import com.komoui.components.Progress
import com.komoui.components.RadioButtonWithLabel
import com.komoui.components.RadioGroup
import com.komoui.components.Select
import com.komoui.components.Switch
import com.komoui.components.TabsList
import com.komoui.components.charts.BarChart
import com.komoui.components.charts.BarPoint
import com.komoui.components.charts.BarSeries
import com.komoui.components.charts.ChartAxisOptions
import com.komoui.components.charts.LineChart
import com.komoui.components.charts.LinePoint
import com.komoui.components.charts.LineSeries
import com.komoui.themes.komoTypography
import com.komoui.themes.styles
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val screens = listOf("Dashboard", "Absensi", "Rekap", "Jamaah", "Pengaturan")

private fun inisial(nama: String): String =
    nama.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "?" }

private fun formatTanggalSingkat(tanggal: String): String =
    if (tanggal.length >= 10) tanggal.substring(5).replace("-", "/") else tanggal

@Composable
fun MainAppScreen(
    viewModel: AppViewModel,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    nfcUid: SharedFlow<String>,
    onNfcActiveChange: (Boolean) -> Unit,
    onBukaPengaturanNfc: () -> Unit,
    nfcTersedia: Boolean,
    nfcAktif: Boolean
) {
    var currentScreen by remember { mutableStateOf("Dashboard") }
    val icons = listOf(
        Icons.Filled.Home,
        Icons.Filled.Edit,
        Icons.Filled.DateRange,
        Icons.Filled.Person,
        Icons.Filled.Settings
    )

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Absensi Jamaah", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            painter = painterResource(id = if (isDarkMode) R.drawable.ic_sun else R.drawable.ic_moon),
                            contentDescription = if (isDarkMode) "Ubah ke mode terang" else "Ubah ke mode gelap",
                            tint = MaterialTheme.styles.foreground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.styles.card.copy(alpha = 0.72f),
                    titleContentColor = MaterialTheme.styles.foreground,
                    actionIconContentColor = MaterialTheme.styles.foreground
                )
            )
        },
        bottomBar = {
            FloatingGlassNavBar(
                screens = screens,
                icons = icons,
                currentScreen = currentScreen,
                onSelect = { currentScreen = it }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(Color.Transparent)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    val fromIndex = screens.indexOf(initialState)
                    val toIndex = screens.indexOf(targetState)
                    val forward = toIndex >= fromIndex
                    val slideSpec = tween<androidx.compose.ui.unit.IntOffset>(280, easing = FastOutSlowInEasing)
                    val fadeSpec = tween<Float>(220)
                    if (forward) {
                        (slideInHorizontally(slideSpec) { it } + fadeIn(fadeSpec))
                            .togetherWith(slideOutHorizontally(slideSpec) { -it } + fadeOut(fadeSpec))
                    } else {
                        (slideInHorizontally(slideSpec) { -it } + fadeIn(fadeSpec))
                            .togetherWith(slideOutHorizontally(slideSpec) { it } + fadeOut(fadeSpec))
                    }
                },
                label = "ScreenSlideTransition"
            ) { screen ->
                when (screen) {
                    "Dashboard" -> DashboardScreen(viewModel) { currentScreen = "Absensi" }
                    "Absensi" -> AbsensiScreen(
                        viewModel, nfcUid, onNfcActiveChange, onBukaPengaturanNfc, nfcTersedia, nfcAktif
                    )
                    "Rekap" -> RekapScreen(viewModel)
                    "Jamaah" -> JamaahScreen(
                        viewModel, nfcUid, onNfcActiveChange, onBukaPengaturanNfc, nfcTersedia, nfcAktif
                    )
                    "Pengaturan" -> PengaturanScreen(viewModel, isDarkMode, onToggleTheme)
                }
            }
        }
    }
}

@Composable
private fun FloatingGlassNavBar(
    screens: List<String>,
    icons: List<androidx.compose.ui.graphics.vector.ImageVector>,
    currentScreen: String,
    onSelect: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.styles.card.copy(alpha = 0.88f),
            shadowElevation = 10.dp,
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.styles.border.copy(alpha = 0.45f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                screens.forEachIndexed { index, title ->
                    val selected = currentScreen == title
                    val bgColor by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.styles.primary else Color.Transparent,
                        animationSpec = tween(250, easing = FastOutSlowInEasing),
                        label = "NavBg"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.styles.primaryForeground else MaterialTheme.styles.mutedForeground,
                        animationSpec = tween(250),
                        label = "NavContent"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.12f else 1f,
                        animationSpec = tween(200, easing = FastOutSlowInEasing),
                        label = "NavScale"
                    )
                    val labelAlpha by animateFloatAsState(
                        targetValue = if (selected) 1f else 0.7f,
                        animationSpec = tween(200),
                        label = "NavAlpha"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(bgColor)
                            .clickable { onSelect(title) }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = icons[index],
                            contentDescription = title,
                            tint = contentColor,
                            modifier = Modifier
                                .size(20.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                        Text(
                            text = title,
                            color = contentColor.copy(alpha = labelAlpha),
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardStat(title: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        CardContent(modifier = Modifier.padding(vertical = 16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(color))
                Column {
                    Text(
                        count.toString(),
                        style = MaterialTheme.komoTypography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        title,
                        style = MaterialTheme.komoTypography.label,
                        color = MaterialTheme.styles.mutedForeground
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardScreen(viewModel: AppViewModel, onMulaiAbsensi: () -> Unit) {
    val jamaah by viewModel.jamaahList.collectAsState()
    val absensi by viewModel.absensiList.collectAsState()
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }

    val todayAbsensi = remember(absensi, today) { absensi.filter { it.tanggal == today } }
    val mengikuti = todayAbsensi.count { it.status == "Mengikuti" }
    val ijin = todayAbsensi.count { it.status == "Ijin" }
    val tidakMengikuti = todayAbsensi.count { it.status == "Tidak Mengikuti" }
    val telat = todayAbsensi.count { it.status == "Telat" }
    val totalPutra = jamaah.count { it.kategori == "Putra" }
    val totalPutri = jamaah.count { it.kategori == "Putri" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Logo Aplikasi",
                    modifier = Modifier.size(65.dp).clip(RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        "Assalamualaikum,",
                        style = MaterialTheme.komoTypography.body,
                        color = MaterialTheme.styles.mutedForeground
                    )
                    Text(
                        "Ringkasan Hari Ini",
                        style = MaterialTheme.komoTypography.titleLarge,
                        color = MaterialTheme.styles.foreground
                    )
                }
            }
        }
        item {
            Badge(variant = BadgeVariant.Secondary) { Text(today) }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardStat("Hadir", mengikuti, MaterialTheme.styles.chart1, Modifier.weight(1f))
                DashboardStat("Ijin", ijin, MaterialTheme.styles.chart2, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardStat("Telat", telat, MaterialTheme.styles.chart3, Modifier.weight(1f))
                DashboardStat("Alpha", tidakMengikuti, MaterialTheme.styles.chart4, Modifier.weight(1f))
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                CardHeader {
                    CardTitle { Text("Total Jamaah Terdaftar") }
                    CardDescription { Text("Putra: $totalPutra  |  Putri: $totalPutri") }
                }
                CardContent {
                    Text(
                        "${jamaah.size} Orang",
                        style = MaterialTheme.komoTypography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.styles.primary
                    )
                }
                CardFooter {
                    Button(onClick = onMulaiAbsensi, fullWidth = true, size = ButtonSize.Lg) {
                        Text("Mulai Absensi Sekarang")
                    }
                }
            }
        }
        if (todayAbsensi.isNotEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    CardHeader {
                        CardTitle { Text("Status Hari Ini") }
                        CardDescription { Text("Rekap seluruh sesi absensi hari ini") }
                    }
                    CardContent {
                        BarChart(
                            series = listOf(
                                BarSeries(
                                    key = "hari-ini",
                                    label = "Jamaah",
                                    color = MaterialTheme.styles.primary,
                                    points = listOf(
                                        BarPoint("Hadir", mengikuti.toFloat()),
                                        BarPoint("Ijin", ijin.toFloat()),
                                        BarPoint("Telat", telat.toFloat()),
                                        BarPoint("Alpha", tidakMengikuti.toFloat())
                                    )
                                )
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            chartHeight = 180.dp,
                            showValueLabels = true,
                            axisOptions = ChartAxisOptions(
                                yTickCount = 3,
                                yLabelFormatter = { it.toInt().toString() }
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AbsensiScreen(
    viewModel: AppViewModel,
    nfcUid: SharedFlow<String>,
    onNfcActiveChange: (Boolean) -> Unit,
    onBukaPengaturanNfc: () -> Unit,
    nfcTersedia: Boolean,
    nfcAktif: Boolean
) {
    var modeAbsensi by remember { mutableStateOf(0) }
    Column(modifier = Modifier.fillMaxSize()) {
        TabsList(
            selectedTabIndex = modeAbsensi,
            onTabSelected = { modeAbsensi = it },
            tabs = listOf("Manual", "Scan Kamera", "Scan NFC"),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
        )
        when (modeAbsensi) {
            0 -> AbsensiManualView(viewModel, Modifier.weight(1f))
            1 -> AbsensiScanView(viewModel, Modifier.weight(1f))
            else -> AbsensiNfcView(
                viewModel = viewModel,
                nfcUidFlow = nfcUid,
                onNfcActiveChange = onNfcActiveChange,
                onBukaPengaturanNfc = onBukaPengaturanNfc,
                nfcTersedia = nfcTersedia,
                nfcAktif = nfcAktif,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun AbsensiManualView(viewModel: AppViewModel, modifier: Modifier = Modifier) {
    val jamaahList by viewModel.jamaahList.collectAsState()
    var tanggal by remember {
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
    }
    var waktu by remember { mutableStateOf("Subuh") }
    val waktuList = listOf("Subuh", "Dzuhur", "Ashar", "Maghrib", "Isya")
    var tabKategori by remember { mutableStateOf("Putra") }
    val absensiState = remember { mutableStateMapOf<String, String>() }
    var successMessage by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()
    val komposisiCentang by rememberLottieComposition(
        LottieCompositionSpec.Asset("lottie/check_pop.json")
    )

    LaunchedEffect(jamaahList, waktu, tanggal) {
        successMessage = ""
        val statusAda = viewModel.ambilAbsensiSesi(tanggal, waktu)
        jamaahList.forEach { absensiState[it.id] = statusAda[it.id] ?: "Mengikuti" }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                CardContent(modifier = Modifier.padding(vertical = 16.dp)) {
                    Input(
                        value = tanggal,
                        onValueChange = { tanggal = it },
                        placeholder = "Tanggal (yyyy-MM-dd)",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(12.dp))
                    Select(
                        options = waktuList,
                        selectedOption = waktu,
                        onOptionSelected = { waktu = it },
                        label = { it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = "Pilih waktu shalat"
                    )
                    Spacer(Modifier.height(12.dp))
                    TabsList(
                        selectedTabIndex = if (tabKategori == "Putra") 0 else 1,
                        onTabSelected = { tabKategori = if (it == 0) "Putra" else "Putri" },
                        tabs = listOf("Putra", "Putri"),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (successMessage.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LottieAnimation(
                                composition = komposisiCentang,
                                iterations = 1,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                successMessage,
                                color = MaterialTheme.styles.primary,
                                style = MaterialTheme.komoTypography.bodyMedium
                            )
                        }
                    }
                }
            }
        }

        val filtered = jamaahList.filter { it.kategori == tabKategori }
        if (filtered.isEmpty()) {
            item {
                Empty {
                    EmptyHeader {
                        EmptyTitle { Text("Belum ada jamaah") }
                        EmptyDescription { Text("Tambahkan data jamaah terlebih dahulu.") }
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { jamaah ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    CardContent(modifier = Modifier.padding(vertical = 16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Avatar(model = null, fallbackText = inisial(jamaah.nama), size = 40.dp)
                            Column {
                                Text(
                                    jamaah.nama,
                                    style = MaterialTheme.komoTypography.title,
                                    color = MaterialTheme.styles.foreground
                                )
                                Text(
                                    "${jamaah.kelas} • ${jamaah.alamat}",
                                    style = MaterialTheme.komoTypography.label,
                                    color = MaterialTheme.styles.mutedForeground
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(8.dp))
                        RadioGroup(
                            selectedValue = absensiState[jamaah.id] ?: "Mengikuti",
                            onValueChange = { absensiState[jamaah.id] = it },
                            orientation = LayoutOrientation.Vertical
                        ) {
                            listOf("Mengikuti", "Ijin", "Tidak Mengikuti", "Telat").forEach { status ->
                                RadioButtonWithLabel(value = status, label = status)
                            }
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    coroutineScope.launch {
                        val dataToSave = jamaahList.map {
                            Absensi(
                                jamaahId = it.id,
                                tanggal = tanggal,
                                waktuShalat = waktu,
                                status = absensiState[it.id] ?: "Mengikuti"
                            )
                        }
                        viewModel.simpanAbsensi(dataToSave)
                        successMessage = "Data absensi Putra & Putri berhasil disimpan."
                    }
                },
                fullWidth = true,
                size = ButtonSize.Lg
            ) {
                Text("Simpan Semua Absensi")
            }
        }
    }
}

@Composable
fun AbsensiScanView(viewModel: AppViewModel, modifier: Modifier = Modifier) {
    val coroutineScope = rememberCoroutineScope()
    var tanggal by remember {
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
    }
    var waktu by remember { mutableStateOf("Subuh") }
    val waktuList = listOf("Subuh", "Dzuhur", "Ashar", "Maghrib", "Isya")
    var isSessionReady by remember { mutableStateOf(false) }
    var scanResultMsg by remember { mutableStateOf("") }
    var showPopup by remember { mutableStateOf(false) }
    var lastScanTime by remember { mutableStateOf(0L) }

    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { hasCameraPermission = it }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    CardContent(modifier = Modifier.padding(vertical = 16.dp)) {
                        Input(
                            value = tanggal,
                            onValueChange = { tanggal = it },
                            placeholder = "Tanggal (yyyy-MM-dd)",
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(Modifier.height(12.dp))
                        Select(
                            options = waktuList,
                            selectedOption = waktu,
                            onOptionSelected = {
                                waktu = it
                                isSessionReady = false
                            },
                            label = { it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = "Pilih waktu shalat"
                        )
                    }
                }
            }

            if (!isSessionReady) {
                item {
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                viewModel.siapkanAbsensiScan(tanggal, waktu)
                                isSessionReady = true
                            }
                        },
                        fullWidth = true,
                        size = ButtonSize.Lg
                    ) {
                        Text("Siapkan Sesi Scan Kamera")
                    }
                }
            } else if (!hasCameraPermission) {
                item {
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        fullWidth = true
                    ) {
                        Text("Izinkan Akses Kamera")
                    }
                }
            } else {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.fillMaxWidth().height(380.dp)) {
                            AndroidView(
                                modifier = Modifier.fillMaxSize(),
                                factory = { ctx ->
                                    DecoratedBarcodeView(ctx).apply {
                                        setStatusText("")
                                        resume()
                                        decodeContinuous(object : BarcodeCallback {
                                            override fun barcodeResult(result: BarcodeResult?) {
                                                result?.text?.let { scannedId ->
                                                    val currentTime = System.currentTimeMillis()
                                                    if (currentTime - lastScanTime > 2500) {
                                                        lastScanTime = currentTime
                                                        coroutineScope.launch {
                                                            val pesan = viewModel.prosesScanQr(scannedId, tanggal, waktu)
                                                            scanResultMsg = pesan
                                                            showPopup = true
                                                            try {
                                                                val toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
                                                                if (pesan.contains("✅")) {
                                                                    toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 150)
                                                                } else if (pesan.contains("⚠️")) {
                                                                    toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 150)
                                                                } else {
                                                                    toneGen.startTone(ToneGenerator.TONE_CDMA_ABBR_ALERT, 200)
                                                                }
                                                            } catch (e: Exception) {
                                                                e.printStackTrace()
                                                            }
                                                            delay(2000)
                                                            showPopup = false
                                                        }
                                                    }
                                                }
                                            }

                                            override fun possibleResultPoints(
                                                resultPoints: MutableList<com.google.zxing.ResultPoint>?
                                            ) {
                                            }
                                        })
                                    }
                                },
                                onRelease = { view -> view.pause() }
                            )
                        }
                    }
                }
                item {
                    Button(
                        onClick = { isSessionReady = false },
                        fullWidth = true,
                        variant = ButtonVariant.Destructive
                    ) {
                        Text("Hentikan Kamera")
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showPopup,
            enter = fadeIn(animationSpec = tween(300)) +
                scaleIn(initialScale = 0.8f, animationSpec = tween(300)),
            exit = fadeOut(animationSpec = tween(300)) +
                scaleOut(targetScale = 0.8f, animationSpec = tween(300)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Card(modifier = Modifier.padding(32.dp).fillMaxWidth()) {
                CardContent(modifier = Modifier.padding(vertical = 24.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val sukses = scanResultMsg.contains("✅")
                        val peringatan = scanResultMsg.contains("⚠️")
                        val komposisiCentang by rememberLottieComposition(
                            LottieCompositionSpec.Asset("lottie/check_pop.json")
                        )
                        if (sukses) {
                            LottieAnimation(
                                composition = komposisiCentang,
                                iterations = LottieConstants.IterateForever,
                                modifier = Modifier.size(110.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (peringatan) MaterialTheme.styles.chart3
                                        else MaterialTheme.styles.destructive
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (peringatan) Icons.Filled.Warning else Icons.Filled.Close,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(
                            scanResultMsg,
                            style = MaterialTheme.komoTypography.titleLarge,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RekapScreen(viewModel: AppViewModel) {
    val absensi by viewModel.absensiList.collectAsState()
    val jamaah by viewModel.jamaahList.collectAsState()

    fun getWeek(dateStr: String): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = sdf.parse(dateStr) ?: return "Lainnya"
            val cal = Calendar.getInstance().apply { time = date }
            "Minggu ke-${cal.get(Calendar.WEEK_OF_YEAR)} (${cal.get(Calendar.YEAR)})"
        } catch (e: Exception) {
            "Lainnya"
        }
    }

    var tabKategori by remember { mutableStateOf("Putra") }
    var selectedWeek by remember { mutableStateOf<String?>(null) }
    var absensiToEdit by remember { mutableStateOf<Absensi?>(null) }

    absensiToEdit?.let { current ->
        var editStatus by remember(current.id) { mutableStateOf(current.status) }
        val jamaahName = jamaah.find { it.id == current.jamaahId }?.nama ?: "Jamaah"

        AlertDialog(
            open = true,
            onDismissRequest = { absensiToEdit = null },
            title = { AlertDialogTitle { Text("Edit Absensi") } },
            description = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Nama: $jamaahName", fontWeight = FontWeight.Bold)
                    Text(
                        "${current.tanggal} • ${current.waktuShalat}",
                        color = MaterialTheme.styles.mutedForeground
                    )
                    RadioGroup(
                        selectedValue = editStatus,
                        onValueChange = { editStatus = it },
                        orientation = LayoutOrientation.Vertical
                    ) {
                        listOf("Mengikuti", "Ijin", "Tidak Mengikuti", "Telat").forEach { status ->
                            RadioButtonWithLabel(value = status, label = status)
                        }
                    }
                }
            },
            actions = {
                AlertDialogCancel(onClick = { absensiToEdit = null }) { Text("Batal") }
                Spacer(Modifier.width(8.dp))
                AlertDialogAction(
                    onClick = {
                        viewModel.perbaruiAbsensi(current.copy(status = editStatus))
                        absensiToEdit = null
                    }
                ) { Text("Simpan") }
            }
        )
    }

    val jamaahKategori = jamaah.filter { it.kategori == tabKategori }
    val idsKategori = jamaahKategori.map { it.id }.toSet()
    val absensiKategori = absensi.filter { it.jamaahId in idsKategori }

    Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
        Text("Rekap & Peringkat", style = MaterialTheme.komoTypography.titleLarge)
        Text(
            "Pisahkan pengurus putra dan putri",
            style = MaterialTheme.komoTypography.body,
            color = MaterialTheme.styles.mutedForeground
        )
        Spacer(Modifier.height(12.dp))
        TabsList(
            selectedTabIndex = if (tabKategori == "Putra") 0 else 1,
            onTabSelected = {
                tabKategori = if (it == 0) "Putra" else "Putri"
                selectedWeek = null
            },
            tabs = listOf("Putra", "Putri"),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        if (selectedWeek == null) {
            val grouped = absensiKategori.groupBy { getWeek(it.tanggal) }
            if (grouped.isEmpty()) {
                Empty(modifier = Modifier.weight(1f)) {
                    EmptyHeader {
                        EmptyTitle { Text("Belum ada data absensi") }
                        EmptyDescription { Text("Data akan muncul setelah absensi disimpan.") }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(grouped.keys.toList().sorted().reversed()) { week ->
                        val jumlahAnak = jamaahKategori.count { j ->
                            absensiKategori.any { it.jamaahId == j.id && getWeek(it.tanggal) == week }
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { selectedWeek = week }
                        ) {
                            CardContent(modifier = Modifier.padding(vertical = 16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(week, style = MaterialTheme.komoTypography.title)
                                        Text(
                                            "$jumlahAnak jamaah",
                                            style = MaterialTheme.komoTypography.label,
                                            color = MaterialTheme.styles.mutedForeground
                                        )
                                    }
                                    Icon(
                                        Icons.Filled.DateRange,
                                        contentDescription = null,
                                        tint = MaterialTheme.styles.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val context = androidx.compose.ui.platform.LocalContext.current
            val weekData = absensiKategori.filter { getWeek(it.tanggal) == selectedWeek }
            val jamaahInWeek = jamaahKategori.filter { j -> weekData.any { it.jamaahId == j.id } }
            val ranked = jamaahInWeek.map { j ->
                val data = weekData.filter { it.jamaahId == j.id }
                val alpha = data.count { it.status == "Tidak Mengikuti" }
                Triple(j, data.sortedBy { it.tanggal }, alpha * 5)
            }.sortedBy { it.third }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { selectedWeek = null }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Kembali")
                }
                Text(
                    selectedWeek!!,
                    style = MaterialTheme.komoTypography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        exportWeeklyReportPdf(
                            context = context,
                            weekLabel = selectedWeek!!,
                            kategori = tabKategori,
                            ranked = ranked
                        )
                    },
                    enabled = ranked.isNotEmpty()
                ) {
                    Text("Ekspor PDF")
                }
            }
            Spacer(Modifier.height(8.dp))

            if (ranked.isEmpty()) {
                Empty(modifier = Modifier.weight(1f)) {
                    EmptyHeader {
                        EmptyTitle { Text("Belum ada jamaah") }
                        EmptyDescription { Text("Belum ada absensi pada minggu ini.") }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(ranked, key = { _, item -> item.first.id }) { index, item ->
                        val (j, dataJamaah, point) = item
                        RekapJamaahCard(
                            index = index,
                            jamaah = j,
                            dataJamaah = dataJamaah,
                            point = point,
                            onEdit = { absensiToEdit = it }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RekapJamaahCard(
    index: Int,
    jamaah: Jamaah,
    dataJamaah: List<Absensi>,
    point: Int,
    onEdit: (Absensi) -> Unit
) {
    var detailOpen by remember(jamaah.id) { mutableStateOf(false) }
    val statusCounts = listOf(
        "Mengikuti" to "Hadir",
        "Ijin" to "Ijin",
        "Telat" to "Telat",
        "Tidak Mengikuti" to "Alpha"
    ).map { (status, label) ->
        BarPoint(label, dataJamaah.count { it.status == status }.toFloat())
    }
    val daily = dataJamaah.groupBy { it.tanggal }.toSortedMap().map { (tanggal, list) ->
        LinePoint(formatTanggalSingkat(tanggal), list.count { it.status == "Mengikuti" }.toFloat())
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        CardContent(modifier = Modifier.padding(vertical = 16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            when (index) {
                                0 -> MaterialTheme.styles.chart3
                                1 -> MaterialTheme.styles.mutedForeground
                                2 -> MaterialTheme.styles.chart5
                                else -> MaterialTheme.styles.primary
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "#${index + 1}",
                        color = Color.White,
                        style = MaterialTheme.komoTypography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Avatar(model = null, fallbackText = inisial(jamaah.nama), size = 40.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(jamaah.nama, style = MaterialTheme.komoTypography.title)
                    Text(
                        "Poin pelanggaran: $point",
                        style = MaterialTheme.komoTypography.label,
                        color = if (point > 0) {
                            MaterialTheme.styles.destructive
                        } else {
                            MaterialTheme.styles.mutedForeground
                        }
                    )
                }
                Badge(
                    variant = if (point > 0) BadgeVariant.Destructive else BadgeVariant.Secondary
                ) {
                    Text("$point")
                }
            }
            Spacer(Modifier.height(8.dp))
            Progress(progress = point.coerceIn(0, 50) / 50f, height = 8.dp)
            Spacer(Modifier.height(12.dp))
            Text(
                "Status Mingguan",
                style = MaterialTheme.komoTypography.labelMedium,
                color = MaterialTheme.styles.mutedForeground
            )
            BarChart(
                series = listOf(
                    BarSeries(
                        key = "status-${jamaah.id}",
                        label = "Jumlah",
                        color = MaterialTheme.styles.primary,
                        points = statusCounts
                    )
                ),
                modifier = Modifier.fillMaxWidth(),
                chartHeight = 160.dp,
                showTooltip = false,
                showValueLabels = true,
                axisOptions = ChartAxisOptions(
                    yTickCount = 3,
                    yLabelFormatter = { it.toInt().toString() }
                )
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Tren Harian (Mengikuti)",
                style = MaterialTheme.komoTypography.labelMedium,
                color = MaterialTheme.styles.mutedForeground
            )
            LineChart(
                series = listOf(
                    LineSeries(
                        key = "harian-${jamaah.id}",
                        label = "Mengikuti",
                        color = MaterialTheme.styles.chart2,
                        points = daily
                    )
                ),
                modifier = Modifier.fillMaxWidth(),
                chartHeight = 160.dp,
                showTooltip = false,
                axisOptions = ChartAxisOptions(
                    yDomain = 0f..5f,
                    yTickCount = 3,
                    yLabelFormatter = { it.toInt().toString() }
                )
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { detailOpen = !detailOpen },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Sm
            ) {
                Text(if (detailOpen) "Sembunyikan Detail" else "Lihat Detail Absensi")
            }
            if (detailOpen) {
                Spacer(Modifier.height(8.dp))
                dataJamaah.forEach { ab ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "${ab.tanggal} • ${ab.waktuShalat}",
                                style = MaterialTheme.komoTypography.labelMedium
                            )
                            Text(
                                ab.status,
                                style = MaterialTheme.komoTypography.label,
                                color = MaterialTheme.styles.mutedForeground
                            )
                        }
                        Button(
                            onClick = { onEdit(ab) },
                            variant = ButtonVariant.Ghost,
                            size = ButtonSize.Sm
                        ) {
                            Text("Edit")
                        }
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
fun JamaahScreen(
    viewModel: AppViewModel,
    nfcUid: SharedFlow<String>,
    onNfcActiveChange: (Boolean) -> Unit,
    onBukaPengaturanNfc: () -> Unit,
    nfcTersedia: Boolean,
    nfcAktif: Boolean
) {
    val jamaahList by viewModel.jamaahList.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    var jamaahNfcTarget by remember { mutableStateOf<Jamaah?>(null) }
    var modeDaftarKartu by remember { mutableStateOf(false) }
    var infoKartu by remember { mutableStateOf("") }

    fun mulaiDaftarKartu(jamaah: Jamaah) {
        infoKartu = ""
        jamaahNfcTarget = jamaah
        modeDaftarKartu = true
    }

    DisposableEffect(modeDaftarKartu) {
        onNfcActiveChange(modeDaftarKartu)
        onDispose { onNfcActiveChange(false) }
    }

    LaunchedEffect(modeDaftarKartu) {
        if (!modeDaftarKartu) return@LaunchedEffect
        val target = jamaahNfcTarget ?: return@LaunchedEffect
        nfcUid.collect { uid ->
            infoKartu = viewModel.daftarkanNfc(target, uid)
            modeDaftarKartu = false
            jamaahNfcTarget = null
        }
    }
    var idSantri by remember { mutableStateOf("") }
    var nama by remember { mutableStateOf("") }
    var kelas by remember { mutableStateOf("") }
    var alamat by remember { mutableStateOf("") }
    var kategori by remember { mutableStateOf("Putra") }
    var tabKategori by remember { mutableStateOf("Putra") }
    var jamaahToEdit by remember { mutableStateOf<Jamaah?>(null) }

    jamaahToEdit?.let { current ->
        var editId by remember(current.id) { mutableStateOf(current.idSantri) }
        var editNama by remember(current.id) { mutableStateOf(current.nama) }
        var editKelas by remember(current.id) { mutableStateOf(current.kelas) }
        var editAlamat by remember(current.id) { mutableStateOf(current.alamat) }
        var editKategori by remember(current.id) { mutableStateOf(current.kategori) }
        val uidTersimpan = jamaahList.find { it.id == current.id }?.nfcUid ?: current.nfcUid

        Dialog(
            open = true,
            onDismissRequest = { jamaahToEdit = null },
            header = {
                DialogTitle { Text("Edit / Hapus Jamaah") }
                DialogDescription { Text("Perbarui data atau hapus jamaah ini.") }
            },
            body = {
                Input(
                    value = editId,
                    onValueChange = { editId = it },
                    placeholder = "ID QR",
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                Input(
                    value = editNama,
                    onValueChange = { editNama = it },
                    placeholder = "Nama",
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                Input(
                    value = editKelas,
                    onValueChange = { editKelas = it },
                    placeholder = "Kamar/Kelas",
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                Input(
                    value = editAlamat,
                    onValueChange = { editAlamat = it },
                    placeholder = "Asal",
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Kategori",
                    style = MaterialTheme.komoTypography.labelMedium,
                    color = MaterialTheme.styles.mutedForeground
                )
                RadioGroup(
                    selectedValue = editKategori,
                    onValueChange = { editKategori = it },
                    orientation = LayoutOrientation.Horizontal
                ) {
                    RadioButtonWithLabel(value = "Putra", label = "Putra")
                    RadioButtonWithLabel(value = "Putri", label = "Putri")
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "Kartu RFID (NFC 13,56 MHz)",
                    style = MaterialTheme.komoTypography.labelMedium,
                    color = MaterialTheme.styles.mutedForeground
                )
                Text(
                    if (uidTersimpan.isBlank()) "Belum ada kartu terdaftar."
                    else "UID terdaftar: $uidTersimpan",
                    style = MaterialTheme.komoTypography.body,
                    color = MaterialTheme.styles.foreground
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { mulaiDaftarKartu(current) },
                    enabled = nfcTersedia && nfcAktif && !modeDaftarKartu,
                    loading = modeDaftarKartu && jamaahNfcTarget?.id == current.id,
                    fullWidth = true
                ) {
                    Text(
                        if (modeDaftarKartu && jamaahNfcTarget?.id == current.id)
                            "Tempelkan kartu sekarang..."
                        else "Daftarkan Kartu Baru"
                    )
                }
                if (!nfcTersedia) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Perangkat ini tidak mendukung NFC.",
                        style = MaterialTheme.komoTypography.label,
                        color = MaterialTheme.styles.destructive
                    )
                } else if (!nfcAktif) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "NFC masih mati. Aktifkan dulu agar kartu bisa dibaca.",
                        style = MaterialTheme.komoTypography.label,
                        color = MaterialTheme.styles.destructive
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = onBukaPengaturanNfc,
                        variant = ButtonVariant.Outline,
                        fullWidth = true
                    ) {
                        Text("Buka Pengaturan NFC")
                    }
                }
                if (uidTersimpan.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                infoKartu = viewModel.hapusNfc(current)
                            }
                        },
                        variant = ButtonVariant.Outline,
                        fullWidth = true
                    ) {
                        Text("Hapus Kartu")
                    }
                }
                if (infoKartu.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        infoKartu,
                        style = MaterialTheme.komoTypography.label,
                        color = if (infoKartu.startsWith("✅")) MaterialTheme.styles.primary
                        else MaterialTheme.styles.destructive
                    )
                }
            },
            footer = {
                Button(
                    onClick = {
                        viewModel.hapusJamaah(current)
                        jamaahToEdit = null
                    },
                    variant = ButtonVariant.Destructive
                ) {
                    Text("Hapus")
                }
                Spacer(Modifier.weight(1f))
                Button(onClick = { jamaahToEdit = null }, variant = ButtonVariant.Outline) {
                    Text("Batal")
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        viewModel.perbaruiJamaah(
                            current.copy(
                                idSantri = editId,
                                nama = editNama,
                                kelas = editKelas,
                                alamat = editAlamat,
                                kategori = editKategori,
                                nfcUid = uidTersimpan
                            )
                        )
                        jamaahToEdit = null
                    }
                ) {
                    Text("Simpan")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                CardHeader {
                    CardTitle { Text("Kelola Data Jamaah") }
                    CardDescription { Text("Daftarkan santri dan pisahkan berdasarkan kategori.") }
                }
                CardContent {
                    Input(
                        value = idSantri,
                        onValueChange = { idSantri = it },
                        placeholder = "ID QR (contoh: QR001)",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(8.dp))
                    Input(
                        value = nama,
                        onValueChange = { nama = it },
                        placeholder = "Nama lengkap",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Input(
                            value = kelas,
                            onValueChange = { kelas = it },
                            placeholder = "Kamar/Kelas",
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Input(
                            value = alamat,
                            onValueChange = { alamat = it },
                            placeholder = "Asal",
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Kategori",
                        style = MaterialTheme.komoTypography.labelMedium,
                        color = MaterialTheme.styles.mutedForeground
                    )
                    RadioGroup(
                        selectedValue = kategori,
                        onValueChange = { kategori = it },
                        orientation = LayoutOrientation.Horizontal
                    ) {
                        RadioButtonWithLabel(value = "Putra", label = "Putra")
                        RadioButtonWithLabel(value = "Putri", label = "Putri")
                    }
                }
                CardFooter {
                    Button(
                        onClick = {
                            if (nama.isNotBlank() && idSantri.isNotBlank()) {
                                viewModel.tambahJamaah(idSantri, nama, kelas, alamat, kategori)
                                idSantri = ""
                                nama = ""
                                kelas = ""
                                alamat = ""
                            }
                        },
                        fullWidth = true
                    ) {
                        Text("Tambahkan Jamaah Baru")
                    }
                }
            }
        }
        item {
            TabsList(
                selectedTabIndex = if (tabKategori == "Putra") 0 else 1,
                onTabSelected = { tabKategori = if (it == 0) "Putra" else "Putri" },
                tabs = listOf("Daftar Putra", "Daftar Putri"),
                modifier = Modifier.fillMaxWidth()
            )
        }

        val filtered = jamaahList.filter { it.kategori == tabKategori }
        if (filtered.isEmpty()) {
            item {
                Empty {
                    EmptyHeader {
                        EmptyTitle { Text("Belum ada jamaah") }
                        EmptyDescription { Text("Tambahkan data pada formulir di atas.") }
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { jamaah ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    CardContent(modifier = Modifier.padding(vertical = 16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Avatar(model = null, fallbackText = inisial(jamaah.nama), size = 40.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(jamaah.nama, style = MaterialTheme.komoTypography.title)
                                Text(
                                    "ID ${jamaah.idSantri} • ${jamaah.kelas}",
                                    style = MaterialTheme.komoTypography.label,
                                    color = MaterialTheme.styles.mutedForeground
                                )
                                if (jamaah.nfcUid.isNotBlank()) {
                                    Text(
                                        "NFC: ${jamaah.nfcUid}",
                                        style = MaterialTheme.komoTypography.label,
                                        color = MaterialTheme.styles.primary
                                    )
                                }
                            }
                            IconButton(onClick = { mulaiDaftarKartu(jamaah) }) {
                                Icon(
                                    Icons.Filled.CreditCard,
                                    contentDescription = "Pasang kartu NFC ${jamaah.nama}",
                                    tint = MaterialTheme.styles.primary
                                )
                            }
                            IconButton(onClick = { jamaahToEdit = jamaah }) {
                                Icon(
                                    Icons.Filled.Edit,
                                    contentDescription = "Edit ${jamaah.nama}",
                                    tint = MaterialTheme.styles.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (modeDaftarKartu) {
        jamaahNfcTarget?.let { target ->
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                Card(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                    CardContent(modifier = Modifier.padding(vertical = 24.dp)) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Filled.CreditCard,
                                contentDescription = null,
                                tint = MaterialTheme.styles.primary,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "Tempelkan kartu untuk ${target.nama}",
                                style = MaterialTheme.komoTypography.title,
                                color = MaterialTheme.styles.foreground,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Pastikan NFC aktif, lalu tempelkan kartu di belakang HP.",
                                style = MaterialTheme.komoTypography.body,
                                color = MaterialTheme.styles.mutedForeground,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(20.dp))
                            Button(
                                onClick = {
                                    modeDaftarKartu = false
                                    jamaahNfcTarget = null
                                },
                                variant = ButtonVariant.Outline,
                                fullWidth = true
                            ) {
                                Text("Batal")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PengaturanScreen(
    viewModel: AppViewModel,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    val pendingOps by viewModel.pendingOps.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                CardHeader {
                    CardTitle { Text("Informasi Aplikasi") }
                    CardDescription { Text("Absensi Jamaah • KomoUI") }
                }
                CardContent {
                    Text("Versi 4.1 (Absen Offline + NFC)", style = MaterialTheme.komoTypography.body)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Database: Cloud Firestore + cache lokal perangkat",
                        style = MaterialTheme.komoTypography.body,
                        color = MaterialTheme.styles.mutedForeground
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (pendingOps.isEmpty()) "Semua absensi sudah tersinkron."
                        else "${pendingOps.size} absensi menunggu sinkron otomatis.",
                        style = MaterialTheme.komoTypography.body,
                        color = if (pendingOps.isEmpty()) MaterialTheme.styles.primary
                        else MaterialTheme.styles.accentForeground
                    )
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                CardContent(modifier = Modifier.padding(vertical = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Mode Gelap", style = MaterialTheme.komoTypography.title)
                            Text(
                                "Ikuti preferensi tampilan aplikasi",
                                style = MaterialTheme.komoTypography.label,
                                color = MaterialTheme.styles.mutedForeground
                            )
                        }
                        Switch(checked = isDarkMode, onCheckedChange = { onToggleTheme() })
                    }
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                CardHeader {
                    CardTitle { Text("Sistem Database") }
                    CardDescription {
                        Text("Tindakan ini menghapus seluruh data dan mengisi data dummy.")
                    }
                }
                CardFooter {
                    Button(
                        onClick = { showDialog = true },
                        variant = ButtonVariant.Destructive,
                        fullWidth = true
                    ) {
                        Text("Reset & Masukkan Data Dummy Awal")
                    }
                }
            }
        }
    }

    AlertDialog(
        open = showDialog,
        onDismissRequest = { showDialog = false },
        title = { AlertDialogTitle { Text("Konfirmasi Reset") } },
        description = {
            AlertDialogDescription {
                Text("Yakin ingin mereset Cloud Database? Semua data saat ini akan terhapus diganti dengan data dummy awal.")
            }
        },
        actions = {
            AlertDialogCancel(onClick = { showDialog = false }) { Text("Batal") }
            Spacer(Modifier.width(8.dp))
            AlertDialogAction(
                onClick = {
                    viewModel.resetData()
                    showDialog = false
                }
            ) { Text("Ya, Reset") }
        }
    )
}

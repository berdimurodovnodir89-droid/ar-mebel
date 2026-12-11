// AR Mebel — IKEA Place'ga o'xshash AR ilova (ARCore + SceneView)
// Bajardi: Komilbekov Abdulloh
// Fan: Virtual va kengaytirilgan reallik (VR/AR), 1-amaliy topshiriq

package uz.komilbekov.armebel

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RotateLeft
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.ar.core.Anchor
import com.google.ar.core.Config
import com.google.ar.core.Frame
import com.google.ar.core.Plane
import com.google.ar.core.TrackingFailureReason
import com.google.ar.core.TrackingState
import dev.romainguy.kotlin.math.Quaternion
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.ar.arcore.createAnchorOrNull
import io.github.sceneview.ar.placementHit
import io.github.sceneview.capture.rememberSceneRecorder
import io.github.sceneview.math.Scale
import io.github.sceneview.node.ModelNode
import io.github.sceneview.node.Node
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelInstance
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberOnGestureListener
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

// ============================ RANGLAR ============================
private val Blue = Color(0xFF0058A3)
private val BlueDark = Color(0xFF003E73)
private val Yellow = Color(0xFFFFDA1A)
private val Ink = Color(0xFF111111)
private val Glass = Color(0xCC111418)
private val Light = Color(0xFFF5F5F2)

// ============================ KATALOG ============================
data class Furniture(
    val id: String,
    val name: String,
    val category: String,
    val size: String,
) {
    val model get() = "models/$id.glb"
    val thumb get() = "thumbs/$id.png"
}

val CATALOG = listOf(
    Furniture("sofa", "Divan", "Mehmonxona", "200 × 90 × 95 sm"),
    Furniture("armchair", "Kreslo", "Mehmonxona", "85 × 85 × 95 sm"),
    Furniture("coffeetable", "Jurnal stoli", "Mehmonxona", "⌀ 90 × 44 sm"),
    Furniture("tvstand", "TV tumba", "Mehmonxona", "160 × 40 × 53 sm"),
    Furniture("floorlamp", "Torsher", "Yoritish", "⌀ 44 × 170 sm"),
    Furniture("table", "Ovqat stoli", "Oshxona", "140 × 80 × 76 sm"),
    Furniture("chair", "Stul", "Oshxona", "46 × 46 × 95 sm"),
    Furniture("stool", "Bar stulchasi", "Oshxona", "⌀ 36 × 65 sm"),
    Furniture("bed", "Karavot", "Yotoqxona", "160 × 205 × 91 sm"),
    Furniture("wardrobe", "Shkaf", "Yotoqxona", "100 × 58 × 195 sm"),
    Furniture("bookshelf", "Kitob javoni", "Ish xonasi", "80 × 30 × 180 sm"),
    Furniture("plant", "Gul tuvagi", "Bezak", "⌀ 36 × 110 sm"),
)

/** Sahnaga joylashtirilgan obyekt. */
data class Placed(val key: Int, val anchor: Anchor, val item: Furniture)

// ============================ ACTIVITY ============================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Blue,
                    onPrimary = Color.White,
                    secondary = Yellow,
                    onSecondary = Ink,
                    surface = Color.White,
                ),
            ) {
                var screen by rememberSaveable { mutableStateOf("home") }
                when (screen) {
                    "home" -> HomeScreen(onStart = { screen = "ar" })
                    else -> {
                        BackHandler { screen = "home" }
                        ArScreen(onBack = { screen = "home" })
                    }
                }
            }
        }
    }
}

// ============================ YORDAMCHI ============================
@Composable
fun rememberAssetBitmap(path: String): ImageBitmap? {
    val context = LocalContext.current
    return remember(path) {
        runCatching {
            context.assets.open(path).use { BitmapFactory.decodeStream(it).asImageBitmap() }
        }.getOrNull()
    }
}

fun toast(context: Context, text: String) =
    Toast.makeText(context, text, Toast.LENGTH_SHORT).show()

/** Rasmni galereyaga (Pictures/AR Mebel) saqlaydi. */
fun saveToGallery(context: Context, bitmap: Bitmap): Uri? {
    val name = "AR_Mebel_" + SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date()) + ".jpg"
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, name)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/AR Mebel")
        }
        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: return null
        context.contentResolver.openOutputStream(uri)?.use {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it)
        }
        uri
    } else {
        val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "AR Mebel")
        dir.mkdirs()
        val file = File(dir, name)
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it) }
        Uri.fromFile(file)
    }
}

/** Y o'qi atrofida burish uchun kvaternion (gradusda). */
fun yawQuaternion(degrees: Float): Quaternion {
    val half = Math.toRadians(degrees.toDouble()).toFloat() / 2f
    return Quaternion(0f, sin(half), 0f, cos(half))
}

/** Tegilgan tugundan joylashtirilgan obyekt raqamini topadi. */
fun placedKeyOf(node: Node?): Int? {
    var n = node
    while (n != null) {
        val name = n.name
        if (name != null && name.startsWith("item_")) return name.removePrefix("item_").toIntOrNull()
        n = n.parent
    }
    return null
}

// ============================ BOSH EKRAN ============================
@Composable
fun HomeScreen(onStart: () -> Unit) {
    var showInfo by remember { mutableStateOf(false) }
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Blue, BlueDark)))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Yellow),
                    contentAlignment = Alignment.Center,
                ) { Text("AR", fontWeight = FontWeight.Black, color = Blue, fontSize = 18.sp) }
                Spacer(Modifier.width(12.dp))
                Text("AR Mebel", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { showInfo = true }) {
                    Icon(Icons.Filled.Info, contentDescription = "Ilova haqida", tint = Color.White)
                }
            }
            Spacer(Modifier.height(28.dp))
            Text(
                "Mebelni sotib olishdan oldin\nxonangizda sinab ko‘ring",
                color = Color.White, fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "Kamera orqali polni aniqlang, katalogdan mebel tanlang va uni haqiqiy o‘lchamda joylashtiring.",
                color = Color.White.copy(alpha = 0.85f), fontSize = 16.sp, lineHeight = 22.sp,
            )
            Spacer(Modifier.height(24.dp))

            // Katalogdan namuna
            Surface(shape = RoundedCornerShape(24.dp), color = Color.White.copy(alpha = 0.1f)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Katalog: ${CATALOG.size} ta 3D-model", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(12.dp))
                    CATALOG.chunked(4).take(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { f ->
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Light),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    rememberAssetBitmap(f.thumb)?.let {
                                        Image(it, f.name, Modifier.fillMaxSize().padding(6.dp))
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
            Spacer(Modifier.height(24.dp))

            // Qadamlar
            listOf(
                "1" to "Telefonni sekin aylantirib polni skanerlang",
                "2" to "Pastdagi katalogdan mebelni tanlang",
                "3" to "Polga teging — mebel o‘sha joyga qo‘yiladi",
                "4" to "Bir barmoq — surish, ikki barmoq — aylantirish va kattalashtirish",
                "5" to "Kamera tugmasi bilan natijani rasm qilib saqlang",
            ).forEach { (n, t) ->
                Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(28.dp).clip(CircleShape).background(Yellow),
                        contentAlignment = Alignment.Center,
                    ) { Text(n, color = Ink, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.width(12.dp))
                    Text(t, color = Color.White, fontSize = 15.sp)
                }
            }
            Spacer(Modifier.height(28.dp))
            Button(
                onClick = onStart,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Yellow, contentColor = Ink),
            ) {
                Icon(Icons.Filled.PhotoCamera, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text("AR kamerani ochish", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Bajardi: Komilbekov Abdulloh",
                color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
            )
        }
    }

    if (showInfo) {
        AlertDialog(
            onDismissRequest = { showInfo = false },
            confirmButton = { TextButton(onClick = { showInfo = false }) { Text("Yopish") } },
            title = { Text("AR Mebel haqida") },
            text = {
                Text(
                    "IKEA Place ilovasiga o‘xshash kengaytirilgan reallik (AR) ilovasi.\n\n" +
                        "Texnologiyalar: Kotlin, Jetpack Compose, Google ARCore, SceneView (Filament), glTF/GLB 3D-modellar.\n\n" +
                        "Fan: Virtual va kengaytirilgan reallik (VR/AR), 1-amaliy topshiriq.\n" +
                        "Bajardi: Komilbekov Abdulloh"
                )
            },
        )
    }
}

// ============================ AR EKRAN ============================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)
    val recorder = rememberSceneRecorder()

    val placed = remember { mutableStateListOf<Placed>() }
    val nodes = remember { mutableMapOf<Int, ModelNode>() }
    var nextKey by remember { mutableIntStateOf(1) }
    var chosen by remember { mutableStateOf(CATALOG.first()) }       // katalogda tanlangan model
    var selectedKey by remember { mutableStateOf<Int?>(null) }       // sahnada tanlangan obyekt
    val frameRef = remember { arrayOfNulls<Frame>(1) }
    var planeFound by remember { mutableStateOf(false) }
    var trackingMessage by remember { mutableStateOf<String?>(null) }
    var showCatalog by remember { mutableStateOf(false) }
    var flash by remember { mutableStateOf(false) }
    var lastPhoto by remember { mutableStateOf<Uri?>(null) }
    var confirmClear by remember { mutableStateOf(false) }

    val selected = placed.firstOrNull { it.key == selectedKey }

    fun place(anchor: Anchor) {
        val key = nextKey++
        placed += Placed(key, anchor, chosen)
        selectedKey = key
    }

    fun deleteSelected() {
        val p = selected ?: return
        placed.remove(p)
        nodes.remove(p.key)
        runCatching { p.anchor.detach() }
        selectedKey = null
    }

    fun clearAll() {
        placed.forEach { runCatching { it.anchor.detach() } }
        placed.clear()
        nodes.clear()
        selectedKey = null
    }

    fun rotateSelected(deg: Float) {
        val node = selectedKey?.let { nodes[it] } ?: return
        node.quaternion = yawQuaternion(deg) * node.quaternion
    }

    fun scaleSelected(factor: Float) {
        val node = selectedKey?.let { nodes[it] } ?: return
        val s = (node.scale.x * factor).coerceIn(0.3f, 3f)
        node.scale = Scale(s)
    }

    fun replaceSelected() {
        val p = selected ?: return
        val i = placed.indexOf(p)
        if (i >= 0) {
            nodes.remove(p.key)
            placed[i] = p.copy(item = chosen)
        }
    }

    fun takeScreenshot() {
        scope.launch {
            val bitmap = recorder.takePhoto()
            if (bitmap == null) {
                toast(context, "Rasm olinmadi, qayta urinib ko‘ring")
                return@launch
            }
            flash = true
            val uri = runCatching { saveToGallery(context, bitmap) }.getOrNull()
            if (uri != null) {
                lastPhoto = uri
                toast(context, "Rasm galereyaga saqlandi (Pictures/AR Mebel)")
            } else {
                toast(context, "Rasmni saqlab bo‘lmadi")
            }
            delay(180)
            flash = false
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        ARSceneView(
            modifier = Modifier.fillMaxSize(),
            engine = engine,
            modelLoader = modelLoader,
            planeFindingMode = Config.PlaneFindingMode.HORIZONTAL,
            planeRenderer = true,
            surfaceMirrorer = recorder.surfaceMirrorer,
            onSessionUpdated = { session, frame ->
                frameRef[0] = frame
                if (!planeFound) {
                    val found = session.getAllTrackables(Plane::class.java).any {
                        it.trackingState == TrackingState.TRACKING &&
                            it.type == Plane.Type.HORIZONTAL_UPWARD_FACING
                    }
                    if (found) planeFound = true
                }
            },
            onTrackingFailureChanged = { reason ->
                trackingMessage = when (reason) {
                    null, TrackingFailureReason.NONE -> null
                    TrackingFailureReason.INSUFFICIENT_LIGHT -> "Yorug‘lik yetarli emas — xonani yoriting"
                    TrackingFailureReason.EXCESSIVE_MOTION -> "Telefonni sekinroq harakatlantiring"
                    TrackingFailureReason.INSUFFICIENT_FEATURES -> "Sirtda naqsh kam — boshqa joyga qarating"
                    TrackingFailureReason.CAMERA_UNAVAILABLE -> "Kamera band"
                    else -> "Kuzatuv yo‘qoldi — telefonni sekin aylantiring"
                }
            },
            onGestureListener = rememberOnGestureListener(
                onSingleTapConfirmed = { e, node ->
                    val key = placedKeyOf(node)
                    if (key != null) {
                        selectedKey = key
                    } else {
                        val frame = frameRef[0]
                        val hit = frame?.let { placementHit(it, it.hitTest(e), false) }
                        val anchor = hit?.createAnchorOrNull()
                        if (anchor != null) {
                            place(anchor)
                        } else {
                            toast(context, "Avval polni skanerlang, keyin nuqtali sirtga teging")
                        }
                    }
                },
            ),
        ) {
            placed.forEach { p ->
                key(p.key, p.item.id) {
                    AnchorNode(anchor = p.anchor) {
                        rememberModelInstance(modelLoader, p.item.model)?.let { instance ->
                            ModelNode(
                                modelInstance = instance,
                                isEditable = true,
                                apply = {
                                    name = "item_${p.key}"
                                    isPositionEditable = true
                                    isRotationEditable = true
                                    isScaleEditable = true
                                    editableScaleRange = 0.3f..3f
                                    nodes[p.key] = this
                                },
                            )
                        }
                    }
                }
            }
        }

        // Rasm olinganda oq chaqnash
        val flashAlpha by animateFloatAsState(if (flash) 0.8f else 0f, tween(150), label = "flash")
        if (flashAlpha > 0f) Box(Modifier.fillMaxSize().alpha(flashAlpha).background(Color.White))

        // ---------- Yuqori panel ----------
        Column(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RoundButton(Icons.AutoMirrored.Filled.ArrowBack, "Orqaga", onBack)
                Spacer(Modifier.width(10.dp))
                Surface(shape = RoundedCornerShape(50), color = Glass) {
                    Text(
                        "AR Mebel · ${placed.size} ta obyekt",
                        color = Color.White, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    )
                }
                Spacer(Modifier.weight(1f))
                RoundButton(Icons.Filled.DeleteSweep, "Hammasini o‘chirish", {
                    if (placed.isNotEmpty()) confirmClear = true
                })
            }
            Spacer(Modifier.height(10.dp))
            val hint = trackingMessage ?: when {
                !planeFound -> "Telefonni sekin aylantirib, polni skanerlang"
                placed.isEmpty() -> "Polga teging — «${chosen.name}» joylashtiriladi"
                selected != null -> "Surish: 1 barmoq · Aylantirish/masshtab: 2 barmoq"
                else -> "Obyektni tanlash uchun unga teging"
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (trackingMessage != null) Color(0xE6B3261E) else Glass,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text(
                    hint, color = Color.White, fontSize = 14.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }

        // ---------- Pastki panel ----------
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 8.dp),
        ) {
            // Tanlangan obyektni boshqarish
            AnimatedVisibility(
                visible = selected != null,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
            ) {
                selected?.let { p ->
                    Surface(
                        shape = RoundedCornerShape(20.dp), color = Glass,
                        modifier = Modifier.padding(horizontal = 12.dp).fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(Light),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    rememberAssetBitmap(p.item.thumb)?.let {
                                        Image(it, null, Modifier.fillMaxSize().padding(3.dp))
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("Tanlangan: ${p.item.name}", color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(p.item.size, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                                }
                                IconButton(onClick = { selectedKey = null }) {
                                    Icon(Icons.Filled.Close, "Tanlovni bekor qilish", tint = Color.White)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                ToolButton(Icons.Filled.RotateLeft, "Chapga") { rotateSelected(15f) }
                                ToolButton(Icons.Filled.RotateRight, "O‘ngga") { rotateSelected(-15f) }
                                ToolButton(Icons.Filled.Remove, "Kichik") { scaleSelected(1f / 1.1f) }
                                ToolButton(Icons.Filled.Add, "Katta") { scaleSelected(1.1f) }
                                ToolButton(Icons.Filled.SwapHoriz, "Almashtir") { replaceSelected() }
                                ToolButton(Icons.Filled.Delete, "O‘chirish", Color(0xFFFF6B6B)) { deleteSelected() }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            // Katalog lentasi + tugmalar
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RoundButton(Icons.Filled.GridView, "Katalog", { showCatalog = true }, size = 52)
                Spacer(Modifier.weight(1f))
                // Rasmga olish tugmasi
                Box(
                    Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(5.dp, Yellow, CircleShape)
                        .clickable { takeScreenshot() },
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Filled.PhotoCamera, "Rasmga olish", tint = Ink, modifier = Modifier.size(30.dp)) }
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Light)
                        .clickable(enabled = lastPhoto != null) {
                            lastPhoto?.let { uri ->
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    type = "image/jpeg"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                runCatching {
                                    context.startActivity(Intent.createChooser(share, "Rasmni ulashish"))
                                }.onFailure { toast(context, "Ulashib bo‘lmadi") }
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    rememberAssetBitmap(chosen.thumb)?.let {
                        Image(it, "Tanlangan model", Modifier.fillMaxSize().padding(4.dp))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(CATALOG, key = { it.id }) { f ->
                    CatalogChip(f, f == chosen) { chosen = f }
                }
            }
        }

        if (showCatalog) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(onDismissRequest = { showCatalog = false }, sheetState = sheetState) {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    Text("3D-modellar katalogi", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("${CATALOG.size} ta model · haqiqiy o‘lchamda", color = Color.Gray, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp),
                    ) {
                        items(CATALOG, key = { it.id }) { f ->
                            CatalogCard(f, f == chosen) {
                                chosen = f
                                showCatalog = false
                                toast(context, "«${f.name}» tanlandi — polga teging")
                            }
                        }
                    }
                }
            }
        }

        if (confirmClear) {
            AlertDialog(
                onDismissRequest = { confirmClear = false },
                title = { Text("Hammasini o‘chirish") },
                text = { Text("Sahnadagi ${placed.size} ta obyekt o‘chirilsinmi?") },
                confirmButton = {
                    TextButton(onClick = { clearAll(); confirmClear = false }) { Text("O‘chirish") }
                },
                dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Bekor qilish") } },
            )
        }
    }

    LaunchedEffect(selectedKey) {
        if (selectedKey != null && placed.none { it.key == selectedKey }) selectedKey = null
    }
}

// ============================ KICHIK KOMPONENTLAR ============================
@Composable
fun RoundButton(icon: ImageVector, description: String, onClick: () -> Unit, size: Int = 44) {
    Box(
        Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Glass)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, description, tint = Color.White) }
}

@Composable
fun ToolButton(icon: ImageVector, label: String, tint: Color = Color.White, onClick: () -> Unit) {
    Column(
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, label, tint = tint, modifier = Modifier.size(26.dp))
        Text(label, color = tint, fontSize = 11.sp)
    }
}

@Composable
fun CatalogChip(f: Furniture, isChosen: Boolean, onClick: () -> Unit) {
    Column(
        Modifier
            .width(78.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isChosen) Yellow else Glass)
            .clickable(onClick = onClick)
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(62.dp).clip(RoundedCornerShape(12.dp)).background(Light),
            contentAlignment = Alignment.Center,
        ) {
            rememberAssetBitmap(f.thumb)?.let { Image(it, f.name, Modifier.fillMaxSize().padding(4.dp)) }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            f.name, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
            color = if (isChosen) Ink else Color.White, fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun CatalogCard(f: Furniture, isChosen: Boolean, onClick: () -> Unit) {
    Column(
        Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isChosen) Yellow.copy(alpha = 0.35f) else Light)
            .border(2.dp, if (isChosen) Yellow else Color.Transparent, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f), contentAlignment = Alignment.Center) {
            rememberAssetBitmap(f.thumb)?.let { Image(it, f.name, Modifier.fillMaxSize()) }
        }
        Text(f.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(f.category, color = Blue, fontSize = 11.sp)
        Text(f.size, color = Color.Gray, fontSize = 10.sp, maxLines = 1)
    }
}

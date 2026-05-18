package com.example.shilpakalaapp

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.*
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.shilpakalaapp.ui.theme.ShilpaKalaAppTheme
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {
    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (!isGranted) Toast.makeText(this, "Camera Permission Required", Toast.LENGTH_LONG).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
        setContent {
            ShilpaKalaAppTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "login") {
                    composable("login") { LoginScreen(navController) }
                    composable("home") { HomeScreen(navController) }
                    composable("profile") { ProfileScreen(navController) }
                    composable("camera") { CameraScreen(navController) }
                    composable("portfolio") { PortfolioScreen(navController) }
                    composable("editor/{filePath}", arguments = listOf(navArgument("filePath") { type = NavType.StringType })) { backStackEntry ->
                        val path = backStackEntry.arguments?.getString("filePath") ?: ""
                        EditorScreen(path, navController)
                    }
                }
            }
        }
    }
}

@Composable
fun LoginScreen(navController: androidx.navigation.NavController) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFFFFAF0)).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.Brush, null, modifier = Modifier.size(60.dp), tint = Color(0xFF5D4037))
        Text("Shilpa-Kala", style = MaterialTheme.typography.headlineLarge, color = Color(0xFF5D4037))
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = { if (username.isNotEmpty()) navController.navigate("home") { popUpTo("login") { inclusive = true } } }, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5D4037))) { Text("Login") }
    }
}

@Composable
fun HomeScreen(navController: androidx.navigation.NavController) {
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFFFFAF0)).padding(20.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Shilpa-Kala", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5D4037))
            IconButton(onClick = { navController.navigate("profile") }) { Icon(Icons.Default.AccountCircle, "Profile", modifier = Modifier.size(35.dp)) }
        }
        Spacer(modifier = Modifier.height(30.dp))
        HomeCard("Start Photography", Icons.Default.PhotoCamera, Color(0xFF8D6E63)) { navController.navigate("camera") }
        Spacer(modifier = Modifier.height(16.dp))
        HomeCard("Saved Pictures", Icons.Default.Collections, Color(0xFFD7CCC8)) { navController.navigate("portfolio") }
    }
}

@Composable
fun HomeCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().height(120.dp).clickable { onClick() }, colors = CardDefaults.cardColors(containerColor = color), shape = RoundedCornerShape(16.dp)) {
        Row(modifier = Modifier.fillMaxSize().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, modifier = Modifier.size(40.dp), tint = Color.White)
            Spacer(modifier = Modifier.width(20.dp))
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}

@Composable
fun ProfileScreen(navController: androidx.navigation.NavController) {
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFFFFAF0)).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = { navController.popBackStack() }, modifier = Modifier.align(Alignment.Start)) { Icon(Icons.Default.ArrowBack, "Back") }
        Box(modifier = Modifier.size(100.dp).clip(CircleShape).background(Color(0xFFD7CCC8)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Person, null, modifier = Modifier.size(60.dp)) }
        Spacer(modifier = Modifier.height(20.dp))
        Text("Artisan Creator", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(40.dp))
        Button(onClick = { navController.navigate("login") { popUpTo(0) } }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) { Text("Logout") }
    }
}

@Composable
fun CameraScreen(navController: androidx.navigation.NavController) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val previewView = remember { PreviewView(context) }
    val imageCapture = remember { ImageCapture.Builder().build() }
    val executor = remember { Executors.newSingleThreadExecutor() }
    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize()) { view ->
            cameraProviderFuture.addListener({
                val provider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(view.surfaceProvider) }
                try {
                    provider.unbindAll()
                    provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture)
                } catch (e: Exception) { e.printStackTrace() }
            }, ContextCompat.getMainExecutor(context))
        }
        Button(onClick = {
            val file = File(context.cacheDir, "temp.jpg")
            val options = ImageCapture.OutputFileOptions.Builder(file).build()
            imageCapture.takePicture(options, executor, object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    val encodedPath = URLEncoder.encode(file.absolutePath, StandardCharsets.UTF_8.toString())
                    ContextCompat.getMainExecutor(context).execute { navController.navigate("editor/$encodedPath") }
                }
                override fun onError(e: ImageCaptureException) {}
            })
        }, modifier = Modifier.align(Alignment.BottomCenter).padding(40.dp).size(70.dp), shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = Color.White)) {}
    }
}

@Composable
fun EditorScreen(filePath: String, navController: androidx.navigation.NavController) {
    val context = LocalContext.current
    val productBitmap = remember { BitmapFactory.decodeFile(filePath) }
    var selectedBackground by remember { mutableStateOf<Bitmap?>(null) }

    var productName by remember { mutableStateOf("") }
    var productType by remember { mutableStateOf("") }
    var productPrice by remember { mutableStateOf("") }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            val stream = context.contentResolver.openInputStream(it)
            selectedBackground = BitmapFactory.decodeStream(stream)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFFFFAF0)).padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("Branding & Backgrounds", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        productBitmap?.let {
            Image(bitmap = it.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Select Background Style", fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
            Button(onClick = { selectedBackground = null }, modifier = Modifier.padding(end = 8.dp)) { Text("Plain") }
            Button(onClick = { galleryLauncher.launch("image/*") }, modifier = Modifier.padding(end = 8.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)) {
                Icon(Icons.Default.AddPhotoAlternate, null)
                Text(" Gallery")
            }
            Button(onClick = { selectedBackground = BitmapFactory.decodeResource(context.resources, R.drawable.bg_oakwood) }, modifier = Modifier.padding(end = 8.dp)) { Text("Wood") }
            Button(onClick = { selectedBackground = BitmapFactory.decodeResource(context.resources, R.drawable.bg_marble) }, modifier = Modifier.padding(end = 8.dp)) { Text("Stone") }
            Button(onClick = { selectedBackground = BitmapFactory.decodeResource(context.resources, R.drawable.bg_linen) }, modifier = Modifier.padding(end = 8.dp)) { Text("Linen") }
            Button(onClick = { selectedBackground = BitmapFactory.decodeResource(context.resources, R.drawable.bg_blackslate) }, modifier = Modifier.padding(end = 8.dp)) { Text("Black") }
        }

        OutlinedTextField(value = productName, onValueChange = { productName = it }, label = { Text("Product Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = productType, onValueChange = { productType = it }, label = { Text("Material") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = productPrice, onValueChange = { productPrice = it }, label = { Text("Price (₹)") }, modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = {
            productBitmap?.let {
                val brandedImg = addFullBranding(it, selectedBackground, productName, productType, productPrice)
                saveToPortfolio(context, brandedImg, productName)
                navController.navigate("portfolio")
            }
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))) {
            Icon(Icons.Default.Save, null)
            Spacer(Modifier.width(8.dp))
            Text("Save to Portfolio")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = {
            productBitmap?.let {
                val brandedImg = addFullBranding(it, selectedBackground, productName, productType, productPrice)
                val tempFile = File(context.cacheDir, "shared_craft.jpg")
                FileOutputStream(tempFile).use { out -> brandedImg.compress(Bitmap.CompressFormat.JPEG, 100, out) }
                sharePortfolioImage(context, tempFile, productName, productType, productPrice)
            }
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))) {
            Icon(Icons.Default.Share, null)
            Spacer(Modifier.width(8.dp))
            Text("Direct Share (WhatsApp)")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortfolioScreen(navController: androidx.navigation.NavController) {
    val context = LocalContext.current
    val portfolioDir = File(context.filesDir, "portfolio")
    var searchQuery by remember { mutableStateOf("") }
    var showFavoritesOnly by remember { mutableStateOf(false) }

    // Favorites state backed by SharedPreferences
    val prefs = context.getSharedPreferences("shilpa_kala_prefs", Context.MODE_PRIVATE)
    var favoritePaths by remember { mutableStateOf(prefs.getStringSet("favorites", emptySet()) ?: emptySet()) }

    val allImages = remember { portfolioDir.listFiles()?.toList() ?: emptyList() }

    val filteredImages = remember(searchQuery, showFavoritesOnly, favoritePaths) {
        allImages.filter { file ->
            val matchesSearch = file.name.contains(searchQuery, ignoreCase = true)
            val isFav = favoritePaths.contains(file.absolutePath)
            if (showFavoritesOnly) matchesSearch && isFav else matchesSearch
        }
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Gallery") }, navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } }) }) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Search crafts...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                IconButton(onClick = { showFavoritesOnly = !showFavoritesOnly }, modifier = Modifier.padding(start = 8.dp)) {
                    Icon(
                        imageVector = if (showFavoritesOnly) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Filter Favorites",
                        tint = if (showFavoritesOnly) Color.Red else Color.Gray
                    )
                }
            }

            if (filteredImages.isEmpty()) {
                Box(Modifier.fillMaxSize(), Alignment.Center) { Text(if (showFavoritesOnly) "No favorites yet!" else "No crafts found.") }
            } else {
                LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.padding(horizontal = 8.dp)) {
                    items(filteredImages) { file ->
                        val isFavorited = favoritePaths.contains(file.absolutePath)
                        Card(modifier = Modifier.padding(4.dp).height(240.dp)) {
                            Column {
                                Box(modifier = Modifier.weight(1f)) {
                                    BitmapFactory.decodeFile(file.absolutePath)?.let { Image(bitmap = it.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }

                                    // Favorite Toggle Button on the image
                                    IconButton(
                                        onClick = {
                                            val newFavs = favoritePaths.toMutableSet()
                                            if (isFavorited) newFavs.remove(file.absolutePath) else newFavs.add(file.absolutePath)
                                            favoritePaths = newFavs
                                            prefs.edit().putStringSet("favorites", newFavs).apply()
                                        },
                                        modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).background(Color.Black.copy(0.3f), CircleShape)
                                    ) {
                                        Icon(imageVector = if (isFavorited) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = null, tint = if (isFavorited) Color.Red else Color.White)
                                    }
                                }
                                Row(modifier = Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(file.name.substringBeforeLast("_"), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp))
                                    IconButton(onClick = { sharePortfolioImage(context, file, "My Craft", "Handmade", "Contact") }) { Icon(Icons.Default.Share, null, modifier = Modifier.size(18.dp)) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun addFullBranding(src: Bitmap, bg: Bitmap?, name: String, type: String, price: String): Bitmap {
    val width = bg?.width ?: src.width
    val height = bg?.height ?: src.height
    val result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(result)

    if (bg != null) canvas.drawBitmap(bg, null, Rect(0, 0, width, height), null)
    else canvas.drawColor(android.graphics.Color.parseColor("#FFFFFAF0"))

    val margin = width * 0.1f
    val productRect = RectF(margin, margin, width - margin, height - margin * 2.5f)
    canvas.drawBitmap(src, null, productRect, null)

    val paint = Paint().apply { color = android.graphics.Color.WHITE; textSize = height * 0.04f; isAntiAlias = true; setShadowLayer(10f, 0f, 0f, android.graphics.Color.BLACK) }
    canvas.drawText("Name: $name", margin + 20f, margin + 80f, paint)
    canvas.drawText("Type: $type", margin + 20f, margin + 160f, paint)

    val locPaint = Paint().apply { color = android.graphics.Color.YELLOW; textSize = height * 0.035f; isAntiAlias = true; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD_ITALIC); setShadowLayer(10f, 0f, 0f, android.graphics.Color.BLACK) }
    val locText = "Handmade in Karnataka"
    canvas.drawText(locText, (width - locPaint.measureText(locText)) / 2, height - 60f, locPaint)
    return result
}

fun saveToPortfolio(context: Context, bitmap: Bitmap, productName: String) {
    val dir = File(context.filesDir, "portfolio")
    if (!dir.exists()) dir.mkdirs()
    val cleanName = productName.replace("\\s".toRegex(), "_").ifEmpty { "Craft" }
    val file = File(dir, "${cleanName}_${System.currentTimeMillis()}.jpg")
    FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it) }
}

fun sharePortfolioImage(context: Context, file: File, name: String, type: String, price: String) {
    try {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            setDataAndType(uri, "image/jpeg")
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Check out my craft: $name\nMaterial: $type\nHandmade in Karnataka")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Craft"))
    } catch (e: Exception) { Toast.makeText(context, "Share failed", Toast.LENGTH_SHORT).show() }
}
package com.fatimarr07.myapplication

import android.Manifest
import android.content.ContentResolver
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.*
import com.fatimarr07.myapplication.ui.theme.MyApplicationTheme
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.Image
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Camera
import androidx.core.content.FileProvider
import java.io.File


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val contactos = remember {
        mutableStateListOf(
            Contacto("Médico", null, R.drawable.doctor)
        )
    }

    NavHost(
        navController = navController,
        startDestination = "menu"
    ) {
        composable("menu") { MenuScreen(navController) }
        composable("pantalla1") { PantallaLlamar(navController, contactos) }
        composable("pantalla2") { PantallaMensajes() }
        composable("pantalla3") { PantallaEmergencia() }
        composable("agregar_contacto") { PantallaAgregarContacto(navController, contactos) }
    }
}

@Composable
fun MenuScreen(navController: NavController) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Circulo("Llamar", Color(0xFF3F51B5)) {
                navController.navigate("pantalla1")
            }

            Circulo("Mensajes", Color(0xFF4CAF50)) {
                navController.navigate("pantalla2")
            }

            Circulo("Emergencia", Color(0xFFF44336)) {
                navController.navigate("pantalla3")
            }

            Button(
                onClick = { navController.navigate("agregar_contacto") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .height(60.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF9C27B0)
                )
            ) {
                Text(
                    text = "Añadir Contacto",
                    fontSize = 20.sp,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun Circulo(texto: String, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(150.dp)
            .background(color, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto,
            color = Color.White,
            fontSize = 22.sp
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLlamar(navController: NavController, contactos: MutableList<Contacto>) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Llamar") })
        }
    ) { padding ->

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            items(contactos) { contacto ->
                ContactoItem(contacto) {
                    // AQUÍ irá la llamada real
                }
            }
        }
    }
}

@Composable
fun ContactoItem(contacto: Contacto, onClick: () -> Unit) {
    val context = LocalContext.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        if (contacto.fotoUri != null) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(Uri.parse(contacto.fotoUri))
                    .crossfade(true)
                    .build(),
                contentDescription = contacto.nombre,
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Image(
                painter = painterResource(id = contacto.fotoResId),
                contentDescription = contacto.nombre,
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = contacto.nombre,
            fontSize = 22.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAgregarContacto(navController: NavController, contactos: MutableList<Contacto>) {
    var nombre by remember { mutableStateOf("") }
    var fotoUri by remember { mutableStateOf<Uri?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var cameraImageUri by remember { mutableStateOf<Uri?>(null) }

    val context = LocalContext.current

    // Launcher para galería
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        fotoUri = uri
    }

    // Launcher para cámara
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            fotoUri = cameraImageUri
        }
    }

    // Launcher para seleccionar contacto
    val contactLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { uri: Uri? ->
        uri?.let {
            val contactInfo = obtenerInfoContacto(context.contentResolver, it)
            nombre = contactInfo.first
            fotoUri = contactInfo.second
        }
    }

    // Launcher para permisos
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions[Manifest.permission.READ_CONTACTS] == true -> {
                contactLauncher.launch(null)
            }
            permissions[Manifest.permission.CAMERA] == true -> {
                val photoFile = File(context.cacheDir, "photo_${System.currentTimeMillis()}.jpg")
                cameraImageUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    photoFile
                )
                cameraLauncher.launch(cameraImageUri)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Añadir Contacto") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Previsualización de foto
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray)
                    .clickable { showDialog = true },
                contentAlignment = Alignment.Center
            ) {
                if (fotoUri != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(fotoUri)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Foto seleccionada",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Sin foto",
                        modifier = Modifier.size(80.dp),
                        tint = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(onClick = { showDialog = true }) {
                Text("Seleccionar foto")
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del contacto") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (nombre.isNotBlank()) {
                        contactos.add(
                            Contacto(
                                nombre = nombre,
                                fotoUri = fotoUri?.toString(),
                                fotoResId = R.drawable.doctor
                            )
                        )
                        navController.popBackStack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Guardar Contacto", fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancelar")
            }
        }
    }

    // Diálogo para seleccionar origen de foto
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Seleccionar foto") },
            text = {
                Column {
                    ListItem(
                        headlineContent = { Text("Desde galería") },
                        leadingContent = {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                        },
                        modifier = Modifier.clickable {
                            galleryLauncher.launch("image/*")
                            showDialog = false
                        }
                    )

                    ListItem(
                        headlineContent = { Text("Tomar foto") },
                        leadingContent = {
                            Icon(Icons.Default.Camera, contentDescription = null)
                        },
                        modifier = Modifier.clickable {
                            val hasPermission = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED

                            if (hasPermission) {
                                val photoFile = File(context.cacheDir, "photo_${System.currentTimeMillis()}.jpg")
                                cameraImageUri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    photoFile
                                )
                                cameraLauncher.launch(cameraImageUri)
                            } else {
                                permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA))
                            }
                            showDialog = false
                        }
                    )

                    ListItem(
                        headlineContent = { Text("Desde contactos") },
                        leadingContent = {
                            Icon(Icons.Default.Person, contentDescription = null)
                        },
                        modifier = Modifier.clickable {
                            val hasPermission = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.READ_CONTACTS
                            ) == PackageManager.PERMISSION_GRANTED

                            if (hasPermission) {
                                contactLauncher.launch(null)
                            } else {
                                permissionLauncher.launch(arrayOf(Manifest.permission.READ_CONTACTS))
                            }
                            showDialog = false
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

fun obtenerInfoContacto(contentResolver: ContentResolver, contactUri: Uri): Pair<String, Uri?> {
    var nombre = ""
    var fotoUri: Uri? = null

    contentResolver.query(contactUri, null, null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val nombreIndex = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
            val idIndex = cursor.getColumnIndex(ContactsContract.Contacts._ID)

            if (nombreIndex >= 0) {
                nombre = cursor.getString(nombreIndex) ?: ""
            }

            if (idIndex >= 0) {
                val contactId = cursor.getString(idIndex)
                val photoUri = Uri.withAppendedPath(
                    ContactsContract.Contacts.CONTENT_URI,
                    contactId
                )

                val photoInputStream = ContactsContract.Contacts.openContactPhotoInputStream(
                    contentResolver,
                    photoUri
                )

                if (photoInputStream != null) {
                    photoInputStream.close()
                    fotoUri = photoUri
                }
            }
        }
    }

    return Pair(nombre, fotoUri)
}

@Composable
fun PantallaMensajes() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("Aquí irá la pantalla de MENSAJES", fontSize = 28.sp)
    }
}

@Composable
fun PantallaEmergencia() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("EMERGENCIA", fontSize = 32.sp, color = Color.Red)
    }
}

data class Contacto(
    val nombre: String,
    val fotoUri: String?,
    val fotoResId: Int
)
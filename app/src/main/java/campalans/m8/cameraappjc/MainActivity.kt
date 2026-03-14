package campalans.m8.cameraappjc

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import java.io.File
import android.Manifest
import android.os.Environment
import android.widget.VideoView
import androidx.compose.ui.viewinterop.AndroidView
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CameraScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)

@Composable
fun CameraScreen() {
    val context = LocalContext.current
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var capturedImageUri by remember { mutableStateOf<Uri?>(null) }

    var videoUri by remember { mutableStateOf<Uri?>(null) }
    var capturedVideoUri by remember { mutableStateOf<Uri?>(null) }

    // Gestor de permisos (Accompanist)
    val permissionsState = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO
        )
    )


    // Launcher per capturar la foto
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            capturedImageUri = imageUri
        }
    }

    // Launcher per capturar el vídeo
    val videoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { success ->
        if (success) {
            capturedVideoUri = videoUri
        }
    }


    // Funció per crear el fitxer i obtenir l'URI
    fun createImageFile(): Uri {
        val timeStamp = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.getDefault()).format(java.util.Date())
        val imageFile = File(
            context.getExternalFilesDir(null),
            "Amine_${timeStamp}.png"
        )
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            imageFile
        )
    }

    // Funció per crear el fitxer i obtenir l'URI per al VÍDEO
    fun createVideoFile(): Uri {
        val timeStamp = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.getDefault()).format(java.util.Date())
        val videoFile = File(
            context.getExternalFilesDir(Environment.DIRECTORY_MOVIES),
            "Amine_${timeStamp}.mp4"
        )
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            videoFile
        )
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Càmera amb Intent",
            style = MaterialTheme.typography.headlineMedium
        )

        if (permissionsState.allPermissionsGranted) {
            // --- 1. BOTÓ D'ENREGISTRAR ---
            Button(
                onClick = {
                    videoUri = createVideoFile() // Cridem la funció nova
                    videoLauncher.launch(videoUri!!) // Llancem el CaptureVideo
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enregistrar Vídeo")
            }

            // --- 2. AQUÍ ANIRÀ EL REPRODUCTOR ---
            // Mostrar el vídeo capturat
            capturedVideoUri?.let { uri ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    // Envoltem una vista clàssica per poder-la usar a Compose
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                setVideoURI(uri) // Li passem la ruta del vídeo
                                setOnPreparedListener { mediaPlayer ->
                                    // Quan estigui carregat, li donem volum i li donem al Play
                                    mediaPlayer.setVolume(1f, 1f)
                                    start()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } ?: run {
                // Si encara no hi ha cap vídeo (perquè l'has obert per primer cop)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("El vídeo apareixerà aquí")
                    }
                }
            }


        } else {
            // --- 3. UI QUAN NO TENIM PERMISOS ---
            Text("Aquesta aplicació necessita permisos de Càmera i Micròfon per gravar vídeos.")
            Button(onClick = { permissionsState.launchMultiplePermissionRequest() }) {
                Text("Demanar permisos")
            }
        }


    }
}

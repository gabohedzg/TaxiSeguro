package com.example.taxiseguro.pantallas

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.taxiseguro.R
import com.example.taxiseguro.componentes.rememberFotoHorizontal
import com.example.taxiseguro.componentes.rememberFotoNormalExif
import com.example.taxiseguro.logica.TaxiViewModel
import kotlinx.coroutines.launch

// Foto individual
data class EcoFoto(
    val recursoId: Int,
    val fecha: String
)

// Modelo para agrupar la fila de cada companero
data class GaleriaCompanero(
    val tituloSeccion: String,
    val nombreAutor: String,
    val fotos: List<EcoFoto>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcoAppScreen(
    navController: NavHostController,
    taxiViewModel: TaxiViewModel = viewModel()
) {
    val dorado = Color(0xFFFFC107)

    // Listas de 16 fotos por companero con fechas correspondientes
    val galerias = remember(taxiViewModel.idiomaActual) {
        listOf(
            GaleriaCompanero(
                tituloSeccion = taxiViewModel.tr("Fotos de Eric Soto"),
                nombreAutor = "Eric Soto",
                fotos = listOf(
                    EcoFoto(R.drawable.eric1, "08/09/2026"),
                    EcoFoto(R.drawable.eric2, "08/09/2026"),
                    EcoFoto(R.drawable.eric3, "10/09/2026"),
                    EcoFoto(R.drawable.eric4, "10/09/2026"),
                    EcoFoto(R.drawable.eric5, "19/09/2026"),
                    EcoFoto(R.drawable.eric6, "19/09/2026"),
                    EcoFoto(R.drawable.eric7, "02/10/2026"),
                    EcoFoto(R.drawable.eric8, "02/10/2026"),
                    EcoFoto(R.drawable.eric9, "10/10/2026"),
                    EcoFoto(R.drawable.eric10, "10/10/2026"),
                    EcoFoto(R.drawable.eric11, "16/10/2026"),
                    EcoFoto(R.drawable.eric12, "16/10/2026"),
                    EcoFoto(R.drawable.eric13, "02/11/2026"),
                    EcoFoto(R.drawable.eric14, "02/11/2026"),
                    EcoFoto(R.drawable.eric15, "06/11/2026"),
                    EcoFoto(R.drawable.eric16, "06/11/2026")
                )
            ),
            GaleriaCompanero(
                tituloSeccion = taxiViewModel.tr("Fotos de Jose Gabriel"),
                nombreAutor = "Jose Gabriel",
                fotos = listOf(
                    EcoFoto(R.drawable.gabo1, "08/09/2026"),
                    EcoFoto(R.drawable.gabo2, "14/09/2026"),
                    EcoFoto(R.drawable.gabo13, "14/09/2026"),
                    EcoFoto(R.drawable.gabo4, "21/09/2026"),
                    EcoFoto(R.drawable.gabo14, "21/09/2026"),
                    EcoFoto(R.drawable.gabo5, "02/10/2026"),
                    EcoFoto(R.drawable.gabo9, "12/10/2026"),
                    EcoFoto(R.drawable.gabo16, "12/10/2026"),
                    EcoFoto(R.drawable.gabo15, "16/10/2026"),
                    EcoFoto(R.drawable.gabo8, "19/10/2026"),
                    EcoFoto(R.drawable.gabo12, "26/10/2026"),
                    EcoFoto(R.drawable.gabo6, "02/11/2026"),
                    EcoFoto(R.drawable.gabo7, "02/11/2026"),
                    EcoFoto(R.drawable.gabo10, "15/11/2026"),
                    EcoFoto(R.drawable.gabo3, "27/11/2026"),
                    EcoFoto(R.drawable.gabo11, "27/11/2026")
                )
            ),
            GaleriaCompanero(
                tituloSeccion = taxiViewModel.tr("Fotos de Diego Zavala"),
                nombreAutor = "Diego Zavala",
                fotos = listOf(
                    EcoFoto(R.drawable.zavala1, "10/09/2026"),
                    EcoFoto(R.drawable.zavala2, "10/09/2026"),
                    EcoFoto(R.drawable.zavala3, "14/09/2026"),
                    EcoFoto(R.drawable.zavala4, "14/09/2026"),
                    EcoFoto(R.drawable.zavala5, "21/09/2026"),
                    EcoFoto(R.drawable.zavala6, "21/09/2026"),
                    EcoFoto(R.drawable.zavala7, "02/10/2026"),
                    EcoFoto(R.drawable.zavala8, "02/10/2026"),
                    EcoFoto(R.drawable.zavala9, "12/10/2026"),
                    EcoFoto(R.drawable.zavala10, "12/10/2026"),
                    EcoFoto(R.drawable.zavala11, "19/10/2026"),
                    EcoFoto(R.drawable.zavala12, "19/10/2026"),
                    EcoFoto(R.drawable.zavala13, "02/11/2026"),
                    EcoFoto(R.drawable.zavala14, "02/11/2026"),
                    EcoFoto(R.drawable.zavala15, "06/11/2026"),
                    EcoFoto(R.drawable.zavala16, "06/11/2026")
                )
            )
        )
    }

    // Estados para controlar el visor en pantalla completa
    var galeriaSeleccionada by remember { mutableStateOf<GaleriaCompanero?>(null) }
    var indiceInicial by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = taxiViewModel.tr("EcoApp"),
                        fontWeight = FontWeight.Bold,
                        color = dorado
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = taxiViewModel.tr("Regresar"),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.2.dp, dorado, CircleShape)
                            .clickable { taxiViewModel.cambiarIdioma() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Idioma",
                            tint = dorado,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            items(galerias.size) { index ->
                val galeria = galerias[index]
                FilaGaleria(
                    galeria = galeria,
                    colorAcento = dorado,
                    onFotoClick = { indiceFoto ->
                        galeriaSeleccionada = galeria
                        indiceInicial = indiceFoto
                    }
                )
            }
        }
    }

    // Visor ampliado en pantalla completa al tocar cualquier imagen
    if (galeriaSeleccionada != null) {
        VisorFotoCompleta(
            galeria = galeriaSeleccionada!!,
            indiceInicial = indiceInicial,
            colorAcento = dorado,
            taxiViewModel = taxiViewModel,
            onCerrar = { galeriaSeleccionada = null }
        )
    }
}

@Composable
private fun FilaGaleria(
    galeria: GaleriaCompanero,
    colorAcento: Color,
    onFotoClick: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = galeria.tituloSeccion,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(galeria.fotos) { index, foto ->
                val bitmapNormal = rememberFotoNormalExif(foto.recursoId)

                Card(
                    modifier = Modifier
                        .size(110.dp)
                        .clickable { onFotoClick(index) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.2.dp, colorAcento.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            bitmap = bitmapNormal,
                            contentDescription = "${galeria.nombreAutor} - ${foto.fecha}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Etiqueta sutil con la fecha en la esquina inferior
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.60f))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = foto.fecha,
                                color = colorAcento,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VisorFotoCompleta(
    galeria: GaleriaCompanero,
    indiceInicial: Int,
    colorAcento: Color,
    taxiViewModel: TaxiViewModel,
    onCerrar: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val pagerState = rememberPagerState(
        initialPage = indiceInicial,
        pageCount = { galeria.fotos.size }
    )

    Dialog(
        onDismissRequest = onCerrar,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0E0E10))
        ) {
            // Header superior con contador a la izquierda y botón cerrar a la derecha
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Contador superior izquierdo (ej. "2 / 16")
                Surface(
                    color = Color.White.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, colorAcento.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1} / ${galeria.fotos.size}",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                // Boton cerrar arriba a la derecha "X"
                IconButton(
                    onClick = onCerrar,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f))
                        .border(1.dp, colorAcento.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = taxiViewModel.tr("Cerrar visor"),
                        tint = Color.White
                    )
                }
            }

            // Contenedor principal central con el visor horizontal y controles
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 70.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Carrusel horizontal deslizable
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth()
                    ) { pagina ->
                        val fotoActual = galeria.fotos[pagina]
                        val bitmapHorizontal = rememberFotoHorizontal(fotoActual.recursoId)

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f),
                                shape = RoundedCornerShape(14.dp),
                                color = Color.Black,
                                border = BorderStroke(1.5.dp, colorAcento.copy(alpha = 0.7f)),
                                shadowElevation = 8.dp
                            ) {
                                Image(
                                    bitmap = bitmapHorizontal,
                                    contentDescription = "${galeria.nombreAutor} - ${fotoActual.fecha}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Nombre del companero y fecha debajo de la foto
                val fotoVisible = galeria.fotos[pagerState.currentPage]
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                    Text(
                        text = galeria.nombreAutor,
                        color = colorAcento,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${taxiViewModel.tr("Fecha: ")}${fotoVisible.fecha}",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Botones "Anterior" y "Siguiente" en la parte inferior del visor
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val puedeRetroceder = pagerState.currentPage > 0
                    OutlinedButton(
                        onClick = {
                            if (puedeRetroceder) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            }
                        },
                        enabled = puedeRetroceder,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (puedeRetroceder) Color.White.copy(alpha = 0.12f) else Color.Transparent,
                            contentColor = colorAcento,
                            disabledContentColor = Color.White.copy(alpha = 0.25f)
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (puedeRetroceder) colorAcento else Color.White.copy(alpha = 0.15f)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.NavigateBefore,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = taxiViewModel.tr("Anterior"),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    val puedeAvanzar = pagerState.currentPage < galeria.fotos.size - 1
                    Button(
                        onClick = {
                            if (puedeAvanzar) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        },
                        enabled = puedeAvanzar,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (puedeAvanzar) colorAcento else Color.White.copy(alpha = 0.12f),
                            contentColor = Color.Black,
                            disabledContentColor = Color.White.copy(alpha = 0.25f)
                        )
                    ) {
                        Text(
                            text = taxiViewModel.tr("Siguiente"),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.NavigateNext,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

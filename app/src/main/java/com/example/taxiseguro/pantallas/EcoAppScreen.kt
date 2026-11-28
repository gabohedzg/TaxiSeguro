package com.example.taxiseguro.pantallas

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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.taxiseguro.R
import com.example.taxiseguro.logica.TaxiViewModel

//foto individual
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
    val dorado = Color(0xFFFFC300)

    // Listas de 15 fotos por companero con fechas de ejemplo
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
                    EcoFoto(R.drawable.gabo2, "08/09/2026"),
                    EcoFoto(R.drawable.gabo3, "10/09/2026"),
                    EcoFoto(R.drawable.gabo4, "10/09/2026"),
                    EcoFoto(R.drawable.gabo5, "19/09/2026"),
                    EcoFoto(R.drawable.gabo6, "19/09/2026"),
                    EcoFoto(R.drawable.gabo7, "02/10/2026"),
                    EcoFoto(R.drawable.gabo8, "02/10/2026"),
                    EcoFoto(R.drawable.gabo9, "10/10/2026"),
                    EcoFoto(R.drawable.gabo10, "10/10/2026"),
                    EcoFoto(R.drawable.gabo11, "16/10/2026"),
                    EcoFoto(R.drawable.gabo12, "16/10/2026"),
                    EcoFoto(R.drawable.gabo12, "02/11/2026"),
                    EcoFoto(R.drawable.gabo12, "02/11/2026"),
                    EcoFoto(R.drawable.gabo12, "06/11/2026"),
                    EcoFoto(R.drawable.gabo12, "06/11/2026")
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

    // Visor en grande al tocar cualquier imagen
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
                Card(
                    modifier = Modifier
                        .width(140.dp)
                        .height(180.dp)
                        .clickable { onFotoClick(index) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = foto.recursoId),
                            contentDescription = "${galeria.nombreAutor} - ${foto.fecha}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Etiqueta sutil con la fecha en la esquina inferior
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = foto.fecha,
                                color = colorAcento,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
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
                .background(Color.Black.copy(alpha = 0.94f))
        ) {
            // Boton cerrar arriba a la derecha
            IconButton(
                onClick = onCerrar,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f))
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = taxiViewModel.tr("Cerrar visor"),
                    tint = Color.White
                )
            }

            // Contador superior izquierdo (ej. 3 / 15)
            Text(
                text = "${pagerState.currentPage + 1} / ${galeria.fotos.size}",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(24.dp)
            )

            // Carrusel deslizable de una sola foto en grande
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 72.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { pagina ->
                    val fotoActual = galeria.fotos[pagina]
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = fotoActual.recursoId),
                            contentDescription = "${galeria.nombreAutor} - ${fotoActual.fecha}",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Nombre del companero y fecha debajo de la foto
                val fotoVisible = galeria.fotos[pagerState.currentPage]
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                    Text(
                        text = galeria.nombreAutor,
                        color = colorAcento,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${taxiViewModel.tr("Fecha: ")}${fotoVisible.fecha}",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
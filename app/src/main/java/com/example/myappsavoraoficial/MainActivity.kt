package com.example.myappsavoraoficial

import android.net.Uri
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.layout.statusBarsPadding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

private val Fondo = Color(0xFFFAF7F0)
private val Verde = Color(0xFF526F57)
private val VerdeClaro = Color(0xFFE6EDE3)
private val VerdeOscuro = Color(0xFF344B38)
private val Naranja = Color(0xFFE99A5B)
private val Texto = Color(0xFF3F4038)
private val Gris = Color(0xFF89877F)
private val Blanco = Color.White
private val Crema = Color(0xFFF3EBDD)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Verde,
                    secondary = Naranja,
                    background = Fondo,
                    surface = Blanco
                )
            ) {
                SavoraApp()
            }
        }
    }
}

data class Receta(
    val id: String,
    val nombre: String,
    val categoria: String,
    val emoji: String,
    val tiempo: String,
    val descripcion: String,
    val ingredientes: List<String>,
    val preparacion: List<String>
)

private val recetas = listOf(
    Receta("hotcakes", "Hotcakes esponjosos", "Desayunos", "🥞", "20 min",
        "Hotcakes suaves y deliciosos para comenzar el día.",
        listOf("1 taza de harina", "1 huevo", "3/4 de taza de leche", "1 cucharada de azúcar", "1 cucharadita de polvo para hornear", "1 cucharada de mantequilla"),
        listOf("Mezcla la harina, el azúcar y el polvo para hornear.", "Agrega el huevo, la leche y la mantequilla derretida.", "Mezcla hasta integrar.", "Vierte porciones en un sartén caliente.", "Voltea cuando aparezcan burbujas y cocina el otro lado.")
    ),
    Receta("huevos", "Huevos a la mexicana", "Desayunos", "🍳", "15 min",
        "Un desayuno tradicional, fácil y lleno de sabor.",
        listOf("2 huevos", "1 tomate", "1/4 de cebolla", "1 chile verde", "Sal al gusto", "Aceite"),
        listOf("Pica el tomate, la cebolla y el chile.", "Calienta un poco de aceite en un sartén.", "Sofríe las verduras.", "Agrega los huevos y la sal.", "Revuelve hasta que estén cocidos.")
    ),
    Receta("tacos", "Tacos de pollo", "Comidas", "🌮", "30 min",
        "Tacos sencillos para disfrutar en cualquier momento.",
        listOf("2 pechugas de pollo", "Tortillas", "1 tomate", "1/4 de cebolla", "Sal y pimienta", "Limón"),
        listOf("Corta el pollo en trozos pequeños.", "Sazona con sal y pimienta.", "Cocina el pollo en un sartén.", "Calienta las tortillas.", "Sirve el pollo en las tortillas y acompaña con verduras.")
    ),
    Receta("pasta", "Pasta cremosa", "Comidas", "🍝", "25 min",
        "Una pasta cremosa y fácil de preparar.",
        listOf("200 g de pasta", "1 taza de crema", "1/2 taza de leche", "Queso rallado", "1 cucharada de mantequilla", "Sal y pimienta"),
        listOf("Cuece la pasta en agua con sal.", "Derrite la mantequilla en un sartén.", "Agrega la crema y la leche.", "Incorpora el queso y mezcla.", "Añade la pasta escurrida y revuelve.")
    ),
    Receta("quesadillas", "Quesadillas", "Cenas", "🧀", "15 min",
        "Una cena rápida con queso derretido.",
        listOf("4 tortillas", "Queso Oaxaca o manchego", "Aceite opcional", "Salsa al gusto"),
        listOf("Coloca queso sobre una tortilla.", "Dobla la tortilla por la mitad.", "Calienta en un sartén.", "Voltea hasta que el queso se derrita.", "Sirve con salsa.")
    ),
    Receta("ensalada", "Ensalada de atún", "Comidas", "🥗", "15 min",
        "Una ensalada fresca y sencilla.",
        listOf("1 lata de atún", "1 tomate", "1/2 pepino", "Lechuga", "Limón", "Sal al gusto"),
        listOf("Lava y desinfecta las verduras.", "Corta el tomate y el pepino.", "Coloca la lechuga en un recipiente.", "Agrega el atún y las verduras.", "Añade limón y sal al gusto.")
    ),
    Receta("gelatina", "Gelatina de fresa", "Postres", "🍮", "4 horas",
        "Un postre fresco y fácil de preparar.",
        listOf("1 sobre de gelatina de fresa", "1 litro de agua"),
        listOf("Calienta la mitad del agua.", "Disuelve el polvo de gelatina.", "Agrega el resto del agua y mezcla.", "Vierte en un molde.", "Refrigera hasta que cuaje.")
    ),
    Receta("fresas", "Fresas con crema", "Postres", "🍓", "10 min",
        "Un postre fresco y delicioso.",
        listOf("1 taza de fresas", "1/2 taza de crema", "2 cucharadas de leche condensada"),
        listOf("Lava y desinfecta las fresas.", "Corta las fresas en trozos.", "Mezcla la crema con la leche condensada.", "Agrega las fresas.", "Refrigera antes de servir.")
    ),
    Receta("limonada", "Limonada natural", "Bebidas", "🍋", "10 min",
        "Una bebida refrescante para cualquier ocasión.",
        listOf("4 limones", "1 litro de agua", "Azúcar al gusto", "Hielo"),
        listOf("Exprime los limones.", "Vierte el jugo en una jarra.", "Agrega el agua.", "Endulza al gusto y mezcla.", "Sirve con hielo.")
    ),
    Receta("jamaica", "Agua de jamaica", "Bebidas", "🌺", "20 min",
        "Agua fresca de jamaica hecha en casa.",
        listOf("1 taza de flor de jamaica", "1 litro de agua", "Azúcar al gusto", "Hielo"),
        listOf("Hierve la flor de jamaica en agua.", "Deja reposar unos minutos.", "Cuela la preparación.", "Agrega agua fría y azúcar al gusto.", "Sirve con hielo.")
    ),
    Receta("sandwich", "Sándwich", "Snacks", "🥪", "10 min",
        "Un snack práctico y delicioso.",
        listOf("2 rebanadas de pan", "Jamón", "Queso", "Lechuga", "Tomate", "Mayonesa"),
        listOf("Unta mayonesa en el pan.", "Coloca el jamón y el queso.", "Agrega lechuga y tomate.", "Cubre con la otra rebanada.", "Corta y sirve.")
    ),
    Receta("fruta", "Fruta picada", "Snacks", "🍉", "10 min",
        "Una combinación fresca de frutas.",
        listOf("1 manzana", "1 plátano", "1 taza de sandía", "1 taza de melón", "Limón opcional"),
        listOf("Lava las frutas.", "Pela las que lo necesiten.", "Corta todo en cubos pequeños.", "Mezcla en un recipiente.", "Sirve fresca.")
    )
)

private val categorias = listOf(
    "Desayunos" to "🍳",
    "Comidas" to "🍲",
    "Cenas" to "🌙",
    "Postres" to "🍰",
    "Bebidas" to "🥤",
    "Snacks" to "🍿"
)

@Composable
fun SavoraApp() {
    val auth = remember { FirebaseAuth.getInstance() }
    var usuario by remember { mutableStateOf(auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener {
            usuario = it.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    if (usuario == null) {
        LoginScreen()
    } else {
        PrincipalScreen(
            uid = usuario!!.uid,
            correo = usuario!!.email ?: "",
            cerrarSesion = { auth.signOut() }
        )
    }
}

@Composable
fun LogoSavora() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(Verde, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("🍽️", fontSize = 25.sp)
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text("Savora", fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, color = VerdeOscuro)
            Text("COCINA CON AMOR", fontSize = 9.sp, letterSpacing = 2.sp, color = Gris)
        }
    }
}

@Composable
fun LoginScreen() {
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }

    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var esRegistro by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .padding(horizontal = 25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(VerdeClaro, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("🍽️", fontSize = 55.sp)
        }

        Spacer(Modifier.height(18.dp))
        Text("Savora", fontSize = 42.sp, fontWeight = FontWeight.ExtraBold, color = VerdeOscuro)
        Text("El sabor de cocinar en casa", fontSize = 15.sp, color = Gris)

        Spacer(Modifier.height(35.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Blanco),
            elevation = CardDefaults.cardElevation(5.dp)
        ) {
            Column(Modifier.padding(22.dp)) {
                Text(
                    if (esRegistro) "Crear cuenta" else "¡Qué gusto tenerte!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = VerdeOscuro
                )
                Text(
                    if (esRegistro) "Regístrate para comenzar." else "Inicia sesión y descubre nuevas recetas.",
                    fontSize = 13.sp,
                    color = Gris
                )

                Spacer(Modifier.height(22.dp))

                if (esRegistro) {
                    CampoSavora(nombre, { nombre = it }, "Nombre", "👤")
                    Spacer(Modifier.height(12.dp))
                }

                CampoSavora(
                    correo, { correo = it },
                    "Correo electrónico", "✉️",
                    KeyboardType.Email
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = contrasena,
                    onValueChange = { contrasena = it },
                    label = { Text("Contraseña") },
                    leadingIcon = { Text("🔒") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(15.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Verde,
                        focusedLabelColor = Verde
                    )
                )

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (correo.isBlank() || contrasena.isBlank() ||
                            (esRegistro && nombre.isBlank())
                        ) {
                            mensaje = "Completa todos los campos."
                            return@Button
                        }

                        cargando = true
                        mensaje = ""

                        if (esRegistro) {
                            auth.createUserWithEmailAndPassword(correo.trim(), contrasena)
                                .addOnCompleteListener { tarea ->
                                    cargando = false
                                    if (tarea.isSuccessful) {
                                        val uid = auth.currentUser?.uid
                                        if (uid != null) {
                                            db.collection("usuarios").document(uid).set(
                                                mapOf(
                                                    "nombre" to nombre.trim(),
                                                    "correo" to correo.trim()
                                                )
                                            )
                                        }
                                    } else {
                                        mensaje = tarea.exception?.localizedMessage
                                            ?: "No se pudo crear la cuenta."
                                    }
                                }
                        } else {
                            auth.signInWithEmailAndPassword(correo.trim(), contrasena)
                                .addOnCompleteListener { tarea ->
                                    cargando = false
                                    if (!tarea.isSuccessful) {
                                        mensaje = tarea.exception?.localizedMessage
                                            ?: "No se pudo iniciar sesión."
                                    }
                                }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Verde),
                    enabled = !cargando
                ) {
                    Text(
                        if (cargando) "Espera..."
                        else if (esRegistro) "Crear mi cuenta" else "Iniciar sesión",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                TextButton(
                    onClick = {
                        esRegistro = !esRegistro
                        mensaje = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (esRegistro) "Ya tengo una cuenta" else "Crear una cuenta",
                        color = Verde,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (!esRegistro) {
                    TextButton(
                        onClick = {
                            if (correo.isBlank()) {
                                mensaje = "Escribe tu correo para recuperar tu contraseña."
                            } else {
                                auth.sendPasswordResetEmail(correo.trim())
                                    .addOnCompleteListener { tarea ->
                                        mensaje = if (tarea.isSuccessful) {
                                            "Se envió un correo para restablecer tu contraseña."
                                        } else {
                                            tarea.exception?.localizedMessage
                                                ?: "No se pudo enviar el correo."
                                        }
                                    }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("¿Olvidaste tu contraseña?", color = Gris)
                    }
                }

                if (mensaje.isNotBlank()) {
                    Text(mensaje, color = Naranja, fontSize = 12.sp)
                }
            }
        }

        Spacer(Modifier.height(25.dp))
        Text("RECETAS • SABOR • INSPIRACIÓN", color = Gris, fontSize = 10.sp, letterSpacing = 2.sp)
    }
}

@Composable
fun CampoSavora(
    valor: String,
    cambiar: (String) -> Unit,
    etiqueta: String,
    icono: String,
    tipo: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = valor,
        onValueChange = cambiar,
        label = { Text(etiqueta) },
        leadingIcon = { Text(icono) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(15.dp),
        keyboardOptions = KeyboardOptions(keyboardType = tipo),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Verde,
            focusedLabelColor = Verde
        )
    )
}

@Composable
fun PrincipalScreen(
    uid: String,
    correo: String,
    cerrarSesion: () -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    val favoritosRef = remember(uid) {
        db.collection("usuarios").document(uid).collection("favoritos")
    }

    var favoritos by remember { mutableStateOf(setOf<String>()) }
    var nombreUsuario by remember { mutableStateOf("Usuario") }
    var pestana by remember { mutableStateOf("Inicio") }
    var recetaSeleccionada by remember { mutableStateOf<Receta?>(null) }

    DisposableEffect(uid) {
        val listener = favoritosRef.addSnapshotListener { snapshot, _ ->
            favoritos = snapshot?.documents?.map { it.id }?.toSet() ?: emptySet()
        }

        db.collection("usuarios").document(uid).get().addOnSuccessListener {
            nombreUsuario = it.getString("nombre") ?: "Usuario"
        }

        onDispose { listener.remove() }
    }

    fun cambiarFavorito(receta: Receta) {
        val documento = favoritosRef.document(receta.id)
        if (favoritos.contains(receta.id)) {
            documento.delete()
        } else {
            documento.set(
                mapOf(
                    "nombre" to receta.nombre,
                    "categoria" to receta.categoria,
                    "emoji" to receta.emoji,
                    "tiempo" to receta.tiempo,
                    "descripcion" to receta.descripcion,
                    "ingredientes" to receta.ingredientes,
                    "preparacion" to receta.preparacion
                )
            )
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Fondo)
    ) {
        Box(Modifier.weight(1f)) {
            if (recetaSeleccionada != null) {
                DetalleReceta(
                    receta = recetaSeleccionada!!,
                    esFavorito = favoritos.contains(recetaSeleccionada!!.id),
                    cambiarFavorito = { cambiarFavorito(recetaSeleccionada!!) },
                    regresar = { recetaSeleccionada = null }
                )
            } else {
                when (pestana) {
                    "Inicio" -> InicioContenido(
                        nombreUsuario, favoritos, ::cambiarFavorito
                    ) { recetaSeleccionada = it }

                    "Categorías" -> CategoriasContenido(
                        favoritos, ::cambiarFavorito
                    ) { recetaSeleccionada = it }

                    "Videos" -> PantallaVideos()

                    "Favoritos" -> PantallaFavoritos(
                        favoritos, ::cambiarFavorito
                    ) { recetaSeleccionada = it }

                    "Perfil" -> PerfilContenido(nombreUsuario, correo, cerrarSesion)
                }
            }
        }

        if (recetaSeleccionada == null) {
            BarraNavegacion(pestana) { pestana = it }
        }
    }
}

@Composable
fun BarraNavegacion(
    pestana: String,
    cambiarPestana: (String) -> Unit
) {
    val opciones = listOf(
        "Inicio" to "⌂",
        "Categorías" to "▦",
        "Videos" to "▶",
        "Favoritos" to "♡",
        "Perfil" to "●"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Blanco)
            .padding(horizontal = 5.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        opciones.forEach { (titulo, icono) ->
            val seleccionado = pestana == titulo

            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(15.dp))
                    .background(if (seleccionado) VerdeClaro else Blanco)
                    .clickable { cambiarPestana(titulo) }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    icono,
                    fontSize = 22.sp,
                    color = if (seleccionado) Verde else Gris,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    titulo,
                    fontSize = 9.sp,
                    color = if (seleccionado) Verde else Gris,
                    fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
fun EncabezadoSeccion(titulo: String, subtitulo: String) {
    Column {
        Text(titulo, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, color = VerdeOscuro)
        Text(subtitulo, fontSize = 13.sp, color = Gris)
    }
}

@Composable
fun InicioContenido(
    nombre: String,
    favoritos: Set<String>,
    cambiarFavorito: (Receta) -> Unit,
    abrirReceta: (Receta) -> Unit
) {
    var busqueda by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 22.dp)
    ) {
        item {
            Column(Modifier.padding(horizontal = 19.dp)) {
                Spacer(Modifier.height(22.dp))
                LogoSavora()
                Spacer(Modifier.height(24.dp))

                Text("¡Hola, $nombre! 👋", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = VerdeOscuro)
                Text("¿Qué se te antoja preparar hoy?", fontSize = 14.sp, color = Gris)

                Spacer(Modifier.height(20.dp))

                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Busca una receta...") },
                    leadingIcon = { Text("🔍") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Blanco,
                        focusedContainerColor = Blanco,
                        focusedBorderColor = Verde,
                        unfocusedBorderColor = Color(0xFFE8E3D9)
                    )
                )

                Spacer(Modifier.height(22.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(VerdeOscuro, Verde)),
                            RoundedCornerShape(23.dp)
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Text("COCINA ALGO ESPECIAL", color = Color(0xFFDCE8D8), fontSize = 10.sp, letterSpacing = 2.sp)
                        Spacer(Modifier.height(7.dp))
                        Text("El sabor de casa,\nen cada receta.", color = Blanco, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Text("Descubre, prepara y disfruta.", color = Blanco.copy(alpha = 0.85f), fontSize = 12.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("🍃  Hecho para disfrutar", color = Color(0xFFFFD5AD), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(25.dp))

                Text("Explora por categoría", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Texto)
                Spacer(Modifier.height(12.dp))
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                items(categorias) { (categoria, emoji) ->
                    Column(
                        modifier = Modifier
                            .width(88.dp)
                            .clip(RoundedCornerShape(17.dp))
                            .background(Blanco)
                            .clickable {
                                busqueda = categoria
                            }
                            .padding(vertical = 13.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(emoji, fontSize = 29.sp)
                        Spacer(Modifier.height(5.dp))
                        Text(categoria, fontSize = 10.sp, color = Texto, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 19.dp, vertical = 19.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recetas para ti", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Texto)
                Text("${recetas.size} recetas", color = Verde, fontSize = 11.sp)
            }
        }

        val filtradas = recetas.filter {
            it.nombre.contains(busqueda, ignoreCase = true) ||
                    it.categoria.contains(busqueda, ignoreCase = true)
        }

        items(filtradas) { receta ->
            TarjetaReceta(
                receta,
                favoritos.contains(receta.id),
                { cambiarFavorito(receta) },
                { abrirReceta(receta) },
                Modifier.padding(horizontal = 18.dp)
            )
        }

        if (filtradas.isEmpty()) {
            item {
                Text(
                    "No encontramos recetas. Intenta con otra búsqueda.",
                    color = Gris,
                    modifier = Modifier.padding(20.dp)
                )
            }
        }
    }
}

@Composable
fun CategoriasContenido(
    favoritos: Set<String>,
    cambiarFavorito: (Receta) -> Unit,
    abrirReceta: (Receta) -> Unit
) {
    var categoriaSeleccionada by remember { mutableStateOf("Desayunos") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 22.dp)
    ) {
        item {
            LogoSavora()
            Spacer(Modifier.height(24.dp))
            EncabezadoSeccion("Categorías", "Encuentra algo delicioso para preparar.")
            Spacer(Modifier.height(20.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                categorias.chunked(2).forEach { fila ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        fila.forEach { (categoria, emoji) ->
                            val seleccionada = categoriaSeleccionada == categoria
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { categoriaSeleccionada = categoria },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (seleccionada) Verde else Blanco
                                ),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Column(
                                    Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(emoji, fontSize = 32.sp)
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        categoria,
                                        color = if (seleccionada) Blanco else Texto,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                        if (fila.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                "Recetas de $categoriaSeleccionada",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = VerdeOscuro
            )
            Spacer(Modifier.height(10.dp))
        }

        items(recetas.filter { it.categoria == categoriaSeleccionada }) { receta ->
            TarjetaReceta(
                receta,
                favoritos.contains(receta.id),
                { cambiarFavorito(receta) },
                { abrirReceta(receta) }
            )
        }
    }
}

@Composable
fun TarjetaReceta(
    receta: Receta,
    esFavorito: Boolean,
    cambiarFavorito: () -> Unit,
    abrirReceta: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp)
            .clickable { abrirReceta() },
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(
            modifier = Modifier.padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(91.dp)
                    .background(Crema, RoundedCornerShape(17.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(receta.emoji, fontSize = 48.sp)
            }

            Spacer(Modifier.width(13.dp))

            Column(Modifier.weight(1f)) {
                Text(receta.categoria.uppercase(), color = Naranja, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.height(3.dp))
                Text(receta.nombre, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Texto)
                Spacer(Modifier.height(4.dp))
                Text(receta.descripcion, fontSize = 11.sp, color = Gris, maxLines = 2)
                Spacer(Modifier.height(7.dp))
                Text("◷  ${receta.tiempo}     Ver receta →", color = Verde, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Text(
                if (esFavorito) "❤️" else "♡",
                fontSize = 24.sp,
                modifier = Modifier
                    .clickable { cambiarFavorito() }
                    .padding(5.dp)
            )
        }
    }
}

@Composable
fun DetalleReceta(
    receta: Receta,
    esFavorito: Boolean,
    cambiarFavorito: () -> Unit,
    regresar: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 30.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(
                        Brush.verticalGradient(listOf(VerdeClaro, Crema))
                    )
            ) {
                Text(
                    "← Regresar",
                    color = VerdeOscuro,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .statusBarsPadding()
                        .padding(start = 20.dp, top = 12.dp)
                        .clickable { regresar() }
                )

                Text(
                    receta.emoji,
                    fontSize = 100.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Column(Modifier.padding(horizontal = 21.dp)) {
                Spacer(Modifier.height(20.dp))
                Text(receta.categoria.uppercase(), color = Naranja, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text(receta.nombre, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = VerdeOscuro)
                Spacer(Modifier.height(7.dp))
                Text("◷  ${receta.tiempo} de preparación", color = Gris, fontSize = 13.sp)
                Text(receta.descripcion, color = Texto, fontSize = 14.sp, modifier = Modifier.padding(vertical = 13.dp))

                Button(
                    onClick = cambiarFavorito,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (esFavorito) Naranja else Verde)
                ) {
                    Text(
                        if (esFavorito) "❤️  Quitar de favoritos" else "♡  Guardar en favoritos",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(25.dp))
                Text("Ingredientes", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = VerdeOscuro)
                Text("Todo lo que necesitas", color = Gris, fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))
            }
        }

        items(receta.ingredientes) { ingrediente ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("✓", color = Verde, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Spacer(Modifier.width(11.dp))
                Text(ingrediente, color = Texto, fontSize = 14.sp)
            }
        }

        item {
            Column(Modifier.padding(horizontal = 21.dp)) {
                Spacer(Modifier.height(25.dp))
                Text("Preparación", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = VerdeOscuro)
                Text("Sigue estos pasos", color = Gris, fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))
            }
        }

        items(receta.preparacion.size) { indice ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 21.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(Verde, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("${indice + 1}", color = Blanco, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    receta.preparacion[indice],
                    color = Texto,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 5.dp)
                )
            }
        }
    }
}

@Composable
fun PantallaFavoritos(
    favoritos: Set<String>,
    cambiarFavorito: (Receta) -> Unit,
    abrirReceta: (Receta) -> Unit
) {
    val recetasFavoritas = recetas.filter { favoritos.contains(it.id) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 22.dp)
    ) {
        item {
            LogoSavora()
            Spacer(Modifier.height(25.dp))
            EncabezadoSeccion("Mis favoritos ❤️", "Tus recetas guardadas en un solo lugar.")
            Spacer(Modifier.height(15.dp))

            if (recetasFavoritas.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Blanco)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(25.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("♡", fontSize = 60.sp, color = Naranja)
                        Text("Aún no tienes favoritos", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = VerdeOscuro)
                        Text(
                            "Guarda las recetas que más te gusten y aparecerán aquí.",
                            color = Gris,
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        items(recetasFavoritas) { receta ->
            TarjetaReceta(receta, true, { cambiarFavorito(receta) }, { abrirReceta(receta) })
        }
    }
}

data class VideoReceta(
    val titulo: String,
    val descripcion: String,
    val emoji: String,
    val busqueda: String
)

@Composable
fun PantallaVideos() {
    var videoSeleccionado by remember { mutableStateOf<VideoReceta?>(null) }
    var webView by remember { mutableStateOf<WebView?>(null) }

    BackHandler(enabled = videoSeleccionado != null) {
        if (webView?.canGoBack() == true) {
            webView?.goBack()
        } else {
            videoSeleccionado = null
            webView = null
        }
    }

    val videos = listOf(
        VideoReceta("Hotcakes esponjosos", "Aprende a preparar hotcakes para el desayuno.", "🥞", "como hacer hotcakes esponjosos"),
        VideoReceta("Huevos a la mexicana", "Un desayuno tradicional y fácil.", "🍳", "receta huevos a la mexicana"),
        VideoReceta("Tacos de pollo", "Prepara unos deliciosos tacos.", "🌮", "receta tacos de pollo faciles"),
        VideoReceta("Pasta cremosa", "Una receta sencilla de pasta.", "🍝", "como hacer pasta cremosa"),
        VideoReceta("Quesadillas", "Una cena rápida y fácil.", "🧀", "como preparar quesadillas"),
        VideoReceta("Ensalada de atún", "Una opción fresca para tus comidas.", "🥗", "como preparar ensalada de atun"),
        VideoReceta("Gelatina de fresa", "Prepara un postre delicioso.", "🍮", "como hacer gelatina de fresa"),
        VideoReceta("Fresas con crema", "Un postre fresco y dulce.", "🍓", "como hacer fresas con crema"),
        VideoReceta("Limonada natural", "Aprende a preparar limonada.", "🍋", "como hacer limonada natural"),
        VideoReceta("Agua de jamaica", "Una bebida fresca hecha en casa.", "🌺", "como hacer agua de jamaica"),
        VideoReceta("Sándwich", "Un snack práctico y delicioso.", "🥪", "como hacer un sandwich"),
        VideoReceta("Fruta picada", "Una combinación fresca de frutas.", "🍉", "como preparar fruta picada")
    )

    if (videoSeleccionado == null) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 22.dp)
        ) {
            item {
                LogoSavora()
                Spacer(Modifier.height(24.dp))
                EncabezadoSeccion("Videos de recetas 🎬", "Aprende nuevas recetas paso a paso.")
                Spacer(Modifier.height(17.dp))
                Box(
                    Modifier.fillMaxWidth()
                        .background(Verde, RoundedCornerShape(20.dp))
                        .padding(18.dp)
                ) {
                    Column {
                        Text("INSPÍRATE Y COCINA", color = Color(0xFFDCE8D8), fontSize = 10.sp, letterSpacing = 2.sp)
                        Text("Aprende algo delicioso hoy.", color = Blanco, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("Selecciona un video para verlo dentro de Savora.", color = Blanco.copy(alpha = 0.85f), fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(15.dp))
            }

            items(videos) { video ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp)
                        .clickable { videoSeleccionado = video },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Blanco),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        Modifier.padding(13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(83.dp).background(Crema, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(video.emoji, fontSize = 40.sp)
                        }
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Text(video.titulo, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Texto)
                            Spacer(Modifier.height(5.dp))
                            Text(video.descripcion, fontSize = 11.sp, color = Gris)
                            Spacer(Modifier.height(7.dp))
                            Text("▶ Ver video", color = Verde, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    } else {
        Column(Modifier.fillMaxSize().background(Fondo)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 15.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "← Regresar",
                    color = Verde,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            videoSeleccionado = null
                            webView = null
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }

            Text(
                videoSeleccionado!!.titulo,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = VerdeOscuro
            )

            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    WebView(context).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = true
                        webViewClient = WebViewClient()
                        webChromeClient = WebChromeClient()

                        val url = "https://m.youtube.com/results?search_query=" +
                                Uri.encode(videoSeleccionado!!.busqueda)

                        loadUrl(url)
                        webView = this
                    }
                },
                update = { vista ->
                    webView = vista
                }
            )
        }
    }
}

@Composable
fun PerfilContenido(
    nombre: String,
    correo: String,
    cerrarSesion: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(15.dp))
        LogoSavora()
        Spacer(Modifier.height(35.dp))

        Box(
            Modifier.size(115.dp).background(VerdeClaro, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("👤", fontSize = 65.sp)
        }

        Spacer(Modifier.height(15.dp))
        Text("Mi perfil", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = VerdeOscuro)
        Text("Tu espacio personal en Savora", color = Gris, fontSize = 13.sp)

        Spacer(Modifier.height(28.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Blanco),
            elevation = CardDefaults.cardElevation(3.dp)
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("INFORMACIÓN DE CUENTA", color = Naranja, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.height(17.dp))
                Text("Nombre", color = Gris, fontSize = 12.sp)
                Text(nombre, color = Texto, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(17.dp))
                HorizontalDivider(color = Fondo)
                Spacer(Modifier.height(17.dp))
                Text("Correo electrónico", color = Gris, fontSize = 12.sp)
                Text(correo, color = Texto, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(28.dp))

        Button(
            onClick = cerrarSesion,
            colors = ButtonDefaults.buttonColors(containerColor = Naranja),
            modifier = Modifier.fillMaxWidth().height(53.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Cerrar sesión", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        Spacer(Modifier.height(20.dp))
        Text("SAVORA • COCINA CON AMOR", color = Gris, fontSize = 10.sp, letterSpacing = 2.sp)
    }
}
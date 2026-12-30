package net.adnan120hz.launcher

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen(
    apps: List<AppEntry>,
    iconStyle: IconStyle,
    rawIconStyle: IconStyle,
    glassEnabled: Boolean,
    perfTier: PerfTier,
    dockPackages: List<String>,
    ccStyle: CcStyle,
    hideSettingsInLibrary: Boolean,
    iconConfig: IconConfig,
    iconShape: IconShapeType,
    themeMode: ThemeMode,
    dockBlurDp: Float,
    dockBlurMax: Float,
    dockTintAlpha: Float,
    dockTintDark: Float,
    dynamicIslandUnlocked: Boolean,
    onIconStyleChange: (IconStyle) -> Unit,
    onIconShapeChange: (IconShapeType) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    iconVariant: IconVariant = IconVariant.LIGHT,
    iconTintArgb: Int = 0xFF0A84FF.toInt(),
    onIconVariantChange: (IconVariant) -> Unit = {},
    onIconTintChange: (Int) -> Unit = {},
    onDockBlurChange: (Float) -> Unit,
    onDockTintAlphaChange: (Float) -> Unit,
    onDockTintDarkChange: (Float) -> Unit,
    onResetDockGlass: () -> Unit,
    onGlassChange: (Boolean) -> Unit,
    onTierChange: (PerfTier) -> Unit,
    onDockChange: (List<String>) -> Unit,
    onResetDock: () -> Unit,
    onCcStyleChange: (CcStyle) -> Unit,
    onHideSettingsChange: (Boolean) -> Unit,
    onDynamicIslandUnlock: () -> Unit,
    animStyle: AnimStyle,
    onAnimStyleChange: (AnimStyle) -> Unit,
    updateVersion: String?,
    updateReleaseUrl: String,
    appVersion: String,
    updateChecksEnabled: Boolean,
    lastUpdateCheckMs: Long,
    onUpdateChecksChange: (Boolean) -> Unit,
    onCheckUpdatesNow: () -> Unit,
    lockEnabled: Boolean,
    lockPrefs: LockPrefs,
    lockGlassStyleIs26: Boolean,
    onLockEnabledChange: (Boolean) -> Unit,
    onLockPrefsChange: (LockPrefs) -> Unit,
    onLockNow: () -> Unit,
    islandScale: Float,
    islandWidthFactor: Float,
    islandOffsetXDp: Float,
    islandOffsetYDp: Float,
    onIslandGeometryChange: (Float, Float, Float, Float) -> Unit,
    onResetIslandGeometry: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var pickerSlot by remember { mutableStateOf<Int?>(null) }
    var permTick by remember { mutableIntStateOf(0) }
    val overlayGranted = remember(permTick) {
        Settings.canDrawOverlays(context)
    }
    val islandRunning = remember(permTick) { IslandState.running }

    // 0.7.0 app-UI surface rule: Cristal líquido ON -> frosted glass plates
    // over the wallpaper gradient; OFF -> flat solid iOS 18 settings.
    Box(modifier = Modifier.fillMaxSize()) {
        if (glassEnabled) {
            WallpaperBackground(Modifier.fillMaxSize())
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.18f))
            )
        }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (glassEnabled) Modifier
                else Modifier.background(Color(0xFFF2F2F7))
            )
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "‹ Volver",
                fontSize = 16.sp,
                color = Color(0xFF007AFF),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        if (pickerSlot != null) pickerSlot = null else onBack()
                    }
                    .padding(6.dp)
            )
            Spacer(modifier = Modifier.padding(horizontal = 6.dp))
            Text(
                text = if (pickerSlot != null) "Elegir aplicaciones del Dock"
                else "Ajustes de AURA OS",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            if (updateVersion != null) {
                Spacer(modifier = Modifier.size(8.dp))
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFFF3B30))
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // 0.8.0: the Isla dinámica gets its own page now (it was buried in
        // this card before); the main list only carries the doorway row.
        var showIslandPage by remember { mutableStateOf(false) }

        val slot = pickerSlot
        if (showIslandPage) {
            DynamicIslandScreen(
                unlocked = dynamicIslandUnlocked,
                onUnlock = onDynamicIslandUnlock,
                islandEnabled = remember(permTick) {
                    LauncherStore(context).islandEnabled
                },
                onIslandEnabledChange = { enabled ->
                    val s = LauncherStore(context)
                    s.islandEnabled = enabled
                    if (enabled) {
                        IslandService.start(context)
                    } else {
                        IslandService.stop(context)
                    }
                    permTick++
                },
                islandScale = islandScale,
                islandWidthFactor = islandWidthFactor,
                islandOffsetXDp = islandOffsetXDp,
                islandOffsetYDp = islandOffsetYDp,
                onIslandGeometryChange = onIslandGeometryChange,
                onResetIslandGeometry = onResetIslandGeometry,
                glassEnabled = glassEnabled,
                onBack = { showIslandPage = false }
            )
        } else if (slot != null) {
            Text(
                text = "Toca una aplicación para asignarla al espacio ${slot + 1}:",
                fontSize = 13.sp,
                color = Color(0xFF6E6E73)
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(apps) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                val updated = dockPackages.toMutableList()
                                while (updated.size < 4) updated.add("")
                                updated[slot] = app.packageName
                                onDockChange(updated.filter { it.isNotBlank() })
                                pickerSlot = null
                            }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIconImage(
                            app = app,
                            sizeDp = 40.dp,
                            cfg = iconConfig
                        )
                        Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                        Text(text = app.label, fontSize = 15.sp, color = Color.Black)
                    }
                }
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                if (updateVersion != null) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF007AFF))
                                .clickable {
                                    context.startActivity(
                                        Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse(updateReleaseUrl)
                                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White)
                            )
                            Spacer(modifier = Modifier.size(10.dp))
                            Text(
                                text = "La versión $updateVersion está disponible — " +
                                    "toca para actualizar",
                                fontSize = 14.sp,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            Text(text = "›", fontSize = 18.sp, color = Color.White)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
                item {
                    SettingsCard(glassEnabled) {
                    SectionTitle("Estilo de iconos")
                    IconStyle.entries.forEach { style ->
                        RadioRow(
                            label = style.label,
                            selected = rawIconStyle == style,
                            onClick = { onIconStyleChange(style) }
                        )
                    }
                    Text(
                        text = "Iconos rediseñados al estilo iOS para aplicaciones comunes. Las demás aplicaciones conservan sus iconos originales con un marco uniforme.",
                        fontSize = 12.sp,
                        color = Color(0xFF6E6E73)
                    )
                    if (!glassEnabled) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Nota: Cristal líquido está desactivado, por lo que se muestra el estilo sólido. Actívalo para habilitar los efectos de cristal.",
                            fontSize = 12.sp,
                            color = Color(0xFF6E6E73)
                        )
                    }
                    }
                    Spacer(modifier = Modifier.height(20.dp))

                    SettingsCard(glassEnabled) {
                    SectionTitle("Forma de los iconos")
                    IconShapeType.entries.forEach { shapeType ->
                        RadioRow(
                            label = shapeType.label,
                            selected = iconShape == shapeType,
                            onClick = { onIconShapeChange(shapeType) }
                        )
                    }
                    Text(
                        text = "Se aplica a todos los iconos: personalizados, originales y rediseñados.",
                        fontSize = 12.sp,
                        color = Color(0xFF6E6E73)
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    }
                    SettingsCard(glassEnabled) {
                    SectionTitle("Apariencia de los iconos")
                    IconVariant.entries.forEach { variant ->
                        RadioRow(
                            label = variant.label,
                            selected = iconVariant == variant,
                            onClick = { onIconVariantChange(variant) }
                        )
                    }
                    if (iconVariant == IconVariant.TINTED) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Color de los iconos:",
                            fontSize = 13.sp,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row {
                            ICON_TINT_SWATCHES.forEach { argb ->
                                Box(
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Color(argb))
                                        .border(
                                            if (iconTintArgb == argb) 2.5.dp
                                            else 1.dp,
                                            if (iconTintArgb == argb)
                                                Color(0xFF0A84FF)
                                            else Color.White.copy(alpha = 0.5f),
                                            RoundedCornerShape(50)
                                        )
                                        .clickable { onIconTintChange(argb) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Text(
                        text = "Penampilan ikon: Negro / plata usa una placa carbón con símbolos plateados, inspirada en el estilo monocromático de referencia. También puedes elegir las variantes de color, oscuras o translúcidas. Se aplica a los iconos del sistema y a los rediseñados. Las imágenes personalizadas conservan sus colores. \"Ikuti sistem\" La opción inferior controla la variante oscura automática.",
                        fontSize = 12.sp,
                        color = Color(0xFF6E6E73)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ThemeMode.entries.forEach { mode ->
                        RadioRow(
                            label = mode.label,
                            selected = themeMode == mode,
                            onClick = { onThemeModeChange(mode) }
                        )
                    }
                    Text(
                        text = "\"Ikuti sistem\" Sigue el tema claro u oscuro de Android. La variante oscura utiliza una paleta inspirada en iOS.",
                        fontSize = 12.sp,
                        color = Color(0xFF6E6E73)
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    }
                    SettingsCard(glassEnabled) {
                    SectionTitle("Cristal líquido")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Efectos de cristal en el Dock y otros elementos",
                            fontSize = 15.sp,
                            color = Color.Black,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = glassEnabled,
                            onCheckedChange = { onGlassChange(it) }
                        )
                    }
                    Text(
                        text = "Desactivado: estilo sólido y menor consumo de batería.",
                        fontSize = 12.sp,
                        color = Color(0xFF6E6E73)
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    }
                    SettingsCard(glassEnabled) {
                    SectionTitle("Animaciones de aplicaciones")
                    AnimStyle.entries.forEach { style ->
                        RadioRow(
                            label = style.label,
                            selected = animStyle == style,
                            onClick = { onAnimStyleChange(style) }
                        )
                    }
                    Text(
                        text = "Elige entre una apertura clásica o una animación fluida. Los efectos se reducen automáticamente en dispositivos con menor rendimiento para mantener la fluidez.",
                        fontSize = 12.sp,
                        color = Color(0xFF6E6E73)
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    }
                    SettingsCard(glassEnabled) {
                    SectionTitle("Cristal del Dock")
                    Text(
                        text = "Vista previa: mueve los controles para ajustar el Dock.",
                        fontSize = 12.sp,
                        color = Color(0xFF6E6E73)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    DockGlassPreview(
                        glassEnabled = glassEnabled,
                        perfTier = perfTier,
                        iconStyle = iconStyle,
                        iconDark = iconConfig.dark,
                        iconShape = iconShape,
                        blurDp = dockBlurDp,
                        tintAlpha = dockTintAlpha,
                        tintDark = dockTintDark,
                        iconVariant = iconVariant,
                        iconTintArgb = iconTintArgb
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SliderRow(
                        label = "Desenfoque del Dock",
                        valueText = "${dockBlurDp.toInt()}dp (maks tier ini ${dockBlurMax.toInt()}dp)",
                        value = dockBlurDp,
                        valueRange = 0f..dockBlurMax,
                        enabled = glassEnabled,
                        onValueChange = { onDockBlurChange(it) }
                    )
                    SliderRow(
                        label = "Intensidad del tono del cristal",
                        valueText = "${(dockTintAlpha * 100).toInt()}%",
                        value = dockTintAlpha,
                        valueRange = 0f..0.6f,
                        enabled = glassEnabled,
                        onValueChange = { onDockTintAlphaChange(it) }
                    )
                    SliderRow(
                        label = "Oscuridad del Dock",
                        valueText = "${(dockTintDark * 100).toInt()}%",
                        value = dockTintDark,
                        valueRange = 0f..1f,
                        enabled = glassEnabled,
                        onValueChange = { onDockTintDarkChange(it) }
                    )
                    Text(
                        text = "Ajusta el desenfoque y el tono del Dock para combinarlos con tu fondo. El límite depende del perfil de rendimiento.",
                        fontSize = 12.sp,
                        color = Color(0xFF6E6E73)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = { onResetDockGlass() }) {
                        Text("Restablecer el cristal del Dock")
                    }
                    Spacer(modifier = Modifier.height(20.dp))

                    }
                    SettingsCard(glassEnabled) {
                    SectionTitle("Rendimiento")
                    PerfTier.entries.forEach { tier ->
                        RadioRow(
                            label = "${tier.label} — radius blur ${tier.blurRadiusDp.toInt()}dp",
                            selected = perfTier == tier,
                            onClick = { onTierChange(tier) }
                        )
                    }
                    Text(
                        text = "El perfil básico reduce el desenfoque y las sombras para mejorar la fluidez.",
                        fontSize = 12.sp,
                        color = Color(0xFF6E6E73)
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    }
                    SettingsCard(glassEnabled) {
                    SectionTitle("Aplicaciones del Dock")
                    }
                }
                items(4) { slotIndex ->
                    SettingsCard(glassEnabled) {
                    val pkg = dockPackages.getOrNull(slotIndex)
                    val entry = remember(pkg, apps) {
                        pkg?.let {
                            apps.firstOrNull { a -> a.packageName == it }
                                ?: loadAppEntry(context, it)
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { pickerSlot = slotIndex }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (entry != null) {
                            AppIconImage(
                                app = entry,
                                sizeDp = 40.dp,
                                cfg = iconConfig
                            )
                            Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                            Text(
                                text = "Espacio ${slotIndex + 1}: ${entry.label}",
                                fontSize = 15.sp,
                                color = Color.Black,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Text(
                                text = "Espacio ${slotIndex + 1}: (vacío — toca para elegir)",
                                fontSize = 15.sp,
                                color = Color(0xFF6E6E73),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Text(text = "›", fontSize = 18.sp, color = Color(0xFF6E6E73))
                    }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(20.dp))

                    SettingsCard(glassEnabled) {
                    SectionTitle("Centro de control")
                    CcStyle.entries.forEach { style ->
                        RadioRow(
                            label = style.label,
                            selected = ccStyle == style,
                            onClick = { onCcStyleChange(style) }
                        )
                    }
                    Text(
                        text = if (!glassEnabled)
                            "Cristal líquido inactivo, jadi Centro de control otoinactivos pakai gaya iOS 18."
                        else
                            "Desliza desde el borde superior de la pantalla o usa el botón siguiente.",
                        fontSize = 12.sp,
                        color = Color(0xFF6E6E73)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = { onOpenControlCenter() }) {
                        Text("Buka Centro de control")
                    }
                    }
                    Spacer(modifier = Modifier.height(20.dp))

                    SettingsCard(glassEnabled) {
                    SectionTitle("Biblioteca de aplicaciones")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Sembunyikan Settings bawaan dari Biblioteca de aplicaciones",
                            fontSize = 15.sp,
                            color = Color.Black,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = hideSettingsInLibrary,
                            onCheckedChange = { onHideSettingsChange(it) }
                        )
                    }
                    Text(
                        text = "Cuma menyembunyikan ikon Settings bawaan HP dari daftar Biblioteca de aplicaciones (saat Centro de control launcher dipakai). Aplikasi Settings-nya sendiri tidak diutak-atik.",
                        fontSize = 12.sp,
                        color = Color(0xFF6E6E73)
                    )
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(20.dp))

                    SettingsCard(glassEnabled) {
                    SectionTitle("Isla dinámica")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showIslandPage = true }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Isla dinámica",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.Black
                            )
                            Text(
                                text = when {
                                    !dynamicIslandUnlocked ->
                                        "Bloqueada — abre esta sección para desbloquearla"
                                    !islandRunning ->
                                        "Desactivada — toca para configurar"
                                    else -> "Activa — toca para configurar y probar"
                                },
                                fontSize = 12.sp,
                                color = Color(0xFF6E6E73)
                            )
                        }
                        Text(
                            text = "›",
                            fontSize = 22.sp,
                            color = Color(0xFF6E6E73)
                        )
                    }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(20.dp))

                    SettingsCard(glassEnabled) {
                    SectionTitle("Actualizaciones")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Buscar actualizaciones automáticamente",
                            fontSize = 15.sp,
                            color = Color.Black,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = updateChecksEnabled,
                            onCheckedChange = { onUpdateChecksChange(it) }
                        )
                    }
                    Text(
                        text = "El launcher comprueba si hay una versión nueva en GitHub, como máximo una vez al día. Si existe, aparecerá un aviso aquí. Sin anuncios ni seguimiento.",
                        fontSize = 12.sp,
                        color = Color(0xFF6E6E73)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Versión instalada: $appVersion" +
                            if (updateVersion != null)
                                " — la versión $updateVersion está disponible arriba"
                            else "",
                        fontSize = 13.sp,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (lastUpdateCheckMs > 0L)
                            "Última comprobación: " + java.text.SimpleDateFormat(
                                "dd MMM yyyy, HH:mm",
                                java.util.Locale.getDefault()
                            ).format(java.util.Date(lastUpdateCheckMs))
                        else
                            "Última comprobación: nunca",
                        fontSize = 12.sp,
                        color = Color(0xFF6E6E73)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = { onCheckUpdatesNow() }) {
                        Text("Comprobar ahora")
                    }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(onClick = { onResetDock() }) {
                        Text("Restablecer el Dock")
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "AURA OS para Android — basado en un proyecto de Adnan.120hz",
                        fontSize = 12.sp,
                        color = Color(0xFF6E6E73)
                    )
                }
            }
        }
    }
    }
}

/** Frosted-glass group card (0.7.0): Cristal líquido ON -> translucent
 *  white plate with bright rim over the wallpaper gradient; OFF -> the
 *  classic solid white iOS 18 settings group. Text inside stays dark,
 *  readable on both. */
@Composable
internal fun SettingsCard(
    glass: Boolean,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (glass) Color.White.copy(alpha = 0.78f)
                else Color.White
            )
            .then(
                if (glass) {
                    Modifier.border(
                        1.dp, Color.White.copy(alpha = 0.55f), shape
                    )
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        content()
    }
}

@Composable
internal fun SectionTitle(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF6E6E73),
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun RadioRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
        Text(text = label, fontSize = 15.sp, color = Color.Black)
    }
}

/** Phase 4 — Lock screen settings: enable, permissions, live preview,
 *  and the full clock/glass customization. All changes persist through
 *  Home (LauncherStore) and preview live as the controls move. */
@Composable
private fun LockSettingsBlock(
    lockEnabled: Boolean,
    lockPrefs: LockPrefs,
    lockGlassStyleIs26: Boolean,
    onLockEnabledChange: (Boolean) -> Unit,
    onLockPrefsChange: (LockPrefs) -> Unit,
    onLockNow: () -> Unit
) {
    val context = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    val overlayGranted = remember(tick) { Settings.canDrawOverlays(context) }
    val serviceRunning = remember(tick) { LockScreenRuntime.serviceRunning }
    val notifGranted = remember(tick) {
        notificationListenerGranted(context)
    }
    val bioAvailable = remember(tick) { biometricAvailable(context) }

    SectionTitle("Pantalla de bloqueo iOS")
    Text(
        text = "Batas jujur Android: aplikasi pihak ketiga TIDAK bisa " +
            "mengganti lockscreen sistem. Layar ini adalah LAPISAN " +
            "TAMPILAN gaya iOS yang muncul SESUDAH kunci bawaan HP " +
            "(PIN/pola/sidik jari sistem) terbuka — kunci keamanan " +
            "Android kamu tetap yang utama dan tidak dilemahkan.",
        fontSize = 12.sp,
        color = Color(0xFF6E6E73)
    )
    Spacer(modifier = Modifier.height(12.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Activar pantalla de bloqueo iOS",
            fontSize = 15.sp,
            color = Color.Black,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = lockEnabled,
            onCheckedChange = { onLockEnabledChange(it); tick++ }
        )
    }
    Text(
        text = "Servicio: " + if (serviceRunning) "activo" else "inactivo" +
            " · Izin tampil di atas aplikasi lain: " +
            if (overlayGranted) "concedido ✓" else "no concedido",
        fontSize = 12.sp,
        color = Color(0xFF6E6E73)
    )
    Spacer(modifier = Modifier.height(8.dp))
    Row {
        if (!overlayGranted) {
            OutlinedButton(onClick = {
                context.startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:${context.packageName}")
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
                tick++
            }) {
                Text("Permitir superposición")
            }
            Spacer(modifier = Modifier.padding(horizontal = 6.dp))
        }
        OutlinedButton(onClick = { onLockNow() }) {
            Text("Bloquear ahora")
        }
        Spacer(modifier = Modifier.padding(horizontal = 6.dp))
        OutlinedButton(onClick = { tick++ }) {
            Text("Actualizar estado")
        }
    }
    Text(
        text = "Tanpa izin overlay, layar kunci tampil sebagai lapisan " +
            "di dalam launcher (tetap muncul sesudah layar inactivo & dibuka).",
        fontSize = 12.sp,
        color = Color(0xFF6E6E73)
    )
    Spacer(modifier = Modifier.height(12.dp))

    Text(
        text = "Notificaciones en la pantalla de bloqueo: " +
            if (notifGranted) "izin akses concedido ✓"
            else "izin akses no concedido",
        fontSize = 14.sp,
        color = Color.Black
    )
    if (!notifGranted) {
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = {
            context.startActivity(
                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            tick++
        }) {
            Text("Permitir acceso a notificaciones")
        }
    }
    Spacer(modifier = Modifier.height(16.dp))

    Text(
        text = "Vista previa en directo: los controles siguientes actualizan el reloj.",
        fontSize = 12.sp,
        color = Color(0xFF6E6E73)
    )
    Spacer(modifier = Modifier.height(8.dp))
    LockPreview(cfg = lockPrefs, glassStyleIs26 = lockGlassStyleIs26)
    Spacer(modifier = Modifier.height(16.dp))

    SliderRow(
        label = "Tamaño del reloj",
        valueText = "${(lockPrefs.clockScale * 100).toInt()}%",
        value = lockPrefs.clockScale,
        valueRange = 0.7f..1.4f,
        enabled = true,
        onValueChange = {
            onLockPrefsChange(lockPrefs.copy(clockScale = it))
        }
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Reloj extendido (más grande y ancho)",
            fontSize = 14.sp,
            color = Color.Black,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = lockPrefs.clockExtended,
            onCheckedChange = {
                onLockPrefsChange(lockPrefs.copy(clockExtended = it))
            }
        )
    }
    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = "Color del reloj",
        fontSize = 14.sp,
        color = Color.Black
    )
    Spacer(modifier = Modifier.height(8.dp))
    LockColorEditor(
        colorArgb = lockPrefs.clockColorArgb,
        onColorChange = {
            onLockPrefsChange(lockPrefs.copy(clockColorArgb = it))
        }
    )
    Spacer(modifier = Modifier.height(8.dp))

    SliderRow(
        label = "Grosor del reloj",
        valueText = "${lockPrefs.clockWeight}",
        value = lockPrefs.clockWeight.toFloat(),
        valueRange = 200f..900f,
        enabled = true,
        onValueChange = {
            val snapped = (it / 100).toInt() * 100
            onLockPrefsChange(lockPrefs.copy(clockWeight = snapped))
        }
    )
    SliderRow(
        label = "Desenfoque del fondo detrás del reloj",
        valueText = "${lockPrefs.wallpaperBlurDp.toInt()}dp (dibatasi tier performa)",
        value = lockPrefs.wallpaperBlurDp,
        valueRange = 0f..40f,
        enabled = true,
        onValueChange = {
            onLockPrefsChange(lockPrefs.copy(wallpaperBlurDp = it))
        }
    )
    SliderRow(
        label = "Intensitas Cristal líquido elemen kunci",
        valueText = "${(lockPrefs.glassIntensity * 100).toInt()}%",
        value = lockPrefs.glassIntensity,
        valueRange = 0f..1f,
        enabled = lockGlassStyleIs26,
        onValueChange = {
            onLockPrefsChange(lockPrefs.copy(glassIntensity = it))
        }
    )
    Text(
        text = if (lockGlassStyleIs26) {
            "Gaya elemen kunci mengikuti gaya global (iOS 26 Cristal líquido)."
        } else {
            "Gaya kunci sekarang solid ala iOS 18 (Cristal líquido inactivo atau gaya iOS 18 dipilih) — slider kaca nonactivo."
        },
        fontSize = 12.sp,
        color = Color(0xFF6E6E73)
    )
    Spacer(modifier = Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Desbloquear con huella o rostro",
            fontSize = 14.sp,
            color = Color.Black,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = lockPrefs.useBiometric,
            onCheckedChange = {
                onLockPrefsChange(lockPrefs.copy(useBiometric = it))
            }
        )
    }
    Text(
        text = if (bioAvailable) {
            "Desliza hacia arriba para usar la huella o el reconocimiento facial. Esto solo cierra la capa visual, no sustituye el bloqueo del sistema."
        } else {
            "No hay datos biométricos registrados; desliza hacia arriba para cerrar la capa visual."
        },
        fontSize = 12.sp,
        color = Color(0xFF6E6E73)
    )
}

/** Clock color picker: preset swatches + a simple HSV slider trio. */
@Composable
private fun LockColorEditor(
    colorArgb: Int,
    onColorChange: (Int) -> Unit
) {
    val swatches = listOf(
        "Blanco" to 0xFFFFFFFF.toInt(),
        "Negro" to 0xFF111111.toInt(),
        "Amarillo" to 0xFFFFD60A.toInt(),
        "Azul" to 0xFF0A84FF.toInt(),
        "Verde" to 0xFF30D158.toInt(),
        "Rosa" to 0xFFFF6482.toInt(),
        "Morado" to 0xFFBF5AF2.toInt()
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        swatches.forEach { (_, argb) ->
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(argb))
                    .border(
                        width = if (argb == colorArgb) 3.dp else 1.dp,
                        color = if (argb == colorArgb) {
                            Color(0xFF007AFF)
                        } else {
                            Color.Black.copy(alpha = 0.25f)
                        },
                        shape = RoundedCornerShape(50)
                    )
                    .clickable { onColorChange(argb) }
            )
        }
    }
    Spacer(modifier = Modifier.height(10.dp))

    val baseHsv = remember(colorArgb) {
        FloatArray(3).also {
            android.graphics.Color.colorToHSV(colorArgb, it)
        }
    }
    var hue by remember(colorArgb) { mutableStateOf(baseHsv[0]) }
    var sat by remember(colorArgb) { mutableStateOf(baseHsv[1]) }
    var value by remember(colorArgb) { mutableStateOf(baseHsv[2]) }
    fun applyHsv() {
        onColorChange(
            android.graphics.Color.HSVToColor(
                floatArrayOf(hue, sat, value)
            )
        )
    }
    SliderRow(
        label = "Hue",
        valueText = "${hue.toInt()}°",
        value = hue,
        valueRange = 0f..360f,
        enabled = true,
        onValueChange = { hue = it; applyHsv() }
    )
    SliderRow(
        label = "Saturación",
        valueText = "${(sat * 100).toInt()}%",
        value = sat,
        valueRange = 0f..1f,
        enabled = true,
        onValueChange = { sat = it; applyHsv() }
    )
    SliderRow(
        label = "Brillo",
        valueText = "${(value * 100).toInt()}%",
        value = value,
        valueRange = 0f..1f,
        enabled = true,
        onValueChange = { value = it; applyHsv() }
    )
}

@Composable
internal fun SliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    enabled: Boolean,
    onValueChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color.Black,
            modifier = Modifier.weight(1f)
        )
        Text(text = valueText, fontSize = 12.sp, color = Color(0xFF6E6E73))
    }
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth()
    )
}

/** Live dock preview: the real glass renderer driven by the slider
 *  values, so the user sees the dock change while dragging. */
@Composable
private fun DockGlassPreview(
    glassEnabled: Boolean,
    perfTier: PerfTier,
    iconStyle: IconStyle,
    iconDark: Boolean,
    iconShape: IconShapeType,
    blurDp: Float,
    tintAlpha: Float,
    tintDark: Float,
    iconVariant: IconVariant = IconVariant.LIGHT,
    iconTintArgb: Int = 0xFF0A84FF.toInt()
) {
    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp)
            .clip(shape)
    ) {
        GlassBackground(
            shape = shape,
            glassEnabled = glassEnabled,
            tier = perfTier,
            screenHeight = 300.dp,
            bottomInset = 0.dp,
            modifier = Modifier.matchParentSize(),
            blurRadiusDp = blurDp,
            tintAlpha = tintAlpha,
            tintDarkness = tintDark
        )
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 30.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                IconKind.PHONE,
                IconKind.MESSAGES,
                IconKind.CAMERA,
                IconKind.GALLERY
            ).forEach { kind ->
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(6.dp, iconShape.shape())
                        .clip(iconShape.shape())
                ) {
                    PackIcon(
                        kind = kind,
                        style = iconStyle,
                        dark = iconDark,
                        modifier = Modifier.matchParentSize(),
                        variant = iconVariant,
                        tintArgb = iconTintArgb
                    )
                }
            }
        }
    }
}

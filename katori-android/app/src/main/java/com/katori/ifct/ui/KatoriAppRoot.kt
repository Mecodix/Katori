package com.katori.ifct.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.snap
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.katori.ifct.model.FoodItem
import com.katori.ifct.model.IfctMath
import com.katori.ifct.ui.theme.DotGridBackground
import com.katori.ifct.ui.theme.FoodMetaText
import com.katori.ifct.ui.theme.KatoriChip
import com.katori.ifct.ui.theme.KatoriEasing
import com.katori.ifct.ui.theme.KatoriEmblem
import com.katori.ifct.ui.theme.KatoriFonts
import com.katori.ifct.ui.theme.KatoriTheme
import com.katori.ifct.ui.theme.LocalKatoriPalette
import com.katori.ifct.ui.theme.TopScrollFade
import java.util.Locale
import kotlin.math.roundToInt
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

@Composable
fun KatoriAppRoot(
    vm: KatoriViewModel,
    onThemeModeChanged: (String) -> Unit
) {
    val ui by vm.ui.collectAsState()
    val snackState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current

    var lastSubRoute by remember { mutableStateOf(SubRoute.THALI_DETAIL) }
    var showManualBarcodeDialog by remember { mutableStateOf(false) }
    var showBarcodeScanner by remember { mutableStateOf(false) }
    val launchBarcodeScan: () -> Unit = {
        focusManager.clearFocus()
        showBarcodeScanner = true
    }
    LaunchedEffect(ui.subRoute) {
        if (ui.subRoute != SubRoute.NONE) lastSubRoute = ui.subRoute
    }

    LaunchedEffect(ui.themeMode) {
        onThemeModeChanged(ui.themeMode)
    }

    LaunchedEffect(ui.snackMessage, ui.snackHasUndo) {
        ui.snackMessage?.let { msg ->
            val res = snackState.showSnackbar(
                message = msg,
                actionLabel = if (ui.snackHasUndo) "Undo" else null,
                duration = SnackbarDuration.Short
            )
            if (res == SnackbarResult.ActionPerformed && ui.snackHasUndo) {
                vm.undoRemoveFromThali()
            } else {
                vm.consumeSnack()
            }
        }
    }

    val canNavigateBack = showBarcodeScanner || ui.searchExpanded || ui.showAppearanceSheet || ui.subRoute != SubRoute.NONE || ui.activeTab != KatoriTab.THALI
    BackHandler(enabled = canNavigateBack) {
        focusManager.clearFocus()
        if (showBarcodeScanner) {
            showBarcodeScanner = false
        } else {
            vm.navigateBack()
        }
    }

    KatoriTheme(mode = ui.themeMode, accent = ui.spiceAccent) {
        val p = LocalKatoriPalette.current
        DotGridBackground {
            if (ui.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        KatoriEmblem()
                        CircularProgressIndicator(color = p.acc, strokeWidth = 2.5.dp, modifier = Modifier.size(26.dp))
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    val bgScale: Float by animateFloatAsState(
                        targetValue = if (ui.subRoute != SubRoute.NONE) 0.96f else 1f,
                        animationSpec = tween(320, easing = KatoriEasing),
                        label = "rootParallaxScale"
                    )
                    val bgAlpha: Float by animateFloatAsState(
                        targetValue = if (ui.subRoute != SubRoute.NONE) 0.52f else 1f,
                        animationSpec = tween(300, easing = KatoriEasing),
                        label = "rootParallaxAlpha"
                    )
                    val bgShiftX: Float by animateFloatAsState(
                        targetValue = if (ui.subRoute != SubRoute.NONE) -42f else 0f,
                        animationSpec = tween(320, easing = KatoriEasing),
                        label = "rootParallaxShift"
                    )
                    // LAYER 0: Root Tabs with Scoped Per-Tab Headers (zero clutter!)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = bgScale
                                scaleY = bgScale
                                alpha = bgAlpha
                                translationX = bgShiftX
                            }
                    ) {
                        // Zero-Flicker GPU-Accelerated Root Tabs:
                        // All 3 tabs stay composed full-screen (each owns its own header -> ZERO vertical layout jump!)
                        // Active tab glides in on GPU graphicsLayer (alpha + subtle scale) above the previous tab (ZERO flash!)
                        val bp = PaddingValues(bottom = 0.dp)
                        val logActive = ui.activeTab == KatoriTab.THALI
                        val exploreActive = ui.activeTab == KatoriTab.EXPLORE
                        val moreActive = ui.activeTab == KatoriTab.MORE

                        val isSubOpen = ui.subRoute != SubRoute.NONE
                        val activeTabIdx = when (ui.activeTab) {
                            KatoriTab.THALI -> 0
                            KatoriTab.EXPLORE -> 1
                            KatoriTab.MORE -> 2
                        }
                        val slidePx = with(LocalDensity.current) { 44.dp.toPx() }
                        val tabAlphaSpec = if (isSubOpen) snap<Float>() else tween<Float>(240, easing = KatoriEasing)
                        val tabSpringSpec = if (isSubOpen) snap<Float>() else spring<Float>(dampingRatio = 0.86f, stiffness = 360f)

                        val logAlpha by animateFloatAsState(if (logActive) 1f else 0f, tabAlphaSpec, label = "tabAlphaLog")
                        val logScale by animateFloatAsState(if (logActive) 1f else 0.972f, tabSpringSpec, label = "tabScaleLog")
                        val logTx by animateFloatAsState(if (logActive) 0f else -slidePx * 0.75f, tabSpringSpec, label = "tabTxLog")

                        val expAlpha by animateFloatAsState(if (exploreActive) 1f else 0f, tabAlphaSpec, label = "tabAlphaExp")
                        val expScale by animateFloatAsState(if (exploreActive) 1f else 0.972f, tabSpringSpec, label = "tabScaleExp")
                        val expTx by animateFloatAsState(
                            when {
                                exploreActive -> 0f
                                activeTabIdx < 1 -> slidePx
                                else -> -slidePx * 0.75f
                            },
                            tabSpringSpec,
                            label = "tabTxExp"
                        )

                        val moreAlpha by animateFloatAsState(if (moreActive) 1f else 0f, tabAlphaSpec, label = "tabAlphaMore")
                        val moreScale by animateFloatAsState(if (moreActive) 1f else 0.972f, tabSpringSpec, label = "tabScaleMore")
                        val moreTx by animateFloatAsState(if (moreActive) 0f else slidePx, tabSpringSpec, label = "tabTxMore")

                        Box(modifier = Modifier.fillMaxSize()) {
                            // Tab 0: Log (owns LogDateHeaderBar -> zero jump!)
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .zIndex(if (logActive) 2f else 0f)
                                    .graphicsLayer {
                                        alpha = logAlpha
                                        scaleX = logScale
                                        scaleY = logScale
                                        translationX = logTx
                                    }
                                    .background(p.bg)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {}
                            ) {
                                LogDateHeaderBar(ui = ui, vm = vm)
                                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                    ThaliHomeScreen(ui, vm, bp)
                                }
                            }

                            // Tab 1: Explore (owns ExploreSearchTriggerBar -> zero jump!)
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .zIndex(if (exploreActive) 2f else 0f)
                                    .graphicsLayer {
                                        alpha = expAlpha
                                        scaleX = expScale
                                        scaleY = expScale
                                        translationX = expTx
                                    }
                                    .background(p.bg)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {}
                            ) {
                                ExploreSearchTriggerBar(ui = ui, vm = vm, onScanBarcode = launchBarcodeScan)
                                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                    ExploreScreen(ui, vm, bp)
                                }
                            }

                            // Tab 2: More (full-screen native hub -> zero jump!)
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .zIndex(if (moreActive) 2f else 0f)
                                    .graphicsLayer {
                                        alpha = moreAlpha
                                        scaleX = moreScale
                                        scaleY = moreScale
                                        translationX = moreTx
                                    }
                                    .background(p.bg)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {}
                            ) {
                                MoreHubScreen(ui, vm, bp)
                            }
                        }

                        // Smooth Spotlight-style Search Overlay with Critically-Damped Spring Physics
                        val searchOverlayVisible = ui.searchExpanded && ui.subRoute == SubRoute.NONE
                        androidx.compose.animation.AnimatedVisibility(
                            visible = searchOverlayVisible,
                            enter = fadeIn(tween(220, easing = KatoriEasing)),
                            exit = fadeOut(tween(180, easing = KatoriEasing)),
                            modifier = Modifier.fillMaxSize().zIndex(9f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.56f))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        focusManager.clearFocus()
                                        vm.setSearchExpanded(false)
                                    }
                            )
                        }

                        androidx.compose.animation.AnimatedVisibility(
                            visible = searchOverlayVisible,
                            enter = fadeIn(tween(190, easing = KatoriEasing)) +
                                slideInVertically(spring(dampingRatio = 0.84f, stiffness = 420f)) { -40 } +
                                scaleIn(initialScale = 0.96f, animationSpec = spring(dampingRatio = 0.84f, stiffness = 420f)),
                            exit = fadeOut(tween(150, easing = KatoriEasing)) +
                                slideOutVertically(tween(170, easing = KatoriEasing)) { -28 } +
                                scaleOut(targetScale = 0.97f, animationSpec = tween(150)),
                            modifier = Modifier.fillMaxWidth().zIndex(10f)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ActiveSearchOverlayBar(ui = ui, vm = vm, onScanBarcode = launchBarcodeScan)
                                FloatingSearchDropdown(ui = ui, vm = vm)
                            }
                        }
                    }

                    // Bottom soft gradient fade + Sleek Micro-Animated Floating Dock
                    androidx.compose.animation.AnimatedVisibility(
                        visible = ui.subRoute == SubRoute.NONE && !ui.searchExpanded,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(140)),
                        modifier = Modifier.align(Alignment.BottomCenter).zIndex(5f)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, p.bg.copy(alpha = 0.88f), p.bg)
                                    )
                                )
                                .navigationBarsPadding()
                                .padding(horizontal = 32.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            RefinedNavDock(
                                activeTab = ui.activeTab,
                                onSelect = { tab ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    focusManager.clearFocus()
                                    vm.selectTab(tab)
                                }
                            )
                        }
                    }

                    // LAYER 1: Full-Screen Sub-Routes sliding smoothly in & back over Layer 0 (consumes all touches!)
                    androidx.compose.animation.AnimatedVisibility(
                        visible = ui.subRoute != SubRoute.NONE,
                        enter = slideInHorizontally(spring(dampingRatio = 0.88f, stiffness = 360f)) { it } + fadeIn(tween(200, easing = KatoriEasing)),
                        exit = slideOutHorizontally(tween(250, easing = KatoriEasing)) { it } + fadeOut(tween(180, easing = KatoriEasing)),
                        modifier = Modifier.fillMaxSize().zIndex(15f)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(p.bg)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {}
                        ) {
                            val routeToRender = if (ui.subRoute != SubRoute.NONE) ui.subRoute else lastSubRoute
                            when (routeToRender) {
                                SubRoute.THALI_DETAIL -> ThaliDetailScreen(ui, vm)
                                SubRoute.LEADERBOARD -> LeaderboardScreen(ui, vm)
                                SubRoute.CUSTOM -> CustomFoodsScreen(ui, vm)
                                SubRoute.PROFILE -> ProfileAndDataScreen(ui, vm)
                                SubRoute.TRENDS -> TrendsScreen(ui, vm)
                                SubRoute.RECIPES -> RecipeBuilderScreen(ui, vm)
                                SubRoute.NONE -> Unit
                            }
                        }
                    }

                    SnackbarHost(
                        hostState = snackState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = if (ui.subRoute == SubRoute.NONE) 80.dp else 16.dp, start = 16.dp, end = 16.dp)
                            .zIndex(25f),
                        snackbar = { data ->
                            val capsuleShape = RoundedCornerShape(22.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .shadow(
                                        elevation = 6.dp,
                                        shape = capsuleShape,
                                        ambientColor = Color.Black.copy(alpha = 0.45f),
                                        spotColor = Color.Black.copy(alpha = 0.45f)
                                    )
                                    .clip(capsuleShape)
                                    .background(Color(0xFF1E1D1B))
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = p.acc,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = data.visuals.message,
                                    fontFamily = KatoriFonts.Manrope,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                    color = Color(0xFFF5F2EB),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                data.visuals.actionLabel?.let { label ->
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = label,
                                        fontFamily = KatoriFonts.Manrope,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = p.acc,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { data.performAction() }
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    )
                }

                AnimatedVisibility(
                    visible = showBarcodeScanner,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(150))
                ) {
                    KatoriBarcodeScannerOverlay(
                        onClose = { showBarcodeScanner = false },
                        onManualEntry = {
                            showBarcodeScanner = false
                            showManualBarcodeDialog = true
                        },
                        onBarcodeScanned = { code ->
                            showBarcodeScanner = false
                            vm.lookupBarcodeAndOpen(code)
                        }
                    )
                }

                if (ui.showAppearanceSheet) {
                    AppearanceDialog(
                        themeMode = ui.themeMode,
                        spiceAccent = ui.spiceAccent,
                        onThemeChange = { vm.setThemeMode(it) },
                        onAccentChange = { vm.setSpiceAccent(it) },
                        onDismiss = { vm.toggleAppearanceSheet(false) }
                    )
                }

                if (showManualBarcodeDialog) {
                    var codeInput by remember { mutableStateOf("") }
                    AlertDialog(
                        onDismissRequest = { showManualBarcodeDialog = false },
                        containerColor = p.tonal1,
                        titleContentColor = p.ink,
                        title = {
                            Text("Enter Barcode", fontFamily = KatoriFonts.Signature, fontWeight = FontWeight.SemiBold, fontSize = 20.sp)
                        },
                        text = {
                            OutlinedTextField(
                                value = codeInput,
                                onValueChange = { codeInput = it.filter { ch -> ch.isDigit() }.take(18) },
                                label = { Text("EAN / UPC barcode number", fontFamily = KatoriFonts.Manrope) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        confirmButton = {
                            TextButton(
                                enabled = codeInput.length >= 6,
                                onClick = {
                                    showManualBarcodeDialog = false
                                    vm.lookupBarcodeAndOpen(codeInput)
                                }
                            ) {
                                Text("Look up", fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Bold, color = if (codeInput.length >= 6) p.acc else p.inkDim)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showManualBarcodeDialog = false }) {
                                Text("Cancel", fontFamily = KatoriFonts.Manrope, color = p.inkSub)
                            }
                        }
                    )
                }
            }
        }
    }
}

/** Log Tab Header: Clean, minimal right-aligned < Today > date switcher (no search bar clutter). */
@Composable
private fun LogDateHeaderBar(ui: KatoriUiState, vm: KatoriViewModel) {
    val p = LocalKatoriPalette.current
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "DAILY INTAKE",
            fontFamily = KatoriFonts.Manrope,
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp,
            letterSpacing = 1.4.sp,
            color = p.inkDim
        )
        Row(
            modifier = Modifier
                .height(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(p.tonal1)
                .border(0.75.dp, p.hairline, RoundedCornerShape(10.dp))
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        focusManager.clearFocus()
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        vm.stepDate(-1L)
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.ChevronLeft, "Previous day", tint = p.inkSub, modifier = Modifier.size(18.dp))
            }
            Text(
                text = ui.selectedDateLabel,
                fontFamily = KatoriFonts.Manrope,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                color = if (ui.selectedDateLabel == "Today") p.ink else p.acc,
                maxLines = 1,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable {
                        focusManager.clearFocus()
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        vm.jumpToToday()
                    }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        focusManager.clearFocus()
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        vm.stepDate(1L)
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.ChevronRight, "Next day", tint = p.inkSub, modifier = Modifier.size(18.dp))
            }
        }
    }
}

/** Explore Tab Header: Clean full-width Search trigger bar (no < Today > clutter). */
@Composable
private fun ExploreSearchTriggerBar(ui: KatoriUiState, vm: KatoriViewModel, onScanBarcode: () -> Unit) {
    val p = LocalKatoriPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(50))
                .background(p.tonal1)
                .border(1.dp, p.hairline, RoundedCornerShape(50))
                .clickable { vm.setSearchExpanded(true) }
                .padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Search, "Search", tint = p.inkSub, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                text = if (ui.searchQuery.isNotEmpty()) ui.searchQuery else "Search foods or recipes…",
                fontFamily = KatoriFonts.Manrope,
                fontWeight = if (ui.searchQuery.isNotEmpty()) FontWeight.Medium else FontWeight.Normal,
                fontSize = 14.sp,
                color = if (ui.searchQuery.isNotEmpty()) p.ink else p.inkSub,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(enabled = !ui.isLookingUpBarcode) { onScanBarcode() },
                contentAlignment = Alignment.Center
            ) {
                if (ui.isLookingUpBarcode) {
                    CircularProgressIndicator(color = p.acc, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                } else {
                    Icon(Icons.Rounded.QrCodeScanner, "Scan barcode", tint = p.acc, modifier = Modifier.size(19.dp))
                }
            }
        }
    }
}

/** Active Spotlight Search Input Bar shown inside the smooth search overlay. */
@Composable
private fun ActiveSearchOverlayBar(ui: KatoriUiState, vm: KatoriViewModel, onScanBarcode: () -> Unit) {
    val p = LocalKatoriPalette.current
    val focusManager = LocalFocusManager.current
    val searchFocusRequester = remember { FocusRequester() }
    var showDietMenu by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        try { searchFocusRequester.requestFocus() } catch (_: Exception) {}
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(50))
                .background(p.tonal1)
                .border(1.dp, p.acc.copy(alpha = 0.85f), RoundedCornerShape(50))
                .padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Search, "Search", tint = p.acc, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (ui.searchQuery.isEmpty()) {
                    Text(
                        text = "Search foods or recipes…",
                        fontFamily = KatoriFonts.Manrope,
                        fontSize = 14.sp,
                        color = p.inkDim,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = ui.searchQuery,
                    onValueChange = { vm.setSearchQuery(it) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus(); vm.retryOnlineSearch() }),
                    cursorBrush = SolidColor(p.acc),
                    textStyle = TextStyle(
                        fontFamily = KatoriFonts.Manrope,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = p.ink
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(searchFocusRequester)
                )
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(enabled = !ui.isLookingUpBarcode) { onScanBarcode() },
                contentAlignment = Alignment.Center
            ) {
                if (ui.isLookingUpBarcode) {
                    CircularProgressIndicator(color = p.acc, strokeWidth = 2.dp, modifier = Modifier.size(15.dp))
                } else {
                    Icon(Icons.Rounded.QrCodeScanner, "Scan barcode", tint = p.acc, modifier = Modifier.size(18.dp))
                }
            }
            if (ui.searchSource != "packaged" && ui.searchSource != "supplements") {
                Box {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable { showDietMenu = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Diet filter",
                            tint = if (ui.searchDietFilter != "all") p.acc else p.inkDim,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = showDietMenu,
                        onDismissRequest = { showDietMenu = false },
                        containerColor = if (p.isDark) Color(0xFF1E1D1B) else p.tonal1,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        listOf("all" to "All Diets", "veg" to "Veg", "egg" to "Egg", "fish" to "Fish", "nonveg" to "Meat").forEach { (d, label) ->
                            val selected = ui.searchDietFilter == d
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = label,
                                        fontFamily = KatoriFonts.Manrope,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 14.sp,
                                        color = if (selected) p.acc else p.ink
                                    )
                                },
                                trailingIcon = if (selected) {
                                    { Icon(Icons.Rounded.Check, null, tint = p.acc, modifier = Modifier.size(16.dp)) }
                                } else null,
                                onClick = {
                                    vm.setSearchDietFilter(d)
                                    showDietMenu = false
                                }
                            )
                        }
                    }
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = ui.searchQuery.isNotEmpty(),
                enter = fadeIn(tween(180, easing = KatoriEasing)) + expandHorizontally(tween(200, easing = KatoriEasing)) + scaleIn(initialScale = 0.72f, animationSpec = tween(200, easing = KatoriEasing)),
                exit = fadeOut(tween(130)) + shrinkHorizontally(tween(180, easing = KatoriEasing)) + scaleOut(targetScale = 0.72f, animationSpec = tween(150))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable { vm.setSearchQuery("") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Close, "Clear", tint = p.inkSub, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }
    }
}

/**
 * Sleek Floating Rounded Search Dropdown — zero extra inner border below filter strip;
 * rows scroll cleanly flush into the rounded edges!
 */
@Composable
private fun FloatingSearchDropdown(ui: KatoriUiState, vm: KatoriViewModel) {
    val p = LocalKatoriPalette.current
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current

    val isLiveSource = ui.searchSource == "packaged" || ui.searchSource == "supplements"

    val localResults: List<FoodItem> = remember(ui.searchQuery, ui.searchDietFilter, ui.allFoods, ui.customFoods, ui.indbRecipes, ui.usdaFoods, ui.searchSource) {
        if (isLiveSource) emptyList()
        else {
            val seq = if (ui.searchSource == "all") {
                sequence {
                    yieldAll(ui.customFoods)
                    yieldAll(ui.allFoods)
                    yieldAll(ui.indbRecipes)
                    yieldAll(ui.usdaFoods)
                }.distinctBy { it.code }
            } else {
                when (ui.searchSource) {
                    "custom" -> ui.customFoods.asSequence()
                    "recipes" -> ui.indbRecipes.asSequence()
                    "usda" -> ui.usdaFoods.asSequence()
                    else -> ui.allFoods.asSequence()
                }
            }.filter { IfctMath.matchesDietFilter(it.tags, ui.searchDietFilter) }

            IfctMath.rankFoodsByQuery(seq, ui.searchQuery, limit = 45)
        }
    }

    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .heightIn(max = 480.dp)
            .shadow(16.dp, shape, ambientColor = Color.Black.copy(alpha = 0.45f))
            .clip(shape)
            .background(p.tonal1)
            .border(0.75.dp, p.hairline, shape)
            .animateContentSize(animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f))
            .clickable(enabled = false) {}
    ) {
        // Horizontal 5-Source Switcher: IFCT | Recipes | USDA | Supplements | Packaged
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            listOf(
                "all" to "All",
                "offline" to "IFCT",
                "recipes" to "Recipes",
                "usda" to "USDA",
                "supplements" to "Supplements",
                "packaged" to "Packaged",
                "custom" to "Custom"
            ).forEach { (src, label) ->
                val active = ui.searchSource == src
                KatoriChip(
                    active = active,
                    onClick = { vm.setSearchSource(src) },
                    modifier = Modifier.height(30.dp)
                ) {
                    Text(
                        text = label,
                        fontFamily = KatoriFonts.Manrope,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = if (active) p.accInk else p.inkSub,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 11.dp)
                    )
                }
            }
        }

        when {
            isLiveSource && ui.searchQuery.trim().length < 2 -> {
                Text(
                    text = if (ui.searchSource == "supplements") {
                        "Type 2+ letters to search 200k+ NIH supplements (Centrum, Vitamin D3, Omega-3, Whey)…"
                    } else {
                        "Type 2+ letters to search Amul, MuscleBlaze, Pintola, Quaker…"
                    },
                    fontFamily = KatoriFonts.Manrope,
                    fontSize = 13.5.sp,
                    color = p.inkSub,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp)
                )
            }
            isLiveSource && ui.isSearchingOnline -> {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(color = p.acc, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (ui.searchSource == "supplements") "Searching NIH Supplements…" else "Searching Packaged Foods…",
                        fontFamily = KatoriFonts.Manrope,
                        fontSize = 13.5.sp,
                        color = p.inkSub
                    )
                }
            }
            isLiveSource && ui.onlineError != null -> {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ui.onlineError,
                        fontFamily = KatoriFonts.Manrope,
                        fontSize = 13.5.sp,
                        color = p.danger,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    KatoriChip(active = true, onClick = { vm.retryOnlineSearch() }, modifier = Modifier.height(30.dp)) {
                        Text("Retry", fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = p.accInk, modifier = Modifier.padding(horizontal = 11.dp))
                    }
                }
            }
            ui.searchSource == "supplements" -> {
                if (ui.dsldResults.isEmpty()) {
                    Text(
                        text = "No matching supplements found.",
                        fontFamily = KatoriFonts.Manrope,
                        fontSize = 14.sp,
                        color = p.inkDim,
                        modifier = Modifier.padding(20.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        itemsIndexed(ui.dsldResults, key = { _, hit -> "dsld_${hit.id}" }) { idx, hit ->
                            val isBusy = ui.loadingDsldId == hit.id
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !isBusy) {
                                            focusManager.clearFocus()
                                            vm.openDsldInExplore(hit)
                                        }
                                        .padding(horizontal = 14.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                        Text(
                                            text = hit.name,
                                            fontFamily = KatoriFonts.Manrope,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            lineHeight = 18.sp,
                                            color = p.ink,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            DatabaseSourceBadge("NIH DSLD")
                                            FoodMetaText(items = listOf(hit.brand, hit.form))
                                        }
                                    }
                                    KatoriChip(
                                        active = true,
                                        onClick = {
                                            if (!isBusy) {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                vm.addDsldToThali(hit)
                                            }
                                        },
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        if (isBusy) {
                                            CircularProgressIndicator(color = p.accInk, strokeWidth = 2.dp, modifier = Modifier.padding(horizontal = 12.dp).size(13.dp))
                                        } else {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Rounded.Add, null, tint = p.accInk, modifier = Modifier.size(13.dp))
                                                Spacer(Modifier.width(2.dp))
                                                Text("1 tab", fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = p.accInk)
                                            }
                                        }
                                    }
                                }
                                if (idx < ui.dsldResults.lastIndex) {
                                    HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), thickness = 0.6.dp, color = p.sep)
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                val activeList = if (ui.searchSource == "packaged") ui.onlineResults else localResults
                val showLiveInAll = ui.searchSource == "all" && ui.searchQuery.trim().length >= 3
                val livePackagedInAll = if (showLiveInAll) ui.onlineResults.take(8) else emptyList()
                val liveSuppsInAll = if (showLiveInAll) ui.dsldResults.take(6) else emptyList()
                val hasAnything = activeList.isNotEmpty() || livePackagedInAll.isNotEmpty() || liveSuppsInAll.isNotEmpty()
                if (!hasAnything && showLiveInAll && ui.isSearchingOnline) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(color = p.acc, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Searching online databases…", fontFamily = KatoriFonts.Manrope, fontSize = 13.5.sp, color = p.inkSub)
                    }
                } else if (!hasAnything) {
                    Text(
                        text = "No matching foods found.",
                        fontFamily = KatoriFonts.Manrope,
                        fontSize = 14.sp,
                        color = p.inkDim,
                        modifier = Modifier.padding(20.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        itemsIndexed(activeList, key = { _, f -> "srch_${ui.searchSource}_${f.code}" }) { idx, food ->
                            val kcal = (IfctMath.effectiveEnergyKjPer100(food) / 4.184).roundToInt()
                            val prot = String.format(Locale.US, "%.1f", food.values["protcnt"] ?: 0.0)
                            val servG = IfctMath.realisticServingGrams(food)

                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            focusManager.clearFocus()
                                            if (ui.searchSource != "packaged") vm.openFoodInExplore(food.code)
                                            else vm.openOnlineFoodInExplore(food)
                                        }
                                        .padding(horizontal = 14.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                        Text(
                                            text = food.name,
                                            fontFamily = KatoriFonts.Manrope,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            lineHeight = 18.sp,
                                            color = p.ink,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            DatabaseSourceBadge(IfctMath.databaseBadgeLabel(food))
                                            FoodMetaText(items = listOf("$kcal kcal", "${prot}g P"))
                                        }
                                    }
                                    KatoriChip(
                                        active = true,
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            if (ui.searchSource != "packaged") vm.addToThali(food.code, servG)
                                            else vm.addOnlineFoodToThali(food, servG)
                                        },
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.Add, null, tint = p.accInk, modifier = Modifier.size(13.dp))
                                            Spacer(Modifier.width(2.dp))
                                            Text(
                                                text = IfctMath.formatQuantity(food, servG),
                                                fontFamily = KatoriFonts.Manrope,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.5.sp,
                                                color = p.accInk
                                            )
                                        }
                                    }
                                }
                                if (idx < activeList.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        thickness = 0.6.dp,
                                        color = p.sep
                                    )
                                }
                            }
                        }
                        if (livePackagedInAll.isNotEmpty()) {
                            item(key = "all_live_off_hdr") {
                                Text(
                                    text = "PACKAGED  OPEN FOOD FACTS",
                                    fontFamily = KatoriFonts.Manrope,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    letterSpacing = 1.0.sp,
                                    color = p.inkDim,
                                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 4.dp)
                                )
                            }
                            itemsIndexed(livePackagedInAll, key = { _, f -> "all_off_${f.code}" }) { idx, food ->
                                val kcal = (IfctMath.effectiveEnergyKjPer100(food) / 4.184).roundToInt()
                                val prot = String.format(Locale.US, "%.1f", food.values["protcnt"] ?: 0.0)
                                val servG = IfctMath.realisticServingGrams(food)
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                focusManager.clearFocus()
                                                vm.openOnlineFoodInExplore(food)
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                            Text(food.name, fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 18.sp, color = p.ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                            Spacer(Modifier.height(3.dp))
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                DatabaseSourceBadge("Packaged")
                                                FoodMetaText(items = listOf("$kcal kcal", "${prot}g P"))
                                            }
                                        }
                                        KatoriChip(
                                            active = true,
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                vm.addOnlineFoodToThali(food, servG)
                                            },
                                            modifier = Modifier.height(28.dp)
                                        ) {
                                            Row(modifier = Modifier.padding(horizontal = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Rounded.Add, null, tint = p.accInk, modifier = Modifier.size(13.dp))
                                                Spacer(Modifier.width(2.dp))
                                                Text("${servG}g", fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = p.accInk)
                                            }
                                        }
                                    }
                                    if (idx < livePackagedInAll.lastIndex) {
                                        HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), thickness = 0.6.dp, color = p.sep)
                                    }
                                }
                            }
                        }
                        if (liveSuppsInAll.isNotEmpty()) {
                            item(key = "all_live_dsld_hdr") {
                                Text(
                                    text = "SUPPLEMENTS  NIH DSLD",
                                    fontFamily = KatoriFonts.Manrope,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    letterSpacing = 1.0.sp,
                                    color = p.inkDim,
                                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 4.dp)
                                )
                            }
                            itemsIndexed(liveSuppsInAll, key = { _, hit -> "all_dsld_${hit.id}" }) { idx, hit ->
                                val isBusy = ui.loadingDsldId == hit.id
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = !isBusy) {
                                                focusManager.clearFocus()
                                                vm.openDsldInExplore(hit)
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                            Text(hit.name, fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 18.sp, color = p.ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                            Spacer(Modifier.height(3.dp))
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                DatabaseSourceBadge("NIH DSLD")
                                                FoodMetaText(items = listOf(hit.brand, hit.form))
                                            }
                                        }
                                        KatoriChip(
                                            active = true,
                                            onClick = {
                                                if (!isBusy) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    vm.addDsldToThali(hit)
                                                }
                                            },
                                            modifier = Modifier.height(28.dp)
                                        ) {
                                            if (isBusy) {
                                                CircularProgressIndicator(color = p.accInk, strokeWidth = 2.dp, modifier = Modifier.padding(horizontal = 12.dp).size(13.dp))
                                            } else {
                                                Row(modifier = Modifier.padding(horizontal = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Rounded.Add, null, tint = p.accInk, modifier = Modifier.size(13.dp))
                                                    Spacer(Modifier.width(2.dp))
                                                    Text("1 tab", fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = p.accInk)
                                                }
                                            }
                                        }
                                    }
                                    if (idx < liveSuppsInAll.lastIndex) {
                                        HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), thickness = 0.6.dp, color = p.sep)
                                    }
                                }
                            }
                        }
                        if (showLiveInAll && ui.isSearchingOnline && livePackagedInAll.isEmpty() && liveSuppsInAll.isEmpty()) {
                            item(key = "all_live_loading") {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    CircularProgressIndicator(color = p.acc, strokeWidth = 1.75.dp, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Checking packaged & supplements…", fontFamily = KatoriFonts.Manrope, fontSize = 12.5.sp, color = p.inkDim)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Refined Micro-Animated Floating Dock:
 * - Clean labels ("Thali", "Explore", "More" — no item count clutter!)
 * - Smooth accent color fill on icon & text + subtle scale + gliding 22dp accent underline bar (no loud solid block!)
 */
@Composable
private fun RefinedNavDock(
    activeTab: KatoriTab,
    onSelect: (KatoriTab) -> Unit
) {
    val p = LocalKatoriPalette.current
    val selectedIdx = when (activeTab) {
        KatoriTab.THALI -> 0
        KatoriTab.EXPLORE -> 1
        KatoriTab.MORE -> 2
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .shadow(elevation = 14.dp, shape = RoundedCornerShape(50), ambientColor = Color.Black.copy(alpha = 0.4f))
            .clip(RoundedCornerShape(50))
            .background(p.tonal1)
            .border(0.75.dp, p.hairline, RoundedCornerShape(50))
            .padding(horizontal = 8.dp)
    ) {
        val segW: Dp = maxWidth / 3
        val barWidth = 22.dp
        val barOffset: Dp by animateDpAsState(
            targetValue = segW * selectedIdx + (segW - barWidth) / 2,
            animationSpec = spring<Dp>(dampingRatio = 0.74f, stiffness = 360f),
            label = "navBarOffset"
        )

        val tabs: List<Triple<KatoriTab, ImageVector, String>> = listOf(
            Triple(KatoriTab.THALI, Icons.Rounded.Restaurant, "Log"),
            Triple(KatoriTab.EXPLORE, Icons.Rounded.Explore, "Explore"),
            Triple(KatoriTab.MORE, Icons.Rounded.MoreHoriz, "More")
        )

        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            tabs.forEach { (tab, icon, label) ->
                val active = activeTab == tab
                val tint by animateColorAsState(
                    targetValue = if (active) p.acc else p.inkDim,
                    animationSpec = tween(220),
                    label = "navTint_${tab.name}"
                )
                val itemScale: Float by animateFloatAsState(
                    targetValue = if (active) 1.04f else 1f,
                    animationSpec = spring<Float>(dampingRatio = 0.72f, stiffness = 380f),
                    label = "navScale_${tab.name}"
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .graphicsLayer { scaleX = itemScale; scaleY = itemScale }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelect(tab) },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = tint,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = label,
                        fontFamily = KatoriFonts.Manrope,
                        fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        color = tint,
                        maxLines = 1
                    )
                }
            }
        }

        // Subtle gliding 22dp accent underline bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = barOffset, y = (-5).dp)
                .width(barWidth)
                .height(2.5.dp)
                .clip(RoundedCornerShape(50))
                .background(p.acc)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppearanceDialog(
    themeMode: String,
    spiceAccent: String,
    onThemeChange: (String) -> Unit,
    onAccentChange: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val p = LocalKatoriPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var isDismissing by remember { mutableStateOf(false) }
    fun closeSheet() {
        if (isDismissing) return
        isDismissing = true
        scope.launch {
            try {
                sheetState.hide()
            } finally {
                onDismiss()
            }
        }
    }
    val modes = listOf("dimmed" to "Obsidian", "oled" to "OLED", "light" to "Linen")
    val modeIdx = modes.indexOfFirst { it.first == themeMode }.let { if (it >= 0) it else 0 }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        contentColor = p.ink,
        scrimColor = Color.Black.copy(alpha = 0.60f),
        shape = RoundedCornerShape(0.dp),
        dragHandle = null,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(p.tonal1)
                .border(1.dp, p.hairline, RoundedCornerShape(28.dp))
                .padding(start = 22.dp, end = 22.dp, top = 12.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(p.inkDim.copy(alpha = 0.4f))
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Appearance", fontFamily = KatoriFonts.Signature, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, color = p.ink)
                TextButton(onClick = { closeSheet() }) {
                    Text("Done", fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Bold, color = p.acc)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("SURFACE", fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, letterSpacing = 0.8.sp, color = p.inkDim)
                CustomSegmentedTrack(
                    options = modes.map { it.second to null },
                    selectedIndex = modeIdx,
                    onSelect = { onThemeChange(modes[it].first) }
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ACCENT", fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, letterSpacing = 0.8.sp, color = p.inkDim)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        Triple("saffron", "Brass", Color(0xFFECA83A)),
                        Triple("cardamom", "Emerald", Color(0xFF47C488)),
                        Triple("terracotta", "Terracotta", Color(0xFFE6674C)),
                        Triple("jamun", "Cobalt", Color(0xFF8190F5))
                    ).forEach { (key, label, swatch) ->
                        val active = spiceAccent == key
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) p.tonal2 else Color.Transparent)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onAccentChange(key) }
                                .padding(vertical = 10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(swatch),
                                contentAlignment = Alignment.Center
                            ) {
                                if (active) {
                                    Icon(Icons.Rounded.Check, null, tint = Color(0xFF121110), modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = label,
                                fontFamily = KatoriFonts.Manrope,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp,
                                color = if (active) p.ink else p.inkDim
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DatabaseSourceBadge(label: String) {
    val p = LocalKatoriPalette.current
    val bg = when (label) {
        "IFCT" -> p.acc.copy(alpha = 0.14f)
        "INDB" -> p.good.copy(alpha = 0.14f)
        "USDA" -> p.mCarb.copy(alpha = 0.16f)
        "My Recipe", "Custom" -> p.warn.copy(alpha = 0.15f)
        else -> p.tonal2
    }
    val fg = when (label) {
        "IFCT" -> p.acc
        "INDB" -> p.good
        "USDA" -> p.mCarb
        "My Recipe", "Custom" -> p.warn
        else -> p.inkSub
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(5.dp))
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 1.5.dp)
    ) {
        Text(
            text = label,
            fontFamily = KatoriFonts.Manrope,
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
            letterSpacing = 0.2.sp,
            color = fg,
            maxLines = 1
        )
    }
}

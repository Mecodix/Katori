package com.katori.ifct.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.katori.ifct.model.CookingMethod
import com.katori.ifct.model.FoodItem
import com.katori.ifct.model.RecipeRetentionEngine
import com.katori.ifct.model.IfctConstants
import com.katori.ifct.model.IfctMath
import com.katori.ifct.ui.theme.FoodMetaText
import com.katori.ifct.ui.theme.KatoriChip
import com.katori.ifct.ui.theme.KatoriEasing
import com.katori.ifct.ui.theme.KatoriFonts
import com.katori.ifct.ui.theme.LocalKatoriPalette
import com.katori.ifct.ui.theme.TopScrollFade
import java.util.Locale
import kotlin.math.roundToInt

/**
 * 7-Day & 30-Day Nutrition Trends Screen (Cronometer Gold Analytics — 100% Free):
 * - Unified #0F0F0E editorial canvas with 7D | 30D sliding toggle
 * - Multi-day average calories, proportional macro bar, and 4-column macro averages
 * - Interactive Compose Canvas Daily Calorie Bar Chart with dashed target reference line
 * - Chronic Micronutrient Shortfalls (< 85% avg) tapping directly into Top Foods Leaderboard
 */
@Composable
fun TrendsScreen(ui: KatoriUiState, vm: KatoriViewModel) {
    val p = LocalKatoriPalette.current
    val haptic = LocalHapticFeedback.current
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val listState = rememberLazyListState()

    val summary = ui.trendsSummary
    val targets = IfctMath.effectiveTargets(ui.profileKey, ui.bodyProfile)
    var selectedIdx by remember(summary.windowDays, summary.points.size) {
        mutableIntStateOf(summary.points.indexOfLast { it.hasData }.coerceAtLeast(-1))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(p.bg)
    ) {
        // Slim Borderless Sticky Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(p.bg)
                .statusBarsPadding()
        ) {
            Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 2.dp)) {
                SubRouteHeader(
                    title = "Nutrition Trends",
                    subtitle = "${summary.daysLogged} of ${summary.windowDays} days logged",
                    onBack = { vm.navigateBack() },
                    trailing = {
                        MiniSegmentedToggle(
                            leftLabel = "7D",
                            rightLabel = "30D",
                            selectedIndex = if (ui.trendsWindowDays <= 7) 0 else 1,
                            onSelect = { idx ->
                                val nextW = if (idx == 0) 7 else 30
                                if (nextW != ui.trendsWindowDays) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    vm.setTrendsWindow(nextW)
                                }
                            }
                        )
                    }
                )
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = navBottom + 44.dp)
            ) {
                if (summary.daysLogged == 0) {
                    item(key = "tr_empty") {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(top = 56.dp, bottom = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Minimalist 7-bar ghost chart visual
                            Canvas(modifier = Modifier.width(120.dp).height(44.dp)) {
                                val heights = listOf(0.35f, 0.65f, 0.50f, 0.85f, 0.72f, 0.45f, 0.92f)
                                val slot = size.width / heights.size
                                val bw = 8.dp.toPx()
                                val rad = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                heights.forEachIndexed { i, f ->
                                    val h = size.height * f
                                    drawRoundRect(
                                        color = if (i == 6) p.acc.copy(alpha = 0.35f) else p.track,
                                        topLeft = Offset(i * slot + (slot - bw) / 2f, size.height - h),
                                        size = Size(bw, h),
                                        cornerRadius = rad
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "No logged days yet",
                                fontFamily = KatoriFonts.Signature,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 22.sp,
                                color = p.ink,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Log your meals to unlock multi-day averages, calorie charts, and shortfall tracking.",
                                fontFamily = KatoriFonts.Manrope,
                                fontSize = 14.sp,
                                lineHeight = 19.sp,
                                color = p.inkDim,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.widthIn(max = 260.dp)
                            )
                            Spacer(Modifier.height(6.dp))
                            KatoriChip(
                                active = true,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    vm.selectTab(KatoriTab.THALI)
                                },
                                modifier = Modifier.height(38.dp)
                            ) {
                                Text("Log Today", fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = p.accInk, modifier = Modifier.padding(horizontal = 18.dp))
                            }
                        }
                    }
                } else {
                    // 1. Editorial Average Hero + 4dp Macro Bar + 4-Column Averages
                    item(key = "tr_hero") {
                        val mKcal = (summary.avgProtG * 4.0 + summary.avgCarbG * 4.0 + summary.avgFatG * 9.0).coerceAtLeast(1.0)
                        val pShare by animateFloatAsState((summary.avgProtG * 4.0 / mKcal).toFloat().coerceIn(0.05f, 0.9f), tween(320, easing = FastOutSlowInEasing), label = "trP")
                        val cShare by animateFloatAsState((summary.avgCarbG * 4.0 / mKcal).toFloat().coerceIn(0.05f, 0.9f), tween(320, easing = FastOutSlowInEasing), label = "trC")
                        val fShare by animateFloatAsState((summary.avgFatG * 9.0 / mKcal).toFloat().coerceIn(0.05f, 0.9f), tween(320, easing = FastOutSlowInEasing), label = "trF")
                        val metaStone = p.inkDim

                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = String.format(Locale.US, "%,d", summary.avgKcal),
                                        style = TextStyle(
                                            fontFamily = KatoriFonts.Signature,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 42.sp,
                                            lineHeight = 44.sp,
                                            fontFeatureSettings = "tnum",
                                            color = p.ink
                                        )
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "/ ${String.format(Locale.US, "%,d", targets.kcalTarget)} avg",
                                        fontFamily = KatoriFonts.Manrope,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp,
                                        color = p.inkDim,
                                        modifier = Modifier.padding(bottom = 7.dp)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(bottom = 5.dp)) {
                                    Text(
                                        text = "${summary.avgMicrosMet}/${IfctConstants.CORE_MICROS.size} micros",
                                        style = TextStyle(fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, fontFeatureSettings = "tnum", color = p.acc)
                                    )
                                    Text(
                                        text = "daily average",
                                        fontFamily = KatoriFonts.Manrope,
                                        fontSize = 12.5.sp,
                                        color = metaStone
                                    )
                                }
                            }

                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(50)),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Box(Modifier.weight(pShare).fillMaxHeight().clip(RoundedCornerShape(50)).background(p.mProt))
                                Box(Modifier.weight(cShare).fillMaxHeight().clip(RoundedCornerShape(50)).background(p.mCarb))
                                Box(Modifier.weight(fShare).fillMaxHeight().clip(RoundedCornerShape(50)).background(p.mFat))
                            }

                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                listOf(
                                    Triple("${summary.avgProtG.roundToInt()}g", "Protein", p.mProt),
                                    Triple("${summary.avgCarbG.roundToInt()}g", "Carbs", p.mCarb),
                                    Triple("${summary.avgFatG.roundToInt()}g", "Fat", p.mFat),
                                    Triple("${summary.avgFiberG.roundToInt()}g", "Fiber", null)
                                ).forEachIndexed { idx, (gramsLabel, nameLabel, dotCol) ->
                                    Column(
                                        horizontalAlignment = when (idx) {
                                            0 -> Alignment.Start
                                            3 -> Alignment.End
                                            else -> Alignment.CenterHorizontally
                                        }
                                    ) {
                                        Text(
                                            text = gramsLabel,
                                            style = TextStyle(fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Bold, fontSize = 14.sp, fontFeatureSettings = "tnum", color = p.ink)
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            if (dotCol != null) Box(Modifier.size(6.dp).clip(CircleShape).background(dotCol))
                                            Text(nameLabel, fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Medium, fontSize = 12.5.sp, color = p.inkDim)
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(22.dp))
                            HorizontalDivider(thickness = 0.75.dp, color = p.sep)
                        }
                    }

                    // 2. Daily Calorie Bar Chart (Custom Compose Canvas)
                    item(key = "tr_chart") {
                        val pts = summary.points
                        val activePt = pts.getOrNull(selectedIdx)
                        val maxKcal = maxOf(targets.kcalTarget, pts.maxOfOrNull { it.kcal } ?: targets.kcalTarget).coerceAtLeast(500)

                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "DAILY CALORIES",
                                    fontFamily = KatoriFonts.Manrope,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    letterSpacing = 1.0.sp,
                                    color = p.inkDim
                                )
                                if (activePt != null && activePt.hasData) {
                                    FoodMetaText(
                                        items = listOf(
                                            activePt.shortLabel,
                                            "${String.format(Locale.US, "%,d", activePt.kcal)} kcal",
                                            "${activePt.proteinG.roundToInt()}g P"
                                        ),
                                        fontSize = 13.5.sp,
                                        color = p.inkSub
                                    )
                                }
                            }

                            Spacer(Modifier.height(14.dp))

                            Box(modifier = Modifier.fillMaxWidth().height(132.dp)) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val targetY = size.height * (1f - (targets.kcalTarget.toFloat() / maxKcal.toFloat()).coerceIn(0.05f, 0.98f))
                                    drawLine(
                                        color = p.inkDim.copy(alpha = 0.45f),
                                        start = Offset(0f, targetY),
                                        end = Offset(size.width, targetY),
                                        strokeWidth = 1.2.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                    )

                                    val count = pts.size.coerceAtLeast(1)
                                    val slotW = size.width / count
                                    val barW = (slotW * (if (count <= 7) 0.46f else 0.62f)).coerceIn(4.dp.toPx(), 26.dp.toPx())
                                    val radius = CornerRadius(4.dp.toPx(), 4.dp.toPx())

                                    pts.forEachIndexed { idx, pt ->
                                        val left = idx * slotW + (slotW - barW) / 2f
                                        if (!pt.hasData) {
                                            val dotH = 3.dp.toPx()
                                            drawRoundRect(
                                                color = p.track,
                                                topLeft = Offset(left, size.height - dotH),
                                                size = Size(barW, dotH),
                                                cornerRadius = radius
                                            )
                                        } else {
                                            val frac = (pt.kcal.toFloat() / maxKcal.toFloat()).coerceIn(0.06f, 1f)
                                            val barH = size.height * frac
                                            val isSelected = idx == selectedIdx
                                            val barColor = when {
                                                isSelected -> p.acc
                                                pt.kcal >= (targets.kcalTarget * 0.85f) -> p.good.copy(alpha = 0.72f)
                                                else -> p.inkDim.copy(alpha = 0.45f)
                                            }
                                            drawRoundRect(
                                                color = barColor,
                                                topLeft = Offset(left, size.height - barH),
                                                size = Size(barW, barH),
                                                cornerRadius = radius
                                            )
                                        }
                                    }
                                }

                                // Invisible tap overlay per bar slot for inspecting any day
                                Row(modifier = Modifier.fillMaxSize()) {
                                    pts.forEachIndexed { idx, pt ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .clickable(
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = null
                                                ) {
                                                    if (pt.hasData) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        selectedIdx = idx
                                                    }
                                                }
                                        )
                                    }
                                }
                            }

                            if (pts.size <= 7) {
                                Spacer(Modifier.height(6.dp))
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    pts.forEachIndexed { idx, pt ->
                                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = pt.shortLabel,
                                                fontFamily = KatoriFonts.Manrope,
                                                fontWeight = if (idx == selectedIdx) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 12.5.sp,
                                                color = if (idx == selectedIdx) p.acc else p.inkDim
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        HorizontalDivider(thickness = 0.75.dp, color = p.sep)
                    }

                    // 3. Chronic Micronutrient Shortfalls (< 85% Multi-Day Average)
                    item(key = "tr_shortfalls_hdr") {
                        Spacer(Modifier.height(18.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CHRONIC SHORTFALLS",
                                fontFamily = KatoriFonts.Manrope,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                letterSpacing = 1.0.sp,
                                color = p.inkDim
                            )
                            Text(
                                text = "Tap for top foods",
                                fontFamily = KatoriFonts.Manrope,
                                fontSize = 12.5.sp,
                                color = p.inkDim
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        if (summary.chronicShortfalls.isEmpty()) {
                            Text(
                                text = "All core micronutrients are averaging 85%+ of your daily targets.",
                                fontFamily = KatoriFonts.Manrope,
                                fontSize = 14.sp,
                                color = p.good,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }

                    itemsIndexed(summary.chronicShortfalls, key = { _, item -> "sf_${item.first}" }) { idx, (code, name, avgPct) ->
                        val animFrac by animateFloatAsState((avgPct / 100f).coerceIn(0.02f, 1f), tween(360, easing = FastOutSlowInEasing), label = "sf_$code")
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    vm.openLeaderboardForNutrient(code)
                                }
                                .padding(vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(name, fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = p.ink)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "$avgPct% avg",
                                        style = TextStyle(fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Bold, fontSize = 14.sp, fontFeatureSettings = "tnum", color = if (avgPct < 50) p.warn else p.inkSub)
                                    )
                                    Icon(Icons.Rounded.ChevronRight, null, tint = p.inkDim, modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(Modifier.height(7.dp))
                            Box(modifier = Modifier.fillMaxWidth().height(3.5.dp).clip(RoundedCornerShape(50)).background(p.track)) {
                                Box(modifier = Modifier.fillMaxWidth(animFrac).height(3.5.dp).clip(RoundedCornerShape(50)).background(if (avgPct < 50) p.warn else p.acc))
                            }
                        }
                        if (idx < summary.chronicShortfalls.lastIndex) {
                            HorizontalDivider(thickness = 0.75.dp, color = p.sep)
                        }
                    }
                }
            }
            TopScrollFade(modifier = Modifier.align(Alignment.TopCenter), visible = listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 2)
        }
    }
}

/**
 * Multi-Ingredient Recipe / Meal Builder (Cronometer Gold Custom Recipes — 100% Free):
 * - Combine ingredients from all 9,700+ offline foods -> auto-sums all 207 nutrients
 * - Saved as first-class FoodItems (`REC_...`) usable in Search, Explore, Log, and Trends!
 */
@Composable
fun RecipeBuilderScreen(ui: KatoriUiState, vm: KatoriViewModel) {
    val p = LocalKatoriPalette.current
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val listState = rememberLazyListState()

    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) focusManager.clearFocus()
    }

    val savedRecipes = remember(ui.customFoods) { ui.customFoods.filter { it.code.startsWith("REC_") } }
    var showEditor by remember { mutableStateOf(ui.openRecipeEditorOnEnter) }
    LaunchedEffect(ui.openRecipeEditorOnEnter) {
        if (ui.openRecipeEditorOnEnter) {
            showEditor = true
            vm.consumeDirectEditorFlags()
        }
    }
    var recipeName by remember { mutableStateOf("") }
    var servingsText by remember { mutableStateOf("1") }
    var cookedWeightText by remember { mutableStateOf("") }
    var cookingMethod by remember { mutableStateOf(CookingMethod.CURRY_PRESSURE) }
    var ingQuery by remember { mutableStateOf("") }
    val ingredients = remember { mutableStateListOf<Pair<FoodItem, Int>>() }

    fun resetEditor() {
        recipeName = ""
        servingsText = "1"
        cookedWeightText = ""
        cookingMethod = CookingMethod.CURRY_PRESSURE
        ingQuery = ""
        ingredients.clear()
    }

    BackHandler(enabled = showEditor) {
        focusManager.clearFocus()
        showEditor = false
        resetEditor()
    }

    // Live ingredient search across all offline foods (IFCT + INDB + USDA + Custom)
    val searchMatches = remember(ingQuery, ui.allFoods, ui.indbRecipes, ui.usdaFoods) {
        val q = ingQuery.trim().lowercase(Locale.US)
        if (q.length < 2) emptyList()
        else {
            val pool = sequence {
                yieldAll(ui.allFoods)
                yieldAll(ui.indbRecipes)
                yieldAll(ui.usdaFoods)
            }.distinctBy { it.code }
            IfctMath.rankFoodsByQuery(pool, q, limit = 12)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(p.bg)
    ) {
        // Slim Borderless Sticky Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(p.bg)
                .statusBarsPadding()
        ) {
            Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 2.dp)) {
                SubRouteHeader(
                    title = if (showEditor) "New Recipe" else "Recipe Builder",
                    subtitle = if (showEditor) "Auto-sums all ${ui.db?.nutrients?.size ?: 209} nutrients" else "${savedRecipes.size} saved",
                    onBack = {
                        focusManager.clearFocus()
                        if (showEditor) {
                            showEditor = false
                            resetEditor()
                        } else {
                            vm.navigateBack()
                        }
                    },
                    trailing = {
                        if (!showEditor && savedRecipes.isNotEmpty()) {
                            KatoriChip(
                                active = true,
                                onClick = {
                                    resetEditor()
                                    showEditor = true
                                },
                                modifier = Modifier.height(32.dp)
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Add, null, tint = p.accInk, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("New Recipe", fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = p.accInk)
                                }
                            }
                        }
                    }
                )
            }
        }

        AnimatedContent(
            targetState = showEditor,
            transitionSpec = {
                if (targetState) {
                    (slideInHorizontally(tween(300, easing = KatoriEasing)) { it / 3 } + fadeIn(tween(220, easing = KatoriEasing))) togetherWith
                        (slideOutHorizontally(tween(240, easing = KatoriEasing)) { -it / 5 } + fadeOut(tween(180)))
                } else {
                    (slideInHorizontally(tween(280, easing = KatoriEasing)) { -it / 5 } + fadeIn(tween(220, easing = KatoriEasing))) togetherWith
                        (slideOutHorizontally(tween(260, easing = KatoriEasing)) { it / 3 } + fadeOut(tween(180)))
                }
            },
            modifier = Modifier.weight(1f).fillMaxWidth(),
            label = "recEditorAnim"
        ) { inEditor ->
        if (!inEditor) {
            // LIST-FIRST VIEW
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 10.dp, bottom = navBottom + 36.dp)
                ) {
                    if (savedRecipes.isEmpty()) {
                        item(key = "rec_empty") {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 48.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("No custom recipes yet", fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = p.ink)
                                Text(
                                    text = "Combine multiple ingredients into reusable dishes with USDA cooking retention and yield math.",
                                    fontFamily = KatoriFonts.Manrope,
                                    fontSize = 14.sp,
                                    lineHeight = 19.sp,
                                    color = p.inkDim,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.widthIn(max = 260.dp)
                                )
                                Spacer(Modifier.height(6.dp))
                                KatoriChip(
                                    active = true,
                                    onClick = {
                                        resetEditor()
                                        showEditor = true
                                    },
                                    modifier = Modifier.height(42.dp)
                                ) {
                                    Row(modifier = Modifier.padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Add, null, tint = p.accInk, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Create Recipe", fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = p.accInk)
                                    }
                                }
                            }
                        }
                    } else {
                        itemsIndexed(savedRecipes, key = { _, item -> "rec_${item.code}" }) { idx, item ->
                            val serv = item.defaultGrams ?: 100
                            val kc = (IfctMath.scaledValue(item, "enerc", serv) / 4.184).roundToInt()
                            val pr = String.format(Locale.US, "%.1f", IfctMath.scaledValue(item, "protcnt", serv))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { vm.openFoodInExplore(item.code, serv) }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                        Text(item.name, fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = p.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Spacer(Modifier.height(3.dp))
                                        FoodMetaText(items = listOf("$kc kcal", "${pr}g P", "${serv}g / serving"))
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        KatoriChip(
                                            backgroundColor = p.tonal1,
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                vm.addToThali(item.code, serv)
                                            },
                                            modifier = Modifier.height(30.dp)
                                        ) {
                                            Text("+ Log", fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = p.acc, modifier = Modifier.padding(horizontal = 10.dp))
                                        }
                                        Box(
                                            modifier = Modifier.size(30.dp).clip(CircleShape).clickable { vm.deleteCustomFood(item.code) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.DeleteOutline, "Delete", tint = p.inkDim, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                if (idx < savedRecipes.lastIndex) {
                                    HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), thickness = 0.75.dp, color = p.sep)
                                }
                            }
                        }
                    }
                }
                TopScrollFade(modifier = Modifier.align(Alignment.TopCenter), visible = listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 2)
            }
        } else {
            // BORDERLESS MULTI-INGREDIENT RECIPE EDITOR (FAO/INFOODS Mixed Method + USDA Release 6 %TR)
            val servings = (servingsText.toIntOrNull() ?: 1).coerceIn(1, 20)
            val measuredCooked = cookedWeightText.toIntOrNull()?.takeIf { it > 0 }
            val mixed = RecipeRetentionEngine.computeMixedMethodRecipe(
                ingredients = ingredients.toList(),
                servings = servings,
                method = cookingMethod,
                measuredCookedGrams = measuredCooked
            )
            val totalGrams = if (ingredients.isEmpty()) 0 else mixed.cookedWeightGrams
            val perServKcal = if (ingredients.isEmpty()) 0 else mixed.perServingKcal
            val perServProt = if (ingredients.isEmpty()) 0.0 else mixed.perServingProtG
            val perServCarb = if (ingredients.isEmpty()) 0.0 else mixed.perServingCarbG
            val perServFat = if (ingredients.isEmpty()) 0.0 else mixed.perServingFatG

            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { focusManager.clearFocus() },
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = navBottom + 104.dp)
                ) {
                    // Live Per-Serving Macro Preview
                    item(key = "rec_preview") {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = String.format(Locale.US, "%,d", animateIntAsState(perServKcal, tween(280, easing = KatoriEasing), label = "recKcal").value),
                                        style = TextStyle(fontFamily = KatoriFonts.Signature, fontWeight = FontWeight.SemiBold, fontSize = 40.sp, lineHeight = 42.sp, fontFeatureSettings = "tnum", color = p.ink)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("kcal / serving", fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Medium, fontSize = 13.5.sp, color = p.inkDim, modifier = Modifier.padding(bottom = 7.dp))
                                }
                                if (totalGrams > 0) {
                                    Text(
                                        text = "${(totalGrams / servings)}g yield",
                                        fontFamily = KatoriFonts.Manrope,
                                        fontSize = 13.5.sp,
                                        color = p.inkDim,
                                        modifier = Modifier.padding(bottom = 7.dp)
                                    )
                                }
                            }
                            val rKcal = (perServProt * 4.0 + perServCarb * 4.0 + perServFat * 9.0).coerceAtLeast(1.0)
                            val rp by animateFloatAsState((perServProt * 4.0 / rKcal).toFloat().coerceIn(0.05f, 0.9f), tween(280, easing = KatoriEasing), label = "recP")
                            val rc by animateFloatAsState((perServCarb * 4.0 / rKcal).toFloat().coerceIn(0.05f, 0.9f), tween(280, easing = KatoriEasing), label = "recC")
                            val rf by animateFloatAsState((perServFat * 9.0 / rKcal).toFloat().coerceIn(0.05f, 0.9f), tween(280, easing = KatoriEasing), label = "recF")
                            if (ingredients.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth().height(3.5.dp).clip(RoundedCornerShape(50)),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Box(Modifier.weight(rp).fillMaxHeight().clip(RoundedCornerShape(50)).background(p.mProt))
                                    Box(Modifier.weight(rc).fillMaxHeight().clip(RoundedCornerShape(50)).background(p.mCarb))
                                    Box(Modifier.weight(rf).fillMaxHeight().clip(RoundedCornerShape(50)).background(p.mFat))
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            FoodMetaText(
                                items = listOf(
                                    "${String.format(Locale.US, "%.1f", perServProt)}g P",
                                    "${String.format(Locale.US, "%.1f", perServCarb)}g C",
                                    "${String.format(Locale.US, "%.1f", perServFat)}g F"
                                )
                            )
                            Spacer(Modifier.height(18.dp))

                            // Recipe Name Pill (spacious 50dp, 15sp typography)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(p.tonal1)
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (recipeName.isEmpty()) {
                                    Text("Recipe name (e.g., Palak Dal, Morning Shake)", fontFamily = KatoriFonts.Manrope, fontSize = 14.sp, color = p.inkDim.copy(alpha = 0.75f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                BasicTextField(
                                    value = recipeName,
                                    onValueChange = { recipeName = it },
                                    singleLine = true,
                                    cursorBrush = SolidColor(p.acc),
                                    textStyle = TextStyle(fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = p.ink),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Spacer(Modifier.height(10.dp))

                            // Servings + Optional Cooked Weight (auto-estimates FAO yield if left blank!)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                CompactNumPill(
                                    label = "Servings",
                                    value = servingsText,
                                    placeholder = "1",
                                    unit = "",
                                    onChange = { servingsText = it.filter { c -> c.isDigit() }.take(2) },
                                    modifier = Modifier.weight(1.05f)
                                )
                                CompactNumPill(
                                    label = "Cooked Wt",
                                    value = cookedWeightText,
                                    placeholder = if (ingredients.isEmpty()) "Auto" else "~${mixed.estimatedCookedGrams}",
                                    unit = "g",
                                    onChange = { cookedWeightText = it.filter { c -> c.isDigit() }.take(4) },
                                    modifier = Modifier.weight(1.25f)
                                )
                            }

                            Spacer(Modifier.height(14.dp))

                            // Cooking Style Pill Strip (FAO/INFOODS Mixed Method · USDA Release 6 %TR)
                            Text("COOKING METHOD", fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, letterSpacing = 0.9.sp, color = p.inkDim)
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CookingMethod.values().forEach { m ->
                                    val active = cookingMethod == m
                                    KatoriChip(
                                        active = active,
                                        backgroundColor = if (active) (if (p.isDark) Color(0xFF2A2724) else p.tonal2) else p.tonal1,
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            cookingMethod = m
                                        },
                                        modifier = Modifier.height(38.dp)
                                    ) {
                                        Text(
                                            text = m.label,
                                            fontFamily = KatoriFonts.Manrope,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 14.sp,
                                            color = if (active) p.acc else p.inkSub,
                                            modifier = Modifier.padding(horizontal = 14.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateContentSize(animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f))
                            ) {
                                AnimatedContent(
                                    targetState = cookingMethod,
                                    transitionSpec = {
                                        fadeIn(tween(200, easing = KatoriEasing)) togetherWith fadeOut(tween(140))
                                    },
                                    label = "cookHintAnim"
                                ) { method ->
                                    Text(
                                        text = method.shortHint,
                                        fontFamily = KatoriFonts.Manrope,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 13.5.sp,
                                        lineHeight = 19.sp,
                                        color = p.inkSub
                                    )
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            // Inline Ingredient Search
                            Text("ADD INGREDIENTS", fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, letterSpacing = 0.8.sp, color = p.inkDim)
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(p.tonal1)
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Search, null, tint = p.inkDim, modifier = Modifier.size(19.dp))
                                Spacer(Modifier.width(10.dp))
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                    if (ingQuery.isEmpty()) {
                                        Text("Search any food (toor dal, palak, ghee…)", fontFamily = KatoriFonts.Manrope, fontSize = 14.sp, color = p.inkDim.copy(alpha = 0.75f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    BasicTextField(
                                        value = ingQuery,
                                        onValueChange = { ingQuery = it },
                                        singleLine = true,
                                        cursorBrush = SolidColor(p.acc),
                                        textStyle = TextStyle(fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = p.ink),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = ingQuery.isNotEmpty(),
                                    enter = fadeIn(tween(180, easing = KatoriEasing)) + expandHorizontally(tween(200, easing = KatoriEasing)) + scaleIn(initialScale = 0.72f, animationSpec = tween(200, easing = KatoriEasing)),
                                    exit = fadeOut(tween(130)) + shrinkHorizontally(tween(180, easing = KatoriEasing)) + scaleOut(targetScale = 0.72f, animationSpec = tween(150))
                                ) {
                                    Box(
                                        modifier = Modifier.size(26.dp).clip(CircleShape).clickable { ingQuery = "" },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Close, "Clear", tint = p.inkSub, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }

                            androidx.compose.animation.AnimatedVisibility(
                                visible = searchMatches.isNotEmpty(),
                                enter = fadeIn(tween(180, easing = KatoriEasing)) + expandVertically(spring(dampingRatio = 0.84f, stiffness = 400f)),
                                exit = fadeOut(tween(140)) + shrinkVertically(spring(dampingRatio = 0.86f, stiffness = 460f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(p.tonal1)
                                        .animateContentSize(animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f))
                                ) {
                                    searchMatches.forEachIndexed { idx, f ->
                                        val defG = IfctMath.realisticServingGrams(f)
                                        val kc = (IfctMath.effectiveEnergyKjPer100(f) / 4.184).roundToInt()
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    val existing = ingredients.indexOfFirst { it.first.code == f.code }
                                                    if (existing >= 0) {
                                                        ingredients[existing] = f to (ingredients[existing].second + defG).coerceAtMost(2000)
                                                    } else {
                                                        ingredients.add(f to defG)
                                                    }
                                                    ingQuery = ""
                                                    focusManager.clearFocus()
                                                }
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                Text(
                                                    text = f.name,
                                                    fontFamily = KatoriFonts.Manrope,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 14.sp,
                                                    lineHeight = 18.sp,
                                                    color = p.ink,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Spacer(Modifier.height(3.dp))
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    DatabaseSourceBadge(IfctMath.databaseBadgeLabel(f))
                                                    FoodMetaText(items = listOf("$kc kcal/100g", "${defG}g"), fontSize = 12.5.sp)
                                                }
                                            }
                                            Icon(Icons.Rounded.Add, "Add ingredient", tint = p.acc, modifier = Modifier.size(18.dp))
                                        }
                                        if (idx < searchMatches.lastIndex) {
                                            HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), thickness = 0.6.dp, color = p.sep)
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(18.dp))
                            HorizontalDivider(thickness = 0.75.dp, color = p.sep)
                        }
                    }

                    // Added Ingredients List
                    if (ingredients.isEmpty()) {
                        item(key = "rec_no_ing") {
                            Text(
                                text = "Search above to add your recipe's ingredients.",
                                fontFamily = KatoriFonts.Manrope,
                                fontSize = 14.sp,
                                color = p.inkDim,
                                modifier = Modifier.padding(vertical = 20.dp)
                            )
                        }
                    } else {
                        itemsIndexed(ingredients, key = { _, pair -> "ing_${pair.first.code}" }) { idx, (food, grams) ->
                            val kc = (IfctMath.scaledValue(food, "enerc", grams) / 4.184).roundToInt()
                            val pr = String.format(Locale.US, "%.1f", IfctMath.scaledValue(food, "protcnt", grams))
                            Row(
                                modifier = Modifier.fillMaxWidth().animateItem().padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                    Text(food.name, fontFamily = KatoriFonts.Manrope, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = p.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Spacer(Modifier.height(2.dp))
                                    FoodMetaText(items = listOf("$kc kcal", "${pr}g P"))
                                }
                                CompactQuantityPill(
                                    grams = grams,
                                    isTablet = IfctMath.isTabletSupplement(food),
                                    onDirectChange = { newG -> ingredients[idx] = food to newG.coerceIn(1, 2000) }
                                )
                                Spacer(Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier.size(28.dp).clip(CircleShape).clickable { ingredients.removeAt(idx) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Close, "Remove", tint = p.inkDim, modifier = Modifier.size(16.dp))
                                }
                            }
                            HorizontalDivider(thickness = 0.75.dp, color = p.sep)
                        }
                    }
                }

                TopScrollFade(modifier = Modifier.align(Alignment.TopCenter), visible = listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 2)

                // Pinned Bottom Primary CTA
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, p.bg.copy(alpha = 0.92f), p.bg)
                            )
                        )
                        .navigationBarsPadding()
                        .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 14.dp)
                ) {
                    val canSave = recipeName.isNotBlank() && ingredients.isNotEmpty()
                    KatoriChip(
                        active = canSave,
                        backgroundColor = if (canSave) p.acc else if (p.isDark) Color(0xFF232220) else p.tonal2,
                        onClick = {
                            if (canSave) {
                                focusManager.clearFocus()
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                vm.saveMultiIngredientRecipe(
                                    name = recipeName,
                                    servings = servings,
                                    ingredients = ingredients.toList(),
                                    cookingMethod = cookingMethod,
                                    measuredCookedGrams = measuredCooked,
                                    addToLogNow = true
                                )
                                resetEditor()
                                showEditor = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(
                            text = "Save & Log Recipe",
                            fontFamily = KatoriFonts.Manrope,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp,
                            color = if (canSave) p.accInk else p.inkDim
                        )
                    }
                }
            }
        }
        }
    }
}

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.EditorialCard
import com.example.ui.theme.LocalStudyColors
import kotlinx.coroutines.launch

/**
 * Interactive 6-step onboarding and getting-started guide covering all core FlipDeck concepts:
 * welcome, decks & flashcards, creating decks & adding cards, active recall & rating/difficult
 * cards, spaced repetition & analytics, and streaks, goals & achievements.
 */
@Composable
fun OnboardingScreen(
    isReplay: Boolean = false,
    initialProfileName: String = "",
    onFinish: (String) -> Unit,
    onDismissReplay: () -> Unit = {}
) {
    val pageCount = 7
    val pagerState = rememberPagerState(pageCount = { pageCount })
    val scope = rememberCoroutineScope()
    var profileName by remember(initialProfileName) { mutableStateOf(initialProfileName) }

    BackHandler(enabled = isReplay || pagerState.currentPage > 0) {
        if (pagerState.currentPage > 0) {
            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
        } else if (isReplay) {
            onDismissReplay()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
            ) {
                // Top bar with step label and Skip / Close
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Step ${pagerState.currentPage + 1} of $pageCount",
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = {
                            if (isReplay) onDismissReplay()
                            else onFinish(profileName)
                        },
                        modifier = Modifier.testTag("onboarding_skip_button")
                    ) {
                        Text(if (isReplay) "Close" else "Skip")
                    }
                }

                // Pager content
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { page ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        when (page) {
                            0 -> WelcomePage(
                                isReplay = isReplay,
                                profileName = profileName,
                                onProfileNameChange = { profileName = it.take(40) }
                            )
                            1 -> DecksAndFlipDemoPage()
                            2 -> CreateAndOrganizePage()
                            3 -> ActiveRecallAndRatingPage()
                            4 -> SpacedRepetitionAndAnalyticsPage()
                            5 -> HintsAndJsonImportPage()
                            6 -> StreaksAndAwardsPage(
                                isReplay = isReplay,
                                onContinue = {
                                    if (isReplay) onDismissReplay() else onFinish(profileName)
                                }
                            )
                        }
                    }
                }

                // Progress indicator + navigation controls
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(pageCount) { index ->
                            val selected = index == pagerState.currentPage
                            val width by animateDpAsState(
                                targetValue = if (selected) 24.dp else 8.dp,
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                label = "dot_width"
                            )
                            val color by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant,
                                label = "dot_color"
                            )
                            Box(
                                modifier = Modifier
                                    .height(8.dp)
                                    .width(width)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                        }
                    }

                    if (pagerState.currentPage < pageCount - 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (pagerState.currentPage > 0) {
                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .height(50.dp)
                                        .testTag("onboarding_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Previous step",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("onboarding_next_button")
                            ) {
                                Text("Next")
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomePage(
    isReplay: Boolean,
    profileName: String,
    onProfileNameChange: (String) -> Unit
) {
    WelcomeCardStackIllustration()
    Spacer(modifier = Modifier.height(26.dp))
    Text(
        text = "Welcome to Flipdeck",
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(10.dp))
    Text(
        text = "Focused flashcards with spaced repetition. Everything stays local and works offline.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
    if (!isReplay) {
        Spacer(modifier = Modifier.height(22.dp))
        OutlinedTextField(
            value = profileName,
            onValueChange = onProfileNameChange,
            label = { Text("Your name") },
            placeholder = { Text("e.g. Zaki") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_name_input")
        )
    }
}

@Composable
private fun WelcomeCardStackIllustration() {
    val colorScheme = MaterialTheme.colorScheme
    val studyColors = LocalStudyColors.current
    val backCardColor = studyColors.heroAccent
    val frontCardColor = if (studyColors.isDark) colorScheme.onSurface else colorScheme.surface
    val frontCardBorder = if (studyColors.isDark) null else colorScheme.outlineVariant
    val cutoutColor = colorScheme.background

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Stacked flashcards illustration" }
    ) {
        Canvas(
            modifier = Modifier
                .width(156.dp)
                .height(156.dp)
        ) {
            val w = size.width
            val h = size.height
            val cardW = w * 0.56f
            val cardH = h * 0.72f
            val corner = CornerRadius(w * 0.105f, w * 0.105f)
            val gap = w * 0.055f

            val backLeft = w * 0.08f
            val backTop = h * 0.05f
            val frontLeft = w - cardW - w * 0.08f
            val frontTop = h - cardH - h * 0.05f

            // Back vertical card in GitHub Primer blue accent
            drawRoundRect(
                color = backCardColor,
                topLeft = Offset(backLeft, backTop),
                size = Size(cardW, cardH),
                cornerRadius = corner
            )

            // Crisp background-colored gap separating front card from back card
            drawRoundRect(
                color = cutoutColor,
                topLeft = Offset(frontLeft - gap, frontTop - gap),
                size = Size(cardW + gap * 2f, cardH + gap * 2f),
                cornerRadius = CornerRadius(corner.x + gap, corner.y + gap)
            )

            // Front vertical card (crisp cool off-white in dark mode, pure white in light mode)
            drawRoundRect(
                color = frontCardColor,
                topLeft = Offset(frontLeft, frontTop),
                size = Size(cardW, cardH),
                cornerRadius = corner
            )

            if (frontCardBorder != null) {
                drawRoundRect(
                    color = frontCardBorder,
                    topLeft = Offset(frontLeft, frontTop),
                    size = Size(cardW, cardH),
                    cornerRadius = corner,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            // Iconic rounded top-left corner cutout mark matching the Flipdeck app icon
            val mX = frontLeft + cardW * 0.14f
            val mY = frontTop + cardH * 0.105f
            val mSize = cardW * 0.23f
            val markPath = Path().apply {
                moveTo(mX, mY + mSize * 0.42f)
                quadraticTo(mX, mY, mX + mSize * 0.42f, mY)
                lineTo(mX + mSize, mY)
                quadraticTo(mX + mSize, mY + mSize * 0.48f, mX + mSize * 0.52f, mY + mSize * 0.48f)
                lineTo(mX + mSize * 0.48f, mY + mSize * 0.48f)
                lineTo(mX + mSize * 0.48f, mY + mSize * 0.54f)
                quadraticTo(mX + mSize * 0.48f, mY + mSize, mX, mY + mSize)
                close()
            }
            drawPath(path = markPath, color = cutoutColor)
        }
    }
}

@Composable
private fun DecksAndFlipDemoPage() {
    var flipped by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 360f),
        label = "demo_flip"
    )
    val showBack = rotation > 90f

    Text(
        text = "Decks & Flashcards",
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "Group related ideas into decks (like Languages, Biology, or Exams). Each card holds a prompt on the front and the answer on the back.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(24.dp))

    val studyColors = LocalStudyColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(216.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(20.dp))
            .clickable { flipped = !flipped }
            .testTag("onboarding_demo_card"),
        shape = RoundedCornerShape(20.dp),
        color = if (showBack) studyColors.heroContainer
        else MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            0.8.dp,
            if (showBack) studyColors.heroTrack
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        ),
        shadowElevation = if (studyColors.isDark) 0.dp else 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { if (showBack) rotationY = 180f }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(if (showBack) studyColors.heroAccent else MaterialTheme.colorScheme.primary)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(22.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (showBack) studyColors.onHero.copy(alpha = 0.09f)
                    else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.align(Alignment.TopCenter)
                ) {
                    Text(
                        text = if (showBack) "ANSWER" else "QUESTION",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (showBack) studyColors.heroAccent
                        else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Text(
                    text = if (showBack) {
                        "Reviewing right before you forget strengthens memory far better than cramming."
                    } else {
                        "Why is spaced repetition more effective than rereading notes?"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = if (showBack) studyColors.onHero
                    else MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Flip,
                        contentDescription = null,
                        tint = if (showBack) studyColors.heroMuted else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (showBack) "Tap to flip back" else "Try tapping to flip",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (showBack) studyColors.heroMuted else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun CreateAndOrganizePage() {
    val studyColors = LocalStudyColors.current
    Text(
        text = "Create & Add Cards",
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "Build your personal library in seconds — or import an existing JSON backup anytime.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(24.dp))

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        GuideStepRow(
            icon = Icons.Rounded.Style,
            title = "Create a deck",
            description = "Open the Decks tab and tap New deck to group cards by topic.",
            accent = MaterialTheme.colorScheme.primary,
            container = MaterialTheme.colorScheme.primaryContainer
        )
        GuideStepRow(
            icon = Icons.Rounded.Add,
            title = "Add clear flashcards",
            description = "Tap inside any deck to add cards. Keep each question focused on one single concept.",
            accent = studyColors.info,
            container = studyColors.infoContainer
        )
        GuideStepRow(
            icon = Icons.Rounded.Star,
            title = "Star important cards",
            description = "Favorite key cards while browsing or studying so you can drill them anytime in Favorites mode.",
            accent = studyColors.bookmark,
            container = studyColors.bookmarkContainer
        )
    }
}

@Composable
private fun ActiveRecallAndRatingPage() {
    val studyColors = LocalStudyColors.current
    var selectedRating by remember { mutableStateOf("Good") }

    val feedback = when (selectedRating) {
        "Again" -> "Requeued in the same session so you learn it right away, and flagged as difficult."
        "Hard" -> "Reviewed sooner so the concept stays fresh while you build confidence."
        "Good" -> "Scheduled with a steadily growing interval — the sweet spot for active recall."
        else -> "Pushed further out so you spend study time where it matters most."
    }

    Text(
        text = "Study & Rate Recall",
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "After flipping a card, honestly rate how well you recalled the answer. Difficult cards automatically reappear more often.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(22.dp))

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        val options = listOf(
            Triple("Again", studyColors.againContainer, studyColors.onAgainContainer),
            Triple("Hard", studyColors.bookmarkContainer, studyColors.onBookmarkContainer),
            Triple("Good", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer),
            Triple("Easy", studyColors.knewContainer, studyColors.onKnewContainer)
        )
        options.forEach { (label, bg, fg) ->
            val active = selectedRating == label
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { selectedRating = label },
                shape = RoundedCornerShape(14.dp),
                color = bg,
                border = if (active) BorderStroke(2.dp, fg) else null
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = fg
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(14.dp))
    EditorialCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "When you tap $selectedRating:",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = feedback,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SpacedRepetitionAndAnalyticsPage() {
    val studyColors = LocalStudyColors.current
    Text(
        text = "Spaced Repetition & Analytics",
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "FlipDeck uses SM-2 scheduling to time every review, and turns your real study sessions into actionable analytics.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(22.dp))

    // Mini visual showing growing spaced-repetition intervals
    EditorialCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "How intervals grow",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            listOf(
                Triple("Review 1", "1 day", 0.16f),
                Triple("Review 2", "6 days", 0.36f),
                Triple("Review 3", "2 weeks", 0.62f),
                Triple("Mastered", "1+ month", 1.0f)
            ).forEach { (step, interval, fill) ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = step,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = interval,
                            style = MaterialTheme.typography.bodySmall,
                            color = studyColors.knew
                        )
                    }
                    LinearProgressIndicator(
                        progress = { fill },
                        color = studyColors.knew,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        GuideMiniPill(
            icon = Icons.Rounded.Schedule,
            label = "7-day forecast",
            modifier = Modifier.weight(1f)
        )
        GuideMiniPill(
            icon = Icons.Rounded.Analytics,
            label = "Retention stats",
            modifier = Modifier.weight(1f)
        )
        GuideMiniPill(
            icon = Icons.Rounded.Psychology,
            label = "Recall insights",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StreaksAndAwardsPage(
    isReplay: Boolean,
    onContinue: () -> Unit
) {
    val studyColors = LocalStudyColors.current
    Text(
        text = "Streaks & Achievements",
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "Build a steady habit with daily & weekly goals, milestone celebrations, and badges earned strictly from real study progress.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(20.dp))

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        GuideStepRow(
            icon = Icons.Rounded.LocalFireDepartment,
            title = "Streaks & milestones",
            description = "Track daily streaks toward 3, 7, 14, 30, 60, 100, and 365-day milestones with quick notifications.",
            accent = studyColors.bookmark,
            container = studyColors.bookmarkContainer
        )
        GuideStepRow(
            icon = Icons.Rounded.Shield,
            title = "Grace day protection",
            description = "Miss one day in a 7-day window without losing your streak. Toggleable anytime in Settings.",
            accent = studyColors.info,
            container = studyColors.infoContainer
        )
        GuideStepRow(
            icon = Icons.Rounded.WorkspacePremium,
            title = "15 real-data badges",
            description = "Unlock achievements automatically for streaks, volume, mastery, perfect sessions, and total study time.",
            accent = studyColors.knew,
            container = studyColors.knewContainer
        )
    }

    Spacer(modifier = Modifier.height(26.dp))

    Button(
        onClick = onContinue,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag(if (isReplay) "onboarding_done_button" else "onboarding_start_fresh_button")
    ) {
        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(if (isReplay) "Done" else "Get started")
    }
}

@Composable
private fun HintsAndJsonImportPage() {
    val studyColors = LocalStudyColors.current
    Text(
        text = "Hints, JSON & External AI",
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "FlipDeck stays 100% offline while making it fast to create rich cards with optional hints.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(22.dp))

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        GuideStepRow(
            icon = Icons.Rounded.Lightbulb,
            title = "Optional flashcard hints",
            description = "Add a subtle clue when creating or editing a card. During study, it stays hidden until you tap Show Hint.",
            accent = studyColors.bookmark,
            container = studyColors.bookmarkContainer
        )
        GuideStepRow(
            icon = Icons.Rounded.AutoAwesome,
            title = "External AI prompt",
            description = "Open Settings → External AI prompt to copy a template and JSON reference, then import the resulting JSON.",
            accent = MaterialTheme.colorScheme.primary,
            container = MaterialTheme.colorScheme.primaryContainer
        )
        GuideStepRow(
            icon = Icons.Rounded.Code,
            title = "Safe local JSON import",
            description = "Save any valid FlipDeck .json file and import it offline with strict validation, duplicate checks, and full preview.",
            accent = studyColors.info,
            container = studyColors.infoContainer
        )
    }
}

@Composable
private fun GuideStepRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    accent: androidx.compose.ui.graphics.Color,
    container: androidx.compose.ui.graphics.Color
) {
    EditorialCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(container),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun GuideMiniPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

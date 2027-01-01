package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AchievementStatus
import com.example.data.AnalyticsEngine
import com.example.data.Flashcard
import com.example.data.ReviewRating
import com.example.data.SpacedRepetition
import com.example.ui.StudyUiState
import com.example.ui.components.EditorialCard
import com.example.ui.theme.LocalStudyColors
import kotlinx.coroutines.delay

/**
 * Focused tap-to-flip study mode with SM-2 spaced repetition ratings:
 * Again, Hard, Good, and Easy. Each button previews the next scheduled interval.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(
    state: StudyUiState,
    onFlipCard: () -> Unit,
    onRateCard: (ReviewRating) -> Unit,
    onToggleFavorite: (Flashcard) -> Unit,
    onStudyAgain: () -> Unit,
    onExit: () -> Unit,
    hintsEnabled: Boolean = true,
    spacedRepetitionEnabled: Boolean = true,
    advancedFlashcardsEnabled: Boolean = false,
    reverseFlashcardsEnabled: Boolean = false
) {
    BackHandler(onBack = onExit)

    val studyColors = LocalStudyColors.current
    var showRequeuedBanner by remember { mutableStateOf(false) }
    var liveElapsedMs by remember(state.sessionStartedAt) { mutableLongStateOf(state.elapsedMs) }
    var showHint by remember(state.currentCard?.id, state.completedCount, state.requeuedTick) {
        mutableStateOf(false)
    }
    var revealedAnswerIndices by remember(
        state.currentCard?.id,
        state.completedCount,
        state.requeuedTick,
        reverseFlashcardsEnabled,
        advancedFlashcardsEnabled
    ) {
        mutableStateOf(emptySet<Int>())
    }

    LaunchedEffect(state.sessionStartedAt, state.isFinished) {
        if (!state.isFinished && state.sessionStartedAt > 0L) {
            while (true) {
                liveElapsedMs = (System.currentTimeMillis() - state.sessionStartedAt).coerceAtLeast(0L)
                delay(1_000)
            }
        } else {
            liveElapsedMs = state.elapsedMs
        }
    }

    LaunchedEffect(state.requeuedTick) {
        if (state.requeuedTick > 0) {
            showRequeuedBanner = true
            delay(1_800)
            showRequeuedBanner = false
        }
    }

    val progressTarget = if (state.totalCards > 0) {
        state.completedCount.toFloat() / state.totalCards.toFloat()
    } else {
        0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "study_progress"
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onExit,
                        modifier = Modifier.testTag("study_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                title = {
                    Text(
                        text = state.title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    val activeCard = state.currentCard
                    if (!state.isFinished && activeCard != null) {
                        IconButton(
                            onClick = { onToggleFavorite(activeCard) },
                            modifier = Modifier.testTag("study_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (activeCard.isFavorite) {
                                    Icons.Rounded.Star
                                } else {
                                    Icons.Outlined.StarOutline
                                },
                                contentDescription = stringResource(R.string.toggle_favorite_cd),
                                tint = if (activeCard.isFavorite) {
                                    studyColors.bookmark
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                    if (!state.isFinished && state.remainingCount > 0) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.padding(end = 16.dp)
                        ) {
                            Text(
                                text = if (state.remainingCount == 1) {
                                    stringResource(R.string.study_cards_left_one)
                                } else {
                                    stringResource(
                                        R.string.study_cards_left_many,
                                        state.remainingCount
                                    )
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            )
        }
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
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (state.isFinished) {
                    StudyCompleteView(
                        state = state,
                        onStudyAgain = onStudyAgain,
                        onBack = onExit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                } else {
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        color = studyColors.knew,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(
                                R.string.study_progress_mastered,
                                state.completedCount,
                                state.totalCards
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (reverseFlashcardsEnabled) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.testTag("study_reversed_badge")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SwapHoriz,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.reverse_mode_badge),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = AnalyticsEngine.formatDuration(liveElapsedMs),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            state.accuracyPercent?.let { acc ->
                                Surface(
                                    shape = CircleShape,
                                    color = if (acc >= 80) studyColors.knewContainer
                                    else if (acc >= 60) studyColors.bookmarkContainer
                                    else studyColors.againContainer
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Psychology,
                                            contentDescription = null,
                                            tint = if (acc >= 80) studyColors.onKnewContainer
                                            else if (acc >= 60) studyColors.onBookmarkContainer
                                            else studyColors.onAgainContainer,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "$acc%",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                            color = if (acc >= 80) studyColors.onKnewContainer
                                            else if (acc >= 60) studyColors.onBookmarkContainer
                                            else studyColors.onAgainContainer
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showRequeuedBanner,
                            enter = fadeIn() + slideInVertically { -it / 2 },
                            exit = fadeOut() + slideOutVertically { -it / 2 }
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = studyColors.againContainer
                            ) {
                                Text(
                                    text = stringResource(R.string.requeued_notice),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = studyColors.onAgainContainer,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    val currentCard = state.currentCard
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        if (currentCard != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 372.dp)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.Center
                            ) {
                                // Subtle stacked physical index-card layers peeking behind the active card
                                if (state.remainingCount > 2) {
                                    Surface(
                                        shape = RoundedCornerShape(22.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier
                                            .fillMaxWidth(0.9f)
                                            .fillMaxHeight(0.94f)
                                            .offset(y = 14.dp)
                                    ) {}
                                }
                                if (state.remainingCount > 1) {
                                    Surface(
                                        shape = RoundedCornerShape(22.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        shadowElevation = if (studyColors.isDark) 0.dp else 1.dp,
                                        border = BorderStroke(
                                            width = 0.8.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth(0.95f)
                                            .fillMaxHeight(0.97f)
                                            .offset(y = 7.dp)
                                    ) {}
                                }
                                key(currentCard.id, state.completedCount, state.requeuedTick) {
                                    FlippableStudyCard(
                                        card = currentCard,
                                        isFlipped = state.isFlipped,
                                        advancedFlashcardsEnabled = advancedFlashcardsEnabled,
                                        reverseFlashcardsEnabled = reverseFlashcardsEnabled,
                                        revealedAnswerIndices = revealedAnswerIndices,
                                        onRevealAnswer = { index ->
                                            revealedAnswerIndices = revealedAnswerIndices + index
                                        },
                                        onFlip = onFlipCard,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight(0.95f)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Subtle optional Hint reveal (only visible when card has a hint, hints enabled, normal direction, and showing front)
                    val activeHint = currentCard?.hint?.trim()?.takeIf { it.isNotEmpty() }
                    if (hintsEnabled && !reverseFlashcardsEnabled && !state.isFlipped && activeHint != null) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (showHint) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { showHint = !showHint }
                                    .testTag("study_hint_toggle_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Lightbulb,
                                        contentDescription = if (showHint) "Hide hint" else "Show hint",
                                        tint = if (showHint) MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (showHint) "Hide hint" else "Show hint",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (showHint) MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            AnimatedVisibility(
                                visible = showHint,
                                enter = fadeIn() + slideInVertically { it / 3 },
                                exit = fadeOut() + slideOutVertically { it / 3 }
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("study_hint_text_box")
                                ) {
                                    Text(
                                        text = activeHint,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp)
                    ) {
                        if (!state.isFlipped || currentCard == null) {
                            Button(
                                onClick = onFlipCard,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(vertical = 14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("show_answer_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Flip,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.show_answer),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        } else {
                            SpacedRatingRow(
                                card = currentCard,
                                showIntervals = spacedRepetitionEnabled,
                                onRate = onRateCard
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpacedRatingRow(
    card: Flashcard,
    showIntervals: Boolean,
    onRate: (ReviewRating) -> Unit
) {
    val studyColors = LocalStudyColors.current
    val againPreview = remember(card, showIntervals) {
        if (showIntervals) SpacedRepetition.formatShortInterval(SpacedRepetition.schedule(card, ReviewRating.AGAIN).intervalDays) else null
    }
    val hardPreview = remember(card, showIntervals) {
        if (showIntervals) SpacedRepetition.formatShortInterval(SpacedRepetition.schedule(card, ReviewRating.HARD).intervalDays) else null
    }
    val goodPreview = remember(card, showIntervals) {
        if (showIntervals) SpacedRepetition.formatShortInterval(SpacedRepetition.schedule(card, ReviewRating.GOOD).intervalDays) else null
    }
    val easyPreview = remember(card, showIntervals) {
        if (showIntervals) SpacedRepetition.formatShortInterval(SpacedRepetition.schedule(card, ReviewRating.EASY).intervalDays) else null
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        RatingButton(
            label = stringResource(R.string.again),
            intervalLabel = againPreview,
            containerColor = studyColors.againContainer,
            contentColor = studyColors.onAgainContainer,
            testTag = "rate_again_button",
            onClick = { onRate(ReviewRating.AGAIN) },
            modifier = Modifier.weight(1f)
        )
        RatingButton(
            label = stringResource(R.string.hard),
            intervalLabel = hardPreview,
            containerColor = studyColors.bookmarkContainer,
            contentColor = studyColors.onBookmarkContainer,
            testTag = "rate_hard_button",
            onClick = { onRate(ReviewRating.HARD) },
            modifier = Modifier.weight(1f)
        )
        RatingButton(
            label = stringResource(R.string.good),
            intervalLabel = goodPreview,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            testTag = "rate_good_button",
            onClick = { onRate(ReviewRating.GOOD) },
            modifier = Modifier.weight(1f)
        )
        RatingButton(
            label = stringResource(R.string.easy),
            intervalLabel = easyPreview,
            containerColor = studyColors.knew,
            contentColor = MaterialTheme.colorScheme.onSecondary,
            testTag = "rate_easy_button",
            onClick = { onRate(ReviewRating.EASY) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun RatingButton(
    label: String,
    intervalLabel: String?,
    containerColor: Color,
    contentColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.14f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(18.dp)
                    .height(2.5.dp)
                    .clip(CircleShape)
                    .background(contentColor.copy(alpha = 0.5f))
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1
            )
            if (intervalLabel != null) {
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = intervalLabel,
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = contentColor.copy(alpha = 0.82f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun FlippableStudyCard(
    card: Flashcard,
    isFlipped: Boolean,
    advancedFlashcardsEnabled: Boolean,
    reverseFlashcardsEnabled: Boolean,
    revealedAnswerIndices: Set<Int>,
    onRevealAnswer: (Int) -> Unit,
    onFlip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = spring(
            dampingRatio = 0.82f,
            stiffness = 380f
        ),
        label = "card_flip_rotation"
    )
    val showBack = rotation > 90f
    val showOriginalBackSide = if (reverseFlashcardsEnabled) !showBack else showBack
    val orderedAnswers = remember(card.answersJson, card.back) { card.answerList }
    val showMultiAnswers = advancedFlashcardsEnabled && showOriginalBackSide && orderedAnswers.size > 1
    val sideLabel = if (showOriginalBackSide) {
        stringResource(R.string.card_back_tag)
    } else {
        stringResource(R.string.card_front_tag)
    }
    val flipDescription = stringResource(R.string.flip_card_cd, sideLabel)

    val outerModifier = if (showMultiAnswers) {
        modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(22.dp))
            .testTag("study_flashcard")
    } else {
        modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onFlip)
            .semantics { contentDescription = flipDescription }
            .testTag("study_flashcard")
    }

    val studyColors = LocalStudyColors.current
    Surface(
        modifier = outerModifier,
        shape = RoundedCornerShape(22.dp),
        color = if (showBack) {
            studyColors.heroContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        border = BorderStroke(
            width = if (studyColors.isDark) 1.dp else 0.8.dp,
            color = if (showBack) {
                studyColors.heroTrack
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
            }
        ),
        shadowElevation = if (studyColors.isDark) 0.dp else 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (showBack) rotationY = 180f
                }
        ) {
            // Classic library index-card top accent rule
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(
                        if (showBack) studyColors.heroAccent
                        else MaterialTheme.colorScheme.primary
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (showBack) {
                        studyColors.onHero.copy(alpha = 0.09f)
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .then(
                            if (showMultiAnswers) {
                                Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable(onClick = onFlip)
                            } else {
                                Modifier
                            }
                        )
                ) {
                    Text(
                        text = sideLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (showBack) {
                            studyColors.heroAccent
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

            if (showMultiAnswers) {
                MultiAnswerRevealList(
                    answers = orderedAnswers,
                    revealedIndices = revealedAnswerIndices,
                    onBackSurface = showBack,
                    onReveal = onRevealAnswer,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .padding(top = 34.dp, bottom = 34.dp)
                )
            } else {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .padding(vertical = 40.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (showOriginalBackSide) card.back else card.front,
                        style = if (showBack) {
                            MaterialTheme.typography.headlineMedium
                        } else {
                            MaterialTheme.typography.headlineLarge
                        },
                        color = if (showBack) {
                            studyColors.onHero
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        textAlign = TextAlign.Center
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .then(
                        if (showMultiAnswers) {
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onFlip)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        } else {
                            Modifier
                        }
                    )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Flip,
                    contentDescription = null,
                    tint = if (showBack) {
                        studyColors.heroMuted.copy(alpha = 0.85f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    },
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (showBack) {
                        stringResource(R.string.tap_to_show_front)
                    } else {
                        stringResource(R.string.tap_to_flip)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (showBack) {
                        studyColors.heroMuted.copy(alpha = 0.85f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                    }
                )
            }
            }
        }
    }
}

@Composable
private fun MultiAnswerRevealList(
    answers: List<String>,
    revealedIndices: Set<Int>,
    onBackSurface: Boolean,
    onReveal: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current
    val secondaryTextColor = if (onBackSurface) {
        studyColors.heroMuted
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${stringResource(R.string.answer_count_many, answers.size)} · ${
                stringResource(R.string.answers_revealed_progress, revealedIndices.size, answers.size)
            }",
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            color = secondaryTextColor,
            modifier = Modifier.testTag("multi_answer_summary")
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            answers.forEachIndexed { index, answer ->
            val isRevealed = index in revealedIndices
            val rowContainerColor = when {
                isRevealed && onBackSurface -> MaterialTheme.colorScheme.surfaceContainerLowest
                isRevealed -> studyColors.knewContainer.copy(alpha = 0.45f)
                onBackSurface -> studyColors.onHero.copy(alpha = 0.07f)
                else -> MaterialTheme.colorScheme.surfaceContainerHigh
            }
            val rowBorderColor = if (isRevealed) {
                studyColors.heroAccent.copy(alpha = 0.75f)
            } else if (onBackSurface) {
                studyColors.heroTrack
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = rowContainerColor,
                border = BorderStroke(1.dp, rowBorderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = true) {
                        if (!isRevealed) onReveal(index)
                    }
                    .testTag("answer_reveal_item_$index")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(
                                if (isRevealed) studyColors.knewContainer
                                else MaterialTheme.colorScheme.surfaceContainerHighest
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (isRevealed) studyColors.onKnewContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (isRevealed) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = answer,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = studyColors.knew,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = stringResource(R.string.answer_revealed_label),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = studyColors.knew
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(top = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.85f)
                                        .height(10.dp)
                                        .clip(CircleShape)
                                        .background(secondaryTextColor.copy(alpha = 0.2f))
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.55f)
                                        .height(10.dp)
                                        .clip(CircleShape)
                                        .background(secondaryTextColor.copy(alpha = 0.14f))
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.VisibilityOff,
                                    contentDescription = null,
                                    tint = secondaryTextColor,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = stringResource(R.string.tap_to_reveal_answer),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = secondaryTextColor
                                )
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun StudyCompleteView(
    state: StudyUiState,
    onStudyAgain: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current
    val hasCards = state.totalCards > 0

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .background(
                    color = studyColors.knewContainer,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = studyColors.knew,
                modifier = Modifier.size(46.dp)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.session_complete_title),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (hasCards) {
                stringResource(R.string.session_complete_subtitle, state.title)
            } else {
                stringResource(R.string.session_empty_subtitle)
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        if (hasCards) {
            Spacer(modifier = Modifier.height(22.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SummaryStatTile(
                    value = state.completedCount.toString(),
                    label = "Completed",
                    containerColor = studyColors.knewContainer,
                    contentColor = studyColors.onKnewContainer,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatTile(
                    value = state.accuracyPercent?.let { "$it%" } ?: "—",
                    label = "Accuracy",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatTile(
                    value = AnalyticsEngine.formatDurationCompact(state.elapsedMs),
                    label = "Time",
                    containerColor = studyColors.infoContainer,
                    contentColor = studyColors.onInfoContainer,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            EditorialCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MiniRatingCount("Again", state.againCount, studyColors.again)
                    MiniRatingCount("Hard", state.hardCount, studyColors.bookmark)
                    MiniRatingCount("Good", state.goodCount, MaterialTheme.colorScheme.primary)
                    MiniRatingCount("Easy", state.easyCount, studyColors.knew)
                }
            }
        }

        // Milestone celebration card if reached in this session
        state.reachedMilestone?.let { days ->
            Spacer(modifier = Modifier.height(14.dp))
            EditorialCard(
                containerColor = studyColors.bookmarkContainer,
                cornerRadius = 20.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("session_milestone_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(studyColors.bookmark.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = studyColors.bookmark,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$days-day streak milestone!",
                            style = MaterialTheme.typography.titleMedium,
                            color = studyColors.onBookmarkContainer
                        )
                        Text(
                            text = "Consistency keeps concepts rooted in long-term memory.",
                            style = MaterialTheme.typography.bodySmall,
                            color = studyColors.onBookmarkContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Newly unlocked achievements strip
        if (state.newlyUnlockedBadges.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            SessionAchievementsStrip(badges = state.newlyUnlockedBadges)
        }

        Spacer(modifier = Modifier.height(26.dp))

        if (hasCards) {
            Button(
                onClick = onStudyAgain,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("study_again_session_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.study_again))
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        OutlinedButton(
            onClick = onBack,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("back_to_label_button")
        ) {
            Text(stringResource(R.string.back_to_label))
        }
    }
}

@Composable
private fun SummaryStatTile(
    value: String,
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFeatureSettings = "tnum",
                    fontWeight = FontWeight.SemiBold
                ),
                color = contentColor,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MiniRatingCount(
    label: String,
    count: Int,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleMedium.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.SemiBold
            ),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SessionAchievementsStrip(badges: List<AchievementStatus>) {
    val studyColors = LocalStudyColors.current
    EditorialCard(
        containerColor = studyColors.knewContainer.copy(alpha = 0.65f),
        cornerRadius = 20.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("session_achievements_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = studyColors.knew,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (badges.size == 1) "Badge unlocked!" else "${badges.size} badges unlocked!",
                    style = MaterialTheme.typography.titleSmall,
                    color = studyColors.onKnewContainer
                )
            }
            badges.take(3).forEach { badge ->
                Text(
                    text = "• ${badge.definition.title} — ${badge.definition.description}",
                    style = MaterialTheme.typography.bodySmall,
                    color = studyColors.onKnewContainer.copy(alpha = 0.9f)
                )
            }
        }
    }
}

package com.proov.proov.presentation.crew.impl.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.progressbar.ProovProgressbar
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.img_mascot_progress
import proov.core.designsystem.generated.resources.img_snail_progress
import proov.core.designsystem.generated.resources.Res as DesignRes

private const val ANIMATION_MILLIS = 1200
private const val PERCENT_MAX = 100f

/**
 * 진행률만큼 천천히 차오르는 progressbar와, 채워진 끝을 따라 이동하는 캐릭터.
 * 처음 그려질 때 0에서 [achievementRate]까지 애니메이션하고, 이후 값이 바뀌면 그 값으로 이어서 움직인다.
 * 한 번 재생한 뒤 스크롤로 사라졌다가 돌아오면 다시 재생하지 않고 최종 상태로 그린다.
 * 미리보기에서는 애니메이션 없이 최종 상태를 그린다.
 *
 * @param achievementRate 달성률(0~100)
 * @param mascot progressbar 위에서 함께 움직일 캐릭터
 * @param fillColor progressbar 채움 색
 */
@Composable
internal fun CrewMascotProgressbar(
    achievementRate: Int,
    mascot: ImageVector,
    fillColor: Color,
    modifier: Modifier = Modifier,
) {
    val progress = achievementRate / PERCENT_MAX
    val isPreview = LocalInspectionMode.current
    // 스크롤로 사라졌다 돌아온 아이템은 다시 0부터 재생하지 않도록 재생 여부를 저장한다
    var hasPlayed by rememberSaveable { mutableStateOf(false) }
    var target by remember { mutableFloatStateOf(if (isPreview || hasPlayed) progress else 0f) }

    LaunchedEffect(progress) {
        target = progress
        hasPlayed = true
    }

    val animatedProgress by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = ANIMATION_MILLIS, easing = FastOutSlowInEasing),
        label = "crewMascotProgress",
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Image(
            imageVector = mascot,
            contentDescription = null,
            modifier = Modifier.layout { measurable, constraints ->
                val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
                val maxX = (constraints.maxWidth - placeable.width).coerceAtLeast(0)
                // 캐릭터 중심이 채워진 끝에 오되 바 밖으로 나가지 않게 막는다
                val x = (constraints.maxWidth * animatedProgress - placeable.width / 2f).toInt().coerceIn(0, maxX)
                layout(constraints.maxWidth, placeable.height) {
                    placeable.placeRelative(x, 0)
                }
            },
        )

        ProovProgressbar(
            progress = animatedProgress,
            fillColor = fillColor,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewMascotProgressbarPreview() {
    ProovTheme {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            listOf(0, 30, 100).forEach {
                CrewMascotProgressbar(
                    achievementRate = it,
                    mascot = vectorResource(DesignRes.drawable.img_snail_progress),
                    fillColor = Proov.colors.primary.green400,
                )
            }
            CrewMascotProgressbar(
                achievementRate = 60,
                mascot = vectorResource(DesignRes.drawable.img_mascot_progress),
                fillColor = Proov.colors.neutral.n900,
            )
        }
    }
}

package com.proov.proov.presentation.home.impl.model.tutorial

import com.proov.proov.domain.home.model.OnboardingStep
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.StringResource
import proov.presentation.home.impl.generated.resources.Res
import proov.presentation.home.impl.generated.resources.home_tutorial_action_create_crew
import proov.presentation.home.impl.generated.resources.home_tutorial_action_create_pledge
import proov.presentation.home.impl.generated.resources.home_tutorial_action_enter_invite_code
import proov.presentation.home.impl.generated.resources.home_tutorial_action_verify
import proov.presentation.home.impl.generated.resources.home_tutorial_create_crew_description
import proov.presentation.home.impl.generated.resources.home_tutorial_create_crew_title
import proov.presentation.home.impl.generated.resources.home_tutorial_create_pledge_description
import proov.presentation.home.impl.generated.resources.home_tutorial_create_pledge_title
import proov.presentation.home.impl.generated.resources.home_tutorial_first_verification_description
import proov.presentation.home.impl.generated.resources.home_tutorial_first_verification_title

/** 튜토리얼 단계에 붙는 버튼. [isPrimary]가 false이면 보조 버튼으로 그린다. */
internal enum class HomeTutorialAction(val label: StringResource, val isPrimary: Boolean = true) {
    CREATE_CREW(Res.string.home_tutorial_action_create_crew),
    ENTER_INVITE_CODE(Res.string.home_tutorial_action_enter_invite_code, isPrimary = false),
    CREATE_PLEDGE(Res.string.home_tutorial_action_create_pledge),
    VERIFY(Res.string.home_tutorial_action_verify),
}

/** 홈 튜토리얼의 단계. 선언 순서가 진행 순서이다. */
internal enum class HomeTutorialStep(
    val title: StringResource,
    val description: StringResource,
    val actions: ImmutableList<HomeTutorialAction>,
) {
    CREATE_CREW(
        title = Res.string.home_tutorial_create_crew_title,
        description = Res.string.home_tutorial_create_crew_description,
        actions = persistentListOf(HomeTutorialAction.CREATE_CREW, HomeTutorialAction.ENTER_INVITE_CODE),
    ),
    CREATE_PLEDGE(
        title = Res.string.home_tutorial_create_pledge_title,
        description = Res.string.home_tutorial_create_pledge_description,
        actions = persistentListOf(HomeTutorialAction.CREATE_PLEDGE),
    ),
    FIRST_VERIFICATION(
        title = Res.string.home_tutorial_first_verification_title,
        description = Res.string.home_tutorial_first_verification_description,
        actions = persistentListOf(HomeTutorialAction.VERIFY),
    ),
}

/** 서버가 이어서 안내하라는 온보딩 단계에 해당하는 튜토리얼 단계. */
internal fun OnboardingStep.toTutorialStep(): HomeTutorialStep = when (this) {
    OnboardingStep.JOIN_OR_CREATE_CREW -> HomeTutorialStep.CREATE_CREW
    OnboardingStep.CREATE_FIRST_PROMISE -> HomeTutorialStep.CREATE_PLEDGE
    OnboardingStep.MAKE_FIRST_VERIFICATION -> HomeTutorialStep.FIRST_VERIFICATION
}

package com.proov.proov.core.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private object Splash : NavKey
private object TabA : NavKey
private object TabB : NavKey
private object DetailA : NavKey
private object DetailB : NavKey

class NavigatorTest {
    private val state = NavigationState(
        topLevelStack = NavBackStack<NavKey>(Splash),
        subStacks = listOf(Splash, TabA, TabB).associateWith { NavBackStack<NavKey>(it) },
    )
    private val navigator = Navigator(state).also { it.navigateAndClear(TabA) }

    @Test
    fun 일반_키는_현재_탭에_쌓이고_중복되지_않는다() {
        navigator.navigate(DetailA)
        navigator.navigate(DetailA)

        assertEquals(listOf(TabA, DetailA), state.currentSubStack.toList())
    }

    @Test
    fun 탭을_전환해도_이전_탭의_백스택이_유지된다() {
        navigator.navigate(DetailA)
        navigator.navigate(TabB)
        navigator.navigate(DetailB)
        navigator.navigate(TabA)

        assertEquals(TabA, state.currentTopLevelKey)
        assertEquals(DetailA, state.currentKey)
        assertEquals(listOf(TabB, DetailB), state.subStacks.getValue(TabB).toList())
    }

    @Test
    fun 현재_탭을_다시_선택하면_탭_루트로_돌아간다() {
        navigator.navigate(DetailA)
        navigator.navigate(TabA)

        assertEquals(TabA, state.currentKey)
    }

    @Test
    fun 화면을_바꾸면_맨_위만_교체되고_뒤로_가면_그_이전으로_간다() {
        navigator.navigate(DetailA)

        navigator.replace(DetailB)

        assertEquals(listOf(TabA, DetailB), state.currentSubStack.toList())
        navigator.goBack()
        assertEquals(TabA, state.currentKey)
    }

    @Test
    fun 탭_루트에서_바꾸면_루트를_남기고_쌓는다() {
        navigator.replace(DetailA)

        assertEquals(listOf(TabA, DetailA), state.currentSubStack.toList())
    }

    @Test
    fun 뒤로_가면_현재_탭의_이전_화면으로_간다() {
        navigator.navigate(DetailA)
        navigator.goBack()

        assertEquals(TabA, state.currentKey)
    }

    @Test
    fun 시작이_아닌_탭의_루트에서_뒤로_가면_이전_탭으로_간다() {
        navigator.navigate(TabB)
        navigator.goBack()

        assertEquals(TabA, state.currentTopLevelKey)
    }

    @Test
    fun 시작_탭의_루트에서는_뒤로_가도_상태가_바뀌지_않는다() {
        navigator.goBack()

        assertEquals(TabA, state.currentKey)
        assertEquals(listOf<NavKey>(TabA), state.topLevelStack.toList())
    }

    @Test
    fun navigateAndClear는_모든_백스택을_비우고_새_시작점이_된다() {
        navigator.navigate(DetailA)
        navigator.navigate(TabB)
        navigator.navigate(DetailB)
        navigator.navigateAndClear(Splash)

        assertEquals(listOf<NavKey>(Splash), state.topLevelStack.toList())
        assertEquals(Splash, state.startKey)
        assertEquals(listOf<NavKey>(Splash), state.subStacks.getValue(Splash).toList())
        assertEquals(emptyList(), state.subStacks.getValue(TabA).toList())
        assertEquals(emptyList(), state.subStacks.getValue(TabB).toList())
    }

    @Test
    fun navigateAndClear로_비워진_탭에_다시_들어가면_루트부터_새로_시작한다() {
        navigator.navigate(DetailA)
        navigator.navigate(TabB)
        navigator.navigateAndClear(Splash)

        navigator.navigateAndClear(TabA)
        assertEquals(listOf<NavKey>(TabA), state.currentSubStack.toList())

        navigator.navigate(TabB)
        assertEquals(TabB, state.currentKey)
        assertEquals(listOf<NavKey>(TabB), state.currentSubStack.toList())
    }

    @Test
    fun navigateAndClear는_새_시작_탭의_루트_위만_비운다() {
        navigator.navigate(DetailA)
        navigator.navigateAndClear(TabA)

        assertEquals(listOf<NavKey>(TabA), state.subStacks.getValue(TabA).toList())
    }

    @Test
    fun navigateAndClear_뒤에는_뒤로_가도_이전_화면으로_돌아오지_않는다() {
        navigator.navigateAndClear(TabB)
        navigator.goBack()

        assertEquals(TabB, state.currentKey)
        assertEquals(listOf<NavKey>(TabB), state.topLevelStack.toList())
    }

    @Test
    fun 등록되지_않은_키로는_navigateAndClear할_수_없다() {
        assertFailsWith<IllegalArgumentException> { navigator.navigateAndClear(DetailA) }
    }
}

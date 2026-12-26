package com.proov.proov.core.navigation

import androidx.navigation3.runtime.NavKey

/**
 * 화면 이동의 유일한 진입점이다. feature는 백스택을 직접 조작하지 않고 이 클래스를 통해서만 이동한다.
 */
class Navigator(val state: NavigationState) {

    /** 현재 탭의 키이면 탭 루트까지 되돌리고, 다른 탭의 키이면 탭을 전환하며, 그 외에는 현재 탭에 쌓는다. */
    fun navigate(
        key: NavKey,
    ) {
        when (key) {
            state.currentTopLevelKey -> popToRoot()
            in state.topLevelKeys -> switchTab(key)
            else -> push(key)
        }
    }

    /**
     * 모든 백스택을 비우고 [key]를 새 시작점으로 삼는다. 뒤로 가도 이전 화면으로 돌아오지 않는다.
     * 다른 탭은 루트까지 비워 그 탭의 ViewModel이 정리되고, 다음에 들어갈 때 새로 만들어진다.
     * 스플래시에서 홈으로 가거나 로그아웃으로 로그인에 돌아가는 경우에 쓴다.
     *
     * @param key [NavigationState.topLevelKeys]에 등록된 키여야 한다.
     */
    fun navigateAndClear(
        key: NavKey,
    ) {
        require(key in state.topLevelKeys) { "$key 는 최상위 키로 등록되어 있지 않다" }
        state.subStacks.forEach { (topLevelKey, stack) ->
            if (topLevelKey == key) stack.trimToRoot() else stack.clear()
        }
        state.topLevelStack.apply {
            clear()
            add(key)
        }
        state.currentSubStack.fillRootIfEmpty(key)
    }

    /**
     * 현재 탭의 맨 위 화면을 [key]로 바꾼다. 뒤로 가면 바뀐 화면이 아니라 그 이전 화면으로 돌아간다.
     * 입장을 마친 초대 코드 화면처럼 다시 돌아오면 안 되는 화면을 떠날 때 쓴다. 탭 루트는 바꾸지 않고 [key]를 쌓는다.
     */
    fun replace(
        key: NavKey,
    ) {
        state.currentSubStack.apply {
            if (size > 1) removeAt(lastIndex)
            remove(key)
            add(key)
        }
    }

    /** 시작 키의 루트에서는 아무 일도 하지 않는다. 이전 화면이 없으면 시스템이 앱을 종료한다. */
    fun goBack() {
        when (state.currentKey) {
            state.startKey -> Unit
            state.currentTopLevelKey -> state.topLevelStack.removeLastOrNull()
            else -> state.currentSubStack.removeLastOrNull()
        }
    }

    private fun push(
        key: NavKey,
    ) {
        state.currentSubStack.apply {
            // 이미 있으면 맨 위로 옮겨 같은 화면이 중복되지 않게 한다
            remove(key)
            add(key)
        }
    }

    private fun switchTab(
        key: NavKey,
    ) {
        state.topLevelStack.apply {
            if (key == state.startKey) clear() else remove(key)
            add(key)
        }
        state.currentSubStack.fillRootIfEmpty(key)
    }

    private fun popToRoot() {
        state.currentSubStack.trimToRoot()
    }

    private fun MutableList<NavKey>.trimToRoot() {
        if (size > 1) subList(1, size).clear()
    }

    /** [navigateAndClear]로 비워진 탭에 다시 들어갈 때 루트를 채운다. */
    private fun MutableList<NavKey>.fillRootIfEmpty(
        root: NavKey,
    ) {
        if (isEmpty()) add(root)
    }
}

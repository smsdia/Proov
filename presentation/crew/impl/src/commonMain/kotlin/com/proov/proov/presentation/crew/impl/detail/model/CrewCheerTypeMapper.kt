package com.proov.proov.presentation.crew.impl.detail.model

import com.proov.proov.domain.promise.cheer.model.CheerType
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.toImmutableMap

/** 서버 응원 종류에 대응하는 화면의 응원 종류. */
internal fun CheerType.toCrewCheerType(): CrewCheerType = CrewCheerType.entries.first { it.cheerType == this }

/** 서버의 응원 종류별 횟수를 화면 노출 순서([CrewCheerType] 선언 순서)로 정렬한 맵. 받은 적 없는 종류는 빠진다. */
internal fun Map<CheerType, Int>.toCheerCounts(): ImmutableMap<CrewCheerType, Int> {
    val counts = entries.associate { (type, count) -> type.toCrewCheerType() to count }
    return CrewCheerType.entries.mapNotNull { type -> counts[type]?.let { type to it } }.toMap().toImmutableMap()
}

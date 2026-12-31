package com.proov.proov.data.promise.cheer.remote.dto.response

import com.proov.proov.domain.promise.cheer.model.CheerType
import com.proov.proov.domain.promise.cheer.model.ReceivedCheer
import kotlinx.serialization.Serializable

/** 공약이 받은 응원 목록. 탭 개수는 보여 줄 수 있는 종류만 더해야 하므로 서버 합계(`receivedCheerCount`)는 읽지 않는다. */
@Serializable
internal data class ReceivedCheerListResponse(val cheers: List<ReceivedCheerResponse>)

/** 받은 응원의 종류별 합계. 마지막 수신 시각은 서버가 정렬에만 쓰므로 읽지 않는다. */
@Serializable
internal data class ReceivedCheerResponse(val cheerType: String, val receivedCount: Long)

/** 서버 순서를 지키고, 모르는 응원 종류는 보여 줄 수 없으므로 뺀다. */
internal fun ReceivedCheerListResponse.toDomain(): List<ReceivedCheer> = cheers.mapNotNull { cheer ->
    cheer.cheerType.toCheerTypeOrNull()?.let { ReceivedCheer(type = it, count = cheer.receivedCount.toInt()) }
}

/** 서버 응원 종류 문자열. 모르는 값이면 `null`. */
internal fun String.toCheerTypeOrNull(): CheerType? = CheerType.entries.firstOrNull { it.name == this }

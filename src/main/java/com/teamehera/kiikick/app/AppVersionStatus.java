package com.teamehera.kiikick.app;

import io.swagger.v3.oas.annotations.media.Schema;

public record AppVersionStatus(
        @Schema(example = "1.10.0", nullable = true, description = "최신 iOS 출시 버전. 설정 전에는 null")
        String latestVersion,

        @Schema(example = "true", description = "설치 버전이 최신 출시 버전보다 낮으면 true")
        boolean forceUpdateRequired
) {
}

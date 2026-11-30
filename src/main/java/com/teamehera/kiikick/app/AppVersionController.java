package com.teamehera.kiikick.app;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

@RestController
public class AppVersionController {

    private final AppVersionService appVersionService;

    public AppVersionController(AppVersionService appVersionService) {
        this.appVersionService = appVersionService;
    }

    @Operation(summary = "iOS 앱 버전 확인", description = "최신 출시 버전과 강제 업데이트 필요 여부를 조회합니다.")
    @ApiResponse(responseCode = "200", description = "버전 확인 성공")
    @ApiResponse(responseCode = "400", description = "version 파라미터 누락 또는 형식 오류",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = InvalidVersion.class)))
    @SecurityRequirements
    @GetMapping("/api/v1/app/version")
    public ResponseEntity<AppVersionStatus> check(
            @Parameter(description = "설치된 앱의 CFBundleShortVersionString", example = "1.9.0")
            @RequestParam("version") @Pattern(regexp = AppVersionService.VERSION_FORMAT) String version
    ) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(appVersionService.check(version));
    }

    @ExceptionHandler({MissingServletRequestParameterException.class, HandlerMethodValidationException.class})
    public ResponseEntity<InvalidVersion> handleInvalidVersion() {
        return ResponseEntity.badRequest()
                .body(new InvalidVersion("version은 점으로 구분된 세 개의 숫자(예: 1.0.0)로 입력해주세요."));
    }

    public record InvalidVersion(String message) {
    }
}

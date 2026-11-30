package com.teamehera.kiikick.app;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.sql.init.mode=never",
        "kiikick.app.ios.latest-version=1.10.2"
})
@AutoConfigureMockMvc
class AppVersionControllerTest {

    private static final String PATH = "/api/v1/app/version";

    @Autowired
    private MockMvc mockMvc;

    @ParameterizedTest
    @CsvSource({
            "0.99.99, true",
            "1.9.99, true",
            "1.10.1, true",
            "1.10.2, false",
            "1.10.3, false",
            "2.0.0, false"
    })
    void 인증_없이_설치_버전과_최신_출시_버전을_숫자로_비교한다(String version, boolean required) throws Exception {
        mockMvc.perform(get(PATH).param("version", version))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.latestVersion").value("1.10.2"))
                .andExpect(jsonPath("$.forceUpdateRequired").value(required));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "1.10", "v1.10.2", "1.10.2-beta", "1.10.-2", "1.10.2.3", "1.10.2 "})
    void 잘못된_버전은_400이다(String version) throws Exception {
        mockMvc.perform(get(PATH).param("version", version))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isString());
    }

    @Test
    void 버전을_생략하면_400이다() throws Exception {
        mockMvc.perform(get(PATH))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isString());
    }

    @Test
    void Swagger에_버전_조회가_공개_API로_표시된다() throws Exception {
        String operation = "$.paths['" + PATH + "'].get";
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(operation + ".security").isEmpty())
                .andExpect(jsonPath(operation + ".parameters[0].name").value("version"))
                .andExpect(jsonPath(operation + ".parameters[0].required").value(true))
                .andExpect(jsonPath(operation + ".responses['400'].content['application/json']").exists());
    }

    @Test
    void 버전_경로의_POST는_인증_예외가_아니다() throws Exception {
        mockMvc.perform(post(PATH))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 최신_출시_버전이_설정되기_전에는_업데이트를_강제하지_않는다() {
        assertThat(new AppVersionService("").check("1.0.0"))
                .isEqualTo(new AppVersionStatus(null, false));
    }

    @Test
    void 잘못된_최신_출시_버전으로_서비스를_시작할_수_없다() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new AppVersionService("1.10"))
                .withMessageContaining("kiikick.app.ios.latest-version");
    }
}

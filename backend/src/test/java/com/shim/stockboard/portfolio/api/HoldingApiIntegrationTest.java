package com.shim.stockboard.portfolio.api;

import com.shim.stockboard.TestcontainersConfiguration;
import com.shim.stockboard.portfolio.domain.HoldingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 실제 PostgreSQL(Testcontainers) 위에서 HTTP 요청부터 DB 까지 전 구간을 검증한다.
 * 테스트에 @Transactional 을 걸지 않는다. 롤백 테스트는 flush 가 일어나지 않아
 * DB 제약조건과 @PreUpdate 를 실제로 검증하지 못하기 때문. 대신 매 테스트 전에 테이블을 비운다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class HoldingApiIntegrationTest {

    @Autowired
    MockMvcTester mvc;

    @Autowired
    HoldingRepository holdingRepository;

    @BeforeEach
    void cleanUp() {
        holdingRepository.deleteAllInBatch();
    }

    private static final String SAMSUNG = """
            {
              "assetType": "KR_STOCK",
              "symbol": "005930",
              "name": "삼성전자",
              "quantity": 10,
              "averagePrice": 71500
            }
            """;

    @Test
    void 종목을_등록하면_201과_Location_헤더를_돌려준다() {
        MvcTestResult result = post(SAMSUNG);

        assertThat(result)
                .hasStatus(HttpStatus.CREATED)
                .bodyJson()
                .extractingPath("$.currency").isEqualTo("KRW");
        assertThat(result.getResponse().getHeader("Location"))
                .matches("http://localhost/api/holdings/\\d+");
    }

    @Test
    void 등록_조회_수정_삭제_전체_흐름() {
        String location = pathOf(post(SAMSUNG));

        assertThat(mvc.get().uri(location))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.costBasis").asNumber().satisfies(n ->
                        assertThat(n.doubleValue()).isEqualTo(715000.0));

        assertThat(mvc.put().uri(location)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "name": "삼성전자", "quantity": 20, "averagePrice": 70000 }
                        """))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.costBasis").asNumber().satisfies(n ->
                        assertThat(n.doubleValue()).isEqualTo(1400000.0));

        assertThat(mvc.delete().uri(location)).hasStatus(HttpStatus.NO_CONTENT);
        assertThat(mvc.get().uri(location)).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void 같은_종목을_두번_등록하면_409() {
        post(SAMSUNG);

        assertThat(post(SAMSUNG))
                .hasStatus(HttpStatus.CONFLICT)
                .bodyJson()
                .extractingPath("$.title").isEqualTo("중복 종목");
    }

    @Test
    void 수량이_0이면_400_Problem_Details() {
        assertThat(post("""
                {
                  "assetType": "US_STOCK",
                  "symbol": "AAPL",
                  "name": "Apple",
                  "quantity": 0,
                  "averagePrice": 230.5
                }
                """))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
    }

    @Test
    void 없는_종목을_조회하면_404() {
        assertThat(mvc.get().uri("/api/holdings/{id}", 999_999))
                .hasStatus(HttpStatus.NOT_FOUND)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
    }

    private MvcTestResult post(String json) {
        return mvc.post().uri("/api/holdings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
                .exchange();
    }

    private static String pathOf(MvcTestResult result) {
        return URI.create(result.getResponse().getHeader("Location")).getPath();
    }
}

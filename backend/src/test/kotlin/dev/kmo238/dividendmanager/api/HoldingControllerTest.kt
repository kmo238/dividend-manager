package dev.kmo238.dividendmanager.api

import dev.kmo238.dividendmanager.domain.Holding
import dev.kmo238.dividendmanager.repository.HoldingRepository
import org.hamcrest.Matchers.containsInAnyOrder
import org.hamcrest.Matchers.contains
import org.hamcrest.Matchers.containsString
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.springframework.http.MediaType
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class HoldingControllerTest @Autowired constructor(
    private val mockMvc: MockMvc,
    private val holdingRepository: HoldingRepository
) {
    @BeforeEach
    fun setUp() {
        holdingRepository.deleteAll()
    }

    @Test
    @DisplayName("銘柄を登録すると201が返る")
    fun createHoldingReturns201() {
        mockMvc.perform(
            post("/api/holdings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
            {
              "code": "1234",
              "name": "テスト銘柄",
              "shares": 100
            }
            """.trimIndent()
                )
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.code").value("1234"))
    }

    @Test
    @DisplayName("すでに登録済みの銘柄コードを登録しようとすると409が返る")
    fun createExistsHoldingReturns409() {
        // 事前準備
        holdingRepository.save(
            Holding().apply { code = "1000"; name = "銘柄１"; shares = 100 }
        )
        mockMvc.perform(
            post("/api/holdings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
            {
              "code": "1000",
              "name": "テスト銘柄",
              "shares": 100
            }
            """.trimIndent()
                )
        )
            .andExpect(status().isConflict)
    }

    @ParameterizedTest(name = "code={0}, name={1}, shares={2}")
    @CsvSource(
        "ABC,テスト銘柄, 100", // codeが不正なパターン
        "1234,'',100",               // nameが不正なパターン
        "1234,テスト銘柄,0"           // sharesが不正なパターン
    )
    @DisplayName("不正な値で登録しようとすると400が返る")
    fun createInvalidHoldingReturns400(
        code: String,
        name: String,
        shares: Int
    ) {
        mockMvc.perform(
            post("/api/holdings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                            {
                             "code": "$code",
                             "name": "$name",
                             "shares": $shares
                            }
                        """.trimIndent()
                )
        ).andExpect(status().isBadRequest)
    }

    @Test
    @DisplayName("一覧取得で登録済みの銘柄がすべて返る")
    fun getAllHoldingsReturns200AndAllCodesExist() {
        // 2件登録しておく
        val saveHoldings = holdingRepository.saveAll(
            listOf(
                Holding().apply { code = "1000"; name = "銘柄１"; shares = 10 },
                Holding().apply { code = "2000"; name = "銘柄２"; shares = 20 })
        )
        mockMvc.perform(
            get("/api/holdings")
        ).andExpect(
            status().isOk
        ).andExpect(
            jsonPath("$.length()").value(saveHoldings.size)
        ).andExpect(
            jsonPath(
                "$[*].code", containsInAnyOrder(
                    *saveHoldings.map { it.code }.toTypedArray()
                )
            )
        ).andExpect(
            jsonPath("[?(@.code == '1000')].name", contains("銘柄１"))
        ).andExpect(
            jsonPath("[?(@.code == '1000')].shares", contains(10))
        )
    }

    @Test
    @DisplayName("一覧取得時にデータがない場合、空の配列が返る")
    fun getAllHoldingsWhenEmptyReturns200AndEmptyArray() {
        mockMvc.perform(
            get("/api/holdings")
        ).andExpect(status().isOk)
            .andExpect(jsonPath("$").isArray)
            .andExpect(jsonPath("$").isEmpty)
    }

    @Test
    @DisplayName("銘柄情報を更新すると200が返る")
    fun updateHoldingReturns200() {
        val saved = holdingRepository.save(Holding().apply { code = "1234"; name = "銘柄１"; shares = 123 })
        mockMvc.perform(
            put("/api/holdings/${saved.id}")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                            {
                             "code": "1234",
                             "name": "銘柄更新",
                             "shares": 333
                            }
                        """.trimIndent()
                )
        ).andExpect(status().isOk)
            .andExpect(jsonPath("$.name").value("銘柄更新"))
            .andExpect(jsonPath("$.shares").value(333))
    }

    @Test
    @DisplayName("存在しないidを指定すると404が返る")
    fun updateHoldingWithNonexistentIdReturns404() {
        mockMvc.perform(
            put("/api/holdings/100")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                            {
                             "code": "1234",
                             "name": "銘柄更新",
                             "shares": 333
                            }
                        """.trimIndent()
                )
        ).andExpect(status().isNotFound)
    }

    @Test
    @DisplayName("ほかの銘柄で使用中のコードへ更新すると409が返る")
    fun updateHoldingToExistingCodeReturns409() {
        val holding1 = holdingRepository.save(Holding().apply { code = "1234"; name = "銘柄１"; shares = 123 })
        val holding2 = holdingRepository.save(Holding().apply { code = "5678"; name = "銘柄２"; shares = 654 })
        mockMvc.perform(
            put("/api/holdings/${holding1.id}")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                            {
                             "code": "${holding2.code}",
                             "name": "銘柄更新",
                             "shares": 333
                            }
                        """.trimIndent()
                )
        ).andExpect(status().isConflict)
    }

    @Test
    @DisplayName("銘柄を削除すると204が返る")
    fun deleteHoldingReturns204() {
        val saved = holdingRepository.save(Holding().apply { code = "1234"; name = "銘柄１"; shares = 100 })
        mockMvc.perform(
            delete("/api/holdings/${saved.id}")
        ).andExpect(status().isNoContent)

        // 消えていることを確認
        mockMvc.perform(
            get("/api/holdings")
        ).andExpect(status().isOk)
            .andExpect(jsonPath("$").isArray)
            .andExpect(jsonPath("$").isEmpty)

    }

    @Test
    @DisplayName("削除済みの銘柄を再度削除すると404が返る")
    fun deleteAlreadyDeletedHoldingReturns404() {
        val saved = holdingRepository.save(Holding().apply { code = "1234"; name = "銘柄１"; shares = 100 })
        mockMvc.perform(
            delete("/api/holdings/${saved.id}")
        ).andExpect(status().isNoContent)

        // 同じidのレコードを削除
        mockMvc.perform(
            delete("/api/holdings/${saved.id}")
        ).andExpect(status().isNotFound)
    }

    @Test
    @DisplayName("idを指定すると保有銘柄が返る")
    fun getHoldingByIdReturnsHolding() {
        val saved = holdingRepository.save(Holding().apply { code = "1234"; name = "銘柄１"; shares = 100 })
        mockMvc.perform(
            get("/api/holdings/${saved.id}")
        ).andExpect(status().isOk)
            .andExpect(jsonPath("$.code").value(saved.code))
            .andExpect(jsonPath("$.name").value(saved.name))
            .andExpect(jsonPath("$.shares").value(saved.shares))
    }

    @Test
    @DisplayName("存在しないidを指定すると404が返る")
    fun getHoldingWithNonexistentIdReturns404() {
        mockMvc.perform(
            get("/api/holdings/100")
        ).andExpect(status().isNotFound)
            .andExpect(jsonPath("$.message",containsString("id=100")))
    }
}
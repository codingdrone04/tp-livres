package com.xenfroz.books

import io.cucumber.java.Before
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import io.kotest.matchers.shouldBe
import io.restassured.RestAssured
import io.restassured.http.ContentType
import io.restassured.RestAssured.given
import io.restassured.response.ValidatableResponse
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate

class BookStepDefs {

    @LocalServerPort
    private var port: Int? = 0

    @Autowired
    private lateinit var namedParameterJdbcTemplate: NamedParameterJdbcTemplate

    private lateinit var lastBookResult: ValidatableResponse
    private var lastCreationStatusCode: Int = 0

    @Before
    fun setup() {
        RestAssured.baseURI = "http://localhost:$port"
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails()
        namedParameterJdbcTemplate.update("DELETE FROM book", MapSqlParameterSource())
    }

    @Given("the user creates the book {string} written by {string}")
    fun createBook(title: String, author: String) {
        given()
            .contentType(ContentType.JSON)
            .and()
            .body(
                """
                {
                    "title": "$title",
                    "author": "$author"
                }
                """.trimIndent()
            )
            .`when`()
            .post("/books")
            .then()
            .statusCode(201)
    }

    @When("the user gets all books")
    fun getAllBooks() {
        lastBookResult = given()
            .`when`()
            .get("/books")
            .then()
            .statusCode(200)
    }

    @Given("the user reserves the book {string}")
    fun reserveBook(title: String) {
        given()
            .`when`()
            .post("/books/{title}/reserve", title)
            .then()
            .statusCode(204)
    }

    @When("the user tries to reserve the book {string}")
    fun tryToReserveBook(title: String) {
        lastCreationStatusCode = given()
            .`when`()
            .post("/books/{title}/reserve", title)
            .then()
            .extract().statusCode()
    }

    @Then("the book {string} should be reserved")
    fun bookShouldBeReserved(title: String) {
        val body = lastBookResult.extract().body().jsonPath()
        body.getBoolean("find { it.title == '$title' }.reserved") shouldBe true
    }

    @Then("the reservation should be rejected with a conflict")
    fun reservationShouldBeRejectedWithConflict() {
        lastCreationStatusCode shouldBe 409
    }

    @Then("the reservation should be rejected as not found")
    fun reservationShouldBeRejectedAsNotFound() {
        lastCreationStatusCode shouldBe 404
    }

    @When("the user tries to create a book with a blank title")
    fun tryToCreateBookWithBlankTitle() {
        lastCreationStatusCode = given()
            .contentType(ContentType.JSON)
            .and()
            .body(
                """
                {
                    "title": " ",
                    "author": "Voltaire"
                }
                """.trimIndent()
            )
            .`when`()
            .post("/books")
            .then()
            .extract().statusCode()
    }

    @Then("the creation should be rejected")
    fun creationShouldBeRejected() {
        lastCreationStatusCode shouldBe 400
    }

    @Then("the list of books should be empty")
    fun listShouldBeEmpty() {
        given()
            .`when`()
            .get("/books")
            .then()
            .statusCode(200)
            .extract().body().jsonPath().getList<Any>("$").size shouldBe 0
    }

    @Then("the list should contain the following books in the same order")
    fun shouldHaveListOfBooks(payload: List<Map<String, Any>>) {
        val expectedTitles = payload.map { it["title"] }
        val expectedAuthors = payload.map { it["author"] }

        val body = lastBookResult.extract().body().jsonPath()
        body.getList<String>("title") shouldBe expectedTitles
        body.getList<String>("author") shouldBe expectedAuthors
    }
}

package com.hasancbngl.markdownapp.core.domain.util

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNull
import assertk.assertions.isSameInstanceAs
import assertk.assertions.isTrue
import assertk.assertions.messageContains
import kotlin.test.Test

class ResultTest {

    private enum class TestError : Error { FIRST, SECOND }

    private fun success(value: Int): Result<Int, TestError> = Result.Success(value)
    private fun failure(error: TestError): Result<Int, TestError> = Result.Error(error)

    @Test
    fun `map transforms the data of a success`() {
        assertThat(success(2).map { it * 10 }).isEqualTo(Result.Success(20))
    }

    @Test
    fun `map keeps the exact error and never invokes the transform`() {
        var invoked = false

        val result = failure(TestError.SECOND).map { invoked = true; it.toString() }

        assertThat(result).isEqualTo(Result.Error(TestError.SECOND))
        assertThat(invoked).isEqualTo(false)
    }

    @Test
    fun `map can change the data type to a nullable value`() {
        val result: Result<String?, TestError> = success(1).map { null }

        assertThat((result as Result.Success).data).isNull()
    }

    @Test
    fun `map does not swallow an exception thrown by the transform`() {
        assertFailure { success(1).map { error("boom") } }
            .isInstanceOf<IllegalStateException>()
            .messageContains("boom")
    }

    @Test
    fun `onSuccess runs exactly once with the data and returns the same instance`() {
        val original = success(7)
        val seen = mutableListOf<Int>()

        val returned = original.onSuccess { seen += it }

        assertThat(seen).containsExactly(7)
        assertThat(returned).isSameInstanceAs(original)
    }

    @Test
    fun `onSuccess fires for a success whose data is null`() {
        val original: Result<String?, TestError> = Result.Success(null)
        var fired = false

        original.onSuccess { fired = true }

        assertThat(fired).isTrue()
    }

    @Test
    fun `onSuccess is skipped for an error and returns the same instance`() {
        val original = failure(TestError.FIRST)
        val seen = mutableListOf<Int>()

        val returned = original.onSuccess { seen += it }

        assertThat(seen).isEmpty()
        assertThat(returned).isSameInstanceAs(original)
    }

    @Test
    fun `onFailure runs exactly once with the error and returns the same instance`() {
        val original = failure(TestError.SECOND)
        val seen = mutableListOf<TestError>()

        val returned = original.onFailure { seen += it }

        assertThat(seen).containsExactly(TestError.SECOND)
        assertThat(returned).isSameInstanceAs(original)
    }

    @Test
    fun `onFailure is skipped for a success and returns the same instance`() {
        val original = success(1)
        val seen = mutableListOf<TestError>()

        val returned = original.onFailure { seen += it }

        assertThat(seen).isEmpty()
        assertThat(returned).isSameInstanceAs(original)
    }

    @Test
    fun `chaining onSuccess and onFailure fires only the matching branch`() {
        val calls = mutableListOf<String>()

        success(1)
            .onSuccess { calls += "success" }
            .onFailure { calls += "failure" }
        failure(TestError.FIRST)
            .onSuccess { calls += "success" }
            .onFailure { calls += "failure" }

        assertThat(calls).containsExactly("success", "failure")
    }

    @Test
    fun `asEmptyResult drops the data of a success`() {
        assertThat(success(42).asEmptyResult()).isEqualTo(Result.Success(Unit))
    }

    @Test
    fun `asEmptyResult keeps the error`() {
        assertThat(failure(TestError.FIRST).asEmptyResult())
            .isEqualTo(Result.Error(TestError.FIRST))
    }
}

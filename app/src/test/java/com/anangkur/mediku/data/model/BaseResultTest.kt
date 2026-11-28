package com.anangkur.mediku.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BaseResultTest {

    @Test
    fun `success carries data and no message`() {
        val result = BaseResult.success("payload")

        assertEquals(BaseResult.Status.SUCCESS, result.status)
        assertEquals("payload", result.data)
        assertNull(result.message)
    }

    @Test
    fun `error carries message and null data by default`() {
        val result = BaseResult.error<String>("network down")

        assertEquals(BaseResult.Status.ERROR, result.status)
        assertNull(result.data)
        assertEquals("network down", result.message)
    }

    @Test
    fun `error keeps partial data when supplied`() {
        val result = BaseResult.error("stale cache", listOf("cached"))

        assertEquals(BaseResult.Status.ERROR, result.status)
        assertEquals(listOf("cached"), result.data)
        assertEquals("stale cache", result.message)
    }

    @Test
    fun `loading is neither success nor error`() {
        val result = BaseResult.loading<Int>()

        assertEquals(BaseResult.Status.LOADING, result.status)
        assertNull(result.data)
        assertNull(result.message)
    }
}

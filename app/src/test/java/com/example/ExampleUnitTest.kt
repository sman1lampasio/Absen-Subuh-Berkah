package com.example

import com.example.data.model.DashboardResponse
import com.example.util.LocationHelper
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun haversineDistance_samePointIsZero() {
        val dist = LocationHelper.calculateDistanceMeters(-6.200000, 106.816666, -6.200000, 106.816666)
        assertEquals(0.0, dist, 0.01)
    }

    @Test
    fun haversineDistance_hundredMetersApartIsAccurate() {
        // ~111m north of Monas
        val dist = LocationHelper.calculateDistanceMeters(-6.175392, 106.827153, -6.174392, 106.827153)
        assertTrue("Expected ~111m but got $dist", dist in 105.0..118.0)
    }

    @Test
    fun dashboardResponse_parsesAppsScriptJson() {
        val json = """
            {
              "ok": true,
              "date": "2026-12-16",
              "summary": {
                "totalEmployees": 10,
                "presentCount": 8,
                "onTimeCount": 7,
                "lateCount": 1,
                "checkedOutCount": 0,
                "absentCount": 2,
                "outsideRadiusCount": 1
              },
              "records": [],
              "employees": []
            }
        """.trimIndent()
        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val parsed = moshi.adapter(DashboardResponse::class.java).fromJson(json)
        assertTrue(parsed?.ok == true)
        assertEquals(8, parsed?.summary?.presentCount)
        assertEquals(1, parsed?.summary?.outsideRadiusCount)
    }
}

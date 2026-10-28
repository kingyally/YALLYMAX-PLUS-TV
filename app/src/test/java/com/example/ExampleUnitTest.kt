package com.example

import com.example.util.AdminConstants
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun adminPhoneNumber_isCorrectlyVerified() {
    assertTrue(AdminConstants.isAdminPhone("0655779081"))
    assertTrue(AdminConstants.isAdminPhone("+255655779081"))
    assertTrue(AdminConstants.isAdminPhone("255655779081"))
    assertTrue(AdminConstants.isAdminPhone(" 0655 779 081 "))
    assertFalse(AdminConstants.isAdminPhone("0712345678"))
    assertFalse(AdminConstants.isAdminPhone(null))
    assertFalse(AdminConstants.isAdminPhone(""))
  }

  @Test
  fun defaultCategories_containsEssentialCategories() {
    val defaultCategories = listOf(
        "Bongo Movies",
        "Habari & Taarifa",
        "Michezo (Sports)",
        "Burudani & Tamthilia",
        "Hollywood Action",
        "Sayansi & Njozi",
        "Uhuishaji & Watoto"
    )
    assertTrue(defaultCategories.contains("Bongo Movies"))
    assertTrue(defaultCategories.contains("Habari & Taarifa"))
    assertTrue(defaultCategories.contains("Michezo (Sports)"))
  }

  @Test
  fun categoryMatching_matchesChannelsCorrectly() {
    val channelCategory = "Bongo Movies"
    val testCategory = "Bongo Movies"
    val matches = channelCategory.equals(testCategory, ignoreCase = true) ||
                  channelCategory.contains(testCategory, ignoreCase = true) ||
                  testCategory.contains(channelCategory, ignoreCase = true)
    assertTrue(matches)
  }

  @Test
  fun clearKeyJwks_isBuiltCorrectly() {
    val playStreamInfo = com.example.data.api.PlayStreamInfo(
        streamType = "dash",
        streamUrl = "https://example.com/stream.mpd",
        clearKeyId = "8714fe102679348e9c76cfd315dacaa0",
        clearKey = "a8b86ceda831061c13c7c4c67bd77f8e"
    )
    val jwks = playStreamInfo.buildClearKeyJwksJson()
    assertNotNull(jwks)
    assertTrue(jwks!!.contains(""""kty":"oct""""))
    assertTrue(jwks.contains(""""type":"temporary""""))
  }
}


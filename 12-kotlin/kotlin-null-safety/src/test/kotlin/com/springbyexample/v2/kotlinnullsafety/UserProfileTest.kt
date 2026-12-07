package com.springbyexample.v2.kotlinnullsafety

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/**
 * Tests for the UserProfile class.
 *
 * @author Mujuzi Moses
 */
class UserProfileTest {

    @Test
    fun shouldCreateProfileWithAllProperties() {
        val profile = UserProfile(name = "Moses", email = "moses@example.com", address = Address("Kampala"))

        assertThat(profile.name).isEqualTo("Moses")
        assertThat(profile.email).isEqualTo("moses@example.com")
        assertThat(profile.address?.city).isEqualTo("Kampala")
    }

    @Test
    fun shouldCreateProfileWithNullablePropertiesSetToNull() {
        val profile = UserProfile(name = "Moses", email = null, address = null)

        assertThat(profile.name).isEqualTo("Moses")
        assertThat(profile.email).isNull()
        assertThat(profile.address).isNull()
    }
}

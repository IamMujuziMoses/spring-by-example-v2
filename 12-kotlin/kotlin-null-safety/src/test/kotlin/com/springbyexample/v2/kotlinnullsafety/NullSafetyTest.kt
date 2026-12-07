package com.springbyexample.v2.kotlinnullsafety

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.assertj.core.api.Assertions.assertThatNullPointerException
import org.junit.jupiter.api.Test

/**
 * Tests for Kotlin null-safety features.
 *
 * @author Mujuzi Moses
 */
class NullSafetyTest {

    private val nullSafety = NullSafety()

    @Test
    fun shouldReturnDisplayName() {
        assertThat(nullSafety.getDisplayName("Moses")).isEqualTo("Moses")
    }

    @Test
    fun shouldReturnDefaultDisplayNameWhenNameIsNull() {
        assertThat(nullSafety.getDisplayName(null)).isEqualTo("Guest")
    }

    @Test
    fun shouldReturnEmailLength() {
        assertThat(nullSafety.getEmailLength("moses@example.com")).isEqualTo(17)
    }

    @Test
    fun shouldReturnZeroWhenEmailIsNull() {
        assertThat(nullSafety.getEmailLength(null)).isZero()
    }

    @Test
    fun shouldReturnCityFromProfile() {
        val profile = UserProfile("Moses", null, Address("Kampala"))

        assertThat(nullSafety.getCity(profile)).isEqualTo("Kampala")
    }

    @Test
    fun shouldReturnNullWhenProfileOrAddressIsMissing() {
        val profileWithoutAddress = UserProfile("Moses", null, null)

        assertThat(nullSafety.getCity(null)).isNull()
        assertThat(nullSafety.getCity(profileWithoutAddress)).isNull()
    }

    @Test
    fun shouldReturnProfileName() {
        val profile = UserProfile("Moses", null, null)

        assertThat(nullSafety.getNameOrDefault(profile)).isEqualTo("Moses")
    }

    @Test
    fun shouldReturnDefaultNameWhenProfileIsNull() {
        assertThat(nullSafety.getNameOrDefault(null)).isEqualTo("Guest")
    }

    @Test
    fun shouldReturnUppercaseName() {
        assertThat(nullSafety.getUppercaseName("Moses")).isEqualTo("MOSES")
    }

    @Test
    fun shouldReturnNullWhenUppercaseNameIsNull() {
        assertThat(nullSafety.getUppercaseName(null)).isNull()
    }

    @Test
    fun shouldParseValidInteger() {
        assertThat(nullSafety.parseInteger("30"))
            .isEqualTo(30)
    }

    @Test
    fun shouldReturnNullWhenIntegerCannotBeParsed() {
        assertThat(nullSafety.parseInteger("unknown")).isNull()
    }

    @Test
    fun shouldReturnNullWhenIntegerInputIsNull() {
        assertThat(nullSafety.parseInteger(null)).isNull()
    }

    @Test
    fun shouldReturnStringWhenSafeCastSucceeds() {
        assertThat(nullSafety.getStringValue("Kotlin")).isEqualTo("Kotlin")
    }

    @Test
    fun shouldReturnNullWhenSafeCastFails() {
        assertThat(nullSafety.getStringValue(42)).isNull()
    }

    @Test
    fun shouldRemoveNullValuesFromCollection() {
        val names = listOf("Moses", null, "Sarah", null, "John")

        assertThat(nullSafety.getNonNullNames(names)).containsExactly("Moses", "Sarah", "John")
    }

    @Test
    fun shouldReturnNameWhenItIsNotNull() {
        assertThat(nullSafety.requireName("Moses")).isEqualTo("Moses")
    }

    @Test
    fun shouldThrowExceptionWhenRequiredNameIsNull() {
        assertThatIllegalArgumentException().isThrownBy { nullSafety.requireName(null) }
            .withMessage("Name must not be null.")
    }

    @Test
    fun shouldReturnValueWhenForceUnwrappingNonNullValue() {
        assertThat(nullSafety.forceUnwrap("Kotlin")).isEqualTo("Kotlin")
    }

    @Test
    fun shouldThrowExceptionWhenForceUnwrappingNullValue() {
        assertThatNullPointerException().isThrownBy { nullSafety.forceUnwrap(null) }
    }
}

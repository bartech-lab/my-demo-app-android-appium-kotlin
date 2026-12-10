package io.github.bartechlab.mda.tests

import io.github.bartechlab.mda.data.Users
import io.github.bartechlab.mda.support.BaseTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

class LoginTest : BaseTest() {

    @Test
    @Tag("P1")
    fun `L1 standard user logs in and the menu offers log out`() {
        val catalogAfterLogin = catalog.header.openMenu().openLogin().loginAs(Users.standard)

        assertEquals("Log Out", catalogAfterLogin.header.openMenu().logOutItemText())
    }

    @Test
    @Tag("P1")
    fun `L2 locked out user is refused with a message`() {
        val login = catalog.header.openMenu().openLogin()
            .loginExpectingError(Users.lockedOut.username, Users.lockedOut.password)

        assertEquals("Sorry this user has been locked out.", login.passwordError())
    }

    @Test
    @Tag("P2")
    fun `L3 login without a username asks for the username`() {
        val login = catalog.header.openMenu().openLogin()
            .loginExpectingError(username = "", password = Users.standard.password)

        assertEquals("Username is required", login.usernameError())
    }

    @Test
    @Tag("P2")
    fun `L4 login without a password asks for the password`() {
        val login = catalog.header.openMenu().openLogin()
            .loginExpectingError(username = Users.standard.username, password = "")

        assertEquals("Enter Password", login.passwordError())
    }

    @Test
    @Disabled("Defect D1 in the README: the app accepts any password. Enable when it is fixed.")
    @Tag("P1")
    fun `L5 wrong password is refused`() {
        val login = catalog.header.openMenu().openLogin()
            .loginExpectingError(username = Users.standard.username, password = "not-the-password")

        // The exact wording is not specified; any message under the password field counts as a refusal.
        assertTrue(login.passwordError().isNotBlank())
    }
}

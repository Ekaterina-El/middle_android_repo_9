package ru.yandex.loginapp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    private lateinit var viewModel: LoginViewModel
    private val dispatcher by lazy { StandardTestDispatcher() }

    @Before
    fun setUp() {
        viewModel = LoginViewModel()
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `check EmptyFieldsError if email and password is empty`() = runTest {
        viewModel.login(email = "", password = "")
        val currentState = viewModel.state.value
        val expectedState = LoginScreenState.EmptyFieldsError

        advanceUntilIdle()
        Assert.assertEquals(expectedState, currentState)
    }

    @Test
    fun `check EmailValidationError if email is incorrect`() = runTest {
        viewModel.login(email = "1234", password = "1234")
        val currentState = viewModel.state.value
        val expectedState = LoginScreenState.EmailValidationError

        advanceUntilIdle()
        Assert.assertEquals(expectedState, currentState)
    }

    @Test
    fun `check Login if user data is valid`() = runTest {
        viewModel.login(
            email = "test@gmail.com",
            password = "test"
        )

        val expectedState = LoginScreenState.Loading

        advanceTimeBy(1.seconds)
        val currentState = viewModel.state.value

        Assert.assertEquals(expectedState, currentState)
    }

    @Test
    fun `check Login and Success if user data is valid`() = runTest {
        viewModel.login(
            email = "test@gmail.com",
            password = "test"
        )

        val expectedState = LoginScreenState.Loading

        advanceTimeBy(1.seconds)
        val currentState = viewModel.state.value
        Assert.assertEquals(expectedState, currentState)

        advanceUntilIdle()
        Assert.assertEquals(LoginScreenState.Success, viewModel.state.value)
    }
}
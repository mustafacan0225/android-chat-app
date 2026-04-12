package com.mustafacan.core.domain.usecase.datastore

import com.mustafacan.core.domain.repository.datastore.UserLocalRepository
import com.mustafacan.core.model.auth.AuthUser
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify

@RunWith(MockitoJUnitRunner::class)
class SaveLocalUserUseCaseTest {

    @Mock
    private lateinit var userLocalRepository: UserLocalRepository

    private lateinit var saveLocalUserUseCase: SaveLocalUserUseCase

    @Before
    fun setUp() {
        saveLocalUserUseCase = SaveLocalUserUseCase(userLocalRepository)
    }

    @Test
    fun `invoke should call saveUser on repository with correct user`() = runTest {
        val authUser = AuthUser(id = "1", username = "test", email = "test@test.com")

        saveLocalUserUseCase.invoke(authUser)

        verify(userLocalRepository).saveUser(authUser)
    }
}
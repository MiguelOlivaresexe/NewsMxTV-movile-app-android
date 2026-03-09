package com.newsmxtv.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newsmxtv.app.data.model.UserDto
import com.newsmxtv.app.data.remote.UsersApi
import com.newsmxtv.app.data.repository.Result
import com.newsmxtv.app.data.repository.safeApiCall
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val isLoading: Boolean = false,
    val user: UserDto? = null,
    val isSaving: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val usersApi: UsersApi,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = safeApiCall { usersApi.getProfile().data }) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, user = result.data)
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = result.message)
                }
            }
        }
    }

    fun updateProfile(displayName: String, bio: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, error = null, successMessage = null)
            val data = mutableMapOf<String, String>()
            if (displayName.isNotBlank()) data["displayName"] = displayName
            if (bio.isNotBlank()) data["bio"] = bio

            when (val result = safeApiCall { usersApi.updateProfile(data).data }) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        successMessage = "Perfil actualizado",
                        user = _uiState.value.user?.copy(
                            profile = result.data,
                        ),
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(isSaving = false, error = result.message)
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(successMessage = null, error = null)
    }
}

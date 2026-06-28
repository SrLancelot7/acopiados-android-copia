package com.example.acopiados.ui.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.acopiados.data.network.PublicacionApiService
import com.example.acopiados.data.network.dto.CampanaDto
import com.example.acopiados.data.network.dto.CreateCommentDto
import com.example.acopiados.data.network.dto.PublicacionDto
import com.example.acopiados.data.network.dto.ToggleReactionDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val api: PublicacionApiService
) : ViewModel() {

    private val _posts = MutableStateFlow<List<PublicacionDto>>(emptyList())
    val posts: StateFlow<List<PublicacionDto>> = _posts.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _campaigns = MutableStateFlow<List<CampanaDto>>(emptyList())
    val campaigns: StateFlow<List<CampanaDto>> = _campaigns.asStateFlow()

    init {
        loadFeed()
        viewModelScope.launch {
            try { _campaigns.value = api.getCampaigns().data }
            catch (_: Exception) {}
        }
    }

    fun loadFeed() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _posts.value = api.getAllPosts().data
            } catch (_: Exception) {
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleReaction(postId: Long) {
        viewModelScope.launch {
            try {
                api.toggleReaction(ToggleReactionDto(postId))
            } catch (_: Exception) {}
        }
    }

    fun addComment(postId: Long, body: String) {
        viewModelScope.launch {
            try {
                val nuevo = api.createComment(CreateCommentDto(postId, body))
                _posts.value = _posts.value.map { post ->
                    if (post.id == postId) {
                        post.copy(comments = (post.comments ?: emptyList()) + nuevo)
                    } else post
                }
            } catch (_: Exception) {}
        }
    }
}

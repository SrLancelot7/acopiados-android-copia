package com.example.acopiados.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.acopiados.R
import com.example.acopiados.data.network.dto.CampanaDto
import com.example.acopiados.data.network.dto.PublicacionDto
import com.example.acopiados.ui.feed.FeedViewModel

data class FeedPost(
    val id: Int,
    val centerName: String,
    val content: String,
    val timeAgo: String,
    val type: PostType,
    val imageUrl: String? = null,
    val likes: Int = 0,
    val comments: List<PostComment> = emptyList()
)

data class PostComment(
    val userName: String,
    val text: String,
    val time: String
)

enum class PostType { URGENTE, INFORMATIVO, AGRADECIMIENTO }

@Composable
fun FeedScreen(
    onBack: () -> Unit,
    onProfile: () -> Unit,
    onConfig: () -> Unit,
    onNotifications: () -> Unit = {},
    unreadCount: Int = 0,
    viewModel: FeedViewModel = hiltViewModel()
) {
    val rawPosts by viewModel.posts.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val campaigns by viewModel.campaigns.collectAsState()

    var postsState by remember { mutableStateOf<List<FeedPost>>(emptyList()) }

    LaunchedEffect(rawPosts) {
        if (rawPosts.isNotEmpty()) {
            postsState = rawPosts.map { it.toFeedPost() }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(BackgroundLight)) {
        AppTopBar(
            onProfileClick = onProfile,
            onConfigClick = onConfig,
            onNotificationsClick = onNotifications,
            unreadCount = unreadCount
        )

        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(IndigoDark, IndigoBar)))
                    .padding(bottom = 16.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                        }
                    }
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            stringResource(R.string.feed_title),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            stringResource(R.string.feed_subtitle),
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            if (campaigns.isNotEmpty()) {
                Text(
                    stringResource(R.string.feed_campaigns_title),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = IndigoDark,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(campaigns, key = { it.id }) { campaign ->
                        CampaignCard(campaign)
                    }
                }
            }

            if (isLoading && postsState.isEmpty()) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.White)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(postsState, key = { it.id }) { post ->
                        PostCard(
                            post = post,
                            onToggleReaction = { viewModel.toggleReaction(post.id.toLong()) },
                            onAddComment = { commentText ->
                                // Optimistic update + API call
                                postsState = postsState.map { p ->
                                    if (p.id == post.id) {
                                        p.copy(comments = p.comments + PostComment("Tú", commentText, "Ahora"))
                                    } else p
                                }
                                viewModel.addComment(post.id.toLong(), commentText)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PostCard(
    post: FeedPost,
    onToggleReaction: () -> Unit,
    onAddComment: (String) -> Unit
) {
    var isLiked by remember { mutableStateOf(false) }
    var showComments by remember { mutableStateOf(false) }
    var commentText by remember { mutableStateOf("") }

    val (typeColor, typeIcon) = when (post.type) {
        PostType.URGENTE -> RedAccent to Icons.Default.Warning
        PostType.INFORMATIVO -> IndigoBar to Icons.Default.Info
        PostType.AGRADECIMIENTO -> GreenAccent to Icons.Default.Favorite
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(typeColor.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(typeIcon, contentDescription = null, tint = typeColor, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(post.centerName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = IndigoDark)
                    Text(post.timeAgo, fontSize = 12.sp, color = Color.Gray)
                }
                if (post.type == PostType.URGENTE) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = RedAccent.copy(alpha = 0.1f)
                    ) {
                        Text(
                            stringResource(R.string.feed_post_urgente),
                            color = RedAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = post.content,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = Color(0xFF333333)
            )

            if (post.imageUrl != null) {
                Spacer(modifier = Modifier.height(12.dp))
                AsyncImage(
                    model = post.imageUrl,
                    contentDescription = "Post image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(color = Color(0xFFF0F0F0))

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { isLiked = !isLiked; onToggleReaction() }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (isLiked) Icons.Default.ThumbUp else Icons.Outlined.ThumbUp,
                        contentDescription = null,
                        tint = if (isLiked) IndigoBar else Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "${post.likes + (if (isLiked) 1 else 0)}",
                        fontSize = 13.sp,
                        color = if (isLiked) IndigoBar else Color.Gray
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showComments = !showComments }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.ChatBubbleOutline,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "${post.comments.size}",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
                
                Spacer(modifier = Modifier.weight(1f))
            }

            AnimatedVisibility(visible = showComments) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = Color(0xFFF5F5F5))
                    post.comments.forEach { comment ->
                        CommentItem(comment)
                    }
                    
                    // Input de comentarios
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        placeholder = { Text(stringResource(R.string.feed_comment_placeholder), fontSize = 12.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = BackgroundLight,
                            focusedContainerColor = BackgroundLight,
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = IndigoBar.copy(alpha = 0.5f),
                            unfocusedTextColor = Color.DarkGray,
                            focusedTextColor = IndigoDark
                        ),
                        trailingIcon = {
                            IconButton(onClick = {
                                if (commentText.isNotBlank()) {
                                    onAddComment(commentText)
                                    commentText = ""
                                }
                            }) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = IndigoBar, modifier = Modifier.size(18.dp))
                            }
                        },
                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, color = IndigoDark),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun CommentItem(comment: PostComment) {
    Row(modifier = Modifier.padding(vertical = 8.dp)) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(IndigoBar.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(comment.userName.take(1), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = IndigoBar)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .background(BackgroundLight, RoundedCornerShape(12.dp))
                .padding(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(comment.userName, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = IndigoDark)
                Spacer(modifier = Modifier.width(8.dp))
                Text(comment.time, fontSize = 10.sp, color = Color.Gray)
            }
            Text(comment.text, fontSize = 12.sp, color = Color.DarkGray)
        }
    }
}

@Composable
private fun CampaignCard(campaign: CampanaDto) {
    Card(
        modifier = Modifier.width(280.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                campaign.center?.nombre ?: "Centro Acopio",
                fontSize = 12.sp,
                color = IndigoBar
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                campaign.title ?: "",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = IndigoDark
            )
            if (!campaign.description.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    campaign.description,
                    fontSize = 12.sp,
                    color = Color(0xFF333333),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            campaign.updates?.lastOrNull()?.let { update ->
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color(0xFFF0F0F0))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    update.body ?: "",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun PublicacionDto.toFeedPost() = FeedPost(
    id = this.id.toInt(),
    centerName = this.center?.nombre ?: "Centro Acopio",
    content = this.body ?: "",
    timeAgo = this.createdAt?.take(10) ?: "",
    type = PostType.INFORMATIVO,
    likes = 0,
    comments = this.comments
        ?.filter { !it.isBlocked }
        ?.map { PostComment(it.author?.name ?: "Anónimo", it.body, it.createdAt?.take(10) ?: "") }
        ?: emptyList()
)

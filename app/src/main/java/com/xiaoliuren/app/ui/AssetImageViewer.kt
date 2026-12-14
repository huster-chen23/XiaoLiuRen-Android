package com.xiaoliuren.app.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.xiaoliuren.app.ui.theme.ArtPaperBg
import com.xiaoliuren.app.ui.theme.MutedInk
import com.xiaoliuren.app.ui.theme.VermilionPrimary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private object AssetBitmapCache {
    private val cache = object : LruCache<String, Bitmap>(24 * 1024) { // ~24MB cache
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    fun get(key: String): Bitmap? = cache.get(key)
    fun put(key: String, bmp: Bitmap) {
        cache.put(key, bmp)
    }
}

@Composable
fun AssetBitmapImage(
    assetPath: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    sampleSize: Int = 1
) {
    val context = LocalContext.current
    val cacheKey = "$assetPath#$sampleSize"
    var imageBitmap by remember(cacheKey) {
        mutableStateOf(AssetBitmapCache.get(cacheKey)?.asImageBitmap())
    }
    var loadFailed by remember(cacheKey) { mutableStateOf(false) }

    LaunchedEffect(cacheKey) {
        if (imageBitmap == null) {
            val loaded: ImageBitmap? = withContext(Dispatchers.IO) {
                runCatching {
                    val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                    context.assets.open(assetPath).use { stream ->
                        BitmapFactory.decodeStream(stream, null, opts)
                    }
                }.getOrNull()?.also { bmp ->
                    AssetBitmapCache.put(cacheKey, bmp)
                }?.asImageBitmap()
            }
            if (loaded != null) {
                imageBitmap = loaded
            } else {
                loadFailed = true
            }
        }
    }

    when {
        imageBitmap != null -> {
            Image(
                bitmap = imageBitmap!!,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
        loadFailed -> {
            Box(
                modifier = modifier.background(ArtPaperBg),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.BrokenImage,
                        contentDescription = null,
                        tint = MutedInk,
                        modifier = Modifier.size(22.dp)
                    )
                    Text("原图暂不可用", fontSize = 10.sp, color = MutedInk)
                }
            }
        }
        else -> {
            Box(
                modifier = modifier.background(ArtPaperBg),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = VermilionPrimary
                )
            }
        }
    }
}

/**
 * Full-screen pinch-to-zoom & pan viewer with clamped pan bounds and Android 15 safe insets.
 */
@Composable
fun ZoomableAssetViewerDialog(
    title: String,
    primaryAsset: String,
    secondaryFullPageAsset: String? = null,
    caption: String? = null,
    onDismiss: () -> Unit
) {
    var showFullPage by remember { mutableStateOf(false) }
    val currentAsset = if (showFullPage && secondaryFullPageAsset != null) secondaryFullPageAsset else primaryAsset
    var scale by remember(currentAsset) { mutableFloatStateOf(1f) }
    var offset by remember(currentAsset) { mutableStateOf(Offset.Zero) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF2151310))
                .onSizeChanged { boxSize = it }
        ) {
            // Zoomable image canvas with clamped pan bounds
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(currentAsset) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (scale * zoom).coerceIn(1f, 4.5f)
                            scale = newScale
                            if (newScale <= 1.01f) {
                                offset = Offset.Zero
                            } else {
                                val maxX = (boxSize.width * (newScale - 1f) / 2f).coerceAtLeast(0f)
                                val maxY = (boxSize.height * (newScale - 1f) / 2f).coerceAtLeast(0f)
                                val next = offset + pan
                                offset = Offset(
                                    x = next.x.coerceIn(-maxX, maxX),
                                    y = next.y.coerceIn(-maxY, maxY)
                                )
                            }
                        }
                    }
                    .pointerInput(currentAsset) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1.2f) {
                                    scale = 1f
                                    offset = Offset.Zero
                                } else {
                                    scale = 2.4f
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                AssetBitmapImage(
                    assetPath = currentAsset,
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 92.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                        }
                )
            }

            // Top bar with Android 15 statusBarsPadding
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(Color(0xCC000000))
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = "双指捏合缩放 · 双击放大/还原（${"%.1f".format(scale)}x）",
                        color = Color(0xFFD5CCC0),
                        fontSize = 11.sp
                    )
                }
                if (secondaryFullPageAsset != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (showFullPage) VermilionPrimary else Color(0xFF3A342E),
                        onClick = { showFullPage = !showFullPage }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (showFullPage) Icons.Rounded.ZoomIn else Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (showFullPage) "看单道符" else "看原书整页",
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF3A342E))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "关闭",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Bottom caption with navigationBarsPadding
            if (!caption.isNullOrBlank()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    color = Color(0xD91E1A16)
                ) {
                    Text(
                        text = caption,
                        color = Color(0xFFF3ECE0),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

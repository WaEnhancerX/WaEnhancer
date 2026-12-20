 // Modified for Yamikaze
package com.waenhancer.ui.screens.settings

import com.waenhancer.utils.UiText
import com.waenhancer.app.BuildConfig

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.ImageView
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import com.waenhancer.ui.components.ReleaseKindChip
import com.waenhancer.ui.components.WaexCircularProgressIndicator
import com.waenhancer.ui.components.YamikazeRippleBackdrop
import com.waenhancer.ui.components.YamikazeSurfaceCard
import com.waenhancer.ui.components.neumorphicInset
import com.waenhancer.ui.components.neumorphicRaised
import com.waenhancer.ui.components.yamikazePressable
import com.waenhancer.ui.components.YamikazeSurfaceCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.waenhancer.ui.components.WaexModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waenhancer.app.R
import com.waenhancer.ui.components.WaexTopBar
import com.waenhancer.ui.designsystem.WaexTheme
import com.waenhancer.ui.navigation.LocalWaexNavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.text.NumberFormat
import java.util.concurrent.ConcurrentHashMap
import androidx.collection.LruCache
import android.content.SharedPreferences
import com.waenhancer.config.PreferenceStores

private val aboutHttpClient by lazy { OkHttpClient() }
private const val ABOUT_CACHE_TTL_MS = 3_600_000L

data class GitHubContributor(
    val login: String,
    val avatarUrl: String,
    val htmlUrl: String,
    val contributions: Int
)

data class GitHubUserProfile(
    val login: String,
    val name: String,
    val avatarUrl: String,
    val htmlUrl: String,
    val bio: String,
    val location: String,
    val followers: Int,
    val twitter: String,
    val blog: String,
    val hireable: Boolean,
    val contributions: Int
)

data class RepoStats(
    val totalCommits: Int,
    val linesAdded: Long,
    val linesDeleted: Long
)

object AvatarCache {
    private val memoryCache = LruCache<String, Bitmap>(150)
    private val loadLocks = ConcurrentHashMap<String, Any>()

    fun get(url: String): Bitmap? = memoryCache.get(url)

    fun put(url: String, bitmap: Bitmap) {
        memoryCache.put(url, bitmap)
    }

    fun load(context: Context, url: String): Bitmap? {
        get(url)?.let { return it }

        val lock = loadLocks.getOrPut(url) { Any() }
        return synchronized(lock) {
            get(url)?.let { return@synchronized it }

            val cacheFile = avatarCacheFile(context, url)
            if (cacheFile.isFile) {
                BitmapFactory.decodeFile(cacheFile.absolutePath)?.let { cached ->
                    put(url, cached)
                    return@synchronized cached
                }
                cacheFile.delete()
            }

            downloadAvatar(url)?.also { (bytes, decoded) ->
                runCatching {
                    cacheFile.parentFile?.mkdirs()
                    val temporaryFile = File(cacheFile.parentFile, "${cacheFile.name}.tmp")
                    temporaryFile.writeBytes(bytes)
                    if (!temporaryFile.renameTo(cacheFile)) temporaryFile.delete()
                }
                put(url, decoded)
            }?.second
        }
    }

    private fun avatarCacheFile(context: Context, url: String): File {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(url.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it.toInt() and 0xff) }
        return File(File(context.cacheDir, "github_avatars"), digest)
    }

    private fun downloadAvatar(url: String): Pair<ByteArray, Bitmap>? {
        val connection = URL(url).openConnection() as HttpURLConnection
        return try {
            connection.setRequestProperty("User-Agent", "Yamikaze-App")
            connection.connectTimeout = 8000
            connection.readTimeout = 8000
            connection.doInput = true
            connection.connect()
            if (connection.responseCode !in 200..299) return null

            val bytes = connection.inputStream.use { it.readBytes() }
            val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
            bytes to decoded
        } finally {
            connection.disconnect()
        }
    }
}

@Composable
fun AsyncAvatarImage(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var bitmap by remember(url) { mutableStateOf(AvatarCache.get(url)) }

    LaunchedEffect(url) {
        if (bitmap == null && url.isNotEmpty()) {
            bitmap = withContext(Dispatchers.IO) {
                runCatching { AvatarCache.load(context, url) }.getOrNull()
            }
        }
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap!!.asImageBitmap(),
            contentDescription = contentDescription,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(WaexTheme.colors.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_github),
                contentDescription = null,
                tint = WaexTheme.colors.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AboutScreen() {
    val context = LocalContext.current
    val navController = LocalWaexNavController.current
    val colors = WaexTheme.colors
    val typography = WaexTheme.typography
    val radius = WaexTheme.radius
    val spacing = WaexTheme.spacing

    val contributors = remember { mutableStateListOf<GitHubContributor>() }
    var isLoadingContributors by remember { mutableStateOf(true) }

    // BottomSheet states
    var selectedUserForSheet by remember { mutableStateOf<GitHubContributor?>(null) }
    var userProfileData by remember { mutableStateOf<GitHubUserProfile?>(null) }
    var isLoadingProfile by remember { mutableStateOf(false) }

    // Contributions details view state
    var showContributionsView by remember { mutableStateOf(false) }
    var contributionsStats by remember { mutableStateOf<RepoStats?>(null) }
    var isLoadingStats by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val prefs = PreferenceStores.cacheStore(context, PreferenceStores.GITHUB_API_CACHE)
            val json = fetchCachedGitHubJson(
                prefs = prefs,
                timeKey = "last_fetch",
                jsonKey = "contributors_json",
                url = "https://api.github.com/repos/yadavnikhil03/Yamikaze/contributors"
            )
            if (json != null) {
                parseContributors(json, contributors)
            }
            val maintainerLogin = "yadavnikhil03"
            val existingMaintainer = contributors.firstOrNull { it.login.equals(maintainerLogin, ignoreCase = true) }
            if (existingMaintainer != null) {
                contributors.remove(existingMaintainer)
                contributors.add(
                    0,
                    existingMaintainer.copy(
                        avatarUrl = existingMaintainer.avatarUrl.ifBlank { "https://github.com/yadavnikhil03.png?size=240" }
                    )
                )
            } else {
                contributors.add(
                    0,
                    GitHubContributor(
                        login = maintainerLogin,
                        avatarUrl = "https://github.com/yadavnikhil03.png?size=240",
                        htmlUrl = "https://github.com/yadavnikhil03",
                        contributions = 0
                    )
                )
            }
            withContext(Dispatchers.Main) { isLoadingContributors = false }
        }
    }

    // Function to load profile
    fun loadUserProfile(contributor: GitHubContributor) {
        selectedUserForSheet = contributor
        userProfileData = null
        isLoadingProfile = true
        showContributionsView = false
        contributionsStats = null

        coroutineScope.launch(Dispatchers.IO) {
            val prefs = PreferenceStores.cacheStore(context, PreferenceStores.GITHUB_USER_CACHE)
            val json = fetchCachedGitHubJson(
                prefs = prefs,
                timeKey = "${contributor.login}_time",
                jsonKey = "${contributor.login}_json",
                url = "https://api.github.com/users/${contributor.login}"
            )
            val profile = json?.let {
                parseUserProfile(it, contributor.htmlUrl, contributor.avatarUrl, contributor.contributions)
            }
            withContext(Dispatchers.Main) {
                if (profile != null) userProfileData = profile
                isLoadingProfile = false
            }
        }
    }

    // Function to load repo contribution stats
    fun loadContributionStats(login: String) {
        isLoadingStats = true
        showContributionsView = true

        coroutineScope.launch(Dispatchers.IO) {
            val prefs = PreferenceStores.cacheStore(context, PreferenceStores.GITHUB_USER_CACHE)
            val json = fetchCachedGitHubJson(
                prefs = prefs,
                timeKey = "repo_stats_time",
                jsonKey = "repo_stats_json",
                url = "https://api.github.com/repos/yadavnikhil03/Yamikaze/stats/contributors",
                rejectHttp202 = true
            )
            val stats = json?.let { parseStats(it, login) }
            withContext(Dispatchers.Main) {
                if (stats != null) contributionsStats = stats
                isLoadingStats = false
            }
        }
    }

    fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, UiText.get(R.string.waex_ui_could_not_open_link, "Could not open link"), Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            WaexTopBar(
                title = stringResource(R.string.about_title),
                onBackClick = { navController.popBack() }
            )
        },
        containerColor = colors.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.pageMargin, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            YamikazeSurfaceCard {
                Box(modifier = Modifier.fillMaxWidth()) {
                    YamikazeRippleBackdrop(modifier = Modifier.matchParentSize())
                    Row(
                        modifier = Modifier.padding(22.dp),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AndroidView(
                            factory = { imageContext ->
                                ImageView(imageContext).apply {
                                    setImageResource(R.mipmap.ic_launcher_round)
                                    scaleType = ImageView.ScaleType.CENTER_CROP
                                    contentDescription = UiText.get(R.string.waex_ui_app_logo, "App Logo")
                                }
                            },
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, colors.primary.copy(alpha = 0.45f), CircleShape)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = typography.displayLgMobile,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface
                            )
                            Text(
                                text = stringResource(R.string.developer),
                                style = typography.bodyMd,
                                color = colors.onSurfaceVariant,
                                lineHeight = 20.sp
                            )
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                style = typography.labelSm,
                                fontWeight = FontWeight.Medium,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ReleaseKindChip(versionName = BuildConfig.VERSION_NAME)
                                Text(
                                    text = if (BuildConfig.IS_DEBUG_VARIANT) stringResource(R.string.build_variant_debug) else stringResource(R.string.build_variant_release),
                                    style = typography.labelSm,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            EditorialTextSection(
                title = stringResource(R.string.about_section_title),
                body = stringResource(R.string.about_info),
                showDivider = true
            )

            EditorialTextSection(
                title = stringResource(R.string.installation),
                body = stringResource(R.string.installation_desc),
                showDivider = true
            )

            YamikazeSurfaceCard {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.community),
                        style = typography.headlineMd,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .neumorphicRaised(cornerRadius = 16.dp, elevation = 5.dp, containerColor = colors.primary)
                            .clip(RoundedCornerShape(16.dp))
                            .yamikazePressable { openUrl("https://github.com/yadavnikhil03/Yamikaze") },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_github),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = colors.onPrimary
                            )
                            Text(
                                text = "View on GitHub",
                                color = colors.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .neumorphicRaised(cornerRadius = 16.dp, elevation = 4.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .yamikazePressable { openUrl("https://github.com/yadavnikhil03/Yamikaze/issues") },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_github),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = colors.onSurface
                            )
                            Text(
                                text = stringResource(R.string.go_to_github),
                                color = colors.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            YamikazeSurfaceCard {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Credits & Maintainers",
                        style = typography.headlineMd,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )

                    CreditPersonCard(
                        initials = "NY",
                        avatarUrl = "https://github.com/yadavnikhil03.png?size=240",
                        name = "Nikhil Yadav (@yadavnikhil03)",
                        role = "Yamikaze Maintainer | UI Redesign & Fork Development",
                        badgeBackground = colors.primaryContainer,
                        badgeContent = colors.onPrimaryContainer,
                        onClick = { openUrl("https://github.com/yadavnikhil03") }
                    )

                    CreditPersonCard(
                        initials = "MD",
                        avatarUrl = "https://github.com/mubashardev.png?size=240",
                        name = "Mubashar Dev (@mubashardev)",
                        role = "Original Creator of WaEnhancerX (Apache 2.0 Upstream)",
                        badgeBackground = colors.secondaryContainer,
                        badgeContent = colors.onSecondaryContainer,
                        onClick = { openUrl("https://github.com/mubashardev") }
                    )
                }
            }

            YamikazeSurfaceCard {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = stringResource(R.string.contributors),
                        style = typography.headlineMd,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    if (isLoadingContributors) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(4) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(colors.surfaceContainerHighest)
                                )
                            }
                        }
                    } else if (contributors.isEmpty()) {
                        Text(
                            text = UiText.get(R.string.waex_ui_no_contributors_found, "No contributors found"),
                            style = typography.bodyMd,
                            color = colors.onSurfaceVariant
                        )
                    } else {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            maxItemsInEachRow = 5,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            contributors.forEach { contributor ->
                                val isMaintainer = contributor.login.equals("yadavnikhil03", ignoreCase = true) ||
                                    contributor.login.equals(BuildConfig.GH_DEV, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .neumorphicRaised(cornerRadius = 18.dp, elevation = 4.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .yamikazePressable { loadUserProfile(contributor) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        AsyncAvatarImage(
                                            url = contributor.avatarUrl,
                                            contentDescription = contributor.login,
                                            modifier = Modifier
                                                .size(52.dp)
                                                .clip(RoundedCornerShape(15.dp))
                                        )
                                        if (isMaintainer) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .background(colors.primary, RoundedCornerShape(6.dp))
                                            ) {
                                                Text(
                                                    text = if (contributor.login.equals("yadavnikhil03", ignoreCase = true)) "Maintainer" else "Dev",
                                                    style = typography.labelSm,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = colors.onPrimary,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            EditorialTextSection(
                title = stringResource(R.string.support),
                body = stringResource(R.string.support_desc),
                showDivider = true
            )

            EditorialTextSection(
                title = stringResource(R.string.license),
                body = stringResource(R.string.license_desc),
                showDivider = false
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // ModalBottomSheet for Contributor Profile / Contributions Detail
    if (selectedUserForSheet != null) {
        val user = selectedUserForSheet!!

        WaexModalBottomSheet(
            onDismissRequest = { selectedUserForSheet = null },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .padding(bottom = 24.dp)
            ) {
                if (!showContributionsView) {
                    // Profile View
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AsyncAvatarImage(
                            url = user.avatarUrl,
                            contentDescription = user.login,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userProfileData?.name?.ifEmpty { user.login } ?: user.login,
                                style = typography.headlineMd,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface
                            )
                            Text(
                                text = "@${user.login}",
                                style = typography.bodyMd,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isLoadingProfile) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            WaexCircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                color = colors.primary,
                                strokeWidth = 3.dp
                            )
                        }
                    } else {
                        val profile = userProfileData

                        // Location & Stats Row
                        if (profile != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (profile.location.isNotEmpty()) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = colors.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = profile.location,
                                        style = typography.labelSm,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                                if (profile.followers > 0) {
                                    Text(
                                        text = if (profile.location.isNotEmpty()) " | ${profile.followers} followers" else "${profile.followers} followers",
                                        style = typography.labelSm,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                                if (user.contributions > 0) {
                                    Text(
                                        text = " | ${user.contributions} commits",
                                        style = typography.labelSm,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                            }

                            if (profile.bio.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = profile.bio,
                                    style = typography.bodyMd,
                                    color = colors.onSurface,
                                    lineHeight = 20.sp
                                )
                            }

                            // Chips (Open to hire, Twitter)
                            if (profile.hireable || profile.twitter.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (profile.hireable) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(colors.primaryContainer)
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = colors.primary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = UiText.get(R.string.waex_ui_open_to_hire, "Open to hire"),
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = colors.primary
                                                )
                                            }
                                        }
                                    }
                                    if (profile.twitter.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(colors.surfaceContainerHighest)
                                                .clickable { openUrl("https://x.com/${profile.twitter}") }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = "@${profile.twitter}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = colors.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Action Buttons
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { openUrl(user.htmlUrl) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp),
                                shape = radius.buttonShape,
                                border = BorderStroke(1.dp, colors.outlineVariant)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_github),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = colors.onSurface
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = UiText.get(R.string.waex_ui_view_github_profile, "View GitHub Profile"),
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onSurface
                                )
                            }

                            if (userProfileData?.blog?.isNotEmpty() == true) {
                                val blogUrl = if (userProfileData!!.blog.startsWith("http")) userProfileData!!.blog else "https://${userProfileData!!.blog}"
                                OutlinedButton(
                                    onClick = { openUrl(blogUrl) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(42.dp),
                                    shape = radius.buttonShape,
                                    border = BorderStroke(1.dp, colors.outlineVariant)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = colors.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = UiText.get(R.string.waex_ui_visit_website, "Visit Website"),
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.onSurface
                                    )
                                }
                            }

                            if (user.contributions > 0) {
                                Button(
                                    onClick = { loadContributionStats(user.login) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(42.dp),
                                    shape = radius.buttonShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.primary,
                                        contentColor = colors.onPrimary
                                    )
                                ) {
                                    Text(
                                        text = UiText.get(R.string.waex_ui_view_detailed_contributions, "View Detailed Contributions"),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Detailed Contributions View
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(onClick = { showContributionsView = false }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = UiText.get(R.string.action_back, "Back"),
                                tint = colors.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = UiText.get(R.string.waex_ui_1_s_s_contributions, "%1\$s's Contributions", userProfileData?.name ?: user.login),
                            style = typography.headlineMd,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isLoadingStats) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            WaexCircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                color = colors.primary,
                                strokeWidth = 3.dp
                            )
                        }
                    } else {
                        val stats = contributionsStats
                        val format = NumberFormat.getInstance()

                        Surface(
                            shape = radius.bentoCardShape,
                            color = colors.surfaceContainerLow,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = UiText.get(R.string.waex_ui_total_commits, "Total Commits"),
                                        style = typography.bodyLg,
                                        color = colors.onSurfaceVariant
                                    )
                                    Text(
                                        text = format.format(stats?.totalCommits ?: user.contributions),
                                        style = typography.bodyLg,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.onSurface
                                    )
                                }

                                if (stats != null) {
                                    HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = UiText.get(R.string.waex_ui_lines_added, "Lines Added"),
                                            style = typography.bodyLg,
                                            color = colors.onSurfaceVariant
                                        )
                                        Text(
                                            text = "+ ${format.format(stats.linesAdded)}",
                                            style = typography.bodyLg,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.success
                                        )
                                    }

                                    HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = UiText.get(R.string.waex_ui_lines_deleted, "Lines Deleted"),
                                            style = typography.bodyLg,
                                            color = colors.onSurfaceVariant
                                        )
                                        Text(
                                            text = "- ${format.format(stats.linesDeleted)}",
                                            style = typography.bodyLg,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun parseContributors(json: String, list: MutableList<GitHubContributor>) {
    try {
        val array = JSONArray(json)
        val tempList = mutableListOf<GitHubContributor>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            tempList.add(
                GitHubContributor(
                    login = obj.optString("login"),
                    avatarUrl = obj.optString("avatar_url"),
                    htmlUrl = obj.optString("html_url"),
                    contributions = obj.optInt("contributions", 0)
                )
            )
        }
        list.clear()
        list.addAll(tempList)
    } catch (ignored: Exception) {
    }
}

private fun parseUserProfile(
    json: String,
    fallbackHtmlUrl: String,
    avatarUrl: String,
    contributions: Int
): GitHubUserProfile {
    val obj = JSONObject(json)
    val name = obj.optString("name", "")
    val login = obj.optString("login", "")
    val location = obj.optString("location", "")
    val bio = obj.optString("bio", "")
    val hireable = obj.optBoolean("hireable", false)
    val followers = obj.optInt("followers", 0)
    val twitter = obj.optString("twitter_username", "")
    val blog = obj.optString("blog", "")
    val htmlUrl = obj.optString("html_url", fallbackHtmlUrl)

    return GitHubUserProfile(
        login = login,
        name = if (name.isEmpty() || name == "null") login else name,
        avatarUrl = avatarUrl,
        htmlUrl = htmlUrl,
        bio = if (bio == "null") "" else bio,
        location = if (location == "null") "" else location,
        followers = followers,
        twitter = if (twitter == "null") "" else twitter,
        blog = if (blog == "null") "" else blog,
        hireable = hireable,
        contributions = contributions
    )
}

private fun parseStats(json: String, login: String): RepoStats {
    var totalCommits = 0
    var linesAdded = 0L
    var linesDeleted = 0L

    try {
        val array = JSONArray(json)
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val author = obj.optJSONObject("author")
            if (author != null) {
                val authorLogin = author.optString("login")
                if (authorLogin.equals(login, ignoreCase = true)) {
                    totalCommits = obj.optInt("total", 0)
                    val weeks = obj.optJSONArray("weeks")
                    if (weeks != null) {
                        for (j in 0 until weeks.length()) {
                            val week = weeks.getJSONObject(j)
                            linesAdded += week.optLong("a", 0)
                            linesDeleted += week.optLong("d", 0)
                        }
                    }
                    break
                }
            }
        }
    } catch (ignored: Exception) {
    }

    return RepoStats(
        totalCommits = totalCommits,
        linesAdded = linesAdded,
        linesDeleted = linesDeleted
    )
}

@Composable
private fun EditorialTextSection(
    title: String,
    body: String,
    showDivider: Boolean
) {
    val colors = WaexTheme.colors
    val typography = WaexTheme.typography

    Surface(
        color = colors.background,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
            Text(
                text = title,
                style = typography.headlineMd,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = body,
                style = typography.bodyMd,
                color = colors.onSurfaceVariant,
                lineHeight = 22.sp
            )
            if (showDivider) {
                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = colors.outlineVariant)
            }
        }
    }
}

@Composable
private fun CreditPersonCard(
    initials: String,
    name: String,
    role: String,
    badgeBackground: Color,
    badgeContent: Color,
    avatarUrl: String? = null,
    onClick: () -> Unit
) {
    val colors = WaexTheme.colors
    val typography = WaexTheme.typography
    val radius = WaexTheme.radius

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .neumorphicInset(cornerRadius = 18.dp, depth = 3.5.dp)
            .clip(RoundedCornerShape(18.dp))
            .yamikazePressable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .neumorphicRaised(cornerRadius = 15.dp, elevation = 3.5.dp, containerColor = badgeBackground)
                    .clip(RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (avatarUrl != null) {
                    AsyncAvatarImage(
                        url = avatarUrl,
                        contentDescription = name,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                    )
                } else {
                    Text(
                        text = initials,
                        style = typography.titleMd,
                        fontWeight = FontWeight.Bold,
                        color = badgeContent
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = typography.titleMd,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface
                )
                Text(
                    text = role,
                    style = typography.bodySm,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

private fun fetchCachedGitHubJson(
    prefs: SharedPreferences,
    timeKey: String,
    jsonKey: String,
    url: String,
    rejectHttp202: Boolean = false
): String? {
    val lastFetch = prefs.getLong(timeKey, 0L)
    val cachedJson = prefs.getString(jsonKey, null)
    if (cachedJson != null && (System.currentTimeMillis() - lastFetch < ABOUT_CACHE_TTL_MS)) {
        return cachedJson
    }

    val request = Request.Builder()
        .url(url)
        .header("User-Agent", "Yamikaze-App")
        .header("Accept", "application/vnd.github.v3+json")
        .build()

    return try {
        aboutHttpClient.newCall(request).execute().use { response ->
            val body = if (response.isSuccessful && (!rejectHttp202 || response.code != 202)) {
                response.body?.string()
            } else {
                null
            }
            if (body != null) {
                prefs.edit()
                    .putLong(timeKey, System.currentTimeMillis())
                    .putString(jsonKey, body)
                    .apply()
                body
            } else {
                cachedJson
            }
        }
    } catch (_: Exception) {
        cachedJson
    }
}

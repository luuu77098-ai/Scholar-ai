package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.SubjectCatalog
import com.example.localization.LocalAppStrings
import com.example.model.BookmarkItem
import com.example.model.SearchEngine
import com.example.ui.BrowserUiState
import com.example.ui.theme.MonoFontFamily
import org.json.JSONTokener

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppBrowserScreen(
    browserState: BrowserUiState,
    searchEngine: SearchEngine,
    bookmarks: List<BookmarkItem>,
    recentSearches: List<String>,
    onSelectSearchEngine: (SearchEngine) -> Unit,
    onOmniboxChange: (String) -> Unit,
    onSubmitOmnibox: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onShowPortalHome: () -> Unit,
    onToggleBookmark: () -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onWebPageStarted: (String) -> Unit,
    onWebPageFinished: (String, String?, Boolean, Boolean) -> Unit,
    onWebProgressChanged: (Int, String?, Boolean, Boolean) -> Unit,
    onConsumePendingUrl: () -> Unit,
    onExplainPageWithAi: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val focusManager = LocalFocusManager.current
    var showEngineMenu by remember { mutableStateOf(false) }
    var showBookmarksSheet by remember { mutableStateOf(false) }
    var portalSearchQuery by remember { mutableStateOf("") }

    val webView = remember(context) {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.builtInZoomControls = true
            settings.displayZoomControls = false
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val url = request?.url?.toString() ?: return false
                    return !(url.startsWith("http://") || url.startsWith("https://"))
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    if (!url.isNullOrBlank()) {
                        onWebPageStarted(url)
                    }
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    if (!url.isNullOrBlank()) {
                        onWebPageFinished(
                            url,
                            view?.title,
                            view?.canGoBack() == true,
                            view?.canGoForward() == true
                        )
                    }
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    onWebProgressChanged(
                        newProgress,
                        view?.title,
                        view?.canGoBack() == true,
                        view?.canGoForward() == true
                    )
                }
            }
        }
    }

    DisposableEffect(webView) {
        onDispose {
            webView.stopLoading()
            webView.destroy()
        }
    }

    LaunchedEffect(webView) {
        if (!browserState.showPortalHome && browserState.pendingUrl == null && browserState.currentUrl.isNotBlank()) {
            webView.loadUrl(browserState.currentUrl)
        }
    }

    LaunchedEffect(browserState.loadRequestId, browserState.pendingUrl) {
        val pending = browserState.pendingUrl
        if (!pending.isNullOrBlank()) {
            webView.loadUrl(pending)
            onConsumePendingUrl()
        }
    }

    BackHandler(enabled = !browserState.showPortalHome) {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            onShowPortalHome()
        }
    }

    val isBookmarked = remember(bookmarks, browserState.currentUrl) {
        browserState.currentUrl.isNotBlank() && bookmarks.any { it.url == browserState.currentUrl }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Browser Omnibox & Search Engine Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Search Engine Switcher Pill
                    Box {
                        Surface(
                            onClick = { showEngineMenu = true },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.testTag("browser_engine_selector")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = "Select search engine",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = searchEngine.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    maxLines = 1
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showEngineMenu,
                            onDismissRequest = { showEngineMenu = false }
                        ) {
                            SearchEngine.entries.forEach { engine ->
                                DropdownMenuItem(
                                    text = { Text(engine.label) },
                                    onClick = {
                                        onSelectSearchEngine(engine)
                                        showEngineMenu = false
                                    }
                                )
                            }
                        }
                    }

                    // Omnibox URL / Search Field
                    OutlinedTextField(
                        value = browserState.omniboxInput,
                        onValueChange = onOmniboxChange,
                        placeholder = { Text(strings.browserOmniboxHint) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                        leadingIcon = if (!browserState.showPortalHome && browserState.currentUrl.startsWith("https://")) {
                            {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = "Secure HTTPS",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        trailingIcon = {
                            if (browserState.omniboxInput.isNotEmpty()) {
                                IconButton(onClick = { onOmniboxChange("") }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Clear,
                                        contentDescription = stringResource(R.string.cd_clear_input),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(
                            onGo = {
                                focusManager.clearFocus()
                                onSubmitOmnibox(browserState.omniboxInput)
                            }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("browser_omnibox_input")
                    )

                    if (!browserState.showPortalHome) {
                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier.testTag("browser_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = stringResource(R.string.cd_bookmark_page),
                                tint = if (isBookmarked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (browserState.isLoading && !browserState.showPortalHome) {
                    LinearProgressIndicator(
                        progress = { (browserState.progress / 100f).coerceIn(0.05f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                    )
                }
            }
        }

        // Main Area: Research Portal Home OR Live WebView
        Box(modifier = Modifier.weight(1f)) {
            if (browserState.showPortalHome) {
                ResearchPortalHome(
                    searchEngine = searchEngine,
                    portalQuery = portalSearchQuery,
                    bookmarks = bookmarks,
                    recentSearches = recentSearches,
                    onPortalQueryChange = { portalSearchQuery = it },
                    onSelectSearchEngine = onSelectSearchEngine,
                    onSubmitSearch = { query ->
                        focusManager.clearFocus()
                        onSubmitOmnibox(query)
                        portalSearchQuery = ""
                    },
                    onOpenUrl = onOpenUrl,
                    onRemoveBookmark = onRemoveBookmark,
                    onClearRecentSearches = onClearRecentSearches
                )
            } else {
                AndroidView(
                    factory = { webView },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("in_app_webview")
                )
            }
        }

        // Bottom Browser Control Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { webView.goBack() },
                        enabled = !browserState.showPortalHome && browserState.canGoBack,
                        modifier = Modifier.testTag("browser_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }

                    IconButton(
                        onClick = { webView.goForward() },
                        enabled = !browserState.showPortalHome && browserState.canGoForward,
                        modifier = Modifier.testTag("browser_forward_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = stringResource(R.string.cd_forward)
                        )
                    }

                    IconButton(
                        onClick = {
                            if (browserState.isLoading) webView.stopLoading() else webView.reload()
                        },
                        enabled = !browserState.showPortalHome,
                        modifier = Modifier.testTag("browser_reload_button")
                    ) {
                        Icon(
                            imageVector = if (browserState.isLoading) Icons.Outlined.Close else Icons.Outlined.Refresh,
                            contentDescription = stringResource(
                                if (browserState.isLoading) R.string.cd_stop_loading else R.string.cd_reload
                            )
                        )
                    }

                    IconButton(
                        onClick = onShowPortalHome,
                        modifier = Modifier.testTag("browser_home_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Home,
                            contentDescription = stringResource(R.string.cd_home_portal)
                        )
                    }

                    IconButton(
                        onClick = { showBookmarksSheet = true },
                        modifier = Modifier.testTag("browser_bookmarks_sheet_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Bookmarks,
                            contentDescription = stringResource(R.string.cd_bookmarks_list)
                        )
                    }
                }

                // Explain Current Webpage with AI Teacher CTA
                if (!browserState.showPortalHome) {
                    Button(
                        onClick = {
                            webView.evaluateJavascript(
                                "(function(){ return document.body ? document.body.innerText.slice(0, 3500) : ''; })();"
                            ) { rawResult ->
                                val cleanText = decodeJsString(rawResult)
                                onExplainPageWithAi(
                                    browserState.pageTitle,
                                    browserState.currentUrl,
                                    cleanText
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("browser_explain_ai_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.explainAiButton,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }

    if (showBookmarksSheet) {
        ModalBottomSheet(onDismissRequest = { showBookmarksSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.savedBookmarks,
                    style = MaterialTheme.typography.titleLarge
                )
                if (bookmarks.isEmpty()) {
                    Text(
                        text = "Tap the bookmark icon in the address bar to save helpful study pages.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(bookmarks, key = { it.url }) { item ->
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showBookmarksSheet = false
                                        onOpenUrl(item.url)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = item.url,
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(onClick = { onRemoveBookmark(item.url) }) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = "Delete bookmark"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ResearchPortalHome(
    searchEngine: SearchEngine,
    portalQuery: String,
    bookmarks: List<BookmarkItem>,
    recentSearches: List<String>,
    onPortalQueryChange: (String) -> Unit,
    onSelectSearchEngine: (SearchEngine) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onClearRecentSearches: () -> Unit
) {
    val strings = LocalAppStrings.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Research Banner & Search Engine Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_browser_portal),
                            contentDescription = stringResource(R.string.cd_browser_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0x1A0B1B33), Color(0xCC0D2345))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = strings.browserPortalTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.browserPortalSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = portalQuery,
                            onValueChange = onPortalQueryChange,
                            placeholder = { Text(strings.browserOmniboxHint) },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                            trailingIcon = {
                                TextButton(
                                    onClick = { onSubmitSearch(portalQuery) },
                                    enabled = portalQuery.isNotBlank()
                                ) {
                                    Text(strings.searchWeb)
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = { onSubmitSearch(portalQuery) }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("portal_search_input")
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SearchEngine.entries.forEach { engine ->
                                FilterChip(
                                    selected = searchEngine == engine,
                                    onClick = { onSelectSearchEngine(engine) },
                                    label = { Text(engine.label) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Searches
        if (recentSearches.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.recentSearches,
                            style = MaterialTheme.typography.titleMedium
                        )
                        TextButton(onClick = onClearRecentSearches) {
                            Text(strings.clearLabel)
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        recentSearches.forEach { query ->
                            Surface(
                                onClick = { onSubmitSearch(query) },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = query,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Academic Research Directory
        item {
            Text(
                text = strings.researchDirectory,
                style = MaterialTheme.typography.titleMedium
            )
        }

        items(SubjectCatalog.researchPortalSites) { site ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onOpenUrl(site.url) }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Language,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = site.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = site.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Saved Bookmarks Quick Access
        if (bookmarks.isNotEmpty()) {
            item {
                Text(
                    text = strings.savedBookmarks,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            items(bookmarks) { item ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onOpenUrl(item.url) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Bookmark,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.url,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onRemoveBookmark(item.url) }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Remove bookmark"
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

private fun decodeJsString(raw: String?): String {
    if (raw.isNullOrBlank() || raw == "null") return ""
    return try {
        val parsed = JSONTokener(raw).nextValue()
        parsed as? String ?: raw
    } catch (_: Exception) {
        raw.trim('"')
    }
}

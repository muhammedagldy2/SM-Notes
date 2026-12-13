package com.xnotes.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.key
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventTimeoutCancellationException
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import com.xnotes.R
import com.xnotes.core.model.Rgba
import com.xnotes.platform.PdfOpenError
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.mutableIntStateOf
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.WeekFields
import com.xnotes.settings.ExplorerView
import com.xnotes.settings.ExplorerLayout
import com.xnotes.settings.FolderPlacement
import com.xnotes.settings.GroupBy
import com.xnotes.settings.ThumbShape
import com.xnotes.settings.TileSize
import com.xnotes.core.util.DocumentKind
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.input.pointer.positionChanged
import com.xnotes.settings.ExplorerSortKey
import com.xnotes.settings.PinnedFolder
import com.xnotes.ui.icons.XnotesIcons
import com.xnotes.ui.glass.LocalGlassLook
import com.xnotes.ui.glass.glass
import com.xnotes.ui.theme.ColorMath
import com.xnotes.ui.theme.LocalPalette
import com.xnotes.ui.theme.Palette
import com.xnotes.ui.theme.nested
import com.xnotes.ui.theme.toComposeColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.roundToInt
import android.provider.Settings
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.shape.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer

/** Which pane the backstage shows on the right. */
enum class BackstageView { HOME, PREFERENCES, ABOUT, TRASH }

/** Whether the Home explorer is awaiting a new file/folder name. */
private enum class CreateMode { NONE, FILE, CANVAS, FOLDER }

/** Entries copied or cut in the explorer; each remembers the folder it was listed in. */
private data class ClipItem(val entries: List<BrowseEntry>, val isCut: Boolean)

/** The stem (no extension) offered for a fresh note in [entries], from the filename template. */
private fun nextUntitled(editor: Editor, entries: List<BrowseEntry>?): String =
    editor.newNoteStem(entries.orEmpty().filter { !it.isDir }.map { it.name.lowercase() }.toSet())

/**
 * The full-screen "File" area (the home screen): an in-app file explorer rooted at a folder the user
 * granted, beside a navigation sidebar. On wide screens the sidebar collapses into an icon rail; on
 * phones it is a slide-over drawer. Creating things lives in the explorer's create button.
 */
@Composable
fun Backstage(
    editor: Editor,
    view: BackstageView,
    onSelectView: (BackstageView) -> Unit,
    onImportPdf: () -> Unit,
    onOpenFile: (String) -> Unit,
    onPickRoot: () -> Unit,
    onShareFile: (String) -> Unit,
    onSaveCopyFile: (String) -> Unit,
    onExportFilePdf: (String) -> Unit,
    /** Home is the app's root: back from here leaves the app rather than dropping into the editor. */
    onExitApp: () -> Unit,
    /** Preferences asked to import a Helix code theme. */
    onImportCodeTheme: () -> Unit = {},
    /** Preferences asked to import a font file. */
    onImportFont: () -> Unit = {},
    /** Preferences asked to export the settings ([export]) or import them. */
    onBackup: (export: Boolean) -> Unit = {},
    /** Two picked files are to be opened together, one per pane of a split view. */
    onOpenSplit: (String, String) -> Unit = { _, _ -> },
    /** Several files are to be shared at once, as they are. */
    onShareFiles: (List<String>) -> Unit = {},
    /** Opens a file beside the note last open; null when there's no note to pair it with. */
    onOpenBeside: (String) -> (() -> Unit)? = { null },
    /** Picked items are to be exported as PDFs, zipped under the given name; the callback runs once a destination is chosen. */
    onExportPdfs: (List<BrowseEntry>, String, () -> Unit) -> Unit = { _, _, _ -> },
    /** The New note screen asked to import a template file. */
    onImportTemplate: () -> Unit = {},
    /** The New note screen asked to make a cover or page template from a picture. */
    onTemplateFromImage: (com.xnotes.core.template.TemplateKind) -> Unit = {},
) {
    // Below this width the sidebar becomes a slide-over drawer instead of a persistent pane.
    val compact = LocalConfiguration.current.screenWidthDp < COMPACT_WIDTH_DP
    // A folder is required to import into; without one, send the user to pick a folder first.
    val calls = ExplorerCalls(
        openFile = onOpenFile,
        pickRoot = onPickRoot,
        importPdf = { if (editor.browseRoot != null) onImportPdf() else onPickRoot() },
        shareFile = onShareFile,
        shareFiles = onShareFiles,
        saveCopyFile = onSaveCopyFile,
        exportFilePdf = onExportFilePdf,
        openSplit = onOpenSplit,
        openBeside = onOpenBeside,
        exportPdfs = onExportPdfs,
        importTemplate = onImportTemplate,
        templateFromImage = onTemplateFromImage,
    )
    // The backstage is the root of the stack — ordinary base content, not a dialog. The activity
    // window already runs edge-to-edge with the system bars hidden (EditorActivity.applyFullscreen).
    BackstageContent(editor, compact, view, onSelectView, calls, onExitApp, onImportCodeTheme, onImportFont, onBackup)
}

/** Width at or above which the sidebar is a persistent pane rather than a drawer. */
private const val COMPACT_WIDTH_DP = 600
private const val CLAUDE_DESKTOP_WIDTH_DP = 840

/** Open/close animation duration for the sidebar drawer/pane and its scrim. */
private const val SIDEBAR_ANIM_MS = 150

private val PANE_GUTTER = 16.dp
private val DRAWER_WIDTH = 296.dp

/** The sidebar's sheet floats this far off the screen's edges, as the floating toolbar does. */
private val SHEET_MARGIN = 8.dp

/** Sidebar rows sit this far inside the sheet, their corners curving about the sheet's. */
private val ROW_INSET = 8.dp

/**
 * The home-first layout: the explorer fills the available width; folder navigation is an
 * overlay drawer on every screen size.
 */
@Composable
private fun BackstageContent(
    editor: Editor,
    compact: Boolean,
    view: BackstageView,
    onSelectView: (BackstageView) -> Unit,
    calls: ExplorerCalls,
    onExitApp: () -> Unit,
    onImportCodeTheme: () -> Unit,
    onImportFont: () -> Unit,
    onBackup: (Boolean) -> Unit,
) {
    val palette = LocalPalette.current
    var createMode by remember { mutableStateOf(CreateMode.NONE) }
    var drawerOpen by remember { mutableStateOf(false) }
    val prefs = remember(editor.prefsVersion) { editor.preferences }
    // Close animates only on a true dismiss (scrim, back); a command swaps the pane already composed
    // underneath, so it closes instantly.
    var animateClose by remember { mutableStateOf(true) }
    val dismissDrawer = { animateClose = true; drawerOpen = false }
    val selectView: (BackstageView) -> Unit = { v ->
        if (v == BackstageView.HOME) createMode = CreateMode.NONE
        onSelectView(v)
        animateClose = false
        drawerOpen = false
    }
    // A sidebar pick the explorer has yet to act on, and the folder or colour filter it is showing.
    var explorerNav by remember { mutableStateOf<ExplorerNav?>(null) }
    var explorerFolder by remember { mutableStateOf<String?>(null) }
    var explorerColor by remember { mutableStateOf<Rgba?>(null) }
    var explorerRecent by remember { mutableStateOf(false) }
    val link = remember(explorerNav) {
        ExplorerLink(explorerNav, { explorerNav = null }) { folder, color, recent -> explorerFolder = folder; explorerColor = color; explorerRecent = recent }
    }
    // A tab's Show in folder lands on the folder its file is in.
    LaunchedEffect(editor.tabs.revealFolder) {
        val folder = editor.tabs.revealFolder ?: return@LaunchedEffect
        editor.tabs.revealFolder = null
        onSelectView(BackstageView.HOME)
        explorerNav = ExplorerNav(folder)
    }
    val scope = rememberCoroutineScope()
    var renamingColor by remember { mutableStateOf<Rgba?>(null) }
    // Colour names live in the notes folder, so pick up another device's edits whenever Home comes back.
    LaunchedEffect(editor.browseRoot, editor.tabs.homeEpoch) {
        withContext(Dispatchers.IO) {
            editor.loadColorNames()
            editor.loadNotePins()
        }
    }
    val colors = editor.colorNames.entries.sortedBy { it.value.lowercase() }.map { it.key to it.value }
    val activeColor = if (view == BackstageView.HOME) explorerColor else null
    val recentActive = view == BackstageView.HOME && explorerRecent
    val pins = if (prefs.sidebarPinned) editor.sidebarPins else emptyList()
    val activePin = if (view != BackstageView.HOME || explorerFolder == null || activeColor != null || recentActive) -1
    else pins.indexOfFirst { runCatching { editor.browseDocId(it.uri) }.getOrNull() == explorerFolder }
    val shownColors = if (prefs.sidebarColours) colors else emptyList()
    LaunchedEffect(editor.browseRoot) { editor.browseRoot?.let { r -> withContext(Dispatchers.IO) { editor.purgeExpiredTrash(r, prefs.trashDays) } } }
    val showRecent = prefs.sidebarRecent && editor.browseRoot != null
    val nav = remember(view, shownColors, activeColor, pins, activePin, showRecent, recentActive) {
        SidebarNav(
            homeSelected = view == BackstageView.HOME && activePin < 0 && activeColor == null && !recentActive,
            recent = if (!showRecent) null else recentActive,
            onRecent = { selectView(BackstageView.HOME); explorerNav = ExplorerNav(null, recent = true) },
            colors = shownColors,
            activeColor = activeColor,
            pins = pins,
            activePin = activePin,
            onHome = { selectView(BackstageView.HOME); explorerNav = ExplorerNav(null) },
            onOpenColor = { selectView(BackstageView.HOME); explorerNav = ExplorerNav(null, it) },
            onRenameColor = { renamingColor = it },
            onForgetColor = { c -> scope.launch { withContext(Dispatchers.IO) { editor.setColorName(c, null) } } },
            onOpenPin = { selectView(BackstageView.HOME); explorerNav = ExplorerNav(it.uri) },
            onUnpin = { editor.unpinFolder(it.uri) },
        )
    }
    renamingColor?.let { c -> ColorNameDialog(editor, c) { renamingColor = null } }

    // Home is the app's root, so it owns every back press while it's up (the editor sits
    // underneath in the same activity — letting the dialog dismiss would just bounce back to
    // it, and the editor's own handler would re-open Home: an endless loop). Back peels off
    // one layer at a time — drawer, Preferences, an in-progress create — and once at the bare
    // Home screen it leaves the app instead. A deeper explorer folder is popped first by the
    // explorer's own (more-nested) handler before this one ever sees the press.
    BackHandler {
        when {
            drawerOpen -> dismissDrawer()
            // Preferences, About and Trash are sub-pages of Home: back lands on Home rather than leaving the app.
            view != BackstageView.HOME -> selectView(BackstageView.HOME)
            createMode != CreateMode.NONE -> createMode = CreateMode.NONE
            else -> onExitApp()
        }
    }

    val claudeDesktop = LocalConfiguration.current.screenWidthDp >= CLAUDE_DESKTOP_WIDTH_DP
    val backstagePalette = remember(palette, claudeDesktop) {
        if (claudeDesktop) palette.claudeDesktopPalette() else palette
    }
    CompositionLocalProvider(LocalPalette provides backstagePalette) {
        Box(Modifier.fillMaxSize().background(backstagePalette.desk.toComposeColor())) {
            BackstageMain(
                Modifier.fillMaxSize(), editor, view, compact, drawerOpen, { animateClose = true; drawerOpen = true }, { selectView(BackstageView.HOME) },
                calls, createMode, { createMode = it }, onImportCodeTheme, onImportFont, onBackup, link, selectView,
                onNavigateFolder = { folder -> selectView(BackstageView.HOME); explorerNav = ExplorerNav(folder) },
            )
            AnimatedVisibility(
                visible = drawerOpen,
                enter = fadeIn(animationSpec = tween(SIDEBAR_ANIM_MS)),
                exit = if (animateClose) fadeOut(animationSpec = tween(SIDEBAR_ANIM_MS)) else ExitTransition.None,
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(Modifier.fillMaxSize().background(backstagePalette.materialColors.scrim.withAlpha(82).toComposeColor()).clickable { dismissDrawer() })
            }
            AnimatedVisibility(
                visible = drawerOpen,
                enter = slideInHorizontally(animationSpec = tween(SIDEBAR_ANIM_MS), initialOffsetX = { -it }),
                exit = if (animateClose) slideOutHorizontally(animationSpec = tween(SIDEBAR_ANIM_MS), targetOffsetX = { -it }) else ExitTransition.None,
            ) {
                val shape = MaterialTheme.shapes.large.copy(topStart = CornerSize(0.dp), bottomStart = CornerSize(0.dp))
                BackstageSidebar(
                    Modifier.width(DRAWER_WIDTH).background(backstagePalette.menuBg.toComposeColor(), shape).clip(shape).padding(vertical = SHEET_MARGIN),
                    nav, dismissDrawer,
                )
            }
        }
    }
}

/** A sidebar pick for the explorer: a pinned folder, a colour to filter the whole tree by, or neither for the root. */
private class ExplorerNav(val folderUri: String?, val color: Rgba? = null, val recent: Boolean = false)

/** The sidebar's line into the explorer: a pick to act on, and where the explorer reports what it shows. */
private class ExplorerLink(
    val nav: ExplorerNav?,
    val onNavHandled: () -> Unit,
    val onPlace: (folderDocId: String?, color: Rgba?, recent: Boolean) -> Unit,
)

/** What the folder drawer shows and does. */
private class SidebarNav(
    val homeSelected: Boolean,
    /** Whether Recent is showing; null leaves Recent out of the sidebar. */
    val recent: Boolean?,
    val onRecent: () -> Unit,
    /** Named colours only, by name; unnamed ones never reach the sidebar. */
    val colors: List<Pair<Rgba, String>>,
    val activeColor: Rgba?,
    val pins: List<PinnedFolder>,
    /** Index into [pins] of the folder the explorer is showing, or -1. */
    val activePin: Int,
    val onHome: () -> Unit,
    val onOpenColor: (Rgba) -> Unit,
    val onRenameColor: (Rgba) -> Unit,
    val onForgetColor: (Rgba) -> Unit,
    val onOpenPin: (PinnedFolder) -> Unit,
    val onUnpin: (PinnedFolder) -> Unit,
)

/** The full sidebar, drawn on the surface its caller gives it: a floating sheet on wide screens, a slide-over drawer on phones. */
@Composable
private fun BackstageSidebar(modifier: Modifier, nav: SidebarNav, onCollapse: () -> Unit) {
    val palette = LocalPalette.current
    Column(modifier.fillMaxHeight().padding(vertical = 8.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 2.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.app_name), color = palette.text.toComposeColor(), fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.weight(1f))
            Tooltip(stringResource(R.string.collapse_sidebar)) {
                IconButton(onClick = onCollapse) {
                    Icon(XnotesIcons.prev, stringResource(R.string.collapse_sidebar), tint = palette.text.toComposeColor(), modifier = Modifier.size(22.dp))
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Command(XnotesIcons.home, stringResource(R.string.home), selected = nav.homeSelected) { nav.onHome() }
            nav.recent?.let { on -> Command(XnotesIcons.clock, stringResource(R.string.recent), selected = on) { nav.onRecent() } }
            if (nav.colors.isNotEmpty()) {
                SidebarLabel(stringResource(R.string.toolbar_colours))
                nav.colors.forEach { (color, name) ->
                    key(color) {
                        ColorCommand(
                            color, name, selected = color == nav.activeColor,
                            onClick = { nav.onOpenColor(color) }, onRename = { nav.onRenameColor(color) }, onForget = { nav.onForgetColor(color) },
                        )
                    }
                }
            }
            if (nav.pins.isNotEmpty()) {
                SidebarLabel(stringResource(R.string.pinned))
                nav.pins.forEachIndexed { i, pin ->
                    key(pin.uri) {
                        PinnedCommand(pin.name, selected = i == nav.activePin, onClick = { nav.onOpenPin(pin) }, onUnpin = { nav.onUnpin(pin) })
                    }
                }
            }
        }
    }
}

/** The main pane (the explorer, or Preferences); shows a hamburger when the sidebar is hidden. */
@Composable
private fun BackstageMain(
    modifier: Modifier,
    editor: Editor,
    view: BackstageView,
    compact: Boolean,
    sidebarOpen: Boolean,
    onShowSidebar: () -> Unit,
    onBackToHome: () -> Unit,
    calls: ExplorerCalls,
    createMode: CreateMode,
    onCreateMode: (CreateMode) -> Unit,
    onImportCodeTheme: () -> Unit,
    onImportFont: () -> Unit,
    onBackup: (Boolean) -> Unit,
    link: ExplorerLink,
    onSelectView: (BackstageView) -> Unit,
    onNavigateFolder: (String?) -> Unit,
) {
    val palette = LocalPalette.current
    val claudeDesktop = LocalConfiguration.current.screenWidthDp >= CLAUDE_DESKTOP_WIDTH_DP
    Column(modifier) {
        // About's slim top bar (constant height so toggling the sidebar never shifts it) holds the
        // same leading control as Home/Preferences: a Back arrow to Home on compact, else a hamburger.
        if (view == BackstageView.ABOUT) {
            Box(
                Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = 6.dp, end = 12.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (compact) {
                    Tooltip(stringResource(R.string.back_to_home)) {
                        IconButton(onClick = onBackToHome) {
                            Icon(XnotesIcons.prev, stringResource(R.string.back_to_home), tint = palette.text.toComposeColor(), modifier = Modifier.size(24.dp))
                        }
                    }
                } else if (!sidebarOpen) {
                    Tooltip(stringResource(R.string.show_sidebar)) {
                        IconButton(onClick = onShowSidebar) {
                            Icon(XnotesIcons.menu, stringResource(R.string.show_sidebar), tint = palette.text.toComposeColor(), modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
        }
        val paneGutter = if (view == BackstageView.HOME) if (claudeDesktop) 0.dp else 8.dp else PANE_GUTTER
        val paneTop = if (view == BackstageView.HOME && claudeDesktop) 0.dp else 4.dp
        val paneBottom = if (view == BackstageView.HOME && claudeDesktop) 0.dp else 12.dp
        Box(Modifier.weight(1f).fillMaxWidth().padding(start = paneGutter, end = paneGutter, top = paneTop, bottom = paneBottom)) {
            when (view) {
                BackstageView.HOME -> HomePane(
                    editor, calls, createMode, onCreateMode, sidebarOpen, onShowSidebar, link, onSelectView, onNavigateFolder,
                )
                BackstageView.PREFERENCES -> PreferencesPane(editor, compact, sidebarOpen, onShowSidebar, onBackToHome, onImportCodeTheme, onImportFont, onBackup)
                BackstageView.TRASH -> TrashPane(editor, sidebarOpen, onShowSidebar) { onSelectView(BackstageView.PREFERENCES) }
                BackstageView.ABOUT -> AboutPane()
            }
        }
    }
}

/** A sidebar row's pill, inset in the sheet on the usual 48dp pitch and filled when [selected]; the caller adds its click and content padding. */
@Composable
private fun Modifier.sidebarRow(selected: Boolean): Modifier {
    val shape = MaterialTheme.shapes.large.nested(ROW_INSET, LocalDensity.current)
    return fillMaxWidth()
        .padding(horizontal = ROW_INSET, vertical = 2.dp)
        .height(44.dp)
        .clip(shape)
        .then(if (selected) Modifier.background(LocalPalette.current.selectionBackground.toComposeColor()) else Modifier)
}

/** Content padding inside a sidebar row's pill, wider on the text side (see the menus' rows). */
private val SIDEBAR_ROW_PADDING = PaddingValues(start = 12.dp, end = 16.dp)

@Composable
private fun Command(icon: ImageVector, label: String, selected: Boolean = false, count: String? = null, onClick: () -> Unit) {
    val palette = LocalPalette.current
    Row(
        Modifier
            .sidebarRow(selected)
            .clickable(onClick = onClick)
            .padding(SIDEBAR_ROW_PADDING),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = label, tint = (if (selected) palette.selectionForeground else palette.accent).toComposeColor(), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Text(
            label,
            color = if (selected) palette.selectionForeground.toComposeColor() else palette.text.toComposeColor(),
            fontSize = 15.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            modifier = Modifier.weight(1f),
        )
        if (count != null) Text(count, color = palette.textDim.toComposeColor(), fontSize = 13.sp)
    }
}

/** A small caption over a group of sidebar rows. */
@Composable
private fun SidebarLabel(text: String) {
    Text(
        text,
        color = LocalPalette.current.textDim.toComposeColor(),
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.4.sp,
        modifier = Modifier.padding(start = 20.dp, top = 14.dp, bottom = 6.dp),
    )
}

/** A named colour in the sidebar: shows everything carrying it; long-press to rename or forget the name. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ColorCommand(color: Rgba, name: String, selected: Boolean, onClick: () -> Unit, onRename: () -> Unit, onForget: () -> Unit) {
    val palette = LocalPalette.current
    var menuOpen by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier
                .sidebarRow(selected)
                .combinedClickable(onClick = onClick, onLongClick = { menuOpen = true })
                .padding(SIDEBAR_ROW_PADDING),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(12.dp).clip(CircleShape).background(codeOutline(color, palette.isDark).toComposeColor()))
            }
            Spacer(Modifier.width(14.dp))
            Text(
                name,
                color = (if (selected) palette.selectionForeground else palette.text).toComposeColor(),
                fontSize = 15.sp,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            MenuItem(stringResource(R.string.rename), XnotesIcons.edit, onClick = { menuOpen = false; onRename() })
            MenuItem(stringResource(R.string.remove_name), XnotesIcons.close, onClick = { menuOpen = false; onForget() })
        }
    }
}

/** Names a colour for every folder; a blank name forgets it, which also drops it from the sidebar. */
@Composable
internal fun ColorNameDialog(editor: Editor, color: Rgba, onDone: () -> Unit) {
    val scope = rememberCoroutineScope()
    NameDialog(
        title = stringResource(R.string.name_this_colour),
        initial = editor.colorNames[color].orEmpty(),
        confirmLabel = stringResource(R.string.save),
        placeholder = stringResource(R.string.colour_name_placeholder),
        allowEmpty = true,
        onConfirm = { name -> scope.launch { withContext(Dispatchers.IO) { editor.setColorName(color, name) }; onDone() } },
        onDismiss = onDone,
        onRemove = if (editor.colorNames[color] == null) null else {
            { scope.launch { withContext(Dispatchers.IO) { editor.setColorName(color, null) }; onDone() } }
        },
    )
}

/** A pinned folder in the sidebar; long-press offers to unpin it. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PinnedCommand(label: String, selected: Boolean, onClick: () -> Unit, onUnpin: () -> Unit) {
    val palette = LocalPalette.current
    var menuOpen by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier
                .sidebarRow(selected)
                .combinedClickable(onClick = onClick, onLongClick = { menuOpen = true })
                .padding(SIDEBAR_ROW_PADDING),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(XnotesIcons.folder, null, tint = (if (selected) palette.selectionForeground else palette.accent).toComposeColor(), modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(14.dp))
            Text(
                label,
                color = (if (selected) palette.selectionForeground else palette.text).toComposeColor(),
                fontSize = 15.sp,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            MenuItem(stringResource(R.string.unpin_from_sidebar), XnotesIcons.pin, onClick = { menuOpen = false; onUnpin() })
        }
    }
}

/** One row of the explorer's "Sort by" menu: a check and direction arrow mark the active field. */
@Composable
private fun SortOption(
    label: String,
    key: ExplorerSortKey,
    activeKey: ExplorerSortKey,
    descending: Boolean,
    onPick: (ExplorerSortKey, Boolean) -> Unit,
) {
    val active = key == activeKey
    ChoiceMenuItem(
        active,
        onClick = { if (active) onPick(key, !descending) else onPick(key, key != ExplorerSortKey.NAME) },
        trailingIcon = if (active) {
            { fg ->
                Icon(
                    if (descending) XnotesIcons.arrowDown else XnotesIcons.arrowUp,
                    if (descending) stringResource(R.string.sort_descending) else stringResource(R.string.sort_ascending),
                    tint = fg,
                    modifier = Modifier.size(18.dp),
                )
            }
        } else null,
    ) { fg -> Text(label, color = fg) }
}

// --- home pane: the folder explorer ---

/** The things the explorer can add to the current folder; shared by the quick-create button and the ⋮ menu. */
@Composable
private fun NewItemMenuItems(
    onClose: () -> Unit,
    onCreateMode: (CreateMode) -> Unit,
    onImportPdf: () -> Unit,
) {
    val tint = LocalPalette.current.accent.toComposeColor()
    // Taller and larger than a plain row: this is the explorer's primary create affordance.
    @Composable
    fun item(icon: ImageVector, label: String, onPick: () -> Unit) = DropdownMenuItem(
        text = { Text(label, fontSize = 15.sp) },
        leadingIcon = { Icon(icon, null, tint = tint, modifier = Modifier.size(21.dp)) },
        onClick = { onClose(); onPick() },
        modifier = Modifier.height(50.dp),
    )
    item(XnotesIcons.edit, stringResource(R.string.new_note_menu)) { onCreateMode(CreateMode.FILE) }
    item(XnotesIcons.canvas, stringResource(R.string.new_canvas_menu)) { onCreateMode(CreateMode.CANVAS) }
    item(XnotesIcons.importDoc, stringResource(R.string.import_pdf)) { onImportPdf() }
    item(XnotesIcons.newFolder, stringResource(R.string.new_folder_menu)) { onCreateMode(CreateMode.FOLDER) }
}

/** What the explorer hands back to the activity: opening, sharing and exporting files it can't do itself. */
private class ExplorerCalls(
    val openFile: (String) -> Unit,
    val pickRoot: () -> Unit,
    val importPdf: () -> Unit,
    val shareFile: (String) -> Unit,
    val shareFiles: (List<String>) -> Unit,
    val saveCopyFile: (String) -> Unit,
    val exportFilePdf: (String) -> Unit,
    val openSplit: (String, String) -> Unit,
    /** Opens a file beside the note last open, or null when there is none to pair it with. */
    val openBeside: (String) -> (() -> Unit)?,
    /** Exports picked items as PDFs, zipped under the given name; the callback runs once a destination is chosen. */
    val exportPdfs: (List<BrowseEntry>, String, () -> Unit) -> Unit,
    val importTemplate: () -> Unit,
    val templateFromImage: (com.xnotes.core.template.TemplateKind) -> Unit,
)

@Composable
private fun HomePane(
    editor: Editor,
    calls: ExplorerCalls,
    createMode: CreateMode,
    onCreateMode: (CreateMode) -> Unit,
    sidebarOpen: Boolean,
    onShowSidebar: () -> Unit,
    link: ExplorerLink,
    onSelectView: (BackstageView) -> Unit,
    onNavigateFolder: (String?) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val claudeDesktop = screenWidthDp >= CLAUDE_DESKTOP_WIDTH_DP
    val palette = LocalPalette.current
    val desktopPalette = remember(palette) { palette.claudeDesktopPalette() }
    val animationsEnabled = rememberSystemAnimationsEnabled()
    var panelOpen by remember { mutableStateOf(true) }
    var panelSection by remember { mutableStateOf(ClaudePanelSection.NOTES) }
    val panelWidth by animateDpAsState(
        targetValue = if (panelOpen && claudeDesktop) 272.dp else 0.dp,
        animationSpec = if (animationsEnabled) tween(220, easing = FastOutSlowInEasing) else androidx.compose.animation.core.snap(),
        label = "claudePanelWidth",
    )
    // A tap on empty space anywhere in the pane drops focus from the search field, dismissing it
    // (children like tiles and buttons consume their own taps, so this only fires "outside").
    CompositionLocalProvider(LocalPalette provides if (claudeDesktop) desktopPalette else palette) {
        Box(
            Modifier.fillMaxSize()
                .background((if (claudeDesktop) desktopPalette else palette).desk.toComposeColor())
                .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } },
        ) {
            if (claudeDesktop) {
                Row(Modifier.fillMaxSize()) {
                    ClaudeNavigationRail(
                        selected = panelSection,
                        onCreate = { onCreateMode(CreateMode.FILE) },
                        onSelect = { section ->
                            when (section) {
                                ClaudePanelSection.NOTES -> {
                                    panelSection = section
                                    panelOpen = true
                                    onNavigateFolder(null)
                                }
                                ClaudePanelSection.FOLDERS, ClaudePanelSection.FAVORITES -> {
                                    panelSection = section
                                    panelOpen = true
                                }
                                ClaudePanelSection.TRASH -> onSelectView(BackstageView.TRASH)
                                ClaudePanelSection.SETTINGS -> onSelectView(BackstageView.PREFERENCES)
                            }
                        },
                    )
                    ClaudeNotesPanel(
                        editor = editor,
                        width = panelWidth,
                        section = panelSection,
                        animationsEnabled = animationsEnabled,
                        onCollapse = { panelOpen = false },
                        onOpenNote = { calls.openFile(it.documentUri) },
                        onOpenFolder = { onNavigateFolder(it.documentUri) },
                    )
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        ExplorerSection(
                            editor, calls, createMode, onCreateMode, sidebarOpen, onShowSidebar, link, onSelectView,
                            desktopMode = true,
                            onToggleDesktopPanel = { panelOpen = !panelOpen },
                            desktopPanelOpen = panelOpen,
                            animationsEnabled = animationsEnabled,
                        )
                    }
                }
            } else {
                ExplorerSection(
                    editor, calls, createMode, onCreateMode, sidebarOpen, onShowSidebar, link, onSelectView,
                    desktopMode = false,
                    onToggleDesktopPanel = {},
                    desktopPanelOpen = false,
                    animationsEnabled = animationsEnabled,
                )
            }
        }
    }
}

private enum class ClaudePanelSection { NOTES, FOLDERS, FAVORITES, TRASH, SETTINGS }

private data class ClaudeNoteRow(val entry: BrowseEntry, val opened: Long? = null)
private data class ClaudeQuickEntry(val entry: BrowseEntry, val folder: Boolean)

private fun Palette.claudeDesktopPalette(): Palette = copy(
    bg = Rgba(0x1F, 0x1F, 0x1D, 255),
    panel = Rgba(0x26, 0x26, 0x24, 255),
    paper = Rgba(0x26, 0x26, 0x24, 255),
    paperBorder = Rgba(0x36, 0x36, 0x33, 255),
    border = Rgba(0x36, 0x36, 0x33, 255),
    text = Rgba(0xEC, 0xEB, 0xE6, 255),
    textDim = Rgba(0x9A, 0x98, 0x91, 255),
    surface = Rgba(0x26, 0x26, 0x24, 255),
    surfaceHi = Rgba(0x30, 0x30, 0x2E, 255),
    menuBg = Rgba(0x26, 0x26, 0x24, 255),
    isDark = true,
)

@Composable
private fun rememberSystemAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) != 0f
        } catch (_: SecurityException) {
            true
        }
    }
}

@Composable
private fun ClaudeNavigationRail(
    selected: ClaudePanelSection,
    onCreate: () -> Unit,
    onSelect: (ClaudePanelSection) -> Unit,
) {
    val palette = LocalPalette.current
    Column(
        Modifier.width(56.dp).fillMaxHeight().background(palette.bg.toComposeColor()).padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        IconButton(
            onClick = onCreate,
            modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFECEBE6)),
        ) {
            Icon(XnotesIcons.plus, stringResource(R.string.new_note), tint = Color(0xFF1F1F1D), modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(20.dp))
        ClaudeRailButton(XnotesIcons.home, stringResource(R.string.home), selected == ClaudePanelSection.NOTES) { onSelect(ClaudePanelSection.NOTES) }
        ClaudeRailButton(XnotesIcons.folder, stringResource(R.string.folder_navigation), selected == ClaudePanelSection.FOLDERS) { onSelect(ClaudePanelSection.FOLDERS) }
        ClaudeRailButton(XnotesIcons.bookmark, stringResource(R.string.pinned), selected == ClaudePanelSection.FAVORITES) { onSelect(ClaudePanelSection.FAVORITES) }
        ClaudeRailButton(XnotesIcons.trash, stringResource(R.string.trash), selected == ClaudePanelSection.TRASH) { onSelect(ClaudePanelSection.TRASH) }
        Spacer(Modifier.weight(1f))
        ClaudeRailButton(XnotesIcons.sliders, stringResource(R.string.preferences), selected == ClaudePanelSection.SETTINGS) { onSelect(ClaudePanelSection.SETTINGS) }
    }
}

@Composable
private fun ClaudeRailButton(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    val palette = LocalPalette.current
    Tooltip(label) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.padding(vertical = 4.dp).size(40.dp).clip(RoundedCornerShape(14.dp))
                .background(if (selected) palette.surfaceHi.toComposeColor() else Color.Transparent),
        ) {
            Icon(icon, label, tint = if (selected) palette.text.toComposeColor() else palette.textDim.toComposeColor(), modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun ClaudeNotesPanel(
    editor: Editor,
    width: Dp,
    section: ClaudePanelSection,
    animationsEnabled: Boolean,
    onCollapse: () -> Unit,
    onOpenNote: (BrowseEntry) -> Unit,
    onOpenFolder: (BrowseEntry) -> Unit,
) {
    val palette = LocalPalette.current
    val root = editor.browseRoot
    val recent by produceState<List<RecentEntry>?>(null, root, editor.recentDocs, editor.tabs.homeEpoch, editor.treeVersion) {
        value = if (root == null) emptyList() else withContext(Dispatchers.IO) { editor.recentEntries(root) }
    }
    val folders by produceState<List<BrowseEntry>?>(null, root, editor.treeVersion) {
        value = if (root == null) emptyList() else withContext(Dispatchers.IO) {
            editor.browseChildren(root, editor.browseRootDocId(root)).filter { it.isDir }
        }
    }
    val favorites by produceState<List<BrowseEntry>?>(null, root, editor.notePins, editor.treeVersion) {
        value = if (root == null) emptyList() else withContext(Dispatchers.IO) { editor.pinnedEntries(root) }
    }
    var query by remember(section) { mutableStateOf("") }
    var newestFirst by remember { mutableStateOf(true) }
    val words = rememberExplorerWords()
    val now = System.currentTimeMillis()
    val header = when (section) {
        ClaudePanelSection.FOLDERS -> stringResource(R.string.folder_navigation)
        ClaudePanelSection.FAVORITES -> stringResource(R.string.pinned)
        else -> stringResource(R.string.claude_recent_notes)
    }
    val waiting = when (section) {
        ClaudePanelSection.FOLDERS -> folders == null
        ClaudePanelSection.FAVORITES -> favorites == null
        else -> recent == null
    }
    val rows = remember(section, recent, folders, favorites, query, newestFirst) {
        val source = when (section) {
            ClaudePanelSection.FOLDERS -> folders.orEmpty().map { ClaudeNoteRow(it) }
            ClaudePanelSection.FAVORITES -> favorites.orEmpty().map { ClaudeNoteRow(it) }
            else -> recent.orEmpty().map { ClaudeNoteRow(it.entry, it.opened) }
        }
        val filtered = source.filter { it.entry.name.contains(query.trim(), ignoreCase = true) }
        if (section == ClaudePanelSection.NOTES && !newestFirst) filtered.sortedBy { it.opened } else filtered
    }

    Column(
        Modifier.width(width).fillMaxHeight().clip(RectangleShape)
            .background(palette.panel.toComposeColor())
            .drawBehind { drawLine(palette.border.toComposeColor(), Offset(size.width, 0f), Offset(size.width, size.height), 1.dp.toPx()) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(Modifier.fillMaxWidth().height(40.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(header, color = palette.text.toComposeColor(), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Tooltip(stringResource(R.string.collapse_sidebar)) {
                IconButton(onClick = onCollapse, modifier = Modifier.size(36.dp)) {
                    Icon(XnotesIcons.prev, stringResource(R.string.collapse_sidebar), tint = palette.textDim.toComposeColor(), modifier = Modifier.size(18.dp))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth().height(40.dp).clip(RoundedCornerShape(12.dp))
                .background(palette.bg.toComposeColor()).border(1.dp, palette.border.toComposeColor(), RoundedCornerShape(12.dp))
                .padding(start = 10.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(XnotesIcons.search, null, tint = palette.textDim.toComposeColor(), modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(8.dp))
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = TextStyle(color = palette.text.toComposeColor(), fontSize = 13.sp),
                cursorBrush = SolidColor(palette.text.toComposeColor()),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    Box {
                        if (query.isEmpty()) Text(stringResource(R.string.claude_search_placeholder), color = palette.textDim.toComposeColor(), fontSize = 13.sp)
                        inner()
                    }
                },
            )
            Tooltip(stringResource(R.string.sort_modified)) {
                IconButton(onClick = { newestFirst = !newestFirst }, modifier = Modifier.size(36.dp)) {
                    Icon(XnotesIcons.sort, stringResource(R.string.sort_modified), tint = palette.textDim.toComposeColor(), modifier = Modifier.size(17.dp))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        when {
            waiting -> ClaudeLoadingDots(animationsEnabled, Modifier.fillMaxWidth().padding(top = 20.dp))
            rows.isEmpty() -> Text(
                stringResource(if (section == ClaudePanelSection.FOLDERS) R.string.folder_empty else R.string.recent_empty),
                color = palette.textDim.toComposeColor(),
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            )
            else -> LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(rows, key = { it.entry.documentUri }) { row ->
                    val entry = row.entry
                    val title = entryLabel(entry)
                    val trailing = row.opened?.let { openedLabel(words, it, now) }
                    ClaudePanelEntry(
                        key = entry.documentUri,
                        title = title,
                        detail = trailing,
                        icon = if (entry.isDir) XnotesIcons.folder else kindIcon(entryKind(entry)),
                        animationsEnabled = animationsEnabled,
                        onClick = { if (entry.isDir) onOpenFolder(entry) else onOpenNote(entry) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ClaudePanelEntry(
    key: String,
    title: String,
    detail: String?,
    icon: ImageVector,
    animationsEnabled: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalPalette.current
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val pressed by source.collectIsPressedAsState()
    val color by animateColorAsState(
        targetValue = if (hovered || pressed) palette.surfaceHi.toComposeColor() else Color.Transparent,
        animationSpec = if (animationsEnabled) tween(160) else androidx.compose.animation.core.snap(),
        label = "claudeEntrySurface",
    )
    val entered = rememberClaudeEntryAnimation(key, animationsEnabled)
    Row(
        Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(10.dp))
            .background(color).hoverable(source).clickable(interactionSource = source, indication = null, onClick = onClick)
            .graphicsLayer { alpha = entered.first; translationY = entered.second },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = palette.textDim.toComposeColor(), modifier = Modifier.padding(start = 10.dp).size(17.dp))
        Spacer(Modifier.width(9.dp))
        Text(title, color = palette.text.toComposeColor(), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        if (!detail.isNullOrBlank()) {
            Text(detail, color = palette.textDim.toComposeColor(), fontSize = 11.sp, maxLines = 1, modifier = Modifier.padding(start = 6.dp, end = 9.dp))
        }
    }
}

@Composable
private fun ClaudeQuickAccessRow(
    entries: List<ClaudeQuickEntry>,
    animationsEnabled: Boolean,
    onClick: (ClaudeQuickEntry) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        entries.forEach { item ->
            key(item.entry.documentUri) {
                ClaudeQuickCard(
                    key = item.entry.documentUri,
                    icon = if (item.folder) XnotesIcons.folder else kindIcon(entryKind(item.entry)),
                    title = entryLabel(item.entry),
                    animationsEnabled = animationsEnabled,
                    onClick = { onClick(item) },
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ClaudeQuickCard(
    key: String,
    icon: ImageVector,
    title: String,
    animationsEnabled: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalPalette.current
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val pressed by source.collectIsPressedAsState()
    val background by animateColorAsState(
        if (hovered || pressed) palette.surfaceHi.toComposeColor() else palette.panel.toComposeColor(),
        if (animationsEnabled) tween(160) else androidx.compose.animation.core.snap(),
        label = "claudeQuickSurface",
    )
    val entered = rememberClaudeEntryAnimation(key, animationsEnabled)
    Row(
        Modifier.widthIn(min = 128.dp, max = 180.dp).height(42.dp)
            .clip(RoundedCornerShape(10.dp)).background(background)
            .border(1.dp, palette.border.toComposeColor(), RoundedCornerShape(10.dp))
            .hoverable(source).clickable(interactionSource = source, indication = null, onClick = onClick)
            .graphicsLayer { alpha = entered.first; translationY = entered.second }
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = palette.textDim.toComposeColor(), modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(title, color = palette.text.toComposeColor(), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ClaudeWorkspaceSearch(
    modifier: Modifier = Modifier,
    query: String,
    onQueryChange: (String) -> Unit,
    onCreateNote: () -> Unit,
) {
    val palette = LocalPalette.current
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    BackHandler(enabled = query.isNotEmpty()) {
        focusManager.clearFocus()
        onQueryChange("")
    }
    Row(
        modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 18.dp)
            .height(58.dp).clip(RoundedCornerShape(18.dp))
            .background(palette.panel.toComposeColor())
            .border(1.dp, palette.border.toComposeColor(), RoundedCornerShape(18.dp))
            .padding(start = 16.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(XnotesIcons.search, null, tint = palette.textDim.toComposeColor(), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = TextStyle(color = palette.text.toComposeColor(), fontSize = 14.sp),
            cursorBrush = SolidColor(palette.text.toComposeColor()),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
            modifier = Modifier.weight(1f),
            decorationBox = { inner ->
                Box {
                    if (query.isEmpty()) Text(stringResource(R.string.claude_search_workspace), color = palette.textDim.toComposeColor(), fontSize = 14.sp)
                    inner()
                }
            },
        )
        IconButton(onClick = onCreateNote, modifier = Modifier.size(42.dp).clip(CircleShape).background(Color(0xFFECEBE6))) {
            Icon(XnotesIcons.plus, stringResource(R.string.new_note), tint = Color(0xFF1F1F1D), modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun rememberClaudeEntryAnimation(key: String, enabled: Boolean): Pair<Float, Float> {
    var shown by remember(key, enabled) { mutableStateOf(!enabled) }
    LaunchedEffect(key, enabled) { if (enabled) shown = true }
    val spec = if (enabled) tween<Float>(250, easing = FastOutSlowInEasing) else androidx.compose.animation.core.snap()
    val alpha by animateFloatAsState(if (shown) 1f else 0f, spec, label = "claudeCardAlpha")
    val offset by animateFloatAsState(if (shown) 0f else -6f, spec, label = "claudeCardOffset")
    val density = LocalDensity.current
    return alpha to with(density) { offset.dp.toPx() }
}

@Composable
private fun ClaudeLoadingDots(animationsEnabled: Boolean, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "claudeLoadingDots")
    val alpha1 by if (animationsEnabled) transition.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse), label = "dotOne",
    ) else remember { mutableStateOf(0.55f) }
    val alpha2 by if (animationsEnabled) transition.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, delayMillis = 180), RepeatMode.Reverse), label = "dotTwo",
    ) else remember { mutableStateOf(0.55f) }
    val alpha3 by if (animationsEnabled) transition.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, delayMillis = 360), RepeatMode.Reverse), label = "dotThree",
    ) else remember { mutableStateOf(0.55f) }
    Row(modifier, horizontalArrangement = Arrangement.Center) {
        listOf(alpha1, alpha2, alpha3).forEach { alpha ->
            Text("•", color = LocalPalette.current.textDim.toComposeColor(), modifier = Modifier.alpha(alpha).padding(horizontal = 2.dp))
        }
    }
}

private fun greetingResource(hour: Int): Int = when (hour) {
    in 0..1 -> R.string.greeting_night_shift
    in 2..3 -> R.string.greeting_still_awake
    in 4..5 -> R.string.greeting_dawn
    in 6..8 -> R.string.greeting_morning
    in 9..11 -> R.string.greeting_late_morning
    in 12..13 -> R.string.greeting_good_day
    in 14..15 -> R.string.greeting_work_well
    in 16..17 -> R.string.greeting_winding_down
    in 18..19 -> R.string.greeting_evening
    in 20..21 -> R.string.greeting_quiet_evening
    in 22..23 -> R.string.greeting_good_night
    else -> error("Hour must be between 0 and 23")
}

/** The explorer's quick-create button, the ⋮ menu's New block; while items are picked it stretches into an Export PDF pill. */
@Composable
private fun CreateButton(
    exporting: Boolean,
    onCreateMode: (CreateMode) -> Unit,
    onImportPdf: () -> Unit,
    onExport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val palette = LocalPalette.current
    val createLabel = stringResource(R.string.create_new)
    val exportLabel = stringResource(R.string.export_pdf_action)
    Box(modifier) {
        // One button throughout, so the pill grows out of the circle instead of replacing it.
        Tooltip(if (exporting) exportLabel else createLabel) {
            ExtendedFloatingActionButton(
                text = {
                    Text(exportLabel, color = palette.onAccent.toComposeColor())
                },
                icon = {
                    Crossfade(exporting, label = "createButtonIcon") { e ->
                        val icon = if (e) XnotesIcons.pdfFile else XnotesIcons.edit
                        val desc = if (e) exportLabel else createLabel
                        Icon(icon, desc, Modifier.size(24.dp), tint = palette.onAccent.toComposeColor())
                    }
                },
                onClick = { if (exporting) onExport() else menuOpen = true },
                expanded = exporting,
                shape = CircleShape,
                containerColor = palette.accent.toComposeColor(),
            )
        }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            NewItemMenuItems({ menuOpen = false }, onCreateMode, onImportPdf)
        }
    }
}

// --- explorer section ---

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun ExplorerSection(
    editor: Editor,
    calls: ExplorerCalls,
    createMode: CreateMode,
    onCreateMode: (CreateMode) -> Unit,
    sidebarOpen: Boolean,
    onShowSidebar: () -> Unit,
    link: ExplorerLink,
    onSelectView: (BackstageView) -> Unit,
    desktopMode: Boolean,
    onToggleDesktopPanel: () -> Unit,
    desktopPanelOpen: Boolean,
    animationsEnabled: Boolean,
) {
    val palette = LocalPalette.current
    val liquidGlass = LocalGlassLook.current.on
    val glassAvailable = LocalGlassLook.current.shown
    var currentHour by remember { mutableIntStateOf(LocalTime.now().hour) }
    LaunchedEffect(Unit) {
        while (true) {
            val now = LocalTime.now()
            currentHour = now.hour
            delay((60 - now.minute) * 60_000L - now.second * 1_000L)
        }
    }
    val root = editor.browseRoot
    val nav = link.nav
    if (root == null) {
        if (nav != null) LaunchedEffect(nav) { link.onNavHandled() }
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
                if (!sidebarOpen) {
                    Tooltip(stringResource(R.string.show_sidebar)) {
                        IconButton(onClick = onShowSidebar) {
                            Icon(XnotesIcons.menu, stringResource(R.string.show_sidebar), tint = palette.text.toComposeColor(), modifier = Modifier.size(24.dp))
                        }
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.app_name), color = palette.text.toComposeColor(), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Spacer(Modifier.weight(1f))
                var moreOpen by remember { mutableStateOf(false) }
                Box {
                    ExplorerIcon(XnotesIcons.more, stringResource(R.string.more)) { moreOpen = true }
                    DropdownMenu(expanded = moreOpen, onDismissRequest = { moreOpen = false }) {
                        MenuItem(stringResource(R.string.trash), XnotesIcons.trash, onClick = { moreOpen = false; onSelectView(BackstageView.TRASH) })
                        MenuItem(stringResource(R.string.about), XnotesIcons.info, onClick = { moreOpen = false; onSelectView(BackstageView.ABOUT) })
                        MenuItem(stringResource(R.string.preferences), XnotesIcons.sliders, onClick = { moreOpen = false; onSelectView(BackstageView.PREFERENCES) })
                    }
                }
            }
            Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.weight(1f))
                EmptyIllustration(EmptyArt.PAGES)
                Spacer(Modifier.height(20.dp))
                Text(stringResource(R.string.choose_folder_hint), color = palette.textDim.toComposeColor(), fontSize = 14.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PrimaryButton(XnotesIcons.folder, stringResource(R.string.choose_folder), Modifier.fillMaxHeight(), calls.pickRoot)
                    PrimaryButton(XnotesIcons.database, stringResource(R.string.use_app_storage), Modifier.fillMaxHeight()) { editor.useInternalStorage() }
                }
                Spacer(Modifier.weight(1f))
            }
        }
        return
    }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val words = rememberExplorerWords()
    val density = LocalDensity.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val compactScreen = screenWidthDp < COMPACT_WIDTH_DP
    // The pane's width with the rail beside it (a compact screen's drawer covers it instead), so folding the sidebar never reflows the gallery.
    val desktopChromeWidth = if (desktopMode) 56 + (if (desktopPanelOpen) 272 else 0) else 0
    val mainContentWidthDp = (screenWidthDp - desktopChromeWidth).coerceAtLeast(320)
    val availableContentWidth = mainContentWidthDp.dp - PANE_GUTTER * 2
    val prefs = remember(editor.prefsVersion) { editor.preferences }
    val rootDocId = remember(root) { editor.browseRootDocId(root) }
    val stack = remember(root) { mutableStateListOf<Pair<String, String>>() }
    val currentDocId = if (stack.isEmpty()) rootDocId else stack.last().first
    var refreshKey by remember(root) { mutableIntStateOf(0) }
    var fieldError by remember(root) { mutableStateOf<String?>(null) }
    var renaming by remember(root) { mutableStateOf<BrowseEntry?>(null) }
    val selection = remember(root) { mutableStateListOf<BrowseEntry>() }
    // Notes picked for Merge, in pick order, while its review dialog is up.
    var merging by remember(root) { mutableStateOf<List<BrowseEntry>?>(null) }
    merging?.let { picked ->
        MergeDialog(picked, onDismiss = { merging = null }) { order, name ->
            merging = null
            editor.mergeNotes(order.map { it.documentUri }, name) { made ->
                if (made == null) return@mergeNotes
                selection.clear()
                refreshKey++
                editor.say(
                    context.getString(R.string.merged_into, com.xnotes.core.util.DocumentKind.stripSuffix(made.name)),
                    context.getString(R.string.open) to { calls.openFile(made.uri) },
                )
            }
        }
    }
    var clipboard by remember(root) { mutableStateOf<ClipItem?>(null) }
    var pendingDelete by remember(root) { mutableStateOf<List<BrowseEntry>?>(null) }
    var moving by remember(root) { mutableStateOf<List<BrowseEntry>?>(null) }
    var previewing by remember(root) { mutableStateOf<BrowseEntry?>(null) }
    var opError by remember(root) { mutableStateOf<String?>(null) }
    var query by remember(root) { mutableStateOf("") }
    // Set from the sidebar: the whole tree's items carrying this colour, shown in place of the folder.
    var colorFilter by remember(root) { mutableStateOf<Rgba?>(null) }
    var kindFilter by remember(root) { mutableStateOf<EntryKind?>(null) }
    // Set from the sidebar: what was opened lately, from every folder, in place of the folder.
    var showRecent by remember(root) { mutableStateOf(false) }
    var includeSubfolders by remember(root) { mutableStateOf(true) }
    var timelineMonth by remember(root) { mutableStateOf<YearMonth?>(null) }
    var columnsPick by remember(root) { mutableStateOf<BrowseEntry?>(null) }
    var namingColor by remember(root) { mutableStateOf<Rgba?>(null) }
    var metaTick by remember(root) { mutableIntStateOf(0) }
    fun clearUp() { selection.clear(); opError = null; columnsPick = null }
    // A sidebar pick either filters by a colour or replaces the path with a folder's chain from the root.
    LaunchedEffect(nav) {
        val target = nav ?: return@LaunchedEffect
        val color = target.color
        if (target.recent) {
            showRecent = true
            colorFilter = null
        } else if (color != null) {
            colorFilter = color
            showRecent = false
        } else {
            val folderUri = target.folderUri
            val chain = if (folderUri == null) emptyList() else withContext(Dispatchers.IO) { editor.folderChain(root, folderUri) }
            if (chain == null) {
                opError = context.getString(R.string.err_open_folder)
            } else {
                stack.clear()
                stack.addAll(chain)
                opError = null
            }
            colorFilter = null
            showRecent = false
        }
        selection.clear()
        columnsPick = null
        query = ""
        link.onNavHandled()
    }
    LaunchedEffect(currentDocId, colorFilter, showRecent) { link.onPlace(if (stack.isEmpty()) null else currentDocId, colorFilter, showRecent) }
    LaunchedEffect(query) { if (query.isNotBlank()) { colorFilter = null; showRecent = false } }
    // Home opens on the folder last shown when set to; until that's settled, nothing is saved over it.
    var settled by remember(root) { mutableStateOf(false) }
    LaunchedEffect(root) {
        val last = editor.lastFolder
        if (prefs.homeOpensTo == "last" && nav == null && last != null && stack.isEmpty()) {
            withContext(Dispatchers.IO) { editor.folderChain(root, last) }?.let { chain -> if (stack.isEmpty()) stack.addAll(chain) }
        }
        settled = true
    }
    LaunchedEffect(currentDocId, settled) {
        if (settled) editor.setLastFolder(if (stack.isEmpty()) null else android.provider.DocumentsContract.buildDocumentUriUsingTree(android.net.Uri.parse(root), currentDocId).toString())
    }
    // Changing folders drops a stale query so it can't carry into a folder the user just opened.
    LaunchedEffect(currentDocId) { query = "" }
    // Inside a subfolder, back climbs one level out (this sits below the Backstage's root
    // handler, so it's consulted first and only fires while there's a folder to leave).
    BackHandler(enabled = stack.isNotEmpty() && colorFilter == null) {
        stack.removeAt(stack.lastIndex)
        clearUp()
    }
    BackHandler(enabled = colorFilter != null) {
        colorFilter = null
        selection.clear()
    }
    BackHandler(enabled = showRecent) {
        showRecent = false
        selection.clear()
    }

    val folderKey = editor.folderKey(root, currentDocId)
    val view = editor.viewFor(folderKey)
    val setView: (ExplorerView) -> Unit = { editor.setView(folderKey, it) }
    val setViewNow = rememberUpdatedState(setView)
    val searching = query.isNotBlank()
    val flat = searching || colorFilter != null || showRecent
    val layout = when {
        flat && (view.layout == ExplorerLayout.COLUMNS || view.layout == ExplorerLayout.TIMELINE) -> ExplorerLayout.GRID
        compactScreen && view.layout == ExplorerLayout.COLUMNS -> ExplorerLayout.LIST
        else -> view.layout
    }
    val layoutOptions = (prefs.switcherLayouts + ExplorerLayout.entries).distinct()
        .filterNot { compactScreen && it == ExplorerLayout.COLUMNS }
    // Listing. Re-keyed on each return to Home so coming back from the editor re-queries the folder, picking up
    // the just-closed note's new mtime (its tile refreshes) and any newly created/discovered items.
    val entries by produceState(editor.cachedChildren(root, currentDocId), root, currentDocId, refreshKey, editor.tabs.homeEpoch, editor.treeVersion) {
        value = withContext(Dispatchers.IO) { editor.browseChildren(root, currentDocId) }
    }
    val trimmed = query.trim()
    // When searching, recurse the whole subtree (debounced) and show only the matching notes — no
    // folders, since a deep hit doesn't belong to the folder the breadcrumb is sitting in.
    val results by produceState<List<BrowseEntry>?>(emptyList(), root, currentDocId, trimmed, refreshKey, editor.tabs.homeEpoch, editor.treeVersion) {
        if (trimmed.isEmpty()) { value = emptyList(); return@produceState }
        value = null
        delay(250) // debounce keystrokes before walking the tree
        value = withContext(Dispatchers.IO) { editor.searchNotes(root, currentDocId, trimmed) }
    }
    val colorResults by produceState<List<BrowseEntry>?>(null, root, colorFilter, refreshKey, editor.tabs.homeEpoch, editor.treeVersion) {
        val c = colorFilter ?: run { value = emptyList(); return@produceState }
        value = null
        value = withContext(Dispatchers.IO) { editor.findByColor(root, c) }
    }
    val timeline by produceState<TreeFiles?>(null, root, currentDocId, includeSubfolders, refreshKey, editor.tabs.homeEpoch, editor.treeVersion, layout == ExplorerLayout.TIMELINE) {
        if (layout != ExplorerLayout.TIMELINE) return@produceState
        value = withContext(Dispatchers.IO) { editor.filesUnder(root, currentDocId, includeSubfolders) }
    }
    val shelves = prefs.homeOpensTo == "shelves" && stack.isEmpty() && !flat &&
        (layout == ExplorerLayout.GRID || layout == ExplorerLayout.GALLERY || layout == ExplorerLayout.LIST)
    val recents by produceState<List<RecentEntry>?>(null, root, showRecent || shelves, editor.recentDocs, refreshKey, editor.tabs.homeEpoch, editor.treeVersion) {
        if (desktopMode || showRecent || shelves) value = withContext(Dispatchers.IO) { editor.recentEntries(root) }
    }
    val recentByUri = remember(recents) { recents.orEmpty().associateBy { it.entry.documentUri } }
    // Pinned notes head the top folder in the layouts that read top to bottom, nowhere else.
    val showPinned = stack.isEmpty() && !flat &&
        (layout == ExplorerLayout.GRID || layout == ExplorerLayout.GALLERY || layout == ExplorerLayout.LIST)
    val pinnedRaw by produceState(emptyList<BrowseEntry>(), root, showPinned, editor.notePins, refreshKey, editor.tabs.homeEpoch, editor.treeVersion) {
        value = if (showPinned && editor.notePins.isNotEmpty()) withContext(Dispatchers.IO) { editor.pinnedEntries(root) } else emptyList()
    }
    val pinnedUris = remember(pinnedRaw) { pinnedRaw.mapTo(HashSet()) { it.documentUri } }
    val source: List<BrowseEntry>? = when {
        showRecent -> recents?.map { it.entry }
        colorFilter != null -> colorResults
        searching -> results
        layout == ExplorerLayout.TIMELINE -> timeline?.files
        // A pinned note living in the top folder shows under Pinned only.
        showPinned && pinnedUris.isNotEmpty() -> entries?.filterNot { it.documentUri in pinnedUris }
        else -> entries
    }
    // Page counts, PDF flags and the created times files record fill in behind the listing, a few files at a time.
    LaunchedEffect(source) {
        val todo = source?.filter { !it.isDir && editor.cachedMeta(it) == null && DocumentKind.isDocument(it.name) }
        if (todo.isNullOrEmpty()) return@LaunchedEffect
        for (chunk in todo.chunked(6)) {
            withContext(Dispatchers.IO) { chunk.forEach { editor.docMetaFor(it) } }
            metaTick++
        }
    }
    val kindOf: (BrowseEntry) -> EntryKind = { entryKind(it) }
    val withCreated: (BrowseEntry) -> BrowseEntry = { e -> editor.createdOf(e).let { if (it == e.created) e else e.copy(created = it) } }
    val arrange: (List<BrowseEntry>) -> List<BrowseEntry> = remember(view.sortKey, view.descending, view.folders, kindFilter, metaTick) {
        { list ->
            list.filter { e -> if (e.isDir) view.folders != FolderPlacement.HIDDEN && kindFilter == null else kindFilter == null || kindOf(e) == kindFilter }
                .map(withCreated)
                .sortedWith(explorerComparator(view.sortKey, view.descending, foldersFirst = view.folders != FolderPlacement.MIXED) { it.created })
        }
    }
    // Recent keeps the order things were opened in.
    val arranged = remember(source, arrange, showRecent) {
        if (showRecent) source?.filter { kindFilter == null || kindOf(it) == kindFilter } else source?.let(arrange)
    }
    // Columns are how one gets around in that layout, so their folders stay whatever the placement says.
    val columnsArrange: (List<BrowseEntry>) -> List<BrowseEntry> = remember(view.sortKey, view.descending, kindFilter, metaTick) {
        { list ->
            list.filter { e -> e.isDir || kindFilter == null || kindOf(e) == kindFilter }
                .map(withCreated)
                .sortedWith(explorerComparator(view.sortKey, view.descending) { it.created })
        }
    }
    val pinned = remember(pinnedRaw, arrange, showPinned) { if (showPinned) arrange(pinnedRaw).filterNot { it.isDir } else emptyList() }
    val now = remember(arranged) { System.currentTimeMillis() }
    val folderRow = remember(arranged, view.folders, layout) {
        if (view.folders == FolderPlacement.TOP && layout != ExplorerLayout.TIMELINE) arranged.orEmpty().filter { it.isDir } else emptyList()
    }
    val pool = remember(arranged, view.folders) { if (view.folders == FolderPlacement.MIXED) arranged.orEmpty() else arranged.orEmpty().filterNot { it.isDir } }
    val colorNames = editor.colorNames
    val groups = remember(pool, view.groupBy, view.sortKey, view.descending, colorNames, metaTick, showRecent) {
        groupEntries(
            words,
            pool, if (showRecent) GroupBy.NONE else view.groupBy, view.sortKey, view.descending, kindOf, { colorNames[it] }, now, ZoneId.systemDefault(),
            WeekFields.of(java.util.Locale.getDefault()).firstDayOfWeek,
        )
    }
    val metas = remember(arranged, metaTick) { arranged.orEmpty().filter { !it.isDir }.associate { it.documentUri to editor.cachedMeta(it) } }
    val counts by produceState(emptyMap<String, Int>(), root, arranged, prefs.showFolderCounts) {
        val folders = arranged.orEmpty().filter { it.isDir }
        value = if (!prefs.showFolderCounts || folders.isEmpty()) emptyMap()
        else withContext(Dispatchers.IO) { folders.associate { it.documentUri to editor.folderItemCount(root, it) } }
    }

    // Drag-to-move state. While a selection is being dragged onto a folder, [dragPos] is the finger
    // position in window coords, [folderSpots] maps each visible folder to its coordinates for
    // hit-testing, [dropTargetUri] is the folder under the finger, and [pulseUri] flashes the folder a
    // dropped move just landed in. [boxCoords] anchors the floating preview into the body's own space.
    // Coordinates, not rects: tiles move every frame of a scroll or resize, and only a drag needs bounds.
    val folderSpots = remember(root) { HashMap<String, LayoutCoordinates>() }
    val fileSpots = remember(root) { HashMap<String, LayoutCoordinates>() }
    var dragItems by remember(root) { mutableStateOf<List<BrowseEntry>>(emptyList()) }
    var dragPos by remember(root) { mutableStateOf<Offset?>(null) }
    var dropTargetUri by remember(root) { mutableStateOf<String?>(null) }
    var pulseUri by remember(root) { mutableStateOf<String?>(null) }
    var boxCoords by remember(root) { mutableStateOf<LayoutCoordinates?>(null) }
    var dragCardSize by remember(root) { mutableStateOf<IntSize?>(null) }
    val gridState = rememberLazyGridState()
    val galleryState = rememberLazyGridState()
    val listState = rememberLazyListState()
    val timelineState = rememberLazyListState()
    val scrollNow = rememberUpdatedState<ScrollableState>(
        when (layout) { ExplorerLayout.LIST -> listState; ExplorerLayout.GALLERY -> galleryState; ExplorerLayout.TIMELINE -> timelineState; else -> gridState },
    )
    fun toggleSelect(e: BrowseEntry) {
        val i = selection.indexOfFirst { it.documentUri == e.documentUri }
        if (i >= 0) selection.removeAt(i) else selection.add(e)
    }
    // The folder under the finger, ignoring any folder that's itself part of the dragged selection.
    fun updateDropTarget(pos: Offset) {
        dropTargetUri = folderSpots.entries
            .firstOrNull { (uri, c) -> c.isAttached && c.boundsInWindow().contains(pos) && dragItems.none { it.documentUri == uri } }?.key
    }
    // While dragging a selection near the top/bottom edge of the body, keep it scrolling so a folder
    // that's currently off-screen can still be reached, the same way the toolbar drag does.
    val autoScrollBand = with(density) { 72.dp.toPx() }
    val headerBand = with(density) { EXPLORER_HEADER.toPx() }
    LaunchedEffect(dragPos != null) {
        while (dragPos != null) {
            val pos = dragPos
            val bc = boxCoords
            if (pos != null && bc != null) {
                val b = bc.boundsInWindow()
                val top = b.top + headerBand // the files run up under the header, so its bottom is their top edge
                val delta = when {
                    pos.y < top + autoScrollBand -> -((top + autoScrollBand - pos.y) / autoScrollBand).coerceIn(0f, 1f) * autoScrollBand
                    pos.y > b.bottom - autoScrollBand -> ((pos.y - (b.bottom - autoScrollBand)) / autoScrollBand).coerceIn(0f, 1f) * autoScrollBand
                    else -> 0f
                }
                if (delta != 0f) {
                    scrollNow.value.scrollBy(delta)
                    updateDropTarget(pos)
                }
            }
            delay(16L)
        }
    }

    val callsNow = rememberUpdatedState(calls)
    val prefsNow = rememberUpdatedState(prefs)
    val rootName by produceState(editor.cachedRootName(root), root) { value = withContext(Dispatchers.IO) { editor.browseRootName(root) } }
    fun openChain(folderUri: String) {
        scope.launch {
            val chain = withContext(Dispatchers.IO) { editor.folderChain(root, folderUri) }
            if (chain == null) opError = context.getString(R.string.err_open_folder) else {
                stack.clear()
                stack.addAll(chain)
                colorFilter = null
                showRecent = false
                query = ""
                clearUp()
            }
        }
    }
    fun openFolder(e: BrowseEntry) {
        opError = null
        // Read afresh: the tile callbacks outlive the composition this was built in.
        if (query.isNotBlank() || colorFilter != null || showRecent) openChain(e.documentUri) else {
            stack.add(editor.browseDocId(e.documentUri) to e.name)
            columnsPick = null
        }
    }
    // Into Trash with an Undo, or through the delete-for-good dialog when Trash is off or can't take an item.
    fun remove(items: List<BrowseEntry>) {
        if (items.isEmpty()) return
        if (prefsNow.value.trashDays == 0) { pendingDelete = items; return }
        selection.clear(); opError = null
        scope.launch {
            val (trashed, failed) = withContext(Dispatchers.IO) { editor.trashEntries(root, items) }
            refreshKey++
            if (trashed.isNotEmpty()) {
                val what = if (trashed.size == 1) context.getString(R.string.moved_one_to_trash, entryLabel(trashed.first().entry)) else context.resources.getQuantityString(R.plurals.moved_items_to_trash, trashed.size, trashed.size)
                editor.say(what, context.getString(R.string.undo) to { editor.undoTrash(root, trashed) })
            }
            if (failed.isNotEmpty()) {
                opError = context.resources.getQuantityString(R.plurals.err_move_items_to_trash, failed.size, failed.size)
                pendingDelete = failed
            }
        }
    }
    fun recolor(items: List<BrowseEntry>, c: Rgba?) {
        scope.launch {
            withContext(Dispatchers.IO) {
                items.groupBy { it.parentDocId }.forEach { (parent, list) -> editor.setItemColors(root, parent, list.associate { it.name to c }) }
            }
            refreshKey++
        }
    }
    val host = remember(root) {
        TileHost(
            isSelected = { e -> selection.any { it.documentUri == e.documentUri } },
            selecting = { selection.isNotEmpty() },
            isCut = { e -> clipboard?.let { c -> c.isCut && c.entries.any { it.documentUri == e.documentUri } } == true },
            isPinned = { e -> e.isDir && editor.isPinned(e.documentUri) },
            isNotePinned = { e -> !e.isDir && editor.isNotePinned(e.documentUri) },
            isDropTarget = { e -> dragPos != null && dropTargetUri == e.documentUri },
            isPulsing = { e -> pulseUri == e.documentUri },
            onPulseDone = { e -> if (pulseUri == e.documentUri) pulseUri = null },
            onClick = { e ->
                opError = null
                when {
                    selection.isNotEmpty() -> toggleSelect(e)
                    e.isDir -> openFolder(e)
                    prefsNow.value.tapPreviews -> previewing = e
                    else -> callsNow.value.openFile(e.documentUri)
                }
            },
            onLongClick = { e ->
                renaming = null; opError = null
                if (selection.none { it.documentUri == e.documentUri }) selection.add(e)
            },
            onPlaced = { e, c ->
                val spots = if (e.isDir) folderSpots else fileSpots
                if (c == null) spots.remove(e.documentUri) else spots[e.documentUri] = c
            },
            menu = EntryActions(
                rename = { renaming = it },
                copy = { clipboard = ClipItem(listOf(it), false) },
                cut = { clipboard = ClipItem(listOf(it), true) },
                moveTo = { moving = listOf(it) },
                delete = { remove(listOf(it)) },
                color = { e, c -> recolor(listOf(e), c) },
                nameColor = { namingColor = it },
                togglePin = { e -> if (editor.isPinned(e.documentUri)) editor.unpinFolder(e.documentUri) else editor.pinFolder(e.documentUri, e.name) },
                toggleNotePin = { e ->
                    scope.launch {
                        val ok = withContext(Dispatchers.IO) { editor.setNotePinned(e.documentUri, !editor.isNotePinned(e.documentUri)) }
                        if (!ok) opError = context.getString(R.string.err_pin_note)
                        refreshKey++
                    }
                },
                share = { callsNow.value.shareFile(it.documentUri) },
                saveCopy = { callsNow.value.saveCopyFile(it.documentUri) },
                exportPdf = { callsNow.value.exportFilePdf(it.documentUri) },
                convert = { e -> editor.convertDocument(e.documentUri) { refreshKey++ } },
                preview = { previewing = it },
            ),
        )
    }
    val folderNames = timeline?.folderNames
    val clock24 = android.text.format.DateFormat.is24HourFormat(context)
    // Kept while what it describes holds, so a drag (which recomposes this every frame) leaves the tiles be.
    val restLabel = stringResource(R.string.in_folder, rootName ?: stringResource(R.string.folder))
    // Files open in a tab carry a mark; tapping one goes back to its tab.
    val openKeys = remember(editor.tabs.strip.order, editor.tabs.homeEpoch) { editor.tabs.openKeys() }
    val body = remember(view, folderRow, groups, metas, counts, now, clock24, prefs, host, showRecent, recentByUri, folderNames, layout, words, pinned, restLabel, shelves, rootDocId, openKeys) { ExplorerBody(
        editor = editor,
        openKeys = openKeys,
        view = view,
        folders = folderRow,
        groups = groups,
        // Home's shelves, when they're up, take the pinned notes in among their own.
        pinned = if (shelves) emptyList() else pinned,
        restLabel = restLabel,
        pinnedWhere = { e -> e.parentDocId.takeIf { it != rootDocId }?.removePrefix("$rootDocId/")?.replace("/", " / ") },
        metas = metas,
        counts = counts,
        now = now,
        clock24 = clock24,
        dateStyle = prefs.dateStyle,
        showExtensions = prefs.showExtensions,
        deleteLabel = if (prefs.trashDays == 0) context.getString(R.string.delete) else context.getString(R.string.move_to_trash),
        host = host,
        words = words,
        whereOf = when {
            showRecent -> ({ e -> recentByUri[e.documentUri]?.where })
            layout == ExplorerLayout.TIMELINE && folderNames != null -> ({ e -> folderNames[e.parentDocId] })
            else -> null
        },
        metaOverride = if (showRecent) ({ e -> recentByUri[e.documentUri]?.let { openedLabel(words, it.opened, now) } }) else null,
    ) }
    val pathText = (listOf(rootName ?: stringResource(R.string.folder)) + stack.map { it.second }).joinToString(" / ")
    // The Timeline opens on the month of the newest note, until a month is picked.
    val newestMonth = remember(arranged, view.timelineByCreated) {
        arranged.orEmpty().maxOfOrNull { view.timelineTime(it) }?.takeIf { it > 0 }
            ?.let { YearMonth.from(java.time.Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault())) } ?: YearMonth.now()
    }
    val shownMonth = timelineMonth ?: newestMonth
    fun previewActions(e: BrowseEntry) = PreviewActions(
        open = { previewing = null; calls.openFile(e.documentUri) },
        openBeside = calls.openBeside(e.documentUri)?.let { go -> { previewing = null; go() } },
        share = { calls.shareFile(e.documentUri) },
        exportPdf = { calls.exportFilePdf(e.documentUri) },
        color = { c -> recolor(listOf(e), c) },
    )

    fun paste(clip: ClipItem) {
        opError = null
        scope.launch {
            val allOk = withContext(Dispatchers.IO) {
                val done = if (clip.isCut) editor.moveEntriesInto(root, clip.entries, currentDocId)
                else editor.copyEntriesInto(root, clip.entries, currentDocId)
                done == clip.entries.size
            }
            refreshKey++
            if (allOk) clipboard = null else opError = context.getString(R.string.err_paste_some)
        }
    }

    // A failed operation shows in the app's snackbar, which stays in view however far the files are scrolled.
    LaunchedEffect(opError) { opError?.let { editor.say(it); opError = null } }
    val empty = when {
        colorFilter != null && colorResults == null -> EmptyState(stringResource(R.string.finding))
        colorFilter != null && colorResults!!.isEmpty() -> EmptyState(stringResource(R.string.nothing_this_colour), EmptyArt.SEARCH)
        searching && results == null -> EmptyState(stringResource(R.string.searching))
        searching && results!!.isEmpty() -> EmptyState(stringResource(R.string.no_notes_match, trimmed), EmptyArt.SEARCH)
        showRecent && recents == null -> EmptyState(stringResource(R.string.loading))
        showRecent && recents!!.isEmpty() -> EmptyState(stringResource(R.string.recent_empty), EmptyArt.RECENT)
        source == null -> EmptyState(stringResource(R.string.loading))
        layout == ExplorerLayout.COLUMNS -> null
        pinned.isNotEmpty() -> null
        source.isEmpty() -> EmptyState(
            if (layout == ExplorerLayout.TIMELINE) stringResource(R.string.nothing_here_yet) else stringResource(R.string.folder_empty),
            EmptyArt.PAGES, offersCreate = true,
        )
        arranged.isNullOrEmpty() -> EmptyState(
            when (kindFilter) {
                null -> stringResource(R.string.nothing_to_show)
                EntryKind.PDF -> stringResource(R.string.no_pdf_notes_here)
                EntryKind.FOLDER -> stringResource(R.string.kind_no_folders)
                EntryKind.NOTE -> stringResource(R.string.kind_no_notes)
                EntryKind.CANVAS -> stringResource(R.string.kind_no_canvases)
            },
            EmptyArt.SEARCH,
        )
        else -> null
    }
    // Files scroll under the header except in Columns and the empty states, which keep it over plain background.
    val liftSource = rememberUpdatedState(if ((empty == null || shelves) && layout != ExplorerLayout.COLUMNS) scrollNow.value else null)
    val headerLift = remember { Animatable(0f) }
    LaunchedEffect(headerLift) {
        snapshotFlow { liftSource.value?.canScrollBackward == true }.collectLatest { headerLift.animateTo(if (it) 1f else 0f, tween(180)) }
    }
    val liftNow: () -> Float = remember(headerLift) { { headerLift.value } }
    val floatFill = palette.surface.toComposeColor()
    val floatEdge = palette.border.toComposeColor()
    // Filtering and sorting live in the floating controls; these bodies no longer reserve a chip row.
    val chipRow: @Composable (Dp) -> Unit = { _ ->
        Spacer(Modifier.fillMaxWidth().height(0.dp))
    }

    val viewNow = rememberUpdatedState(view)
    val pinchable = layout == ExplorerLayout.GRID || layout == ExplorerLayout.GALLERY || layout == ExplorerLayout.TIMELINE
    val filesNow = rememberUpdatedState(arranged.orEmpty())
    val pinnedNow = rememberUpdatedState(pinned)
    Box(Modifier.fillMaxSize()) {
        Box(
            // The keyboard slides over the files; ending the body at its edge lets the last ones scroll clear of it.
            Modifier.fillMaxSize().imePadding()
                .onPlaced { boxCoords = it }
                // Pinching the tiles steps their size, a step each time the fingers spread or close far enough.
                .then(if (!pinchable) Modifier else Modifier.pointerInput(layout) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        var zoom = 1f
                        do {
                            val e = awaitPointerEvent(PointerEventPass.Initial)
                            if (e.changes.count { it.pressed } >= 2) {
                                zoom *= e.calculateZoom()
                                e.changes.forEach { if (it.positionChanged()) it.consume() }
                                val step = when { zoom > 1.3f -> 1; zoom < 0.77f -> -1; else -> 0 }
                                if (step != 0) {
                                    val v = viewNow.value
                                    val size = TileSize.entries[(v.tileSize.ordinal + step).coerceIn(0, TileSize.entries.lastIndex)]
                                    if (size != v.tileSize) setViewNow.value(v.copy(tileSize = size))
                                    zoom = 1f
                                }
                            }
                        } while (e.changes.any { it.pressed })
                    }
                })
                // Drag-to-move lives on the container (not the tiles) so the gesture keeps running while
                // the body auto-scrolls and the picked-up tile scrolls out of view. We can't reuse the
                // tiles' clickable for the long-press because a child consuming it (consumeUntilUp) would
                // starve this ancestor, so this is a hand-rolled long-press that hit-tests the file tiles
                // and consumes in the Initial pass (ahead of the tiles) to claim the gesture cleanly.
                .pointerInput(root) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        // Long-press gate: only a held, near-stationary single finger qualifies. A quick
                        // lift (tap), an early move (scroll) or a second finger (pinch) returns from the
                        // timeout normally so the body keeps those; holding past it throws, which is the signal.
                        val longPress = try {
                            withTimeout(viewConfiguration.longPressTimeoutMillis) {
                                while (true) {
                                    val e = awaitPointerEvent()
                                    val c = e.changes.firstOrNull { it.id == down.id }
                                    if (c == null || !c.pressed || c.isConsumed) return@withTimeout false
                                    if (e.changes.any { it.id != down.id && it.pressed }) return@withTimeout false
                                    if ((c.position - down.position).getDistance() > viewConfiguration.touchSlop) return@withTimeout false
                                }
                                @Suppress("UNREACHABLE_CODE") false
                            }
                        } catch (_: PointerEventTimeoutCancellationException) {
                            true
                        }
                        if (!longPress) return@awaitEachGesture
                        // Long-press fired. Find the file tile under the finger; ignore folders/empty.
                        val winDown = boxCoords?.localToWindow(down.position) ?: return@awaitEachGesture
                        val hitUri = fileSpots.entries.firstOrNull { it.value.isAttached && it.value.boundsInWindow().contains(winDown) }?.key
                        if (hitUri == null) return@awaitEachGesture
                        if (selection.none { it.documentUri == hitUri }) {
                            // First long-press selects. Consume to the up (Initial pass, ahead of the
                            // tile) so its click can't toggle the selection straight back off.
                            val hit = filesNow.value.firstOrNull { it.documentUri == hitUri } ?: pinnedNow.value.firstOrNull { it.documentUri == hitUri }
                            (hit ?: timeline?.files?.firstOrNull { it.documentUri == hitUri })?.let {
                                renaming = null; opError = null; selection.add(it)
                            }
                            do {
                                val e = awaitPointerEvent(PointerEventPass.Initial)
                                e.changes.forEach { it.consume() }
                            } while (e.changes.any { it.id == down.id && it.pressed })
                            return@awaitEachGesture
                        }
                        // Second long-press on a selected tile: pick the whole selection up and drag it.
                        // Dragging moves files only; if any folder is selected, claim the gesture but don't drag.
                        if (selection.any { it.isDir }) {
                            do {
                                val e = awaitPointerEvent(PointerEventPass.Initial)
                                e.changes.forEach { it.consume() }
                            } while (e.changes.any { it.id == down.id && it.pressed })
                            return@awaitEachGesture
                        }
                        val rect = fileSpots[hitUri]?.takeIf { it.isAttached }?.boundsInWindow()
                        dragItems = selection.toList()
                        dragCardSize = rect?.let { IntSize(it.width.roundToInt(), it.height.roundToInt()) }
                        var pos = winDown
                        dragPos = pos
                        updateDropTarget(pos)
                        while (true) {
                            val e = awaitPointerEvent(PointerEventPass.Initial)
                            val c = e.changes.firstOrNull { it.id == down.id } ?: break
                            // Read the delta before consuming: positionChange() reports zero once consumed.
                            val delta = c.positionChange()
                            c.consume()
                            if (!c.pressed) break
                            pos += delta
                            dragPos = pos
                            updateDropTarget(pos)
                        }
                        // Drop: move the carried notes into the highlighted folder, then pulse it.
                        val target = dropTargetUri
                        val items = dragItems
                        dragPos = null; dropTargetUri = null; dragItems = emptyList()
                        if (target != null) {
                            val targetDocId = editor.browseDocId(target)
                            pulseUri = target; opError = null
                            scope.launch {
                                val ok = withContext(Dispatchers.IO) {
                                    val carried = items.filter { it.documentUri != target }
                                    editor.moveEntriesInto(root, carried, targetDocId) == carried.size
                                }
                                selection.clear(); refreshKey++
                                if (!ok) opError = context.getString(R.string.err_move_some)
                            }
                        }
                    }
                }
                .then(
                    // In select mode, tapping empty space (not a tile) clears the selection.
                    if (selection.isNotEmpty()) Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { selection.clear() } else Modifier,
                ),
        ) {
            val shelfBlock: (@Composable () -> Unit)? = if (!shelves) null else ({
                HomeShelves(
                    body, recents.orEmpty(), pinned, layout == ExplorerLayout.GALLERY || (layout == ExplorerLayout.GRID && view.thumb == ThumbShape.PAGE),
                    editor.sidebarPins, rootName ?: stringResource(R.string.folder),
                    counts = countsLabel(words, arranged.orEmpty().count { it.isDir }, arranged.orEmpty().count { !it.isDir }),
                    onSeeAll = { showRecent = true; selection.clear() },
                    onOpenRecent = { host.onClick(it) },
                    onOpenPin = { openChain(it.uri) },
                )
            })
            val gridTop: (LazyGridScope.() -> Unit)? = shelfBlock?.let { c -> { item(key = "shelves", span = { GridItemSpan(maxLineSpan) }, contentType = "shelves") { c() } } }
            when {
                empty != null && !shelves -> Column(Modifier.fillMaxSize()) {
                    Spacer(Modifier.height(EXPLORER_HEADER))
                    chipRow(48.dp)
                    EmptyPane(empty.text, empty.art, if (!empty.offersCreate) null else { {
                        PrimaryButton(XnotesIcons.edit, stringResource(R.string.new_note_menu)) { onCreateMode(CreateMode.FILE) }
                        PrimaryButton(XnotesIcons.canvas, stringResource(R.string.new_canvas_menu)) { onCreateMode(CreateMode.CANVAS) }
                        PrimaryButton(XnotesIcons.importDoc, stringResource(R.string.import_pdf), onClick = calls.importPdf)
                    } })
                }
                layout == ExplorerLayout.GRID -> GridBody(body, gridState, gridColumns(mainContentWidthDp, view.tileSize), chipRow, gridTop, Modifier.fillMaxSize())
                layout == ExplorerLayout.GALLERY -> GalleryBody(body, galleryState, galleryColumns(availableContentWidth, view.tileSize), chipRow, gridTop, Modifier.fillMaxSize())
                layout == ExplorerLayout.LIST -> BoxWithConstraints(Modifier.fillMaxSize()) {
                    ListBody(
                        body, listState, wide = maxWidth >= 720.dp,
                        onSort = if (showRecent) null else ({ k -> setView(if (view.sortKey == k) view.copy(descending = !view.descending) else view.copy(sortKey = k, descending = k != ExplorerSortKey.NAME)) }),
                        chips = chipRow,
                        top = shelfBlock?.let { c -> { item(key = "shelves", contentType = "shelves") { c() } } }, modifier = Modifier.fillMaxSize(),
                    )
                }
                layout == ExplorerLayout.TIMELINE -> TimelineBody(body, arranged.orEmpty().filterNot { it.isDir }, shownMonth, { timelineMonth = it }, timelineState, chipRow, Modifier.fillMaxSize())
                // Each column scrolls on its own, so here the chip row stays put under the header.
                else -> Column(Modifier.fillMaxSize()) {
                    Spacer(Modifier.height(EXPLORER_HEADER))
                    chipRow(48.dp)
                    ColumnsBody(
                        body, root,
                        levels = listOf(rootDocId to (rootName ?: stringResource(R.string.folder))) + stack,
                        refreshKey = refreshKey,
                        arrange = columnsArrange,
                        picked = columnsPick,
                        onOpenFolder = { level, e ->
                            if (selection.isNotEmpty()) { toggleSelect(e); return@ColumnsBody }
                            while (stack.size > level) stack.removeAt(stack.lastIndex)
                            stack.add(editor.browseDocId(e.documentUri) to e.name)
                            columnsPick = null
                        },
                        onPickFile = { level, e ->
                            if (selection.isNotEmpty()) { toggleSelect(e); return@ColumnsBody }
                            while (stack.size > level) stack.removeAt(stack.lastIndex)
                            columnsPick = e
                        },
                        preview = { e -> FilePreview(body, e, pathText, previewActions(e), Modifier.fillMaxSize()) },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            // Floating stack of the dragged notes, the primary card centred on the finger and lifted.
            val pos = dragPos
            val bc = boxCoords
            val sz = dragCardSize
            if (pos != null && bc != null && sz != null && sz.width > 0) {
                val origin = bc.positionInWindow()
                val lift = with(density) { 24.dp.toPx() }
                val dx = pos.x - origin.x - sz.width / 2f
                val dy = pos.y - origin.y - sz.height / 2f - lift
                DragPreview(editor, dragItems, sz, Modifier.offset { IntOffset(dx.roundToInt(), dy.roundToInt()) })
            }
        }
        // The header floats over the files; navigation and view controls live in the bottom glass capsule.
        Column(Modifier.fillMaxWidth()) {
            val localDate = LocalDate.now()
            val locale = LocalConfiguration.current.locales[0]
            val monthName = remember(localDate.month, locale) {
                java.time.format.DateTimeFormatter.ofPattern("MMMM", locale).format(localDate)
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
            }
            val dateLabel = remember(localDate, locale) {
                java.time.format.DateTimeFormatter.ofPattern("d MMMM EEEE", locale).format(localDate)
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
            }
            val month = YearMonth.from(localDate)
            val monthlyNotes = entries.orEmpty().count { entry ->
                !entry.isDir && entry.created > 0 &&
                    YearMonth.from(java.time.Instant.ofEpochMilli(entry.created).atZone(ZoneId.systemDefault())) == month
            }
            val files = arranged.orEmpty().count { !it.isDir }
            val folders = arranged.orEmpty().count { it.isDir }
            val fileCount = if (layout == ExplorerLayout.TIMELINE) {
                val count = arranged.orEmpty().count {
                    !it.isDir && view.timelineTime(it) > 0 &&
                        YearMonth.from(java.time.Instant.ofEpochMilli(view.timelineTime(it)).atZone(ZoneId.systemDefault())) == shownMonth
                }
                pluralStringResource(
                    if (view.timelineByCreated) R.plurals.notes_created_in else R.plurals.notes_saved_in,
                    count, count, words.month(shownMonth.month),
                )
            } else countsLabel(words, folders, files)
            val quickEntries = remember(entries, pinned, recents) {
                val foldersFirst = entries.orEmpty().filter { it.isDir }.take(2).map { ClaudeQuickEntry(it, true) }
                val notes = (pinned + recents.orEmpty().map { it.entry })
                    .distinctBy { it.documentUri }
                    .take(5)
                    .map { ClaudeQuickEntry(it, false) }
                foldersFirst + notes
            }

            var moreOpen by remember { mutableStateOf(false) }
            Box(Modifier.fillMaxWidth().height(EXPLORER_HEADER), contentAlignment = Alignment.CenterStart) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = if (desktopMode) 14.dp else 8.dp),
                    verticalAlignment = if (desktopMode) Alignment.Top else Alignment.CenterVertically,
                ) {
                    if (desktopMode) {
                        Tooltip(stringResource(if (desktopPanelOpen) R.string.collapse_sidebar else R.string.show_sidebar)) {
                            IconButton(onClick = onToggleDesktopPanel, modifier = Modifier.padding(top = 2.dp).size(36.dp)) {
                                Icon(
                                    if (desktopPanelOpen) XnotesIcons.prev else XnotesIcons.menu,
                                    stringResource(if (desktopPanelOpen) R.string.collapse_sidebar else R.string.show_sidebar),
                                    tint = palette.textDim.toComposeColor(),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(greetingResource(currentHour)),
                            color = palette.text.toComposeColor(),
                            fontSize = if (desktopMode) 32.sp else 30.sp,
                            fontWeight = if (desktopMode) FontWeight.Normal else FontWeight.Bold,
                            fontFamily = if (desktopMode) FontFamily.Serif else FontFamily.Default,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(if (desktopMode) 0.dp else 3.dp))
                        Text(
                            stringResource(R.string.home_month_summary, monthName, monthlyNotes, dateLabel),
                            color = palette.textDim.toComposeColor(),
                            fontSize = if (desktopMode) 12.sp else 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (desktopMode) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                stringResource(R.string.claude_quick_access),
                                color = palette.textDim.toComposeColor(),
                                fontSize = 10.sp,
                                maxLines = 1,
                            )
                            Spacer(Modifier.height(3.dp))
                            ClaudeQuickAccessRow(
                                entries = quickEntries,
                                animationsEnabled = animationsEnabled,
                                onClick = { item -> if (item.folder) openFolder(item.entry) else host.onClick(item.entry) },
                            )
                        }
                    }
                    if (fileCount.isNotEmpty()) {
                        Text(fileCount, color = palette.textDim.toComposeColor(), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = if (desktopMode) 10.dp else 0.dp).widthIn(max = 112.dp))
                        Spacer(Modifier.width(4.dp))
                    }
                    Box {
                        ExplorerIcon(XnotesIcons.more, stringResource(R.string.more), palette.textDim.toComposeColor()) { moreOpen = true }
                        DropdownMenu(expanded = moreOpen, onDismissRequest = { moreOpen = false }) {
                            MenuItem(stringResource(R.string.trash), XnotesIcons.trash, onClick = { moreOpen = false; onSelectView(BackstageView.TRASH) })
                            MenuItem(stringResource(R.string.about), XnotesIcons.info, onClick = { moreOpen = false; onSelectView(BackstageView.ABOUT) })
                            MenuItem(stringResource(R.string.preferences), XnotesIcons.sliders, onClick = { moreOpen = false; onSelectView(BackstageView.PREFERENCES) })
                            MenuDivider()
                            NewItemMenuItems({ moreOpen = false }, onCreateMode, calls.importPdf)
                            MenuDivider()
                            clipboard?.let { clip ->
                                MenuItem(pluralStringResource(R.plurals.paste_items_here, clip.entries.size, clip.entries.size), XnotesIcons.paste, onClick = { moreOpen = false; paste(clip) })
                            }
                            MenuItem(stringResource(R.string.select_all), XnotesIcons.selectAll, onClick = { moreOpen = false; selection.clear(); selection.addAll(arranged.orEmpty()) })
                            MenuItem(stringResource(R.string.change_folder), XnotesIcons.folder, onClick = { moreOpen = false; calls.pickRoot() })
                            MenuItem(stringResource(R.string.forget_folder), XnotesIcons.close, onClick = { moreOpen = false; editor.clearBrowseRoot() })
                        }
                    }
                }
            }
            // While items are picked, the selection bar stays pinned where the chip row starts.
            if (selection.isNotEmpty()) Box(Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.CenterStart) {
                SelectionBar(selection.size, onClear = { selection.clear() }, onSelectAll = { selection.clear(); selection.addAll(arranged.orEmpty()) }) {
                    val files = selection.filterNot { it.isDir }
                    val fg = palette.selectionForeground.toComposeColor()
                    if (selection.size == 1) ExplorerIcon(XnotesIcons.edit, stringResource(R.string.rename), fg) { renaming = selection.first(); selection.clear() }
                    val pair = files.map { it.documentUri }.distinct().takeIf { it.size == 2 && files.size == selection.size }
                    if (pair != null) ExplorerIcon(XnotesIcons.split, stringResource(R.string.open_side_by_side), fg) { selection.clear(); calls.openSplit(pair[0], pair[1]) }
                    ExplorerIcon(XnotesIcons.moveToFolder, stringResource(R.string.move_to_folder), fg) { moving = selection.toList() }
                    ExplorerIcon(XnotesIcons.copy, stringResource(R.string.copy), fg) { clipboard = ClipItem(selection.toList(), false); selection.clear() }
                    SelectionDivider()
                    ExplorerIcon(XnotesIcons.trash, if (prefs.trashDays == 0) stringResource(R.string.delete) else stringResource(R.string.move_to_trash), fg) { remove(selection.toList()) }
                    // The rest wait in a menu, so the bar stays short enough to read at a glance.
                    var moreOpen by remember { mutableStateOf(false) }
                    var colours by remember { mutableStateOf(false) }
                    LaunchedEffect(moreOpen) { if (!moreOpen) colours = false }
                    Box {
                        ExplorerIcon(XnotesIcons.more, stringResource(R.string.more), fg) { moreOpen = true }
                        DropdownMenu(expanded = moreOpen, onDismissRequest = { moreOpen = false }) {
                            if (colours) {
                                ColorCodeMenuContent({ colours = false }) { c -> moreOpen = false; recolor(selection.toList(), c); selection.clear() }
                            } else {
                                // A lone item gets the rest of its own ⋮ here too, since the gallery, timeline and columns draw none.
                                val one = selection.singleOrNull()
                                if (one != null && !one.isDir) {
                                    MenuItem(stringResource(R.string.preview), XnotesIcons.eye, onClick = { moreOpen = false; selection.clear(); previewing = one })
                                }
                                MenuItem(stringResource(R.string.cut), XnotesIcons.cut, onClick = {
                                    moreOpen = false
                                    clipboard = ClipItem(selection.toList(), true)
                                    selection.clear()
                                })
                                MenuItem(stringResource(R.string.colour_code), XnotesIcons.palette, more = true, onClick = { colours = true })
                                if (one != null) {
                                    one.color?.let { c ->
                                        MenuItem(stringResource(R.string.name_colour_ellipsis), XnotesIcons.text, onClick = { moreOpen = false; selection.clear(); namingColor = c })
                                    }
                                    val pinLabel = if (one.isDir) {
                                        if (editor.isPinned(one.documentUri)) R.string.unpin_from_sidebar else R.string.pin_to_sidebar
                                    } else {
                                        if (editor.isNotePinned(one.documentUri)) R.string.unpin_from_top else R.string.pin_to_top
                                    }
                                    MenuItem(stringResource(pinLabel), XnotesIcons.pin, onClick = {
                                        moreOpen = false
                                        selection.clear()
                                        if (one.isDir) host.menu.togglePin(one) else host.menu.toggleNotePin(one)
                                    })
                                    if (!one.isDir) MenuDivider()
                                }
                                MenuItem(stringResource(R.string.share), XnotesIcons.share, enabled = files.size == selection.size, onClick = {
                                    moreOpen = false
                                    val uris = files.map { it.documentUri }
                                    selection.clear()
                                    if (uris.size == 1) calls.shareFile(uris[0]) else calls.shareFiles(uris)
                                })
                                if (one != null && !one.isDir) {
                                    MenuItem(stringResource(R.string.save_copy_ellipsis), XnotesIcons.save, onClick = { moreOpen = false; selection.clear(); calls.saveCopyFile(one.documentUri) })
                                    MenuItem(stringResource(R.string.export_pdf), XnotesIcons.pdfFile, onClick = { moreOpen = false; selection.clear(); calls.exportFilePdf(one.documentUri) })
                                    convertLabel(one)?.let { label ->
                                        MenuItem(stringResource(label), XnotesIcons.exportDoc, onClick = {
                                            moreOpen = false
                                            selection.clear()
                                            editor.convertDocument(one.documentUri) { refreshKey++ }
                                        })
                                    }
                                }
                                // Notes and PDFs merge: a canvas has no pages, a folder no one order.
                                val notes = selection.filter { !it.isDir && com.xnotes.core.util.DocumentKind.ofName(it.name).let { k -> k == com.xnotes.core.util.DocumentKind.NOTE || k == com.xnotes.core.util.DocumentKind.PDF } }
                                if (notes.size >= 2 && notes.size == selection.size) {
                                    MenuItem(stringResource(R.string.merge_ellipsis), XnotesIcons.layers, onClick = {
                                        moreOpen = false
                                        merging = notes.toList()
                                    })
                                }
                            }
                        }
                    }
                }
            }
        }
        if (desktopMode) {
            ClaudeWorkspaceSearch(
                modifier = Modifier.align(Alignment.BottomCenter).imePadding().widthIn(max = 680.dp),
                query = query,
                onQueryChange = { query = it },
                onCreateNote = { onCreateMode(CreateMode.FILE) },
            )
        } else {
        val barAccent = palette.accent.toComposeColor()
        val barEdge = palette.border.toComposeColor()
        val capsuleWidth = (screenWidthDp - 24).coerceAtMost(320).coerceAtLeast(240).dp
        Box(
            Modifier.align(Alignment.BottomCenter).imePadding().padding(horizontal = 12.dp, vertical = 16.dp)
                .width(capsuleWidth)
                .clip(CircleShape)
                .then(
                    if (glassAvailable) Modifier.glass(CircleShape, sheet = true)
                    else Modifier.background(palette.surface.toComposeColor(), CircleShape).border(1.dp, barEdge, CircleShape)
                )
                .padding(horizontal = 8.dp, vertical = 5.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box {
                    var foldersOpen by remember { mutableStateOf(false) }
                    ExplorerIcon(
                        XnotesIcons.folder, stringResource(R.string.folder_navigation), barAccent,
                        buttonSize = 48.dp, iconSize = 24.dp,
                    ) { foldersOpen = true }
                    DropdownMenu(expanded = foldersOpen, onDismissRequest = { foldersOpen = false }) {
                        MenuItem(stringResource(R.string.home), XnotesIcons.home, onClick = {
                            foldersOpen = false
                            stack.clear()
                            colorFilter = null
                            kindFilter = null
                            showRecent = false
                            query = ""
                            selection.clear()
                            columnsPick = null
                        })
                        if (prefs.sidebarRecent) {
                            MenuItem(stringResource(R.string.recent), XnotesIcons.clock, onClick = {
                                foldersOpen = false
                                stack.clear()
                                colorFilter = null
                                showRecent = true
                                query = ""
                                selection.clear()
                                columnsPick = null
                            })
                        }
                        val folders = entries.orEmpty().filter { it.isDir }
                        if (folders.isNotEmpty()) {
                            MenuDivider()
                            folders.forEach { entry ->
                                MenuItem(entry.name, XnotesIcons.folder, onClick = {
                                    foldersOpen = false
                                    openChain(entry.documentUri)
                                })
                            }
                        }
                    }
                }
                ExplorerSearchField(
                    query, { query = it },
                    expandedWidth = (capsuleWidth / 2 - 76.dp).coerceIn(48.dp, 320.dp),
                    lift = liftNow,
                    liquidGlass = liquidGlass,
                )
                Spacer(Modifier.weight(1f))
            if (selection.isEmpty()) {
                var layoutMenuOpen by remember { mutableStateOf(false) }
                var optionsOpen by remember { mutableStateOf(false) }
                Box {
                    ExplorerIcon(
                        XnotesIcons.layoutGrid, stringResource(R.string.view_options), barAccent,
                        buttonSize = 48.dp, iconSize = 24.dp,
                    ) { layoutMenuOpen = true }
                    DropdownMenu(expanded = layoutMenuOpen, onDismissRequest = { layoutMenuOpen = false }) {
                        layoutOptions.forEach { option ->
                            ChoiceMenuItem(option == layout, onClick = {
                                layoutMenuOpen = false
                                setView(view.copy(layout = option))
                                columnsPick = null
                            }) { fg ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(layoutIcon(option), null, tint = fg, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Text(stringResource(option.labelRes), color = fg)
                                }
                            }
                    }
                        MenuDivider()
                        MenuItem(stringResource(R.string.view_options), XnotesIcons.sliders, onClick = {
                            layoutMenuOpen = false
                            optionsOpen = true
                        })
                    }
                    if (optionsOpen) {
                        ViewOptionsMenu(
                            view = view.copy(layout = layout),
                            layouts = layoutOptions,
                            everyFolder = !prefs.perFolderViews,
                            onChange = { v ->
                                setView(if (v.layout == layout) v.copy(layout = view.layout) else v)
                                if (v.layout != layout) columnsPick = null
                            },
                            onReset = { editor.setView(folderKey, null) },
                            onEveryFolder = { every -> editor.applyHomePreferences(editor.preferences.copy(perFolderViews = !every)) },
                            onDismiss = { optionsOpen = false },
                        )
                    }
                }

                var filterMenuOpen by remember { mutableStateOf(false) }
                var sortMenuOpen by remember { mutableStateOf(false) }
                var groupMenuOpen by remember { mutableStateOf(false) }
                var kindMenuOpen by remember { mutableStateOf(false) }
                val dismissFilterMenus = {
                    filterMenuOpen = false
                    sortMenuOpen = false
                    groupMenuOpen = false
                    kindMenuOpen = false
                }
                Box {
                    ExplorerIcon(
                        XnotesIcons.filter, stringResource(R.string.filter_sort), barAccent,
                        buttonSize = 48.dp, iconSize = 24.dp,
                    ) { filterMenuOpen = true }
                    DropdownMenu(expanded = filterMenuOpen, onDismissRequest = { dismissFilterMenus() }) {
                        MenuItem(stringResource(R.string.sort_by), XnotesIcons.sort, more = true, onClick = {
                            filterMenuOpen = false
                            sortMenuOpen = true
                        })
                        if (layout != ExplorerLayout.TIMELINE && layout != ExplorerLayout.COLUMNS) {
                            MenuItem(stringResource(R.string.opt_group_by), XnotesIcons.layers, more = true, onClick = {
                                filterMenuOpen = false
                                groupMenuOpen = true
                            })
                        }
                        MenuItem(stringResource(R.string.filter_type), XnotesIcons.filter, more = true, onClick = {
                            filterMenuOpen = false
                            kindMenuOpen = true
                        })
                        if (layout == ExplorerLayout.TIMELINE) {
                            MenuDivider()
                            ChoiceMenuItem(includeSubfolders, onClick = { includeSubfolders = !includeSubfolders }) { fg ->
                                Text(stringResource(R.string.include_subfolders), color = fg)
                            }
                        }
                        }
                    DropdownMenu(expanded = sortMenuOpen, onDismissRequest = { dismissFilterMenus() }) {
                        if (layout == ExplorerLayout.TIMELINE) {
                            listOf(true to R.string.sort_created, false to R.string.sort_modified).forEach { (created, label) ->
                                ChoiceMenuItem(created == view.timelineByCreated, onClick = {
                                    dismissFilterMenus()
                                    setView(view.copy(timelineByCreated = created))
                                }) { fg -> Text(stringResource(label), color = fg) }
                            }
                        } else {
                            ExplorerSortKey.entries.forEach { key ->
                                SortOption(sortLabel(key), key, view.sortKey, view.descending) { selected, descending ->
                                    dismissFilterMenus()
                                    setView(view.copy(sortKey = selected, descending = descending))
                                }
                            }
                        }
                    }
                    DropdownMenu(expanded = groupMenuOpen, onDismissRequest = { dismissFilterMenus() }) {
                        GroupBy.entries.forEach { group ->
                            ChoiceMenuItem(group == view.groupBy, onClick = {
                                dismissFilterMenus()
                                setView(view.copy(groupBy = group))
                            }) { fg -> Text(stringResource(group.labelRes), color = fg) }
                        }
                    }
                    DropdownMenu(expanded = kindMenuOpen, onDismissRequest = { dismissFilterMenus() }) {
                        (listOf<EntryKind?>(null) + listOf(EntryKind.NOTE, EntryKind.PDF, EntryKind.CANVAS)).forEach { option ->
                            ChoiceMenuItem(option == kindFilter, onClick = {
                                dismissFilterMenus()
                                kindFilter = option
                            }) { fg -> Text(option?.let { words.kinds(it) } ?: stringResource(R.string.all_kinds), color = fg) }
                        }
                    }
                }
            }
        }
        CreateButton(
            exporting = selection.isNotEmpty(),
            onCreateMode = onCreateMode,
            onImportPdf = calls.importPdf,
            onExport = {
                val picked = selection.toList()
                val name = picked.singleOrNull()?.takeIf { it.isDir }?.name ?: stack.lastOrNull()?.second ?: rootName ?: context.getString(R.string.folder)
                calls.exportPdfs(picked, name) { selection.clear() }
            },
            modifier = Modifier.align(Alignment.Center),
        )
        }
        }
        // Registered after the floating search field, so Back clears the picks before closing search.
        if (selection.isNotEmpty()) BackHandler { selection.clear() }
    }

    // A multi-file pick gets no name prompt: it imports straight into the folder on screen, one file
    // at a time, taking each note's name from its source. This runs here because the explorer is
    // where the target folder is known. Cancelling keeps whatever already landed.
    val pendingImports = editor.pendingImports
    if (pendingImports.isNotEmpty() && !editor.importing) {
        // Asked once for all of them: each stays a PDF, or each becomes a note.
        fun land(asPdf: Boolean) {
            scope.launch {
                val n = editor.commitImportsAsync(root, currentDocId, asPdf)
                refreshKey++
                if (n > 0) editor.message = context.resources.getQuantityString(R.plurals.imported_pdfs, n, n)
            }
        }
        // The Preferences answer stands in for the question when one is set.
        if (prefs.importPdfAs != "ask") {
            LaunchedEffect(pendingImports) { land(asPdf = prefs.importPdfAs == "pdf") }
        } else {
            SheetDialog(
                title = pluralStringResource(R.plurals.import_pdfs_title, pendingImports.size, pendingImports.size),
                onDismiss = { editor.requestImports(emptyList()) },
                foot = {
                    DialogButtons {
                        DialogButton(stringResource(R.string.keep_as_pdf), ButtonKind.CHOICE) { land(asPdf = true) }
                        DialogButton(stringResource(R.string.make_a_note), ButtonKind.CHOICE) { land(asPdf = false) }
                    }
                    SheetButton(stringResource(R.string.cancel), Modifier.fillMaxWidth()) { editor.requestImports(emptyList()) }
                },
            )
        }
    }

    val pendingImport = editor.pendingImport
    // Clear any stale error when a fresh name dialog opens for a new operation.
    LaunchedEffect(createMode, pendingImport) { fieldError = null }
    // A new note gets the full-screen New note; it opens once it is made.
    if (createMode == CreateMode.FILE && pendingImport == null && !editor.importing) {
        var busy by remember { mutableStateOf(false) }
        NewNoteScreen(
            editor = editor,
            initialName = remember { nextUntitled(editor, editor.cachedChildren(root, currentDocId)) },
            error = fieldError,
            busy = busy,
            onImportTemplate = { callsNow.value.importTemplate() },
            onTemplateFromImage = { callsNow.value.templateFromImage(it) },
            onCreate = { n, setup ->
                busy = true
                scope.launch {
                    val uri = withContext(Dispatchers.IO) { editor.createNoteFile(root, currentDocId, n, setup) }
                    busy = false
                    if (uri != null) {
                        fieldError = null
                        onCreateMode(CreateMode.NONE)
                        refreshKey++
                        callsNow.value.openFile(uri)
                    } else {
                        fieldError = context.getString(R.string.err_create_note)
                    }
                }
            },
            onClose = { fieldError = null; onCreateMode(CreateMode.NONE) },
        )
    }
    // Name entry for a new canvas, new folder, or a pending PDF import. Hidden while an import is
    // actually being written, so only the "Importing…" dialog shows.
    if ((createMode == CreateMode.CANVAS || createMode == CreateMode.FOLDER || pendingImport != null) && !editor.importing) {
        val isFolder = pendingImport == null && createMode == CreateMode.FOLDER
        // A PDF coming in is asked whether it stays a PDF unless Preferences already says; text only ever becomes a note.
        val pdfIn = pendingImport != null && !pendingImport.markdown
        val keepPdf = pdfIn && prefs.importPdfAs == "pdf"
        val default = when {
            pendingImport != null -> pendingImport.defaultName // import names default to the source file
            createMode == CreateMode.FILE || createMode == CreateMode.CANVAS ->
                nextUntitled(editor, editor.cachedChildren(root, currentDocId))
            else -> "" // new folder
        }
        NameDialog(
            title = when {
                pendingImport != null -> stringResource(R.string.import_title)
                isFolder -> stringResource(R.string.new_folder)
                createMode == CreateMode.CANVAS -> stringResource(R.string.new_canvas)
                else -> stringResource(R.string.new_note)
            },
            initial = default,
            confirmLabel = when {
                pendingImport == null -> stringResource(R.string.create)
                pendingImport.markdown -> stringResource(R.string.save)
                keepPdf -> stringResource(R.string.keep_as_pdf)
                else -> stringResource(R.string.make_a_note)
            },
            secondLabel = if (pdfIn && prefs.importPdfAs == "ask") stringResource(R.string.keep_as_pdf) else null,
            onSecond = { n ->
                scope.launch {
                    val uri = editor.commitImportAsync(root, currentDocId, n, asPdf = true)
                    when {
                        uri != null -> refreshKey++
                        editor.pendingImport != null -> fieldError = context.getString(
                            if (editor.lastImportError == PdfOpenError.PASSWORD) R.string.err_pdf_password else R.string.err_save_that_note,
                        )
                    }
                }
            },
            placeholder = if (isFolder) stringResource(R.string.folder_name) else null,
            allowEmpty = !isFolder, // a folder needs a name; a blank note name becomes "untitled_N"
            error = fieldError,
            onConfirm = { n ->
                when {
                    pendingImport != null -> scope.launch {
                        // Land the import in the current folder; it opens only when the user taps it.
                        // commitImportAsync drives the "Importing…" dialog and runs the copy off-thread.
                        val uri = editor.commitImportAsync(root, currentDocId, n, asPdf = keepPdf)
                        when {
                            uri != null -> refreshKey++
                            editor.pendingImport != null -> fieldError = context.getString( // genuine failure; keep the prompt
                                if (editor.lastImportError == PdfOpenError.PASSWORD) R.string.err_pdf_password else R.string.err_save_that_note,
                            )
                            // else: cancelled — the prompt already dismissed (pendingImport cleared)
                        }
                    }
                    isFolder -> scope.launch {
                        val ok = withContext(Dispatchers.IO) { editor.createFolder(root, currentDocId, n) }
                        if (ok) { onCreateMode(CreateMode.NONE); refreshKey++ } else fieldError = context.getString(R.string.err_create_folder)
                    }
                    createMode == CreateMode.CANVAS -> scope.launch {
                        val uri = withContext(Dispatchers.IO) { editor.createBlankCanvasFile(root, currentDocId, n) }
                        if (uri != null) { onCreateMode(CreateMode.NONE); refreshKey++ } else fieldError = context.getString(R.string.err_create_canvas)
                    }
                    else -> scope.launch {
                        // Just create the note in the explorer — it opens only when the user taps it.
                        val uri = withContext(Dispatchers.IO) { editor.createBlankNoteFile(root, currentDocId, n) }
                        if (uri != null) { onCreateMode(CreateMode.NONE); refreshKey++ } else fieldError = context.getString(R.string.err_create_note)
                    }
                }
            },
            onDismiss = { fieldError = null; if (pendingImport != null) editor.cancelImport() else onCreateMode(CreateMode.NONE) },
        )
    }

    namingColor?.let { c -> ColorNameDialog(editor, c) { namingColor = null } }

    renaming?.let { entry ->
        NameDialog(
            title = if (entry.isDir) stringResource(R.string.rename_folder) else stringResource(R.string.rename_note),
            initial = entryLabel(entry),
            confirmLabel = stringResource(R.string.rename),
            allowEmpty = false,
            onConfirm = { raw ->
                val kind = DocumentKind.ofName(entry.name)
                val newName = if (entry.isDir || kind == null) raw else DocumentKind.withSuffix(DocumentKind.stripSuffix(raw), kind)
                // Renames touch the open-note binding (Compose state) so run on the main thread.
                val ok = editor.renameDocument(entry.documentUri, newName)
                renaming = null
                if (ok) {
                    // Carry the colour code to the new name (sidecar is keyed by name), then re-list.
                    if (entry.color != null) {
                        scope.launch {
                            withContext(Dispatchers.IO) { editor.moveItemColor(root, entry.parentDocId, entry.name, newName) }
                            refreshKey++
                        }
                    } else {
                        refreshKey++
                    }
                }
            },
            onDismiss = { renaming = null },
        )
    }

    moving?.let { items ->
        val movingFolders = remember(items) { items.filter { it.isDir }.map { editor.browseDocId(it.documentUri) } }
        FolderPickerDialog(
            editor, root, rootName ?: stringResource(R.string.folder),
            title = if (items.size == 1) stringResource(R.string.move_one_to, entryLabel(items.first())) else pluralStringResource(R.plurals.move_items_to, items.size, items.size),
            confirmLabel = stringResource(R.string.move_here),
            start = stack.toList(),
            blocked = { id -> movingFolders.any { com.xnotes.core.util.DocKeys.within(id, it) } },
            onPick = { target ->
                moving = null
                scope.launch {
                    val moved = withContext(Dispatchers.IO) { editor.moveEntriesInto(root, items, target) }
                    selection.clear(); refreshKey++
                    opError = if (moved < items.size) context.getString(R.string.err_move_some) else null
                }
            },
            onDismiss = { moving = null },
        )
    }

    previewing?.let { e -> FilePreviewDialog(body, e, pathText.takeIf { !flat }, previewActions(e)) { previewing = null } }

    pendingDelete?.let { targets ->
        SheetDialog(
            title = stringResource(R.string.delete_confirm_title),
            onDismiss = { pendingDelete = null },
            text = if (targets.size == 1) stringResource(R.string.delete_one_confirm, entryLabel(targets.first()))
            else pluralStringResource(R.plurals.delete_items_confirm, targets.size, targets.size),
            foot = {
                ConfirmButtons(stringResource(R.string.delete), { pendingDelete = null }, ButtonKind.DESTROY) {
                    val items = targets.toList()
                    pendingDelete = null; selection.clear(); opError = null
                    scope.launch {
                        val allOk = withContext(Dispatchers.IO) {
                            var ok = true
                            items.forEach { e ->
                                if (editor.deleteDocument(e.documentUri)) {
                                    // Drop its colour entry from the parent sidecar (a deleted folder's
                                    // own sidecar goes with it).
                                    if (e.color != null) editor.setItemColor(root, e.parentDocId, e.name, null)
                                } else {
                                    ok = false
                                }
                            }
                            ok
                        }
                        refreshKey++
                        if (!allOk) opError = context.getString(R.string.err_delete_some)
                    }
                }
            },
        )
    }
}

/** Height of the search pill (also its rounded-end radius via CircleShape), and the idle icon's width. */
private val SEARCH_HEIGHT = 48.dp

/**
 * The explorer's recursive name filter. Idle it's a bare magnifier like the header's other icons; tapped,
 * it eases out into a rounded pill of [expandedWidth] holding the field and stops (no overshoot). Tapping
 * outside drops focus, which clears the query and lets it ease back. A trailing ✕ does the same by hand,
 * and so does Back once the keyboard is down; the keyboard's Search key only hides the keyboard.
 */
@Composable
internal fun ExplorerSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    expandedWidth: Dp,
    lift: () -> Float = { 0f },
    liquidGlass: Boolean = false,
) {
    val palette = LocalPalette.current
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    // `active` bootstraps the field into composition on tap so its FocusRequester can grab focus;
    // `focused` is the real focus state. Either keeps the pill expanded.
    var active by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    val expanded = active || focused
    // 0 is the bare icon, 1 the open pill; eased so it decelerates into place with no rebound.
    val open by animateFloatAsState(
        if (expanded) 1f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "searchOpen",
    )
    val surface = palette.surface.toComposeColor()
    val border = palette.border.toComposeColor()
    LaunchedEffect(active) { if (active) runCatching { focus.requestFocus() } }
    // Back exits the search
    BackHandler(enabled = expanded) { focusManager.clearFocus() }
    Row(
        Modifier
            .width(lerp(SEARCH_HEIGHT, expandedWidth, open))
            .height(SEARCH_HEIGHT)
            // The pill's backing shows once it opens, or while files scroll under it; the shadow only for the latter.
            .then(if (liquidGlass) Modifier else Modifier.floatingBacking({ maxOf(open, lift()) }, CircleShape, surface, border, shadow = lift))
            .clip(CircleShape)
            .clickable(enabled = !expanded, role = Role.Button) { active = true }
            .padding(horizontal = lerp(12.dp, 14.dp, open)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            XnotesIcons.search, stringResource(R.string.search_notes),
            tint = if (liquidGlass) palette.accent.toComposeColor() else lerp(palette.text.toComposeColor(), palette.textDim.toComposeColor(), open),
            modifier = Modifier.size(lerp(24.dp, 22.dp, open)),
        )
        if (expanded) {
            Spacer(Modifier.width(8.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(color = palette.text.toComposeColor(), fontSize = 14.sp),
                cursorBrush = SolidColor(palette.accent.toComposeColor()),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
                modifier = Modifier.weight(1f)
                    .focusRequester(focus)
                    .onFocusChanged {
                        if (it.isFocused) {
                            focused = true
                            active = false // bootstrap done; `focused` holds it open now
                        } else {
                            if (focused) onQueryChange("") // a real blur (tap outside) ends the search
                            focused = false
                        }
                    },
            )
            if (query.isNotEmpty()) {
                Icon(
                    XnotesIcons.close, stringResource(R.string.clear_search),
                    tint = palette.textDim.toComposeColor(),
                    modifier = Modifier.size(16.dp).clip(CircleShape)
                        .clickable { onQueryChange(""); focusManager.clearFocus() },
                )
            }
        }
    }
}

@Composable
internal fun Crumb(text: String, current: Boolean, onClick: () -> Unit) {
    val palette = LocalPalette.current
    Text(
        text,
        color = (if (current) palette.text else palette.textDim).toComposeColor(),
        fontSize = 14.sp,
        maxLines = 1,
        modifier = Modifier.clip(MaterialTheme.shapes.extraSmall).clickable(onClick = onClick).padding(horizontal = 2.dp, vertical = 2.dp),
    )
}


private fun entryLabel(entry: BrowseEntry): String =
    if (entry.isDir) entry.name else com.xnotes.core.util.DocumentKind.stripSuffix(entry.name)

/** A file's last-edited date for the line beneath its tile (relative, e.g. "2 days ago"). */
private fun entryDate(entry: BrowseEntry): String =
    if (entry.modified > 0)
        android.text.format.DateUtils.getRelativeTimeSpanString(
            entry.modified, System.currentTimeMillis(), android.text.format.DateUtils.DAY_IN_MILLIS,
        ).toString()
    else ""

/** A colour-coded outline, deepened in the light theme like the accent (dark/oled keep it as stored). */
private fun codeOutline(c: Rgba, isDark: Boolean): Rgba = if (isDark) c else ColorMath.darkenForLight(c)

/** The per-entry overflow menu. Files get the extra Share/Save-a-copy/Export block (pass [onShare]); folders don't. */
@Composable
internal fun EntryMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onRename: (() -> Unit)?,
    onCopy: (() -> Unit)?,
    onCut: (() -> Unit)?,
    onDelete: (() -> Unit)?,
    onShare: (() -> Unit)? = null,
    onSaveCopy: (() -> Unit)? = null,
    onExportPdf: (() -> Unit)? = null,
    convertLabel: Int? = null,
    onConvert: (() -> Unit)? = null,
    onColor: ((Rgba?) -> Unit)? = null,
    pinned: Boolean = false,
    onTogglePin: (() -> Unit)? = null,
    notePinned: Boolean = false,
    onToggleNotePin: (() -> Unit)? = null,
    onNameColor: (() -> Unit)? = null,
    onMoveTo: (() -> Unit)? = null,
    onPreview: (() -> Unit)? = null,
    deleteLabel: String = stringResource(R.string.delete),
) {
    val palette = LocalPalette.current
    // "Colour code" swaps the menu's contents for the swatch picker until a colour (or None) is chosen;
    // closing the menu resets it so it always reopens on the main list.
    var showColors by remember { mutableStateOf(false) }
    LaunchedEffect(expanded) { if (!expanded) showColors = false }
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        if (showColors) {
            ColorCodeMenuContent({ showColors = false }) { c -> onDismiss(); onColor?.invoke(c) }
        } else {
            if (onPreview != null) MenuItem(stringResource(R.string.preview), XnotesIcons.eye, onClick = { onDismiss(); onPreview() })
            MenuItem(stringResource(R.string.rename), XnotesIcons.edit, onClick = { onDismiss(); onRename?.invoke() })
            if (onMoveTo != null) MenuItem(stringResource(R.string.move_to_folder_ellipsis), XnotesIcons.moveToFolder, onClick = { onDismiss(); onMoveTo() })
            MenuItem(stringResource(R.string.copy), XnotesIcons.copy, onClick = { onDismiss(); onCopy?.invoke() })
            MenuItem(stringResource(R.string.cut), XnotesIcons.cut, onClick = { onDismiss(); onCut?.invoke() })
            if (onColor != null) MenuItem(stringResource(R.string.colour_code), XnotesIcons.palette, more = true, onClick = { showColors = true })
            if (onNameColor != null) MenuItem(stringResource(R.string.name_colour_ellipsis), XnotesIcons.text, onClick = { onDismiss(); onNameColor() })
            if (onTogglePin != null) {
                MenuItem(if (pinned) stringResource(R.string.unpin_from_sidebar) else stringResource(R.string.pin_to_sidebar), XnotesIcons.pin, onClick = { onDismiss(); onTogglePin() })
            }
            if (onToggleNotePin != null) {
                MenuItem(if (notePinned) stringResource(R.string.unpin_from_top) else stringResource(R.string.pin_to_top), XnotesIcons.pin, onClick = { onDismiss(); onToggleNotePin() })
            }
            MenuItem(deleteLabel, XnotesIcons.trash, danger = true, onClick = { onDismiss(); onDelete?.invoke() })
            if (onShare != null) {
                MenuDivider()
                MenuItem(stringResource(R.string.share), XnotesIcons.share, onClick = { onDismiss(); onShare() })
                MenuItem(stringResource(R.string.save_copy_ellipsis), XnotesIcons.save, onClick = { onDismiss(); onSaveCopy?.invoke() })
                MenuItem(stringResource(R.string.export_pdf), XnotesIcons.pdfFile, onClick = { onDismiss(); onExportPdf?.invoke() })
                if (convertLabel != null) MenuItem(stringResource(convertLabel), XnotesIcons.exportDoc, onClick = { onDismiss(); onConvert?.invoke() })
            }
        }
    }
}

/** Slanted parallel lines that shade a colour-coded card without hiding what's on it. */
internal fun Modifier.colorHatch(color: Color): Modifier = drawBehind {
    val step = 10.dp.toPx()
    val stroke = 1.5.dp.toPx()
    val faint = color.copy(alpha = 0.28f)
    var x = -size.height
    while (x < size.width) {
        drawLine(faint, Offset(x, size.height), Offset(x + size.height, 0f), stroke)
        x += step
    }
}

/** Step each deeper card down-and-right by this much so the stack reads as a tidy pile. */
private val DRAG_STACK_STEP = 8.dp

/**
 * A neat stack of the dragged notes drawn as full-size tile cards (same size as the grid tiles, taken
 * from the picked-up tile), trailing the finger while they're moved onto a folder.
 */
@Composable
private fun DragPreview(editor: Editor, items: List<BrowseEntry>, sizePx: IntSize, modifier: Modifier) {
    val density = LocalDensity.current
    val cardW = with(density) { sizePx.width.toDp() }
    val cardH = with(density) { sizePx.height.toDp() }
    // At most three cards; the primary note sits on top of the pile, the rest peek out behind it.
    val shown = items.take(3)
    val spread = DRAG_STACK_STEP * shown.lastIndex.coerceAtLeast(0)
    Box(modifier.size(cardW + spread, cardH + spread)) {
        for (i in shown.indices.reversed()) {
            val shift = DRAG_STACK_STEP * i
            StackedNoteCard(
                editor, shown[i],
                Modifier.offset(shift, shift).size(cardW, cardH).alpha(if (i == 0) 1f else 0.97f),
            )
        }
    }
}

/** One opaque card mirroring a file tile (thumbnail + name + date), for the dragged stack. */
@Composable
private fun StackedNoteCard(editor: Editor, entry: BrowseEntry, modifier: Modifier) {
    val palette = LocalPalette.current
    val thumb = editor.cachedNoteTile(entry.documentUri, entry.name, entry.modified)
    val shape = MaterialTheme.shapes.medium
    Column(modifier.clip(shape).background(palette.desk.toComposeColor()).border(1.dp, palette.accent.toComposeColor(), shape)) {
        Box(Modifier.fillMaxWidth().weight(1f).background(palette.paper.toComposeColor())) {
            if (thumb != null) {
                Image(thumb, null, contentScale = ContentScale.Crop, alignment = Alignment.TopCenter, modifier = Modifier.matchParentSize())
            } else {
                Icon(XnotesIcons.file, null, tint = palette.textDim.toComposeColor(), modifier = Modifier.size(32.dp).align(Alignment.Center))
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text(entryLabel(entry), color = palette.text.toComposeColor(), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val date = entryDate(entry)
            if (date.isNotEmpty()) {
                Text(date, color = palette.textDim.toComposeColor(), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

// --- shared bits ---

/**
 * A small modal that asks for a single name, used for new notes, new folders, renames, and
 * naming a pending import. Pre-fills [initial] (fully selected so typing replaces it), confirms
 * on the keyboard's Done action or hardware Enter, and dismisses on Cancel, the scrim, or Esc.
 * When [allowEmpty] is false the confirm button stays disabled until something is typed; a
 * non-null [error] shows under the field and keeps the dialog open after a failed operation.
 * A non-null [onRemove] adds a Delete button before Cancel.
 */
@Composable
private fun NameDialog(
    title: String,
    initial: String,
    confirmLabel: String,
    placeholder: String? = null,
    allowEmpty: Boolean,
    error: String? = null,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    onRemove: (() -> Unit)? = null,
    /** A second way to confirm, beside [confirmLabel], for a name that can be put to two uses. */
    secondLabel: String? = null,
    onSecond: (String) -> Unit = {},
) {
    var text by remember { mutableStateOf(TextFieldValue(initial, selection = TextRange(0, initial.length))) }
    val confirm = {
        val n = text.text.trim()
        // With two ways to confirm, the keyboard's Done picks neither: the choice is the user's to make.
        if (secondLabel == null && (allowEmpty || n.isNotEmpty())) onConfirm(n)
    }
    SheetDialog(
        title = title,
        onDismiss = onDismiss,
        foot = {
            val ready = allowEmpty || text.text.isNotBlank()
            if (secondLabel != null) {
                DialogButtons {
                    DialogButton(secondLabel, ButtonKind.CHOICE, ready) { onSecond(text.text.trim()) }
                    DialogButton(confirmLabel, ButtonKind.CHOICE, ready) { onConfirm(text.text.trim()) }
                }
                SheetButton(stringResource(R.string.cancel), Modifier.fillMaxWidth(), onClick = onDismiss)
            } else {
                DialogButtons {
                    if (onRemove != null) DialogButton(stringResource(R.string.delete), ButtonKind.DISCARD, onClick = onRemove)
                    DialogButton(stringResource(R.string.cancel), onClick = onDismiss)
                    DialogButton(confirmLabel, ButtonKind.CONFIRM, ready) { onConfirm(text.text.trim()) }
                }
            }
        },
    ) {
        DialogField(text, { text = it }, placeholder = placeholder, error = error, autoFocus = true, onDone = confirm, onEscape = onDismiss)
    }
}

private const val PRESS_FILL_MS = 120L

/** Line glyph above a label in a bordered box; fills with the selection container while pressed. Matches the About pane buttons. */
@Composable
private fun PrimaryButton(icon: ImageVector, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val palette = LocalPalette.current
    val interaction = remember { MutableInteractionSource() }
    // Keep the pressed fill visible for a minimum time so even a millisecond tap registers.
    var pressed by remember { mutableStateOf(false) }
    LaunchedEffect(interaction) {
        val scope = this
        var pressedAt = 0L
        var clearJob: Job? = null
        interaction.interactions.collect { event ->
            when (event) {
                is PressInteraction.Press -> {
                    clearJob?.cancel()
                    pressedAt = System.currentTimeMillis()
                    pressed = true
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    val remaining = PRESS_FILL_MS - (System.currentTimeMillis() - pressedAt)
                    clearJob?.cancel()
                    clearJob = scope.launch {
                        if (remaining > 0) delay(remaining)
                        pressed = false
                    }
                }
            }
        }
    }
    val accent = palette.accent.toComposeColor()
    val onAccent = palette.selectionForeground.toComposeColor()
    val shape = MaterialTheme.shapes.medium
    Column(
        modifier
            .clip(shape)
            .background(if (pressed) palette.selectionBackground.toComposeColor() else Color.Transparent)
            .border(1.dp, if (pressed) accent else palette.border.toComposeColor(), shape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, null, tint = if (pressed) onAccent else accent, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(8.dp))
        Text(
            label,
            color = if (pressed) onAccent else palette.text.toComposeColor(),
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        )
    }
}

/** What an empty explorer body says, the picture above it, and whether it offers to make something. */
private class EmptyState(val text: String, val art: EmptyArt? = null, val offersCreate: Boolean = false)

/** An empty body: a picture, what is (not) here, and ways to fill it; scrolls when the window is short. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EmptyPane(text: String, art: EmptyArt? = null, actions: (@Composable FlowRowScope.() -> Unit)? = null) {
    BoxWithConstraints(Modifier.fillMaxSize().imePadding()) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight).padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (art != null) {
                EmptyIllustration(art)
                Spacer(Modifier.height(20.dp))
            }
            Text(text, color = LocalPalette.current.textDim.toComposeColor(), fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.widthIn(max = 360.dp))
            if (actions != null) {
                Spacer(Modifier.height(20.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    content = actions,
                )
            }
        }
    }
}

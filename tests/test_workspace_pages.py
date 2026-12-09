#!/usr/bin/env python3
"""Host-only architecture policy for the workspace shell.

These are source checks, not Android behaviour: they prove the page model and the inspector
container are wired the way the design says, and that clip panels no longer route through
AlertDialog. They do not verify any device rendering or gesture.
"""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
SHELL = (ROOT / 'app/src/main/java/com/owncut/app/WorkspaceShell.kt').read_text()
ACTIVITY = (ROOT / 'app/src/main/java/com/owncut/app/MainActivity.kt').read_text()
PANELS = (ROOT / 'app/src/main/java/com/owncut/app/ProEditorPanels.kt').read_text()

# 1. Exactly five pages, in switcher order, each with its own glyph and localized label.
pages = re.findall(r'^\s{4}([A-Z]+)\("([^"]+)", R\.string\.(\w+), StudioIcon\.(\w+)\)', SHELL, re.M)
assert [p[0] for p in pages] == ['MEDIA', 'EDIT', 'COLOR', 'AUDIO', 'EXPORT'], pages
assert [p[1] for p in pages] == ['Media', 'Edit', 'Color', 'Audio', 'Export'], pages
assert [p[3] for p in pages] == ['MEDIA', 'EDIT', 'COLOR', 'AUDIO', 'EXPORT'], pages
assert all(p[2].startswith('page_') for p in pages), pages
ordered = re.search(r'val ordered: List<WorkspacePage>\s*=\s*listOf\(([^)]*)\)', SHELL.replace('\n', ' '))
assert ordered and [t.strip().split('.')[-1] for t in ordered.group(1).split(',')] == ['MEDIA', 'EDIT', 'COLOR', 'AUDIO', 'EXPORT'], ordered
print(f'five-page model in order with glyphs and page_ labels passed')

# 2. Flow and the old Deliver name are aliases, never pages.
assert re.search(r'"Flow" -> (WorkspacePage\.)?EDIT\.group', SHELL), 'Flow must map to the Edit page'
assert re.search(r'"Deliver" -> (WorkspacePage\.)?EXPORT\.group', SHELL), 'Deliver must map to Export'
assert 'WorkspacePage.TOOLS' in SHELL or 'val TOOLS = "Tools"' in SHELL
assert 'WorkspacePage.FLOW' not in ACTIVITY and '("Flow", R.string' not in SHELL
assert 'FlowStatusChip(' in SHELL and 'FlowStatusChip(this' in ACTIVITY
assert all(page[3] != 'FLOW' for page in pages), 'Flow must not occupy a tab'
print('Flow is a chrome chip and Deliver maps to Export, not a page')

# 3. The switcher lives in fixed chrome above the stage: header, tabs, then the lane container.
assert 'root.addView(header, matchWrap())' in ACTIVITY
chrome = ACTIVITY[ACTIVITY.index('        val stage = LinearLayout(this)'):ACTIVITY.index('        installShell(root, stage, compactFallback)')]
assert 'root.addView(navigation, matchWrap())' in chrome, 'tab strip must be attached after the stage is split off'
assert 'chromeRoot.addView(split, LinearLayout.LayoutParams(-1, 0, 1f))' in ACTIVITY
assert 'chromeRoot.addView(frame, LinearLayout.LayoutParams(-1, 0, 1f))' in ACTIVITY
assert 'setContentView(chromeRoot)' in ACTIVITY
print('persistent chrome order (header, tabs, stage) passed')

# 4. Page switching only changes visibility; the viewer and timeline instances are never rebuilt.
apply_body = SHELL[SHELL.index('fun apply(group: String)'):SHELL.index('    }', SHELL.index('fun apply(group: String)'))]
assert 'removeView' not in apply_body and 'addView' not in apply_body, 'page switching must not re-parent views'
assert re.search(r'view\.visibility != next\) view\.visibility = next', apply_body)
assert 'preview = AspectRatioTextureView(this)' in ACTIVITY and ACTIVITY.count('preview = AspectRatioTextureView(') == 1
assert 'timelineContainer' in ACTIVITY and re.search(r'pagePanels\.register\("(Media|Edit|Color|Audio|Export|Tools)"', ACTIVITY)
assert 'workspacePanels' not in ACTIVITY and 'workspaceTabs' not in ACTIVITY
print('registry toggles visibility only; one viewer/timeline; no loose page maps left')

# 5. Inspector has both lanes and no dialog fallback; panels reach it through PanelPresenter.
assert 'enum class Layout { BOTTOM_SHEET, RIGHT_COLUMN }' in SHELL
assert 'fun applyLayout(next: Layout)' in SHELL and 'fun columnWidth()' in SHELL
assert 'useInspectorColumn()' in ACTIVITY and 'ORIENTATION_LANDSCAPE' in ACTIVITY
assert 'interface PanelPresenter' in PANELS
assert 'activity as? PanelPresenter ?: error(' in PANELS, 'panels must require the inspector host'
assert 'AlertDialog' not in PANELS, 'editor panels must not fall back to dialogs'
assert 'override fun presentPanel(spec: PanelSpec)' in ACTIVITY and 'override fun dismissPanel()' in ACTIVITY
assert 'if (workspacePage != "Edit") showWorkspacePage("Edit")' not in ACTIVITY, 'panels must not force the Edit page'
print('inspector sheet/column lanes passed; editor panels are dialog-free')

# 6. Every tool the brief requires is offered by the inspector, including the trim family.
menu = ACTIVITY[ACTIVITY.index('    private fun showInspectorMenu()'):ACTIVITY.index('    private fun openClipPanel(')]
for tool in ['TRIM', 'SLIP', 'ROLL', 'SLIDE', 'TRANSFORM', 'SPEED', 'TRANSITION', 'AUDIO', 'TEXT', 'SUBTITLES']:
    assert f'InspectorTool.{tool}' in menu, f'{tool} missing from the inspector menu'
assert 'ProEditorPanels.showTrimPanel(' in ACTIVITY and 'fun showTrimPanel(' in PANELS
for panel in ['showSpeedPanel', 'showAudioPanel', 'showTransformPanel', 'showTextOverlayPanel',
              'showSubtitlesPanel', 'showTransitionPanel', 'showTracksPanel', 'showBeatAndSceneCutPanel']:
    assert f'fun {panel}(' in PANELS, f'{panel} disappeared'
print('inspector offers Trim/Slip/Roll/Slide/Transform/Speed/Transition/Audio/Text/Subtitles')

# 7. Trim stays non-destructive and keeps ids: only the existing native trim entry point is used.
trim = PANELS[PANELS.index('    fun showTrimPanel('):PANELS.index('    fun showSpeedPanel(')]
assert trim.count('engine.trimClip(') >= 2 and 'nativeTrimClip' not in trim
assert 'engine.deleteClip' not in trim and 'engine.splitClip' not in trim
print('trim panel uses EngineSession.trimClip only; no destructive or split calls')

# 8. Slip/roll/slide kept their engine calls and source-bound checks, just left the dialogs.
for call in ['session.slipClip(', 'session.rollBoundary(', 'session.slideClips(']:
    assert call in ACTIVITY, f'{call} must remain'
assert 'showSlipRollPanel' in ACTIVITY and 'showSlidePanel' in ACTIVITY
assert 'showSlipRollDialog' not in ACTIVITY and 'showSlideDialog' not in ACTIVITY
assert ACTIVITY.count('ProEditorPanels.showChoicePanel(') == 2
print('slip/roll/slide route through the inspector with their engine calls intact')

# 9. Open panel survives configuration change (raw page key retained for older callers/tests).
assert 'val inspectorTool: InspectorTool?,' in ACTIVITY
assert 'restoredInspectorTool = retained.inspectorTool' in ACTIVITY
assert 'workspacePage = requested' in ACTIVITY, 'showWorkspacePage must keep the raw key'
print('inspector tool and raw page key survive rotation')

print(f'workspace page/inspector architecture policy passed')

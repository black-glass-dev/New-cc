## Timeline usability follow-up (2026-11-10)

On active branch `arena/97dcdd15-new-cc`, the ruler/canvas viewport was enlarged to its
measured 178dp height and all eight Edit tools now appear in two rows rather than hiding
Tracks and Beat/Scene Cut in a horizontal scroll. Added localized accessible zoom-out/zoom-in
buttons that use the same native pinch-zoom state. `python3 tests/check_ui_resources.py`
(425 bilingual strings, theme contrast) and `make test` pass. `git diff --check` passes.
Android/Kotlin compilation and phone rendering were not run in this environment (Java is
unavailable). Follow-up added a horizontally pinned track-header column with per-track
Mute/Unmute and Lock/Unlock controls, one-tap Add Video/Audio Track actions, and a Detach
Audio action. Both secondary and pro-tool rows are wrapped so adding the action does not
hide the tail controls. Detach creates a same-source,
same-range audio clip on the first available non-overlapping audio lane, carries speed/audio
envelope settings, and mutes the original clip's embedded audio. Source-track lock is checked.
Resource checks now pass at433 bilingual strings; Android/Kotlin and device behavior are
unverified. Transform keyframes now persist in `.tlstate`, are bounded/validated on load, interpolate
scale/pan/rotation in the Media3 clip GL effect, display as diamonds on the timeline, and
can be added/updated/toggled at the playhead for the selected video clip; tapping a diamond
seeks to that exact keyframe and selects its clip. Text overlays and
subtitles now have dedicated labeled timeline lanes with duration blocks; long-press drag moves
a block and its visible right-edge handle changes the end time, committing through rich-state
undo and autosave. Transform keyframe interpolation/round-trip regression source was added to
Android instrumentation. The ungraded main TextureView now samples the same transform curve at the timeline playhead
for normal clip preview. Speed-ramp points are also stored, drawn as a curve, and sampled into
MediaPlayer playback speed; rich export now approximates active ramps with bounded constant-rate video/audio segments. The isolated graded preview remains unmodified. Added Android microphone capture into a
private AAC/M4A file; stopping records it as a synchronized audio-track clip, choosing a
non-overlapping audio lane, with runtime permission and stop-on-background behavior. These
changes are not Android compile/device verified: `./gradlew :app:compileDebugKotlin` is blocked because no Java runtime
exists in the workspace.
The C++ core now has command-history-backed Slip, adjacent Roll, and three-clip Slide
commands exposed through JNI and bounded UI choices. UI preflights source ranges using media
metadata before applying them; Roll and Slide update clips atomically in one undo entry. J/L
cut uses a detached audio source with available-source-range preflight. Live voiceover records AAC/M4A after runtime
permission and attaches it as an audio clip. A custom rotary jog dial scrubs frame position
and commits a seek on release. EQ (six parametric bands), compressor, limiter and gate settings now persist per clip and
run through the C++ timeline audio DSP from the Media3 rich-export PCM processor. UI labels
explicitly say these are export effects; normal MediaPlayer live audio is not processed by
them yet. Voiceover captures are now copied into a media/voiceovers directory beside the owning
project before the clip is registered, so the project no longer references the recorder's
temporary capture folder. This is app-private project-relative organization, not a complete
project packager or external-project portability guarantee. Speed-ramp export now expands each authored ramp into at-most-200ms constant-rate segments,
with keyframe boundaries preserved, Media3 video speed effects and Sonic audio rate processing;
segment effects retain the clip-local transform/envelope time offset. This is a piecewise-constant
approximation, not sample-exact continuous time-warp, and changing a clip's duration can affect
neighboring edit alignment. Offline reframe now samples at most 120 low-resolution frames (Android API 27+ bounded-size
retrieval), passes packed RGBA thumbnails into the NDK timeline-engine saliency + local optical-
flow tracker, smooths crop centers, persists generated transform keyframes, and stores a
project-wide target aspect ratio. Presets now include 9:16, 1:1, 4:5, 16:9, 4:3, 3:2, 2:1,
2.39:1, 5:4 and 9:21; a numeric custom-resolution dialog accepts even dimensions from
144 to 3840 per side under an 8.29MP UHD budget. Resolution settings persist in the rich
state. Rich export applies Media3 crop presentation at the selected resolution; the main viewer
uses the selected output aspect. This is a local visual-saliency/motion tracker, not a semantic
person/object detector or cloud model; Android UI/API behavior and tracking quality remain
unverified. Offline stabilization now reuses the same bounded sample pipeline and native NDK
optical-flow stabilizer, offers Smooth/Strong/Camera Lock presets, converts motion/rotation/
adaptive zoom to undoable transform keyframes, and reaches preview/rich export. This is classic
optical-flow stabilization, not AI subject-aware stabilization; Android/device quality remains
unverified. Multicam, compound/adjustment clips and a true dual timeline remain incomplete. Android compile/device/export tests were not
run here; no parity claim.

Latest UI follow-up: primary Edit actions are now a fixed two-row grid instead of a sideways
scroll, the timeline height was reduced to give the viewer more space, and Jog Dial is one tap
from transport. Instrumentation source asserts the grid and one-tap jog affordance. `make test`
passes; Python policy suite passes 30/30; timeline-engine Phase3 passes 5/5; UI resource/theme
checks pass at490 strings; `git diff --check` passes. Android build/device tests remain unrun
because Java is unavailable; no phone-acceptance claim.

## Original decoder / experimental graded-export APK PUBLISHED

[Download latest candidate](https://github.com/black-glass-dev/New-cc/releases/download/fresh-install-42780814613/owncut-fresh-install-debug.apk).
Source14ee1d26242804cfbedf121262de07ce39368943; Android42780814613 and Portable42780814481
PASS. Assembly, lint, device-test source compilation and APK alignment passed. GitHub release
API reports8,127,803bytes, SHA256
`dabe1f02874674f01c0bc0eea3c150c7b414e8f7bd6b352c18adca0bea18d74f`.
No independent local APK rehash claimed. Native6, actual pure Kotlin (10000-epoch held-buffer
lease/EOS plus API26..40 route tests), Python27 and348 bilingual/3themes/17labels PASS.
Instrumentation/emulator/phone drain/GPU/output-parity tests NOT executed.

ADRs0040/0041: original synchronous public-API surface decoder preserves raw crop/color for
the held buffer; native guards remain. API29+ active-grade shipping failure Details offers
separate experimental action/confirmation. Export uses saved grades,720p H.264/AAC SDR,
no encoder quality fallback/ungraded substitute. Gap consent, cancellation, container/duration
validation and Gallery cleanup remain; those checks are not pixel/parity proof. Shipping
graded-export acceptance remains pending. No4K/10bit claim. Back up before required uninstall;
temporary debug signer, no stable update continuity. Full roadmap NOT complete;25%/75%.

## Buffer-associated live-preview APK PUBLISHED (2026-11-03)

[Download latest preview APK](https://github.com/islamyousuf032-glitch/New-cc/releases/download/fresh-install-41651466328/owncut-fresh-install-debug.apk).
Source182bbc1db57438148ca197969b11b7b02458328b; Android41651466328 and Portable41651466348
PASS. Assembly, lint, instrumentation-source compilation, APK alignment and publication
passed. Device/emulator/instrumentation execution/install-over NOT run. GitHub release
API:8,108,483bytes, SHA256
`9704f8bb6ed3a80cf0d197d62ec5fe956e2571ec32031d3651cc6c0af90ce562`;
no independent local APK rehash claimed.

ADR0037 binds immutable decoded metadata to Media3's buffer-associated format event rather
than polling newer asynchronous codec state. Native checks still run before every frame;
invalid/missing/change/malformed and closed states stay terminal. Details now identifies
version/code/revision (`182bbc1db574`), geometry-sequence-v2 and SDK, with explicit bilingual
Copy report. Crop/HDR/export safeguards retained. Local Make6, actual pinned Kotlin/JNI
including100-frame sequence, clear/change/malformed/close tests,27 Python policies and
344 bilingual/3themes/17labels PASS. User screenshot still shows REFERENCE ONLY and provided
exception lacks prior-stage diagnostics: installed build identity and phone failure cause
remain unconfirmed. No phone live playback/grading/10bit/output parity claimed. Fresh temp
signer: back up before required uninstall; update continuity not guaranteed.25%/75%.

## Crop-aware preview APK PUBLISHED (2026-11-03)

[Download geometry-fix APK](https://github.com/islamyousuf032-glitch/New-cc/releases/download/fresh-install-41650076264/owncut-fresh-install-debug.apk).
Source `ecc40b49fe501fd88e759065cee16f606ea85a75`; Android41650076264 and
Portable41650076270 PASS. Android assembly, lint, instrumentation-source compilation,
APK alignment and publication passed; instrumentation/emulator/install-over NOT run.
GitHub release API reports8,108,011bytes, SHA256
`a59058222d55a902238ec60ca74dcbd742777ab3228e27fc19d22e5517c4575f`;
no independent local APK rehash claimed. Local Make6, strict JNI build, real pinned
Kotlin/JVM/JNI including terminal changed/malformed HEVC-crop cases, geometry ASan+UBSan,
27 Python policies and343 bilingual/3themes/17labels checks PASS.

ADR0036 corrects a confirmed adapter omission: explicit inclusive source/decoder crop
normalization in C++ before strict pre-rotation visible-size admission. Detailed errors
identify stage, codec, expected visible dimensions and raw crop/stride/slice/color/SAR.
No guessed padding, rotation swap, resizing or HDR/export guard bypass. The2880x2176
padded fixture is synthetic, NOT measured phone output. User's actual original-file
cause, inline/experimental first frame/Play, grading and10-bit output remain phone-unverified.
Earlier edaabbc APK failed on user's phone despite CI success. Fresh temporary debug
signer: back up before required uninstall; no stable update continuity. Readiness25%/75%.

## Focused wheels / cached live redraw APK PUBLISHED (2026-11-03)

[Download focused live-preview APK](https://github.com/islamyousuf032-glitch/New-cc/releases/download/fresh-install-41641807647/owncut-fresh-install-debug.apk).
Sourceedaabbcb807c33c470d31543bfc08ca35a9c5f6e; Android41641807647 / Portable41641807536 PASS.
Assembly, lint, UI-test source compilation, alignment and publication complete. GitHub
release API reports8,084,779bytes and SHA256
`3f63e972c10a4197b4e2479c3f046902c24e3d143d99265283c1675f88fccc7d`.
No local APK download/rehash claimed (release-assets host restricted). Local Make6, actual
JVM/JNI + Kotlin2.3.21 -Werror (10000-event scheduling/token regressions included),343 bilingual/
3theme/17label checks and27 Python policy tests PASS. UI/emulator tests were NOT executed;
install-over skipped. No independent phone/display/latency/GPU-memory acceptance.

ADR0035 fixes provable trailing-debounce and CPU completion discard starvation. Stable live
shader effect + public Media3 replay cache/REDRAW handles paused updates without seek or
playback pump; playing frames read latest atomic recipe. Source/HDR/Input guards retained.
One180dp active wheel +48dp selectors replaces four competing cards; unified compact controls,
accessible reset/refresh icons, hidden-animation and redundant-shader work reduction. Editing
returns After/enables grade; Play stays inline after probing. Official cache capacity2 adds
GPU memory/power cost; no performance, exact10-bit or export-parity claim. User reported prior
UI improved but wheel live preview failed; new phone acceptance pending. Readiness25%/75%.
Fresh debug signer; back up before any required uninstall, no stable update continuity.

## Non-starving live preview / focused wheel candidate (2026-11-03)

User says734b947 improved but wheel live preview still fails; no new phone trace. ADR0035
fixes provable trailing-debounce and CPU-frame discard starvation, adds latest-only GPU
work acknowledged by actual shader draw and public cached paused-frame redraw. Play uses
inline draft so controls remain accessible. Focused one-wheel UI replaces four competing
cards; shared compact controls and accessible icon actions. Source/HDR/Input safeguards
unchanged. Actual pinned Kotlin/JVM/JNI queue/old-policy tests and343 resources PASS;
Android/UI/device verification pending. No phone-success,10-bit or performance claim.
Readiness25%/75%, existing dependencies unchanged. See ADR0035 and DEVICE_TEST_MATRIX.

## Color-input recovery and compact wheel APK PUBLISHED (2026-11-03)

[Download updated APK](https://github.com/islamyousuf032-glitch/New-cc/releases/download/fresh-install-41635353326/owncut-fresh-install-debug.apk).
Source734b9472aa018bd6846ee4320be94a7d26a60c55; Android41635353326 / Portable41635353307 PASS.
Assembly, lint, UI-test source compilation, APK alignment and publication complete. GitHub
release API:8,067,959bytes, SHA256
`6f0b24abcbea744f93cc56b687bd81569b7ec87df77f4feb9c612e79ddb1884f`.
No independent local APK rehash claimed (release-assets host restricted).
Local Make6, strict JNI build/real JVM+Kotlin2.3.21 -Werror, native24 hue-direction cases,
6palette rankings,108 metadata eligibility cases, color ASan+UBSan,342 bilingual/3themes/
17labels and27 Python policy tests PASS. Android UI/device tests compile, NOT executed;
emulator/install-over skipped. Phone metadata recovery/visible grading/polish acceptance
pending. Earlier168a106 Play draft failure remains user evidence, not disproved by CI.

ADR0034: second-parser source-tag recovery; Input → Interpret missing tags is explicit,
revocable PREVIEW-ONLY Rec709 SDR interpretation, not source proof. Known HDR/non-709/
conflicting tags remain blocked. No normal graded-export,10-bit output or parity claim.
Original compact six-hue wheels/shared controls and numeric feedback; no grading SeekBars.
Fresh debug signing; back up before any required uninstall, no update-continuity guarantee.
Readiness25%/75% unchanged. Full acceptance matrix below / DEVICE_TEST_MATRIX.

## Preview metadata and wheel-polish candidate (2026-11-03)

User now reports168a106 Play draft fails with explicit Rec709-primaries admission error;
previous draft success is historical, not current. ADR0034 adds second-parser tag recovery
and explicit preview-only Input interpretation for missing tags (never known HDR/non-709),
original six-hue compact wheels, directional native pixel regressions and numeric feedback.
Source/HDR payload unmeasured; no phone success,10-bit output or graded export claim.
Local Make6/resource341/3themes/17labels/27Python checks PASS; Android/Kotlin candidate tests
pending.25%/75% unchanged. Existing pinned Media3 API reviewed, no new dependencies/licenses.

## Inline grading viewer APK PUBLISHED (2026-10-25)

[Download inline viewer + relative wheel APK](https://github.com/islamyousuf032-glitch/New-cc/releases/download/fresh-install-40202669644/owncut-fresh-install-debug.apk).
Source168a1069e4f0722aa854f87d6726fe5ebbbdb46b; Android40202669644 and Portable40202669634 PASS.
APK assembly, lint, device-test source compilation, identity/alignment and publication PASS.
Release API reports8,063,583bytes and SHA256
`fc78dbf91618939af1f0bcb65a427c8678f97a7a8d67c59fecab2b4c58bb933b`.
Local Make6, actual JVM/JNI + pinned Kotlin -Werror (including fresh-frame/no-drift bounds),
335 bilingual/3theme/17label checks and27 Python policy tests PASS. No local binary rehash:
release-asset download is restricted in this workspace; size/digest above are GitHub release API evidence.
UI regressions compile but were not executed; phone/emulator/10-bit output acceptance remains pending.
User confirms previous de4bad3 Play draft works; this new inline fallback is not yet phone-proven.
Back up before any required uninstall; temporary debug signer, no update-continuity promise.
ADR0033; normal graded timeline/export still guarded. Readiness25%/75% unchanged.

## Inline viewer / relative wheel candidate (2026-10-25)

User phone evidence: previous Play draft works and UI improved; editor still remains
reference-only with truncated error. ADR0033 adds guarded inline video fallback after
still failure, Before/Play/Refresh integration, paused recreation after background,
relative no-jump wheels, cancel-safe gestures and restrained feedback/compact chrome.
Actual local JVM/JNI + pinned Kotlin -Werror and335 bilingual/3theme/17label checks PASS.
Candidate Android build/UI execution and phone acceptance pending; no end-to-end10-bit,
normal graded timeline/export or premium-feel proof. Readiness unchanged25%/75%.

## Wheel/native host verification and compact live errors (2026-10-25)

## Native wheel workspace APK PUBLISHED (2026-10-25)

[Download wheel workspace APK](https://github.com/islamyousuf032-glitch/New-cc/releases/download/fresh-install-40199335976/owncut-fresh-install-debug.apk).
Source de4bad3; Android40199335976 and Portable40199335868 PASS. Actual APK assembly/lint/
instrumentation-source compilation/identity/alignment/publication complete.8,045,179bytes;
SHA25697627b9f8eb07049fe8cfd3f80b5e2dc58eb5ff450452620f201e65ae6f3787b.
Local Make6, color ASan+UBSan, strict production JNI compile and real JVM/JNI + pinned
Kotlin2.3.21 -Werror adapters pass wheel/placeholder and prior regressions.332strings/
3themes/17labels and8fresh/9signing/7metadata/3install-over policy checks pass.
UI/device tests compile, not executed. Four original wheels/drag values replace sliders;
8-bit proxy is NOT10-bit end-to-end proof. User's exact4K/10-bit source/HDR payload/live
behavior remains unmeasured; placeholder fix not blanket HDR support. Normal graded
playback/export still guarded. Fresh install may require uninstall after backup; no
stable signer continuity. No proprietary code/assets or readiness credit;25%/75% (ADR0032).


Strict g++ production JNI build (-Wconversion/-Wsign-conversion) and actual JVM/JNI +
pinned Kotlin2.3.21 -Werror adapters pass new wheel/HDR padding cases and prior regressions.
Host tools restored from reviewed versions; compiler archive SHA512 verified. No phone/GPU
or actual user payload evidence. Live error text now bounded with selectable Details dialog;
close cleans diagnostic child. Cached wheel shaders/unchanged values avoid extra UI redraw
allocation, not a measured FPS claim. Android/source compilation retry pending;332strings.

## Mesa sampler precision correction under verification (2026-10-24)

## Original wheels and HDR-placeholder mitigation (2026-10-25)

Color editor now uses four native-mapped wheels plus Primary/Channels drag values; no visual
sliders/SeekBars. C++ owns RGB-plane mapping/bounds/master preservation, Kotlin pointer/artwork.
Absent/exact25-byte zero HDR padding is unset; nonzero/malformed data remains blocked, with
PQ/HLG/unknown source checks intact. Possible false-presence fix, not confirmed phone cause.
User reports4K10-bit; still preview remains8-bit bounded proxy, not10-bit pipeline/export proof.
No decompiled/proprietary material, new dependency, export guard or readiness change (ADR0032).

Actual local native color tests and331resource/3theme/17label checks pass. Added JNI/UI test
source pending execution/build. New APK and user-phone acceptance pending;25%/75%.


## Precision workspace APK PUBLISHED (2026-10-25)

[Download new Color workspace test APK](https://github.com/islamyousuf032-glitch/New-cc/releases/download/fresh-install-40165432408/owncut-fresh-install-debug.apk).
Source57879db; Android40165432408 and Portable40165432394 PASS. Actual assembly/lint/
regression-source compilation/identity/alignment/publication complete. APK8,034,423bytes;
SHA256 fec88f23d08b9465e5fbe8f382be6c496486445d100e232fa5d2e5b705ae0fa7.
Reference/hierarchy/fine-step instrumentation source compiles; actual UI/device execution
is UNRUN/user-owned. Fixed-viewer layout, original ruler controls and explicit reference/
empty states implemented, not phone-accepted. Platform reference does not establish source
color or permit grading unknown/HDR. Native/export gates unchanged. Backup before uninstall;
temporary debug signer/update compatibility not guaranteed.25%/75% (ADR0031).


## Planned fixed-viewer precision redesign (2026-10-25)

Implemented original full-window Color workspace: fixed viewer/footer, separately scrollable
controls, landscape columns, compact status/details, ruler scrubbers/neutral markers/48dp
fine-step controls. Design plan in plans/COLOR_WORKSPACE_REDESIGN.md; no copied assets/UI.
Source/reference display is separate from grading admission: show bounded ungraded reference
when available, explicit empty/error otherwise; only admitted source+bitmap enters grading.
Timeline capture never enters native input. No silent HDR/unknown grading or live/export
fallback. Source failure persists across control changes (ADR0031).

325strings/3themes/17labels and whitespace pass. New hierarchy/reference/fine-step UI regression
source authored; actual Android build and phone behavior pending. No dependency, native
math/export guard or readiness change;25%/75%. Reference is a still, NOT live playback.


## Slider editor test APK PUBLISHED (2026-10-24)

[Download slider editor test APK](https://github.com/islamyousuf032-glitch/New-cc/releases/download/fresh-install-40101757559/owncut-fresh-install-debug.apk).
Source1f1bd21; Android40101757559 and Portable40101757571 PASS. Actual assembly/lint/
Android regression-source compilation/alignment/identity checks/publication complete.
APK8,008,831bytes; SHA25689ff87e012a7f69fa5f6cfd1fbdec13b1e1bb3054e0fa5332fa3a3fedfef9adf.
Pinned Kotlin2.3.21 -Werror pure tests now pass34,017slider steps, saved-range preservation,
bounded/cyclic diagnostics plus existing preview/projection policies. Reused reviewed
jdk4py25.0.2.1/npm kotlin-compiler2.3.21 tooling; tarball SHA512 verified outside repository.
Earlier new-source-unrun/build-pending notes are historical. UI instrumentation execution,
actual phone/live/source/codec acceptance remain UNRUN/user-owned. Apply saves validated
settings, not a promise of graded timeline/export. No claim all live failures fixed.
Fresh-install signer may require uninstall after backup. No readiness credit;25%/75%.


## Slider color-editor rework (2026-10-24)

Original3-group/17slider controls replace typing-only fields; debounced automatic still
preview bounds worker work and rejects stale revisions. Apply now saves native-validated
current settings independently of still decoder availability; exact session/clip/history
checks retained. Success does NOT imply graded timeline/export. This supersedes earlier
successful-still-required UI policy. Source/render color safety remains unchanged.

Fix input-only/null raw-format premature live failure; per-render raw gate remains strict.
Show bounded nested/selectable diagnostics, not generic error alone. Exact user-phone cause
and UI behavior remain unverified.308resources/3themes/17labels pass; new pure/UI regression
sources authored, not executed. Build/candidate pending. No proprietary UI/code copied,
no new dependency;25%/75% (ADR0030).


## Color panel fix APK published (2026-10-24)

[Download corrected fresh-install test APK](https://github.com/islamyousuf032-glitch/New-cc/releases/download/fresh-install-40097805457/owncut-fresh-install-debug.apk) (8,004,471bytes, source d454c0b).
Android40097805457 and Portable40097805462 PASS; actual compile/lint/test-source compile/
alignment/APK identity checks and release publication complete. Color final-layout
attachment and labelled actions implemented; regression source compiled, not executed
on phone. Prior pending-build notes below are historical. User owns phone acceptance.
Temporary debug signer/update continuity not guaranteed: back up before any uninstall.
SHA256 db6ca7507a6688bc7633f362b569a93650c0b7203aef728734651ec895164fec.
Graded-export guards remain; readiness25%/75%.


## Color panel discoverability fix (2026-10-24)

User screenshot exposed Color panel detached during final layout assembly. Reattach to
context scroll pane; show labelled theme-aware actions before long help text. Icon-only
navigation unchanged. Regression instrumentation asserts attached/shown actions across
3themes, hidden on Edit; execution remains user-owned/pending. No new dependency, grade
math, export guard or readiness change (25%/75%). New APK build pending; see ADR0029.


## Fresh-install candidate PUBLISHED (2026-10-24)

[Download test APK](https://github.com/islamyousuf032-glitch/New-cc/releases/download/fresh-install-40096664665/owncut-fresh-install-debug.apk) — 8,004,475bytes; [release/checksum/metadata](https://github.com/islamyousuf032-glitch/New-cc/releases/tag/fresh-install-40096664665).
Source f9f7464; Android40096664665 and Portable40096664742 PASS. Actual APK assembly,
lint, Android test-source compilation, alignment, signature/package/version verification
and separate fresh-install publication passed. This supersedes earlier publication-pending
notes. Phone/device/codec acceptance remains UNRUN/user-owned; graded-export guards stay.
Back up projects/media before uninstalling. Temporary debug signer, NOT an update-compatible
patch. APK SHA256:965754bc673c8a1f034432982460d334ac94a16e4fbb66f1e6bc8abd195d45e7.
No readiness credit for phone validation;25%/75%.


## Explicit fresh-install test APK exception (2026-10-24)

User now authorizes uninstall/fresh install for this test, superseding the earlier mandatory
install-over requirement for this candidate only. Separate debug-signed fresh-install
prerelease route requires an explicit commit marker, actual signature/package/version
checks and passing Android build gates. Stable update route remains unchanged. Back up
projects/media before uninstall; app-local data/settings may be lost. Temporary signer
may change; future update compatibility NOT guaranteed. Publication pending (ADR0028).


## Verified Android build and sampler fix (2026-10-24)

Production code atb802517 passes Android40095688463: APK assembly, lint, Android test-source
compilation and ZIP alignment. Portable40095688482 passes native CTest and96×512production
GLSL/CPU cases on Mesa llvmpipe with unchanged2/255 RGB gate and exact alpha/identity/bypass.
Fixes: Format.NO_VALUE API and unavailable optional annotation; explicit highp sampler
instead of default lowp precision. Regression assertions added (ADR0027).

Historical UNCOMPILED/billing-startup statements below are superseded for this code; real
phone/live/encoder/export tests remain UNRUN. Stable signing not configured in these runs:
no downloadable update-compatible APK published. No guard removal/readiness credit;
25% complete/75% remaining. Phone testing remains user-owned.


Portable40095527236 now passes configure/build/native CTest; annotated software-GLES failure
is sRGB case29, byte1444 actual3/reference6 (3-code difference, existing gate2). Production
shader declared highp floats but left sampler precision at GLSL default lowp. Explicitly
request highp sampler to avoid lower-precision texture-result transport; rerun unchanged
96-case threshold, exact alpha/identity checks. This is a candidate fix until actual Mesa
rerun passes, not a relaxed tolerance or Android display-parity claim.

## Android compilation now passes (2026-10-24)

Android40095260838 at47005f5 PASSED actual APK assembly, lintDebug, Android instrumentation
source compilation and ZIP alignment, plus native regression/resource/signing-policy
checks. Experimental still/live/draft/export-test sources are now COMPILED, not executed.
No emulator/device tests ran. Stable signing is explicitly unavailable in this run;
candidate publication skipped, so no downloadable update-compatible APK was delivered.
Portable host GLES fails independently; annotate its actual traceback and run native CTest
before it so a GPU failure cannot conceal CPU test results. Thresholds unchanged.

## First Android compilation after public switch (2026-10-24)

Android40094980849 now executes real build steps: billing startup obstruction cleared for
this run. Actual compileDebugKotlin found nonexistent C.NO_VALUE and unavailable optional
VisibleForTesting annotation. Use Media3 Format.NO_VALUE and remove documentation-only
annotation without widening internal candidate visibility. Retrying actual build.
Workflow explicitly reports stable signing not configured; no downloadable candidate
can be published without original compatible signer. No phone/APK acceptance claimed.

## Public repository build retry (2026-10-24)

GitHub now reports isPrivate=false. Manual workflow dispatch through this integration
returns403 (permission restriction, not compilation evidence). Retrying Android through
this branch's normal push trigger; public status alone is not a successful build or
resolution of any account-wide restriction. Signing continuity/final verification remain
mandatory and device tests remain user-owned. Build result pending at this checkpoint.

# Progress

## Build recovery implementation (2026-10-24)

Added explicit manual self-hosted runner selection restricted to the session branch;
push/PR stays GitHub-hosted. Added original key/pin/approved-APK preflight before building
signed candidates. No credentials generated/read back or billing changes. Existing final
APK checks retained. Wrote owner-facing Bengali recovery steps (ADR0026).

Passed9mocked signing-policy tests,7metadata/3install-over refusal tests and diff whitespace.
Actual self-hosted provisioning/workflow/Android/signing remains unrun; no APK. Latest
Android40085082942 has zero steps with billing/spending annotation. Secrets/variable listing
403, configuration unknown. Attempted approved release download failed on asset-host access;
no certificate inspection or key recovery claimed. SDK/dependency network restrictions
prevent local Android build here.25%/75%; user owns phone tests after a real APK exists.


## Unsaved color draft connection (2026-10-24)

Connected Color editor draft playback to the isolated shared native shader pipeline.
Native GPU-budget validation precedes opening; project/session/clip staleness is checked.
Preview captures settings without a history command; closing editor closes its child
player. MainActivity retains background dismissal ownership. Dirty fields invalidate
Apply/Before and visibly mark the old still; asynchronous old results cannot authorize
a mismatched draft. Apply continues to require a matching successful still render.

Passed pinned Kotlin2.3.21 -Werror real JNI regressions including bilingual immutable
draft/native invalid-value rejection;301strings/3themes/17labels and whitespace checks.
Android sources uncompiled/unrun. Latest CI40084821664 has zero steps and billing/spending-
limit annotation; not compiler evidence. No new APK, device test, parity or credit.
25% complete/75% remaining; shipping grade-export guard intact (ADR0025).


## Preview lifecycle, seeking and still-frame requests (2026-10-24)

Implemented immediate failure release, terminal stale-callback protection, buffering-aware
controls, drag-safe ticker and keyboard/accessibility seeks. Exclusive-end seek avoids EOS;
source-position clamping precedes subtraction. API27+ requests oriented no-upscale1280×720
still proxies; API26 refuses oversized extraction with bilingual explanation. Returned
bitmap color/config/size and cancellation are checked; decoder-internal memory is unbounded
by this policy. Native C++ grading and shipping guards unchanged (ADR0024).

Passed: CMake build/Release CTest6/6, actual JVM/JNI regressions, pinned Kotlin2.3.21 -Werror
policy and existing JNI adapters,299bilingual strings/3themes/17labels,7metadata/3install-over
checks, whitespace check. Terminal tests cover25,000event steps; size tests100combinations.
Android app/tests remain uncompiled/unrun; no actual lifecycle/accessibility/bitmap/codec/GL
proof or APK. Latest CI40083307621 never started due billing/spending limit, not source
compile evidence. No readiness credit:25% complete/75% remaining.


## Native diagnostics + encoded grade test source (2026-10-24)

Added original C++ read-only/alias-safe frame comparison: per-channel max, RGB mean
absolute/signed error, alpha mismatch and bounded counts. Narrow direct-buffer JNI and
immutable Kotlin metrics; ARGB transport reused without grade math changes.

Added Android GrayVideoFixture (authored Rec709 SDR encoder/EGL surface, no imported-tag
inference) and GradedExportParityTest: actual candidate encodes neutral,+1/−1stop clips,
bypass; verifies duration and six decoded samples including both sides of cut against
native CPU oracle plus signed brightness and bypass checks. Proposed codec thresholds
are unmeasured; test source is NOT an encoded result. See ADR0023 for scope/limitations.

Passed locally: Make6, Release CTest6/6, color/comparison ASan+UBSan, strict JNI/real JVM
comparison buffers, production Kotlin2.3.21 -Werror exact max/mean/bias/alpha and prior
pixel/draft/plan/gate/progress/projection tests;298resources/3themes/17labels,7metadata/
3install-over gates. Android tests/app build/actual fixture/codec/GL/output/live-display/
phone and proposed tolerance validation remain unrun. No new GPU run/APK/readiness credit;
shipping guards stay; verified total25% complete/75% remaining.


## Isolated experimental live clip grade preview (2026-10-24)

Added opt-in Color action, worker preflight/shared immutable native recipe, ExoPlayer1.8.1
with specialized default video renderer and explicit SingleInputVideoGraph factory, per-
output-buffer raw format gate, clipped loop, seek/play/pause, Before during playback.
Audio delegates to default ExoPlayer renderers/focus. Close/onStop destroys the isolated
player; stale preflight cannot restart it. Legacy timeline player stays paused/unchanged,
normal graded export guards stay. Preview uses saved clip values, not unsaved drafts.

Passed: Make6/Release CTest6/6, strict JNI/actual JVM and pinned Kotlin2.3.21 -Werror
plan/gate/pixel/draft/projection checks; new overflow-safe progress tests against BigInteger
for1001 extreme-duration positions;298strings/3themes/17labels,7metadata/3patch checks.
Shader math unchanged; no new GPU/codec run. Pinned public/protected API source inspected.
LiveColorPreviewTest raw-format/missing/HDR gate assertions added, not compiled/run.

NOT verified: Android build/test/lint, actual specialized renderer/graph support, decode/
GL/audio, source byte identity, crop/rotation, paused/loop/seek/surface/close/thread races,
memory/performance, actual encoded-output parity, phone/update-install. No APK/full1C
completion claim. Explicit media3-exoplayer pin stays aligned1.8.1/Apache2.0. See ADR0022;
verified weighted credit stays25% complete/75% remaining.


## Color controls + actual CPU still preview + candidate encoder runner (2026-10-23)

Implemented original Color workspace/icon and17 parameter fields, enable/bypass, Reset,
Render draft, Before/After, Apply/Cancel. Real source-time frame extraction and native
CPU grading feed the dialog image; source metadata and sRGB ARGB8888 bitmap checks refuse
unsupported inputs. Scaled proxy <=1280x720 is explicit, NOT live playback/export parity.
Bengali/English numeric entry works. Draft editing/rendering never mutates project; only
successfully rendered unchanged draft can Apply via one native command, dirty/autosave;
clip/session mismatch refuses. Dialog dismissal invalidates stale results/worker updates.

Added real developer/test exportGradedCandidate entry that invokes existing Transformer
worker/cancellation/mux verification/cleanup with guarded decoder + shared GPU factory.
No production caller enables it; normal render/remux guards and neutral path remain.

**Passed:** Release CTest6/6, production Kotlin2.3.21 -Werror / actual JNI ARGB pixel
transport (128->176), alpha/source/bypass/shape and Bengali parser; prior plan/gate/cache
checks;294 bilingual strings/all3themes,17control labels per locale,7metadata/3patch tests.
**Unrun:** Android compilation/lint, ColorStillPreviewTest and candidate cancel sources,
actual retrieval/dialog/rotation/provider/Bitmap lifecycle, codec runner/GPU/output parity,
live graded playback or install-over. No APK; grading is not complete. Source full-frame
retrieval memory, worker/provider cancellation and responsiveness are unmeasured. No new
runtime dependency or shader math. See ADR0021; verified credit stays25%/75%.


## Phase1C continuation — candidate decoder output gate (2026-10-23)

Added native strict expected/decoded format validation (coded geometry and SDR color/
range/HDR metadata), narrow12-int JNI transport and pure Kotlin terminal DecoderColorGate.
Each rendered frame revalidates output; unknown/changed output or format-query failure
cannot resume with cached proof. Candidate-only GuardedDecoderFactory intercepts both
boolean/timestamp surface release overloads, delegates audio/drop cleanup, checks owner
thread, retains timestamps and releases underlying codec at most once. Candidate builder
configuration now binds guarded DefaultAssetLoaderFactory plus the explicit GL factory.

**Passed locally:** Make6; Release CMake/CTest6/6; decoded/source/GPU contract ASan+UBSan;
strict full JNI build; actual JVM decoded-shape/flag/metadata/geometry tests and prior
contracts; production Kotlin2.3.21 -Werror/native gate/plan/projection/pixel checks. Native
gate tests cover late format/range changes, missing output, query invalidation, terminal
failure/close. Existing281 resource/3themes,7metadata/3install-over tests pass.

**Not run:** Android adapter/test compilation/lint/ART and GuardedDecoderTest synthetic
Codec proxy; actual MediaCodec, default asset loader/owner-thread lifecycle, decoder
pixel/color/crop/rotation, preview/seek/surface/cancel, encoded export/phone/install-over.
No shipping route invokes the candidate. No source byte identity proof; factory input
Format has no URI. Strict checks may refuse legitimate decoder normalization; Android
behavior must be measured before support expands. Shader math unchanged; no new GPU run.
Android CI39958756231 check120431099638 explicitly did not start (billing/spending limit).
No APK; next remains Android build, actual codec/shared preview connection and acceptance.
Phase1C incomplete, verified readiness **25% complete /75% remaining** (ADR0020).


## Phase 1C continuation — source boundary and candidate composition (2026-10-23)

Added native source-color admission (explicit Rec709/SDR/known range, no HDR-static
metadata), canonical JNI codes, raw local-URI MediaExtractor probe with finally-release,
and immutable request-scoped ColorRenderPlan. Unknown tags never default to sRGB/SDR;
multi-video-track input refuses. Shared-source clips retain independent grade recipes.
Cancellation/failure cannot publish a partial plan; no cross-request URI cache.

Candidate source connects probe -> color plan -> per-clip Media3 effects -> composition,
grade before global720p scaling; one explicit processor factory per plan, builder-binding
helper, immutable captured clips and existing timing/gap count. It does not start codec/
write output, is not called by UI/export, and does not replace MediaPlayer preview.
Current export/remux guard and neutral export behavior stay. ADR0019 records provenance,
blocking-I/O cancellation limits, no URI byte pinning and required decoder revalidation.

**Passed locally:** Make6, Release CMake/CTest6/6, source/GPU ASan+UBSan, full strict JNI
build; actual JVM200 metadata combinations and conflicting HDR-static refusal; production
Kotlin2.3.21 -Werror plan/projection/recipe/pixel tests. Plan tests cover per-clip looks,
request-local source dedup, immutable output, invalid tags/geometry/identity, cancellation,
failure without poisoned cache. 281strings/3themes,7metadata/3install-over tests pass.
Shader math unchanged; previous software GLES96-case result is prior evidence only.

**Not run:** full Android compilation/lint/ART, new ColorSourcePlanTest, real raw-source
probe/provider lifecycle, candidate Media3 composition/encoder, decoded parity, preview,
phone or install-over. Prior CI39950781623 annotation confirms job did not start due to
billing/spending limit; not an app build failure/pass. No new APK. Next: Android build,
actual decoder-format verification and shared preview/render lifecycle integration.
Phase1C is still incomplete; verified readiness **25% complete /75% remaining**.


## Phase 1C start — native shared GPU foundation (2026-10-23, incomplete)

Implemented C++ original GLES recipe generation and CPU texture reference with explicit
sRGB, linear709 and pinned Media3 DEFAULT SDR709 transfer. Identity/bypass/zero strength,
alpha and operation order share native grade validation. Conservative float-overflow
budget rejects unsupported GPU grades without changing project valid ranges. Narrow JNI
returns immutable shader sources; Kotlin does not reimplement grading math.

Added **candidate only** GradedFramePipeline: explicit DEFAULT processor factory,
BT709 SDR source metadata gate, HDR refusal, float32 fragment capability check,
per-program GL creation/draw/release. **Not installed in MainActivity/exporter.** Neutral
legacy paths unchanged; active-grade export guards remain. See ADR 0018/COLOR_PIPELINE.

**Actually passed locally:** Make six suites, Release CMake/CTest **6/6**, new native
GPU-contract ASan+UBSan; strict full production JNI shared build with conversion warnings;
actual JVM -Xcheck:jni GPU recipe shape/NaN/encoding/budget/bypass checks; production
Kotlin 2.3.21 -Werror projections and native recipe/pixel bridge. Software **ANGLE / Vulkan
SwiftShader** executed production GLSL for **96 cases ×512 pixels**; maximum RGB error
**1/255** (gate <=2), exact alpha, neutral/disabled/zero-strength. This is an actual
software GL run, not a textual shader check, but **not phone/hardware or Media3 parity**.
281 bilingual strings/three themes, seven metadata and three install-over guards pass.

**Added, NOT run/verified:** GradeGpuContractTest Android synthetic texture/metadata/HDR
checks, Android source compilation/lint/ART, default CI Mesa host GPU step. No codec,
decoded-frame/encoded export, HDR conversion, realtime/performance, seek/lifecycle/
cancel parity or install-over proof. No new APK. Phase 1C remains in progress; next
work is metadata extraction, owned shared preview/export wiring and integration evidence.
Verified readiness unchanged **25% complete / 75% remaining**.


## Phase 1B — persisted clip grades and native history (2026-10-23)

Implemented validated per-clip grade values (not source-wide looks); atomic grouped
set/paste/reset and parameter-preserving bypass through C++ history and narrow JNI.
Split inherits both grades; trim/reorder/relink preserve them; delete/ripple undo restores.
Owned snapshots retain values independently of later edits. JSON pages carry all 17
values at full double precision, enabled and native-derived effective grade activity.

Project writer is now **v2** with a fixed 149-byte grade payload per clip. Readers
migrate v0/v1 to neutral; v2 round-trips through load/save-copy/checkpoint/autosave/recovery.
Older apps cannot open new v2 documents; no silent downgrade. Future primary versions
refuse writes/checkpoint/autosave/clear before touching recovery. Unknown grades and
corrupt loads leave the live model/revision unchanged. Undo history remains session-local.

**Passed:** five native suites; CMake Release/CTest **5/5**; new grade/project
**ASan+UBSan** suite; strict production JNI build and real JVM **-Xcheck:jni** tests of
precise grade JSON, independent clips, group history/bypass, rejected invalid targets/
NaN/parameter shape, preserved redo and saved-grade reload. Existing production pure
Kotlin projection/ColorEngine bridge tests pass; **281** bilingual/theme, seven metadata
and three install-over guard tests pass. Native tests cover independent v0/v1 fixtures,
all six interruption boundaries, immutable snapshots, locked/audio/invalid batch refusal,
edit inheritance, corrupt grade payloads and future primary/draft preservation.

**Safety until phase 1C:** graded preview is not implemented. Selected-clip copy warns
that preview is ungraded; active graded clips refuse render/remux planning/export rather
than silently drop the look. Neutral/bypassed clips retain existing behavior.

**Not run:** full Android app/instrumentation compilation, ART, phone, GPU/codec/export
parity or update install. ClipGradePersistenceTest managed-storage/export-guard sources
are added, not executed. Internal grade APIs are not live Color controls/Activity dirty
integration. No new APK. Phase 1B implementation has host evidence; product acceptance
remains open. Next: phase 1C shared color-managed preview/export, then phase 1D UI.
Weighted verified roadmap stays **25% complete / 75% remaining**, no new color credit.

## Color-first plan and phase 1A — 2026-10-23

User reprioritized the remaining work: **color grading first, C++ wherever reasonable**.
The active nine-phase sequence/exit gates are in IMPLEMENTATION_PHASES_BN; ADR 0016
supersedes the previous controller-first order, not reliability/compatibility requirements.

Implemented original C++20 `engine/color`: exposure, channel-stop balance, pivoted
contrast, saturation, per-channel lift/gamma/gain, strength/bypass, sRGB/linear transfer,
real RGBA8 processing, alpha/source/padding preservation, validated strides/budgets,
nonoverlap and cooperative cancellation, RGB/luminance histograms and a bounded 149-byte
versioned preset codec. Added an immutable Kotlin settings adapter and stateless native
direct-buffer frame bridge; no grading math duplicated in Kotlin. See COLOR_PIPELINE.

**Passed:** Make four suites; CMake Release/CTest **4/4**; color **ASan+UBSan**; strict
production JNI build; real JVM **-Xcheck:jni** including actual graded pixel output and
buffer safety; app-pinned Kotlin **2.3.21 -Werror** compiles the production ColorEngine.kt
and executes **Kotlin → production JNI → C++** with real direct buffers. Existing pure
Kotlin timeline tests also pass. Tests cover transfer vectors, all 17 parameter ranges,
NaN/Inf, exact neutral bytes, +1-stop gray **128→176**, RGB balance, mix/bypass, alpha,
source/padding, layout/overflow/alias/read-only guards, cancellation, row-tile equivalence,
histograms, preset truncation/future versions and randomized extremes. Existing 279
resource/theme, seven metadata and three install-over guard tests pass.

**Not complete:** phase 1B clip/project persistence and undo, color-managed shared
preview/export GPU integration, live Color UI, curves/LUT/secondary tools, scopes UI and
encoded-output parity. Current MediaPlayer and Media3 routes DO NOT apply this grade.
The module expects explicit straight-alpha sRGB RGBA8, not YUV/HDR/premultiplied bitmaps;
channel balance is not calibrated Kelvin/tint. Presets are not saved project grades.

No full Android/ART/GPU/codec/phone/update test or new APK. ColorEngineContractTest
Android sources are added, not compiled/executed. Phase **1A implementation is host-tested**;
the complete color feature remains in progress. Verified roadmap **25% / 75% remaining**,
unchanged weights/no new feature credit. Signing/remote CI obstacles are not fixed here.

## Safe lifetime and timeline projections — 2026-10-23, next batch

Implemented **SessionRegistry** opaque/nonreused handles with per-call shared lifetime;
invalid/stale handles fail safely, close is idempotent and active calls survive removal.
Added entry-bounded native page/revision endpoints, direct page vector access instead
of rescanning earlier clips, immutable revision-cached Kotlin snapshot publication,
and viewport interval culling with cached lane/name projections and moving-clip handling.
See ADR 0015. These are implementation improvements, not a complete controller or node
engine. No claim of full memory virtualization or measured phone performance.

**Passed on this batch:** Make three suites; CMake Release/CTest **3/3**; session/registry
**ASan+UBSan**; strict production JNI library build; real JVM **-Xcheck:jni** including
parallel destroy/read and forged/stale handles, exact revisions and invalid/stale page
rejection; production pure Kotlin cache/index compiled with **2.3.21 -Werror** and run on
host JVM, checking **8192 clips / 600** brute-force viewport comparisons and **32-page**
cache reads, immutable results and rejected malformed/interrupted snapshots; existing
279 bilingual/theme, seven metadata and three install-over guard tests.

**Not run:** full Android/Kotlin app compilation, ART/instrumentation, phone, codecs/GPU,
physical update/install-over. New TimelinePagingTest Android sources are added, not run.
The host Kotlin compile covers only the real platform-independent cache/index/DTO
sources, not EngineSession/TimelineView or synthetic Android stubs. No new APK; legacy
signing and remote CI billing/access obstacles are not fixed by this work.

Milestone implementation advanced; **verified roadmap credit remains 25% / 75% remaining**.
Activity/controller ownership while project I/O is busy, scalable asset registry, real
persisted/evaluated nodes, grading/audio and the `.ccraw` definition remain open.

## Recovery, sources and Unicode batch — 2026-10-23

**Implementation checkpoint, not an Android/device acceptance milestone.** Weighted
roadmap credit stays **25% complete / 75% remaining** (`scripts/progress.py`).

- Added durable checkpoint receipts, shared atomic writes and six logical interruption
  boundaries. A successful save writes recovery → prepared → primary → committed →
  recovery removal → clean; only then acknowledges the native saved revision.
- Explicit repair archives only malformed known-format receipts, requires a readable
  primary and preserves recovery. Unknown versions, I/O failures and directories are
  refused. Recognized future-version recovery cannot be overwritten or cleared.
- Managed saves use checkpoints; exact-current-model fingerprint reconciliation handles
  our own durable write followed by an acknowledgement/catalog error without accepting
  unrelated external changes. Repair retains writer lease/fingerprint checks.
- New derived Sources browser groups referenced media and shows 20 entries per page,
  usage and required source range; selecting a source selects its earliest clip.
  This is not an unused-import asset registry or offline-media scanner.
- Android supplies UUID project identities. Strict standard UTF-8↔UTF-16 JNI adapters
  support Bengali/emoji and Unicode exception messages; reject malformed input/NUL.
- Added bilingual labels, owned-dialog cleanup and Android regression sources.
- CI defaults to build/lint/test-source compilation/native/static checks. Emulator,
  render and install-over run only on manual `run_device_tests=true`. Signed candidates
  must still match the approved APK signer/package/version. Metadata explicitly records
  `deviceValidation=not-run` when skipped; phone testing belongs to the user.

**Actually passed locally on the latest implementation:** Make's three native suites;
CMake Release/CTest **3/3**; new checkpoint suite under **ASan+UBSan**; production JNI
shared-library build with strict warnings; real host JVM with **`-Xcheck:jni`** covering
Unicode/exceptions, UUID input, independent sessions, 272-clip paging/catalog and
checkpoint/repair; **279** bilingual resource/theme checks; **7** patch-metadata tests;
**3** install-over guard tests; workflow YAML/opt-in assertions, shell syntax and embedded
Python syntax. The host JVM fixture is original generated bytecode, not Android code.

Source checkpoint `a90e3fe` was pushed to the session branch. Portable run
[39912543999](https://github.com/islamyousuf032-glitch/New-cc/actions/runs/39912543999)
failed **before starting any steps**; check annotation 120278603817 explicitly reports
failed account payments/spending limit. This is not a native test failure. Android run
[39912543997](https://github.com/islamyousuf032-glitch/New-cc/actions/runs/39912543997)
was queued at the single status inspection; its eventual outcome is not asserted.

**Not run:** Android/Kotlin/instrumentation compilation for this batch, emulator,
phone, codecs/GPU, physical power-loss tests or update installation. The changed workflow
has not yet produced a verified remote build. No new APK is delivered. Prior signing
and CI-access/billing limitations are not fixed by these changes. Checkpoint receipts
are diagnostic, not a checksummed WAL, durable undo or a catalog/native-file transaction.
Activity/controller extraction, full UI snapshot materialization, actual editable/rendered
nodes, advanced grading and `.ccraw` remain unfinished. See ADR 0014.

## Latest basic reliability checkpoint — 2026-10-21

- Code `4fc4590`: Android run **39620910796** passed build/lint, AndroidTest
  compilation, 16 KB alignment and actual expanded emulator instrumentation steps.
  APK release publication followed those successful tests. Portable CI
  **39620910793 passed**; local `make test` and `git diff --check` passed.
- New regression coverage passed: grouped relink longest-range rejection, atomic group
  undo/redo, move/history, project reopen and invalid-load preservation; idle/export
  Activity recreation, busy edit/history lock and last-import undo; active render
  cancellation/retry, missing media/invalid output, duration mismatch and visible
  first/middle/last fixture frames; storage write/close/size/publish failure cleanup,
  cleanup refusal reporting, cancelled copy, and exact real MediaStore publication;
  zero-read and write/flush project-stream behavior.
- First expanded run `39619055951` failed two real cases. Fixed native import history
  with C++ AddClipCommand and validator EOS detection for negative AAC pre-roll, then
  reran the unchanged regression cases successfully. No failed-run APK was published.
- New APK: https://github.com/islamyousuf032-glitch/New-cc/releases/tag/phone-test-39620910796
  (`app-debug.apk`, 6,809,848 bytes; accompanying SHA-256 asset). No local APK checksum
  claim: sandbox release-asset host restrictions remain. Actions artifact storage
  quota still prevents report upload; release assets are available separately.
- User selected **basic hardening**, not the full advanced roadmap. This checkpoint
  improves the selected basic path and its automated regression evidence; it does
  not close every manual/device acceptance gate. Galaxy F23 has user-confirmed
  multi-source split/edit/gap-compacted 720p render on the previous APK, not yet on
  this new one. Exact A/V sync, permission revocation/provider save/reopen, low-storage
  and process-death checks remain manual. SAVE/LOAD/RECOVER-time recreation still uses
  explicit autosave recovery; export-time recreation retains the project and cancels
  the old job. No full asynchronous operation handoff or foreground render service.
- No new dependency, project schema, output-resolution preset, advanced tools,
  multitrack compositor, grading or RAW support is added in this hardening checkpoint.


## Selected next milestone: basic reliability (implementation, verification pending)

User chose basic hardening rather than MVP/advanced tooling. Prior phone report now
confirms 5–6 imported videos, split/edit, accepted gap compaction and playable 720p
render; this is not a measured A/V-sync/performance result.

New source changes:
- Validate replacement media duration against **every** clip sharing the old source
  before the native atomic relink command; preserve source ranges/history on rejection.
- Block split/trim/delete/history/save/load/recovery while project I/O is busy; guard
  delayed picker metadata and repeated confirmation callbacks. Undoing the last import
  clears the stale preview. Stale autosave success messages do not overwrite render UI.
- Retain the native session/history during export-time configuration changes, cancel
  the old render instead of handing off its job, preserve paused preview position/range
  across recreation and clamp seeks to the selected clip. This is not a foreground
  render service or automatic continuation after process death.
- Separate Gallery pending-row transaction from Activity. Flush/close, exact copy size,
  provider size (when available) and commit are checked; copy/close/cancel/commit failure
  discards only the newly created row. Refused cleanup is explicitly reported.
- Before publication, verify rendered duration against source ranges (250 ms or two
  observed video-sample intervals tolerance) and decode first/last frames.
- Project stream copy handles zero-length reads without hanging and propagates write/
  flush errors. SAF project-provider replacement remains non-atomic.

Added regression sources: group relink/reopen/corrupt-load preservation/history,
active render cancellation/retry/missing media/invalid output path/duration mismatch,
visible fixture content, Gallery transaction fault injection and real MediaStore copy,
Activity recreation/busy-edit lock/last-import undo, project zero-read/write/flush cases.
Local `make test` and `git diff --check` pass; Android compilation/execution pending.
Remaining manual acceptance: real Documents-provider revocation/save/reopen, precise
A/V sync, low storage, Samsung decoder and background/process-death behavior. Rotation
during project save/load/recovery still uses the existing explicit autosave recovery
path, not a retained asynchronous project-operation controller. No new APK yet.


## Latest verified basic render checkpoint — 2026-10-21

- Code `4837c7f`: Android CI **39603413359 passed**, including actual emulator
  instrumentation, build/lint, AndroidTest compilation and 16 KB zip alignment.
  Portable CI **39603413469 passed**; local `make test` and `git diff --check` passed.
- The new codec tests ran successfully: untouched media is re-encoded, 500 ms
  non-keyframe trim works, three clips with mixed dimensions/aspects and missing
  audio export, H.264/AAC tracks and duration are verified, first/last frames decode,
  and pre-start cancellation leaves no output. Existing JNI/UI/storage/planner
  instrumentation also completed successfully. This is not a physical-phone test.
- Published debug APK: https://github.com/islamyousuf032-glitch/New-cc/releases/tag/phone-test-39603413359
  (`app-debug.apk`, 6,786,632 bytes). Publication happened only after instrumentation.
- Galaxy F23 must still check real source codecs, playback/audio synchronization,
  Gallery visibility/thumbnail, mid-render cancellation, background/rotation behavior,
  low storage and provider failure cleanup. Import/play/edit were previously confirmed
  on that phone; the new renderer has not yet been phone-tested.
- Scope: one non-overlapping video track; H.264/AAC, 720-high SDR with source cadence.
  Gap compaction requires confirmation. No grading, advanced effects, multitrack
  compositor or RAW support is claimed; these follow basic phone acceptance.
- Older pending/failed run notes below are chronological history, superseded by this
  result where applicable. Artifact storage quota still prevents Actions artifact
  upload; the separate release APK asset exists. Local release-asset download was
  blocked by sandbox host restrictions, so no local APK checksum verification is claimed.


## Implemented

- Portable C++20 rational-time timeline, non-destructive edit commands/history, versioned project serialization/store, v0 migration reader, and host tests. Local project replacement now fsyncs the temporary file and parent directory on Linux/Android; no write-ahead journal or power-loss fault test exists.
- Android shell with SAF video import, metadata extraction, MediaPlayer/TextureView preview, and play/pause/seek. The user confirmed the preview and editing UI work on a Galaxy F23 (Android 14, 6 GB RAM, Snapdragon 750G); screenshot shows a visible frame from a 3840×1632, 9-second source and timeline clips. This confirms that phone/sample smoke test only; it does not establish A/V sync, all-device codec support, or export.
- Timeline UI with clip selection, split, left/right trim, delete, ripple delete, undo/redo and playback over directly adjacent same-track clips. Same-track long-press drag/reorder is in the latest Android-built source and backed by the undoable C++ move command; it still needs phone interaction testing. Timeline gaps stop the preliminary preview; preview is not a compositor.
- Added a guarded lossless MP4 stream-copy exporter for non-overlapping clips with keyframe-aligned starts, monotonic timestamps, cancellation, and at most one video/audio track. The user’s newer screenshots show the Gallery could not create a thumbnail and the current APK rejected clips from multiple originals. Follow-up source now joins multiple URIs only when codec configuration and track formats are compatible, checks timestamps, reopens the output, and decodes its first frame before SAF copy. These changes passed Android build/lint and AndroidTest source compilation in run `39420456732`; device-media verification remains pending; this remains stream-copy, not general rendering/compositing.
- JNI session ownership, timeline snapshot bridge, background app-private project save/load, debounced autosave and explicit recovery UI.
- Added SAF project Save As/Open actions. The adapter serializes to/from a temporary app-cache file because the native project codec accepts filesystem paths, then streams bytes through `ContentResolver`; it bounds transfers to 96 MiB and has AndroidTest source for bounded-copy behavior. This is not an atomic provider-side replacement and does not persist document grants; users can choose the project document again when reopening.
- Added selected-clip media relink using SAF, persisted URI permission, duration validation and an undoable C++/JNI edit; the initial feature is in APK `phone-test-39250035336` and preserves the clip source range. New unbuilt core changes make relinking every timeline clip sharing the old media reference one atomic undoable operation; host tests pass, Android build and Galaxy F23/provider validation are pending.
- Removed the unsupported `TextureView.setBackgroundColor()` startup crash and improved startup-error contrast.

## In progress / not complete

- Latest published APK is private prerelease `phone-test-39420456732` from commit `2fc8883`. Android APK build/lint, AndroidTest source compilation, 16 KB zip alignment and publication passed. It includes compatible multi-source remux and output first-frame validation. Emulator instrumentation is still running; Galaxy F23 export validation is pending.
- Galaxy F23 screenshots from the latest APK show a Gallery item with no thumbnail and the export error for different original sources. That screenshot alone does not prove the MP4 is corrupt or unplayable. Follow-up source now handles multiple sources only when codec MIME/configuration, dimensions, profile/level, color metadata, rotation and audio layout match; it reopens the muxed file, checks sample timestamps, and decodes a first frame before copying. Planner/format compatibility tests were added and Android-compiled, but execution is not yet confirmed; no exported MP4 was attached for direct analysis.
- The limited remux exporter does not satisfy the general render/export gate: no decoder/compositor/re-encoder graph, arbitrary-frame cuts, mismatched-source normalization, black-frame gap rendering, cross-track A/V scheduling/mixing, effects, transitions, or color pipeline exists. Linux/Android local saves use file+directory fsync, but power-loss behavior is not fault-injected and SAF provider writes are not atomic.
- Multi-clip playback has decoder handoffs and only advances across exactly adjacent clips on the same track; no A/V sync or gap-free playback guarantee exists.

## Environment and verification limits

- Host tests do not verify Android UI, SAF provider behavior, Samsung codec/GPU behavior, media synchronization, lifecycle, or output rendering.
- User-reported Galaxy F23 results are recorded separately from CI/emulator results. No independent physical-device measurement or export check has been performed.
- Android emulator instrumentation has not passed in this workspace yet: earlier runs skipped because KVM was unavailable, and run `39262430899` failed while booting the emulator; run `39270709637` also failed emulator boot; current run `39420456732` is in progress. Do not treat AndroidTest source compilation as an executed smoke test.

## Tests actually run

- Portable C++ core tests, sanitizer build/run, strict-warning build, JNI syntax-only check, and `git diff --check` passed in earlier checkpoints.
- Latest portable-core CI run `39251452587` passed.
- Android run `39251452651`: build/lint, AndroidTest source compilation, APK zip alignment, and private prerelease publication passed; emulator JNI instrumentation was skipped because KVM was unavailable.
- SAF project-document source was Android-built in runs `39247694047` and later. Drag/reorder, selected/group relink and Linux/Android fsync were built in `39251452651`; provider and phone behavior remain untested.
- Android run `39270709637` for `7c06312`: APK build/lint, AndroidTest Kotlin source compilation (including new frame-rounding/gap-compaction cases), 16 KB zip alignment and private prerelease publication passed. Emulator JNI instrumentation failed on boot timeout; no codec sample export has run. Portable `make test` and `git diff --check` pass. GitHub Actions artifact storage quota is full, so workflow artifacts may not upload; the APK release asset was published separately.

- Android run `39420456732` for `2fc8883`: APK build/lint, AndroidTest Kotlin compilation, 16 KB alignment and phone-test release publication passed. Emulator instrumentation is still running. Portable CI `39420456739` passed; local `make test` and `git diff --check` passed. No physical-device export verification has run.

## Next steps

1. Check emulator instrumentation run `39420456732`; prior boot timeout `39262430899` is an environment failure, not an exporter test result.
2. Install APK `phone-test-39420456732` on the Galaxy F23 and test one clip, three same-source clips, two/three compatible sources, incompatible-source rejection, and a gapped timeline with confirmation; verify Gallery playback, audio continuity, cancellation and failure cleanup.
3. Build the general decoder/compositor/re-encoder graph for arbitrary frame cuts, multiple media sources, gaps and cross-track audio. The remux subset does not satisfy this acceptance gate.
4. Continue multitrack scheduling, provider-safe atomic replacement, power-loss fault testing, and lifecycle/device validation.

## Follow-up: zero-byte exports and automatic Gallery publication

User screenshots show multiple 0 B SAF documents. The document picker creates these before remux validation, so their presence does not establish that muxing succeeded. Android 10+ now bypasses the export document picker: validate the app-cache MP4 first, then insert a hidden `IS_PENDING` MediaStore video under Movies/Owncut, copy/close it, and publish. Copy/cancel/update failure attempts row deletion. Android 8–9 retain SAF with best-effort deletion on failure/cancellation; providers may refuse deletion. Existing old zero-byte files are not removed.

This is a publication fix, not a render pipeline: arbitrary split boundaries and incompatible sources remain unsupported by remux. User requests custom `.ccraw` camera footage support; a format specification, sample and/or writer implementation is needed before decoder design. No RAW support is claimed.

Verification: local `make test` and `git diff --check` passed; Android CI and phone publication tests pending for this change. Earlier Android run 39420456732 built/linted/compiled AndroidTests and published the multi-source APK; do not confuse that APK with this new publication change.

Publication fix verification update: initial Android run `39430675076` failed compilation because `android.annotation.RequiresApi` does not exist; replaced it with platform `TargetApi` (no added dependency). Corrected run `39431256128` for `7873b47` passed APK build/lint, AndroidTest source compilation, 16 KB zip alignment and publication of `phone-test-39431256128`. Emulator instrumentation is still running; Gallery publication, provider failures and cancellation have not been phone-tested. This APK still uses restricted remux and is not a solution for arbitrary split/re-encode or custom RAW.

## Basic render checkpoint (2026-10-21, emulator verified)

Default export now routes through `TimelineRenderExporter` (Media3 1.8.1) instead of
stream-copy. The native timeline snapshot supplies clip order and source trim ranges;
Android decodes/renders/re-encodes H.264 + AAC, source video cadence, 720-high SDR, preserving aspect
ratio. A silent audio track is generated where necessary. Gap removal still needs
confirmation; overlaps/multitrack export remain rejected. Import/play/edit are existing
features; RAW and grading are explicitly deferred until basic acceptance is complete.

New real-media instrumentation covers untouched input, non-keyframe trim, three clips
with different resolutions/aspects and a silent source, duration, output first/last
frames and pre-start cancellation. Synthetic fixture provenance is in androidTest/assets.
Run `39603413359` executed the instrumentation suite successfully, including the
new real-media render cases. Galaxy F23 playback/A/V sync, mid-render cancellation,
Gallery thumbnails and lifecycle still need physical-device verification. APK publication
is gated after emulator instrumentation and `phone-test-39603413359` is published; do not distribute the prior remux APK as this
render checkpoint. Earlier remux-only descriptions above are historical, not the new
selected UI path.

Run `39595474496` (`509df3c`): Android build/lint, AndroidTest compilation and 16 KB
alignment passed; portable CI `39595474834` passed. Emulator boot timed out before
instrumentation ran, so no new render test is claimed as passed and no release APK
was published. Actions artifact quota is still full and run-log download is blocked
in this sandbox. Replaced opaque emulator action with SDK emulator boot plus captured
log/annotation diagnostics and bounded boot checks; subsequent run pending. Also
hardened render worker interruption cleanup and corrected docs: encoded video keeps
source cadence (`EditedMediaItem.setFrameRate` would only apply to images).

Diagnostic run `39598265360` (`b8a81e4`) passed build/lint, test compilation and APK
alignment, but the emulator exited before boot: `Unknown AVD name [owncut]`, with no
`owncut.ini` in the emulator's search directory. CI now explicitly aligns
ANDROID_USER_HOME / ANDROID_EMULATOR_HOME / ANDROID_AVD_HOME, creates the AVD at that
path and writes its descriptor. No render assertions executed and no APK published.

Run `39599071568` (`d5ae07b`) again passed Android build/lint/test compilation and
alignment, but this runner reported KVM unavailable and skipped instrumentation.
No release was published. CI now explicitly chmods an existing KVM device and fails
rather than reporting an apparently green acceptance run when KVM is absent. Added
JUnit XML-to-annotation reporting so real codec assertion failures remain visible
even when artifact storage is full. Basic rendering is implemented but not yet
runtime-verified; acceptance is still open.

Run `39599894456` (`be9479d`): build/lint, AndroidTest compile and alignment passed.
KVM/AVD-path checks passed, but rolling emulator 37.2.12 exited during startup before
any guest boot output or codec assertions. No APK published. Pinned official stable
36.4.9 with its official SHA-256, disabled unused Vulkan and added process exit-code
diagnostics; next CI run pending. This still does not constitute a passed render test.

Run `39600810217` (`3cbbad6`) built/linted/compiled AndroidTests and aligned the APK,
but even the pinned emulator exited with code 1 before guest boot. Codec assertions
still did not run; no release published. Next diagnostics add headless Qt mode,
explicit Linux runtime libraries, verbose/kernel output and the QEMU linker report.
The acceptance gate remains blocked; no completed-rendering/device claim is made.

Run `39601748480` (`ce4df59`) again failed before guest boot (emulator exit 1),
not on render assertions. GitHub's per-step warning annotation limit hid most
verbose emulator lines; diagnostics now emit one multiline annotation rather than
one per line. No APK is being offered while acceptance is unverified.

Root cause established in run `39602614968` (`3686119`): verbose emulator log ends
`Not enough space to create userdata partition. Available: 3977.91 MB ... need
12288.00 MB`. This is infrastructure, not a render assertion. CI now frees unrelated
preinstalled toolchains on the ephemeral runner and explicitly sizes the AVD userdata
partition to 2 GiB. No APK was published; real render assertions remain pending.

## Phone-confirmed basic render checkpoint (2026-10-21)

User reports successful import of about 5–6 videos, split/edit, removal of empty
timeline ranges, rendering and playback of the 720p result using the latest supplied
APK. This is a successful physical-phone user smoke test, not an independent sync
or performance measurement. Roadmap hardening, advanced tools, grading and RAW
remain incomplete. No new feature APK is produced by this documentation checkpoint.

Hardening CI `39619055951` (`e6dc029`): build/lint, test compilation and alignment
passed; emulator executed the expanded suite but two regressions failed, so no APK
was published. Last-import undo exposed that native import bypassed command history;
added C++ AddClipCommand and JNI routing, with host undo/redo/split and failed-command
history tests. Validator fixture exposed negative AAC pre-roll PTS being mistaken for
EOF; loops now use sampleTrackIndex for EOS. Existing new tests remain intact.

## Timeline interaction checkpoint — verified emulator batch (2026-10-22)

User reports the basic-hardening APK works correctly on their phone, with some
unspecified remaining issues. This requested batch adds an original red timeline
playhead, HH:MM:SS:FF ruler/time label, unified lane scrolling, tap-to-seek, marker-head
scrubbing, follow toggle/manual browse, proportional short clips/adaptive long scale,
source/sequence time separation and Undo anchor preservation. Native C++ owns point
lookup, exclusive clip boundaries and gap/overlap validation. Android preview now
requests closest-frame seeks and waits for initial seek completion before playback.
No project schema/output-preset/new dependency or advanced-tool/RAW claim is added.

See DECISIONS/0008 for research, clock/conversion/interaction details and test scope.
Host `make test` and `git diff --check` passed. Final code `8f5df51` passed
portable CI `39728248775` and Android CI `39728248796` (job `119657088154`):
APK build/lint, AndroidTest compilation, 16 KB alignment and the full Android 35
x86_64 emulator suite, including the new Canvas/touch/JNI/real-MediaPlayer seek,
playback advancement, split/Undo and non-selected clip move/source checks. Existing
render, publication, project-I/O and lifecycle tests also passed.
Phone-test prerelease: `phone-test-39728248796`, target
`8f5df51622fec4bd29542921875b330905c475b9`, APK 6,834,920 bytes.
This is emulator evidence, not a new physical-phone validation report.
Device checks still needed: red-marker smoothness/latency, fast repeated seeks, long
clip/zoomed timeline ergonomics, TalkBack/large fonts, source codecs and exact A/V sync.
The prior export gap-confirmation and single-track render limitations remain.

Timeline first full run `39727045607` (`aa57e0d`) passed Android build/lint,
AndroidTest compilation, 16 KB alignment and the expanded emulator suite, including
real preview seek/clock advancement, split/Undo anchor, JNI/native mapping and red
Canvas/ruler/scrub/accessibility actions. Portable CI `39727045626` passed. No phone
validation of the new playhead yet. The automatically published first checkpoint is
not being offered as the final batch while review fixes remain.

Final review source adds scrub/seek stale-tick guards, one pause request per scrub,
source-slider availability/reset, seek-after-end callback reuse, decoder-error seek
state recovery, delayed-surface metadata guards, visible/accessibility hover/focus
handling and reveal-on-keyboard/accessible seek. Moving a non-selected clip now loads
that clip's source instead of leaving the old preview paired with the new selection;
the real-player regression is extended to cover this. Final CI rerun passed as
recorded above; no further implementation changes after `8f5df51`.


## Project-workspace / node architecture baseline (2026-10-22)

The user reports the playhead APK works well on their phone; this is user smoke
evidence, not an independent sync/performance benchmark. [Advanced architecture v1](ADVANCED_ARCHITECTURE.md)
and ADR 0009 now define the canonical forward design; earlier checkpoint descriptions
above are historical. The baseline distinguishes timeline editorial time, typed node
processing, contextual workspace UI, managed persistence and future shared evaluation.

This implementation adds a launcher project library (create/name/import/list/open),
per-project native save/recovery, non-destructive legacy workspace discovery, managed
checkpoint on Projects/Back, retained workspace pages and Edit/Media/Deliver panels.
Flow is a read-only explanation of the current separate preview/export routes. Native
`engine/graph` validates a bounded typed output DAG but has no renderer, JNI or file
schema integration. No advanced grading/audio/RAW/compositor or output-preset claim.

Host tests and Android verification for this batch are recorded in the final evidence
entry below when executed. Physical-phone verification of this new navigation is pending.
Test on phone: create two projects, import/edit/back/reopen isolation, external Save As,
legacy recovery, large fonts/rotation, media relink, render/Gallery, and Back during I/O.


Architecture batch `c1bc69b`: `make test`, strict-warning ASan/UBSan host execution,
and portable CMake/CTest run `39746688048` passed. Local CMake was unavailable (not
claimed run); the CI portable job did run configure/build/CTest. Android run
`39746688501` passed build/lint/alignment but correctly stopped publication on the
new malformed-catalog test: its bad-entry fixture was outside `files/projects`,
so it could not be discovered. Corrected the fixture path without removing the
assertion, expanded it to malformed JSON and oversized metadata, and retained
valid-card count and no-deletion assertions. The emulator annotations reported no
other test failure. Added create-time library-budget guard and launcher native-load
error reporting. Full rerun evidence follows below; no APK from the failed run is offered.


### Executed architecture-batch evidence

Final implementation `f652c381316d209eb6be2bb5b736c89ede802e12` passed Android
run `39748116540` / job `119721585167`: APK build/lint, AndroidTest compilation,
16 KB alignment, KVM and full Android 35 x86_64 instrumentation. New catalog tests
cover isolated documents, names/path validation, non-destructive/idempotent legacy
migration, malformed/oversized metadata with valid cards preserved, launcher routing,
managed checkpoint/reopen and retained workspace page without replacing the viewer.
Existing playhead/JNI/lifecycle/project-I/O/render/publication regressions also passed.
Portable CMake/build/CTest run `39748116580` passed. Local `make test` and a strict-warning
ASan/UBSan execution of the unchanged native engine sources passed. Local CMake was
not installed; do not confuse CI execution with a local run.

Verified published prerelease `phone-test-39748116540` targets the tested source;
APK `app-debug.apk` is 6,867,764 bytes and checksum asset is uploaded. Actions' optional
report artifact upload still exceeded storage quota; step outcomes/release metadata
were checked, but downloadable XML/lint reports were not independently inspected.
This is emulator/host evidence; physical-phone validation of the new library/navigation
is pending. The user's latest successful phone report refers to the earlier playhead
APK, not this architecture batch. Later documentation-only changes do not alter APK code.


## Studio UI / Bengali-English checkpoint (2026-10-22)

User reports the project-workspace APK works well on their phone. This batch adds
an original slate/blue studio theme, card-based library, icon-only tool/navigation
actions with localized tooltips/accessibility, timeline lane/grid/clip polish, and
first-run English/Bengali selection persisted independently of project data. Home
Settings can change language. 256 default/Bengali resource pairs cover app-authored
menus, dialogs, statuses, export/recovery/errors; user names/media paths and native
diagnostics remain untouched. ADR 0010 records scope and platform references.

No new dependency, project schema, editing semantics or render preset. Current Flow
is still read-only. Host `make test`, resource/format/reference/contrast checks and
`git diff --check` passed; Android execution passed as recorded below.
This new visual design has not been visually inspected on a physical phone. Large
fonts, icon discovery, TalkBack, portrait/landscape and both-language provider flows
need device validation; do not claim host tests prove those.


### Studio UI batch — executed evidence

Final UI source `1e701d4b08bfcc71811fe54865101ce64db8098c`: Android run
`39764813788`, job `119777525804`, passed resource gate, APK build/lint,
AndroidTest compilation, alignment and full Android 35 x86_64 emulator regression.
New tests passed: mandatory first-run choice, Bengali context after recreation,
real Settings dialog selection back to English, preference retention, both-language
editor icon semantics/tooltips/minimum targets, icon bitmap unchanged by semantic
label length, and page switching without native timeline mutation. Existing project,
playhead, JNI, lifecycle, real-media render and publication regressions passed too.
Portable run `39764813603` passed resource gate, CMake configure/build and CTest.
Local `make test`, Python resource/reference/placeholder/contrast gate (256 pairs)
and diff check passed. No physical-phone visual/TalkBack/ergonomic validation yet.

Prerelease `phone-test-39764813788` targets that exact source; APK 7,018,288 bytes
and SHA-256 asset were verified as uploaded via release metadata. Optional Actions
report upload still exceeded storage quota: no independently downloaded XML/lint
report or full-screen screenshot review is claimed. Explicit CI step outcomes were
checked. Documentation-only follow-up does not change the tested APK implementation.


## Quiet editor / theme checkpoint (2026-10-22)

User phone screenshots show the studio-icon build works but still looks cluttered.
ADR 0011 records screenshot-driven hierarchy changes and official color-role research.
A fixed portrait editor prioritizes fitted viewer, transport, timeline and one focused
edit row; metadata/source seek, help and secondary/project tools are contextual.
Small-height/large-font windows retain a scroll fallback. Three persisted role-based
themes (Graphite, Midnight, Ember) share palette JSON and contrast tests. Home Settings
selects language or Appearance. Existing processing/render behavior is unchanged; Flow
is read-only. Quiet status retains important-failure/recovery notifications.

Resource/three-palette contrast checks and host tests are run below; Android layout/
theme/full regression and actual-phone aesthetic approval are separate gates. No new
dependency, proprietary assets, project migration, grade or node renderer added.


### Quiet editor / themes — verified execution

Code `cb5bfa7cc476b435f3fa6c35b68bcec0302b5a7e` passed Android run
`39777165014` / job `119818925802`: bilingual/three-theme contrast gate, build/lint,
AndroidTest compilation, APK alignment, and full Android 35 x86_64 emulator suite.
New tests verify quiet default Edit (no metadata/source slider/status/log toolbar),
one visible Play/Import, contextual Media/Tools, same viewer/timeline instances,
three persisted/recreated themes, and important failure notification deduplication.
Existing language/icon, playhead/real seek, history/lifecycle, project/library, render
and publication regression tests passed. Portable CMake/build/CTest run `39777165246`
passed. Local `make test`, 261-pair resource/contrast gate and diff check passed.

Verified prerelease `phone-test-39777165014` targets that exact source; uploaded APK
7,021,315 bytes plus SHA-256 asset. Optional Actions report upload hit storage quota;
step outcomes and release metadata were checked, not independently downloaded XML
or full-screen screenshots. Actual aesthetic approval, TalkBack, user font overrides,
short-window/large-font scrolling and phone codecs remain phone-validation tasks.
No claim that automated layout checks certify professional appearance.


## Phase B storage and install-over delivery checkpoint (2026-10-22)

User accepts quiet UI and requests planned substantive work, progress percentages and
full APK updates over the existing app. ADR 0012 and UPDATE_APKS define the delivery
contract and old-key limitation. New managed store owns a cooperative writer lease,
retained across rotation, checks bounded file fingerprints before native checkpoint,
validates recovery before replacing state, and guards catalog repair with metadata
archives. External Save As reports managed-primary conflict separately. Native edit
math/project schema unchanged; full coordinator/journal and node evaluator remain future.

CI now tests N−1→N install-over with real native project and actual app preferences,
and publishes only when durable signing + pinned certificate configuration is present.
Legacy random-debug-key compatibility is not promised. GitHub secret management
returned 403; owner-side setup is required, never passwords or keys in chat.

Readiness ledger v1 is a weighted scope estimate: baseline 25% credited, 75% remaining.
New managed storage 3 points remains pending Android gate; signing delivery is blocked,
not credited. Local core/resource, 7 mocked signer/manifest/reference-verifier scenarios and
3 emulator-reset refusal tests passed (metadata scenarios also with Python -O).
At source 8a6aab4, Android 39796552264/job119885073164 passed build/lint/alignment
and the full Android 35 x86_64 suite, but the separate install-over gate failed.
Its initial annotations were truncated by GitHub; diagnosis is not resolved.
Source a1bb412 Android 39799182223 failed before job startup: GitHub reports failed
account payment or spending-limit exhaustion. Latest diagnostic/reference-signer
and CI-only-emulator guard changes are host/syntax tested, not emulator verified.
No new APK was published; stable signing is not configured, and first-patch signer
must also match approved phone-test-39777165014. Do not uninstall/clear user data.


### Native session coordinator checkpoint — 2026-10-22

Phase B now extracts native project/history ownership into C++20 SessionCoordinator
and routes JNI operations through it. Revision-checked 256-entry pages, failure
rollback, explicit save-copy/draft-restore and portable concurrency/recovery tests
are included. See ADR 0013 for contracts and limits. Host core/session tests, strict
CMake/CTest, ASan+UBSan and host JNI-header syntax checks passed. New Android bridge
tests are added but unrun; Activity orchestration and durable journal remain pending.
No graph evaluation, UI-memory virtualization, Android ABI/device verification or
install-over success is claimed. Readiness stays 25% credited / 75% remaining.
APK publication remains gated by UPDATE_APKS; earlier delivery blockers are not fixed
by this native refactor.

## ADR0037 preview output-format sequencing (2026-11-03)

User again reports no graded live frame/Play; screenshot is REFERENCE ONLY. Installed
build identity is unconfirmed because supplied exception lacks ADR0036 diagnostics.
Preview validation now follows Media3's buffer-associated output-format event, rather
than polling potentially newer asynchronous codec state for each older buffer. Native
validation still runs before every render; codec release clears the bound descriptor and
invalid/missing/changed/malformed formats remain terminal. Details adds version/code/source
revision/SDK and explicit bilingual Copy report. No telemetry, guessed geometry, source/HDR
or export relaxation. Real Kotlin/JNI sequence regressions and344 bilingual/3theme/17label
checks PASS; Android/phone pending. No measured phone root cause or10-bit output proof.
Dependencies unchanged; domain C++ and narrow JNI retained. Readiness25%/75%.

## Original implementation / large-batch execution (ADR0038)

User confirms live video preview works well on their phone; export still fails. Work now
follows [the retained Bengali batch plan](plans/OWN_IMPLEMENTATION_BATCH_PLAN_BN.md):
export reliability → shared preview/export grade → primaries → curves/LUT → scopes →
color management/advanced tools → lifecycle/editing → paid-release hardening. No Graden
code/assets or GPL integration. Android/Media3 licenses still apply; no dependency added.
C++ domain and narrow JNI retained; no grading sliders. Agent owns routine implementation
decisions; user input only for consequential scope/license/data risk or essential device evidence.

Audit confirms makePlan/composition reject active grades in shipping export; candidate is
not wired to normal export. Guards remain: no silent ungraded substitute. First batch adds
preflight and bounded selectable/copyable failure reports for preparation/render/gallery/
document-copy, version/revision and clip/grade/preset context. Explicit clipboard only;
no telemetry. Nested error messages may contain platform paths. Existing cancellation/
cleanup and gap-consent remain. Local native6 / actual pure Kotlin report tests / Python27 /
345 bilingual3themes17labels PASS; Android and phone export pending.25%/75% unchanged.

### ADR0038 first-batch CI evidence

Source a82d563a669a987807ff9b59e1bc633d9a7f28a7: Android42772350310 and Portable42772350391
PASS. Assembly/lint/device-test source compilation/alignment verified; instrumentation,
emulator and phone export NOT executed. Local native6/pure Kotlin reports/Python27 and
345 bilingual resources PASS. No public fresh-install APK for this diagnostics checkpoint.
Graded shipping export remains blocked. See docs/plans/OWN_IMPLEMENTATION_BATCH_PLAN_BN.md
for own-code execution plan and remaining adapter/output acceptance.25%/75% unchanged.

## ADR0039 — Parallel ownership / raw export capability

Three-agent plan: docs/plans/THREE_AGENT_WORK_PLAN_BN.md (A Android/export/integration,
B new native curves, C independent QA). Workers not started here; independent workspaces/
assigned branches, restricted file ownership, PR/patch review before integration. No new
dependency/license change. Optional RawVideoOutputFormatProvider now feeds current-buffer
raw crop/color into native validation in GuardedCodec. Missing/malformed/provider failure
never falls back to lossy Format; non-provider backend keeps strict behavior. Synthetic
regressions added; actual raw-preserving MediaCodec backend still unimplemented, shipping
graded export blocked. User-confirmed live preview retained.25%/75%, no new phone proof.

### ADR0039 checkpoint evidence

Source9fcfd13b22a70291a1c31ec5634abb5777881b18 pushed. Native6/Python27/resources345
(3themes/17labels) and whitespace PASS. New raw-provider synthetic Android regression
source has NOT been compiled/executed. No automatic run/check observed for this source;
manual Android workflow dispatch returned HTTP403 integration permission denied. Prior
source CI is not proof for this change. No APK/export success/device claim. Three-agent
plan includes exact baseline, per-file ownership and B/C prompts; workers not started.

## ADR0040 — Original surface decoder candidate backend

Own synchronous SurfaceVideoDecoder implements public Media3 Codec plus raw-current-buffer
evidence, with pure DecoderBufferLease epoch/EOS/terminal state. Candidate configure now
selects this backend; default audio/plain shipping export unchanged. API29+ lossless surface
backpressure, no raw evidence polling while held, native inclusive crop normalization and
strict native color/geometry gate. Input ownership, bounded event polling, checked timestamps,
EOS completion and idempotent release implemented. No GPL/dependency/shipping guard change.
Local actual pure Kotlin10000-epoch lease tests PASS; Android real decoder test source added
(not executed here). Device/GPU/export parity and unsupported device quirks remain unverified;
full roadmap not complete. Readiness25%/75%. See ADR0040 for scope/limitations.

## ADR0041 — Explicit experimental graded export route

Active-grade shipping refusal now offers a separate Gallery-only experimental action on
API29+, followed by bilingual quality/risk confirmation. Default shipping guard unchanged;
only explicit consent chooses candidate timing/real guarded rendering. Gap consent, worker
cancellation, mux verification and Gallery cleanup retained. Candidate encoder fallback OFF.
720p H.264/AAC SDR test preset, no4K/10bit/parity promise; export uses saved clip grades.
Actual pure Kotlin route-policy tests pass; Android/phone acceptance tracked separately.
This supersedes candidate test-only reachability, not production readiness.25%/75%.

## ADR0042 — Saved grade main viewer and export entry

User screenshot/report: color live works, main viewer ungraded after Apply, viewer duplicate/
cut image, known-tag Input warning and export refusal toast. MainGradePreview now bridges
saved grade to strict guarded live rendering; transport/selection/history/lifecycle wiring
added without timeline model/view edits. Main source player paused/hidden, no ungraded success
fallback. Editor closes main-grade decoder and restores saved grade after editor cleanup.
Reference bitmap removed during live handoff; black clipped viewport/nonopaque texture.
Input UI offers interpretation only for missing interpretable tags. Duplicate export launcher
preflight removed so Details/consented candidate is reachable; shipping guards retained.
New policy and static wiring regressions; actual phone/GPU behavior pending. No APK publication
unless explicitly requested by user. No dependency/schema/JNI/license change.25%/75%.

### ADR0042 final source/CI checkpoint

Source `36bff99d963de7a70636ee76dfd28f94c8359ad8`: Android42784818539 and Portable42784818966
PASS. Android assembly/lint/instrumentation-source compilation/alignment passed; release
publication skipped as requested. Local native6, actual production pure Kotlin Input-policy/
existing transport suites, Python30 (including3 source-wiring tests),351 bilingual/3themes/
17labels and diff checks PASS. Static wiring is not UI proof. No device/emulator execution;
Apply/main playback/seek/cuts/reset/history, viewer ghosting and rendered export output
remain phone-unverified. New dialog cleanup UI source compiled but NOT executed. No new
APK handoff/publication.25%/75% unchanged.

## Integration of arena/97dcdd15-new-cc into arena/6e511b63-new-cc

Three-way merge with base `ea5f7af` (closest common ancestor; 97dcdd15 is a snapshot). Taken from
97dcdd15 only: new editor/timeline/jog/reframe/stabilization/audio-FX/voiceover files and their JNI,
and the textual merge of MainActivity, TimelineRenderExporter, CMakeLists and both strings files
(0 textual conflicts). Kept from this branch: FFmpeg/kvazaar software HEVC, FfmpegRemux, Hevc10Export,
ExportRoutePolicy HEVC additions, build scripts, CI cache key and EXPORT_CONTAINERS.md.

Run locally on the merged tree: `make test` PASS; `tests/check_ui_resources.py` PASS (510 bilingual strings);
`python3 -m unittest discover -s tests -p 'test_*.py'` PASS (30 tests); CMake build and ctest 12/12 PASS;
Kotlin host tests (`tests/run_host_kotlin.py`) PASS.
NOT run locally: Android Gradle assemble/lint/compile (no Android SDK here); see the CI run for the merged commit.
Phone/emulator behaviour of the new 97dcdd15 features and the merged export flow is unverified.

## Colour pipeline step 2 — FP32 reference and Rec.709 parity oracle (CPU host only)

Scope: `engine/color/src/color_fp32.cpp` and `include/editor/color_fp32.hpp` (RgbaF32 stages, Rec.709 transfer,
exposure, display-only clamp, binary16 negative control); `tests/unit/color_fp32_tests.cpp`; CMake and Makefile wiring;
`ColorFrameBuffers.renderRec709Exposure` (Kotlin oracle, fails closed on non-exposure grade fields);
`GradedExportParityTest.kt` now compares against that Rec.709 oracle instead of the sRGB native render.

Found while testing: the BT.709 OETF has a gap. The power branch maps L=0.018 to encoded 0.0812479, above the
linear-segment end 0.081, so the round trip is exact only on the linear side (L -> encoded -> L).

Run locally on this commit:
- g++ 12.2, `-std=c++20 -Wall -Wextra -Wpedantic -Werror`: `color_fp32_tests` PASS.
- CMake 4.4.5 (PyPI) configure and build of `owncut_color_fp32_tests`, `owncut_color_tests`, `owncut_color_gpu_tests`: PASS; full `ctest` 13/13 PASS.
- `make test` PASS; `tests/check_ui_resources.py` PASS (510 strings); `python3 -m unittest discover -s tests` PASS.
- `tests/run_host_kotlin.py` (Kotlin 2.3.21 from npm, JDK from PyPI) PASS, including new `tests/kotlin/Rec709OracleTest.kt`.

NOT run here: Vulkan GPU path (no Vulkan runtime, no glslc/glslangValidator, no Android SDK/NDK); the GPU still writes
8-bit output; Android Gradle compile/lint and androidTest `GradedExportParityTest` (needs a device or emulator);
JNI host tests. Device and GPU results are unverified and user-owned (ADR 0014).

## Colour pipeline step 2 — Vulkan FP32 exposure compute (host build, device run pending CI)

Scope: `engine/color/shaders/exposure_fp32.comp` (GLSL compute, Rec.709 decode, exposure, encode, RGBA32F storage
image, no clamp); `scripts/build_color_shaders.py` (glslang to SPIR-V, Vulkan 1.0 target, SHA-256 of source embedded;
`--check` fails when the source changed without regenerating); `engine/color/shaders/generated/exposure_fp32_spv.inc`;
`engine/color/include/editor/color_vulkan.hpp` and `engine/color/src/color_vulkan.cpp` (`ExposureCompute`: RGBA8 in,
RGBA32F out, throws `NoVulkanDevice` when no compute device with RGBA32F storage and transfer support exists);
`tests/unit/color_vulkan_tests.cpp` (device result vs FP32 CPU reference, tolerance 1e-4, above-1.0 survival,
identity at 0 stops, fail-closed input validation; exit 77 = skipped, no device).
CMake builds the wrapper and test only when `find_package(Vulkan)` succeeds. CI `host-tests` now installs
`libvulkan-dev` and `mesa-vulkan-drivers` (lavapipe software driver), so the device test executes there.

Run locally on this commit (sandbox, no GPU driver):
- glslang 16.3.0 built from source at tag vulkan-sdk-1.4.350.1: shader compiles to SPIR-V with no errors.
- `build_color_shaders.py --check`: PASS.
- Vulkan-Headers and Vulkan-Loader 1.4.350.1 built from source; wrapper and test compile and link with `-Wall -Wextra -Wpedantic`
  (`-Wno-missing-field-initializers` only; Vulkan `{STRUCTURE_TYPE}` idiom).
- Test run: instance returns VK_ERROR_INCOMPATIBLE_DRIVER (no ICD), test exits 77 (skipped). This is NOT a GPU result.
- Full CMake build and `ctest`: 14 passed, 1 skipped (`owncut_color_vulkan_tests`).
- `scripts/progress.py` PASS.

NOT run here: any Vulkan device execution (no driver in the sandbox; apt and Mesa sources not reachable). The device
result comes only from CI lavapipe on the next run. Not wired into the Android preview or export path yet. The GPU
output on phones is unverified. Phone testing is user-owned (ADR 0014).
Known limits: one buffer and image allocation per `render()` call (correctness reference, not a performance path).

## Bit-depth export step 1 — 32-bit float EXR writer (host verified)

User decision (this session): preview stays on the Media3 GL path; Vulkan is used for export only; export uses an FP32
frame loop for every bit depth; 32-bit output is a float EXR image sequence, and 16-bit is a lossless FFV1 MKV video.

Done in this step: `app/src/main/java/com/owncut/app/ExrFloatWriter.kt`, an uncompressed OpenEXR scanline writer
(float32 RGBA, channels A,B,G,R, INCREASING_Y, no clamping). Test: `tests/kotlin/ExrFloatWriterTest.kt`, run by
`tests/run_host_kotlin.py`.

Verified locally: the file was read by an independent reader (OpenEXR 3.x Python wheel). Channels A,B,G,R, compression
NO_COMPRESSION, data window (0,0)-(4,2). A 5x3 image with values from -1.0 to 2.0 matched exactly (max error 0.0).

NOT done yet: FFV1 16-bit encoder (the app FFmpeg build has no ffv1 encoder; needs a config change and a JNI encode
path), the Vulkan call inside the export loop, the source frame decode loop for export, and the bit-depth selector UI.
Export is unchanged in this step, so no user-facing behaviour changed.

## Bit-depth export step 1 — 16-bit FFV1 MKV path (native writer, host verified)

Changes: `scripts/build_ffmpeg_android.sh` adds `ffv1` to `--enable-encoder` (this changes the FFmpeg cache key, so CI
rebuilds FFmpeg). `engine/color/src/color_output.cpp` converts FP32 to RGBA64 (clamp to [0,1], nearest 1/65535).
`platform/android/jni/ffv1_writer_jni.cpp` is the native FFmpeg FFV1 writer (MKV, RGBA64LE), built only in the FFmpeg
block of CMake. `app/src/main/java/com/owncut/app/Ffv1Writer.kt` is the Kotlin wrapper (errors throw
IllegalStateException). Writer code: a half-built object frees its FFmpeg objects in the constructor.

Verified locally:
- `color_fp32_tests` now includes 16-bit clamp/round/reject checks: PASS, also with `-Wconversion -Wsign-conversion -Werror`.
- Native writer, host check `tests/native/run_ffv1_host_check.py`: compiled with a minimal host FFmpeg 8.1.3 (FFV1 +
  Matroska only, `--disable-x86asm`, no nasm here). 3 frames 64x48 with values -0.5..1.5 were written by the real
  `Ffv1Writer`, decoded by FFmpeg as rgba64le, and compared with an independent NumPy computation: PASS, all 36,864
  samples identical.
- JNI file syntax-checked against FFmpeg 8.1.3 headers and the JDK `jni.h`: PASS (`-Wall -Wextra -Wpedantic`).
- `Ffv1Writer.kt` compiled with Kotlin 2.3.21 `-Werror`: PASS.
- CMake host build and `ctest` (13 tests, Vulkan test not configured on this run): PASS. `make test` PASS.
- `check_ui_resources.py`, Python unit tests, `progress.py`, `build_color_shaders.py --check`: PASS.

NOT run here: the Android NDK build of `ffv1_writer_jni.cpp` and the Android FFmpeg with ffv1 (CI), and any phone
run. Known limit of this format: 16-bit integer output cannot hold values above display white, so they clamp (32-bit EXR
keeps them).

## Bit-depth export step 2 — FP32 frame loop, CPU fallback, bit-depth policy (host verified only)

Changes:
- `platform/android/jni/fp32_render_jni.cpp` + `app/.../ExposureRenderer.kt`: FP32 Rec.709 exposure. Uses the Vulkan
  compute path (`color_vulkan.cpp`) when the phone has a device, otherwise the CPU FP32 reference (`fp32::rec709_exposure`).
  Both produce the same float layout, so every phone can export; only speed depends on hardware. `owncut_android` links
  the NDK `vulkan` library.
- `app/.../Fp32FrameLoop.kt`: one FP32 frame loop for all bit depths (decode RGBA8 → FP32 exposure → sink), with
  cancellation, progress, size and range checks. `OutputBitDepth` (8/10/16/32), `OutputBitDepthPolicy`,
  `ExrSequenceSink` (32-bit, one float EXR per frame). `app/.../Ffv1FrameSink.kt` is the 16-bit FFV1 MKV sink.
- `app/.../ExportRoutePolicy.kt`: `ExportBitDepthRoute.of` gives TRANSFORMER for 8/10-bit and FP32_LOOP for 16/32-bit,
  and refuses mismatched containers (16-bit only in MKV, 32-bit only as EXR, 8/10-bit never EXR).
- `TimelineRenderExporter.exportComposition`: refuses 16/32-bit with a bilingual message before any output file is
  created (`export_fp32_frame_source_pending`). No caller passes a bit depth yet, so 8-bit export is unchanged.

Verified locally:
- `tests/kotlin/Fp32FrameLoopTest.kt` via `tests/run_host_kotlin.py` (pinned Kotlin 2.3.21, `-Werror`): PASS. Covers the
  bit-depth and container matrix, route decisions, in-order frames, FP32 exposure (values above 1.0 and negatives kept),
  cancellation, rejected bad input, and the EXR sequence written to disk. The full runner rc=0.
- `fp32_render_jni.cpp` syntax-checked with `g++ -std=c++20 -Wall -Wextra -Wpedantic`: PASS.
- `Ffv1Writer.kt`, `Ffv1FrameSink.kt`, `Fp32FrameLoop.kt`, `ExrFloatWriter.kt`, `ExposureRenderer.kt` type-checked with
  Kotlin 2.3.21 `-Werror`: PASS (compile only, not run).
- CMake host build and `ctest` 13/13: PASS. `make test`: PASS. `check_ui_resources.py` (511 bilingual strings): PASS.
  Python unit tests, `progress.py`, `build_color_shaders.py --check`: PASS.

NOT done / NOT run:
- No decode source for the FP32 loop. The export still lacks a frame decoder (MediaCodec) that feeds RGBA8 frames with
  speed ramps, transforms and text burn, so 16/32-bit export is refused, not produced.
- No bit-depth selector in the UI yet.
- Vulkan device path: not run here (no ICD, `VkResult -9`, test exits 77). The Vulkan result is not a GPU result.
- Android NDK build of `fp32_render_jni.cpp` and `owncut_android` (CI only). No phone run.

## Bit-depth export step 3 — frame decoder, bit-depth choice, 16/32-bit export (video only)

What is in the export list now: `MKV · FFV1 16-bit` (`mkv:ffv1`) and `ZIP · float EXR 32-bit` (`zip:exr`). They use the
FP32 frame loop. 8-bit and 10-bit formats are unchanged.

Pipeline (plain timelines only):
- `SourceFrameDecoder.kt`: MediaExtractor + hardware MediaCodec decode into an ImageReader (YUV_420_888). No GL.
  Frames in [sourceIn, sourceOut) are delivered in presentation order. A stall of 60 s fails the export.
- `engine/color/src/yuv_convert.cpp` (+ JNI in `fp32_render_jni.cpp`, `YuvFrameConverter.kt`): BT.709 YUV 4:2:0 to RGBA8,
  limited or full range, any plane stride, clockwise rotation (phone rotation metadata).
- `Fp32FrameLoop.kt` (push model): RGBA8 → FP32 exposure (`ExposureRenderer`: Vulkan when present, otherwise the CPU
  reference) → sink. 16-bit: `Ffv1FrameSink`. 32-bit: `ExrZipSink` (one float EXR per frame in a zip).
- `TimelineFp32Exporter.kt`: probes every clip first and refuses before any output: grades, audio, rich features
  (overlays, subtitles, transforms, speed, extra tracks, custom size), non-SDR-Rec.709 sources, missing frame rate,
  mixed sizes or frame rates, odd sizes, gallery destination. Checks the zip entry count after writing.
- `MainActivity.kt`: the FP32 branch is used only for the two new formats; the temporary file ends in `.mkv`/`.zip`; the MP4
  remux step is skipped for them.

Verified locally:
- `make test`: PASS, includes `yuv_convert_tests` (BT.709 limited/full, red reference, padded and interleaved planes,
  all four rotations against an independent inverse mapping, and refusals).
- CMake host build (Ninja, Debug, `OWNCUT_BUILD_TESTS=ON`) and `ctest`: 14/14 PASS.
- `tests/run_host_kotlin.py` with Kotlin 2.3.21 and JDK 25 (jdk4py): rc=0. `Fp32FrameLoopTest` covers bit-depth and
  container rules, the new format ids, route decisions, in-order frames, FP32 exposure (no clamp), cancel, bad input,
  and the EXR zip (entry names and EXR magic read back with `ZipInputStream`).
- `fp32_render_jni.cpp` syntax-checked with `-Wall -Wextra -Wpedantic`: PASS.
- `Ffv1Writer.kt`, `Ffv1FrameSink.kt`, `Fp32FrameLoop.kt`, `ExrFloatWriter.kt`, `ExportRoutePolicy.kt`: Kotlin `-Werror`: PASS.
- `check_ui_resources.py`: 522 bilingual strings, parity PASS.

NOT verified here (the Android SDK is not in the sandbox):
- Compile of `SourceFrameDecoder.kt`, `YuvFrameConverter.kt`, `TimelineFp32Exporter.kt`, `MainActivity.kt` and the NDK build
  of the JNI file. CI is the only compile check for these.
- Any real decode, Vulkan device result, or phone run. The 16/32-bit output has never been produced on a device.

Known limits (fail closed, not silent):
- (Superseded by step 4 below: grades and audio are now handled. The text above describes step 3 only.)
- Frame rate is an integer from the source (`KEY_FRAME_RATE`). For 29.97 sources the timebase is approximate.
- Speed: CPU decode and conversion, then a per-frame copy into the renderer. Long clips are slow; phones with
  faster decoders finish sooner.
- 16-bit output clamps values above display white. 32-bit keeps them.

## Bit-depth export step 4 — audio, grade in the FP32 loop, fewer copies (host verified; Android build and device not run)

Scope of this step, in the order requested: (1) audio in the 16/32-bit export, (2) the colour grade inside the FP32 loop,
(3) fewer per-frame copies. 8-bit and 10-bit paths are unchanged.

What changed:
- Audio (1): AAC access units are copied from the source (`AacTrackSource.kt`, MediaExtractor, no decode, no re-encode),
  stamped on the output timeline (clip offset = frames already written × 1e6 / fps, plus the time inside the clip).
  - 16-bit MKV: `platform/android/jni/ffv1_writer_jni.cpp` adds an AAC stream (extradata = AudioSpecificConfig) and
    `write_audio` (microsecond pts, rescaled to the stream time base). Audio for a clip is written before its frames.
  - 32-bit zip: packets go to an ADTS spool (`AdtsHeader.kt`, pure Kotlin) and are added last as `audio.aac`.
    The zip entry count is checked: frames, plus one when audio packets were written.
  - Refused before any output: non-AAC audio; clips whose audio config differs or where only some clips have audio;
    for 32-bit, an AAC profile or sample rate that ADTS cannot carry (for example HE-AAC).
- Grade (2): `Rec709Grader` (`engine/color/src/color_fp32.cpp`) applies the same grade arithmetic as `Pipeline::linear`
  between Rec.709 transfer functions, in FP32 storage, with no clamp. `GradeEngine.kt` / `grade_fp32_jni.cpp` pass the 17
  grade parameters per clip. Identity grades copy the encoded values exactly. Graded clips are no longer refused.
  The export now runs the CPU grade, not the Vulkan compute path; the Vulkan grade shader has not been extended yet.
- Copies (3): the decoder hands its direct RGBA8 buffer to the loop (no per-frame ByteArray); the grade writes into a
  direct FloatBuffer; the FFV1 writer quantises straight from that buffer (`to_rgba16_interleaved`, no vector per frame);
  the EXR sink reuses one float array. Still one copy from the YUV converter to RGBA8 and one quantise in the writer.
- Lint: Android CI on `b4d4341` failed in `:app:lintDebug` with four Media3 opt-in usages (no file paths in the
  annotations). Commit `753eb09` added a class-level `@UnstableApi` to `TimelineFp32Exporter.kt`, and its Android CI passed
  (run `44730175942`). This step uses a file-level `androidx.annotation.OptIn` instead, which is the same opt-in at the
  usage site. CI on `87934bf`: Android `44753381479` success (Kotlin compile, NDK build of the JNI files, lint, APK),
  Portable `44753381484` success (host tests).
- Android compile fix (found by CI run `44752238066`): `ByteBuffer.clear()` returns `Buffer` on Android API levels, so the
  chained `duplicate().clear().get(...)` in `Fp32FrameLoop.kt` did not compile there. The host JDK hides this. The calls are
  now split into statements. The host Kotlin suite cannot catch this kind of error, so Android CI is the check.

Verified locally (host only):
- `tests/native/run_ffv1_host_check.py` (host FFmpeg n8.1.3, rebuilt with matroska/data/rawvideo, ffv1/rawvideo encoders):
  PASS, 36,864 RGBA64 samples identical; PASS, 5 AAC packets (210 bytes) stream-copied into the MKV byte-identical, and
  video unchanged with audio present. The AAC packets are synthetic bytes, so ffmpeg prints decoder warnings; the check
  is about copy, not decode.
- `make test`: PASS (includes `owncut_color_fp32_tests` with grade-in-loop cases: identity bit-exact, alpha passed,
  match to the double-precision `Pipeline` oracle within 2e-5 relative, highlights above 1.0 kept, RGBA8 entry point,
  non-finite and size refusals, interleaved 16-bit equal to the span version, NaN refused).
- CMake host build (Ninja, Debug, `OWNCUT_BUILD_TESTS=ON`) and `ctest`: 14/14 PASS.
- `tests/run_host_kotlin.py` (Kotlin 2.3.21, JDK 25 from jdk4py): rc=0. `Fp32FrameLoopTest` covers the loop with direct
  buffers, render inputs, sink order, the ADTS header layout for AAC LC 48 kHz stereo, ADTS support and refusal cases,
  and the zip with `audio.aac` (ADTS frame of 27 bytes read back).
- `grade_fp32_jni.cpp` and `ffv1_writer_jni.cpp` syntax-checked with `-Wall -Wextra -Wpedantic -Werror` against the real JDK
  `jni.h`: PASS.
- `check_ui_resources.py`: PASS (new strings `export_fp32_audio_codec`, `export_fp32_audio_mixed`,
  `export_fp32_audio_profile` in both languages; two obsolete refusals removed).
- `scripts/build_color_shaders.py --check`: PASS. `scripts/progress.py`: ran. `tests/test_*.py`: PASS.

NOT verified here:
- Android compile, NDK build, lint and APK assembly. The Android SDK is not in the sandbox. CI `44753381479` (success)
  is the only check for these.
- Any real decode, AAC copy from a phone file, Vulkan device result, or phone run. Output quality and speed on a device
  have not been measured.

Known limits (fail closed, not silent):
- Audio timing follows the video frame count per clip. The audio of a clip is cut to its source range; AAC frame
  granularity (about 21 ms) can shift a boundary by part of a frame. Speed-changed clips, volume envelopes and ducking are
  not applied on this route. Those features are refused by the rich-feature check in the caller.
- The 16-bit output clamps values above display white. The 32-bit output keeps them.
- Grades on this route run on the CPU FP32 reference, one clip at a time. Long clips are still slow: CPU decode and
  conversion, then a native grade per frame.
- Frame rate is still an integer from `KEY_FRAME_RATE`.

## Vulkan FP32 grade shader and GPU export route (current branch work)

What changed:
- `engine/color/shaders/grade_fp32.comp`: new Vulkan compute shader for the FP32 Rec.709 grade. It applies the same
  steps as `editor::color::Pipeline::linear` (exposure and balance, lift, gain, gamma, contrast, saturation, strength),
  in binary32, with no clamp. A neutral grade uses an identity flag and copies the decoded RGBA8 bytes exactly.
  Parameters arrive as push constants (96 bytes, within the Vulkan 1.0 minimum of 128).
- `engine/color/src/color_vulkan.cpp`, `color_vulkan.hpp`: `ExposureCompute::grade(...)` added. Both shaders share one
  buffer/image/submit path (`Impl::dispatch`). `grade` throws on a non-finite device output.
- `platform/android/jni/grade_fp32_jni.cpp`, `GradeEngine.kt`: the export grade now opens the Vulkan backend when a
  device exists and falls back to the CPU FP32 reference when it does not. The chosen backend is logged once per clip
  grade (`OwnCutFp32Export`). A device error during apply throws; the export never switches backend mid-clip.
  `grade(rgba8, out, width, height)` takes the frame size, because the image dispatch needs it.
- `scripts/build_color_shaders.py`: `grade_fp32.comp` added to the list. Both committed SPIR-V headers were regenerated
  with glslang 16.6.0 (built from the GitHub tag `16.6.0`). `--check` passes.

Tests run here (host only):
- `scripts/build_color_shaders.py --glslang .../glslangValidator`: both shaders compile to SPIR-V with no errors.
- `scripts/build_color_shaders.py --check`: PASS.
- `color_vulkan.cpp` and `tests/unit/color_vulkan_tests.cpp` syntax-checked with `g++ -std=c++20 -Wall -Wextra -Wpedantic`
  against Vulkan-Headers `vulkan-sdk-1.4.350.1`: PASS. With `-Werror`, the check fails only on existing Vulkan struct
  initialiser style (`-Wmissing-field-initializers`); the new code adds no other warning.
- `tests/unit/color_grade_shader_mirror_tests.cpp` (new, host, no GPU): replays the shader's binary32 math operation by
  operation and compares it with `fp32::Rec709Grader` on 120 random grades plus the neutral grade (165,120 pixels).
  Worst channel error 3.49e-06, tolerance 1e-4: PASS. Wired into `make test` and CMake (`ctest` 9/9 PASS).
- `make test`: PASS. `tests/check_ui_resources.py`: PASS. `tests/test_*.py`: PASS.

NOT run here (so not claimed):
- The Vulkan device test `owncut_color_vulkan_tests` (exposure and grade parity against the device). This sandbox has no
  Vulkan loader or ICD, so the test cannot run here. It returns SKIP (77). The portable CI job installs lavapipe; the
  device result is the CI result, not a local one. The test is extended to compare the grade with `Rec709Grader` at 1e-4.
- The NDK build of the JNI files and the Kotlin compile of `GradeEngine.kt` and `TimelineFp32Exporter.kt`. No Android
  SDK, NDK or `jni.h` in the sandbox. Android CI is the check.
- Any phone or emulator run, GPU timing, or device output comparison. The export has not been run on a phone.

## Cinema Cut icon pack (Cinema-Cut.zip from `main`)

What changed:
- Launcher: `app/src/main/res/mipmap-*` (5 densities, adaptive XML, legacy and round) copied from the pack's `android/res`.
  The manifest now sets `android:icon` and `android:roundIcon`. The app had no launcher icon before.
- `app/src/main/res/drawable/ic_reel_mark.xml`: the pack's `app/micro-24.svg` (reel glyph, `currentColor`) converted to a
  VectorDrawable with a tintable fill (`evenOdd`, viewport 512).
- `StudioIcon.MEDIA` (film clips) draws the reel mark. Its tint follows the same enabled/selected/normal colours as the
  other glyphs. `StudioIcon.OPEN` keeps the folder glyph.

Not done, and why:
- The pack has no SVG for the other ~60 editor glyphs (play, trim, split, undo, export, and so on). Those stay on the
  hand-drawn `StudioIcon` paths. The pack contains app, reel and tile marks only.
- The pack's iOS, web and store assets are not used by this Android app. They are not added to the repo.

Verified here (host only):
- `tests/check_ui_resources.py`: PASS (523 strings, resource parity, theme contrasts). `scripts/progress.py`: ran.
- `tests/test_*.py`: PASS. XML well-formedness of the new drawable, manifest and adaptive icon: PASS.

NOT verified here:
- Android compile, lint, NDK build and APK assembly. No Android SDK in the sandbox. Android CI is the check.
- How the launcher and the reel mark look on a phone. Not run on a device or emulator.

Follow-up on the icon commit (`cf64f7d`): `make test` rc=0 on the same tree (includes the Vulkan grade mirror test;
the device Vulkan test SKIPs without a device). Android app and JNI and Portable C++ core CI both passed on `cf64f7d`
(runs 44872960933, 44872960898).

## Export failure on the phone: graded export routes (fix for report 855962e)

Device report (Deliver screen, build 1194, revision 855962e):
- Graded clip, MP4 export: `GRADED_SDR_MP4`, `RENDERING`, `No decoder for admitted candidate video`.
  `SurfaceVideoDecoder.create` (the candidate decoder with raw-output evidence) returned null from
  `MediaCodecList.findDecoderForFormat`. It now falls back to `MediaCodec.createDecoderByType(mime)`. Failure
  still stops with a MIME-named message. GuardedCodec still checks colour and size on every rendered frame.
- Graded clip, 16-bit or 32-bit: the route was forced to `GRADED_SDR_MP4`, but 16/32-bit is only allowed on
  `SHIPPING`, so every 16/32-bit export on a graded timeline was refused. `ExportRoutePolicy.resolve` now keeps
  `SHIPPING` for FP32 formats; `TimelineFp32Exporter` grades each clip itself in FP32. The shipping
  "grade pending" guard is skipped only for FP32 formats.
- Android 10+: FP32 formats (MKV and zip) are now saved through the file picker, like MXF. Before this they were
  sent to the gallery path, which refuses FP32 output.

Host checks run here: `tests/check_ui_resources.py` PASS (523 strings).
Not run here: Kotlin host tests (`tests/run_host_kotlin.py` needs a JDK and Kotlin compiler, not in the sandbox).
The new `ExportRoutePolicy.resolve` checks are in `tests/kotlin/ColorControlsTest.kt`; they run only when that script is
run with a compiler. Android Gradle build and lint: CI. Phone export: NOT run here.
Ungraded export on the phone was not reproduced in this sandbox; the report says all formats fail, so this is open.

## Device report on build 1196 (revision 24aad9f): software HEVC, MKV playback, render crash

- Ungraded H.264 export to a software HEVC format: `Transcode failed: libkvazaar open failed: Function not implemented`.
  FFmpeg n8.1.3 `libavcodec/libkvazaar.c` returns `AVERROR(ENOSYS)` when width or height is not a multiple of 8
  (its message: "Video dimensions are not a multiple of 8"). The software encoder size is now rounded up to a
  multiple of 8; the existing scaler maps the decoded frame onto it (at most 7 extra pixels per side).
  Non-HEVC encoders keep the even-size rule.
- Render pressed and the app returned to the home screen: the export worker caught only `Exception`. An `Error`
  (for example `UnsatisfiedLinkError` from the native library or `OutOfMemoryError`) escaped the worker thread and
  closed the process. The export now catches `Throwable` and shows the normal failure report.
- MKV that does not play: NOT reproduced here. The remux writes the trailer and closes the output before the
  file is published (`OutputDeleter` closes `pb`). The gallery publish uses `video/x-matroska` in MediaStore. The
  cause is not established; the device file, its size and the player used are needed.

Host checks: none new run in this sandbox for the JNI/C++ change (Android-only compile). Android CI is the check.
Phone export and playback: NOT run here.

## Export settings: resolution, bitrate, profile (local, pending CI)

- Export asks for resolution (original, 720p, 1080p, 2K, 4K), quality preset (low, medium, high, ultra) and codec
  profile (auto, main), plus an optional custom bitrate of 1 to 100 Mbps. Defaults are original size and ultra
  quality, so the default output keeps the source size and the highest automatic bitrate (0.25 bit per pixel per
  frame, capped at 80 Mbps). 16/32-bit formats keep their own sink and ignore these settings.
- Software HEVC uses the same bitrate request (`FfmpegRemux.transcode(..., bitrate)` and `nativeTranscodeWithBitrate`).
  The old JNI entry `nativeTranscode` stays, with bitrate 0 (automatic).
- Export breadcrumb (`ExportBreadcrumb.kt`): the export writes its settings and stage to app storage. If the process
  dies (for example a native crash, which no Java catch sees), the next start shows the last recorded stage.
- Strings added in English and Bengali; `tests/check_ui_resources.py` PASS (545 strings).
- Host test `tests/kotlin/ExportSettingsTest.kt` is wired into `tests/run_host_kotlin.py`. NOT run here: no JDK or Kotlin
  compiler in this sandbox. Native build and Android compile: CI only. Phone export at each setting: NOT run.
- Open: the UI dialog's layout and bitrate field are not device-tested. Software HEVC pads odd sizes to a multiple of 8
  (at most 7 extra pixels per side); the output has those pixels, not cropped.
- CI on d9178e2 failed at "Build APK, lint and compile device tests". Cause found by reading the diff: `candidateComposition`
  took `settings` after its trailing `readSource` lambda, so `ColorSourcePlanTest` (androidTest) no longer compiled.
  Fixed by moving `settings` before `readSource`. The Gradle log could not be downloaded (EOF), so this is the only
  error found by reading; Kotlin cannot be compiled in this sandbox.

## UI refresh: Cinema Cut name, new light theme, home hero, tool colours, motion (local, pending CI)

- App name is "Cinema Cut" (English) and "সিনেমা কাট" (Bengali). Editor title uses the app name.
- New default theme "cinema": light surfaces, red accent, black hero card. Graphite, Midnight and Ember stay selectable.
- Home: dark hero card with primary "New project" and secondary "Project file import"; recent projects in cards.
- Edit row: each tool has its own colour and a visible caption (Split orange, Trim blue, Delete red, Ripple delete purple).
- Motion (`Motion.kt`): press scale on buttons, staggered fade-and-rise for project cards. Standard ease curve, no bounce.
  Animations are skipped when the system animator scale is 0.
- Not done: the New Project screen from the reference screenshots (aspect ratio, resolution, frame rate, custom fields).
  The engine has no canvas settings yet, so those controls would not change output. Needs a model change first.
- Figma: the connected account was denied team access (`Invalid scope`), so no Figma file was read. Icons were not
  taken from Figma; the existing stroke icons are used.

Tests run here: `python3 tests/check_ui_resources.py` PASS (548 strings; all four theme contrasts including "cinema").
Not run here: Kotlin compile and host tests (no JDK/kotlinc). Android build, lint and instrumentation: CI only.
Phone look and motion: NOT run here.

## Install failure "There was a problem while parsing the package" (fresh-install 1208)

- The phone's package installer rejected the 1208 candidate at parse time. Its file manager read the icon, so the zip and
  manifest are readable. The CI check for the candidate did not assert the signature scheme. It now requires APK Signature
  Scheme v2, verifies the zip CRCs, requires minSdk 26 or lower, and prints the schemes, ABIs and SHA-256 as check notices.
- Root cause on the phone is NOT established. The sandbox cannot download the release asset (release host not allowed) and
  has no Android build-tools for a local install test.
- Host tests run here, all PASS: `check_ui_resources.py`, `test_patch_metadata.py`, `test_fresh_install.py` (8), `test_signing_preflight.py`, `test_install_over_guard.py`, `scripts/progress.py`, `test_verify_fresh_install.py` (4), and `make test`. The earlier CI failure (`test_fresh_install.py` mock) was fixed in this commit.
- Phone install and Figma: NOT run here.
- Publish step for `[fresh-install-apk]` failed on push run `47671538071` (CI-only, not reproduced here). Its verifier error went to stderr, which was not shown. The step now captures apksigner and aapt2 output and the verifier's stderr as annotations, and fails with those messages.
- CI run `47672334482` (`97dfa24`): apksigner on the candidate reported v2=true, v1=false, v3=false, v3.1=false, v4=false, one signer (Android Debug). The publish step then stopped on the verifier's minSdk gate (`minSdk must be 26 or lower`). The aapt2 output was not visible in annotations (capped), so the parsed SDK value is unknown. The verifier now reports the observed value, the sdkVersion gate is explicit, and aapt2 output goes to the step summary.
- Root cause of the CI publish failure: the verifier read `sdkVersion:'N'`, but aapt2 prints `minSdkVersion:'26'` (CI run `47674219293` showed the real line). The parser and both test fixtures now use the real format. Earlier unit tests used the wrong format, so they hid the bug. The APK identity from that run: package `com.owncut.app`, versionCode 1220, minSdk 26, targetSdk 36, apksigner v2 only.

## New Project screen (screenshot-driven, this branch)
- New `NewProjectActivity`: name, aspect ratio presets + custom W:H, resolution presets (720p, 1080p, 1440p, 4K UHD) + custom, frame rate presets + custom. Each option is at least 48dp. Home "New project" opens it.
- Canvas is saved in catalog `metadata.json` (`canvas`, optional) and shown on recent project cards. Validation: even sizes 2–16384 px, 1–240 fps.
- Limitation: the editor still derives its canvas from the clips; the chosen canvas does not yet drive the timeline or export.
- Tests run here: `check_ui_resources.py` (593 strings, parity and contrast) and the host scripts listed above. Kotlin/Android compile, `ProjectLibraryTest.newProjectCanvasPersistsRenamesAndRejectsInvalidSizes`, and the device UI were NOT run in this sandbox (no JDK or Android SDK); CI is the first compile.
- Not done from the screenshots: editor/timeline redesign (toolbar, clip handles, Timeline/Color tabs), transform overlay (rotate/flip), colour grading panel matching the reference, per-tool icons.

## Editor header and tool pill (screenshot-driven, this branch)
- Editor header now shows the red brand kicker "CINEMA CUT" above the project name (was "name · page").
- Edit tool row sits on a dark rounded pill, as in the reference toolbar. Tool colours and captions unchanged.
- Not done: Import/Export header buttons, Timeline/Color bottom tabs, clip trim handles, Split+Freeze tool, zoom controls in the reference layout, transform overlay, colour grading panel.
- Tests run here: `check_ui_resources.py`. Kotlin compile and device UI not run in this sandbox; CI is the first compile.

## Pro-editor workspace and inspector (this branch)
- Workspace pages are now Media, Edit, Color, Audio, Export. Flow is a status chip under the project name; tapping it opens the route text in the inspector.
- New `PanelPresenter` / `PanelSpec` in `ProEditorPanels`. The eight `show*Panel` functions keep their controls and Apply/Reset/Close callbacks, but no longer open `AlertDialog`s.
- `MainActivity` hosts a bottom inspector sheet (`presentPanel` / `dismissPanel`). The Edit page has an "Inspector" entry that lists Transform, Speed, Transition, Audio, Text and Subtitles.
- Audio page holds Audio, Voiceover, Tracks and Beat & scene cut. Voiceover moved from the Tools row to Audio.
- Not done: a landscape right column for the inspector (the sheet is bottom-only); the Trim tool is not in the inspector; Color and Media pages are unchanged; the Vulkan export path is untouched.
- Tests run here: `check_ui_resources.py` (597 strings, parity and contrast). Kotlin compile and device UI were not run in this sandbox. CI is the first compile; the inspector has not been seen on a phone.

## Persistent workspace shell and inspector lane (this branch, 2026-12-09)

Source note: this session branch was cut from `main`, which only carried the Cinema Cut icon pack.
The editor tree (204 commits, including the earlier `Pro-editor workspace` commit) was merged in from
`arena/6e511b63-new-cc` before any UI work, so this branch now carries the real `app/`, `engine/` and
`tests/` trees.

Architecture, in new `app/src/main/java/com/owncut/app/WorkspaceShell.kt`:
- `WorkspacePage` is the single page model: five groups (Media, Edit, Color, Audio, Export) each with a
  label resource and a `StudioIcon` glyph. `normalize()` maps the legacy keys (`Deliver` to Export,
  `Flow` to the chip) instead of scattering `when` strings through the Activity.
- `WorkspaceTabStrip` builds the switcher once into fixed chrome; `select()` highlights one tab, or none
  while the Tools drawer is open. `showWorkspacePage` keeps the raw key in `workspacePage` (saved state,
  older callers) and derives `panelGroup` for visibility.
- `PagePanelRegistry` replaces the loose `Map<String, MutableList<View>>`; `apply()` only toggles
  visibility, so the one `AspectRatioTextureView`, `PreviewOverlayView` and `TimelineView` instances
  survive every page change.
- `InspectorContainer` owns the panel host with two layouts of the same view tree: `BOTTOM_SHEET`
  (portrait/short windows, grab-handle drag-down, 280ms slide) and `RIGHT_COLUMN` (wide landscape,
  fixed width capped at 40% of the window, viewer and timeline never covered). `applyLayout()` re-flows
  an open panel, so the lane can change on rotation.
- `FlowStatusChip` is the Flow affordance in the header, with the original small route mark drawn in
  this file; Flow no longer occupies a page or a tab.
- `installShell()` in `MainActivity` now composes chrome + stage + inspector lane; the switcher is at the
  top (the previous layout re-appended it below the details panel).

Behaviour migrated into the inspector:
- `ProEditorPanels.showTrimPanel`: source in/out sliders with a live frame-count readout plus
  "Trim at playhead". Only `EngineSession.trimClip` is called, per edge, and only when that edge moved.
- `ProEditorPanels.showChoicePanel`: new original list primitive. Slip, Roll and Slide now use it
  (`showSlipRollPanel` / `showSlidePanel`); their `AlertDialog`s are gone and the source-bound
  `require(...)` checks and `slipClip`/`rollBoundary`/`slideClips` calls are unchanged.
- Inspector menu lists Trim, Slip, Roll, Slide, Transform, Speed, Transition, Audio, Text, Subtitles.
- Opening a panel no longer forces the Edit page, so Audio-page panels (Audio, Tracks, Beat & scene cut)
  stay on Audio; the inspector header names the target clip/track, refreshed on selection.
- The open tool is retained across configuration change (`RetainedEditorState.inspectorTool`) and
  reopened in the new lane.

Still dialog-hosted, deliberately: media source list, jog dial, export settings/confirm, project
recovery/repair, error reports. Native engine, `engine/`, color/decoder gates untouched.

Tests run in this sandbox: `python3 tests/check_ui_resources.py` (609 bilingual strings, key/format
parity, four palettes contrast, 17 color labels), `test_patch_metadata.py` (7), `test_fresh_install.py`
(8), `test_signing_preflight.py`, `test_install_over_guard.py` (3), `test_verify_fresh_install.py`,
`scripts/progress.py` (25%/75%), plus a bracket-balance scan of the three edited Kotlin files.
NOT run here: Kotlin/Gradle compile, `make test` (no JDK, no cmake, no Android SDK in the sandbox),
lint, and every instrumented/emulator/phone check. CI is the first compile. The inspector lanes, drag
gesture, rotation restore and trim sliders have not been seen on a device; `MinimalLayoutTest`,
`StudioUiTest` and `ProjectLibraryTest` were not executed.

## Host-test notes for this batch
- New `tests/test_workspace_pages.py` (9 source-policy groups: page order/glyphs, Flow chip alias, chrome
  order, visibility-only page switching, both inspector lanes with no dialog fallback, the full tool list,
  trim-only engine calls, slip/roll/slide rewiring, rotation retention). Wired into `make test` and the
  Android workflow resource step.
- Pre-existing unrelated failure fixed: `tests/test_color_route_wiring.py` asserted the literal
  `startTimelineExport(null, ExportRoute.SHIPPING, format)`, which the export-settings batch changed to a
  4-argument call. It now matches the route prefix instead of the exact arity. This failure reproduces on
  the merged source before any of my edits, and the test is not part of the CI step list.
- Also verified locally: `make test` (native C++20 engine + policy scripts) PASS, and all `tests/test_*.py`
  PASS. `git diff --check` PASS. No Kotlin compile available here (no JDK/Android SDK), so CI is the first
  compile.

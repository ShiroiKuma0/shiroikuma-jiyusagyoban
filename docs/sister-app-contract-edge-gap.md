# Contract — a scroll bar grip at the screen edge and the edge strips of 画面操作

**Approved by 白い熊 on 2026-12-31** (through the Kiji chat). Built in 自由作業盤 from the build that
follows `1.8.0+009`; the first caller is 白い熊 記事 (`SkEdgeGap.java` there).

The edge strips of 画面操作 are invisible windows over the outer 12 dp of the screen. They take
every touch there, so a grip that an app draws flush with the edge cannot be grabbed: a drag down
on it is the strip's swipe down. With this contract the app says where its grip is, and the strip
leaves that piece to the app. A sideways swipe that begins on the grip is handed back, so that no
such gesture is lost. What remains: **a swipe up or down that begins on the grip is the app's.**

`ContentResolver.call()` on the automation door, authority `shiroikuma.jiyusagyoban.automation`.
The caller is identified by exact package, uid and pinned signing certificate, as for every call
of that door. **No token is sent, and the two calls are answered also while the door is switched
off** — they read no data and change none.

| caller | SHA-256 of the signing certificate | may |
| --- | --- | --- |
| `shiroikuma.kiji` | `a131b6a83f50979e46439bbc9ad8df7f8c9c9f2b53c008235aa16d91c85d967c` | `edge_gap`, `edge_swipe`, nothing else |

Another app with such a grip needs its own line in `AutomationCallers` — one pin and its scope.

## 1. `edge_gap` — where the grip is

Extras:

- `edge` (String): `right` or `left`. The bottom strips get no gap: they also hold off the
  system's own gesture.
- `left`, `top`, `right`, `bottom` (int): the touch zone of the grip in physical screen pixels
  (`getLocationOnScreen`). **Without all four: the app has no grip any more.**

Answer: `result` = `OK`, and `strip_px` (int) — the width in pixels of the strip on that edge that
takes touches, 0 when there is none. `strip_px` is in every answer, also for “none” and also when
the gap is only kept for now. An answer without it means an app that does not know the call.

Limits: the rectangle touches the edge, reaches at most 40 dp in from it and is at most 140 dp
long. One that does not fit is not a gap, and takes the caller's earlier gap away.

When the app calls:

- when the grip has come to rest (白い熊 記事: 120 ms after), never during a drag or a fling — while
  the grip is held the whole touch stays with the app anyway;
- again after a change of the screen's size (白い熊 記事: after 120 ms and once more after 900 ms);
- “none” when its window loses the focus, also to a dialog, when it is detached, and when
  everything fits the screen.

## 2. `edge_swipe` — a sideways swipe that began on the grip

Extras: `edge` (String); `direction` (String): `left`, `right`, `up` or `down`; `y` (int): where
the finger came down, in physical screen pixels.

The strip at that height runs what it has bound for the **short** swipe in that direction, exactly
as if it had taken the swipe; nothing bound, nothing happens. One call per gesture, sent on
release. The answer is `OK` and says nothing about a task. The caller must be the app in front or
the owner of the gap on that edge.

## 3. When a gap stands, and when it goes

`scenes/EdgeGap.kt`, class `EdgeGapBook`:

- A gap counts only **while the app that announced it is the one in front** — the app whose
  window holds the focus, as the accessibility service reports it. The call may arrive before the
  system has named the app; the gap is kept and counts from that moment, for 5 s at most.
- Once that app was in front and another one is, the gap is forgotten. The app says “none” itself
  when its window leaves; this rule is for an app that died before it could.
- A gap belongs to the screen it was measured on: after a fold, an unfold or a turn it is
  forgotten, and the app says it anew.
- Under the always-on clock every gap is forgotten.
- One gap per edge. An app that is not in front cannot take the gap of the one that is, and “none”
  takes away only the caller's own.
- Without the accessibility service nothing names the app in front, and no gap is cut.

## 4. How the gap is cut

`scenes/TouchInsets.kt` and `SceneOverlayManager.cut`:

- **insets** — the strip's window says which pieces of it take touches
  (`ViewTreeObserver.OnComputeInternalInsetsListener`, reached by name). The strip keeps its place
  and size. The public call for the same, `AttachedSurfaceControl.setTouchableRegion`, came with
  Android 13 and is not in the framework of 白い熊's Mate XT (looked up 2026-12-31).
- **split** — where the platform keeps that listener from an app, as 白い熊's Mate XT does (tried
  2026-12-31): the strip becomes two windows. Its own window keeps the longer part, above or below
  the gap, and a second window of the same scene takes the other part. Nothing but the gap is lost.
  (`1.8.1+000` only made the window shorter, and the shorter part took no gesture while the gap
  stood.)

Which of the two a phone took is a line in the run trace, `edge gap: cut by insets` or
`… by split`, and a refusal of the listener is a line `edge gap: touch insets — …` with its reason.
The proof is `dumpsys input`: the frames and touchable regions of the strip's windows.

## 5. Strips that bind nothing

A side strip with no gesture bound takes no touches at all: its window is added with
`FLAG_NOT_TOUCHABLE`, and it answers no `strip_px`. Binding a gesture takes effect when the strips
are shown again (「辺消去」, then 「画面操作 ⇨ 起動 -- [732][71]」).

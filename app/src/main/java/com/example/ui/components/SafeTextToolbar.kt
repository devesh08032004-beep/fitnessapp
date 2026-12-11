package com.example.ui.components

import android.graphics.Rect as AndroidRect
import android.os.Build
import android.view.ActionMode
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import kotlin.math.roundToInt

/**
 * Lifecycle-safe TextToolbar that guards ActionMode creation/teardown against
 * DecorView "Destroying unexpected ActionMode instance of TYPE_FLOATING" errors
 * when text fields leave composition or lose focus during screen transitions.
 */
class SafeTextToolbar(private val view: View) : TextToolbar {
  private var actionMode: ActionMode? = null

  override var status: TextToolbarStatus = TextToolbarStatus.Hidden
    private set

  override fun showMenu(
    rect: Rect,
    onCopyRequested: (() -> Unit)?,
    onPasteRequested: (() -> Unit)?,
    onCutRequested: (() -> Unit)?,
    onSelectAllRequested: (() -> Unit)?,
  ) {
    if (!view.isAttachedToWindow) return

    val callback =
      object : ActionMode.Callback2() {
        override fun onCreateActionMode(mode: ActionMode?, menu: Menu?): Boolean {
          if (menu == null) return false
          onCopyRequested?.let {
            menu.add(0, MENU_COPY, 0, android.R.string.copy)
              .setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM)
          }
          onPasteRequested?.let {
            menu.add(0, MENU_PASTE, 1, android.R.string.paste)
              .setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM)
          }
          onCutRequested?.let {
            menu.add(0, MENU_CUT, 2, android.R.string.cut)
              .setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM)
          }
          onSelectAllRequested?.let {
            menu.add(0, MENU_SELECT_ALL, 3, android.R.string.selectAll)
              .setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM)
          }
          return menu.size() > 0
        }

        override fun onPrepareActionMode(mode: ActionMode?, menu: Menu?): Boolean = false

        override fun onActionItemClicked(mode: ActionMode?, item: MenuItem?): Boolean {
          when (item?.itemId) {
            MENU_COPY -> onCopyRequested?.invoke()
            MENU_PASTE -> onPasteRequested?.invoke()
            MENU_CUT -> onCutRequested?.invoke()
            MENU_SELECT_ALL -> onSelectAllRequested?.invoke()
            else -> return false
          }
          if (actionMode === mode) {
            actionMode = null
            status = TextToolbarStatus.Hidden
          }
          mode?.finish()
          return true
        }

        override fun onDestroyActionMode(mode: ActionMode?) {
          if (actionMode === mode) {
            actionMode = null
            status = TextToolbarStatus.Hidden
          }
        }

        override fun onGetContentRect(mode: ActionMode?, view: View?, outRect: AndroidRect?) {
          outRect?.set(
            rect.left.roundToInt(),
            rect.top.roundToInt(),
            rect.right.roundToInt(),
            rect.bottom.roundToInt(),
          )
        }
      }

    val existing = actionMode
    if (existing != null) {
      actionMode = null
      status = TextToolbarStatus.Hidden
      runCatching { existing.finish() }
    }

    actionMode =
      runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
          view.startActionMode(callback, ActionMode.TYPE_FLOATING)
        } else {
          view.startActionMode(callback)
        }
      }.getOrNull()

    status = if (actionMode != null) TextToolbarStatus.Shown else TextToolbarStatus.Hidden
  }

  override fun hide() {
    val current = actionMode ?: return
    actionMode = null
    status = TextToolbarStatus.Hidden
    if (view.isAttachedToWindow) {
      runCatching { current.finish() }
    }
  }

  private companion object {
    const val MENU_COPY = 0
    const val MENU_PASTE = 1
    const val MENU_CUT = 2
    const val MENU_SELECT_ALL = 3
  }
}

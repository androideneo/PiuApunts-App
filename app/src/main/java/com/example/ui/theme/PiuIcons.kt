package com.example.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

private val iconBlack = SolidColor(Color.Black)

private fun piuVec(
    name: String,
    autoMirror: Boolean = false,
    evenOdd: Boolean = false,
    vararg paths: String
): ImageVector {
    val builder = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror
    )
    val fillType = if (evenOdd) PathFillType.EvenOdd else PathFillType.NonZero
    for (p in paths) {
        builder.addPath(
            pathData = addPathNodes(p),
            pathFillType = fillType,
            fill = iconBlack
        )
    }
    return builder.build()
}

private var _piu_am_Logout: ImageVector? = null
val Icons.AutoMirrored.Rounded.Logout: ImageVector
    get() = _piu_am_Logout ?: piuVec("AutoMirrored.Rounded.Logout", autoMirror = false, evenOdd = false, "M5,5h6c0.55,0,1,-0.45,1,-1v0c0,-0.55,-0.45,-1,-1,-1H5C3.9,3,3,3.9,3,5v14c0,1.1,0.9,2,2,2h6c0.55,0,1,-0.45,1,-1v0c0,-0.55,-0.45,-1,-1,-1H5V5Z", "M20.65,11.65l-2.79,-2.79C17.54,8.54,17,8.76,17,9.21V11h-7c-0.55,0,-1,0.45,-1,1v0c0,0.55,0.45,1,1,1h7v1.79c0,0.45,0.54,0.67,0.85,0.35l2.79,-2.79C20.84,12.16,20.84,11.84,20.65,11.65Z").also { _piu_am_Logout = it }

private var _piu_am_MenuBook: ImageVector? = null
val Icons.AutoMirrored.Rounded.MenuBook: ImageVector
    get() = _piu_am_MenuBook ?: piuVec("AutoMirrored.Rounded.MenuBook", autoMirror = false, evenOdd = false, "M17.5,4.5c-1.95,0,-4.05,0.4,-5.5,1.5c-1.45,-1.1,-3.55,-1.5,-5.5,-1.5c-1.45,0,-2.99,0.22,-4.28,0.79C1.49,5.62,1,6.33,1,7.14l0,11.28c0,1.3,1.22,2.26,2.48,1.94C4.46,20.11,5.5,20,6.5,20c1.56,0,3.22,0.26,4.56,0.92c0.6,0.3,1.28,0.3,1.87,0c1.34,-0.67,3,-0.92,4.56,-0.92c1,0,2.04,0.11,3.02,0.36c1.26,0.33,2.48,-0.63,2.48,-1.94l0,-11.28c0,-0.81,-0.49,-1.52,-1.22,-1.85C20.49,4.72,18.95,4.5,17.5,4.5ZM21,17.23c0,0.63,-0.58,1.09,-1.2,0.98c-0.75,-0.14,-1.53,-0.2,-2.3,-0.2c-1.7,0,-4.15,0.65,-5.5,1.5V8c1.35,-0.85,3.8,-1.5,5.5,-1.5c0.92,0,1.83,0.09,2.7,0.28c0.46,0.1,0.8,0.51,0.8,0.98V17.23Z", "M13.98,11.01c-0.32,0,-0.61,-0.2,-0.71,-0.52c-0.13,-0.39,0.09,-0.82,0.48,-0.94c1.54,-0.5,3.53,-0.66,5.36,-0.45c0.41,0.05,0.71,0.42,0.66,0.83c-0.05,0.41,-0.42,0.71,-0.83,0.66c-1.62,-0.19,-3.39,-0.04,-4.73,0.39C14.13,10.99,14.05,11.01,13.98,11.01Z", "M13.98,13.67c-0.32,0,-0.61,-0.2,-0.71,-0.52c-0.13,-0.39,0.09,-0.82,0.48,-0.94c1.53,-0.5,3.53,-0.66,5.36,-0.45c0.41,0.05,0.71,0.42,0.66,0.83c-0.05,0.41,-0.42,0.71,-0.83,0.66c-1.62,-0.19,-3.39,-0.04,-4.73,0.39C14.13,13.66,14.05,13.67,13.98,13.67Z", "M13.98,16.33c-0.32,0,-0.61,-0.2,-0.71,-0.52c-0.13,-0.39,0.09,-0.82,0.48,-0.94c1.53,-0.5,3.53,-0.66,5.36,-0.45c0.41,0.05,0.71,0.42,0.66,0.83c-0.05,0.41,-0.42,0.7,-0.83,0.66c-1.62,-0.19,-3.39,-0.04,-4.73,0.39C14.13,16.32,14.05,16.33,13.98,16.33Z").also { _piu_am_MenuBook = it }

private var _piu_am_OpenInNew: ImageVector? = null
val Icons.AutoMirrored.Rounded.OpenInNew: ImageVector
    get() = _piu_am_OpenInNew ?: piuVec("AutoMirrored.Rounded.OpenInNew", autoMirror = false, evenOdd = false, "M18,19H6c-0.55,0,-1,-0.45,-1,-1V6c0,-0.55,0.45,-1,1,-1h5c0.55,0,1,-0.45,1,-1s-0.45,-1,-1,-1H5c-1.11,0,-2,0.9,-2,2v14c0,1.1,0.9,2,2,2h14c1.1,0,2,-0.9,2,-2v-6c0,-0.55,-0.45,-1,-1,-1s-1,0.45,-1,1v5c0,0.55,-0.45,1,-1,1ZM14,4c0,0.55,0.45,1,1,1h2.59l-9.13,9.13c-0.39,0.39,-0.39,1.02,0,1.41c0.39,0.39,1.02,0.39,1.41,0L19,6.41V9c0,0.55,0.45,1,1,1s1,-0.45,1,-1V4c0,-0.55,-0.45,-1,-1,-1h-5c-0.55,0,-1,0.45,-1,1Z").also { _piu_am_OpenInNew = it }

private var _piu_AccountTree: ImageVector? = null
val Icons.Rounded.AccountTree: ImageVector
    get() = _piu_AccountTree ?: piuVec("Rounded.AccountTree", autoMirror = false, evenOdd = false, "M17,11h3c1.11,0,2,-0.9,2,-2V5c0,-1.11,-0.9,-2,-2,-2h-3c-1.11,0,-2,0.9,-2,2v1H9.01V5c0,-1.11,-0.9,-2,-2,-2H4C2.9,3,2,3.9,2,5v4c0,1.11,0.9,2,2,2h3c1.11,0,2,-0.9,2,-2V8H11v7.01c0,1.65,1.34,2.99,2.99,2.99H15v1c0,1.11,0.9,2,2,2h3c1.11,0,2,-0.9,2,-2v-4c0,-1.11,-0.9,-2,-2,-2h-3c-1.11,0,-2,0.9,-2,2v1h-1.01C13.45,16,13,15.55,13,15.01V8h2v1C15,10.1,15.9,11,17,11Z").also { _piu_AccountTree = it }

private var _piu_AddComment: ImageVector? = null
val Icons.Rounded.AddComment: ImageVector
    get() = _piu_AddComment ?: piuVec("Rounded.AddComment", autoMirror = false, evenOdd = false, "M22,4c0,-1.1,-0.9,-2,-2,-2L4,2c-1.1,0,-2,0.9,-2,2v12c0,1.1,0.9,2,2,2h14l4,4L22,4ZM16,11h-3v3c0,0.55,-0.45,1,-1,1s-1,-0.45,-1,-1v-3L8,11c-0.55,0,-1,-0.45,-1,-1s0.45,-1,1,-1h3L11,6c0,-0.55,0.45,-1,1,-1s1,0.45,1,1v3h3c0.55,0,1,0.45,1,1s-0.45,1,-1,1Z").also { _piu_AddComment = it }

private var _piu_AttachFile: ImageVector? = null
val Icons.Rounded.AttachFile: ImageVector
    get() = _piu_AttachFile ?: piuVec("Rounded.AttachFile", autoMirror = false, evenOdd = false, "M16.5,6.75v10.58c0,2.09,-1.53,3.95,-3.61,4.15c-2.39,0.23,-4.39,-1.64,-4.39,-3.98V5.14c0,-1.31,0.94,-2.5,2.24,-2.63c1.5,-0.15,2.76,1.02,2.76,2.49v10.5c0,0.55,-0.45,1,-1,1s-1,-0.45,-1,-1V6.75c0,-0.41,-0.34,-0.75,-0.75,-0.75s-0.75,0.34,-0.75,0.75v8.61c0,1.31,0.94,2.5,2.24,2.63c1.5,0.15,2.76,-1.02,2.76,-2.49V5.17c0,-2.09,-1.53,-3.95,-3.61,-4.15C9.01,0.79,7,2.66,7,5v12.27c0,2.87,2.1,5.44,4.96,5.71c3.29,0.3,6.04,-2.26,6.04,-5.48V6.75c0,-0.41,-0.34,-0.75,-0.75,-0.75s-0.75,0.34,-0.75,0.75Z").also { _piu_AttachFile = it }

private var _piu_AutoAwesome: ImageVector? = null
val Icons.Rounded.AutoAwesome: ImageVector
    get() = _piu_AutoAwesome ?: piuVec("Rounded.AutoAwesome", autoMirror = false, evenOdd = false, "M19.46,8l0.79,-1.75L22,5.46c0.39,-0.18,0.39,-0.73,0,-0.91l-1.75,-0.79L19.46,2c-0.18,-0.39,-0.73,-0.39,-0.91,0l-0.79,1.75L16,4.54c-0.39,0.18,-0.39,0.73,0,0.91l1.75,0.79L18.54,8C18.72,8.39,19.28,8.39,19.46,8ZM11.5,9.5L9.91,6C9.56,5.22,8.44,5.22,8.09,6L6.5,9.5L3,11.09c-0.78,0.36,-0.78,1.47,0,1.82l3.5,1.59L8.09,18c0.36,0.78,1.47,0.78,1.82,0l1.59,-3.5l3.5,-1.59c0.78,-0.36,0.78,-1.47,0,-1.82L11.5,9.5ZM18.54,16l-0.79,1.75L16,18.54c-0.39,0.18,-0.39,0.73,0,0.91l1.75,0.79L18.54,22c0.18,0.39,0.73,0.39,0.91,0l0.79,-1.75L22,19.46c0.39,-0.18,0.39,-0.73,0,-0.91l-1.75,-0.79L19.46,16C19.28,15.61,18.72,15.61,18.54,16Z").also { _piu_AutoAwesome = it }

private var _piu_Backpack: ImageVector? = null
val Icons.Rounded.Backpack: ImageVector
    get() = _piu_Backpack ?: piuVec("Rounded.Backpack", autoMirror = false, evenOdd = false, "M20,8v12c0,1.1,-0.9,2,-2,2H6c-1.1,0,-2,-0.9,-2,-2V8c0,-1.86,1.28,-3.41,3,-3.86V3.5C7,2.67,7.67,2,8.5,2h0C9.33,2,10,2.67,10,3.5V4h4V3.5C14,2.67,14.67,2,15.5,2h0C16.33,2,17,2.67,17,3.5v0.64C18.72,4.59,20,6.14,20,8ZM6,13L6,13c0,0.55,0.45,1,1,1h9v1c0,0.55,0.45,1,1,1h0c0.55,0,1,-0.45,1,-1v-2c0,-0.55,-0.45,-1,-1,-1H7C6.45,12,6,12.45,6,13Z").also { _piu_Backpack = it }

private var _piu_Biotech: ImageVector? = null
val Icons.Rounded.Biotech: ImageVector
    get() = _piu_Biotech ?: piuVec("Rounded.Biotech", autoMirror = false, evenOdd = false, "M7,19c-1.1,0,-2,0.9,-2,2h14c0,-1.1,-0.9,-2,-2,-2h-4v-2h3c1.1,0,2,-0.9,2,-2h-8c-1.66,0,-3,-1.34,-3,-3c0,-1.09,0.59,-2.04,1.46,-2.56C8.17,9.03,8,8.54,8,8c0,-0.21,0.04,-0.42,0.09,-0.62C6.28,8.13,5,9.92,5,12c0,2.76,2.24,5,5,5v2H7Z", "M10.56,5.51C11.91,5.54,13,6.64,13,8c0,0.75,-0.33,1.41,-0.85,1.87l0.25,0.68c0.19,0.52,0.76,0.79,1.28,0.6c0.19,0.52,0.76,0.79,1.28,0.6c0.52,-0.19,0.79,-0.76,0.6,-1.28c0.52,-0.19,0.79,-0.76,0.6,-1.28L14.1,3.54c-0.19,-0.52,-0.76,-0.79,-1.28,-0.6c-0.19,-0.52,-0.76,-0.79,-1.28,-0.6c-0.52,0.19,-0.79,0.76,-0.6,1.28c-0.52,0.19,-0.79,0.76,-0.6,1.28L10.56,5.51Z", "M10.5,8m-1.5,0a1.5,1.5,0,1,1,3,0a1.5,1.5,0,1,1,-3,0").also { _piu_Biotech = it }

private var _piu_Bookmark: ImageVector? = null
val Icons.Rounded.Bookmark: ImageVector
    get() = _piu_Bookmark ?: piuVec("Rounded.Bookmark", autoMirror = false, evenOdd = false, "M17,3H7c-1.1,0,-2,0.9,-2,2v16l7,-3l7,3V5c0,-1.1,-0.9,-2,-2,-2Z").also { _piu_Bookmark = it }

private var _piu_BookmarkAdd: ImageVector? = null
val Icons.Rounded.BookmarkAdd: ImageVector
    get() = _piu_BookmarkAdd ?: piuVec("Rounded.BookmarkAdd", autoMirror = false, evenOdd = false, "M21,6c0,0.55,-0.45,1,-1,1h-1v1c0,0.55,-0.45,1,-1,1s-1,-0.45,-1,-1V7h-1c-0.55,0,-1,-0.45,-1,-1s0.45,-1,1,-1h1V4c0,-0.55,0.45,-1,1,-1s1,0.45,1,1v1h1C20.55,5,21,5.45,21,6ZM19,19.48c0,0.72,-0.73,1.2,-1.39,0.92L12,18l-5.61,2.4C5.73,20.69,5,20.2,5,19.48V5c0,-1.1,0.9,-2,2,-2l7,0c-0.63,0.84,-1,1.87,-1,3c0,2.76,2.24,5,5,5c0.34,0,0.68,-0.03,1,-0.1V19.48Z").also { _piu_BookmarkAdd = it }

private var _piu_BookmarkBorder: ImageVector? = null
val Icons.Rounded.BookmarkBorder: ImageVector
    get() = _piu_BookmarkBorder ?: piuVec("Rounded.BookmarkBorder", autoMirror = false, evenOdd = false, "M17,3L7,3c-1.1,0,-2,0.9,-2,2v16l7,-3l7,3L19,5c0,-1.1,-0.9,-2,-2,-2ZM17,18l-5,-2.18L7,18L7,6c0,-0.55,0.45,-1,1,-1h8c0.55,0,1,0.45,1,1v12Z").also { _piu_BookmarkBorder = it }

private var _piu_Calculate: ImageVector? = null
val Icons.Rounded.Calculate: ImageVector
    get() = _piu_Calculate ?: piuVec("Rounded.Calculate", autoMirror = false, evenOdd = false, "M19,3H5C3.9,3,3,3.9,3,5v14c0,1.1,0.9,2,2,2h14c1.1,0,2,-0.9,2,-2V5C21,3.9,20.1,3,19,3ZM13.56,6.53L13.56,6.53c0.29,-0.29,0.77,-0.29,1.06,0l0.88,0.88l0.88,-0.88c0.29,-0.29,0.77,-0.29,1.06,0l0,0c0.29,0.29,0.29,0.77,0,1.06l-0.88,0.88l0.88,0.88c0.29,0.29,0.29,0.77,0,1.06v0c-0.29,0.29,-0.77,0.29,-1.06,0L15.5,9.54l-0.88,0.88c-0.29,0.29,-0.77,0.29,-1.06,0l0,0c-0.29,-0.29,-0.29,-0.77,0,-1.06l0.88,-0.88l-0.88,-0.88C13.26,7.3,13.26,6.82,13.56,6.53ZM7,7.72h3.5c0.41,0,0.75,0.34,0.75,0.75v0c0,0.41,-0.34,0.75,-0.75,0.75H7c-0.41,0,-0.75,-0.34,-0.75,-0.75v0C6.25,8.06,6.59,7.72,7,7.72ZM10.75,16H9.5v1.25C9.5,17.66,9.16,18,8.75,18h0C8.34,18,8,17.66,8,17.25V16H6.75C6.34,16,6,15.66,6,15.25v0c0,-0.41,0.34,-0.75,0.75,-0.75H8v-1.25c0,-0.41,0.34,-0.75,0.75,-0.75h0c0.41,0,0.75,0.34,0.75,0.75v1.25h1.25c0.41,0,0.75,0.34,0.75,0.75v0C11.5,15.66,11.16,16,10.75,16ZM17.25,17.25h-3.5c-0.41,0,-0.75,-0.34,-0.75,-0.75l0,0c0,-0.41,0.34,-0.75,0.75,-0.75h3.5c0.41,0,0.75,0.34,0.75,0.75l0,0C18,16.91,17.66,17.25,17.25,17.25ZM17.25,14.75h-3.5C13.34,14.75,13,14.41,13,14v0c0,-0.41,0.34,-0.75,0.75,-0.75h3.5c0.41,0,0.75,0.34,0.75,0.75v0C18,14.41,17.66,14.75,17.25,14.75Z").also { _piu_Calculate = it }

private var _piu_CalendarMonth: ImageVector? = null
val Icons.Rounded.CalendarMonth: ImageVector
    get() = _piu_CalendarMonth ?: piuVec("Rounded.CalendarMonth", autoMirror = false, evenOdd = false, "M17,2c-0.55,0,-1,0.45,-1,1v1H8V3c0,-0.55,-0.45,-1,-1,-1S6,2.45,6,3v1H5C3.89,4,3.01,4.9,3.01,6L3,20c0,1.1,0.89,2,2,2h14c1.1,0,2,-0.9,2,-2V6c0,-1.1,-0.9,-2,-2,-2h-1V3C18,2.45,17.55,2,17,2ZM19,20H5V10h14V20ZM11,13c0,-0.55,0.45,-1,1,-1s1,0.45,1,1s-0.45,1,-1,1S11,13.55,11,13ZM7,13c0,-0.55,0.45,-1,1,-1s1,0.45,1,1s-0.45,1,-1,1S7,13.55,7,13ZM15,13c0,-0.55,0.45,-1,1,-1s1,0.45,1,1s-0.45,1,-1,1S15,13.55,15,13ZM11,17c0,-0.55,0.45,-1,1,-1s1,0.45,1,1s-0.45,1,-1,1S11,17.55,11,17ZM7,17c0,-0.55,0.45,-1,1,-1s1,0.45,1,1s-0.45,1,-1,1S7,17.55,7,17ZM15,17c0,-0.55,0.45,-1,1,-1s1,0.45,1,1s-0.45,1,-1,1S15,17.55,15,17Z").also { _piu_CalendarMonth = it }

private var _piu_Campaign: ImageVector? = null
val Icons.Rounded.Campaign: ImageVector
    get() = _piu_Campaign ?: piuVec("Rounded.Campaign", autoMirror = false, evenOdd = false, "M18,12L18,12c0,0.55,0.45,1,1,1h2c0.55,0,1,-0.45,1,-1v0c0,-0.55,-0.45,-1,-1,-1h-2C18.45,11,18,11.45,18,12Z", "M16.59,16.82c-0.33,0.44,-0.24,1.05,0.2,1.37c0.53,0.39,1.09,0.81,1.62,1.21c0.44,0.33,1.06,0.24,1.38,-0.2c0,-0.01,0.01,-0.01,0.01,-0.02c0.33,-0.44,0.24,-1.06,-0.2,-1.38c-0.53,-0.4,-1.09,-0.82,-1.61,-1.21c-0.44,-0.33,-1.06,-0.23,-1.39,0.21C16.6,16.81,16.59,16.82,16.59,16.82Z", "M19.81,4.81c0,-0.01,-0.01,-0.01,-0.01,-0.02c-0.33,-0.44,-0.95,-0.53,-1.38,-0.2c-0.53,0.4,-1.1,0.82,-1.62,1.22c-0.44,0.33,-0.52,0.95,-0.19,1.38c0,0.01,0.01,0.01,0.01,0.02c0.33,0.44,0.94,0.53,1.38,0.2c0.53,-0.39,1.09,-0.82,1.62,-1.22C20.05,5.87,20.13,5.25,19.81,4.81Z", "M8,9H4c-1.1,0,-2,0.9,-2,2v2c0,1.1,0.9,2,2,2h1v3c0,0.55,0.45,1,1,1h0c0.55,0,1,-0.45,1,-1v-3h1l5,3V6L8,9Z", "M15.5,12c0,-1.33,-0.58,-2.53,-1.5,-3.35v6.69C14.92,14.53,15.5,13.33,15.5,12Z").also { _piu_Campaign = it }

private var _piu_ChevronRight: ImageVector? = null
val Icons.Rounded.ChevronRight: ImageVector
    get() = _piu_ChevronRight ?: piuVec("Rounded.ChevronRight", autoMirror = false, evenOdd = false, "M9.29,6.71c-0.39,0.39,-0.39,1.02,0,1.41L13.17,12l-3.88,3.88c-0.39,0.39,-0.39,1.02,0,1.41c0.39,0.39,1.02,0.39,1.41,0l4.59,-4.59c0.39,-0.39,0.39,-1.02,0,-1.41L10.7,6.7c-0.38,-0.38,-1.02,-0.38,-1.41,0.01Z").also { _piu_ChevronRight = it }

private var _piu_CloudDone: ImageVector? = null
val Icons.Rounded.CloudDone: ImageVector
    get() = _piu_CloudDone ?: piuVec("Rounded.CloudDone", autoMirror = false, evenOdd = false, "M19.35,10.04C18.67,6.59,15.64,4,12,4C9.11,4,6.6,5.64,5.35,8.04C2.34,8.36,0,10.91,0,14c0,3.31,2.69,6,6,6h13c2.76,0,5,-2.24,5,-5c0,-2.64,-2.05,-4.78,-4.65,-4.96ZM10.71,16.29c-0.39,0.39,-1.02,0.39,-1.41,0L7.2,14.2c-0.39,-0.39,-0.39,-1.02,0,-1.41c0.39,-0.39,1.02,-0.39,1.41,0L10,14.18l4.48,-4.48c0.39,-0.39,1.02,-0.39,1.41,0c0.39,0.39,0.39,1.02,0,1.41l-5.18,5.18Z").also { _piu_CloudDone = it }

private var _piu_Computer: ImageVector? = null
val Icons.Rounded.Computer: ImageVector
    get() = _piu_Computer ?: piuVec("Rounded.Computer", autoMirror = false, evenOdd = false, "M20,18c1.1,0,1.99,-0.9,1.99,-2L22,6c0,-1.1,-0.9,-2,-2,-2H4c-1.1,0,-2,0.9,-2,2v10c0,1.1,0.9,2,2,2H1c-0.55,0,-1,0.45,-1,1s0.45,1,1,1h22c0.55,0,1,-0.45,1,-1s-0.45,-1,-1,-1h-3ZM5,6h14c0.55,0,1,0.45,1,1v8c0,0.55,-0.45,1,-1,1H5c-0.55,0,-1,-0.45,-1,-1V7c0,-0.55,0.45,-1,1,-1Z").also { _piu_Computer = it }

private var _piu_ContentCopy: ImageVector? = null
val Icons.Rounded.ContentCopy: ImageVector
    get() = _piu_ContentCopy ?: piuVec("Rounded.ContentCopy", autoMirror = false, evenOdd = false, "M15,20H5V7c0,-0.55,-0.45,-1,-1,-1h0C3.45,6,3,6.45,3,7v13c0,1.1,0.9,2,2,2h10c0.55,0,1,-0.45,1,-1v0C16,20.45,15.55,20,15,20ZM20,16V4c0,-1.1,-0.9,-2,-2,-2H9C7.9,2,7,2.9,7,4v12c0,1.1,0.9,2,2,2h9C19.1,18,20,17.1,20,16ZM18,16H9V4h9V16Z").also { _piu_ContentCopy = it }

private var _piu_DeleteOutline: ImageVector? = null
val Icons.Rounded.DeleteOutline: ImageVector
    get() = _piu_DeleteOutline ?: piuVec("Rounded.DeleteOutline", autoMirror = false, evenOdd = false, "M6,19c0,1.1,0.9,2,2,2h8c1.1,0,2,-0.9,2,-2L18,9c0,-1.1,-0.9,-2,-2,-2L8,7c-1.1,0,-2,0.9,-2,2v10ZM9,9h6c0.55,0,1,0.45,1,1v8c0,0.55,-0.45,1,-1,1L9,19c-0.55,0,-1,-0.45,-1,-1v-8c0,-0.55,0.45,-1,1,-1ZM15.5,4l-0.71,-0.71c-0.18,-0.18,-0.44,-0.29,-0.7,-0.29L9.91,3c-0.26,0,-0.52,0.11,-0.7,0.29L8.5,4L6,4c-0.55,0,-1,0.45,-1,1s0.45,1,1,1h12c0.55,0,1,-0.45,1,-1s-0.45,-1,-1,-1h-2.5Z").also { _piu_DeleteOutline = it }

private var _piu_Description: ImageVector? = null
val Icons.Rounded.Description: ImageVector
    get() = _piu_Description ?: piuVec("Rounded.Description", autoMirror = false, evenOdd = false, "M14.59,2.59c-0.38,-0.38,-0.89,-0.59,-1.42,-0.59L6,2c-1.1,0,-2,0.9,-2,2v16c0,1.1,0.89,2,1.99,2L18,22c1.1,0,2,-0.9,2,-2L20,8.83c0,-0.53,-0.21,-1.04,-0.59,-1.41l-4.82,-4.83ZM15,18L9,18c-0.55,0,-1,-0.45,-1,-1s0.45,-1,1,-1h6c0.55,0,1,0.45,1,1s-0.45,1,-1,1ZM15,14L9,14c-0.55,0,-1,-0.45,-1,-1s0.45,-1,1,-1h6c0.55,0,1,0.45,1,1s-0.45,1,-1,1ZM13,8L13,3.5L18.5,9L14,9c-0.55,0,-1,-0.45,-1,-1Z").also { _piu_Description = it }

private var _piu_DoneAll: ImageVector? = null
val Icons.Rounded.DoneAll: ImageVector
    get() = _piu_DoneAll ?: piuVec("Rounded.DoneAll", autoMirror = false, evenOdd = false, "M17.3,6.3c-0.39,-0.39,-1.02,-0.39,-1.41,0l-5.64,5.64l1.41,1.41L17.3,7.7c0.38,-0.38,0.38,-1.02,0,-1.4ZM21.54,6.29l-9.88,9.88l-3.48,-3.47c-0.39,-0.39,-1.02,-0.39,-1.41,0c-0.39,0.39,-0.39,1.02,0,1.41l4.18,4.18c0.39,0.39,1.02,0.39,1.41,0L22.95,7.71c0.39,-0.39,0.39,-1.02,0,-1.41h-0.01c-0.38,-0.4,-1.01,-0.4,-1.4,-0.01ZM1.12,14.12L5.3,18.3c0.39,0.39,1.02,0.39,1.41,0l0.7,-0.7l-4.88,-4.9c-0.39,-0.39,-1.02,-0.39,-1.41,0c-0.39,0.39,-0.39,1.03,0,1.42Z").also { _piu_DoneAll = it }

private var _piu_EmojiEvents: ImageVector? = null
val Icons.Rounded.EmojiEvents: ImageVector
    get() = _piu_EmojiEvents ?: piuVec("Rounded.EmojiEvents", autoMirror = false, evenOdd = false, "M19,5h-2V4c0,-0.55,-0.45,-1,-1,-1H8C7.45,3,7,3.45,7,4v1H5C3.9,5,3,5.9,3,7v1c0,2.55,1.92,4.63,4.39,4.94c0.63,1.5,1.98,2.63,3.61,2.96V19H8c-0.55,0,-1,0.45,-1,1v0c0,0.55,0.45,1,1,1h8c0.55,0,1,-0.45,1,-1v0c0,-0.55,-0.45,-1,-1,-1h-3v-3.1c1.63,-0.33,2.98,-1.46,3.61,-2.96C19.08,12.63,21,10.55,21,8V7C21,5.9,20.1,5,19,5ZM5,8V7h2v3.82C5.84,10.4,5,9.3,5,8ZM19,8c0,1.3,-0.84,2.4,-2,2.82V7h2V8Z").also { _piu_EmojiEvents = it }

private var _piu_ErrorOutline: ImageVector? = null
val Icons.Rounded.ErrorOutline: ImageVector
    get() = _piu_ErrorOutline ?: piuVec("Rounded.ErrorOutline", autoMirror = false, evenOdd = false, "M12,7c0.55,0,1,0.45,1,1v4c0,0.55,-0.45,1,-1,1s-1,-0.45,-1,-1L11,8c0,-0.55,0.45,-1,1,-1ZM11.99,2C6.47,2,2,6.48,2,12s4.47,10,9.99,10C17.52,22,22,17.52,22,12S17.52,2,11.99,2ZM12,20c-4.42,0,-8,-3.58,-8,-8s3.58,-8,8,-8s8,3.58,8,8s-3.58,8,-8,8ZM13,17h-2v-2h2v2Z").also { _piu_ErrorOutline = it }

private var _piu_ExpandLess: ImageVector? = null
val Icons.Rounded.ExpandLess: ImageVector
    get() = _piu_ExpandLess ?: piuVec("Rounded.ExpandLess", autoMirror = false, evenOdd = false, "M11.29,8.71L6.7,13.3c-0.39,0.39,-0.39,1.02,0,1.41c0.39,0.39,1.02,0.39,1.41,0L12,10.83l3.88,3.88c0.39,0.39,1.02,0.39,1.41,0c0.39,-0.39,0.39,-1.02,0,-1.41L12.7,8.71c-0.38,-0.39,-1.02,-0.39,-1.41,0Z").also { _piu_ExpandLess = it }

private var _piu_ExpandMore: ImageVector? = null
val Icons.Rounded.ExpandMore: ImageVector
    get() = _piu_ExpandMore ?: piuVec("Rounded.ExpandMore", autoMirror = false, evenOdd = false, "M15.88,9.29L12,13.17L8.12,9.29c-0.39,-0.39,-1.02,-0.39,-1.41,0c-0.39,0.39,-0.39,1.02,0,1.41l4.59,4.59c0.39,0.39,1.02,0.39,1.41,0l4.59,-4.59c0.39,-0.39,0.39,-1.02,0,-1.41c-0.39,-0.38,-1.03,-0.39,-1.42,0Z").also { _piu_ExpandMore = it }

private var _piu_FolderOpen: ImageVector? = null
val Icons.Rounded.FolderOpen: ImageVector
    get() = _piu_FolderOpen ?: piuVec("Rounded.FolderOpen", autoMirror = false, evenOdd = false, "M20,6h-8l-1.41,-1.41C10.21,4.21,9.7,4,9.17,4L4,4c-1.1,0,-1.99,0.9,-1.99,2L2,18c0,1.1,0.9,2,2,2h16c1.1,0,2,-0.9,2,-2L22,8c0,-1.1,-0.9,-2,-2,-2ZM19,18L5,18c-0.55,0,-1,-0.45,-1,-1L4,9c0,-0.55,0.45,-1,1,-1h14c0.55,0,1,0.45,1,1v8c0,0.55,-0.45,1,-1,1Z").also { _piu_FolderOpen = it }

private var _piu_FormatListBulleted: ImageVector? = null
val Icons.Rounded.FormatListBulleted: ImageVector
    get() = _piu_FormatListBulleted ?: piuVec("Rounded.FormatListBulleted", autoMirror = false, evenOdd = false, "M4,10.5c-0.83,0,-1.5,0.67,-1.5,1.5s0.67,1.5,1.5,1.5s1.5,-0.67,1.5,-1.5s-0.67,-1.5,-1.5,-1.5ZM4,4.5c-0.83,0,-1.5,0.67,-1.5,1.5S3.17,7.5,4,7.5S5.5,6.83,5.5,6S4.83,4.5,4,4.5ZM4,16.5c-0.83,0,-1.5,0.68,-1.5,1.5s0.68,1.5,1.5,1.5s1.5,-0.68,1.5,-1.5s-0.67,-1.5,-1.5,-1.5ZM8,19h12c0.55,0,1,-0.45,1,-1s-0.45,-1,-1,-1L8,17c-0.55,0,-1,0.45,-1,1s0.45,1,1,1ZM8,13h12c0.55,0,1,-0.45,1,-1s-0.45,-1,-1,-1L8,11c-0.55,0,-1,0.45,-1,1s0.45,1,1,1ZM7,6c0,0.55,0.45,1,1,1h12c0.55,0,1,-0.45,1,-1s-0.45,-1,-1,-1L8,5c-0.55,0,-1,0.45,-1,1Z").also { _piu_FormatListBulleted = it }

private var _piu_Forum: ImageVector? = null
val Icons.Rounded.Forum: ImageVector
    get() = _piu_Forum ?: piuVec("Rounded.Forum", autoMirror = false, evenOdd = false, "M20,6h-1v8c0,0.55,-0.45,1,-1,1L6,15v1c0,1.1,0.9,2,2,2h10l4,4L22,8c0,-1.1,-0.9,-2,-2,-2ZM17,11L17,4c0,-1.1,-0.9,-2,-2,-2L4,2c-1.1,0,-2,0.9,-2,2v13l4,-4h9c1.1,0,2,-0.9,2,-2Z").also { _piu_Forum = it }

private var _piu_Group: ImageVector? = null
val Icons.Rounded.Group: ImageVector
    get() = _piu_Group ?: piuVec("Rounded.Group", autoMirror = false, evenOdd = false, "M16,11c1.66,0,2.99,-1.34,2.99,-3S17.66,5,16,5s-3,1.34,-3,3s1.34,3,3,3ZM8,11c1.66,0,2.99,-1.34,2.99,-3S9.66,5,8,5S5,6.34,5,8s1.34,3,3,3ZM8,13c-2.33,0,-7,1.17,-7,3.5L1,18c0,0.55,0.45,1,1,1h12c0.55,0,1,-0.45,1,-1v-1.5c0,-2.33,-4.67,-3.5,-7,-3.5ZM16,13c-0.29,0,-0.62,0.02,-0.97,0.05c0.02,0.01,0.03,0.03,0.04,0.04c1.14,0.83,1.93,1.94,1.93,3.41L17,18c0,0.35,-0.07,0.69,-0.18,1L22,19c0.55,0,1,-0.45,1,-1v-1.5c0,-2.33,-4.67,-3.5,-7,-3.5Z").also { _piu_Group = it }

private var _piu_GroupAdd: ImageVector? = null
val Icons.Rounded.GroupAdd: ImageVector
    get() = _piu_GroupAdd ?: piuVec("Rounded.GroupAdd", autoMirror = false, evenOdd = false, "M22,9V8c0,-0.55,-0.45,-1,-1,-1h0c-0.55,0,-1,0.45,-1,1v1h-1c-0.55,0,-1,0.45,-1,1v0c0,0.55,0.45,1,1,1h1v1c0,0.55,0.45,1,1,1h0c0.55,0,1,-0.45,1,-1v-1h1c0.55,0,1,-0.45,1,-1v0c0,-0.55,-0.45,-1,-1,-1H22Z", "M8,12c2.21,0,4,-1.79,4,-4s-1.79,-4,-4,-4S4,5.79,4,8S5.79,12,8,12Z", "M8,13c-2.67,0,-8,1.34,-8,4v3h16v-3C16,14.34,10.67,13,8,13Z", "M12.51,4.05C13.43,5.11,14,6.49,14,8s-0.57,2.89,-1.49,3.95C14.47,11.7,16,10.04,16,8S14.47,4.3,12.51,4.05Z", "M16.53,13.83C17.42,14.66,18,15.7,18,17v3h2v-3C20,15.55,18.41,14.49,16.53,13.83Z").also { _piu_GroupAdd = it }

private var _piu_Groups: ImageVector? = null
val Icons.Rounded.Groups: ImageVector
    get() = _piu_Groups ?: piuVec("Rounded.Groups", autoMirror = false, evenOdd = false, "M12,12.75c1.63,0,3.07,0.39,4.24,0.9c1.08,0.48,1.76,1.56,1.76,2.73L18,17c0,0.55,-0.45,1,-1,1H7c-0.55,0,-1,-0.45,-1,-1l0,-0.61c0,-1.18,0.68,-2.26,1.76,-2.73C8.93,13.14,10.37,12.75,12,12.75ZM4,13c1.1,0,2,-0.9,2,-2c0,-1.1,-0.9,-2,-2,-2s-2,0.9,-2,2C2,12.1,2.9,13,4,13ZM5.13,14.1C4.76,14.04,4.39,14,4,14c-0.99,0,-1.93,0.21,-2.78,0.58C0.48,14.9,0,15.62,0,16.43L0,17c0,0.55,0.45,1,1,1l3.5,0v-1.61C4.5,15.56,4.73,14.78,5.13,14.1ZM20,13c1.1,0,2,-0.9,2,-2c0,-1.1,-0.9,-2,-2,-2s-2,0.9,-2,2C18,12.1,18.9,13,20,13ZM24,16.43c0,-0.81,-0.48,-1.53,-1.22,-1.85C21.93,14.21,20.99,14,20,14c-0.39,0,-0.76,0.04,-1.13,0.1c0.4,0.68,0.63,1.46,0.63,2.29V18l3.5,0c0.55,0,1,-0.45,1,-1L24,16.43ZM12,6c1.66,0,3,1.34,3,3c0,1.66,-1.34,3,-3,3s-3,-1.34,-3,-3C9,7.34,10.34,6,12,6Z").also { _piu_Groups = it }

private var _piu_History: ImageVector? = null
val Icons.Rounded.History: ImageVector
    get() = _piu_History ?: piuVec("Rounded.History", autoMirror = false, evenOdd = false, "M13.26,3C8.17,2.86,4,6.95,4,12L2.21,12c-0.45,0,-0.67,0.54,-0.35,0.85l2.79,2.8c0.2,0.2,0.51,0.2,0.71,0l2.79,-2.8c0.31,-0.31,0.09,-0.85,-0.36,-0.85L6,12c0,-3.9,3.18,-7.05,7.1,-7c3.72,0.05,6.85,3.18,6.9,6.9c0.05,3.91,-3.1,7.1,-7,7.1c-1.61,0,-3.1,-0.55,-4.28,-1.48c-0.4,-0.31,-0.96,-0.28,-1.32,0.08c-0.42,0.42,-0.39,1.13,0.08,1.49C9,20.29,10.91,21,13,21c5.05,0,9.14,-4.17,9,-9.26c-0.13,-4.69,-4.05,-8.61,-8.74,-8.74ZM12.75,8c-0.41,0,-0.75,0.34,-0.75,0.75v3.68c0,0.35,0.19,0.68,0.49,0.86l3.12,1.85c0.36,0.21,0.82,0.09,1.03,-0.26c0.21,-0.36,0.09,-0.82,-0.26,-1.03l-2.88,-1.71v-3.4c0,-0.4,-0.34,-0.74,-0.75,-0.74Z").also { _piu_History = it }

private var _piu_Image: ImageVector? = null
val Icons.Rounded.Image: ImageVector
    get() = _piu_Image ?: piuVec("Rounded.Image", autoMirror = false, evenOdd = false, "M21,19V5c0,-1.1,-0.9,-2,-2,-2H5c-1.1,0,-2,0.9,-2,2v14c0,1.1,0.9,2,2,2h14c1.1,0,2,-0.9,2,-2ZM8.9,13.98l2.1,2.53l3.1,-3.99c0.2,-0.26,0.6,-0.26,0.8,0.01l3.51,4.68c0.25,0.33,0.01,0.8,-0.4,0.8H6.02c-0.42,0,-0.65,-0.48,-0.39,-0.81L8.12,14c0.19,-0.26,0.57,-0.27,0.78,-0.02Z").also { _piu_Image = it }

private var _piu_Language: ImageVector? = null
val Icons.Rounded.Language: ImageVector
    get() = _piu_Language ?: piuVec("Rounded.Language", autoMirror = false, evenOdd = false, "M11.99,2C6.47,2,2,6.48,2,12s4.47,10,9.99,10C17.52,22,22,17.52,22,12S17.52,2,11.99,2ZM18.92,8h-2.95c-0.32,-1.25,-0.78,-2.45,-1.38,-3.56c1.84,0.63,3.37,1.91,4.33,3.56ZM12,4.04c0.83,1.2,1.48,2.53,1.91,3.96h-3.82c0.43,-1.43,1.08,-2.76,1.91,-3.96ZM4.26,14C4.1,13.36,4,12.69,4,12s0.1,-1.36,0.26,-2h3.38c-0.08,0.66,-0.14,1.32,-0.14,2s0.06,1.34,0.14,2L4.26,14ZM5.08,16h2.95c0.32,1.25,0.78,2.45,1.38,3.56c-1.84,-0.63,-3.37,-1.9,-4.33,-3.56ZM8.03,8L5.08,8c0.96,-1.66,2.49,-2.93,4.33,-3.56C8.81,5.55,8.35,6.75,8.03,8ZM12,19.96c-0.83,-1.2,-1.48,-2.53,-1.91,-3.96h3.82c-0.43,1.43,-1.08,2.76,-1.91,3.96ZM14.34,14L9.66,14c-0.09,-0.66,-0.16,-1.32,-0.16,-2s0.07,-1.35,0.16,-2h4.68c0.09,0.65,0.16,1.32,0.16,2s-0.07,1.34,-0.16,2ZM14.59,19.56c0.6,-1.11,1.06,-2.31,1.38,-3.56h2.95c-0.96,1.65,-2.49,2.93,-4.33,3.56ZM16.36,14c0.08,-0.66,0.14,-1.32,0.14,-2s-0.06,-1.34,-0.14,-2h3.38c0.16,0.64,0.26,1.31,0.26,2s-0.1,1.36,-0.26,2h-3.38Z").also { _piu_Language = it }

private var _piu_Lightbulb: ImageVector? = null
val Icons.Rounded.Lightbulb: ImageVector
    get() = _piu_Lightbulb ?: piuVec("Rounded.Lightbulb", autoMirror = false, evenOdd = false, "M12,22c1.1,0,2,-0.9,2,-2h-4C10,21.1,10.9,22,12,22Z", "M9,19h6c0.55,0,1,-0.45,1,-1v0c0,-0.55,-0.45,-1,-1,-1H9c-0.55,0,-1,0.45,-1,1v0C8,18.55,8.45,19,9,19Z", "M12,2C7.86,2,4.5,5.36,4.5,9.5c0,3.82,2.66,5.86,3.77,6.5h7.46c1.11,-0.64,3.77,-2.68,3.77,-6.5C19.5,5.36,16.14,2,12,2Z").also { _piu_Lightbulb = it }

private var _piu_Link: ImageVector? = null
val Icons.Rounded.Link: ImageVector
    get() = _piu_Link ?: piuVec("Rounded.Link", autoMirror = false, evenOdd = false, "M17,7h-3c-0.55,0,-1,0.45,-1,1s0.45,1,1,1h3c1.65,0,3,1.35,3,3s-1.35,3,-3,3h-3c-0.55,0,-1,0.45,-1,1c0,0.55,0.45,1,1,1h3c2.76,0,5,-2.24,5,-5S19.76,7,17,7ZM8,12c0,0.55,0.45,1,1,1h6c0.55,0,1,-0.45,1,-1s-0.45,-1,-1,-1H9C8.45,11,8,11.45,8,12ZM10,15H7c-1.65,0,-3,-1.35,-3,-3s1.35,-3,3,-3h3c0.55,0,1,-0.45,1,-1s-0.45,-1,-1,-1H7c-2.76,0,-5,2.24,-5,5s2.24,5,5,5h3c0.55,0,1,-0.45,1,-1C11,15.45,10.55,15,10,15Z").also { _piu_Link = it }

private var _piu_LocalFireDepartment: ImageVector? = null
val Icons.Rounded.LocalFireDepartment: ImageVector
    get() = _piu_LocalFireDepartment ?: piuVec("Rounded.LocalFireDepartment", autoMirror = false, evenOdd = false, "M12,12.9l-2.03,2c-0.46,0.46,-0.82,1.03,-0.93,1.67C8.74,18.41,10.18,20,12,20s3.26,-1.59,2.96,-3.42c-0.11,-0.64,-0.46,-1.22,-0.93,-1.67L12,12.9Z", "M15.56,6.55L15.56,6.55C14.38,8.02,12,7.19,12,5.3V3.77c0,-0.8,-0.89,-1.28,-1.55,-0.84C8.12,4.49,4,7.97,4,13c0,2.92,1.56,5.47,3.89,6.86c-0.71,-1.02,-1.06,-2.31,-0.81,-3.68c0.19,-1.04,0.75,-1.98,1.51,-2.72l2.71,-2.67c0.39,-0.38,1.01,-0.38,1.4,0l2.73,2.69c0.74,0.73,1.3,1.65,1.48,2.68c0.25,1.36,-0.07,2.64,-0.77,3.66c1.89,-1.15,3.29,-3.06,3.71,-5.3c0.61,-3.27,-0.81,-6.37,-3.22,-8.1C16.3,6.17,15.83,6.22,15.56,6.55Z").also { _piu_LocalFireDepartment = it }

private var _piu_MenuBook: ImageVector? = null
val Icons.Rounded.MenuBook: ImageVector
    get() = _piu_MenuBook ?: piuVec("Rounded.MenuBook", autoMirror = false, evenOdd = false, "M17.5,4.5c-1.95,0,-4.05,0.4,-5.5,1.5c-1.45,-1.1,-3.55,-1.5,-5.5,-1.5c-1.45,0,-2.99,0.22,-4.28,0.79C1.49,5.62,1,6.33,1,7.14l0,11.28c0,1.3,1.22,2.26,2.48,1.94C4.46,20.11,5.5,20,6.5,20c1.56,0,3.22,0.26,4.56,0.92c0.6,0.3,1.28,0.3,1.87,0c1.34,-0.67,3,-0.92,4.56,-0.92c1,0,2.04,0.11,3.02,0.36c1.26,0.33,2.48,-0.63,2.48,-1.94l0,-11.28c0,-0.81,-0.49,-1.52,-1.22,-1.85C20.49,4.72,18.95,4.5,17.5,4.5ZM21,17.23c0,0.63,-0.58,1.09,-1.2,0.98c-0.75,-0.14,-1.53,-0.2,-2.3,-0.2c-1.7,0,-4.15,0.65,-5.5,1.5V8c1.35,-0.85,3.8,-1.5,5.5,-1.5c0.92,0,1.83,0.09,2.7,0.28c0.46,0.1,0.8,0.51,0.8,0.98V17.23Z", "M13.98,11.01c-0.32,0,-0.61,-0.2,-0.71,-0.52c-0.13,-0.39,0.09,-0.82,0.48,-0.94c1.54,-0.5,3.53,-0.66,5.36,-0.45c0.41,0.05,0.71,0.42,0.66,0.83c-0.05,0.41,-0.42,0.71,-0.83,0.66c-1.62,-0.19,-3.39,-0.04,-4.73,0.39C14.13,10.99,14.05,11.01,13.98,11.01Z", "M13.98,13.67c-0.32,0,-0.61,-0.2,-0.71,-0.52c-0.13,-0.39,0.09,-0.82,0.48,-0.94c1.53,-0.5,3.53,-0.66,5.36,-0.45c0.41,0.05,0.71,0.42,0.66,0.83c-0.05,0.41,-0.42,0.71,-0.83,0.66c-1.62,-0.19,-3.39,-0.04,-4.73,0.39C14.13,13.66,14.05,13.67,13.98,13.67Z", "M13.98,16.33c-0.32,0,-0.61,-0.2,-0.71,-0.52c-0.13,-0.39,0.09,-0.82,0.48,-0.94c1.53,-0.5,3.53,-0.66,5.36,-0.45c0.41,0.05,0.71,0.42,0.66,0.83c-0.05,0.41,-0.42,0.7,-0.83,0.66c-1.62,-0.19,-3.39,-0.04,-4.73,0.39C14.13,16.32,14.05,16.33,13.98,16.33Z").also { _piu_MenuBook = it }

private var _piu_NotificationsActive: ImageVector? = null
val Icons.Rounded.NotificationsActive: ImageVector
    get() = _piu_NotificationsActive ?: piuVec("Rounded.NotificationsActive", autoMirror = false, evenOdd = false, "M18,16v-5c0,-3.07,-1.64,-5.64,-4.5,-6.32L13.5,4c0,-0.83,-0.68,-1.5,-1.51,-1.5S10.5,3.17,10.5,4v0.68C7.63,5.36,6,7.92,6,11v5l-1.3,1.29c-0.63,0.63,-0.19,1.71,0.7,1.71h13.17c0.89,0,1.34,-1.08,0.71,-1.71L18,16ZM11.99,22c1.1,0,2,-0.9,2,-2h-4c0,1.1,0.89,2,2,2ZM6.77,4.73c0.42,-0.38,0.43,-1.03,0.03,-1.43c-0.38,-0.38,-1,-0.39,-1.39,-0.02C3.7,4.84,2.52,6.96,2.14,9.34c-0.09,0.61,0.38,1.16,1,1.16c0.48,0,0.9,-0.35,0.98,-0.83c0.3,-1.94,1.26,-3.67,2.65,-4.94ZM18.6,3.28c-0.4,-0.37,-1.02,-0.36,-1.4,0.02c-0.4,0.4,-0.38,1.04,0.03,1.42c1.38,1.27,2.35,3,2.65,4.94c0.07,0.48,0.49,0.83,0.98,0.83c0.61,0,1.09,-0.55,0.99,-1.16c-0.38,-2.37,-1.55,-4.48,-3.25,-6.05Z").also { _piu_NotificationsActive = it }

private var _piu_Palette: ImageVector? = null
val Icons.Rounded.Palette: ImageVector
    get() = _piu_Palette ?: piuVec("Rounded.Palette", autoMirror = false, evenOdd = false, "M12,2C6.49,2,2,6.49,2,12s4.49,10,10,10c1.38,0,2.5,-1.12,2.5,-2.5c0,-0.61,-0.23,-1.2,-0.64,-1.67c-0.08,-0.1,-0.13,-0.21,-0.13,-0.33c0,-0.28,0.22,-0.5,0.5,-0.5H16c3.31,0,6,-2.69,6,-6C22,6.04,17.51,2,12,2ZM17.5,13c-0.83,0,-1.5,-0.67,-1.5,-1.5c0,-0.83,0.67,-1.5,1.5,-1.5s1.5,0.67,1.5,1.5C19,12.33,18.33,13,17.5,13ZM14.5,9C13.67,9,13,8.33,13,7.5C13,6.67,13.67,6,14.5,6S16,6.67,16,7.5C16,8.33,15.33,9,14.5,9ZM5,11.5C5,10.67,5.67,10,6.5,10S8,10.67,8,11.5C8,12.33,7.33,13,6.5,13S5,12.33,5,11.5ZM11,7.5C11,8.33,10.33,9,9.5,9S8,8.33,8,7.5C8,6.67,8.67,6,9.5,6S11,6.67,11,7.5Z").also { _piu_Palette = it }

private var _piu_PersonAdd: ImageVector? = null
val Icons.Rounded.PersonAdd: ImageVector
    get() = _piu_PersonAdd ?: piuVec("Rounded.PersonAdd", autoMirror = false, evenOdd = false, "M15,12c2.21,0,4,-1.79,4,-4s-1.79,-4,-4,-4s-4,1.79,-4,4s1.79,4,4,4ZM6,10L6,8c0,-0.55,-0.45,-1,-1,-1s-1,0.45,-1,1v2L2,10c-0.55,0,-1,0.45,-1,1s0.45,1,1,1h2v2c0,0.55,0.45,1,1,1s1,-0.45,1,-1v-2h2c0.55,0,1,-0.45,1,-1s-0.45,-1,-1,-1L6,10ZM15,14c-2.67,0,-8,1.34,-8,4v1c0,0.55,0.45,1,1,1h14c0.55,0,1,-0.45,1,-1v-1c0,-2.66,-5.33,-4,-8,-4Z").also { _piu_PersonAdd = it }

private var _piu_PictureAsPdf: ImageVector? = null
val Icons.Rounded.PictureAsPdf: ImageVector
    get() = _piu_PictureAsPdf ?: piuVec("Rounded.PictureAsPdf", autoMirror = false, evenOdd = false, "M20,2L8,2c-1.1,0,-2,0.9,-2,2v12c0,1.1,0.9,2,2,2h12c1.1,0,2,-0.9,2,-2L22,4c0,-1.1,-0.9,-2,-2,-2ZM11.5,9.5c0,0.83,-0.67,1.5,-1.5,1.5L9,11v1.25c0,0.41,-0.34,0.75,-0.75,0.75s-0.75,-0.34,-0.75,-0.75L7.5,8c0,-0.55,0.45,-1,1,-1L10,7c0.83,0,1.5,0.67,1.5,1.5v1ZM16.5,11.5c0,0.83,-0.67,1.5,-1.5,1.5h-2c-0.28,0,-0.5,-0.22,-0.5,-0.5v-5c0,-0.28,0.22,-0.5,0.5,-0.5h2c0.83,0,1.5,0.67,1.5,1.5v3ZM20.5,7.75c0,0.41,-0.34,0.75,-0.75,0.75L19,8.5v1h0.75c0.41,0,0.75,0.34,0.75,0.75s-0.34,0.75,-0.75,0.75L19,11v1.25c0,0.41,-0.34,0.75,-0.75,0.75s-0.75,-0.34,-0.75,-0.75L17.5,8c0,-0.55,0.45,-1,1,-1h1.25c0.41,0,0.75,0.34,0.75,0.75ZM9,9.5h1v-1L9,8.5v1ZM3,6c-0.55,0,-1,0.45,-1,1v13c0,1.1,0.9,2,2,2h13c0.55,0,1,-0.45,1,-1s-0.45,-1,-1,-1L5,20c-0.55,0,-1,-0.45,-1,-1L4,7c0,-0.55,-0.45,-1,-1,-1ZM14,11.5h1v-3h-1v3Z").also { _piu_PictureAsPdf = it }

private var _piu_PrivacyTip: ImageVector? = null
val Icons.Rounded.PrivacyTip: ImageVector
    get() = _piu_PrivacyTip ?: piuVec("Rounded.PrivacyTip", autoMirror = false, evenOdd = false, "M4.19,4.47C3.47,4.79,3,5.51,3,6.3V11c0,5.55,3.84,10.74,9,12c5.16,-1.26,9,-6.45,9,-12V6.3c0,-0.79,-0.47,-1.51,-1.19,-1.83l-7,-3.11c-0.52,-0.23,-1.11,-0.23,-1.62,0L4.19,4.47ZM12,7L12,7c0.55,0,1,0.45,1,1v0c0,0.55,-0.45,1,-1,1h0c-0.55,0,-1,-0.45,-1,-1v0C11,7.45,11.45,7,12,7ZM12,11L12,11c0.55,0,1,0.45,1,1v4c0,0.55,-0.45,1,-1,1h0c-0.55,0,-1,-0.45,-1,-1v-4C11,11.45,11.45,11,12,11Z").also { _piu_PrivacyTip = it }

private var _piu_Psychology: ImageVector? = null
val Icons.Rounded.Psychology: ImageVector
    get() = _piu_Psychology ?: piuVec("Rounded.Psychology", autoMirror = false, evenOdd = false, "M13,8.57c-0.79,0,-1.43,0.64,-1.43,1.43s0.64,1.43,1.43,1.43s1.43,-0.64,1.43,-1.43S13.79,8.57,13,8.57Z", "M13.21,3c-3.84,-0.11,-7,2.87,-7.19,6.64L4.1,12.2C3.85,12.53,4.09,13,4.5,13H6v3c0,1.1,0.9,2,2,2h1v2c0,0.55,0.45,1,1,1h5c0.55,0,1,-0.45,1,-1v-3.68c2.44,-1.16,4.1,-3.68,4,-6.58C19.86,6.12,16.82,3.11,13.21,3ZM16,10c0,0.13,-0.01,0.26,-0.02,0.39l0.83,0.66c0.08,0.06,0.1,0.16,0.05,0.25l-0.8,1.39c-0.05,0.09,-0.16,0.12,-0.24,0.09l-0.99,-0.4c-0.21,0.16,-0.43,0.29,-0.67,0.39L14,13.83c-0.01,0.1,-0.1,0.17,-0.2,0.17h-1.6c-0.1,0,-0.18,-0.07,-0.2,-0.17l-0.15,-1.06c-0.25,-0.1,-0.47,-0.23,-0.68,-0.39l-0.99,0.4c-0.09,0.03,-0.2,0,-0.25,-0.09l-0.8,-1.39c-0.05,-0.08,-0.03,-0.19,0.05,-0.25l0.84,-0.66C10.01,10.26,10,10.13,10,10c0,-0.13,0.02,-0.27,0.04,-0.39L9.19,8.95c-0.08,-0.06,-0.1,-0.16,-0.05,-0.26l0.8,-1.38c0.05,-0.09,0.15,-0.12,0.24,-0.09l1,0.4c0.2,-0.15,0.43,-0.29,0.67,-0.39l0.15,-1.06C12.02,6.07,12.1,6,12.2,6h1.6c0.1,0,0.18,0.07,0.2,0.17l0.15,1.06c0.24,0.1,0.46,0.23,0.67,0.39l1,-0.4c0.09,-0.03,0.2,0,0.24,0.09l0.8,1.38c0.05,0.09,0.03,0.2,-0.05,0.26l-0.85,0.66C15.99,9.73,16,9.86,16,10Z").also { _piu_Psychology = it }

private var _piu_Public: ImageVector? = null
val Icons.Rounded.Public: ImageVector
    get() = _piu_Public ?: piuVec("Rounded.Public", autoMirror = false, evenOdd = false, "M12,2C6.48,2,2,6.48,2,12s4.48,10,10,10s10,-4.48,10,-10S17.52,2,12,2ZM11,19.93c-3.95,-0.49,-7,-3.85,-7,-7.93c0,-0.62,0.08,-1.21,0.21,-1.79L9,15v1c0,1.1,0.9,2,2,2v1.93ZM17.9,17.39c-0.26,-0.81,-1,-1.39,-1.9,-1.39h-1v-3c0,-0.55,-0.45,-1,-1,-1L8,12v-2h2c0.55,0,1,-0.45,1,-1L11,7h2c1.1,0,2,-0.9,2,-2v-0.41c2.93,1.19,5,4.06,5,7.41c0,2.08,-0.8,3.97,-2.1,5.39Z").also { _piu_Public = it }

private var _piu_Quiz: ImageVector? = null
val Icons.Rounded.Quiz: ImageVector
    get() = _piu_Quiz ?: piuVec("Rounded.Quiz", autoMirror = false, evenOdd = false, "M17,20H4V7c0,-0.55,-0.45,-1,-1,-1S2,6.45,2,7v13c0,1.1,0.9,2,2,2h13c0.55,0,1,-0.45,1,-1S17.55,20,17,20Z", "M20,2H8C6.9,2,6,2.9,6,4v12c0,1.1,0.9,2,2,2h12c1.1,0,2,-0.9,2,-2V4C22,2.9,21.1,2,20,2ZM14.01,15c-0.59,0,-1.05,-0.47,-1.05,-1.05c0,-0.59,0.47,-1.04,1.05,-1.04c0.59,0,1.04,0.45,1.04,1.04C15.04,14.53,14.6,15,14.01,15ZM16.51,8.83c-0.63,0.93,-1.23,1.21,-1.56,1.81c-0.08,0.14,-0.13,0.26,-0.16,0.49c-0.05,0.39,-0.36,0.68,-0.75,0.68h-0.03c-0.44,0,-0.79,-0.38,-0.75,-0.82c0.03,-0.28,0.09,-0.57,0.25,-0.84c0.41,-0.73,1.18,-1.16,1.63,-1.8c0.48,-0.68,0.21,-1.94,-1.14,-1.94c-0.61,0,-1.01,0.32,-1.26,0.7c-0.19,0.29,-0.57,0.39,-0.89,0.25l0,0c-0.42,-0.18,-0.6,-0.7,-0.34,-1.07C12.02,5.55,12.87,5,13.99,5c1.23,0,2.08,0.56,2.51,1.26C16.87,6.87,17.08,7.99,16.51,8.83Z").also { _piu_Quiz = it }

private var _piu_RadioButtonUnchecked: ImageVector? = null
val Icons.Rounded.RadioButtonUnchecked: ImageVector
    get() = _piu_RadioButtonUnchecked ?: piuVec("Rounded.RadioButtonUnchecked", autoMirror = false, evenOdd = false, "M12,2C6.48,2,2,6.48,2,12s4.48,10,10,10s10,-4.48,10,-10S17.52,2,12,2ZM12,20c-4.42,0,-8,-3.58,-8,-8s3.58,-8,8,-8s8,3.58,8,8s-3.58,8,-8,8Z").also { _piu_RadioButtonUnchecked = it }

private var _piu_Replay: ImageVector? = null
val Icons.Rounded.Replay: ImageVector
    get() = _piu_Replay ?: piuVec("Rounded.Replay", autoMirror = false, evenOdd = false, "M12,5V2.21c0,-0.45,-0.54,-0.67,-0.85,-0.35l-3.8,3.79c-0.2,0.2,-0.2,0.51,0,0.71l3.79,3.79c0.32,0.31,0.86,0.09,0.86,-0.36V7c3.73,0,6.68,3.42,5.86,7.29c-0.47,2.27,-2.31,4.1,-4.57,4.57c-3.57,0.75,-6.75,-1.7,-7.23,-5.01c-0.07,-0.48,-0.49,-0.85,-0.98,-0.85c-0.6,0,-1.08,0.53,-1,1.13c0.62,4.39,4.8,7.64,9.53,6.72c3.12,-0.61,5.63,-3.12,6.24,-6.24C20.84,9.48,16.94,5,12,5Z").also { _piu_Replay = it }

private var _piu_School: ImageVector? = null
val Icons.Rounded.School: ImageVector
    get() = _piu_School ?: piuVec("Rounded.School", autoMirror = false, evenOdd = false, "M5,13.18v2.81c0,0.73,0.4,1.41,1.04,1.76l5,2.73c0.6,0.33,1.32,0.33,1.92,0l5,-2.73c0.64,-0.35,1.04,-1.03,1.04,-1.76v-2.81l-6.04,3.3c-0.6,0.33,-1.32,0.33,-1.92,0L5,13.18ZM11.04,3.52l-8.43,4.6c-0.69,0.38,-0.69,1.38,0,1.76l8.43,4.6c0.6,0.33,1.32,0.33,1.92,0L21,10.09L21,16c0,0.55,0.45,1,1,1s1,-0.45,1,-1L23,9.59c0,-0.37,-0.2,-0.7,-0.52,-0.88l-9.52,-5.19c-0.6,-0.32,-1.32,-0.32,-1.92,0Z").also { _piu_School = it }

private var _piu_Science: ImageVector? = null
val Icons.Rounded.Science: ImageVector
    get() = _piu_Science ?: piuVec("Rounded.Science", autoMirror = false, evenOdd = false, "M20.54,17.73L15,11V5h1c0.55,0,1,-0.45,1,-1s-0.45,-1,-1,-1H8C7.45,3,7,3.45,7,4s0.45,1,1,1h1v6l-5.54,6.73C3.14,18.12,3,18.56,3,19c0.01,1.03,0.82,2,2,2H19c1.19,0,2,-0.97,2,-2C21,18.56,20.86,18.12,20.54,17.73Z").also { _piu_Science = it }

private var _piu_Shield: ImageVector? = null
val Icons.Rounded.Shield: ImageVector
    get() = _piu_Shield ?: piuVec("Rounded.Shield", autoMirror = false, evenOdd = false, "M11.3,2.26l-6,2.25C4.52,4.81,4,5.55,4,6.39v4.7c0,4.83,3.13,9.37,7.43,10.75c0.37,0.12,0.77,0.12,1.14,0c4.3,-1.38,7.43,-5.91,7.43,-10.75v-4.7c0,-0.83,-0.52,-1.58,-1.3,-1.87l-6,-2.25C12.25,2.09,11.75,2.09,11.3,2.26Z").also { _piu_Shield = it }

private var _piu_SportsEsports: ImageVector? = null
val Icons.Rounded.SportsEsports: ImageVector
    get() = _piu_SportsEsports ?: piuVec("Rounded.SportsEsports", autoMirror = false, evenOdd = false, "M21.58,16.09l-1.09,-7.66C20.21,6.46,18.52,5,16.53,5H7.47C5.48,5,3.79,6.46,3.51,8.43l-1.09,7.66C2.2,17.63,3.39,19,4.94,19h0c0.68,0,1.32,-0.27,1.8,-0.75L9,16h6l2.25,2.25c0.48,0.48,1.13,0.75,1.8,0.75h0C20.61,19,21.8,17.63,21.58,16.09ZM11,11H9v2H8v-2H6v-1h2V8h1v2h2V11ZM15,10c-0.55,0,-1,-0.45,-1,-1c0,-0.55,0.45,-1,1,-1s1,0.45,1,1C16,9.55,15.55,10,15,10ZM17,13c-0.55,0,-1,-0.45,-1,-1c0,-0.55,0.45,-1,1,-1s1,0.45,1,1C18,12.55,17.55,13,17,13Z").also { _piu_SportsEsports = it }

private var _piu_Stars: ImageVector? = null
val Icons.Rounded.Stars: ImageVector
    get() = _piu_Stars ?: piuVec("Rounded.Stars", autoMirror = false, evenOdd = false, "M11.99,2C6.47,2,2,6.48,2,12s4.47,10,9.99,10C17.52,22,22,17.52,22,12S17.52,2,11.99,2ZM15.22,17.39L12,15.45l-3.22,1.94c-0.38,0.23,-0.85,-0.11,-0.75,-0.54l0.85,-3.66l-2.83,-2.45c-0.33,-0.29,-0.15,-0.84,0.29,-0.88l3.74,-0.32l1.46,-3.45c0.17,-0.41,0.75,-0.41,0.92,0l1.46,3.44l3.74,0.32c0.44,0.04,0.62,0.59,0.28,0.88l-2.83,2.45l0.85,3.67c0.1,0.43,-0.36,0.77,-0.74,0.54Z").also { _piu_Stars = it }

private var _piu_Style: ImageVector? = null
val Icons.Rounded.Style: ImageVector
    get() = _piu_Style ?: piuVec("Rounded.Style", autoMirror = false, evenOdd = false, "M2.53,19.65l1.34,0.56v-9.03l-2.43,5.86c-0.41,1.02,0.08,2.19,1.09,2.61ZM22.03,15.95L17.07,3.98c-0.31,-0.75,-1.04,-1.21,-1.81,-1.23c-0.26,0,-0.53,0.04,-0.79,0.15L7.1,5.95c-0.75,0.31,-1.21,1.03,-1.23,1.8c-0.01,0.27,0.04,0.54,0.15,0.8l4.96,11.97c0.31,0.76,1.05,1.22,1.83,1.23c0.26,0,0.52,-0.05,0.77,-0.15l7.36,-3.05c1.02,-0.42,1.51,-1.59,1.09,-2.6ZM7.88,8.75c-0.55,0,-1,-0.45,-1,-1s0.45,-1,1,-1s1,0.45,1,1s-0.45,1,-1,1ZM5.88,19.75c0,1.1,0.9,2,2,2h1.45l-3.45,-8.34v6.34Z").also { _piu_Style = it }

private var _piu_Timer: ImageVector? = null
val Icons.Rounded.Timer: ImageVector
    get() = _piu_Timer ?: piuVec("Rounded.Timer", autoMirror = false, evenOdd = false, "M10,3h4c0.55,0,1,-0.45,1,-1c0,-0.55,-0.45,-1,-1,-1h-4C9.45,1,9,1.45,9,2C9,2.55,9.45,3,10,3Z", "M19.03,7.39l0.75,-0.75c0.38,-0.38,0.39,-1.01,0,-1.4c0,0,-0.01,-0.01,-0.01,-0.01c-0.39,-0.39,-1.01,-0.38,-1.4,0l-0.75,0.75C16.07,4.74,14.12,4,12,4c-4.8,0,-8.88,3.96,-9,8.76C2.87,17.84,6.94,22,12,22c4.98,0,9,-4.03,9,-9C21,10.88,20.26,8.93,19.03,7.39ZM13,13c0,0.55,-0.45,1,-1,1s-1,-0.45,-1,-1V9c0,-0.55,0.45,-1,1,-1s1,0.45,1,1V13Z").also { _piu_Timer = it }

private var _piu_Translate: ImageVector? = null
val Icons.Rounded.Translate: ImageVector
    get() = _piu_Translate ?: piuVec("Rounded.Translate", autoMirror = false, evenOdd = false, "M12.65,15.67c0.14,-0.36,0.05,-0.77,-0.23,-1.05l-2.09,-2.06l0.03,-0.03c1.74,-1.94,2.98,-4.17,3.71,-6.53h1.94c0.54,0,0.99,-0.45,0.99,-0.99v-0.02c0,-0.54,-0.45,-0.99,-0.99,-0.99L10,4L10,3c0,-0.55,-0.45,-1,-1,-1s-1,0.45,-1,1v1L1.99,4c-0.54,0,-0.99,0.45,-0.99,0.99c0,0.55,0.45,0.99,0.99,0.99h10.18C11.5,7.92,10.44,9.75,9,11.35c-0.81,-0.89,-1.49,-1.86,-2.06,-2.88c-0.16,-0.29,-0.45,-0.47,-0.78,-0.47c-0.69,0,-1.13,0.75,-0.79,1.35c0.63,1.13,1.4,2.21,2.3,3.21L3.3,16.87c-0.4,0.39,-0.4,1.03,0,1.42c0.39,0.39,1.02,0.39,1.42,0L9,14l2.02,2.02c0.51,0.51,1.38,0.32,1.63,-0.35ZM17.5,10c-0.6,0,-1.14,0.37,-1.35,0.94l-3.67,9.8c-0.24,0.61,0.22,1.26,0.87,1.26c0.39,0,0.74,-0.24,0.88,-0.61l0.89,-2.39h4.75l0.9,2.39c0.14,0.36,0.49,0.61,0.88,0.61c0.65,0,1.11,-0.65,0.88,-1.26l-3.67,-9.8c-0.22,-0.57,-0.76,-0.94,-1.36,-0.94ZM15.88,17l1.62,-4.33L19.12,17h-3.24Z").also { _piu_Translate = it }

private var _piu_UploadFile: ImageVector? = null
val Icons.Rounded.UploadFile: ImageVector
    get() = _piu_UploadFile ?: piuVec("Rounded.UploadFile", autoMirror = false, evenOdd = false, "M19.41,7.41l-4.83,-4.83C14.21,2.21,13.7,2,13.17,2H6C4.9,2,4.01,2.9,4.01,4L4,20c0,1.1,0.89,2,1.99,2H18c1.1,0,2,-0.9,2,-2V8.83C20,8.3,19.79,7.79,19.41,7.41ZM14.8,15H13v3c0,0.55,-0.45,1,-1,1s-1,-0.45,-1,-1v-3H9.21c-0.45,0,-0.67,-0.54,-0.35,-0.85l2.8,-2.79c0.2,-0.19,0.51,-0.19,0.71,0l2.79,2.79C15.46,14.46,15.24,15,14.8,15ZM14,9c-0.55,0,-1,-0.45,-1,-1V3.5L18.5,9H14Z").also { _piu_UploadFile = it }

private var _piu_Verified: ImageVector? = null
val Icons.Rounded.Verified: ImageVector
    get() = _piu_Verified ?: piuVec("Rounded.Verified", autoMirror = false, evenOdd = false, "M23,12l-2.44,-2.79l0.34,-3.69l-3.61,-0.82L15.4,1.5L12,2.96L8.6,1.5L6.71,4.69L3.1,5.5L3.44,9.2L1,12l2.44,2.79l-0.34,3.7l3.61,0.82L8.6,22.5l3.4,-1.47l3.4,1.46l1.89,-3.19l3.61,-0.82l-0.34,-3.69L23,12ZM9.38,16.01L7,13.61c-0.39,-0.39,-0.39,-1.02,0,-1.41l0.07,-0.07c0.39,-0.39,1.03,-0.39,1.42,0l1.61,1.62l5.15,-5.16c0.39,-0.39,1.03,-0.39,1.42,0l0.07,0.07c0.39,0.39,0.39,1.02,0,1.41l-5.92,5.94C10.41,16.4,9.78,16.4,9.38,16.01Z").also { _piu_Verified = it }

private var _piu_Visibility: ImageVector? = null
val Icons.Rounded.Visibility: ImageVector
    get() = _piu_Visibility ?: piuVec("Rounded.Visibility", autoMirror = false, evenOdd = false, "M12,4C7,4,2.73,7.11,1,11.5C2.73,15.89,7,19,12,19s9.27,-3.11,11,-7.5C21.27,7.11,17,4,12,4ZM12,16.5c-2.76,0,-5,-2.24,-5,-5s2.24,-5,5,-5s5,2.24,5,5s-2.24,5,-5,5ZM12,8.5c-1.66,0,-3,1.34,-3,3s1.34,3,3,3s3,-1.34,3,-3s-1.34,-3,-3,-3Z").also { _piu_Visibility = it }

private var _piu_VisibilityOff: ImageVector? = null
val Icons.Rounded.VisibilityOff: ImageVector
    get() = _piu_VisibilityOff ?: piuVec("Rounded.VisibilityOff", autoMirror = false, evenOdd = false, "M12,6.5c2.76,0,5,2.24,5,5c0,0.51,-0.1,1,-0.24,1.46l3.06,3.06c1.39,-1.23,2.49,-2.77,3.18,-4.53C21.27,7.11,17,4,12,4c-1.27,0,-2.49,0.2,-3.64,0.57l2.17,2.17c0.47,-0.14,0.96,-0.24,1.47,-0.24ZM2.71,3.16c-0.39,0.39,-0.39,1.02,0,1.41l1.97,1.97C3.06,7.83,1.77,9.53,1,11.5C2.73,15.89,7,19,12,19c1.52,0,2.97,-0.3,4.31,-0.82l2.72,2.72c0.39,0.39,1.02,0.39,1.41,0c0.39,-0.39,0.39,-1.02,0,-1.41L4.13,3.16c-0.39,-0.39,-1.03,-0.39,-1.42,0ZM12,16.5c-2.76,0,-5,-2.24,-5,-5c0,-0.77,0.18,-1.5,0.49,-2.14l1.57,1.57c-0.03,0.18,-0.06,0.37,-0.06,0.57c0,1.66,1.34,3,3,3c0.2,0,0.38,-0.03,0.57,-0.07L14.14,16c-0.65,0.32,-1.37,0.5,-2.14,0.5ZM14.97,11.17c-0.15,-1.4,-1.25,-2.49,-2.64,-2.64l2.64,2.64Z").also { _piu_VisibilityOff = it }

private var _piu_Widgets: ImageVector? = null
val Icons.Rounded.Widgets: ImageVector
    get() = _piu_Widgets ?: piuVec("Rounded.Widgets", autoMirror = false, evenOdd = false, "M13,14v6c0,0.55,0.45,1,1,1h6c0.55,0,1,-0.45,1,-1v-6c0,-0.55,-0.45,-1,-1,-1h-6c-0.55,0,-1,0.45,-1,1ZM4,21h6c0.55,0,1,-0.45,1,-1v-6c0,-0.55,-0.45,-1,-1,-1L4,13c-0.55,0,-1,0.45,-1,1v6c0,0.55,0.45,1,1,1ZM3,4v6c0,0.55,0.45,1,1,1h6c0.55,0,1,-0.45,1,-1L11,4c0,-0.55,-0.45,-1,-1,-1L4,3c-0.55,0,-1,0.45,-1,1ZM15.95,2.4L11.7,6.64c-0.39,0.39,-0.39,1.02,0,1.41l4.25,4.25c0.39,0.39,1.02,0.39,1.41,0l4.25,-4.25c0.39,-0.39,0.39,-1.02,0,-1.41L17.37,2.4c-0.39,-0.39,-1.03,-0.39,-1.42,0Z").also { _piu_Widgets = it }

private var _piu_WorkspacePremium: ImageVector? = null
val Icons.Rounded.WorkspacePremium: ImageVector
    get() = _piu_WorkspacePremium ?: piuVec("Rounded.WorkspacePremium", autoMirror = false, evenOdd = false, "M10.92,12.75L12,11.93l1.07,0.81c0.39,0.29,0.92,-0.08,0.78,-0.55l-0.42,-1.36l1.2,-0.95C15,9.6,14.79,9,14.31,9h-1.4l-0.43,-1.34c-0.15,-0.46,-0.8,-0.46,-0.95,0L11.09,9H9.68C9.21,9,9,9.6,9.37,9.89l1.19,0.95l-0.42,1.36C10,12.67,10.53,13.04,10.92,12.75ZM6,21.61c0,0.68,0.67,1.16,1.32,0.95L12,21l4.68,1.56C17.33,22.78,18,22.3,18,21.61v-6.33c1.24,-1.41,2,-3.25,2,-5.28c0,-4.42,-3.58,-8,-8,-8s-8,3.58,-8,8c0,2.03,0.76,3.87,2,5.28V21.61ZM12,4c3.31,0,6,2.69,6,6s-2.69,6,-6,6s-6,-2.69,-6,-6S8.69,4,12,4Z").also { _piu_WorkspacePremium = it }

private var _piu_PlayArrow: ImageVector? = null
val Icons.Rounded.PlayArrow: ImageVector
    get() = _piu_PlayArrow ?: piuVec("Rounded.PlayArrow", autoMirror = false, evenOdd = false, "M8,6.82v10.36c0,0.79,0.87,1.27,1.54,0.84l8.14,-5.18c0.62,-0.39,0.62,-1.29,0,-1.69L9.54,5.98C8.87,5.55,8,6.03,8,6.82Z").also { _piu_PlayArrow = it }

private var _piu_Stop: ImageVector? = null
val Icons.Rounded.Stop: ImageVector
    get() = _piu_Stop ?: piuVec("Rounded.Stop", autoMirror = false, evenOdd = false, "M8,6h8c1.1,0,2,0.9,2,2v8c0,1.1,-0.9,2,-2,2H8c-1.1,0,-2,-0.9,-2,-2V8C6,6.9,6.9,6,8,6Z").also { _piu_Stop = it }

private var _piu_NotificationsOff: ImageVector? = null
val Icons.Rounded.NotificationsOff: ImageVector
    get() = _piu_NotificationsOff ?: piuVec("Rounded.NotificationsOff", autoMirror = false, evenOdd = false, "M12,22c1.1,0,2,-0.9,2,-2h-4C10,21.1,10.89,22,12,22ZM18,14.68V11c0,-3.08,-1.64,-5.64,-4.5,-6.32V4c0,-0.83,-0.67,-1.5,-1.5,-1.5S10.5,3.17,10.5,4v0.68c-0.24,0.06,-0.47,0.15,-0.69,0.23L18,14.68ZM5.41,3.35L4,4.76l2.81,2.81C6.29,8.57,6,9.74,6,11v5l-1.29,1.29C4.08,17.92,4.52,19,5.41,19h11.83l2,2l1.41,-1.41L5.41,3.35Z").also { _piu_NotificationsOff = it }

private var _piu_Leaderboard: ImageVector? = null
val Icons.Rounded.Leaderboard: ImageVector
    get() = _piu_Leaderboard ?: piuVec("Rounded.Leaderboard", autoMirror = false, evenOdd = false, "M6.5,21H3c-0.55,0,-1,-0.45,-1,-1V10c0,-0.55,0.45,-1,1,-1h3.5c0.55,0,1,0.45,1,1v10C7.5,20.55,7.05,21,6.5,21ZM13.75,3h-3.5c-0.55,0,-1,0.45,-1,1v16c0,0.55,0.45,1,1,1h3.5c0.55,0,1,-0.45,1,-1V4C14.75,3.45,14.3,3,13.75,3ZM21,11h-3.5c-0.55,0,-1,0.45,-1,1v8c0,0.55,0.45,1,1,1H21c0.55,0,1,-0.45,1,-1v-8C22,11.45,21.55,11,21,11Z").also { _piu_Leaderboard = it }

private var _piu_Hub: ImageVector? = null
val Icons.Rounded.Hub: ImageVector
    get() = _piu_Hub ?: piuVec("Rounded.Hub", autoMirror = false, evenOdd = false, "M8.4,13.4c1.38,0,2.5,-1.12,2.5,-2.5c0,-0.41,-0.1,-0.79,-0.28,-1.13l2.68,-2.68c0.34,0.18,0.72,0.28,1.13,0.28c1.38,0,2.5,-1.12,2.5,-2.5S15.81,2.37,14.43,2.37S11.93,3.49,11.93,4.87c0,0.41,0.1,0.79,0.28,1.13L9.53,8.68C9.19,8.5,8.81,8.4,8.4,8.4c-1.38,0,-2.5,1.12,-2.5,2.5c0,0.18,0.02,0.36,0.06,0.53l-1.5,0.75C4.12,11.88,3.7,11.7,3.24,11.7c-1.1,0,-2,0.9,-2,2s0.9,2,2,2c0.63,0,1.19,-0.29,1.56,-0.75l1.64,-0.82C6.87,14.88,7.59,13.4,8.4,13.4ZM17,14c-1.38,0,-2.5,1.12,-2.5,2.5c0,0.39,0.09,0.75,0.25,1.08l-3.09,-1.72C11.74,15.58,11.8,15.3,11.8,15c0,-1.1,-0.9,-2,-2,-2s-2,0.9,-2,2s0.9,2,2,2c0.53,0,1.01,-0.21,1.37,-0.55l3.33,1.85C14.51,18.6,14.5,18.8,14.5,19c0,1.38,1.12,2.5,2.5,2.5s2.5,-1.12,2.5,-2.5S18.38,14,17,14Z").also { _piu_Hub = it }

private var _piu_ArrowUpward: ImageVector? = null
val Icons.Rounded.ArrowUpward: ImageVector
    get() = _piu_ArrowUpward ?: piuVec("Rounded.ArrowUpward", autoMirror = false, evenOdd = false, "M13,19V7.83l4.88,4.88c0.39,0.39,1.03,0.39,1.42,0c0.39,-0.39,0.39,-1.02,0,-1.41l-6.59,-6.59c-0.39,-0.39,-1.02,-0.39,-1.41,0l-6.6,6.58c-0.39,0.39,-0.39,1.02,0,1.41c0.39,0.39,1.02,0.39,1.41,0L11,7.83V19c0,0.55,0.45,1,1,1S13,19.55,13,19Z").also { _piu_ArrowUpward = it }

private var _piu_ArrowDownward: ImageVector? = null
val Icons.Rounded.ArrowDownward: ImageVector
    get() = _piu_ArrowDownward ?: piuVec("Rounded.ArrowDownward", autoMirror = false, evenOdd = false, "M11,5v11.17l-4.88,-4.88c-0.39,-0.39,-1.03,-0.39,-1.42,0c-0.39,0.39,-0.39,1.02,0,1.41l6.59,6.59c0.39,0.39,1.02,0.39,1.41,0l6.59,-6.59c0.39,-0.39,0.39,-1.02,0,-1.41c-0.39,-0.39,-1.02,-0.39,-1.41,0L13,16.17V5c0,-0.55,-0.45,-1,-1,-1S11,4.45,11,5Z").also { _piu_ArrowDownward = it }

private var _piu_Autorenew: ImageVector? = null
val Icons.Rounded.Autorenew: ImageVector
    get() = _piu_Autorenew ?: piuVec("Rounded.Autorenew", autoMirror = false, evenOdd = false, "M12,6v1.79c0,0.45,0.54,0.67,0.85,0.35l2.79,-2.79c0.2,-0.2,0.2,-0.51,0,-0.71l-2.79,-2.79C12.54,1.54,12,1.76,12,2.21V4c-4.42,0,-8,3.58,-8,8c0,1.04,0.2,2.04,0.57,2.95c0.27,0.67,1.13,0.85,1.64,0.34c0.27,-0.27,0.38,-0.68,0.23,-1.04C6.15,13.56,6,12.79,6,12C6,8.69,8.69,6,12,6ZM17.79,8.71c-0.27,0.27,-0.38,0.69,-0.23,1.04C17.84,10.45,18,11.21,18,12c0,3.31,-2.69,6,-6,6v-1.79c0,-0.45,-0.54,-0.67,-0.85,-0.35l-2.79,2.79c-0.2,0.2,-0.2,0.51,0,0.71l2.79,2.79c0.31,0.31,0.85,0.09,0.85,-0.36V20c4.42,0,8,-3.58,8,-8c0,-1.04,-0.2,-2.04,-0.57,-2.95C19.16,8.38,18.3,8.2,17.79,8.71Z").also { _piu_Autorenew = it }

private var _piu_FormatIndentIncrease: ImageVector? = null
val Icons.Rounded.FormatIndentIncrease: ImageVector
    get() = _piu_FormatIndentIncrease ?: piuVec("Rounded.FormatIndentIncrease", autoMirror = false, evenOdd = false, "M4,21h16c0.55,0,1,-0.45,1,-1s-0.45,-1,-1,-1H4c-0.55,0,-1,0.45,-1,1S3.45,21,4,21ZM3,9.21v5.59c0,0.45,0.54,0.67,0.85,0.35l2.79,-2.79c0.2,-0.2,0.2,-0.51,0,-0.71L3.85,8.85C3.54,8.54,3,8.76,3,9.21ZM12,17h8c0.55,0,1,-0.45,1,-1s-0.45,-1,-1,-1h-8c-0.55,0,-1,0.45,-1,1S11.45,17,12,17ZM3,4c0,0.55,0.45,1,1,1h16c0.55,0,1,-0.45,1,-1s-0.45,-1,-1,-1H4C3.45,3,3,3.45,3,4ZM12,9h8c0.55,0,1,-0.45,1,-1s-0.45,-1,-1,-1h-8c-0.55,0,-1,0.45,-1,1S11.45,9,12,9ZM12,13h8c0.55,0,1,-0.45,1,-1s-0.45,-1,-1,-1h-8c-0.55,0,-1,0.45,-1,1S11.45,13,12,13Z").also { _piu_FormatIndentIncrease = it }

private var _piu_FormatIndentDecrease: ImageVector? = null
val Icons.Rounded.FormatIndentDecrease: ImageVector
    get() = _piu_FormatIndentDecrease ?: piuVec("Rounded.FormatIndentDecrease", autoMirror = false, evenOdd = false, "M12,17h8c0.55,0,1,-0.45,1,-1s-0.45,-1,-1,-1h-8c-0.55,0,-1,0.45,-1,1S11.45,17,12,17ZM3.35,12.35l2.79,2.79C6.46,15.46,7,15.24,7,14.79V9.21c0,-0.45,-0.54,-0.67,-0.85,-0.35l-2.79,2.79C3.16,11.84,3.16,12.16,3.35,12.35ZM4,21h16c0.55,0,1,-0.45,1,-1s-0.45,-1,-1,-1H4c-0.55,0,-1,0.45,-1,1S3.45,21,4,21ZM3,4c0,0.55,0.45,1,1,1h16c0.55,0,1,-0.45,1,-1s-0.45,-1,-1,-1H4C3.45,3,3,3.45,3,4ZM12,9h8c0.55,0,1,-0.45,1,-1s-0.45,-1,-1,-1h-8c-0.55,0,-1,0.45,-1,1S11.45,9,12,9ZM12,13h8c0.55,0,1,-0.45,1,-1s-0.45,-1,-1,-1h-8c-0.55,0,-1,0.45,-1,1S11.45,13,12,13Z").also { _piu_FormatIndentDecrease = it }

private var _piu_AcUnit: ImageVector? = null
val Icons.Rounded.AcUnit: ImageVector
    get() = _piu_AcUnit ?: piuVec("Rounded.AcUnit", autoMirror = false, evenOdd = false, "M21,11h-3.17l2.54,-2.54c0.39,-0.39,0.39,-1.02,0,-1.41c-0.39,-0.39,-1.02,-0.39,-1.41,0L15,11h-2V9l3.95,-3.95c0.39,-0.39,0.39,-1.02,0,-1.41c-0.39,-0.39,-1.02,-0.39,-1.41,0L13,6.17V3c0,-0.55,-0.45,-1,-1,-1s-1,0.45,-1,1v3.17L8.46,3.64c-0.39,-0.39,-1.02,-0.39,-1.41,0c-0.39,0.39,-0.39,1.02,0,1.41L11,9v2H9L5.05,7.05c-0.39,-0.39,-1.02,-0.39,-1.41,0c-0.39,0.39,-0.39,1.02,0,1.41L6.17,11H3c-0.55,0,-1,0.45,-1,1s0.45,1,1,1h3.17l-2.54,2.54c-0.39,0.39,-0.39,1.02,0,1.41c0.39,0.39,1.02,0.39,1.41,0L9,13h2v2l-3.95,3.95c-0.39,0.39,-0.39,1.02,0,1.41c0.39,0.39,1.02,0.39,1.41,0L11,17.83V21c0,0.55,0.45,1,1,1s1,-0.45,1,-1v-3.17l2.54,2.54c0.39,0.39,1.02,0.39,1.41,0c0.39,-0.39,0.39,-1.02,0,-1.41L13,15v-2h2l3.95,3.95c0.39,0.39,1.02,0.39,1.41,0c0.39,-0.39,0.39,-1.02,0,-1.41L17.83,13H21c0.55,0,1,-0.45,1,-1S21.55,11,21,11Z").also { _piu_AcUnit = it }


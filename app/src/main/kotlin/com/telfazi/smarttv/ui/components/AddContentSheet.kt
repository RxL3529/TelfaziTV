package com.telfazi.smarttv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.telfazi.smarttv.ui.theme.TvBgCard
import com.telfazi.smarttv.ui.theme.TvBgDeep
import com.telfazi.smarttv.ui.theme.TvBgSurface
import com.telfazi.smarttv.ui.theme.TvBorder
import com.telfazi.smarttv.ui.theme.TvCrimson
import com.telfazi.smarttv.ui.theme.TvCyan
import com.telfazi.smarttv.ui.theme.TvTextMuted
import com.telfazi.smarttv.ui.theme.TvTextPrimary
import com.telfazi.smarttv.ui.theme.TvTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddContentSheet(
  isImporting: Boolean,
  errorMessage: String?,
  onDismiss: () -> Unit,
  onPickM3uFile: () -> Unit,
  onImportM3uUrl: (String) -> Unit,
  onAddManualChannel: (name: String, url: String, group: String) -> Unit,
  onPickLocalVideo: () -> Unit,
  onClearError: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedTab by remember { mutableIntStateOf(0) }
  var playlistUrl by remember { mutableStateOf("") }
  var channelName by remember { mutableStateOf("") }
  var channelUrl by remember { mutableStateOf("") }
  var channelGroup by remember { mutableStateOf("عام") }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = TvBgSurface,
    contentColor = TvTextPrimary,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "إضافة قنوات أو فيديو",
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = TvTextPrimary,
        )
        IconButton(onClick = onDismiss) {
          Icon(
            imageVector = TvIcons.Close,
            contentDescription = "إغلاق",
            tint = TvTextSecondary,
          )
        }
      }

      Spacer(Modifier.height(10.dp))

      // Tab bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(TvBgDeep)
          .border(1.dp, TvBorder, RoundedCornerShape(12.dp))
          .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        listOf("قائمة M3U", "قناة يدوية", "فيديو محلي").forEachIndexed { idx, label ->
          val active = selectedTab == idx
          Box(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(9.dp))
              .background(if (active) TvCyan else TvBgDeep)
              .clickable {
                selectedTab = idx
                onClearError()
              }
              .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = label,
              color = if (active) TvBgDeep else TvTextSecondary,
              fontSize = 13.sp,
              fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            )
          }
        }
      }

      if (errorMessage != null) {
        Spacer(Modifier.height(12.dp))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(TvCrimson.copy(alpha = 0.14f))
            .border(1.dp, TvCrimson.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .padding(12.dp),
        ) {
          Text(text = errorMessage, color = TvTextPrimary, fontSize = 13.sp)
        }
      }

      Spacer(Modifier.height(16.dp))

      when (selectedTab) {
        0 -> {
          Text(
            text = "استورد قائمة قنوات M3U / M3U8 قانونية من ملف في هاتفك أو من رابط مباشر.",
            color = TvTextSecondary,
            fontSize = 13.sp,
            lineHeight = 19.sp,
          )
          Spacer(Modifier.height(14.dp))
          OutlinedButton(
            onClick = onPickM3uFile,
            enabled = !isImporting,
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            border = ButtonDefaults.outlinedButtonBorder(enabled = !isImporting),
          ) {
            Icon(
              imageVector = TvIcons.FolderVideo,
              contentDescription = null,
              tint = TvCyan,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = "اختيار ملف .m3u / .m3u8 من الهاتف",
              color = TvCyan,
              fontWeight = FontWeight.SemiBold,
            )
          }

          Spacer(Modifier.height(16.dp))
          Text(
            text = "أو استيراد عبر رابط M3U",
            color = TvTextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
          )
          Spacer(Modifier.height(8.dp))
          OutlinedTextField(
            value = playlistUrl,
            onValueChange = {
              playlistUrl = it
              if (errorMessage != null) onClearError()
            },
            placeholder = { Text("https://example.com/playlist.m3u", color = TvTextMuted) },
            singleLine = true,
            colors = tvTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
          )
          Spacer(Modifier.height(12.dp))
          Button(
            onClick = { onImportM3uUrl(playlistUrl) },
            enabled = !isImporting && playlistUrl.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = TvCyan, contentColor = TvBgDeep),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp),
          ) {
            if (isImporting) {
              CircularProgressIndicator(
                color = TvBgDeep,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(20.dp),
              )
              Spacer(Modifier.width(10.dp))
              Text("جارٍ تحميل القائمة...", fontWeight = FontWeight.Bold)
            } else {
              Text("استيراد القائمة", fontWeight = FontWeight.Bold)
            }
          }
        }

        1 -> {
          OutlinedTextField(
            value = channelName,
            onValueChange = {
              channelName = it
              if (errorMessage != null) onClearError()
            },
            label = { Text("اسم القناة") },
            placeholder = { Text("مثال: قناة الأخبار المباشرة", color = TvTextMuted) },
            singleLine = true,
            colors = tvTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
          )
          Spacer(Modifier.height(12.dp))
          OutlinedTextField(
            value = channelUrl,
            onValueChange = {
              channelUrl = it
              if (errorMessage != null) onClearError()
            },
            label = { Text("رابط البث (HLS / DASH / MP4)") },
            placeholder = { Text("https://.../stream.m3u8", color = TvTextMuted) },
            singleLine = true,
            colors = tvTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
          )
          Spacer(Modifier.height(12.dp))
          OutlinedTextField(
            value = channelGroup,
            onValueChange = { channelGroup = it },
            label = { Text("التصنيف") },
            placeholder = { Text("عام، أخبار، رياضة، وثائقي...", color = TvTextMuted) },
            singleLine = true,
            colors = tvTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
          )
          Spacer(Modifier.height(16.dp))
          Button(
            onClick = { onAddManualChannel(channelName, channelUrl, channelGroup) },
            colors = ButtonDefaults.buttonColors(containerColor = TvCyan, contentColor = TvBgDeep),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp),
          ) {
            Text("إضافة وتشغيل القناة", fontWeight = FontWeight.Bold)
          }
        }

        2 -> {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(TvBgCard)
              .border(1.dp, TvBorder, RoundedCornerShape(14.dp))
              .padding(18.dp),
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
              Icon(
                imageVector = TvIcons.FolderVideo,
                contentDescription = null,
                tint = TvCyan,
                modifier = Modifier.size(42.dp),
              )
              Spacer(Modifier.height(10.dp))
              Text(
                text = "تشغيل فيديو من ذاكرة الهاتف",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TvTextPrimary,
              )
              Spacer(Modifier.height(6.dp))
              Text(
                text = "اختر أي ملف فيديو (MP4 / MKV / WebM) ليُعرض داخل شاشة التلفاز مع أزرار التقديم والتحكم في الصوت والسطوع.",
                color = TvTextSecondary,
                fontSize = 13.sp,
                lineHeight = 19.sp,
              )
              Spacer(Modifier.height(16.dp))
              Button(
                onClick = onPickLocalVideo,
                colors = ButtonDefaults.buttonColors(containerColor = TvCyan, contentColor = TvBgDeep),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(50.dp),
              ) {
                Text("اختيار فيديو من الجهاز", fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun tvTextFieldColors() = OutlinedTextFieldDefaults.colors(
  focusedBorderColor = TvCyan,
  unfocusedBorderColor = TvBorder,
  focusedLabelColor = TvCyan,
  unfocusedLabelColor = TvTextSecondary,
  focusedTextColor = TvTextPrimary,
  unfocusedTextColor = TvTextPrimary,
  cursorColor = TvCyan,
  focusedContainerColor = TvBgCard,
  unfocusedContainerColor = TvBgCard,
)

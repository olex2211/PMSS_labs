package com.example.lab1.presentation.settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
@Composable fun SettingsToggle(label:String,checked:Boolean,onChanged:(Boolean)->Unit) { Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Text(label,Modifier.weight(1f));Switch(checked,onChanged)} }
@Preview @Composable private fun TogglePreview(){MaterialTheme {SettingsToggle("Automatic light",true){}}}

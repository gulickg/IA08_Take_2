package com.example.ia08take2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.ia08take2.ui.theme.IA08Take2Theme

// One stroke = the points the finger dragged through + the brush used
data class DoodleStroke(val points: List<Offset>, val color: Color, val width: Float)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            IA08Take2Theme {
                DoodleApp()
            }
        }
    }
}

@Composable
fun DoodleApp() {
    val strokes = remember { mutableStateListOf<DoodleStroke>() }    // finished strokes
    val currentPoints = remember { mutableStateListOf<Offset>() }    // stroke being drawn now
    var brushColor by remember { mutableStateOf(Color.Black) }
    var brushSize by remember { mutableStateOf(10f) }
    val colors = listOf(Color.Black, Color.Red, Color.Green, Color.Blue)

    Column(Modifier.fillMaxSize().systemBarsPadding()) {

        // ----- Tool panel -----
        Column(Modifier.fillMaxWidth().padding(8.dp)) {
            Text("Brush size: ${brushSize.toInt()}", color = brushColor)
            Slider(
                value = brushSize,
                onValueChange = { brushSize = it },
                valueRange = 2f..50f
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                colors.forEach { color ->
                    Box(
                        Modifier
                            .size(40.dp)
                            .background(color)
                            .clickable { brushColor = color }
                    )
                }
                Button(onClick = { strokes.clear() }) { Text("Clear") }
            }
        }

        Canvas(
            Modifier
                .fillMaxWidth()
                .weight(1f)                      // take all remaining space
                .background(Color.White)
                .clipToBounds()                  // don't draw over the tool panel
                .pointerInput(brushColor, brushSize) {   // restart when brush changes
                    detectDragGestures(
                        onDragStart = { start -> currentPoints.add(start) },
                        onDrag = { change, _ -> currentPoints.add(change.position) },
                        onDragEnd = {
                            strokes.add(DoodleStroke(currentPoints.toList(), brushColor, brushSize))
                            currentPoints.clear()
                        }
                    )
                }
        ) {
            // Draw every finished stroke, plus the one in progress
            val inProgress = DoodleStroke(currentPoints.toList(), brushColor, brushSize)
            (strokes + inProgress).forEach { stroke ->
                for (i in 1 until stroke.points.size) {
                    drawLine(
                        color = stroke.color,
                        start = stroke.points[i - 1],
                        end = stroke.points[i],
                        strokeWidth = stroke.width,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}
package dev.edgeai.gemmachat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun MessageBubble(modifier: Modifier = Modifier, message: ChatMessage) {

    val bubbleColor =
        if (message.fromUser) {
            Color(0xFFDCE4FF)
        } else {
            Color(0xFFEDE9FE)
        }

    val transitionState =
        remember { MutableTransitionState(initialState = false).apply { targetState = true } }

    AnimatedVisibility(
        visibleState = transitionState,
        modifier = modifier,
        enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { fullHeight -> fullHeight / 2 }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 300.dp)
                    .animateContentSize(),
                color = bubbleColor,
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(6.dp)) {
//                    Text(
//                        if (message.fromUser) "You" else "Gemma",
//                        style = MaterialTheme.typography.labelSmall,
//                        fontWeight = FontWeight.Bold
//                    )
//                    Spacer(Modifier.height(8.dp))
                    Text(message.text.ifEmpty { "_" })
                }
            }
        }
    }
}
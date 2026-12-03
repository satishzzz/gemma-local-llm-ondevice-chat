package dev.edgeai.gemmachat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

@Composable
fun MainChatUi(modifier: Modifier = Modifier, viewModel: ChatViewModel) {

    val messages by viewModel.messages.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val isReady by viewModel.isReady.collectAsState()
    val status by viewModel.status.collectAsState()

    var input by remember { mutableStateOf("") }

    val listState = rememberLazyListState()

    // Auto-scroll to bottom whenever new messages arrive or text chunks stream in
    LaunchedEffect(messages.size, messages.lastOrNull()?.text) {
        if (messages.isNotEmpty()) {
            val totalItems = listState.layoutInfo.totalItemsCount
            val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1

            // Scroll if near bottom or starting fresh to keep newly generated text visible
            val isNearBottom = lastVisibleIndex == -1 || lastVisibleIndex >= totalItems - 3
            if (isNearBottom) {
                listState.scrollToItem(messages.lastIndex, Int.MAX_VALUE)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(12.dp)
    ) {

        Text(
            "Gemma Chat POC",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(8.dp)
        )


        AnimatedVisibility(
            isReady.not(),
            enter = fadeIn(tween(700)),
            exit = fadeOut(tween(700))
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(8.dp))
                    Text(status)
                }
            }
            return@AnimatedVisibility
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            state = listState,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) {
                MessageBubble(
                    modifier = Modifier.animateItem(),
                    message = it
                )
                if (messages.size - 1 == messages.lastIndex) Spacer(Modifier.height(8.dp))
            }
        }

        AnimatedVisibility(
            isGenerating,
            enter = slideInVertically(tween(700)) { it } + fadeIn(tween(700)),
            exit = slideOutVertically(tween(700)) { it } + fadeOut(tween(700))
        ) {
            Text(
                "Generating response...",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }


        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Chat with Gemma") },
                modifier = Modifier.weight(1f),
                enabled = !isGenerating,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    if (input.isNotBlank() && !isGenerating) {
                        viewModel.send(input)
                        input = ""
                    }
                })
            )

            Spacer(Modifier.width(8.dp))

            // Show either Stop or Send button depending on generation state to optimize UI space
            if (isGenerating) {
                // Show Stop button while response generation is in progress
                Button(
                    onClick = {
                        viewModel.stopGeneration()
                    }
                ) {
                    Text("Stop")
                }
            } else {
                // Show Send button when idle
                Button(
                    onClick = {
                        if (input.isNotBlank()) {
                            viewModel.send(input)
                            input = ""
                        }
                    },
                    enabled = input.isNotBlank()
                ) {
                    Text("Send")
                }
            }

        }
    }
}

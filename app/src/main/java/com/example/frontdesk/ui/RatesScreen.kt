package com.example.frontdesk.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import com.example.frontdesk.model.CurrencyRate

// amount is a bill in KZT to convert, or null when the screen is opened from the dashboard
@Composable
fun RatesScreen(state: RatesUiState, amount: Int?, onRetry: () -> Unit, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            BackTopBar(title = "Exchange rates", onBack = onBack) {
                IconButton(onClick = onRetry, enabled = state !is RatesUiState.Loading) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh")
                }
            }
        },
    ) { padding ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(padding)
        when (state) {
            RatesUiState.Loading -> Column(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator()
                Text("Loading exchange rates…")
            }

            is RatesUiState.Error -> Column(
                modifier = modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(Icons.Filled.CloudOff, contentDescription = null, modifier = Modifier.size(48.dp))
                Text(state.message, textAlign = TextAlign.Center)
                Button(onClick = onRetry) { Text("Retry") }
            }

            is RatesUiState.Success -> LazyColumn(
                modifier = modifier,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (amount != null) {
                    item { StatsCard(listOf("Bill to convert" to "$amount KZT")) }
                }
                item { RatesCredit(updatedAt = state.updatedAt) }
                items(state.rates, key = { it.code }) { rate ->
                    RateCard(rate = rate, amount = amount)
                }
            }
        }
    }
}

// The provider's free plan requires a link to its site where the rates are shown
@Composable
fun RatesCredit(updatedAt: Long?) {
    val linkStyle = TextLinkStyles(
        SpanStyle(color = MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline),
    )
    val text = buildAnnotatedString {
        if (updatedAt != null) append("Updated ${formatTime(updatedAt)} · ")
        withLink(LinkAnnotation.Url("https://www.exchangerate-api.com", linkStyle)) {
            append("Rates by Exchange Rate API")
        }
    }
    Text(text, style = MaterialTheme.typography.bodySmall)
}

@Composable
fun RateCard(rate: CurrencyRate, amount: Int?) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(rate.code, style = MaterialTheme.typography.titleMedium)
                Text("1 ${rate.code} = ${formatMoney(rate.kztPerUnit)} KZT", style = MaterialTheme.typography.bodyMedium)
            }
            if (amount != null) {
                Text("${formatMoney(rate.fromKzt(amount))} ${rate.code}", fontWeight = FontWeight.Bold)
            }
        }
    }
}

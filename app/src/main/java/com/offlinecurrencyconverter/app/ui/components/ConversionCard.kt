package com.offlinecurrencyconverter.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Canvas
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import android.widget.Toast
import com.offlinecurrencyconverter.app.R
import com.offlinecurrencyconverter.app.domain.model.ConversionResult
import com.offlinecurrencyconverter.app.domain.model.Currency
import com.offlinecurrencyconverter.app.ui.convert.MultiCurrencyResult
import java.text.DecimalFormat

private val ResultAreaHeight = 132.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversionCard(
    amount: String,
    onAmountChange: (String) -> Unit,
    sourceCurrency: Currency?,
    targetCurrency: Currency?,
    onSourceCurrencyClick: () -> Unit,
    onTargetCurrencyClick: () -> Unit,
    onSwap: () -> Unit,
    conversionResult: ConversionResult?,
    error: String?,
    lastSyncTime: Long?,
    multiCurrencyConversions: List<MultiCurrencyResult> = emptyList(),
    modifier: Modifier = Modifier,
    detectionInfo: String? = null
) {
    var amountField by remember { mutableStateOf(TextFieldValue(amount, TextRange(amount.length))) }
    // Restore externally changed amounts (including clear) without resetting selection on edits.
    LaunchedEffect(amount) {
        if (amount != amountField.text) {
            amountField = TextFieldValue(amount, TextRange(amount.length))
        }
    }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (detectionInfo != null) {
                Text(
                    text = detectionInfo,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.testTag("last_sync_info")
            ) {
                val syncColor = when {
                    lastSyncTime == null -> Color(0xFFD32F2F)
                    System.currentTimeMillis() - lastSyncTime < 24 * 60 * 60 * 1000 -> Color(0xFF2E7D32)
                    System.currentTimeMillis() - lastSyncTime < 48 * 60 * 60 * 1000 -> Color(0xFFF9A825)
                    else -> Color(0xFFD32F2F)
                }
                Canvas(modifier = Modifier.size(8.dp)) {
                    drawCircle(color = syncColor)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = formatLastSyncTimeComposable(lastSyncTime),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = amountField,
                onValueChange = { edited ->
                    val locale = java.util.Locale.getDefault()
                    val formatted = NumberFormatter.formatEditedInput(edited.text, locale)
                    fun map(offset: Int) = NumberFormatter.mapInputOffset(
                        edited.text, formatted, offset, locale
                    )
                    amountField = edited.copy(
                        text = formatted,
                        selection = TextRange(map(edited.selection.start), map(edited.selection.end)),
                        composition = edited.composition?.let {
                            TextRange(map(it.start), map(it.end))
                        }
                    )
                    if (formatted != amount) onAmountChange(formatted)
                },
                label = { Text(stringResource(R.string.amount)) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done
                ),
                trailingIcon = {
                    if (amount.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                onAmountChange("")
                                focusRequester.requestFocus()
                                keyboardController?.show()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = stringResource(R.string.clear_search)
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .testTag("amount_input"),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                CurrencySelectorButton(
                    currency = sourceCurrency,
                    label = stringResource(R.string.from),
                    onClick = onSourceCurrencyClick,
                    modifier = Modifier.weight(1f).testTag("source_currency_button")
                )

                IconButton(onClick = onSwap, modifier = Modifier.testTag("swap_button")) {
                    Icon(
                        imageVector = Icons.Default.SwapVert,
                        contentDescription = stringResource(R.string.swap_currencies),
                        modifier = Modifier.rotate(90f)
                    )
                }

                CurrencySelectorButton(
                    currency = targetCurrency,
                    label = stringResource(R.string.to),
                    onClick = onTargetCurrencyClick,
                    modifier = Modifier.weight(1f).testTag("target_currency_button")
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            ConversionResultArea(
                error = error,
                conversionResult = conversionResult
            )

            if (multiCurrencyConversions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.quick_convert),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("multi_currency_section")
                )
                Spacer(modifier = Modifier.height(8.dp))
                multiCurrencyConversions.forEach { result ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        ) {
                            FlagDrawables.getFlagResource(result.currency.code)?.let { resId ->
                                Image(
                                    painter = painterResource(id = resId),
                                    contentDescription = "${result.currency.name} flag",
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = result.currency.code,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = result.currency.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = result.convertedAmount?.let {
                                "${result.currency.symbol}${
                                    NumberFormatter.formatAmount(it, 2)
                                }"
                            } ?: "-",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("multi_result_${result.currency.code}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConversionResultArea(
    error: String?,
    conversionResult: ConversionResult?
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = ResultAreaHeight),
        contentAlignment = Alignment.TopCenter
    ) {
        when {
            error != null -> ConversionError(error)
            conversionResult != null -> ConversionSuccess(conversionResult)
            else -> ConversionEmpty()
        }
    }
}

@Composable
private fun ConversionEmpty() {
    Text(
        text = stringResource(R.string.enter_amount),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.testTag("placeholder_text")
    )
}

@Composable
private fun ConversionError(error: String) {
    Text(
        text = error,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun ConversionSuccess(conversionResult: ConversionResult) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.result),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "${conversionResult.targetCurrency.symbol}${
                    NumberFormatter.formatAmount(conversionResult.targetAmount, 2)
                }",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.weight(1f))
            val clipboardManager = LocalClipboardManager.current
            val context = LocalContext.current
            IconButton(
                onClick = {
                    val copyText = "${conversionResult.sourceCurrency.symbol}${
                        NumberFormatter.formatAmount(conversionResult.sourceAmount, 2)
                    } ${conversionResult.sourceCurrency.code} = ${conversionResult.targetCurrency.symbol}${
                        NumberFormatter.formatAmount(conversionResult.targetAmount, 2)
                    } ${conversionResult.targetCurrency.code} (1 ${conversionResult.sourceCurrency.code} = ${
                        NumberFormatter.formatRate(conversionResult.rate)
                    } ${conversionResult.targetCurrency.code})"
                    clipboardManager.setText(AnnotatedString(copyText))
                    Toast.makeText(context, R.string.result_copied, Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.testTag("copy_result_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = stringResource(R.string.copy_result),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Text(
            text = "1 ${conversionResult.sourceCurrency.code} = ${
                NumberFormatter.formatRate(conversionResult.rate)
            } ${conversionResult.targetCurrency.code}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun CurrencySelectorButton(
    currency: Currency?,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
    ) {
        if (currency != null) {
            FlagDrawables.getFlagResource(currency.code)?.let { resId ->
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = "${currency.name} flag",
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = currency.code,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
        } else {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun formatLastSyncTimeComposable(timestamp: Long?): String {
    return when {
        timestamp == null -> stringResource(R.string.never_synced)
        else -> {
            val now = System.currentTimeMillis()
            val diff = now - timestamp
            when {
                diff < 60_000 -> stringResource(R.string.last_synced_just_now)
                diff < 3600_000 -> stringResource(R.string.last_synced_minutes, (diff / 60_000).toInt())
                else -> {
                    val sdf = java.text.SimpleDateFormat("MMM d, HH:mm", LocalLocale.current.platformLocale)
                    stringResource(R.string.last_synced_date, sdf.format(java.util.Date(timestamp)))
                }
            }
        }
    }
}

@Composable
fun RecentConversionItem(conversion: ConversionResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "${conversion.sourceCurrency.symbol}${
                        NumberFormatter.formatAmount(conversion.sourceAmount, 2)
                    } ${conversion.sourceCurrency.code}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "→ ${conversion.targetCurrency.symbol}${
                        NumberFormatter.formatAmount(conversion.targetAmount, 2)
                    } ${conversion.targetCurrency.code}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = conversion.targetCurrency.code,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

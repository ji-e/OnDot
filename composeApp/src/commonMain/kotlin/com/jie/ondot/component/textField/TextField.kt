package com.jie.ondot.component.textField

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.LabelText
import com.jie.ondot.component.ODText
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary
import com.jie.ondot.utils.default

@Composable
fun ODTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    textFieldModifier: Modifier = Modifier,
    maxLength: Int = Int.MAX_VALUE,
    maxLines: Int = 1,
    readOnlyColor: Color = ColorGray.Gray_700,
    readOnly: Boolean = false,
    enabled: Boolean = true,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    supportingContent: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    isCount: Boolean = false,
    isRequire: Boolean = false,
    suffix: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    var textFieldValueState by remember {
        mutableStateOf(
            TextFieldValue(
                text = value,
                selection = TextRange(value.length)
            )
        )
    }

    // 외부에서 value가 변경되었을 때 내부 상태 동기화 (예: uppercase() 적용 등)
    if (textFieldValueState.text != value) {
        textFieldValueState = textFieldValueState.copy(text = value)
    }

    ODTextField(
        modifier = modifier,
        textFieldModifier = textFieldModifier,
        value = if (readOnly) {
            TextFieldValue(
                text = value.default(),
                selection = TextRange(value.length)
            )
        } else {
            textFieldValueState
        },
        onValueChange = {
            textFieldValueState = it
            onValueChange(it.text)
        },
        maxLength = maxLength,
        maxLines = maxLines,
        readOnlyColor = readOnlyColor,
        readOnly = readOnly,
        enabled = enabled,
        label = label,
        placeholder = placeholder,
        supportingText = supportingText,
        supportingContent = supportingContent,
        isError = isError,
        isCount = isCount,
        isRequire = isRequire,
        suffix = suffix,
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        interactionSource = interactionSource,
    )
}

@Composable
fun ODTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    textFieldModifier: Modifier = Modifier,
    maxLength: Int = Int.MAX_VALUE,
    maxLines: Int = 1,
    readOnlyColor: Color = ColorGray.Gray_700,
    readOnly: Boolean = false,
    enabled: Boolean = true,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    supportingContent: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    isCount: Boolean = false,
    isRequire: Boolean = false,
    suffix: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val focusRequester = remember { FocusRequester() }

    val defaultColor = ColorGray.Gray_700
    val errorColor = ColorPrimary.Primary_500
    val disabledColor = ColorGray.Gray_400
    val placeholderColor = ColorGray.Gray_500
    val colors = TextFieldDefaults.colors().copy(
        focusedTextColor = defaultColor,
        disabledTextColor = disabledColor,
        unfocusedTextColor = defaultColor,
        errorTextColor = defaultColor,
        focusedContainerColor = ColorGray.Transparent,
        disabledContainerColor = ColorGray.Transparent,
        unfocusedContainerColor = ColorGray.Transparent,
        errorContainerColor = ColorGray.Transparent,
        cursorColor = ColorPrimary.Primary_500,
        errorCursorColor = errorColor,
        textSelectionColors = TextSelectionColors(
            handleColor = if (isError) errorColor else ColorPrimary.Primary_500,
            backgroundColor = ColorPrimary.Primary_500
        ),
        unfocusedIndicatorColor = placeholderColor,
        disabledIndicatorColor = disabledColor,
        errorIndicatorColor = errorColor,
        focusedPlaceholderColor = placeholderColor,
        unfocusedPlaceholderColor = placeholderColor,
        disabledPlaceholderColor = placeholderColor,
        errorPlaceholderColor = placeholderColor,
        focusedSupportingTextColor = placeholderColor,
        unfocusedSupportingTextColor = placeholderColor,
        disabledSupportingTextColor = disabledColor,
        errorSupportingTextColor = errorColor,
    )

    Column(modifier = modifier) {
        label?.let {
            LabelText(
                text = it,
                textColor = if (enabled.not()) disabledColor else defaultColor,
                isRequire = isRequire,
            )
        }
        Box {
            BasicTextField(
                modifier = textFieldModifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                value = value,
                onValueChange = {
                    if (it.text.length <= maxLength) {
                        onValueChange(it)
                    }
                },
                enabled = enabled,
                readOnly = readOnly,
                maxLines = maxLines,
                singleLine = true,
                visualTransformation = visualTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                interactionSource = interactionSource,
                textStyle = Typography().bodyLarge
                    .copy(
                        color =
                            when {
                                readOnly -> readOnlyColor
                                enabled.not() -> disabledColor
                                else -> defaultColor
                            },
                    ),
                cursorBrush = SolidColor(if (isError) errorColor else ColorPrimary.Primary_500),
                decorationBox = { innerTextField ->
                    TextFieldDefaults.DecorationBox(
                        value = value.text,
                        innerTextField = innerTextField,
                        enabled = enabled,
                        singleLine = true,
                        visualTransformation = visualTransformation,
                        interactionSource = interactionSource,
                        isError = isError,
                        placeholder = placeholder?.let {
                            {
                                ODText(
                                    text = it,
                                    style = Typography().bodyLarge,
                                    color = if (enabled) placeholderColor else disabledColor,
                                    maxLines = 1,
                                )
                            }
                        },
                        suffix = {
                            Row {
                                suffix?.invoke()
                                if (isCount) {
                                    ODText(
                                        text = "${value.text.length}/$maxLength",
                                        color = placeholderColor
                                    )
                                }
                            }
                        },
                        trailingIcon = trailingIcon,
                        shape = TextFieldDefaults.shape,
                        colors = colors,
                        contentPadding = PaddingValues(
                            vertical = 10.dp,
                            horizontal = 0.dp
                        ),
                        container = {
                            TextFieldDefaults.Container(
                                enabled = enabled,
                                isError = isError,
                                interactionSource = interactionSource,
                                colors = colors,
                                shape = TextFieldDefaults.shape,
                            )
                        }

                    )
                }
            )
        }

        Row(
            modifier = Modifier
                .padding(top = 4.dp)
                .fillMaxWidth()
                .heightIn(min = 14.dp),
        ) {
            ODText(
                text = supportingText.default(),
                style = Typography().bodyMedium,
                color = if (isError) errorColor else placeholderColor,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 4.dp)
            )

            supportingContent?.invoke()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ODTextFieldPreview() {
    ODTextField(
        value = TextFieldValue("안녕"),
        label = "Label",
        onValueChange = {},
        placeholder = "이것은 힌트이다",
        supportingText = "성공입니다."
    )
}

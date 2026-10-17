import { Feather } from "@expo/vector-icons";
import { useState } from "react";
import { Pressable, StyleSheet, Text, TextInput, TextInputProps, View } from "react-native";

import { colors } from "@/theme/colors";
import { textStyles } from "@/theme/typography";

type TextFieldProps = TextInputProps & {
  label: string;
  guidance?: string;
  error?: string;
};

export default function TextField({
  label,
  guidance,
  error,
  secureTextEntry = false,
  style,
  ...textInputProps
}: TextFieldProps) {
  const [isFocused, setIsFocused] = useState(false);

  const [passwordVisible, setPasswordVisible] = useState(false);

  const isPassword = secureTextEntry;

  return (
    <View style={styles.field}>
      <Text style={styles.label}>{label}</Text>

      <View
        style={[
          styles.inputControl,
          isFocused && styles.inputControlFocused,
          error && styles.inputControlError,
        ]}
      >
        <TextInput
          {...textInputProps}
          style={[styles.input, style]}
          secureTextEntry={isPassword && !passwordVisible}
          placeholderTextColor={colors.textSecondary}
          selectionColor={colors.primary}
          onFocus={(event) => {
            setIsFocused(true);
            textInputProps.onFocus?.(event);
          }}
          onBlur={(event) => {
            setIsFocused(false);
            textInputProps.onBlur?.(event);
          }}
        />

        {isPassword && (
          <Pressable
            style={styles.passwordVisibility}
            onPress={() => setPasswordVisible((current) => !current)}
            accessibilityRole="button"
            accessibilityLabel={passwordVisible ? "Hide password" : "Show password"}
            hitSlop={8}
          >
            <Feather
              name={passwordVisible ? "eye-off" : "eye"}
              size={20}
              color={colors.textSecondary}
            />
          </Pressable>
        )}
      </View>

      {error ? (
        <Text style={styles.error}>{error}</Text>
      ) : guidance ? (
        <Text style={styles.guidance}>{guidance}</Text>
      ) : null}
    </View>
  );
}

const styles = StyleSheet.create({
  field: {
    width: "100%",
    gap: 8,
  },

  label: {
    ...textStyles.label,
    color: colors.text,
  },

  inputControl: {
    width: "100%",
    height: 50,
    minHeight: 50,

    flexDirection: "row",
    alignItems: "center",

    backgroundColor: colors.surface,

    borderWidth: 1,
    borderColor: colors.border,
    borderRadius: 10,

    paddingLeft: 14,
  },

  inputControlFocused: {
    borderColor: colors.primary,
  },

  inputControlError: {
    borderColor: colors.destructive,
  },

  input: {
    ...textStyles.body,

    flex: 1,

    height: "100%",

    color: colors.text,

    paddingVertical: 0,
    paddingRight: 14,
  },

  passwordVisibility: {
    width: 44,
    height: 44,

    alignItems: "center",
    justifyContent: "center",
  },

  guidance: {
    ...textStyles.caption,
    color: colors.textSecondary,
  },

  error: {
    ...textStyles.caption,
    color: colors.destructive,
  },
});

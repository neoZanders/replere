import { ActivityIndicator, Pressable, StyleProp, StyleSheet, Text, ViewStyle } from "react-native";

import { colors } from "@/theme/colors";
import { textStyles } from "@/theme/typography";

export type ButtonVariant = "primary" | "secondary" | "destructive" | "ghost";

type ButtonProps = {
  label: string;
  onPress: () => void;
  variant?: ButtonVariant;
  disabled?: boolean;
  loading?: boolean;
  style?: StyleProp<ViewStyle>;
};

const variantStyles = {
  primary: {
    backgroundColor: colors.primary,
    textColor: colors.white,
    borderColor: "transparent",
    borderWidth: 0,
  },

  secondary: {
    backgroundColor: colors.surface,
    textColor: colors.primary,
    borderColor: colors.border,
    borderWidth: 1,
  },

  destructive: {
    backgroundColor: colors.destructive,
    textColor: colors.white,
    borderColor: "transparent",
    borderWidth: 0,
  },

  ghost: {
    backgroundColor: "transparent",
    textColor: colors.primary,
    borderColor: "transparent",
    borderWidth: 0,
  },
} as const;

export default function Button({
  label,
  onPress,
  variant = "primary",
  disabled = false,
  loading = false,
  style,
}: ButtonProps) {
  const variantStyle = variantStyles[variant];

  const isDisabled = disabled || loading;

  return (
    <Pressable
      accessibilityRole="button"
      accessibilityState={{
        disabled: isDisabled,
        busy: loading,
      }}
      disabled={isDisabled}
      onPress={onPress}
      style={({ pressed }) => [
        styles.button,
        {
          backgroundColor: variantStyle.backgroundColor,

          borderColor: variantStyle.borderColor,

          borderWidth: variantStyle.borderWidth,
        },
        pressed && !isDisabled && styles.pressed,
        isDisabled && styles.disabled,
        style,
      ]}
    >
      {loading ? (
        <ActivityIndicator color={variantStyle.textColor} />
      ) : (
        <Text
          style={[
            styles.label,
            {
              color: variantStyle.textColor,
            },
          ]}
        >
          {label}
        </Text>
      )}
    </Pressable>
  );
}

const styles = StyleSheet.create({
  button: {
    width: "100%",

    height: 50,
    minHeight: 50,

    alignItems: "center",
    justifyContent: "center",

    paddingHorizontal: 16,

    borderRadius: 10,
  },

  label: {
    ...textStyles.bodyBold,
  },

  pressed: {
    opacity: 0.8,
  },

  disabled: {
    opacity: 0.5,
  },
});

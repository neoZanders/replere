import { UserRound } from "lucide-react-native";
import { Pressable, StyleSheet } from "react-native";

import { colors } from "@/theme/colors";

type AccountButtonProps = {
  onPress: () => void;
  disabled?: boolean;
};

export default function AccountButton({ onPress, disabled = false }: AccountButtonProps) {
  return (
    <Pressable
      accessibilityRole="button"
      accessibilityLabel="Account"
      accessibilityState={{
        disabled,
      }}
      disabled={disabled}
      hitSlop={4}
      onPress={onPress}
      style={({ pressed }) => [styles.button, pressed && !disabled && styles.pressed]}
    >
      <UserRound size={20} strokeWidth={1.7} color={colors.primary} />
    </Pressable>
  );
}

const styles = StyleSheet.create({
  button: {
    width: 40,
    height: 40,

    alignItems: "center",
    justifyContent: "center",

    backgroundColor: colors.surface,

    borderWidth: 1,
    borderColor: colors.border,
    borderRadius: 20,
  },

  pressed: {
    opacity: 0.75,
  },
});

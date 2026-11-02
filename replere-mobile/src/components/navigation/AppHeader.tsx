import { ChevronLeft } from "lucide-react-native";
import { router } from "expo-router";
import { Pressable, StyleSheet, Text, View } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";

import OpenSlotMark from "@/components/brand/OpenSlotMark";
import AccountButton from "@/components/ui/AccountButton";
import { colors } from "@/theme/colors";

export type AppSection = "pantry" | "recipes" | "shopping";

type AppHeaderProps = {
  section: AppSection;
  variant?: "brand" | "back";
  accountActive?: boolean;
};

export default function AppHeader({
  section,
  variant = "brand",
  accountActive = false,
}: AppHeaderProps) {
  function openAccount() {
    if (accountActive) {
      return;
    }

    router.push({
      pathname: "/(app)/(tabs)/settings",
      params: {
        from: section,
      },
    });
  }

  return (
    <SafeAreaView edges={["top"]} style={styles.safeArea}>
      <View style={styles.header}>
        {variant === "brand" ? (
          <View style={styles.brand}>
            <OpenSlotMark />

            <Text style={styles.brandName}>replere</Text>
          </View>
        ) : (
          <Pressable
            accessibilityRole="button"
            accessibilityLabel="Go back"
            hitSlop={4}
            onPress={() => router.back()}
            style={({ pressed }) => [styles.backButton, pressed && styles.pressed]}
          >
            <ChevronLeft size={24} strokeWidth={1.7} color={colors.primary} />
          </Pressable>
        )}

        <AccountButton onPress={openAccount} disabled={accountActive} />
      </View>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safeArea: {
    backgroundColor: colors.background,
  },

  header: {
    height: 52,

    flexDirection: "row",
    alignItems: "center",
    justifyContent: "space-between",

    paddingHorizontal: 24,

    backgroundColor: colors.background,
  },

  brand: {
    width: 100,
    height: 28,

    flexDirection: "row",
    alignItems: "center",

    gap: 7,
  },

  brandName: {
    fontFamily: "Lato_900Black",

    fontSize: 23,
    lineHeight: 28,
    letterSpacing: -0.7,

    color: colors.primary,
  },

  backButton: {
    width: 62,
    height: 44,

    alignItems: "flex-start",
    justifyContent: "center",
  },

  pressed: {
    opacity: 0.75,
  },
});

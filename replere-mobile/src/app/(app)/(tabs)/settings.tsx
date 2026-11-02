import { useState } from "react";
import { StyleSheet, Text, View } from "react-native";

import { useAuth } from "@/auth/context/AuthContext";
import Button from "@/components/ui/Button";
import SignOutSheet from "@/components/ui/SignOutSheet";
import { colors } from "@/theme/colors";
import { textStyles } from "@/theme/typography";

export default function SettingsScreen() {
  const { logout } = useAuth();

  const [showSignOutConfirmation, setShowSignOutConfirmation] = useState(false);

  const [isSigningOut, setIsSigningOut] = useState(false);

  async function handleSignOut() {
    setIsSigningOut(true);

    try {
      await logout();
    } catch {
      setIsSigningOut(false);
    }
  }

  return (
    <View style={styles.screen}>
      <View style={styles.pageContent}>
        <View style={styles.pageBody}>
          <View style={styles.heading}>
            <Text style={styles.title}>Account</Text>

            <Text style={styles.description}>Manage your replere account.</Text>
          </View>

          <View style={styles.accountDetails}>
            <Text style={styles.accountLabel}>Status</Text>

            <Text style={styles.accountValue}>Signed in</Text>
          </View>

          <Text style={styles.accountDescription}>
            Your pantry and recipes remain saved to your account when you sign out.
          </Text>
        </View>

        <View style={styles.actions}>
          <Button
            label="Sign out"
            variant="secondary"
            onPress={() => setShowSignOutConfirmation(true)}
          />
        </View>
      </View>

      <SignOutSheet
        visible={showSignOutConfirmation}
        loading={isSigningOut}
        onConfirm={handleSignOut}
        onCancel={() => setShowSignOutConfirmation(false)}
      />
    </View>
  );
}

const styles = StyleSheet.create({
  screen: {
    flex: 1,

    backgroundColor: colors.background,
  },

  pageContent: {
    flex: 1,

    justifyContent: "space-between",

    paddingHorizontal: 24,
    paddingTop: 24,
    paddingBottom: 28,
  },

  pageBody: {
    gap: 24,
  },

  heading: {
    gap: 8,
  },

  title: {
    ...textStyles.title,

    color: colors.text,
  },

  description: {
    ...textStyles.bodySmall,

    color: colors.textSecondary,
  },

  accountDetails: {
    minHeight: 86,

    padding: 16,

    gap: 12,

    backgroundColor: colors.surface,

    borderWidth: 1,
    borderColor: colors.border,
    borderRadius: 18,
  },

  accountLabel: {
    ...textStyles.caption,

    color: colors.textSecondary,
  },

  accountValue: {
    fontFamily: "Lato_700Bold",

    fontSize: 17,
    lineHeight: 24,

    color: colors.text,
  },

  accountDescription: {
    ...textStyles.bodySmall,

    color: colors.textSecondary,
  },

  actions: {
    paddingTop: 24,
  },
});

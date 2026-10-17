import { router } from "expo-router";
import { useState } from "react";
import {
  KeyboardAvoidingView,
  Platform,
  Pressable,
  ScrollView,
  StyleSheet,
  Text,
  View,
} from "react-native";

import { getApiErrorMessage } from "@/api/apiError";
import { useAuth } from "@/auth/context/AuthContext";
import Button from "@/components/ui/Button";
import TextField from "@/components/ui/TextField";
import { colors } from "@/theme/colors";
import { textStyles } from "@/theme/typography";

export default function RegisterScreen() {
  const { register } = useAuth();

  const [email, setEmail] = useState("");

  const [password, setPassword] = useState("");

  const [confirmPassword, setConfirmPassword] = useState("");

  const [isSubmitting, setIsSubmitting] = useState(false);

  const [error, setError] = useState<string | null>(null);

  async function handleRegister() {
    const trimmedEmail = email.trim();

    if (!trimmedEmail || !password || !confirmPassword) {
      setError("Please fill in all fields.");
      return;
    }

    if (password !== confirmPassword) {
      setError("Passwords do not match.");
      return;
    }

    try {
      setIsSubmitting(true);
      setError(null);

      await register(trimmedEmail, password);
    } catch (error) {
      setError(getApiErrorMessage(error));
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <KeyboardAvoidingView
      style={styles.screen}
      behavior={Platform.OS === "ios" ? "padding" : undefined}
    >
      <ScrollView
        contentContainerStyle={styles.scrollContent}
        keyboardShouldPersistTaps="handled"
        keyboardDismissMode={Platform.OS === "ios" ? "interactive" : "on-drag"}
        showsVerticalScrollIndicator={false}
      >
        <View style={styles.header}>
          <Pressable
            style={styles.backButton}
            onPress={() => router.back()}
            accessibilityRole="button"
            accessibilityLabel="Go back"
            hitSlop={8}
          >
            <Text style={styles.backIcon}>‹</Text>
          </Pressable>
        </View>

        <View style={styles.pageContent}>
          <View style={styles.pageBody}>
            <View style={styles.heading}>
              <Text style={styles.title}>Create account</Text>

              <Text style={styles.description}>
                Create an account to start managing your pantry.
              </Text>
            </View>

            <View style={styles.form}>
              <TextField
                label="Email"
                value={email}
                onChangeText={setEmail}
                placeholder="name@example.com"
                keyboardType="email-address"
                autoCapitalize="none"
                autoCorrect={false}
                autoComplete="email"
                textContentType="emailAddress"
              />

              <TextField
                label="Password"
                value={password}
                onChangeText={setPassword}
                placeholder="Password"
                secureTextEntry
                autoCapitalize="none"
                autoCorrect={false}
                autoComplete="new-password"
                textContentType="newPassword"
                guidance="Use at least 8 characters."
              />

              <TextField
                label="Confirm password"
                value={confirmPassword}
                onChangeText={setConfirmPassword}
                placeholder="Confirm password"
                secureTextEntry
                autoCapitalize="none"
                autoCorrect={false}
                autoComplete="new-password"
                textContentType="newPassword"
                guidance="Enter the same password again."
              />

              {error && <Text style={styles.error}>{error}</Text>}
            </View>
          </View>

          <View style={styles.actions}>
            <Button label="Create account" onPress={handleRegister} loading={isSubmitting} />

            <Pressable
              style={styles.textAction}
              onPress={() => router.replace("/(auth)/login")}
              accessibilityRole="button"
            >
              <Text style={styles.textActionLabel}>Already have an account? Log in</Text>
            </Pressable>
          </View>
        </View>
      </ScrollView>
    </KeyboardAvoidingView>
  );
}

const styles = StyleSheet.create({
  screen: {
    flex: 1,
    backgroundColor: colors.background,
  },

  scrollContent: {
    flexGrow: 1,
  },

  header: {
    height: 52,

    justifyContent: "center",

    paddingHorizontal: 24,
  },

  backButton: {
    width: 44,
    height: 44,

    alignItems: "flex-start",
    justifyContent: "center",
  },

  backIcon: {
    fontFamily: "Lato_700Bold",
    fontSize: 32,
    lineHeight: 32,

    color: colors.primary,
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

  form: {
    gap: 20,
  },

  error: {
    ...textStyles.caption,
    color: colors.destructive,
  },

  actions: {
    gap: 10,
    paddingTop: 24,
  },

  textAction: {
    minHeight: 44,

    alignItems: "center",
    justifyContent: "center",
  },

  textActionLabel: {
    ...textStyles.action,
    color: colors.primary,
  },
});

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

export default function LoginScreen() {
  const { login } = useAuth();

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");

  const [isSubmitting, setIsSubmitting] = useState(false);

  const [error, setError] = useState<string | null>(null);

  async function handleLogin() {
    const trimmedEmail = email.trim();

    if (!trimmedEmail || !password) {
      setError("Please fill in all fields.");
      return;
    }

    try {
      setIsSubmitting(true);
      setError(null);

      await login(trimmedEmail, password);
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
          <Text style={styles.wordmark}>StockIt</Text>
        </View>

        <View style={styles.pageContent}>
          <View style={styles.pageBody}>
            <View style={styles.heading}>
              <Text style={styles.title}>Log in</Text>

              <Text style={styles.description}>Welcome back.</Text>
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
                autoComplete="password"
                textContentType="password"
              />

              {error && <Text style={styles.error}>{error}</Text>}
            </View>
          </View>

          <View style={styles.actions}>
            <Button label="Log in" onPress={handleLogin} loading={isSubmitting} />

            <Pressable
              style={styles.textAction}
              onPress={() => router.push("/(auth)/register")}
              accessibilityRole="button"
            >
              <Text style={styles.textActionLabel}>Create account</Text>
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

  wordmark: {
    fontFamily: "Lato_900Black",
    fontSize: 23,
    lineHeight: 28,
    letterSpacing: -0.7,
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

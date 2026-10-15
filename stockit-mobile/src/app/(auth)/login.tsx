import {
    useState,
} from "react";

import {
    ActivityIndicator,
    Button,
    Text,
    TextInput,
    View,
} from "react-native";

import { Link } from "expo-router";

import { useAuth } from "@/auth/context/AuthContext";
import { getApiErrorMessage } from "@/api/apiError";

export default function LoginScreen() {
    const { login } = useAuth();

    const [email, setEmail] =
        useState("");

    const [password, setPassword] =
        useState("");

    const [isSubmitting, setIsSubmitting] =
        useState(false);

    const [error, setError] =
        useState<string | null>(null);

    async function handleLogin() {
        try {
            setIsSubmitting(true);
            setError(null);

            await login(
                email.trim(),
                password,
            );
        } catch (error) {
            setError(
                getApiErrorMessage(error),
            );
        } finally {
            setIsSubmitting(false);
        }
    }

    return (
        <View>
            <Text>Log in</Text>

            <TextInput
                value={email}
                onChangeText={setEmail}
                placeholder="Email"
                autoCapitalize="none"
                autoCorrect={false}
                keyboardType="email-address"
            />

            <TextInput
                value={password}
                onChangeText={setPassword}
                placeholder="Password"
                secureTextEntry
            />

            {error && (
                <Text>{error}</Text>
            )}

            {isSubmitting ? (
                <ActivityIndicator />
            ) : (
                <Button
                    title="Log in"
                    onPress={handleLogin}
                />
            )}

            <Link href="../(auth)/register">
                Create account
            </Link>
        </View>
    );
}
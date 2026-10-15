import {
    Redirect,
    Slot,
} from "expo-router";

import { useAuth } from "@/auth/context/AuthContext";

export default function AuthLayout() {
    const { status } = useAuth();

    if (status === "loading") {
        return null;
    }

    if (status === "authenticated") {
        return (
            <Redirect href="../(app)/(tabs)/pantry" />
        );
    }

    return <Slot />;
}
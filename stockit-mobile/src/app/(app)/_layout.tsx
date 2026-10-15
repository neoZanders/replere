import {
    Redirect,
    Slot,
} from "expo-router";

import { useAuth } from "@/auth/context/AuthContext";

export default function AppLayout() {
    const { status } = useAuth();

    if (status === "loading") {
        return null;
    }

    if (status === "unauthenticated") {
        return (
            <Redirect href="../(auth)/login" />
        );
    }

    return <Slot />;
}
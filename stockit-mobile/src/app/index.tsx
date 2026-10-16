import { Redirect } from "expo-router";

import { useAuth } from "@/auth/context/AuthContext";

export default function Index() {
  const { status } = useAuth();

  if (status === "loading") {
    return null;
  }

  if (status === "authenticated") {
    return <Redirect href="/(app)/(tabs)/pantry" />;
  }

  return <Redirect href="/(auth)/login" />;
}

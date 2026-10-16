import { Button, Text, View } from "react-native";
import { Link } from "expo-router";

export default function RegisterScreen() {
  return (
    <View>
      <Text>Create account</Text>

      <Link href="/(auth)/login" asChild>
        <Button title="Back to login" />
      </Link>
    </View>
  );
}

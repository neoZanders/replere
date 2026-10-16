import { Tabs } from "expo-router";

export default function TabsLayout() {
  return (
    <Tabs>
      <Tabs.Screen name="pantry" options={{ title: "Pantry" }} />

      <Tabs.Screen name="recipes" options={{ title: "Recipes" }} />

      <Tabs.Screen name="shopping" options={{ title: "Shopping" }} />
    </Tabs>
  );
}

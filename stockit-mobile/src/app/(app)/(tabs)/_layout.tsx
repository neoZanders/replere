import { Tabs } from "expo-router";

import AppHeader from "@/components/navigation/AppHeader";
import PrimaryNavigation from "@/components/navigation/PrimaryNavigation";

export default function TabsLayout() {
  return (
    <Tabs
      backBehavior="history"
      tabBar={(props) => <PrimaryNavigation {...props} />}
      screenOptions={{
        headerShown: true,
        tabBarHideOnKeyboard: true,
      }}
    >
      <Tabs.Screen
        name="pantry"
        options={{
          title: "Pantry",
          header: () => <AppHeader section="pantry" />,
        }}
      />

      <Tabs.Screen
        name="recipes"
        options={{
          title: "Recipes",
          header: () => <AppHeader section="recipes" />,
        }}
      />

      <Tabs.Screen
        name="shopping"
        options={{
          title: "Shopping",
          header: () => <AppHeader section="shopping" />,
        }}
      />

      <Tabs.Screen
        name="settings"
        options={{
          href: null,
          title: "Account",
          header: () => <AppHeader section="pantry" variant="back" accountActive />,
        }}
      />
    </Tabs>
  );
}

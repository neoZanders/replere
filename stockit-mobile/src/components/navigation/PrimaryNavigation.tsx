import { Tabs } from "expo-router";
import { Archive, BookOpen, ShoppingBasket } from "lucide-react-native";
import type { ComponentProps } from "react";
import { Pressable, StyleSheet, Text, View } from "react-native";
import { useSafeAreaInsets } from "react-native-safe-area-context";

import type { AppSection } from "@/components/navigation/AppHeader";
import { colors } from "@/theme/colors";
import { typography } from "@/theme/typography";

type TabsProps = ComponentProps<typeof Tabs>;

type TabBarProps = Parameters<NonNullable<TabsProps["tabBar"]>>[0];

const destinations = [
  {
    route: "pantry",
    label: "Pantry",
    icon: Archive,
  },
  {
    route: "recipes",
    label: "Recipes",
    icon: BookOpen,
  },
  {
    route: "shopping",
    label: "Shopping",
    icon: ShoppingBasket,
  },
] as const;

function isAppSection(value: unknown): value is AppSection {
  return value === "pantry" || value === "recipes" || value === "shopping";
}

export default function PrimaryNavigation({ state, navigation }: TabBarProps) {
  const insets = useSafeAreaInsets();

  const currentRoute = state.routes[state.index];

  if (!currentRoute) {
    return null;
  }

  let activeSection: AppSection = "pantry";

  if (isAppSection(currentRoute.name)) {
    activeSection = currentRoute.name;
  }

  if (currentRoute.name === "settings") {
    const params = currentRoute.params as
      | {
          from?: unknown;
        }
      | undefined;

    if (isAppSection(params?.from)) {
      activeSection = params.from;
    }
  }

  return (
    <View
      style={[
        styles.navigation,
        {
          height: 66 + insets.bottom,
          paddingBottom: insets.bottom,
        },
      ]}
    >
      <View style={styles.destinations}>
        {destinations.map((destination) => {
          const route = state.routes.find((candidate) => candidate.name === destination.route);

          if (!route) {
            return null;
          }

          const routeKey = route.key;
          const routeName = route.name;

          const isActive = destination.route === activeSection;

          const Icon = destination.icon;

          function handlePress() {
            const event = navigation.emit({
              type: "tabPress",
              target: routeKey,
              canPreventDefault: true,
            });

            if (!event.defaultPrevented) {
              navigation.navigate(routeName);
            }
          }

          function handleLongPress() {
            navigation.emit({
              type: "tabLongPress",
              target: routeKey,
            });
          }

          return (
            <Pressable
              key={destination.route}
              accessibilityRole="button"
              accessibilityState={{
                selected: isActive,
              }}
              accessibilityLabel={destination.label}
              onPress={handlePress}
              onLongPress={handleLongPress}
              style={({ pressed }) => [styles.destination, pressed && styles.pressed]}
            >
              <View style={[styles.iconContainer, isActive && styles.iconContainerActive]}>
                <Icon
                  size={21}
                  strokeWidth={1.7}
                  color={isActive ? colors.primary : colors.textSecondary}
                />
              </View>

              <Text style={[styles.label, isActive && styles.labelActive]}>
                {destination.label}
              </Text>
            </Pressable>
          );
        })}
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  navigation: {
    backgroundColor: colors.surface,

    borderTopWidth: 1,
    borderTopColor: colors.border,
  },

  destinations: {
    height: 66,

    flexDirection: "row",
    alignItems: "flex-start",

    paddingTop: 10,
    paddingHorizontal: 20,
    paddingBottom: 8,
  },

  destination: {
    flex: 1,
    height: 48,

    alignItems: "center",

    gap: 4,
  },

  iconContainer: {
    width: 60,
    height: 30,

    alignItems: "center",
    justifyContent: "center",

    borderRadius: 100,
  },

  iconContainerActive: {
    backgroundColor: colors.primarySoft,
  },

  label: {
    fontFamily: typography.regular,

    fontSize: 12,
    lineHeight: 14,

    color: colors.textSecondary,
  },

  labelActive: {
    fontFamily: typography.bold,

    color: colors.primary,
  },

  pressed: {
    opacity: 0.7,
  },
});

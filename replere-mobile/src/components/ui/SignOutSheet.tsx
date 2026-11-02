import { Modal, Pressable, StyleSheet, Text, View } from "react-native";
import { useSafeAreaInsets } from "react-native-safe-area-context";

import Button from "@/components/ui/Button";
import { colors } from "@/theme/colors";
import { textStyles } from "@/theme/typography";

type SignOutSheetProps = {
  visible: boolean;
  loading: boolean;
  onConfirm: () => void;
  onCancel: () => void;
};

export default function SignOutSheet({ visible, loading, onConfirm, onCancel }: SignOutSheetProps) {
  const insets = useSafeAreaInsets();

  function handleCancel() {
    if (!loading) {
      onCancel();
    }
  }

  return (
    <Modal
      visible={visible}
      transparent
      animationType="slide"
      statusBarTranslucent
      onRequestClose={handleCancel}
    >
      <View style={styles.modal}>
        <Pressable
          style={styles.scrim}
          onPress={handleCancel}
          disabled={loading}
          accessibilityRole="button"
          accessibilityLabel="Close sign out confirmation"
        />

        <View
          style={[
            styles.sheet,
            {
              paddingBottom: Math.max(insets.bottom, 10),
            },
          ]}
        >
          <View style={styles.handleContainer}>
            <View style={styles.handle} />
          </View>

          <View style={styles.content}>
            <Text style={styles.title}>Sign out?</Text>

            <Text style={styles.description}>Are you sure you want to sign out of replere?</Text>
          </View>

          <View style={styles.actions}>
            <Button label="Sign out" onPress={onConfirm} loading={loading} />

            <Button label="Cancel" variant="secondary" onPress={handleCancel} disabled={loading} />
          </View>
        </View>
      </View>
    </Modal>
  );
}

const styles = StyleSheet.create({
  modal: {
    flex: 1,

    justifyContent: "flex-end",
  },

  scrim: {
    position: "absolute",

    top: 0,
    right: 0,
    bottom: 0,
    left: 0,

    backgroundColor: "rgba(37, 46, 39, 0.45)",
  },

  sheet: {
    minHeight: 280,

    paddingTop: 12,
    paddingHorizontal: 24,

    gap: 20,

    backgroundColor: colors.surface,

    borderTopLeftRadius: 24,
    borderTopRightRadius: 24,
  },

  handleContainer: {
    width: "100%",
    height: 4,

    alignItems: "center",
  },

  handle: {
    width: 36,
    height: 4,

    backgroundColor: colors.border,

    borderRadius: 100,
  },

  content: {
    gap: 8,
  },

  title: {
    fontFamily: "Lato_900Black",

    fontSize: 24,
    lineHeight: 34,

    color: colors.text,
  },

  description: {
    ...textStyles.bodySmall,

    color: colors.textSecondary,
  },

  actions: {
    gap: 10,
  },
});

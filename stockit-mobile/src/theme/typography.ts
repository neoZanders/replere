export const typography = {
  regular: "Lato_400Regular",
  bold: "Lato_700Bold",
  black: "Lato_900Black",
} as const;

export const textStyles = {
  body: {
    fontFamily: typography.regular,
    fontSize: 16,
  },

  label: {
    fontFamily: typography.bold,
    fontSize: 14,
  },

  button: {
    fontFamily: typography.bold,
    fontSize: 16,
  },

  title: {
    fontFamily: typography.black,
    fontSize: 28,
  },
} as const;

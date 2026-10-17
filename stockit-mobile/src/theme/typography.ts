export const typography = {
  regular: "Lato_400Regular",
  bold: "Lato_700Bold",
  black: "Lato_900Black",
} as const;

export const textStyles = {
  title: {
    fontFamily: typography.black,
    fontSize: 32,
    lineHeight: 37,
    letterSpacing: -0.8,
  },

  body: {
    fontFamily: typography.regular,
    fontSize: 16,
    lineHeight: 22,
  },

  bodySmall: {
    fontFamily: typography.regular,
    fontSize: 15,
    lineHeight: 21,
  },

  bodyBold: {
    fontFamily: typography.bold,
    fontSize: 16,
    lineHeight: 19,
  },

  action: {
    fontFamily: typography.bold,
    fontSize: 15,
    lineHeight: 18,
  },

  label: {
    fontFamily: typography.bold,
    fontSize: 14,
    lineHeight: 20,
  },

  caption: {
    fontFamily: typography.regular,
    fontSize: 13,
    lineHeight: 18,
  },
} as const;

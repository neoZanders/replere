import type { SvgProps } from "react-native-svg";

import OpenSlotSvg from "../../../assets/brand/open-slot.svg";
import { colors } from "@/theme/colors";

type OpenSlotMarkProps = Omit<SvgProps, "width" | "height" | "color"> & {
  size?: number;
  color?: string;
};

export default function OpenSlotMark({
  size = 23,
  color = colors.primary,
  ...props
}: OpenSlotMarkProps) {
  return <OpenSlotSvg width={size} height={size} color={color} {...props} />;
}

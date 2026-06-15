import type { ComponentType } from 'react';
import {
  IconBook,
  IconBriefcase,
  IconBuilding,
  IconCar,
  IconCircle,
  IconGamepad,
  IconHeart,
  IconHome,
  IconPlusCircle,
  IconShirt,
  IconShoppingCart,
  IconTrendingUp,
  IconTv,
  IconUtensils,
  IconWallet,
} from './icons';

interface IconComponent {
  size?: number;
}

const ICON_MAP: Record<string, ComponentType<IconComponent>> = {
  'shopping-cart': IconShoppingCart,
  'car': IconCar,
  'home': IconHome,
  'heart': IconHeart,
  'gamepad': IconGamepad,
  'shirt': IconShirt,
  'book': IconBook,
  'tv': IconTv,
  'utensils': IconUtensils,
  'circle': IconCircle,
  'wallet': IconWallet,
  'briefcase': IconBriefcase,
  'building': IconBuilding,
  'trending-up': IconTrendingUp,
  'plus-circle': IconPlusCircle,
};

export const AVAILABLE_ICONS = Object.keys(ICON_MAP);

interface CategoryIconProps {
  icon: string;
  size?: number;
}

export default function CategoryIcon({ icon, size = 16 }: CategoryIconProps) {
  const Component = ICON_MAP[icon] ?? IconCircle;
  return <Component size={size} />;
}

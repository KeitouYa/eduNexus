interface UserAvatarProps {
  user: { username: string } | null;
  size?: 'sm' | 'md' | 'lg';
}

const sizes = {
  sm: 'w-8 h-8 text-sm',
  md: 'w-10 h-10 text-base',
  lg: 'w-16 h-16 text-2xl',
};

export default function UserAvatar({ user, size = 'md' }: UserAvatarProps) {
  return (
    <div
      className={`rounded-full bg-blue-100 text-blue-700 flex items-center justify-center font-medium ${sizes[size]}`}
    >
      {user?.username?.charAt(0).toUpperCase() || '?'}
    </div>
  );
}

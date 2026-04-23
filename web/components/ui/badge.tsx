import React from 'react';

interface BadgeProps {
  variant?: 'default' | 'secondary';
  className?: string;
  children: React.ReactNode;
}

export const Badge: React.FC<BadgeProps> = ({ variant = 'default', className, children }) => {
  const baseClasses = "inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-semibold transition-colors focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2";
  
  const variantClasses = variant === 'default' 
    ? "bg-primary text-primary-foreground hover:bg-primary/80"
    : "bg-secondary text-secondary-foreground hover:bg-secondary/80";
  
  return (
    <div className={`${baseClasses} ${variantClasses} ${className || ''}`}>
      {children}
    </div>
  );
};

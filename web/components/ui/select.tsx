import React from 'react';

interface SelectProps {
  value: string;
  onValueChange: (value: string) => void;
  children: React.ReactNode;
  className?: string;
}

export const Select: React.FC<SelectProps> = ({ value, onValueChange, children, className }) => {
  return (
    <select 
      value={value} 
      onChange={(e) => onValueChange(e.target.value)}
      className={`w-full px-3 py-2 bg-card border border-border rounded-lg text-foreground ${className || ''}`}
    >
      {children}
    </select>
  );
};

export const SelectTrigger: React.FC<{ className?: string; children: React.ReactNode }> = ({ className, children }) => {
  return <div className={className}>{children}</div>;
};

export const SelectContent: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  return <>{children}</>;
};

export const SelectItem: React.FC<{ value: string; children: React.ReactNode }> = ({ value, children }) => {
  return <option value={value}>{children}</option>;
};

export const SelectValue: React.FC<{ placeholder?: string }> = ({ placeholder }) => {
  return <option value="">{placeholder}</option>;
};

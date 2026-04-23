import React from 'react';

interface TextareaProps {
  value: string;
  onChange: (e: React.ChangeEvent<HTMLTextAreaElement>) => void;
  placeholder?: string;
  className?: string;
  minRows?: number;
}

export const Textarea: React.FC<TextareaProps> = ({ value, onChange, placeholder, className, minRows }) => {
  return (
    <textarea
      value={value}
      onChange={onChange}
      placeholder={placeholder}
      className={`w-full px-3 py-2 bg-card border border-border rounded-lg text-foreground placeholder-muted-foreground ${className || ''}`}
      rows={minRows || 4}
    />
  );
};

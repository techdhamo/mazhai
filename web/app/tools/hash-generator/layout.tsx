import type { Metadata } from "next";

export const metadata: Metadata = {
  title: "Hash Generator - SHA-256, SHA-512, MD5, SHA-1, SHA-3, Bcrypt, Argon2 | Mazhai",
  description: "Free online hash generator supporting SHA-256, SHA-512, SHA-1, SHA-3, MD5, Bcrypt, and Argon2. Generate cryptographic hashes for text and files: 800MB for Free/Guest tier, 10GB for Premium tier. HMAC support, password hashing with cost factors, and zero-knowledge local processing.",
  keywords: [
    "hash generator",
    "SHA-256 generator",
    "SHA-512 generator",
    "SHA-1 generator",
    "SHA-3 generator",
    "MD5 generator",
    "Bcrypt generator",
    "Argon2 generator",
    "SHA256",
    "SHA512",
    "SHA1",
    "SHA3",
    "SHA-256 hash",
    "SHA-512 hash",
    "SHA-1 hash",
    "SHA-3 hash",
    "MD5 hash",
    "Bcrypt hash",
    "Argon2 hash",
    "HMAC generator",
    "HMAC-SHA256",
    "cryptographic hash",
    "file hash generator",
    "checksum calculator",
    "password hash generator",
    "hash calculator",
    "online hash tool",
    "secure hash algorithm",
    "hash function",
    "message digest",
    "file integrity checker",
    "data verification",
    "SHA-2",
    "SHA2",
    "hash online",
    "free hash generator",
    "text hash",
    "file checksum"
  ],
  openGraph: {
    title: "Hash Generator - SHA-256, SHA-512, MD5, SHA-3, Bcrypt, Argon2",
    description: "Generate cryptographic hashes locally with support for SHA-256, SHA-512, SHA-1, SHA-3, MD5, Bcrypt, and Argon2. Process files: 800MB Free/Guest, 10GB Premium with HMAC and password hashing features.",
    type: "website",
    url: "https://mazhai.dev/tools/hash-generator",
  },
  twitter: {
    card: "summary_large_image",
    title: "Hash Generator - SHA-256, SHA-512, MD5, SHA-3, Bcrypt, Argon2",
    description: "Cryptographic hash generator with SHA-256, SHA-512, SHA-1, SHA-3, MD5, Bcrypt, Argon2. Local processing, 800MB (Free/Guest) or 10GB (Premium) files, HMAC generation.",
  },
  alternates: {
    canonical: "https://mazhai.dev/tools/hash-generator",
  },
  robots: {
    index: true,
    follow: true,
  },
};

export default function HashGeneratorLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <>
      {children}
      <script
        type="application/ld+json"
        dangerouslySetInnerHTML={{
          __html: JSON.stringify({
            "@context": "https://schema.org",
            "@type": "SoftwareApplication",
            "name": "Hash Generator",
            "applicationCategory": "DeveloperApplication",
            "operatingSystem": "Web Browser",
            "offers": {
              "@type": "Offer",
              "price": "0",
              "priceCurrency": "USD"
            },
            "description": "Free online hash generator supporting SHA-256, SHA-512, SHA-1, SHA-3, MD5, Bcrypt, and Argon2 algorithms. Generate cryptographic hashes for text and files: 800MB for Free/Guest tier, 10GB for Premium tier with HMAC support and password hashing features.",
            "featureList": [
              "SHA-256 hash generation",
              "SHA-512 hash generation",
              "SHA-1 hash generation",
              "SHA-3 hash generation",
              "MD5 hash generation",
              "Bcrypt password hashing",
              "Argon2 password hashing",
              "HMAC generation",
              "File hashing: 800MB (Free/Guest), 10GB (Premium)",
              "Local processing (zero-knowledge)",
              "Cost factor tuning for Bcrypt/Argon2",
              "Crack time estimation"
            ],
            "browserRequirements": "Requires JavaScript and WebAssembly support",
            "softwareVersion": "1.0",
            "author": {
              "@type": "Organization",
              "name": "Mazhai"
            },
            "aggregateRating": {
              "@type": "AggregateRating",
              "ratingValue": "5",
              "ratingCount": "1"
            }
          })
        }}
      />
      <script
        type="application/ld+json"
        dangerouslySetInnerHTML={{
          __html: JSON.stringify({
            "@context": "https://schema.org",
            "@type": "WebApplication",
            "name": "Cryptographic Hash Generator",
            "url": "https://mazhai.dev/tools/hash-generator",
            "description": "Generate secure cryptographic hashes using SHA-256, SHA-512, SHA-1, SHA-3, MD5, Bcrypt, and Argon2 algorithms. Supports text input and file uploads: 800MB for Free/Guest tier, 10GB for Premium tier with local processing.",
            "applicationCategory": "SecurityApplication",
            "operatingSystem": "Any (Web-based)",
            "permissions": "No server upload required - all processing happens locally",
            "featureList": [
              "Multiple hash algorithms: SHA-256, SHA-512, SHA-1, SHA-3, MD5",
              "Password hashing: Bcrypt, Argon2",
              "HMAC (Hash-based Message Authentication Code)",
              "Large file support: 800MB (Free/Guest), 10GB (Premium)",
              "WebAssembly-powered performance",
              "Zero-knowledge architecture",
              "Local-only processing"
            ]
          })
        }}
      />
      <script
        type="application/ld+json"
        dangerouslySetInnerHTML={{
          __html: JSON.stringify({
            "@context": "https://schema.org",
            "@type": "FAQPage",
            "mainEntity": [
              {
                "@type": "Question",
                "name": "What hash algorithms are supported?",
                "acceptedAnswer": {
                  "@type": "Answer",
                  "text": "The hash generator supports SHA-256, SHA-512, SHA-1, SHA-3, MD5 for general hashing, and Bcrypt and Argon2 for password hashing. HMAC mode is available for all non-password algorithms."
                }
              },
              {
                "@type": "Question",
                "name": "Is SHA-256 secure?",
                "acceptedAnswer": {
                  "@type": "Answer",
                  "text": "Yes, SHA-256 is a cryptographically secure hash function widely used in security applications and protocols. It produces a 256-bit hash value and is part of the SHA-2 family."
                }
              },
              {
                "@type": "Question",
                "name": "Can I hash large files?",
                "acceptedAnswer": {
                  "@type": "Answer",
                  "text": "Yes, the hash generator supports large files using WebAssembly-powered streaming: 800MB for Free and Guest tiers, 10GB for Premium tier. All processing happens locally in your browser without uploading to any server. Premium tier 10GB processing depends on your machine's RAM and CPU capabilities."
                }
              },
              {
                "@type": "Question",
                "name": "What is the difference between MD5 and SHA-256?",
                "acceptedAnswer": {
                  "@type": "Answer",
                  "text": "MD5 produces a 128-bit hash and is suitable for checksums and non-security purposes but is not recommended for cryptographic security. SHA-256 produces a 256-bit hash and is cryptographically secure, making it suitable for security-critical applications."
                }
              }
            ]
          })
        }}
      />
    </>
  );
}

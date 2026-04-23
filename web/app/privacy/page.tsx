import Link from 'next/link';

export default function PrivacyPage() {
  return (
    <div className="min-h-screen bg-background cyber-grid">
      <div className="container mx-auto px-4 py-12 max-w-4xl">
        <div className="bg-card rounded-2xl shadow-xl border border-border p-8">
          <div className="mb-8">
            <Link href="/" className="text-secondary hover:text-secondary/80 mb-4 inline-block">
              ← Back to Home
            </Link>
            <h1 className="text-4xl font-bold bg-gradient-to-r from-primary to-secondary bg-clip-text text-transparent mb-4">
              Privacy Policy
            </h1>
            <p className="text-muted-foreground">
              Last updated: {new Date().toLocaleDateString('en-US', { year: 'numeric', month: 'long', day: 'numeric' })}
            </p>
          </div>

          <div className="space-y-8 text-foreground">
            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">1. Privacy-First Commitment</h2>
              <p className="text-muted-foreground leading-relaxed">
                At Mazhai, we are committed to protecting your privacy. Our platform is built on a local-first architecture 
                that minimizes data collection and maximizes user privacy. This policy explains how we handle your information.
              </p>
            </section>

            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">2. Information We Collect</h2>
              <div className="space-y-4 text-muted-foreground">
                <p>
                  <strong className="text-foreground">2.1 Minimal Data Collection:</strong> We collect only the information necessary to provide our services:
                </p>
                <ul className="list-disc list-inside space-y-2 ml-4">
                  <li>Account information (email, name) for registered users</li>
                  <li>Usage analytics to improve our services</li>
                  <li>Technical data for service maintenance</li>
                </ul>
                <p>
                  <strong className="text-foreground">2.2 Local Processing:</strong> Most of our tools process data locally in your browser and never send sensitive information to our servers.
                </p>
              </div>
            </section>

            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">3. How We Use Your Information</h2>
              <ul className="list-disc list-inside text-muted-foreground space-y-2 ml-4">
                <li>To provide and maintain our services</li>
                <li>To improve user experience and tool performance</li>
                <li>To ensure service security and prevent abuse</li>
                <li>To communicate with you about service updates</li>
                <li>To analyze usage patterns for product development</li>
              </ul>
            </section>

            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">4. Data Processing Principles</h2>
              <div className="space-y-4 text-muted-foreground">
                <p>
                  <strong className="text-foreground">4.1 Local-First Architecture:</strong> Our tools are designed to process data locally whenever possible. 
                  This includes:
                </p>
                <ul className="list-disc list-inside space-y-2 ml-4">
                  <li>Hash generation and cryptographic operations</li>
                  <li>Code analysis and formatting</li>
                  <li>File processing and conversions</li>
                  <li>Text manipulation and encoding</li>
                </ul>
                <p>
                  <strong className="text-foreground">4.2 Minimal Server Processing:</strong> Only essential data is sent to our servers, 
                  such as account management and service analytics.
                </p>
              </div>
            </section>

            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">5. Data Security</h2>
              <div className="space-y-4 text-muted-foreground">
                <p>
                  <strong className="text-foreground">5.1 Technical Measures:</strong> We implement industry-standard security measures including:
                </p>
                <ul className="list-disc list-inside space-y-2 ml-4">
                  <li>End-to-end encryption for data transmission</li>
                  <li>Secure storage of account information</li>
                  <li>Regular security audits and updates</li>
                  <li>Access controls and authentication systems</li>
                </ul>
                <p>
                  <strong className="text-foreground">5.2 Local Security:</strong> Since most processing happens locally, your sensitive data never leaves your device.
                </p>
              </div>
            </section>

            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">6. Cookies and Tracking</h2>
              <div className="space-y-4 text-muted-foreground">
                <p>
                  <strong className="text-foreground">6.1 Essential Cookies:</strong> We use minimal cookies necessary for:
                </p>
                <ul className="list-disc list-inside space-y-2 ml-4">
                  <li>Maintaining user sessions</li>
                  <li>Remembering user preferences</li>
                  <li>Service functionality</li>
                </ul>
                <p>
                  <strong className="text-foreground">6.2 No Tracking:</strong> We do not use third-party tracking services or sell user data to advertisers.
                </p>
              </div>
            </section>

            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">7. Third-Party Services</h2>
              <p className="text-muted-foreground leading-relaxed">
                We may use limited third-party services for essential functions like authentication and analytics. 
                All third-party services are carefully vetted to ensure they comply with our privacy standards.
              </p>
            </section>

            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">8. Data Retention</h2>
              <div className="space-y-4 text-muted-foreground">
                <p>
                  <strong className="text-foreground">8.1 User Data:</strong> Account data is retained only as long as necessary to provide our services.
                </p>
                <p>
                  <strong className="text-foreground">8.2 Local Data:</strong> Data processed locally in your browser is not stored on our servers.
                </p>
                <p>
                  <strong className="text-foreground">8.3 Deletion:</strong> You can request deletion of your account and associated data at any time.
                </p>
              </div>
            </section>

            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">9. Your Rights</h2>
              <p className="text-muted-foreground leading-relaxed mb-4">
                You have the following rights regarding your personal information:
              </p>
              <ul className="list-disc list-inside text-muted-foreground space-y-2 ml-4">
                <li>Access to your personal data</li>
                <li>Correction of inaccurate data</li>
                <li>Deletion of your account and data</li>
                <li>Portability of your data</li>
                <li>Opt-out of non-essential data processing</li>
              </ul>
            </section>

            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">10. Children's Privacy</h2>
              <p className="text-muted-foreground leading-relaxed">
                Our service is not intended for children under 13. We do not knowingly collect personal information 
                from children under 13 years of age.
              </p>
            </section>

            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">11. International Data Transfers</h2>
              <p className="text-muted-foreground leading-relaxed">
                Since most data processing happens locally, international data transfers are minimal. 
                Any necessary transfers comply with applicable data protection laws.
              </p>
            </section>

            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">12. Changes to This Policy</h2>
              <p className="text-muted-foreground leading-relaxed">
                We may update this privacy policy from time to time. We will notify users of significant changes 
                and post the updated policy on our website with a new effective date.
              </p>
            </section>

            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">13. Contact Us</h2>
              <p className="text-muted-foreground leading-relaxed">
                If you have any questions about this privacy policy or want to exercise your rights, 
                please contact us through our website or support channels.
              </p>
            </section>
          </div>

          <div className="mt-12 pt-8 border-t border-border">
            <p className="text-center text-muted-foreground text-sm">
              © 2026 Mazhai. All rights reserved.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}

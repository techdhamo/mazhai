import Link from 'next/link';

export default function TermsPage() {
  return (
    <div className="min-h-screen bg-background cyber-grid">
      <div className="container mx-auto px-4 py-12 max-w-4xl">
        <div className="bg-card rounded-2xl shadow-xl border border-border p-8">
          <div className="mb-8">
            <Link href="/" className="text-secondary hover:text-secondary/80 mb-4 inline-block">
              ← Back to Home
            </Link>
            <h1 className="text-4xl font-bold bg-gradient-to-r from-primary to-secondary bg-clip-text text-transparent mb-4">
              Terms of Service
            </h1>
            <p className="text-muted-foreground">
              Last updated: {new Date().toLocaleDateString('en-US', { year: 'numeric', month: 'long', day: 'numeric' })}
            </p>
          </div>

          <div className="space-y-8 text-foreground">
            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">1. Acceptance of Terms</h2>
              <p className="text-muted-foreground leading-relaxed">
                By accessing and using Mazhai, you accept and agree to be bound by the terms and provision of this agreement. 
                If you do not agree to abide by the above, please do not use this service.
              </p>
            </section>

            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">2. Description of Service</h2>
              <p className="text-muted-foreground leading-relaxed mb-4">
                Mazhai is a privacy-first developer tools platform that provides:
              </p>
              <ul className="list-disc list-inside text-muted-foreground space-y-2 ml-4">
                <li>100+ developer tools for various programming tasks</li>
                <li>Local-first architecture with minimal server dependencies</li>
                <li>Multi-Entity Access Framework (MEAF) for tier-based benefits</li>
                <li>Cryptographic tools and utilities</li>
                <li>Code analysis and optimization tools</li>
              </ul>
            </section>

            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">3. User Accounts</h2>
              <div className="space-y-4 text-muted-foreground">
                <p>
                  <strong className="text-foreground">3.1 Registration:</strong> You may register for an account to access premium features and save your preferences.
                </p>
                <p>
                  <strong className="text-foreground">3.2 Account Security:</strong> You are responsible for maintaining the confidentiality of your account credentials.
                </p>
                <p>
                  <strong className="text-foreground">3.3 Tiers:</strong> Mazhai offers three tiers: GUEST, FREE, and PRO, each with different feature sets and limitations.
                </p>
              </div>
            </section>

            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">4. Privacy and Data Protection</h2>
              <p className="text-muted-foreground leading-relaxed mb-4">
                Mazhai is committed to protecting your privacy. Our key privacy principles include:
              </p>
              <ul className="list-disc list-inside text-muted-foreground space-y-2 ml-4">
                <li>Local processing of sensitive data whenever possible</li>
                <li>Minimal data collection and retention</li>
                <li>No selling of personal data to third parties</li>
                <li>Transparent data practices</li>
                <li>Compliance with applicable data protection laws</li>
              </ul>
              <p className="text-muted-foreground mt-4">
                For detailed information, please refer to our <Link href="/privacy" className="text-secondary hover:underline">Privacy Policy</Link>.
              </p>
            </section>

            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">5. Acceptable Use</h2>
              <p className="text-muted-foreground leading-relaxed mb-4">
                You agree to use Mazhai only for lawful purposes and in accordance with these Terms. You agree not to:
              </p>
              <ul className="list-disc list-inside text-muted-foreground space-y-2 ml-4">
                <li>Use the service for any illegal or unauthorized purpose</li>
                <li>Attempt to gain unauthorized access to our systems</li>
                <li>Interfere with or disrupt the service or servers</li>
                <li>Use the service to transmit malicious code or harmful content</li>
                <li>Violate any applicable laws or regulations</li>
              </ul>
            </section>

            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">6. Intellectual Property</h2>
              <div className="space-y-4 text-muted-foreground">
                <p>
                  <strong className="text-foreground">6.1 Service Content:</strong> The Mazhai service and its original content are owned by us and are protected by intellectual property laws.
                </p>
                <p>
                  <strong className="text-foreground">6.2 User Content:</strong> You retain ownership of any content you input into our tools. However, you grant us a license to use and improve our services based on aggregated usage data.
                </p>
              </div>
            </section>

            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">7. Service Availability</h2>
              <p className="text-muted-foreground leading-relaxed">
                We strive to maintain high availability of the Mazhai service. However, we do not guarantee uninterrupted service 
                and may perform maintenance or updates that could temporarily affect availability.
              </p>
            </section>

            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">8. Limitation of Liability</h2>
              <p className="text-muted-foreground leading-relaxed">
                To the maximum extent permitted by law, Mazhai shall not be liable for any indirect, incidental, special, 
                or consequential damages resulting from your use of the service.
              </p>
            </section>

            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">9. Changes to Terms</h2>
              <p className="text-muted-foreground leading-relaxed">
                We reserve the right to modify these terms at any time. Changes will be effective immediately upon posting. 
                Your continued use of the service constitutes acceptance of any modified terms.
              </p>
            </section>

            <section>
              <h2 className="text-2xl font-semibold text-primary mb-4">10. Contact Information</h2>
              <p className="text-muted-foreground leading-relaxed">
                If you have any questions about these Terms of Service, please contact us through our website or 
                support channels.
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

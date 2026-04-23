import Link from 'next/link';

export default function ForgotPasswordPage() {
  return (
    <div className="min-h-screen flex items-center justify-center bg-background cyber-grid p-4">
      <div className="bg-card rounded-2xl shadow-xl border border-border p-8 w-full max-w-md">
        <div className="text-center mb-8">
          <h1 className="text-3xl font-bold bg-gradient-to-r from-primary to-secondary bg-clip-text text-transparent mb-2">
            Reset Password
          </h1>
          <p className="text-muted-foreground">
            Enter your email to receive password reset instructions
          </p>
        </div>

        <form className="space-y-4 w-full max-w-md">
          <div>
            <label htmlFor="email" className="block text-sm font-medium mb-2 text-foreground">
              Email
            </label>
            <input
              id="email"
              type="email"
              className="w-full px-4 py-2 bg-card border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary text-foreground placeholder-muted-foreground"
              placeholder="email@example.com"
              required
            />
          </div>

          <button
            type="submit"
            className="w-full bg-primary text-background py-2 px-4 rounded-lg hover:bg-primary/90 font-medium"
          >
            Send Reset Instructions
          </button>
        </form>

        <div className="mt-6 text-center text-sm">
          <span className="text-muted-foreground">Remember your password? </span>
          <Link href="/login" className="text-secondary hover:text-secondary/80 font-medium">
            Sign in
          </Link>
        </div>

        <div className="mt-4 text-center">
          <Link href="/register" className="text-sm text-muted-foreground hover:text-foreground">
            Don't have an account? Sign up
          </Link>
        </div>
      </div>
    </div>
  );
}

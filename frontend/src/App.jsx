import { useState } from 'react';
import './App.css';

const API_BASE_URL = 'http://localhost:8081/api/auth';

function App() {
  const [step, setStep] = useState('REGISTER'); // 'REGISTER' | 'VERIFY' | 'SUCCESS'
  const [formData, setFormData] = useState({
    name: '',
    email: '',
    password: '',
  });
  const [otp, setOtp] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  // Step 1: Submit Registration & Trigger Gmail OTP
  const handleRegister = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const response = await fetch(`${API_BASE_URL}/register`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(formData),
      });

      if (!response.ok) {
        const errText = await response.text();
        throw new Error(errText || 'Registration failed. Email may already be registered.');
      }

      setStep('VERIFY');
    } catch (err) {
      setError(err.message || 'Unable to connect to registration service.');
    } finally {
      setLoading(false);
    }
  };

  // Step 2: Verify 6-Digit OTP
  const handleVerifyOtp = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const response = await fetch(`${API_BASE_URL}/verify-otp`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          email: formData.email,
          otp: otp.trim(),
        }),
      });

      const resultText = await response.text();

      if (response.ok && resultText.trim().length > 0) {
        setStep('SUCCESS');
      } else {
        // Backend returns 400 with blank body on wrong/expired OTP
        setError('Invalid or expired OTP. Please check your email and try again.');
      }
    } catch (err) {
      setError('Network error while verifying OTP.');
    } finally {
      setLoading(false);
    }
  };

  const resetFlow = () => {
    setFormData({ name: '', email: '', password: '' });
    setOtp('');
    setError('');
    setStep('REGISTER');
  };

  return (
      <div className="container">
        <div className="card">
          <span className="badge">Microservices Auth</span>

          {step === 'REGISTER' && (
              <>
                <h1>Create Account</h1>
                <p className="subtitle">
                  Enter your details below. We will send a 6-digit verification code to your Gmail.
                </p>

                {error && <div className="alert-error">{error}</div>}

                <form onSubmit={handleRegister}>
                  <div className="form-group">
                    <label>Full Name</label>
                    <input
                        type="text"
                        name="name"
                        placeholder="Rahul Shakya"
                        value={formData.name}
                        onChange={handleChange}
                        required
                    />
                  </div>

                  <div className="form-group">
                    <label>Email Address</label>
                    <input
                        type="email"
                        name="email"
                        placeholder="you@gmail.com"
                        value={formData.email}
                        onChange={handleChange}
                        required
                    />
                  </div>

                  <div className="form-group">
                    <label>Password</label>
                    <input
                        type="password"
                        name="password"
                        placeholder="••••••••"
                        value={formData.password}
                        onChange={handleChange}
                        required
                    />
                  </div>

                  <button type="submit" className="btn-primary" disabled={loading}>
                    {loading ? 'Sending OTP...' : 'Send Verification OTP'}
                  </button>
                </form>
              </>
          )}

          {step === 'VERIFY' && (
              <>
                <h1>Verify Email</h1>
                <p className="subtitle">
                  Enter the 6-digit OTP sent to <strong>{formData.email}</strong>
                </p>

                {error && <div className="alert-error">{error}</div>}

                <form onSubmit={handleVerifyOtp}>
                  <div className="form-group">
                    <label>6-Digit OTP</label>
                    <input
                        type="text"
                        className="otp-input"
                        maxLength={6}
                        placeholder="000000"
                        value={otp}
                        onChange={(e) => setOtp(e.target.value)}
                        required
                    />
                  </div>

                  <button type="submit" className="btn-primary" disabled={loading}>
                    {loading ? 'Verifying...' : 'Verify & Complete Registration'}
                  </button>

                  <button
                      type="button"
                      className="btn-secondary"
                      onClick={() => {
                        setError('');
                        setOtp('');
                        setStep('REGISTER');
                      }}
                  >
                    Change Email / Resend OTP
                  </button>
                </form>
              </>
          )}

          {step === 'SUCCESS' && (
              <div className="success-box">
                <div className="checkmark">✓</div>
                <h1>Registration Successful</h1>
                <p className="subtitle">
                  <strong>{formData.email}</strong> has been verified and saved to PostgreSQL.
                </p>
                <button type="button" className="btn-primary" onClick={resetFlow}>
                  Register Another User
                </button>
              </div>
          )}
        </div>
      </div>
  );
}

export default App;
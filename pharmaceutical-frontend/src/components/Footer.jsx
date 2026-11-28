import { Activity, ArrowUpRight, Mail, MapPin, Phone } from 'lucide-react'
import { Link } from 'react-router-dom'

const currentYear = new Date().getFullYear()

export default function Footer() {
  return (
    <footer className="site-footer" id="contact">
      <div className="container footer-main">
        <div className="footer-brand">
          <Link className="brand brand-light" to="/">
            <span className="brand-mark"><Activity size={21} strokeWidth={2.5} /></span>
            <span>Med<span className="brand-accent">Flow</span><small>PHARMACY, MADE SIMPLE</small></span>
          </Link>
          <p>Better access to trusted healthcare essentials, with care at every step.</p>
        </div>
        <div>
          <h3>Explore</h3>
          <Link to="/medicines">Browse medicines</Link>
          <Link to="/register">Create an account</Link>
          <a href="/#about">About MedFlow</a>
        </div>
        <div>
          <h3>Get in touch</h3>
          <span><Mail size={16} /> support@medflow.health</span>
          <span><Phone size={16} /> Customer care support</span>
          <span><MapPin size={16} /> Serving your community</span>
        </div>
        <div className="footer-note">
          <span className="footer-note-icon"><Activity size={18} /></span>
          <strong>Care you can count on.</strong>
          <p>A simpler way to manage everyday wellness.</p>
          <a href="#top">Back to top <ArrowUpRight size={14} /></a>
        </div>
      </div>
      <div className="container footer-bottom">
        <span>© {currentYear} MedFlow. All rights reserved.</span>
        <span>Always consult a healthcare professional for medical advice.</span>
      </div>
    </footer>
  )
}
